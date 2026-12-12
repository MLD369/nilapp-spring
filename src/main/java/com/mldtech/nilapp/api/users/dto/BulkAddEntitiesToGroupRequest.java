package com.mldtech.nilapp.api.users.dto;

import java.util.List;

// For attaching multiple entities to one group:
public record BulkAddEntitiesToGroupRequest(List<Long> entityIds) {}
