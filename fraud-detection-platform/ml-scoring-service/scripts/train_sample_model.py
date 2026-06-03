from pathlib import Path

from ml_scoring.infrastructure.simple_fraud_model import train_and_save

ROOT = Path(__file__).resolve().parents[1]
data = ROOT / "data" / "sample_transactions.csv"
model = ROOT / "models" / "fraud_rf.joblib"

if __name__ == "__main__":
    train_and_save(data, model)
    print(f"Model saved to {model}")
