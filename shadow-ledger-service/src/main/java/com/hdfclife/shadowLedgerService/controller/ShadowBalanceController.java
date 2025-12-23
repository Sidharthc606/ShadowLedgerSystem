package com.hdfclife.shadowLedgerService.controller;

import com.hdfclife.shadowLedgerService.dto.ShadowBalanceResponse;
import com.hdfclife.shadowLedgerService.repository.LedgerEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/accounts")
public class ShadowBalanceController {

    private final LedgerEventRepository repository;

    @GetMapping("/{accountId}/shadow-balance")
    public ShadowBalanceResponse getBalance(@PathVariable String accountId) {

        BigDecimal balance = Optional.ofNullable(repository.computeBalance(accountId))
                .orElse(BigDecimal.ZERO);
        String lastEvent = repository.findLastEventId(accountId);

        return new ShadowBalanceResponse(accountId, balance, lastEvent);
    }
}
