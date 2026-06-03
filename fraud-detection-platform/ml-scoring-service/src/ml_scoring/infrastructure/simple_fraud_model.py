from pathlib import Path

import joblib
import numpy as np
from sklearn.ensemble import RandomForestClassifier

from ml_scoring.application.feature_builder import FEATURE_NAMES
from ml_scoring.domain.ports import ModelScoringPort


class SimpleFraudModel(ModelScoringPort):
    def __init__(self, model: RandomForestClassifier):
        self._model = model

    @classmethod
    def load(cls, path: Path) -> "SimpleFraudModel":
        model = joblib.load(path)
        return cls(model)

    def score(self, features: list[float]) -> float:
        proba = self._model.predict_proba(np.array([features]))[0]
        # class 1 = fraud
        if len(proba) > 1:
            return float(proba[1])
        return float(proba[0])


def train_and_save(data_path: Path, model_path: Path) -> None:
    import pandas as pd

    df = pd.read_csv(data_path)
    X = df[FEATURE_NAMES]
    y = df["is_fraud"]
    model = RandomForestClassifier(n_estimators=50, random_state=42, max_depth=6)
    model.fit(X, y)
    model_path.parent.mkdir(parents=True, exist_ok=True)
    joblib.dump(model, model_path)
