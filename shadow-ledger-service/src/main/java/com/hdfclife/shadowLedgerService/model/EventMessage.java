package com.hdfclife.shadowLedgerService.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventMessage {

    private String eventId;
    private String accountId;
    private String type;
    private BigDecimal amount;
    private Long timestamp;
}
