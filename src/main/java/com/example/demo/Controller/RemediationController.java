package com.example.demo.Controller;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.example.demo.Entity.Alert;
import com.example.demo.Repository.AlertRepository;
import com.example.demo.Service.RemediationService;
import com.example.demo.ingestion.ScalewayClient;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/remediation")
@RequiredArgsConstructor
public class RemediationController {

    private final ScalewayClient scalewayClient;
    private final AlertRepository alertRepository;

    @PostMapping("/lock/{userId}")
    public String lockUser(@PathVariable String userId) {

        List<Alert> alerts = alertRepository.findByUserId(userId);

        alerts.forEach(a -> a.setResolved(true));
        alertRepository.saveAll(alerts);

        return "User locked (simulated)";
    }

    @PostMapping("/unlock/{userId}")
    public String unlockUser(@PathVariable String userId) {

        List<Alert> alerts = alertRepository.findByUserId(userId);

        alerts.forEach(a -> a.setResolved(false));
        alertRepository.saveAll(alerts);

        return "User unlocked (simulated)";
    }
}