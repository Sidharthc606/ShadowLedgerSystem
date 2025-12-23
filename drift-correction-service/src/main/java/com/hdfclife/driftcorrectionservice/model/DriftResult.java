package com.hdfclife.driftcorrectionservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class DriftResult {
    private String accountId;
    private BigDecimal reportedBalance;
    private BigDecimal shadowBalance;
    private String driftType;
}
