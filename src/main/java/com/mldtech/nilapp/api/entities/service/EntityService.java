package com.mldtech.nilapp.api.entities.service;

import com.mldtech.nilapp.api.EntityAffiliation.model.EntityAffiliation;
import com.mldtech.nilapp.api.EntityAffiliation.repository.EntityAffiliationRepository;
import com.mldtech.nilapp.api.EntityType.model.EntityType;
import com.mldtech.nilapp.api.EntityType.repository.EntityTypeRepository;
import com.mldtech.nilapp.api.GoalInstances.service.GoalInstanceService;
import com.mldtech.nilapp.api.GroupEntity.model.GroupEntity;
import com.mldtech.nilapp.api.GroupEntity.repository.GroupEntityRepository;
import com.mldtech.nilapp.api.UserGroup.repository.UserGroupRepository;
import com.mldtech.nilapp.api.affiliations.model.Affiliation;
import com.mldtech.nilapp.api.affiliations.repository.AffiliationRepository;
import com.mldtech.nilapp.api.entities.model.Entities;
import com.mldtech.nilapp.api.entities.repository.EntityRepository;
import com.mldtech.nilapp.api.GoalInstances.repository.GoalInstanceRepository;
import com.mldtech.nilapp.api.UserEntity.model.UserEntity;
import com.mldtech.nilapp.api.UserEntity.repository.UserEntityRepository;
import com.mldtech.nilapp.api.UserGoal.repository.UserGoalRepository;
import com.mldtech.nilapp.api.users.dto.*;
import com.mldtech.nilapp.api.users.repository.UserRepository;
import com.mldtech.nilapp.helper.CustomResponse;
import com.mldtech.nilapp.helper.Helper;
import com.mldtech.nilapp.mapper.EntityMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // TODO remove jakar transcation and change to spring

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EntityService {

    private final AffiliationRepository affiliationRepository;
    private final EntityRepository entityRepository;
    private final EntityAffiliationRepository entityAffiliationRepository;
    private final EntityTypeRepository entityTypeRepository;
    private final GoalInstanceRepository goalInstanceRepository;
    private final GroupEntityRepository groupEntityRepository;
    private final UserEntityRepository userEntityRepository;
    private final UserGoalRepository userGoalRepository;
    private final UserGroupRepository userGroupRepository;
    private final UserRepository userRepository;



    private final GoalInstanceService goalInstanceService;
    private final Helper helper = new Helper();

    public CustomResponse<List<EntityDTO>> getAllEntities() {
        try {
            List<EntityDTO> entities = entityRepository.findAll()
                    .stream()
                    .map(EntityMapper::toDTO)
                    .toList();

            if (entities.isEmpty()) {
                return new CustomResponse<>(
                        "No entities found in the database.",
                        null,
                        HttpStatus.NO_CONTENT,
                        String.valueOf(HttpStatus.NO_CONTENT.value())
                );
            }

            return new CustomResponse<>(
                    "Entities fetched successfully.",
                    entities,
                    HttpStatus.OK,
                    String.valueOf(HttpStatus.OK.value())
            );

        } catch (IllegalArgumentException ex) {
            return new CustomResponse<>(
                    "Invalid request: " + ex.getMessage(),
                    null,
                    HttpStatus.BAD_REQUEST,
                    String.valueOf(HttpStatus.BAD_REQUEST.value())
            );

        } catch (org.springframework.dao.DataAccessException ex) {
            return new CustomResponse<>(
                    "Database error occurred while fetching entities.",
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value())
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Unexpected error: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value())
            );
        }
    }




    public Entities getEntities(Long EntitiesId) {
        return entityRepository.findById(EntitiesId)
                .orElseThrow(() -> new RuntimeException("Entities not found"));
    }

    /**
     * Creates a new Entity from a validated CreateEntityRequest DTO and provisions
     * its permanent unlimited coin pot (goal_id = 0) in a single transaction.
     *
     * @param req Request DTO containing the new entity's details
     * @return The newly persisted Entities record
     */
    @Transactional
    public Entities createEntities(CreateEntityRequest req) {

        if (req.entityTypesId() == null) {
            throw new IllegalArgumentException("entityTypesId is required.");
        }

        EntityType entityType = entityTypeRepository.findById(req.entityTypesId())
                .orElseThrow(() -> new EntityNotFoundException("EntityType not found: " + req.entityTypesId()));

        Entities entity = Entities.builder()
                .name(req.name())
                .abbreviation(req.abbreviation())
                .associatedSchool(req.associatedSchool())
                .entityType(entityType)
                .isActive(req.isActive() != null ? req.isActive() : true)
                .primaryColor(req.primaryColor())
                .secondaryColor(req.secondaryColor())
//                .sportingAffiliations(Long.valueOf(req.sportingAffiliations()))
                .taxId(req.taxId())
                .build();

        Entities savedEntity = entityRepository.save(entity);
        goalInstanceService.createDefaultInstanceForEntity(savedEntity);
        return savedEntity;
    }


    public Entities updateEntities(Long EntitiesId, Entities updated) {
        Entities existing = getEntities(EntitiesId);

        existing.setName(updated.getName());
        existing.setAbbreviation(updated.getAbbreviation());
        existing.setAssociatedSchool(updated.getAssociatedSchool());
        existing.setEntityType(updated.getEntityType());
        existing.setIsActive(updated.getIsActive());
        existing.setPrimaryColor(updated.getPrimaryColor());
        existing.setSecondaryColor(updated.getSecondaryColor());
        existing.setSportingAffiliations(updated.getSportingAffiliations());
        existing.setTaxId(updated.getTaxId());

        return entityRepository.save(existing);
    }

    public void deleteEntities(Long EntitiesId) {
        entityRepository.deleteById(EntitiesId);
    }

    public CustomResponse<List<EntityDTO>> getAllEntitiesWithUserStatus(Long userId) {
        try {
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            var allEntities = entityRepository.findAll();

            // Map: entityId → latest UserEntity membership row
            var membershipMap = user.getUserEntities().stream()
                    .collect(Collectors.toMap(
                            ue -> ue.getEntity().getEntityId(),
                            ue -> ue,
                            (a, b) -> a.getJoinedAt().isAfter(b.getJoinedAt()) ? a : b
                    ));

            var entityDTOs = allEntities.stream()
                    .map(e -> {
                        var membership = membershipMap.get(e.getEntityId());

                        boolean joined = membership != null && membership.getLeftAt() == null;

                        return EntityDTO.builder()
                                .entityId(e.getEntityId())
                                .name(e.getName())
                                .abbreviation(e.getAbbreviation())
                                .associatedSchool(e.getAssociatedSchool())
                                .entityType(e.getEntityType() != null ? e.getEntityType().getType() : null)
                                .memberCount(userEntityRepository.countActiveUsersByEntityId(e.getEntityId()))
                                .joined(joined)
                                .joinedAt(membership != null ? String.valueOf(membership.getJoinedAt()) : null)
                                .leftAt(membership != null ? String.valueOf(membership.getLeftAt()) : null)
                                .build();
                    })
                    .toList();

            return new CustomResponse<>(
                    "Entities fetched successfully with user join status.",
                    entityDTOs,
                    HttpStatus.OK,
                    "200"
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Unexpected error while fetching entities: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500"
            );
        }
    }



    @Transactional
    public CustomResponse<String> joinEntity(Long userId, Long entityId) {
        try {
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            var entity = entityRepository.findById(entityId)
                    .orElseThrow(() -> new RuntimeException("Entity not found"));

            // Check if active membership exists
            var existing = userEntityRepository.findActiveMembership(userId, entityId);

            if (existing != null) {
                return new CustomResponse<>(
                        "User already joined this entity.",
                        null,
                        HttpStatus.CONFLICT,
                        "409"
                );
            }

            UserEntity ue = new UserEntity();
            ue.setUser(user);
            ue.setEntity(entity);
            ue.setJoinedAt(Instant.now());
            ue.setLeftAt(null);

            userEntityRepository.save(ue);

            return new CustomResponse<>(
                    "User successfully joined the entity.",
                    null,
                    HttpStatus.OK,
                    "200"
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Error joining entity: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500"
            );
        }

    }
    @Transactional
    public CustomResponse<String> leaveEntity(Long userId, Long entityId) {
        try {
            var membership = userEntityRepository.findActiveMembership(userId, entityId);

            if (membership == null) {
                return new CustomResponse<>(
                        "User is not currently a member of this entity.",
                        null,
                        HttpStatus.NOT_FOUND,
                        "404"
                );
            }

            membership.setLeftAt(Instant.now());
            userEntityRepository.save(membership);

            return new CustomResponse<>(
                    "User successfully left the entity.",
                    null,
                    HttpStatus.OK,
                    "200"
            );

        } catch (Exception ex) {
            return new CustomResponse<>(
                    "Error leaving entity: " + ex.getMessage(),
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500"
            );
        }
    }
    public CustomResponse<EntityDetailsDTO> getEntitiesDetails(Long entityId, Long userId, boolean includeUserGoals) {

        Entities entity = entityRepository.findById(entityId)
                .orElseThrow(() -> new EntityNotFoundException("Entity not found"));

        // 1. ENTITY ACTIVE MEMBER COUNT
        long entityMemberCount = userEntityRepository.countActiveUsersByEntityId(entityId);

        /*
         * ============================================================
         * ACTIVE GOALS FOR THIS ENTITY
         * ============================================================
         */
        var goalInstances = goalInstanceRepository.findByEntity_EntityId(entityId);

        // Preload user joined goals (if requested)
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

                    dto.setEntityId(entityId);
                    dto.setJoined(userJoinedGoalInstanceIds.contains(gi.getGoalInstanceId()));
                    dto.setGoalInstanceId(gi.getGoalInstanceId());

                    // For default fallback goal (goal_id = 0), all active entity members participate automatically
                    long participants = (gi.getGoal() != null && gi.getGoal().getGoalId() == 0L)
                            ? entityMemberCount
                            : userGoalRepository.countActiveUsersByGoalInstanceId(gi.getGoalInstanceId());
                    dto.setParticipantCount(participants);

                    return dto;
                })
                .toList();

        /*
         * ============================================================
         * BUILD DTO
         * ============================================================
         */
        EntityDetailsDTO dto = EntityDetailsDTO.builder()
                .entityId(entity.getEntityId())
                .name(entity.getName())
                .abbreviation(entity.getAbbreviation())
                .associatedSchool(entity.getAssociatedSchool())
                .memberCount(entityMemberCount)
                .entityType(
                        EntityTypeDTO.builder()
                                .entityTypesId(entity.getEntityType().getEntityTypesId())
                                .type(entity.getEntityType().getType())
                                .description(entity.getEntityType().getDescription())
                                .build()
                )
                .affiliations(
                        entity.getEntityAffiliations().stream()
                                .map(a -> EntityAffiliationDTO.builder()
                                        .id(a.getId())
                                        .affiliationName(a.getAffiliation().getName())
                                        .affiliationTypeDescription(a.getAffiliation().getDescription())
                                        .affiliationTypeName(a.getAffiliation().getAffiliationType().getName())
                                        .affiliationType(a.getAffiliation().getAffiliationType().getDescription())
                                        .affiliationId(a.getAffiliation().getAffiliationId())
                                        .build()
                                ).toList()
                )
                .activeGoals(activeGoals)
                .build();

        return new CustomResponse<>(dto, HttpStatus.OK, "200");
    }

    /**
     * Attaches multiple affiliations to an entity after verifying both the entity
     * and each requested affiliation exist. Deduplicates input IDs and ignores
     * associations that are already present in the database.
     *
     * @param entityId       The ID of the parent entity
     * @param affiliationIds List of affiliation IDs to link
     * @return CustomResponse indicating success or validation failure
     */
    @Transactional
    public CustomResponse<?> addAffiliationsToEntity(Long entityId, List<Long> affiliationIds) {
        Entities entity = entityRepository.findById(entityId)
                .orElseThrow(() -> new EntityNotFoundException("Entity not found: " + entityId));

        if (affiliationIds == null || affiliationIds.isEmpty()) {
            return new CustomResponse<>("No affiliation IDs provided.", HttpStatus.BAD_REQUEST, "400");
        }

        List<EntityAffiliation> linksToSave = affiliationIds.stream()
                .distinct()
                .filter(affId -> !entityAffiliationRepository
                        .existsByEntities_EntityIdAndAffiliation_AffiliationId(entityId, affId))
                .map(affId -> {
                    Affiliation affiliation = affiliationRepository.findById(affId)
                            .orElseThrow(() -> new EntityNotFoundException("Affiliation not found: " + affId));
                    EntityAffiliation link = new EntityAffiliation();
                    link.setEntities(entity);
                    link.setAffiliation(affiliation);
                    return link;
                })
                .toList();

        entityAffiliationRepository.saveAll(linksToSave);

        return new CustomResponse<>(
                "Added " + linksToSave.size() + " affiliation(s) to entity.",
                HttpStatus.OK,
                "200"
        );
    }


    /**
     * Retrieves all groups linked to a specific entity, including active member counts
     * and the requesting user's join status.
     *
     * @param entityId The ID of the target entity
     * @param userId   Optional authenticated user ID to populate the 'joined' flag
     * @return CustomResponse containing the list of GroupDTOs attached to the entity
     */
    @Transactional(readOnly = true)
    public CustomResponse<List<GroupDTO>> getGroupsByEntityId(Long entityId, Long userId) {
        if (!entityRepository.existsById(entityId)) {
            throw new EntityNotFoundException("Entity not found: " + entityId);
        }

        // Preload the user's active group memberships if userId is provided
        Set<Long> joinedGroupIds = (userId != null)
                ? userGroupRepository.findByUser_UserId(userId).stream()
                  .filter(ug -> ug.getLeftAt() == null)
                  .map(ug -> ug.getGroup().getGroupId())
                  .collect(Collectors.toSet())
                : Set.of();

        List<GroupDTO> groups = groupEntityRepository.findByEntities_EntityId(entityId).stream()
                .map(GroupEntity::getGroup)
                .map(g -> GroupDTO.builder()
                        .groupId(g.getGroupId())
                        .name(g.getName())
                        .memberCount(userGroupRepository.countActiveUsersByGroupId(g.getGroupId()))
                        .joined(joinedGroupIds.contains(g.getGroupId()))
                        .build())
                .toList();

        return new CustomResponse<>(
                "Groups for entity fetched successfully.",
                groups,
                HttpStatus.OK,
                "200"
        );
    }




}

