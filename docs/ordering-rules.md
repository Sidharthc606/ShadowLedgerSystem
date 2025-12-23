Event Ordering Rules
Objective

Ensure deterministic and reproducible account balances regardless of Kafka message arrival order.

Ordering Strategy

Events are ordered using two fields in ascending order:

event_timestamp

event_id

This guarantees deterministic ordering even when multiple events share the same timestamp.

SQL Window Function Logic
SUM(
CASE
WHEN type = 'credit' THEN amount
WHEN type = 'debit' THEN -amount
END
) OVER (
PARTITION BY account_id
ORDER BY event_timestamp, event_id
ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW
)

Guarantees

Deterministic ledger replay

Correct shadow balance computation

Safe reprocessing of Kafka events

Strong auditability