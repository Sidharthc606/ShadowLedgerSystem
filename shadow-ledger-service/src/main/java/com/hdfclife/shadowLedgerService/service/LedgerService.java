package com.hdfclife.shadowLedgerService.service;

import com.hdfclife.shadowLedgerService.entity.LedgerEvent;
import com.hdfclife.shadowLedgerService.repository.LedgerEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class LedgerService {

    private final LedgerEventRepository repository;

    @Transactional
    public void processEvent(EventMessage event) {

        if (repository.existsByEventId(event.getEventId())) {
            return; // idempotent
        }

        LedgerEvent entity = new LedgerEvent();
        entity.setEventId(event.getEventId());
        entity.setAccountId(event.getAccountId());
        entity.setType(event.getType());
        entity.setAmount(event.getAmount());
        entity.setEventTimestamp(event.getTimestamp());

        repository.save(entity);

        validateNonNegativeBalance(event.getAccountId());
    }

    private void validateNonNegativeBalance(String accountId) {
        BigDecimal balance = repository.computeBalance(accountId);
        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Negative balance detected");
        }
    }
}
