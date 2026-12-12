package com.mldtech.nilapp.api.users.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CreateEntityGoalRequest(
        // 1. Achievement fields (pass existingAchievementId OR fill out the new badge fields)
        Long existingAchievementId,
        Long achievementTypeId,
        String achievementName,
        String achievementDescription,
        String badge,
        Long requiredSteps,
        Long requiredDistance,
        Long requiredCoins,

        // 2. Goal fields
        int goalTypesId,
        String goalTitle,
        String goalDescription,
        LocalDateTime goalLockDate,
        String metricType,          // e.g., "STEPS" or "COINS"

        // 3. GoalInstance fields
        String targetType,          // "STEPS" or "COINS"
        Long stepsNeeded,
        Long coinsNeeded,
        LocalDate startDate,
        LocalDate endDate,
        int pacingStatusId
) {}
