package com.hdfclife.driftcorrectionservice.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CorrectionEvent {
    private String eventId;
    private String accountId;
    private String type; // credit | debit
    private BigDecimal amount;
    private long timestamp;
}
