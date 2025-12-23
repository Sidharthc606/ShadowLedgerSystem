package com.hdfclife.eventservice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "events", uniqueConstraints = {
        @UniqueConstraint(columnNames = "eventId")
})
@Data
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String eventId;
    private String accountId;
    private String type;
    private BigDecimal amount;
    private Long timestamp;
}
