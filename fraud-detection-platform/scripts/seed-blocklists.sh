#!/bin/sh
set -e
REDIS_HOST="${REDIS_HOST:-redis}"
echo "Seeding blocklists in $REDIS_HOST"
redis-cli -h "$REDIS_HOST" SADD blocklist:accounts acct-fraud-001 acct-fraud-002
redis-cli -h "$REDIS_HOST" SADD blocklist:ips 203.0.113.50 198.51.100.99
echo "Blocklists seeded"
