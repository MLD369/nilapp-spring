package com.mldtech.nilapp.api.UserGoal.service;


//import com.mldtech.nilapp.api.goals.repository.GoalRepository;
import com.mldtech.nilapp.api.GoalInstances.repository.GoalInstanceRepository;
import com.mldtech.nilapp.api.UserEntity.repository.UserEntityRepository;
import com.mldtech.nilapp.api.UserGoal.model.UserGoal;
import com.mldtech.nilapp.api.UserGoal.repository.UserGoalRepository;
import com.mldtech.nilapp.api.UserGroup.repository.UserGroupRepository;
import com.mldtech.nilapp.api.users.dto.UserGoalDTO;
import com.mldtech.nilapp.api.users.repository.UserRepository;
import com.mldtech.nilapp.helper.CustomResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserGoalService {

    private final UserGoalRepository userGoalRepository;
    private final UserRepository userRepository;
    private final GoalInstanceRepository goalInstanceRepository;
    private final UserEntityRepository userEntityRepository;
    private final UserGroupRepository userGroupRepository;

//    private final GoalRepository goalRepo;

    public List<UserGoal> getActiveGoals(Long userId) {
        return userGoalRepository.findByUserUserIdAndIsActiveTrue(userId);
    }

    /**
     * API for user to join or manually restart a challenge instance.
     * Verifies active Entity/Group membership if the goal belongs to an organization,
     * and prevents duplicate active joins.
     */
    @Transactional
    public CustomResponse<?> joinGoal(Long userId, Long goalInstanceId) {

        // 1. Prevent duplicate joins ONLY if their previous run is still active
        boolean alreadyActive = userGoalRepository
                .existsByUser_UserIdAndGoalInstance_GoalInstanceIdAndIsActiveTrue(userId, goalInstanceId);

        if (alreadyActive) {
            return new CustomResponse<>(
                    "User is already actively participating in this goal challenge instance.",
                    HttpStatus.BAD_REQUEST,
                    "400"
            );
        }

        // 2. Load User and GoalInstance
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        var goalInstance = goalInstanceRepository.findById(goalInstanceId)
                .orElseThrow(() -> new RuntimeException("Goal instance not found"));

        // 3. Guardrail: If this goal belongs to an Entity, user must be an active member of that Entity
        if (goalInstance.getEntity() != null) {
            Long entityId = goalInstance.getEntity().getEntityId();
            boolean isEntityMember = userEntityRepository
                    .existsByUser_UserIdAndEntity_EntityIdAndLeftAtIsNull(userId, entityId);
            if (!isEntityMember) {
                return new CustomResponse<>(
                        "You must join this entity before participating in its goals.",
                        HttpStatus.FORBIDDEN,
                        "403"
                );
            }
        }

        // 4. Guardrail: If this goal belongs to a Group, user must be an active member of that Group
        if (goalInstance.getGroup() != null) {
            Long groupId = goalInstance.getGroup().getGroupId();
            boolean isGroupMember = userGroupRepository
                    .existsByUser_UserIdAndGroup_GroupIdAndLeftAtIsNull(userId, groupId);
            if (!isGroupMember) {
                return new CustomResponse<>(
                        "You must join this group before participating in its goals.",
                        HttpStatus.FORBIDDEN,
                        "403"
                );
            }
        }

        // 5. Provision the UserGoal participation row
        UserGoal userGoal = new UserGoal();
        userGoal.setUser(user);
        userGoal.setGoalInstance(goalInstance);

        userGoal.setJoinedAt(LocalDateTime.now());
        userGoal.setLeftAt(null);
        userGoal.setIsActive(true);
        userGoal.setIsComplete(false);
        userGoal.setAllocationPct(BigDecimal.ZERO);
        userGoal.setCurrentStepsProgress(0);
        userGoal.setCurrentCoinsProgress(0);

        UserGoal saved = userGoalRepository.save(userGoal);

        UserGoalDTO dto = UserGoalDTO.builder()
                .userGoalId(saved.getUserGoalId())
                .userId(userId)
                .goalInstanceId(goalInstanceId)
                .joinedAt(saved.getJoinedAt())
                .leftAt(saved.getLeftAt())
                .allocationPct(saved.getAllocationPct())
                .isActive(saved.getIsActive())
                .isComplete(saved.getIsComplete())
                .build();

        return new CustomResponse<>(dto, HttpStatus.OK, "200");
    }

    /**
     * API for a user to explicitly walk away from an active challenge early.
     */
    @Transactional
    public CustomResponse<?> leaveGoal(Long userId, Long goalInstanceId) {

        // Precise Fix: Find the row that is currently active (where is_active = true)
        UserGoal userGoal = userGoalRepository
                .findByUser_UserIdAndGoalInstance_GoalInstanceIdAndIsActiveTrue(userId, goalInstanceId)
                .orElseThrow(() -> new RuntimeException("User is not currently active in this goal"));

        userGoal.setLeftAt(LocalDateTime.now());
        userGoal.setIsActive(false);

        UserGoal saved = userGoalRepository.save(userGoal);

        UserGoalDTO dto = UserGoalDTO.builder()
                .userGoalId(saved.getUserGoalId())
                .userId(userId)
                .goalInstanceId(goalInstanceId)
                .joinedAt(saved.getJoinedAt())
                .leftAt(saved.getLeftAt())
                .allocationPct(saved.getAllocationPct())
                .isActive(saved.getIsActive())
                .isComplete(saved.getIsComplete())
                .build();

        return new CustomResponse<>(dto, HttpStatus.OK, "200");
    }
    public CustomResponse<?> joinGoal1(Long userId, Long instanceId) {

        // Prevent duplicate join
        boolean alreadyJoined = userGoalRepository
                .existsByUser_UserIdAndGoalInstance_GoalInstanceIdAndLeftAtIsNull(userId, instanceId);

        if (alreadyJoined) {
            return new CustomResponse<>(
                    "User already joined this goal",
                    HttpStatus.BAD_REQUEST,
                    "400"
            );
        }

        UserGoal userGoal = new UserGoal();

        userGoal.setUser(userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found")));

        userGoal.setGoalInstance(goalInstanceRepository.findById(instanceId)
                .orElseThrow(() -> new RuntimeException("Goal instance not found")));

        userGoal.setJoinedAt(LocalDateTime.now());
        userGoal.setLeftAt(null);
        userGoal.setIsActive(true);
        userGoal.setIsComplete(false);
        userGoal.setAllocationPct(BigDecimal.ZERO);

        UserGoal saved = userGoalRepository.save(userGoal);

        // ⭐ Return DTO instead of entity to avoid Hibernate proxy issues
        UserGoalDTO dto = UserGoalDTO.builder()
                .userGoalId(saved.getUserGoalId())
                .userId(userId)
                .goalInstanceId(instanceId)
                .joinedAt(saved.getJoinedAt())
                .leftAt(saved.getLeftAt())
                .allocationPct(saved.getAllocationPct())
                .isActive(saved.getIsActive())
                .isComplete(saved.getIsComplete())
                .build();

        return new CustomResponse<>(dto, HttpStatus.OK, "200");
    }


    public CustomResponse<?> leaveGoal1(Long userId, Long instanceId) {

        UserGoal userGoal = userGoalRepository
                .findByUser_UserIdAndGoalInstance_GoalInstanceIdAndLeftAtIsNull(userId, instanceId)
                .orElseThrow(() -> new RuntimeException("User is not currently joined to this goal"));

        userGoal.setLeftAt(LocalDateTime.now());
        userGoal.setIsActive(false);

        UserGoal saved = userGoalRepository.save(userGoal);

        // ⭐ Return DTO instead of entity to avoid Hibernate proxy issues
        UserGoalDTO dto = UserGoalDTO.builder()
                .userGoalId(saved.getUserGoalId())
                .userId(userId)
                .goalInstanceId(instanceId)
                .joinedAt(saved.getJoinedAt())
                .leftAt(saved.getLeftAt())
                .allocationPct(saved.getAllocationPct())
                .isActive(saved.getIsActive())
                .isComplete(saved.getIsComplete())
                .build();

        return new CustomResponse<>(dto, HttpStatus.OK, "200");
    }



    public CustomResponse<?> getAll() {
        return new CustomResponse<>(userGoalRepository.findAll(), HttpStatus.OK, "200");
    }

    /**
     * Executes the manual rejoin logic inside a transactional boundary.
     * Throws an exception if the user already has an active instance running.
     */
    @Transactional
    public void rejoinGoalChallenge(Long userId, Long goalInstanceId, String targetType, int targetAmount, double allocationPct) {
        int result = userGoalRepository.manuallyRejoinGoalChallenge(
                userId, goalInstanceId, targetType, targetAmount, 0
        );

        if (result == 0) {
            throw new IllegalStateException("ALREADY_ACTIVE: You are already actively participating in this goal challenge instance.");
        }
    }

//    public UserGoal assignGoal(Long userId, Long goalId, Integer allocationPct) {
//
//        UserGoal ug = UserGoal.builder()
//                .user(userRepo.getReferenceById(userId))
////                .goal(goalRepo.getReferenceById(goalId))
//                .allocationPct(BigDecimal.valueOf(allocationPct))
//                .isActive(true)
//                .build();
//
//        return repo.save(ug);
//    }

//    public void deactivateGoal(Long userGoalId) {
//        UserGoal ug = repo.findById(userGoalId)
//                .orElseThrow(() -> new RuntimeException("Goal not found"));
//
//        ug.setIsActive(false);
//        repo.save(ug);
//    }
}
