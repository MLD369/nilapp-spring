package com.mldtech.nilapp.api.users.dto;

import java.util.List;

public record BulkAddAffiliationsRequest(List<Long> affiliationIds) {}

