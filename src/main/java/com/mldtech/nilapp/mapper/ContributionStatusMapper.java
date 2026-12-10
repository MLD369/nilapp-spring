package com.mldtech.nilapp.mapper;

public class ContributionStatusMapper {
    public Long mapStatusToId(String status) {
        if (status == null || status.isBlank() || status.equalsIgnoreCase("ALL")) {
            return null;
        }
        return switch (status.trim().toUpperCase()) {
            case "PENDING" -> 1L;
            case "VERIFIED" -> 2L;
            case "PAID" -> 3L;
            case "REJECTED" -> 4L;
            case "ALLOCATED" -> 5L;
            default -> throw new IllegalArgumentException("Invalid status: " + status);
        };
    }
}
