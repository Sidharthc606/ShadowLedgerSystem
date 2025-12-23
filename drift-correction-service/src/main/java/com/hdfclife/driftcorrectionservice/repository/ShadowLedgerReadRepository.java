package com.hdfclife.driftcorrectionservice.repository;

import com.hdfclife.driftcorrectionservice.entity.LedgerEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface ShadowLedgerReadRepository extends JpaRepository<LedgerEvent, Long> {

    @Query(value = """
        SELECT
            SUM(
                CASE
                    WHEN type = 'credit' THEN amount
                    WHEN type = 'debit' THEN -amount
                END
            )
        FROM ledger_events
        WHERE account_id = :accountId
    """, nativeQuery = true)
    BigDecimal getShadowBalance(@Param("accountId") String accountId);
}
