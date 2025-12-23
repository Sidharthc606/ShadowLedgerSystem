Objective

Detect and correct drift between CBS balances and the shadow ledger.

Drift Calculation
drift = reported_balance - shadow_balance

Drift Classification

Positive drift indicates a missing credit

Negative drift indicates an incorrect debit

Complex mismatches are flagged for manual review

Automatic Correction Handling

For simple mismatches, a correction event is generated and published to Kafka topic transactions.corrections.

Example correction event:

{
"eventId": "CORR-A10-1",
"accountId": "A10",
"type": "credit",
"amount": 50
}

Manual Correction Endpoint
POST /correct/{accountId}

Safety Principles

Ledger is append-only

Historical events are never mutated

Every correction is auditable

Duplicate correction events are ignored