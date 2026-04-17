package com.example.demo.Repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.Entity.RemediationAction;

import java.util.List;

public interface RemediationRepository extends JpaRepository<RemediationAction, String> {
    List<RemediationAction> findByAlertIdOrderByPerformedAtDesc(String alertId);
}