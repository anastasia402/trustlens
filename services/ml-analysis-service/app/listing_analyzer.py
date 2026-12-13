from pathlib import Path
import math

import joblib
import numpy as np
import pandas as pd

from app.listing_features import extract_features

from app.statistics import (
    empirical_percentile,
    classify_risk,
    round_score
)


class ListingAnalyzer:

    def __init__(self, model_path: Path):
        artifact = joblib.load(model_path)

        self.model = artifact["model"]
        self.model_name = artifact["model_name"]
        self.model_version = artifact["model_version"]
        self.dataset_version = artifact["dataset_version"]
        self.scoring_method = artifact["scoring_method"]

        self.currency = artifact["currency"]

        self.reference_residuals = np.asarray(
            artifact["reference_residuals"],
            dtype=np.float64
        )

        self.reference_statistics = (
            artifact["reference_statistics"]
        )

        self.medium_threshold = artifact["medium_threshold"]
        self.high_threshold = artifact["high_threshold"]

        self.test_metrics = artifact["test_metrics"]

        if (
            len(self.reference_residuals) == 0
            or not np.isfinite(self.reference_residuals).all()
            or np.any(np.diff(self.reference_residuals) < 0)
        ):
            raise ValueError("Invalid reference distribution")

    def analyze(self, listing: dict) -> dict:

        currency = listing["currency"].upper()

        if currency != self.currency:
            raise ValueError(
                f"Unsupported currency: {currency}. "
                f"Expected {self.currency}."
            )

        actual_price = float(listing["price"])

        if not math.isfinite(actual_price) or actual_price <= 0:
            raise ValueError("Price must be finite and positive")

        condition = listing["condition"]

        if condition not in [1, 2, 3, 4, 5]:
            raise ValueError("Invalid item condition")

        raw_features = pd.DataFrame([{
            "name": listing["title"],
            "item_description": listing.get("description"),
            "category_name": listing.get("category"),
            "brand_name": listing.get("brand"),
            "item_condition_id": condition,
            "shipping": int(listing["shippingIncluded"])
        }])

        features = extract_features(raw_features)

        predicted_log_price = max(
            float(self.model.predict(features)[0]),
            0.0
        )

        predicted_price = math.expm1(
            predicted_log_price
        )

        actual_log_price = math.log1p(
            actual_price
        )

        signed_residual = (
            actual_log_price - predicted_log_price
        )

        absolute_residual = abs(signed_residual)

        percentile = empirical_percentile(
            absolute_residual,
            self.reference_residuals
        )

        score = round_score(percentile)

        risk_level = classify_risk(
            score,
            self.medium_threshold,
            self.high_threshold
        )

        if signed_residual > 0:
            direction = "ABOVE_EXPECTED"
        elif signed_residual < 0:
            direction = "BELOW_EXPECTED"
        else:
            direction = "MATCHES_EXPECTED"

        absolute_error = abs(
            actual_price - predicted_price
        )

        relative_error = (
            absolute_error / actual_price
        )

        details = (
            f"Observed price: {actual_price:.2f} USD. "
            f"Model estimate: {predicted_price:.2f} USD. "
            f"Residual percentile: {percentile:.4f}. "
            "This score measures price anomaly, "
            "not fraud probability."
        )

        return {
            "riskScore": score,
            "riskLevel": risk_level,
            "details": details,
            "scoringMethod": self.scoring_method,
            "modelVersion": self.model_version,
            "datasetVersion": self.dataset_version,
            "statisticalMetrics": {
                "actualPrice": actual_price,
                "predictedPrice": round(predicted_price, 4),
                "currency": currency,
                "absoluteError": round(absolute_error, 4),
                "relativeAbsoluteError": round(relative_error, 6),
                "signedLogResidual": round(signed_residual, 6),
                "absoluteLogResidual": round(absolute_residual, 6),
                "residualPercentile": percentile,
                "priceDirection": direction,
                "referenceSampleSize": len(
                    self.reference_residuals
                ),
                "referenceMean": self.reference_statistics["mean"],
                "referenceMedian": self.reference_statistics["median"],
                "referenceStandardDeviation": (
                    self.reference_statistics["standard_deviation"]
                ),
                "referenceP90": self.reference_statistics["p90"],
                "referenceP95": self.reference_statistics["p95"],
                "referenceP99": self.reference_statistics["p99"],
                "mediumThreshold": self.medium_threshold,
                "highThreshold": self.high_threshold,
                "modelTestMAE": self.test_metrics["mae"],
                "modelTestRMSE": self.test_metrics["rmse"],
                "modelTestRMSLE": self.test_metrics["rmsle"],
                "modelTestR2": self.test_metrics["r2"]
            }
        }
