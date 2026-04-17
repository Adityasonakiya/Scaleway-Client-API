package com.example.demo.ingestion;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class IngestionScheduler {

    private final ScalewayClient scalewayClient;

    private Instant lastRun = Instant.now().minusSeconds(3600);

    @Scheduled(fixedDelayString = "${sentinel.poll-interval-seconds:60}000")
    public void poll() {
        List<JsonNode> events = scalewayClient.fetchAuditEvents(lastRun);

        lastRun = Instant.now();
    }
}