from typing import Any

import chromadb

from ml_scoring.domain.models import Explanation, SimilarCase
from ml_scoring.domain.ports import VectorSearchPort


class ChromaExplainability(VectorSearchPort):
    COLLECTION = "fraud_cases"

    def __init__(self, host: str, port: int):
        self._client = chromadb.HttpClient(host=host, port=port)
        self._collection = self._client.get_or_create_collection(self.COLLECTION)

    def explain(self, feature_vector: dict[str, float]) -> Explanation:
        embedding = self._to_embedding(feature_vector)
        results = self._collection.query(
            query_embeddings=[embedding],
            n_results=3,
            include=["metadatas", "distances"],
        )
        cases: list[SimilarCase] = []
        ids = results.get("ids", [[]])[0]
        distances = results.get("distances", [[]])[0]
        metadatas = results.get("metadatas", [[]])[0]
        for case_id, distance, meta in zip(ids, distances, metadatas, strict=False):
            similarity = 1.0 / (1.0 + float(distance))
            label = (meta or {}).get("label", "unknown")
            cases.append(SimilarCase(case_id=case_id, similarity=similarity, label=label))
        return Explanation(similar_cases=cases)

    @staticmethod
    def _to_embedding(features: dict[str, float]) -> list[float]:
        keys = sorted(features.keys())
        return [float(features[k]) for k in keys]

    def seed_cases(self, cases: list[dict[str, Any]]) -> None:
        if not cases:
            return
        ids = [c["case_id"] for c in cases]
        embeddings = [self._to_embedding(c["features"]) for c in cases]
        metadatas = [{"label": c.get("label", "unknown")} for c in cases]
        self._collection.upsert(ids=ids, embeddings=embeddings, metadatas=metadatas)
