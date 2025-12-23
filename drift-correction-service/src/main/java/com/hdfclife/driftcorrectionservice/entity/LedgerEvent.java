package com.hdfclife.driftcorrectionservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(
        name = "ledger_events",
        uniqueConstraints = @UniqueConstraint(columnNames = "event_id")
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LedgerEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, updatable = false)
    private String eventId;

    @Column(name = "account_id", nullable = false, updatable = false)
    private String accountId;

    @Column(nullable = false, updatable = false)
    private String type;

    @Column(nullable = false, updatable = false)
    private BigDecimal amount;

    @Column(name = "event_timestamp", nullable = false, updatable = false)
    private Long eventTimestamp;
}

