package com.hdfclife.eventservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class EventRequest {

    @NotBlank
    private String eventId;

    @NotBlank
    private String accountId;

    @NotBlank
    @Pattern(regexp = "credit|debit")
    private String type;

    @Positive
    private BigDecimal amount;

    @NotNull
    private Long timestamp;
}
