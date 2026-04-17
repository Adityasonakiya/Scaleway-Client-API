package com.example.demo.dto;

public record AlertSummaryResponse(
        long totalAlerts,
        long openAlerts,
        long highSeverityAlerts,
        long criticalAlerts) {
}
