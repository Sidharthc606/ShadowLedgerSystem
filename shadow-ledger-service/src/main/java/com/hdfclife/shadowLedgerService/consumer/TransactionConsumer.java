package com.hdfclife.shadowLedgerService.consumer;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransactionConsumer {

    private final LedgerService ledgerService;

    @KafkaListener(
            topics = {"transactions.raw", "transactions.corrections"},
            groupId = "shadow-ledger"
    )
    public void consume(EventMessage event) {
        ledgerService.processEvent(event);
    }
}
