package com.example.demo.dto;

import com.example.demo.Entity.Alert;
import com.example.demo.Entity.RawEvent;
import com.example.demo.Entity.RemediationAction;

import java.util.List;
import java.util.Map;

public record AlertDetailResponse(
        Alert alert,
        RawEvent rawEvent,
        Map<String, Object> metadata,
        List<RemediationAction> remediationHistory) {
}
