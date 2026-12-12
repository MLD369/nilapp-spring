package com.mldtech.nilapp.api.users.dto;

import java.util.List;

// For attaching one or multiple groups to one entity:
public record BulkAddGroupsToEntityRequest(List<Long> groupIds) {}
