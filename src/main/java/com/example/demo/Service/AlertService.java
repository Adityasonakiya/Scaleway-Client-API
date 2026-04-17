package com.example.demo.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.example.demo.Entity.Alert;
import com.example.demo.Entity.RawEvent;
import com.example.demo.Entity.RemediationAction;
import com.example.demo.Repository.AlertRepository;
import com.example.demo.Repository.RawEventRepository;
import com.example.demo.Repository.RemediationRepository;
import com.example.demo.dto.AlertDetailResponse;
import com.example.demo.dto.AlertSummaryResponse;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepo;
    private final RawEventRepository rawEventRepo;
    private final RemediationRepository remediationRepo;
    private final ObjectMapper objectMapper;

    public List<Alert> getAllAlerts() {
        return alertRepo.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Alert> getById(String id) {
        return alertRepo.findById(id);
    }

    public List<Alert> getByStatus(String status) {
        return alertRepo.findByStatus(status);
    }

    public Optional<AlertDetailResponse> getDetail(String id) {
        return alertRepo.findById(id).map(alert -> {
            RawEvent rawEvent = alert.getRawEventId() == null
                    ? null
                    : rawEventRepo.findById(alert.getRawEventId()).orElse(null);
            List<RemediationAction> history = remediationRepo.findByAlertIdOrderByPerformedAtDesc(id);
            return new AlertDetailResponse(alert, rawEvent, parseMetadata(alert.getMetadataJson()), history);
        });
    }

    public AlertSummaryResponse getSummary() {
        List<Alert> alerts = alertRepo.findAll();
        long open = alerts.stream().filter(a -> "open".equalsIgnoreCase(a.getStatus())).count();
        long high = alerts.stream()
                .filter(a -> "high".equalsIgnoreCase(a.getSeverity()) || "critical".equalsIgnoreCase(a.getSeverity()))
                .count();
        long critical = alerts.stream().filter(a -> "critical".equalsIgnoreCase(a.getSeverity())).count();
        return new AlertSummaryResponse(alerts.size(), open, high, critical);
    }

    private Map<String, Object> parseMetadata(String metadataJson) {
        if (metadataJson == null || metadataJson.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(metadataJson, new TypeReference<>() {});
        } catch (Exception ex) {
            return Map.of("raw", metadataJson);
        }
    }
}
