package com.mldtech.nilapp.api.users.dto;

// CreateEntityRequest.java
public record CreateEntityRequest(
        String name,
        String abbreviation,
        String associatedSchool,
        Long entityTypesId,
        Boolean isActive,
        String primaryColor,
        String secondaryColor,
        String sportingAffiliations,
        String taxId
) {}

