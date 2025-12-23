#!/bin/bash
set -e

echo "🚀 Starting Shadow Ledger System acceptance checks..."

BASE_URL=http://localhost:8080
USER_TOKEN=${USER_TOKEN:-"REPLACE_WITH_USER_JWT"}
AUDITOR_TOKEN=${AUDITOR_TOKEN:-"REPLACE_WITH_AUDITOR_JWT"}
ADMIN_TOKEN=${ADMIN_TOKEN:-"REPLACE_WITH_ADMIN_JWT"}

echo "✅ Checking API Gateway health"
curl -sf $BASE_URL/actuator/health | grep UP

echo "✅ Posting valid event"
curl -sf -X POST $BASE_URL/events \
  -H "Authorization: Bearer $USER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "E1001",
    "accountId": "A10",
    "type": "credit",
    "amount": 500,
    "timestamp": 1735561800000
  }'

echo "✅ Posting duplicate event (should be rejected)"
curl -s -o /dev/null -w "%{http_code}\n" \
  -X POST $BASE_URL/events \
  -H "Authorization: Bearer $USER_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "E1001",
    "accountId": "A10",
    "type": "credit",
    "amount": 500,
    "timestamp": 1735561800000
  }'

echo "✅ Fetching shadow balance"
curl -sf \
  -H "Authorization: Bearer $USER_TOKEN" \
  $BASE_URL/accounts/A10/shadow-balance

echo "✅ Running drift check"
curl -sf -X POST $BASE_URL/drift-check \
  -H "Authorization: Bearer $AUDITOR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '[
    { "accountId": "A10", "reportedBalance": 450 }
  ]'

echo "✅ Manual correction"
curl -sf -X POST $BASE_URL/correct/A10 \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json"

echo "🎉 Acceptance checks completed successfully!"
