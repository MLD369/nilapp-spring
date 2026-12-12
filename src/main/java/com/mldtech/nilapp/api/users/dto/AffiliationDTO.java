package com.mldtech.nilapp.api.users.dto;

public record AffiliationDTO(
        Long affiliationId,
        String name,
        String description,
        Long affiliationTypeId,
        String affiliationTypeName
) {}
