package com.mldtech.nilapp.api.users.dto;

import lombok.Builder;

@Builder
public record AffiliationResponseDTO(
        Long affiliationId,
        String name,
        long entityCount,
        long groupCount,
        long userCount
) {}