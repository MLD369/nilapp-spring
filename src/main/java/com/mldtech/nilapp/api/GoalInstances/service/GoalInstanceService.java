package com.mldtech.nilapp.api.GoalInstances.service;

import com.mldtech.nilapp.api.AchievementType.model.AchievementType;
import com.mldtech.nilapp.api.AchievementType.repository.AchievementTypeRepository;
import com.mldtech.nilapp.api.GoalInstances.model.GoalInstance;
import com.mldtech.nilapp.api.GoalInstances.repository.GoalInstanceRepository;
import com.mldtech.nilapp.api.achievements.model.Achievement;
import com.mldtech.nilapp.api.achievements.repository.AchievementRepository;
import com.mldtech.nilapp.api.entities.model.Entities;
import com.mldtech.nilapp.api.entities.repository.EntityRepository;
import com.mldtech.nilapp.api.goals.model.Goal;
import com.mldtech.nilapp.api.goals.repository.GoalRepository;
import com.mldtech.nilapp.api.group.model.Group;
import com.mldtech.nilapp.api.group.repository.GroupRepository;
import com.mldtech.nilapp.api.users.dto.CreateEntityGoalRequest;
import com.mldtech.nilapp.api.users.dto.CreateGoalBundleRequest;
import com.mldtech.nilapp.helper.CustomResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GoalInstanceService {
    // Replace 1L with your master default goal's ID in public.goals
    public static final Long DEFAULT_POT_GOAL_ID = 0L;

    private final AchievementRepository achievementRepository;
    private final AchievementTypeRepository achievementTypeRepository;
    private final EntityRepository entityRepository;
    private final GoalInstanceRepository goalInstanceRepository;
    private final GoalRepository goalRepository;
    private final GroupRepository groupRepository;

    public CustomResponse<?> create(Long goalId, GoalInstance instance) {
        instance.setGoal(goalRepository.getReferenceById(goalId));
        return new CustomResponse<>(goalInstanceRepository.save(instance), HttpStatus.OK, "200");
    }

    public CustomResponse<?> getAll() {
        return new CustomResponse<>(goalInstanceRepository.findAll(), HttpStatus.OK, "200");
    }

    /**
     * Provisions the permanent unlimited coin pot (goal_id = 0) for a newly created Group.
     *
     * @param entity The newly persisted Group entity
     */

    @Transactional
    public void createDefaultInstanceForEntity(Entities entity) {
        Goal defaultGoal = goalRepository.getReferenceById(DEFAULT_POT_GOAL_ID);
        goalInstanceRepository.save(buildPermanentInstance(defaultGoal, entity, null));
    }
    /**
     * Provisions the permanent unlimited coin pot (goal_id = 0) for a newly created Group.
     *
     * @param group The newly persisted Group entity
     */

    @Transactional
    public void createDefaultInstanceForGroup(Group group) {
        Goal defaultGoal = goalRepository.getReferenceById(DEFAULT_POT_GOAL_ID);
        goalInstanceRepository.save(buildPermanentInstance(defaultGoal, null, group));
    }

    private GoalInstance buildPermanentInstance(Goal defaultGoal, Entities entity, Group group) {
        return GoalInstance.builder()
                .goal(defaultGoal)
                .entity(entity)
                .group(group)
                .startDate(LocalDate.now())
                .endDate(LocalDate.of(9999, 12, 31))
                .isActive(true)
                .isComplete(false)
                .stepsContributed(0L)
                .coinsContributed(0L)
                .stepsNeeded(null)
                .coinsNeeded(null)
                .dollarAmount(BigDecimal.ZERO)
                .targetType("COINS")
                .status(1) // Match your active pacing_status_id
                .build();
    }
    /**
     * Provisions a complete goal pipeline for an entity in a single atomic transaction:
     * 1. Resolves an existing Achievement or creates a new one.
     * 2. Creates the parent Goal template linked to that Achievement.
     * 3. Creates the active GoalInstance attached to the target Entity.
     *
     * @param entityId The ID of the entity that owns this goal instance
     * @param req      Bundle payload containing achievement, goal, and instance configuration
     * @return The newly persisted GoalInstance entity
     */
    @Transactional
    public GoalInstance createSingleEntityGoal(Long entityId, CreateEntityGoalRequest req) {
        Entities entity = entityRepository.findById(entityId)
                .orElseThrow(() -> new EntityNotFoundException("Entity not found: " + entityId));

        Achievement achievement;
        if (req.existingAchievementId() != null) {
            achievement = achievementRepository.findById(req.existingAchievementId())
                    .orElseThrow(() -> new EntityNotFoundException("Achievement not found: " + req.existingAchievementId()));
        } else {
            AchievementType type = achievementTypeRepository.findById(Math.toIntExact(req.achievementTypeId())) // TODO is this an issue id is long???
                    .orElseThrow(() -> new EntityNotFoundException("AchievementType not found: " + req.achievementTypeId()));

            achievement = achievementRepository.save(Achievement.builder()
                    .achievementType(type)
                    .achievement(req.achievementName())
                    .description(req.achievementDescription())
                    .badge(req.badge())
                    .requiredSteps(req.stepsNeeded())
                    .requiredCoins(req.coinsNeeded())
                    .build());
        }

        Goal goal = goalRepository.save(Goal.builder()
                .goalTypesId(req.goalTypesId())
                .achievement(achievement)
                .goal(req.goalTitle())
                .description(req.goalDescription())
                .build());

        String resolvedTargetType = (req.targetType() != null && !req.targetType().isBlank())
                ? req.targetType().toUpperCase()
                : (req.coinsNeeded() != null && req.coinsNeeded() > 0 ? "COINS" : "STEPS");

        GoalInstance instance = GoalInstance.builder()
                .goal(goal)
                .entity(entity)
                .group(null)
                .startDate(req.startDate() != null ? req.startDate() : LocalDate.now())
                .endDate(req.endDate())
                .isActive(true)
                .isComplete(false)
                .stepsContributed(0L)
                .coinsContributed(0L)
                .stepsNeeded(req.stepsNeeded())
                .coinsNeeded(req.coinsNeeded())
                .dollarAmount(BigDecimal.ZERO)
                .status(req.pacingStatusId())
                .targetType(resolvedTargetType)
                .build();

        return goalInstanceRepository.save(instance);
    }

    /**
     * Provisions multiple goal pipelines (Achievement -> Goal -> GoalInstance) for an entity
     * in a single transaction. Rolls back all creations if any single item fails validation.
     *
     * @param entityId The ID of the entity that owns these goal instances
     * @param requests List of goal bundle payloads to create
     * @return List of newly persisted GoalInstance records
     */
    @Transactional
    public List<GoalInstance> createMultipleEntityGoals(Long entityId, List<CreateEntityGoalRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Goal request list cannot be empty.");
        }
        return requests.stream()
                .map(req -> createSingleEntityGoal(entityId, req))
                .toList();
    }


    /**
     * Provisions a complete goal pipeline (Achievement -> Goal -> GoalInstance) for a Group
     * in a single atomic transaction.
     *
     * @param groupId The ID of the target group
     * @param req     Bundle payload containing achievement, goal, and instance configuration
     * @return The newly persisted GoalInstance attached to the group
     */
    @Transactional
    public GoalInstance createSingleGroupGoal(Long groupId, CreateEntityGoalRequest req) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Group not found: " + groupId));

        Achievement achievement;
        if (req.existingAchievementId() != null) {
            achievement = achievementRepository.findById(req.existingAchievementId())
                    .orElseThrow(() -> new EntityNotFoundException("Achievement not found: " + req.existingAchievementId()));
        } else {
            AchievementType type = achievementTypeRepository.findById(Math.toIntExact(req.achievementTypeId()))
                    .orElseThrow(() -> new EntityNotFoundException("AchievementType not found: " + req.achievementTypeId()));

            achievement = achievementRepository.save(Achievement.builder()
                    .achievementType(type)
                    .achievement(req.achievementName())
                    .description(req.achievementDescription())
                    .badge(req.badge())
                    .requiredSteps(req.stepsNeeded())
                    .requiredCoins(req.coinsNeeded())
                    .build());
        }

        Goal goal = goalRepository.save(Goal.builder()
                .goalTypesId(req.goalTypesId())
                .achievement(achievement)
                .goal(req.goalTitle())
                .description(req.goalDescription())
                .build());

        String resolvedTargetType = (req.targetType() != null && !req.targetType().isBlank())
                ? req.targetType().toUpperCase()
                : (req.coinsNeeded() != null && req.coinsNeeded() > 0 ? "COINS" : "STEPS");

        GoalInstance instance = GoalInstance.builder()
                .goal(goal)
                .entity(null)
                .group(group)
                .startDate(req.startDate() != null ? req.startDate() : LocalDate.now())
                .endDate(req.endDate())
                .isActive(true)
                .isComplete(false)
                .stepsContributed(0L)
                .coinsContributed(0L)
                .stepsNeeded(req.stepsNeeded())
                .coinsNeeded(req.coinsNeeded())
                .dollarAmount(BigDecimal.ZERO)
                .status(req.pacingStatusId())
                .targetType(resolvedTargetType)
                .build();

        return goalInstanceRepository.save(instance);
    }

    /**
     * Bulk-creates multiple Achievement -> Goal -> GoalInstance bundles for a Group
     * in a single transaction.
     *
     * @param groupId  The ID of the target group
     * @param requests List of goal bundle payloads
     * @return List of newly created GoalInstance records
     */
    @Transactional
    public List<GoalInstance> createMultipleGroupGoals(Long groupId, List<CreateEntityGoalRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Goal request list cannot be empty.");
        }
        return requests.stream()
                .map(req -> createSingleGroupGoal(groupId, req))
                .toList();
    }

    /**
     * Provisions one or more complete goal pipelines (Achievement -> Goal -> GoalInstance)
     * for either an Entity or a Group in a single atomic transaction.
     *
     * @param request Unified payload containing either entityId or groupId and a list of goals
     * @return List of newly persisted GoalInstance entities
     */
    @Transactional
    public List<GoalInstance> createGoalBundles(CreateGoalBundleRequest request) {
        if ((request.entityId() == null && request.groupId() == null)
                || (request.entityId() != null && request.groupId() != null)) {
            throw new IllegalArgumentException("Provide either entityId OR groupId, not both or neither.");
        }
        if (request.goals() == null || request.goals().isEmpty()) {
            throw new IllegalArgumentException("At least one goal item must be provided.");
        }

        Entities entity = (request.entityId() != null)
                ? entityRepository.findById(request.entityId())
                  .orElseThrow(() -> new EntityNotFoundException("Entity not found: " + request.entityId()))
                : null;

        Group group = (request.groupId() != null)
                ? groupRepository.findById(request.groupId())
                  .orElseThrow(() -> new EntityNotFoundException("Group not found: " + request.groupId()))
                : null;

        return request.goals().stream()
                .map(item -> buildAndSaveGoalBundle(entity, group, item))
                .toList();
    }

    private GoalInstance buildAndSaveGoalBundle(Entities entity, Group group, CreateGoalBundleRequest.GoalBundleItem req) {
        Goal goal;

        if (req.existingGoalId() != null) {
            // Path 1: Reuse existing Goal (already links to its Achievement)
            goal = goalRepository.findById(req.existingGoalId())
                    .orElseThrow(() -> new EntityNotFoundException("Goal not found: " + req.existingGoalId()));
        } else {
            // Path 2 & 3: Resolve or create Achievement, then create a new Goal
            Achievement achievement;
            if (req.existingAchievementId() != null) {
                achievement = achievementRepository.findById(req.existingAchievementId())
                        .orElseThrow(() -> new EntityNotFoundException("Achievement not found: " + req.existingAchievementId()));
            } else {
                AchievementType type = achievementTypeRepository.findById(Math.toIntExact(req.achievementTypeId()))
                        .orElseThrow(() -> new EntityNotFoundException("AchievementType not found: " + req.achievementTypeId()));

                Long badgeSteps = req.requiredSteps() != null ? req.requiredSteps() : req.stepsNeeded();
                Long badgeCoins = req.requiredCoins() != null ? req.requiredCoins() : req.coinsNeeded();

                achievement = achievementRepository.save(Achievement.builder()
                        .achievementType(type)
                        .achievement(req.achievementName())
                        .description(req.achievementDescription())
                        .badge(req.badge())
                        .requiredSteps(badgeSteps)
                        .requiredDistance(req.requiredDistance())
                        .requiredCoins(badgeCoins)
                        .build());
            }

            String inferredType = (req.targetType() != null && !req.targetType().isBlank())
                    ? req.targetType().toUpperCase()
                    : (req.coinsNeeded() != null && req.coinsNeeded() > 0 ? "COINS" : "STEPS");

            String resolvedMetricType = (req.metricType() != null && !req.metricType().isBlank())
                    ? req.metricType().toUpperCase()
                    : inferredType;

            goal = goalRepository.save(Goal.builder()
                    .goalTypesId(req.goalTypesId() != null ? req.goalTypesId() : 1)
                    .achievement(achievement)
                    .goal(req.goalTitle())
                    .description(req.goalDescription())
                    .goalLockDate(req.goalLockDate())
                    .metricType(resolvedMetricType)
                    .build());
        }

        // Resolve targetType for the GoalInstance (explicit request -> Goal's metricType -> coinsNeeded check)
        String resolvedTargetType;
        if (req.targetType() != null && !req.targetType().isBlank()) {
            resolvedTargetType = req.targetType().toUpperCase();
        } else if (goal.getMetricType() != null && !goal.getMetricType().isBlank()) {
            resolvedTargetType = goal.getMetricType().toUpperCase();
        } else {
            resolvedTargetType = (req.coinsNeeded() != null && req.coinsNeeded() > 0) ? "COINS" : "STEPS";
        }

        GoalInstance instance = GoalInstance.builder()
                .goal(goal)
                .entity(entity)
                .group(group)
                .startDate(req.startDate() != null ? req.startDate() : LocalDate.now())
                .endDate(req.endDate())
                .isActive(true)
                .isComplete(false)
                .stepsContributed(0L)
                .coinsContributed(0L)
                .stepsNeeded(req.stepsNeeded())
                .coinsNeeded(req.coinsNeeded())
                .dollarAmount(BigDecimal.ZERO)
                .status(req.pacingStatusId())
                .targetType(resolvedTargetType)
                .build();

        return goalInstanceRepository.save(instance);
    }



}
