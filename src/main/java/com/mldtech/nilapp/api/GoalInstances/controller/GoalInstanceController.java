package com.mldtech.nilapp.api.GoalInstances.controller;

import com.mldtech.nilapp.api.GoalInstances.model.GoalInstance;
import com.mldtech.nilapp.api.GoalInstances.service.GoalInstanceService;
import com.mldtech.nilapp.api.users.dto.CreateEntityGoalRequest;
import com.mldtech.nilapp.api.users.dto.CreateGoalBundleRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/goal-instances")
@RequiredArgsConstructor
public class GoalInstanceController {

    private final GoalInstanceService service;

    @GetMapping
    public Object getAll() {
        return service.getAll();
    }

    @PostMapping("/{goalId}")
    public Object create(@PathVariable Long goalId, @RequestBody GoalInstance instance) {
        return service.create(goalId, instance);
    }

    /**
     * Creates a single Achievement -> Goal -> GoalInstance bundle for an entity.
     *
     * @param entityId The ID of the target entity
     * @param request  The goal bundle configuration payload
     * @return 200 OK with the created GoalInstance
     */
    @PostMapping("/entities/{entityId}")
    public ResponseEntity<GoalInstance> createEntityGoal(
            @PathVariable Long entityId,
            @RequestBody CreateEntityGoalRequest request) {
        return ResponseEntity.ok(service.createSingleEntityGoal(entityId, request));
    }

    /**
     * Bulk-creates multiple Achievement -> Goal -> GoalInstance bundles for an entity.
     *
     * @param entityId The ID of the target entity
     * @param requests List of goal bundle payloads
     * @return 200 OK with all created GoalInstance records
     */
    @PostMapping("/entities/{entityId}/bulk")
    public ResponseEntity<List<GoalInstance>> createMultipleEntityGoals(
            @PathVariable Long entityId,
            @RequestBody List<CreateEntityGoalRequest> requests) {
        return ResponseEntity.ok(service.createMultipleEntityGoals(entityId, requests));
    }
    /**
     * Creates a single Achievement -> Goal -> GoalInstance bundle for a group.
     *
     * @param groupId The ID of the target group
     * @param request The goal bundle configuration payload
     * @return 200 OK with the created GoalInstance
     */
    @PostMapping("/groups/{groupId}")
    public ResponseEntity<GoalInstance> createGroupGoal(
            @PathVariable Long groupId,
            @RequestBody CreateEntityGoalRequest request) {
        return ResponseEntity.ok(service.createSingleGroupGoal(groupId, request));
    }

    /**
     * Bulk-creates multiple Achievement -> Goal -> GoalInstance bundles for a group.
     *
     * @param groupId  The ID of the target group
     * @param requests List of goal bundle payloads
     * @return 200 OK with all created GoalInstance records
     */
    @PostMapping("/groups/{groupId}/bulk")
    public ResponseEntity<List<GoalInstance>> createMultipleGroupGoals(
            @PathVariable Long groupId,
            @RequestBody List<CreateEntityGoalRequest> requests) {
        return ResponseEntity.ok(service.createMultipleGroupGoals(groupId, requests));
    }
    /*
    Sample request
    {
  "existingAchievementId": null,
  "achievementTypeId": 1,
  "achievementName": "Crimson Tide 100K Walk",
  "achievementDescription": "Awarded for helping Alabama reach 100,000 community steps",
  "badge": "bama_100k_badge",
  "requiredSteps": 100000,
  "requiredDistance": null,
  "requiredCoins": null,

  "goalTypesId": 1,
  "goalTitle": "Walk 100,000 Steps Together",
  "goalDescription": "Community step challenge for Alabama fans",
  "goalLockDate": "2026-12-31T23:59:59",
  "metricType": "STEPS",

  "targetType": "STEPS",
  "stepsNeeded": 100000,
  "coinsNeeded": null,
  "startDate": "2026-12-11",
  "endDate": "2026-12-31",
  "pacingStatusId": 1
}

     */

    /**
     * Creates one or multiple Achievement -> Goal -> GoalInstance bundles
     * for either an Entity (set entityId) or a Group (set groupId).
     *
     * @param request Unified payload containing entityId or groupId and the list of goals
     * @return 200 OK with all created GoalInstance records
     */
    @PostMapping("/bundle")
    public ResponseEntity<List<GoalInstance>> createGoalBundles(
            @RequestBody CreateGoalBundleRequest request) {
        return ResponseEntity.ok(service.createGoalBundles(request));
    }

    /*
    Sample request
    {
  "entityId": 1,
  "groupId": null,
  "goals": [
    {
      "existingAchievementId": null,
      "achievementTypeId": 1,
      "achievementName": "Crimson Tide 100K Walk",
      "achievementDescription": "Helped Alabama reach 100,000 steps",
      "badge": "bama_100k_badge",
      "requiredSteps": null,
      "requiredDistance": null,
      "requiredCoins": null,
      "goalTypesId": 1,
      "goalTitle": "Walk 100,000 Steps Together",
      "goalDescription": "Community step challenge",
      "goalLockDate": "2026-12-31T23:59:59",
      "metricType": "STEPS",
      "targetType": "STEPS",
      "stepsNeeded": 100000,
      "coinsNeeded": null,
      "startDate": "2026-12-11",
      "endDate": "2026-12-31",
      "pacingStatusId": 1
    }
  ]
}

another smaple
{
  "entityId": 1,
  "groupId": null,
  "goals": [
    {
      "existingGoalId": 2,
      "targetType": "STEPS",
      "stepsNeeded": 100000,
      "coinsNeeded": null,
      "startDate": "2026-12-12",
      "endDate": "2026-12-31",
      "pacingStatusId": 1
    }
  ]
}

     */

}
