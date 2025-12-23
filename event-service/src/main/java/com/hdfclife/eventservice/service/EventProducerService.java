package com.hdfclife.eventservice.service;

import com.hdfclife.eventservice.entity.EventEntity;
import com.hdfclife.eventservice.exception.DuplicateEventException;
import com.hdfclife.eventservice.kafka.KafkaTopics;
import com.hdfclife.eventservice.model.EventRequest;
import com.hdfclife.eventservice.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final EventRepository repository;

    @Transactional
    public void publish(EventRequest request) {

        if (repository.existsByEventId(request.getEventId())) {
            throw new DuplicateEventException("Duplicate eventId: " + request.getEventId());
        }

        EventEntity entity = new EventEntity();
        BeanUtils.copyProperties(request, entity);
        repository.save(entity);

        kafkaTemplate.send(
                KafkaTopics.TRANSACTIONS_RAW,
                request.getEventId(),
                request
        );
    }
}
