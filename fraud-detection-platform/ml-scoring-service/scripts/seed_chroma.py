import os
import time

from ml_scoring.infrastructure.chroma_explainability import ChromaExplainability

host = os.getenv("CHROMA_HOST", "localhost")
port = int(os.getenv("CHROMA_PORT", "8000"))

cases = [
    {
        "case_id": "case-001",
        "label": "fraud",
        "features": {
            "account_age_days": 5.0,
            "amount": 12000.0,
            "country_mismatch": 1.0,
            "hour_of_day": 2.0,
            "merchant_category_code": 3.0,
            "tx_count_24h": 20.0,
        },
    },
    {
        "case_id": "case-002",
        "label": "legitimate",
        "features": {
            "account_age_days": 400.0,
            "amount": 45.0,
            "country_mismatch": 0.0,
            "hour_of_day": 14.0,
            "merchant_category_code": 1.0,
            "tx_count_24h": 2.0,
        },
    },
    {
        "case_id": "case-003",
        "label": "fraud",
        "features": {
            "account_age_days": 10.0,
            "amount": 800.0,
            "country_mismatch": 1.0,
            "hour_of_day": 23.0,
            "merchant_category_code": 4.0,
            "tx_count_24h": 18.0,
        },
    },
]

if __name__ == "__main__":
    for attempt in range(30):
        try:
            chroma = ChromaExplainability(host, port)
            chroma.seed_cases(cases)
            print("Chroma seeded")
            break
        except Exception as exc:
            print(f"Waiting for Chroma ({attempt + 1}/30): {exc}")
            time.sleep(2)
