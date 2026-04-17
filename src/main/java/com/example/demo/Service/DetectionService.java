package com.example.demo.Service;

import java.time.Instant;
import java.util.*;

import org.springframework.stereotype.Service;

import com.example.demo.Entity.Alert;
import com.example.demo.Repository.AlertRepository;
import com.fasterxml.jackson.databind.JsonNode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DetectionService {

    private final AlertRepository alertRepository;

    // Track failed logins per user (in-memory for now)
    private final Map<String, List<Instant>> failedLoginMap = new HashMap<>();

    public void processEvents(List<JsonNode> events) {

        for (JsonNode event : events) {
            log.info("Processing {} events", events.size());
            log.info("Event: {}", event.toString());
            String userId = event.path("principal").path("id").asText();
            String ip = event.path("source_ip").asText();
            String method = event.path("method_name").asText();
            int status = event.path("status_code").asInt();
            Instant time = Instant.parse(event.path("recorded_at").asText());

            // -------------------------------
            // RULE 1: Failed login attempts
            // -------------------------------
            if (method.equalsIgnoreCase("Login") && status != 200) {

                failedLoginMap.putIfAbsent(userId, new ArrayList<>());
                failedLoginMap.get(userId).add(time);

                // Keep only last 5 mins
                failedLoginMap.get(userId).removeIf(t ->
                        t.isBefore(time.minusSeconds(300)));

                if (failedLoginMap.get(userId).size() >= 5) {
                    createAlert(userId, "FAILED_LOGIN",
                            "HIGH",
                            "Multiple failed login attempts",
                            ip, time);
                }
            }

            // -------------------------------
            // RULE 2: Permission denied
            // -------------------------------
            if (status == 403) {
                createAlert(userId, "FORBIDDEN_ACTION",
                        "MEDIUM",
                        "Permission denied action detected",
                        ip, time);
            }

            // -------------------------------
            // RULE 3: New IP detection
            // -------------------------------
            if (isNewIp(userId, ip)) {
                createAlert(userId, "NEW_IP_LOGIN",
                        "MEDIUM",
                        "Login from new IP: " + ip,
                        ip, time);
            }

            // -------------------------------
            // RULE 4: API Key creation
            // -------------------------------
            if (method.equalsIgnoreCase("CreateAPIKey")) {
                createAlert(userId, "API_KEY_CREATED",
                        "HIGH",
                        "New API key created",
                        ip, time);
            }

            // -------------------------------
            // RULE 5: API Key deletion
            // -------------------------------
            if (method.equalsIgnoreCase("DeleteAPIKey")) {
                createAlert(userId, "API_KEY_DELETED",
                        "HIGH",
                        "API key deleted",
                        ip, time);
            }
        }
    }

    private void createAlert(String userId, String type, String severity,
                             String message, String ip, Instant time) {

        Alert alert = Alert.builder()
                .userId(userId)
                .type(type)
                .severity(severity)
                .message(message)
                .sourceIp(ip)
                .timestamp(time)
                .resolved(false)
                .build();

        Alert saved = alertRepository.save(alert);
        log.error("🔥 ALERT SAVED ID: {}", saved.getId());
        log.warn("🚨 ALERT GENERATED: {}", message);
    }

    // Dummy IP tracking (can improve later using DB)
    private final Map<String, String> userLastIp = new HashMap<>();

    private boolean isNewIp(String userId, String ip) {
        if (!userLastIp.containsKey(userId)) {
            userLastIp.put(userId, ip);
            return false;
        }

        if (!userLastIp.get(userId).equals(ip)) {
            userLastIp.put(userId, ip);
            return true;
        }
        return false;
    }
}