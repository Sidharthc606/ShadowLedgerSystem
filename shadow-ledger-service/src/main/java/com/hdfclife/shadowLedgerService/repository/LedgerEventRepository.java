package com.hdfclife.shadowLedgerService.repository;

import com.hdfclife.shadowLedgerService.entity.LedgerEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface LedgerEventRepository extends JpaRepository<LedgerEvent,Long> {

    @Query(value = """
    SELECT balance FROM (
        SELECT
            event_id,
            SUM(
                CASE
                    WHEN type = 'credit' THEN amount
                    WHEN type = 'debit' THEN -amount
                END
            ) OVER (
                PARTITION BY account_id
                ORDER BY event_timestamp, event_id
                ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW
            ) AS balance
        FROM ledger_events
        WHERE account_id = :accountId
    ) t
    ORDER BY balance DESC
    LIMIT 1
""", nativeQuery = true)
    BigDecimal computeBalance(@Param("accountId") String accountId);

    @Query(value = """
        SELECT event_id
        FROM ledger_events
        WHERE account_id = :accountId
        ORDER BY event_timestamp DESC, event_id DESC
        LIMIT 1
    """, nativeQuery = true)
    String findLastEventId(@Param("accountId") String accountId);
}
