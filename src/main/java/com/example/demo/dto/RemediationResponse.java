package com.example.demo.dto;

import com.example.demo.Entity.Alert;
import com.example.demo.Entity.RemediationAction;

import java.util.Map;

public record RemediationResponse(
        Alert alertBefore,
        Alert alertAfter,
        Map<String, Object> preview,
        RemediationAction action) {
}
