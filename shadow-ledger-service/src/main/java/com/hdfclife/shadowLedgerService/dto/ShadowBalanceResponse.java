package com.hdfclife.shadowLedgerService.dto;

import java.math.BigDecimal;

public record ShadowBalanceResponse(
        String accountId,
        BigDecimal balance,
        String lastEvent
) {}