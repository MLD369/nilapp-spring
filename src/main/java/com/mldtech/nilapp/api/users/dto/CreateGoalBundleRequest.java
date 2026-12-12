package com.mldtech.nilapp.api.users.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record CreateGoalBundleRequest(
        Long entityId,                  // Set this for an Entity goal (leave groupId null)
        Long groupId,                   // Set this for a Group goal (leave entityId null)
        List<GoalBundleItem> goals      // Pass 1 item for single creation, or multiple for bulk
) {
    public record GoalBundleItem(
            // Path 1: Reuse an existing Goal (already has its own Achievement)
            Long existingGoalId,

            // Path 2: Create a new Goal (only used when existingGoalId is null)
            Integer goalTypesId,
            String goalTitle,
            String goalDescription,
            LocalDateTime goalLockDate,
            String metricType,

            // Path 3: Reuse or create Achievement (only used when existingGoalId is null)
            Long existingAchievementId,
            Long achievementTypeId,
            String achievementName,
            String achievementDescription,
            String badge,
            Long requiredSteps,
            Long requiredDistance,
            Long requiredCoins,

            // GoalInstance fields (always used)
            String targetType,          // "STEPS" or "COINS" (falls back to Goal.metricType if omitted)
            Long stepsNeeded,
            Long coinsNeeded,
            LocalDate startDate,
            LocalDate endDate,
            int pacingStatusId
    ) {}
}
