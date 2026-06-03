from pathlib import Path

import pytest

from ml_scoring.application.feature_builder import FEATURE_NAMES
from ml_scoring.infrastructure.simple_fraud_model import SimpleFraudModel, train_and_save


@pytest.fixture
def model_path(tmp_path: Path) -> Path:
    data = Path(__file__).resolve().parents[2] / "data" / "sample_transactions.csv"
    out = tmp_path / "model.joblib"
    train_and_save(data, out)
    return out


def test_model_scores(model_path: Path):
    model = SimpleFraudModel.load(model_path)
    features = [50.0, 12.0, 1.0, 365.0, 2.0, 0.0]
    assert len(features) == len(FEATURE_NAMES)
    score = model.score(features)
    assert 0.0 <= score <= 1.0
