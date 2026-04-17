package com.example.demo.Entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "raw_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RawEvent {

    @Id
    private String id;                    // Scaleway event ID

    private String action;                // e.g. "iam:CreateApiKey"
    private String status;                // "success" | "failed" | "denied"
    private String eventType;             // "audit" | "authentication"
    private String principalId;           // user / service account ID
    private String principalType;         // "user" | "api_key"
    private String sourceIp;
    private String resourceType;          // e.g. "iam", "secret"
    private String resourceId;
    private String region;

    @Column(columnDefinition = "TEXT")
    private String rawJson;               // full event JSON for audit

    private Instant occurredAt;
    private Instant ingestedAt;

    private boolean processed;
}
