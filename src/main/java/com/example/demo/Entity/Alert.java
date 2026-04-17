package com.example.demo.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "alerts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String ruleId;    
    private String type;     
     @Column(length = 1000)
    private String message;

    private String sourceIp;
    private Instant timestamp;

    private boolean resolved;        // e.g. "auth.brute_force"
    private String severity;             // "low" | "medium" | "high" | "critical"
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;

    private String userId;      
    private String resourceType;
    private String rawEventId;           // FK to RawEvent
    private Instant eventOccurredAt;
    private boolean remediationAvailable;

    @Column(columnDefinition = "TEXT")
    private String metadataJson;         // extra key-value context as JSON

    private String status;               // "open" | "remediated" | "dismissed"
    private Instant createdAt;
    private Instant updatedAt;
}
