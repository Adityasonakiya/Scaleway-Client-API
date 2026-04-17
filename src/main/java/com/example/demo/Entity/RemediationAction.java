package com.example.demo.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "remediation_actions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RemediationAction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String alertId;
    private String actionType;           // "lock_user" | "unlock_user"
    private String targetUserId;
    private String performedBy;          // analyst identifier from request header
    private String result;               // "success" | "failed"
    @Column(columnDefinition = "TEXT")
    private String notes;
    private Instant performedAt;
}