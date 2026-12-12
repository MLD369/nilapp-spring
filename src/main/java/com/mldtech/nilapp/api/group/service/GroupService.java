package com.mldtech.nilapp.api.group.service;

import com.mldtech.nilapp.api.GoalInstances.service.GoalInstanceService;
import com.mldtech.nilapp.api.GroupEntity.model.GroupEntity;
import com.mldtech.nilapp.api.entities.model.Entities;
import com.mldtech.nilapp.api.GoalInstances.repository.GoalInstanceRepository;
import com.mldtech.nilapp.api.GroupEntity.repository.GroupEntityRepository;
import com.mldtech.nilapp.api.entities.repository.EntityRepository;
import com.mldtech.nilapp.api.group.model.Group;
import com.mldtech.nilapp.api.group.repository.GroupRepository;
import com.mldtech.nilapp.api.UserGoal.repository.UserGoalRepository;
import com.mldtech.nilapp.api.UserGroup.model.UserGroup;
import com.mldtech.nilapp.api.UserGroup.repository.UserGroupRepository;
import com.mldtech.nilapp.api.users.dto.*;
import com.mldtech.nilapp.api.users.repository.UserRepository;
import com.mldtech.nilapp.helper.CustomResponse;
import com.mldtech.nilapp.helper.Helper;
import jakarta.persistence.EntityNotFoundException;
//import jakarta.transaction.Transactional; TODO remove these for  import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final EntityRepository entityRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final UserGroupRepository userGroupRepository;
    private final GroupEntityRepository groupEntityRepository;
    private final GoalInstanceRepository goalInstanceRepository;
    private final UserGoalRepository userGoalRepository;

    private final Helper helper = new Helper();

    private final GoalInstanceService goalInstanceService;

    public List<Group> getAllGroups() {
        return groupRepository.findAll();
    }

    public Group getGroup(Long groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
    }

    /**
     * Creates a new Group from a CreateGroupRequest DTO and provisions its
     * permanent unlimited coin pot (goal_id = 0) in a single transaction.
     *
     * @param req Request DTO containing the new group's name
     * @return GroupDTO representing the newly created group
     */
    @Transactional
    public GroupDTO createGroup(CreateGroupRequest req) {
        if (req.name() == null || req.name().isBlank()) {
            throw new IllegalArgumentException("Group name is required.");
        }

        Group group = Group.builder()
                .name(req.name().trim())
                .build();

        Group savedGroup = groupRepository.save(group);
        goalInstanceService.createDefaultInstanceForGroup(savedGroup);

        return GroupDTO.builder()
                .groupId(savedGroup.getGroupId())
                .name(savedGroup.getName())
                .memberCount(0L)
                .joined(false)
                .build();
    }


    public Group updateGroup(Long groupId, Group updated) {
        Group existing = getGroup(groupId);

        existing.setName(updated.getName());

        return groupRepository.save(existing);
    }

    public void deleteGroup(Long groupId) {
        groupRepository.deleteById(groupId);
    }

    public CustomResponse<List<GroupDTO>> getAllGroupsWithUserStatus(Long userId) {
        try {
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            var allGroups = groupRepository.findAll();

            // Batch fetch active member counts for all groups in 1 query
            List<Long> allGroupIds = allGroups.stream().map(Group::getGroupId).toList();
            Map<Long, Long> groupMemberCountMap = allGroupIds.isEmpty()
                    ? Map.of()
                    : userGroupRepository.countActiveUsersByGroupIds(allGroupIds).stream()
                      .collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));

            // Map: groupId -> latest UserGroup membership row
            var membershipMap = user.getUserGroups().stream()
                    .collect(Collectors.toMap(
                            ug -> ug.getGroup().getGroupId(),
                            ug -> ug,
                            (a, b) -> a.getJoinedAt().isAfter(b.getJoinedAt()) ? a : b
                    ));

            var groups = allGroups.stream()
                    .map(g -> {
                        var membership = membershipMap.get(g.getGroupId());
                        boolean joined = membership != null && membership.getLeftAt() == null;

                        return GroupDTO.builder()
                                .groupId(g.getGroupId())
                                .name(g.getName())
                                .memberCount(groupMemberCountMap.getOrDefault(g.getGroupId(), 0L))
                                .joined(joined)
                                .joinedAt(membership != null ? String.valueOf(membership.getJoinedAt()) : null)
                                .leftAt(membership != null ? String.valueOf(membership.getLeftAt()) : null)
                                .build();
                    })
                    .toList();

            return new CustomResponse<>(
                    "Groups fetched successfully with user join status.",
                    groups,
                    HttpStatus.OK,
                    "200"
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Unexpected error while fetching groups: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500"
            );
        }
    }

    @Transactional
    public CustomResponse<String> joinGroup(Long userId, Long groupId) {
        try {
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            var group = groupRepository.findById(groupId)
                    .orElseThrow(() -> new RuntimeException("Group not found"));

            // Check if already ACTIVE
            boolean alreadyJoined = user.getUserGroups().stream()
                    .anyMatch(ug -> ug.getGroup().getGroupId().equals(groupId)
                            && ug.getLeftAt() == null);

            if (alreadyJoined) {
                return new CustomResponse<>(
                        "User already joined this group.",
                        null,
                        HttpStatus.CONFLICT,
                        "409"
                );
            }

            // Create new membership
            UserGroup userGroup = new UserGroup();
            userGroup.setUser(user);
            userGroup.setGroup(group);
            userGroup.setJoinedAt(Instant.now());
            userGroup.setLeftAt(null);

            userGroupRepository.save(userGroup);

            return new CustomResponse<>(
                    "User successfully joined the group.",
                    null,
                    HttpStatus.OK,
                    "200"
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Error joining group: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500"
            );
        }
    }

    @Transactional
    public CustomResponse<String> leaveGroup(Long userId, Long groupId) {
        try {
            var membership = userGroupRepository.findActiveMembership(userId, groupId);

            if (membership == null) {
                return new CustomResponse<>(
                        "User is not currently a member of this group.",
                        null,
                        HttpStatus.NOT_FOUND,
                        "404"
                );
            }

            membership.setLeftAt(Instant.now());
            userGroupRepository.save(membership);

            return new CustomResponse<>(
                    "User successfully left the group.",
                    null,
                    HttpStatus.OK,
                    "200"
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Error leaving group: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500"
            );
        }
    }
    public CustomResponse<GroupDetailsDTO> getGroupDetails(Long groupId, Long userId, boolean includeUserGoals) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group not found"));

        long groupMemberCount = userGroupRepository.countActiveUsersByGroupId(groupId);

        // 1. SUBGROUPS (empty for now)
        List<SubGroupDTO> subGroups = List.of();

        // 2. AFFILIATED ENTITIES
        var groupEntities = groupEntityRepository.findByGroup_GroupId(groupId);

        List<EntityDetailsDTO> affiliatedEntities = groupEntities.stream()
                .map(ge -> {
                    Entities e = ge.getEntities();
                    return EntityDetailsDTO.builder()
                            .entityId(e.getEntityId())
                            .name(e.getName())
                            .abbreviation(e.getAbbreviation())
                            .associatedSchool(e.getAssociatedSchool())
                            .entityType(
                                    EntityTypeDTO.builder()
                                            .entityTypesId(e.getEntityType().getEntityTypesId())
                                            .type(e.getEntityType().getType())
                                            .description(e.getEntityType().getDescription())
                                            .build()
                            )
                            .build();
                })
                .toList();

        /*
         * ============================================================
         * 3. ACTIVE GOALS FOR THIS GROUP
         * ============================================================
         */
        var goalInstances = goalInstanceRepository.findByGroup_GroupId(groupId);

        // Preload user joined goal instance IDs
        Set<Long> userJoinedGoalInstanceIds;

        if (includeUserGoals && userId != null) {
            userJoinedGoalInstanceIds = userGoalRepository.findByUser_UserId(userId).stream()
                    .filter(ug -> ug.getLeftAt() == null)
                    .map(ug -> ug.getGoalInstance().getGoalInstanceId())
                    .collect(Collectors.toSet());
        } else {
            userJoinedGoalInstanceIds = new HashSet<>();
        }

        List<GoalProgressDTO> activeGoals = goalInstances.stream()
                .map(gi -> {
                    GoalProgressDTO dto = helper.toGoalProgressDTO(gi);

                    dto.setGroupId(groupId);
                    dto.setJoined(userJoinedGoalInstanceIds.contains(gi.getGoalInstanceId()));
                    dto.setGoalInstanceId(gi.getGoalInstanceId());

                    long participants = (gi.getGoal() != null && gi.getGoal().getGoalId() == 0L)
                            ? groupMemberCount
                            : userGoalRepository.countActiveUsersByGoalInstanceId(gi.getGoalInstanceId());
                    dto.setParticipantCount(participants);

                    return dto;
                })
                .toList();

        /*
         * ============================================================
         * FINAL DTO
         * ============================================================
         */
        GroupDetailsDTO dto = GroupDetailsDTO.builder()
                .groupId(group.getGroupId())
                .groupName(group.getName())
                .memberCount(groupMemberCount)
                .subGroups(subGroups)
                .affiliatedEntities(affiliatedEntities)
                .activeGoals(activeGoals)
                .build();

        return new CustomResponse<>(dto, HttpStatus.OK, "200");
    }
    /**
     * Attaches one or more existing entities to a group in a single transaction.
     * Skips any entity IDs already linked to the group.
     *
     * @param groupId   The ID of the target group
     * @param entityIds List of entity IDs to attach
     * @return CustomResponse summarizing how many links were created
     */
    @Transactional
    public CustomResponse<?> addEntitiesToGroup(Long groupId, List<Long> entityIds) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group not found: " + groupId));

        if (entityIds == null || entityIds.isEmpty()) {
            return new CustomResponse<>("No entity IDs provided.", HttpStatus.BAD_REQUEST, "400");
        }

        List<GroupEntity> links = entityIds.stream()
                .distinct()
                .filter(eId -> !groupEntityRepository.existsByGroup_GroupIdAndEntities_EntityId(groupId, eId))
                .map(eId -> {
                    Entities entity = entityRepository.findById(eId)
                            .orElseThrow(() -> new EntityNotFoundException("Entity not found: " + eId));
                    return GroupEntity.builder()
                            .group(group)
                            .entities(entity)
                            .build();
                })
                .toList();

        groupEntityRepository.saveAll(links);

        return new CustomResponse<>(
                "Linked " + links.size() + " entity/entities to group.",
                HttpStatus.OK,
                "200"
        );
    }

    /**
     * Attaches one or more existing groups to a single entity in a single transaction.
     * Skips any group IDs already linked to the entity.
     *
     * @param entityId The ID of the target entity
     * @param groupIds List of group IDs to attach
     * @return CustomResponse summarizing how many links were created
     */
    @Transactional
    public CustomResponse<?> addGroupsToEntity(Long entityId, List<Long> groupIds) {
        Entities entity = entityRepository.findById(entityId)
                .orElseThrow(() -> new EntityNotFoundException("Entity not found: " + entityId));

        if (groupIds == null || groupIds.isEmpty()) {
            return new CustomResponse<>("No group IDs provided.", HttpStatus.BAD_REQUEST, "400");
        }

        List<GroupEntity> links = groupIds.stream()
                .distinct()
                .filter(gId -> !groupEntityRepository.existsByGroup_GroupIdAndEntities_EntityId(gId, entityId))
                .map(gId -> {
                    Group group = groupRepository.findById(gId)
                            .orElseThrow(() -> new EntityNotFoundException("Group not found: " + gId));
                    return GroupEntity.builder()
                            .group(group)
                            .entities(entity)
                            .build();
                })
                .toList();

        groupEntityRepository.saveAll(links);

        return new CustomResponse<>(
                "Linked " + links.size() + " group(s) to entity.",
                HttpStatus.OK,
                "200"
        );
    }




}
