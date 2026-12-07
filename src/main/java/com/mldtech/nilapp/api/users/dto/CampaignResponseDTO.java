package com.mldtech.nilapp.api.users.dto;

import lombok.Builder;

@Builder
public record CampaignResponseDTO(
        Long campaignId,
        String title,
        long entityCount,
        long groupCount,
        long userCount
) {}