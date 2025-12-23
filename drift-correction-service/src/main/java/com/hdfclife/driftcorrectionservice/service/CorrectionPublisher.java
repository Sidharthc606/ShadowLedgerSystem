package com.hdfclife.driftcorrectionservice.service;

import com.hdfclife.driftcorrectionservice.model.CorrectionEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CorrectionPublisher {
    private final KafkaTemplate<String, CorrectionEvent> kafkaTemplate;

    public void publish(CorrectionEvent event) {
        kafkaTemplate.send("transactions.corrections", event.getAccountId(), event);
    }
}
