import numpy as np
import pytest

from app.statistics import (
    empirical_percentile,
    classify_risk,
    round_score
)


@pytest.mark.parametrize(
    "value, expected",
    [
        (0.0, 0.0),
        (1.0, 20.0),
        (3.0, 60.0),
        (3.5, 60.0),
        (5.0, 100.0),
        (10.0, 100.0),
    ]
)
def test_empirical_percentile(value, expected):
    reference = np.array([1, 2, 3, 4, 5])

    assert empirical_percentile(
        value, reference
    ) == pytest.approx(expected)


def test_empty_reference():
    with pytest.raises(ValueError):
        empirical_percentile(1.0, np.array([]))


def test_non_finite_residual():
    with pytest.raises(ValueError):
        empirical_percentile(
            float("nan"),
            np.array([1, 2, 3])
        )


@pytest.mark.parametrize(
    "score, expected",
    [
        (0, "LOW"),
        (89.99, "LOW"),
        (90, "MEDIUM"),
        (98.99, "MEDIUM"),
        (99, "HIGH"),
        (100, "HIGH"),
    ]
)
def test_listing_risk_classification(score, expected):
    assert classify_risk(
        score, 90, 99
    ) == expected


@pytest.mark.parametrize("score", [-1, 101])
def test_invalid_score(score):
    with pytest.raises(ValueError):
        classify_risk(score, 90, 99)


def test_invalid_thresholds():
    with pytest.raises(ValueError):
        classify_risk(50, 90, 80)


@pytest.mark.parametrize(
    "value, expected",
    [
        (99.686666, 99.69),
        (19.574, 19.57),
        (50.125, 50.13),
        (100.0, 100.0),
    ]
)
def test_round_score(value, expected):
    assert round_score(value) == expected
