package com.example.demo.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.Entity.Alert;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, String> {
    List<Alert> findAllByOrderByCreatedAtDesc();

    List<Alert> findByStatus(String status);

    List<Alert> findBySeverityAndStatus(String severity, String status);

    boolean existsByRuleIdAndRawEventId(String ruleId, String rawEventId);

    List<Alert> findByUserId(String userId);

    List<Alert> findByUserIdAndResolvedFalse(String userId);
}
