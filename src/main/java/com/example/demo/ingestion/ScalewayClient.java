package com.example.demo.ingestion;

import com.example.demo.config.AppConfig.ScalewayProperties;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScalewayClient {

    private final WebClient scalewayWebClient;
    private final ScalewayProperties props;

    public List<JsonNode> fetchAuditEvents(Instant since) {
        List<JsonNode> all = new ArrayList<>();
        String pageToken = null;

        do {
            try {
                var uri = "/audit-trail/v1alpha1/regions/" + props.getRegion() + "/events"
                        + "?organization_id=" + props.getOrgId()
                        + "&order_by=recorded_at_asc"
                        + (since != null ? "&recorded_after=" + since.toString() : "")
                        + (pageToken != null ? "&page_token=" + pageToken : "");

                JsonNode response = scalewayWebClient.get()
                        .uri(uri)
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block();

                response.path("events").forEach(all::add);

                JsonNode next = response.path("next_page_token");
                pageToken = (next.isMissingNode() || next.asText().isBlank()) ? null : next.asText();

            } catch (WebClientResponseException e) {
                log.error("Scaleway API error fetching audit events: HTTP {} - {}",
                        e.getStatusCode(), e.getResponseBodyAsString());
                break;
            } catch (Exception e) {
                log.error("Unexpected error fetching audit events", e);
                break;
            }
        } while (pageToken != null);

        log.info("Fetched {} audit events since {}", all.size(), since);

        List<String> alerts = detectAlerts(all);
        alerts.forEach(alert -> log.warn("ALERT: {}", alert));

        return all;
    }

    public List<String> detectAlerts(List<JsonNode> events) {
        List<String> alerts = new ArrayList<>();

        Map<String, Integer> failedAttempts = new HashMap<>();
        Map<String, Set<String>> userIps = new HashMap<>();

        for (JsonNode event : events) {

            String method = event.path("method_name").asText();
            int status = event.path("status_code").asInt();
            String user = event.path("principal").path("id").asText();
            String ip = event.path("source_ip").asText();

            // 🔴 Rule 1: Failed login spike (status != 200)
            if (status != 200) {
                failedAttempts.put(user, failedAttempts.getOrDefault(user, 0) + 1);

                if (failedAttempts.get(user) > 3) {
                    alerts.add("HIGH: Multiple failed attempts by user " + user);
                }
            }

            // 🟠 Rule 2: Credential/API key creation
            if (method.contains("CreateAPIKey")) {
                alerts.add("HIGH: API Key created by user " + user);
            }

            // 🔴 Rule 3: Credential deletion
            if (method.contains("DeleteAPIKey")) {
                alerts.add("HIGH: API Key deleted by user " + user);
            }

            // 🟡 Rule 4: New IP detection
            if (!ip.isBlank()) {
                userIps.putIfAbsent(user, new HashSet<>());

                if (!userIps.get(user).contains(ip)) {
                    alerts.add("MEDIUM: New IP " + ip + " used by user " + user);
                    userIps.get(user).add(ip);
                }
            }

            // 🟣 Rule 5: Suspicious IAM activity
            if (method.contains("Create") || method.contains("Delete")) {
                alerts.add("INFO: Sensitive action " + method + " by user " + user);
            }
        }

        return alerts;
    }

    /**
     * Locks a Scaleway IAM user.
     */
    public boolean lockUser(String userId) {
        return callUserAction(userId, "lock");
    }

    /**
     * Unlocks a Scaleway IAM user.
     */
    public boolean unlockUser(String userId) {
        return callUserAction(userId, "unlock");
    }

    private boolean callUserAction(String userId, String action) {
        try {
            scalewayWebClient.post()
                    .uri("/iam/v1alpha1/users/{userId}/{action}", userId, action)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();
            log.info("Successfully called {} on user {}", action, userId);
            return true;
        } catch (WebClientResponseException e) {
            log.error("Failed to {} user {}: HTTP {} - {}",
                    action, userId, e.getStatusCode(), e.getResponseBodyAsString());
            return false;
        } catch (Exception e) {
            log.error("Unexpected error calling {} on user {}", action, userId, e);
            return false;
        }
    }
}