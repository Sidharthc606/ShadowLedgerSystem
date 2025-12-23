package com.hdfclife.eventservice.repository;

import com.hdfclife.eventservice.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<EventEntity, Long> {
    boolean existsByEventId(String eventId);
}