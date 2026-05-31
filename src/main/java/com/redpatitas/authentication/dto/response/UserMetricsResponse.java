package com.redpatitas.authentication.dto.response;

public record UserMetricsResponse(
        long totalUsers,
        long totalActive,
        long totalBlocked,
        long totalDeactivated
) {}
