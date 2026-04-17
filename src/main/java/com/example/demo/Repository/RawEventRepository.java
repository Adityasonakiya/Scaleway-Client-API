package com.example.demo.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.Entity.RawEvent;

import java.util.List;

public interface RawEventRepository extends JpaRepository<RawEvent, String> {
    List<RawEvent> findByProcessedFalseOrderByOccurredAtAsc();
    List<RawEvent> findByPrincipalIdOrderByOccurredAtDesc(String principalId);
    boolean existsById(String id);
    RawEvent findTopByOrderByOccurredAtDesc();  // used to determine "last seen" cursor
}