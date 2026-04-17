package com.example.demo.Controller;

import lombok.RequiredArgsConstructor;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.Entity.Alert;
import com.example.demo.Repository.AlertRepository;
import com.example.demo.Service.AlertService;
import com.example.demo.dto.AlertDetailResponse;
import com.example.demo.dto.AlertSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;
    private final AlertRepository alertRepository;

    @GetMapping
    public Page<Alert> getAlerts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return alertRepository.findAll(pageable);
    }

    @GetMapping("/summary")
    public AlertSummaryResponse summary() {
        return alertService.getSummary();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertDetailResponse> getById(@PathVariable String id) {
        return alertService.getDetail(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
