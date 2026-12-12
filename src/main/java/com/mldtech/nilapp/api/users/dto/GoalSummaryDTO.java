package com.mldtech.nilapp.api.users.dto;

// GoalSummaryDTO.java
public record GoalSummaryDTO(
        Long goalId,
        String goalTitle,
        String description,
        String metricType,
        Long achievementId,
        String achievementName
) {}

