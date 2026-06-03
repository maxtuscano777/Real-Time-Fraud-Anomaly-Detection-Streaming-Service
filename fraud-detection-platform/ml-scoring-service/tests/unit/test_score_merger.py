from ml_scoring.application.score_merger import ScoreMerger


def test_merge_single_score():
    assert ScoreMerger().merge([0.85]) == 0.85


def test_merge_clamps():
    assert ScoreMerger().merge([1.5]) == 1.0
