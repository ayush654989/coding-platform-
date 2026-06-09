package com.codemastery.platform.dto;

public record StatsResponse(
        long totalProblems,
        long totalSubmissions,
        long acceptedSubmissions,
        double acceptanceRate
) {
}
