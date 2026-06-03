#!/usr/bin/env python3
"""Produce sample transactions to transactions.raw for local demos."""

import json
import sys
import uuid
from datetime import datetime, timezone

from confluent_kafka import Producer

BOOTSTRAP = sys.argv[1] if len(sys.argv) > 1 else "localhost:9092"
TOPIC = "transactions.raw"

SAMPLES = [
    {
        "account_id": "acct-normal-001",
        "amount": 42.50,
        "issuer_country": "US",
        "card_country": "US",
        "ip_address": "10.0.0.5",
        "merchant_category": "retail",
    },
    {
        "account_id": "acct-fraud-001",
        "amount": 15000.0,
        "issuer_country": "US",
        "card_country": "RU",
        "ip_address": "203.0.113.50",
        "merchant_category": "gambling",
    },
    {
        "account_id": "acct-review-001",
        "amount": 8500.0,
        "issuer_country": "GB",
        "card_country": "FR",
        "ip_address": "10.0.0.9",
        "merchant_category": "travel",
    },
]


def main() -> None:
    producer = Producer({"bootstrap.servers": BOOTSTRAP})
    for sample in SAMPLES:
        tx_id = str(uuid.uuid4())
        payload = {
            "transaction_id": tx_id,
            "currency": "USD",
            "timestamp": datetime.now(timezone.utc).isoformat(),
            **sample,
        }
        producer.produce(
            TOPIC,
            key=tx_id.encode("utf-8"),
            value=json.dumps(payload).encode("utf-8"),
        )
        print(f"Produced {tx_id} for account {sample['account_id']}")
    producer.flush(10)
    print("Done")


if __name__ == "__main__":
    main()
