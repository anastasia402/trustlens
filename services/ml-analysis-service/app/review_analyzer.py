from pathlib import Path
import re
import math

import joblib

from app.statistics import (
    classify_risk,
    round_score
)


class ReviewAnalyzer:

    def __init__(self, model_path: Path):
        artifact = joblib.load(model_path)

        self.model = artifact["model"]
        self.model_name = artifact["model_name"]
        self.model_version = artifact["model_version"]
        self.dataset_version = artifact["dataset_version"]
        self.scoring_method = artifact["scoring_method"]

        self.medium_threshold = artifact["medium_threshold"]
        self.high_threshold = artifact["high_threshold"]

        self.test_metrics = artifact["test_metrics"]

        self.high_threshold_metrics = (
            artifact["high_threshold_metrics"]
        )

    def analyze(self, review: dict) -> dict:

        text = review["text"]

        if not isinstance(text, str) or not text.strip():
            raise ValueError("Review text must not be empty")

        text = re.sub(r"\s+", " ", text.strip())

        probability = float(
            self.model.predict_proba([text])[0, 1]
        )

        if not math.isfinite(probability):
            raise ValueError("Invalid model probability")

        score = round_score(probability * 100)

        risk_level = classify_risk(
            probability * 100,
            self.medium_threshold * 100,
            self.high_threshold * 100
        )

        predicted_class = (
            "CG"
            if probability >= self.medium_threshold
            else "OR"
        )

        details = (
            f"Estimated CG probability: "
            f"{probability:.4f}. "
            f"Predicted class: {predicted_class}. "
            "The model estimates similarity to "
            "computer-generated reviews in its "
            "training distribution, not actual "
            "marketplace fraud probability."
        )

        return {
            "riskScore": score,
            "riskLevel": risk_level,
            "details": details,
            "scoringMethod": self.scoring_method,
            "modelVersion": self.model_version,
            "datasetVersion": self.dataset_version,
            "statisticalMetrics": {
                "computerGeneratedProbability": probability,
                "originalReviewProbability": 1 - probability,
                "predictedClass": predicted_class,
                "characterCount": len(text),
                "wordCount": len(text.split()),
                "mediumThreshold": self.medium_threshold,
                "highThreshold": self.high_threshold,
                "modelTestSampleSize": (
                    self.test_metrics["sample_size"]
                ),
                "modelTestAccuracy": (
                    self.test_metrics["accuracy"]
                ),
                "modelTestPrecision": (
                    self.test_metrics["precision"]
                ),
                "modelTestRecall": (
                    self.test_metrics["recall"]
                ),
                "modelTestF1": self.test_metrics["f1"],
                "modelTestRocAuc": (
                    self.test_metrics["roc_auc"]
                ),
                "modelTestBrierScore": (
                    self.test_metrics["brier_score"]
                ),
                "highThresholdTestPrecision": (
                    self.high_threshold_metrics["precision"]
                ),
                "highThresholdTestRecall": (
                    self.high_threshold_metrics["recall"]
                ),
                "highThresholdTestPositivePredictions": (
                    self.high_threshold_metrics[
                        "positive_predictions"
                    ]
                )
            }
        }
