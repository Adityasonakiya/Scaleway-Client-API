package com.example.demo.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.Entity.Alert;
import com.example.demo.Entity.RemediationAction;
import com.example.demo.Repository.AlertRepository;
import com.example.demo.Repository.RemediationRepository;
import com.example.demo.ingestion.ScalewayClient;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class RemediationService {

    private final ScalewayClient scalewayClient;
    private final AlertRepository alertRepository;

    public String lockUser(Long alertId) {

        Alert alert = alertRepository.findById(alertId.toString())
                .orElseThrow();

        boolean success = scalewayClient.lockUser(alert.getUserId());

        if (success) {
            alert.setResolved(true);
            alertRepository.save(alert);
            return "User locked successfully";
        }

        return "Failed to lock user";
    }

    public String unlockUser(Long alertId) {

        Alert alert = alertRepository.findById(alertId.toString())
                .orElseThrow();

        boolean success = scalewayClient.unlockUser(alert.getUserId());

        if (success) {
            alert.setResolved(true);
            alertRepository.save(alert);
            return "User unlocked successfully";
        }

        return "Failed to unlock user";
    }
}