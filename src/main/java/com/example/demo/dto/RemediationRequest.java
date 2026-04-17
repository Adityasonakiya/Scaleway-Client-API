package com.example.demo.dto;

import jakarta.validation.constraints.AssertTrue;

public record RemediationRequest(
        @AssertTrue(message = "Remediation must be explicitly confirmed")
        boolean confirmed,
        String notes) {
}
