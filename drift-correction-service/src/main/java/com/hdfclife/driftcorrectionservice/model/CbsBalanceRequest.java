package com.hdfclife.driftcorrectionservice.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CbsBalanceRequest {
    private String accountId;
    private BigDecimal reportedBalance;
}
