class ScoreMerger:
    """Merges multiple model scores; MVP uses single model."""

    def merge(self, scores: list[float]) -> float:
        if not scores:
            return 0.0
        return max(0.0, min(1.0, scores[0]))
