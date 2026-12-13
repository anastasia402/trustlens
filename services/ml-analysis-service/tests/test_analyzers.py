from pathlib import Path

import numpy as np
import pytest

from app.listing_analyzer import ListingAnalyzer
from app.review_analyzer import ReviewAnalyzer


MODELS = Path(__file__).resolve().parents[1] / "models"


@pytest.fixture(scope="module")
def listing_analyzer():
    return ListingAnalyzer(
        MODELS / "listing_model.joblib"
    )


@pytest.fixture(scope="module")
def review_analyzer():
    return ReviewAnalyzer(
        MODELS / "review_model.joblib"
    )


@pytest.fixture
def listing():
    return {
        "title": "Apple iPhone 12 64GB",
        "description": "Used phone in good condition",
        "category": "Electronics/Cell Phones & Accessories/Cell Phones",
        "brand": "Apple",
        "condition": 3,
        "shippingIncluded": True,
        "currency": "USD",
        "price": 150.0
    }


def test_listing_score(listing_analyzer, listing):
    result = listing_analyzer.analyze(listing)

    assert 0 <= result["riskScore"] <= 100

    assert result["riskLevel"] in {
        "LOW", "MEDIUM", "HIGH"
    }

    assert result["scoringMethod"] == (
        "EMPIRICAL_RESIDUAL_PERCENTILE"
    )


def test_listing_statistical_metrics(
    listing_analyzer, listing
):
    result = listing_analyzer.analyze(listing)
    metrics = result["statisticalMetrics"]

    assert metrics["referenceSampleSize"] == 15000
    assert metrics["actualPrice"] == 150.0
    assert metrics["predictedPrice"] >= 0

    assert metrics["absoluteError"] == pytest.approx(
        abs(
            metrics["actualPrice"]
            - metrics["predictedPrice"]
        ),
        abs=0.001
    )

    assert metrics["absoluteLogResidual"] >= 0


def test_listing_deterministic(
    listing_analyzer, listing
):
    first = listing_analyzer.analyze(listing)
    second = listing_analyzer.analyze(listing)

    assert first == second


def test_listing_unsupported_currency(
    listing_analyzer, listing
):
    listing["currency"] = "EUR"

    with pytest.raises(ValueError):
        listing_analyzer.analyze(listing)


def test_listing_invalid_price(
    listing_analyzer, listing
):
    listing["price"] = -10

    with pytest.raises(ValueError):
        listing_analyzer.analyze(listing)


def test_review_score(review_analyzer):
    result = review_analyzer.analyze({
        "text": "The product arrived yesterday."
    })

    assert 0 <= result["riskScore"] <= 100

    assert result["scoringMethod"] == (
        "CALIBRATED_CG_PROBABILITY"
    )


def test_review_probabilities(review_analyzer):
    result = review_analyzer.analyze({
        "text": "The product arrived yesterday."
    })

    metrics = result["statisticalMetrics"]

    cg = metrics["computerGeneratedProbability"]
    original = metrics["originalReviewProbability"]

    assert 0 <= cg <= 1
    assert 0 <= original <= 1
    assert np.isclose(cg + original, 1)


def test_review_deterministic(review_analyzer):
    review = {
        "text": "The product arrived yesterday."
    }

    assert review_analyzer.analyze(review) == (
        review_analyzer.analyze(review)
    )


@pytest.mark.parametrize("text", ["", "   "])
def test_empty_review(review_analyzer, text):
    with pytest.raises(ValueError):
        review_analyzer.analyze({"text": text})
