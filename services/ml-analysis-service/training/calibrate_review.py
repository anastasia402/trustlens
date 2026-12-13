from pathlib import Path
import json

import joblib
import numpy as np
import pandas as pd

import matplotlib

matplotlib.use("Agg")

import matplotlib.pyplot as plt

from sklearn.calibration import calibration_curve
from sklearn.metrics import precision_recall_curve


ROOT = Path(__file__).resolve().parents[1]

MODEL_PATH = ROOT / "models/review_model.joblib"
DATA_DIR = ROOT / "data/processed"
METRICS_DIR = ROOT / "reports/metrics"
FIGURES_DIR = ROOT / "reports/figures"

TARGET_PRECISION = 0.98
MIN_POSITIVE_PREDICTIONS = 100


def select_high_threshold(
    targets,
    probabilities,
    medium_threshold
):
    precision, recall, thresholds = (
        precision_recall_curve(
            targets,
            probabilities
        )
    )

    sorted_probabilities = np.sort(probabilities)

    positive_counts = (
        len(probabilities)
        - np.searchsorted(
            sorted_probabilities,
            thresholds,
            side="left"
        )
    )

    candidates = np.flatnonzero(
        (precision[:-1] >= TARGET_PRECISION)
        & (positive_counts >= MIN_POSITIVE_PREDICTIONS)
        & (thresholds > medium_threshold)
    )

    if len(candidates) == 0:
        raise ValueError(
            "No threshold satisfies the precision "
            "and sample size requirements."
        )

    best_index = candidates[
        np.argmax(recall[candidates])
    ]

    return float(thresholds[best_index])


def evaluate_threshold(
    targets,
    probabilities,
    threshold
):
    targets = np.asarray(targets)
    predicted = probabilities >= threshold

    tp = int(np.sum(predicted & (targets == 1)))
    fp = int(np.sum(predicted & (targets == 0)))
    fn = int(np.sum(~predicted & (targets == 1)))
    tn = int(np.sum(~predicted & (targets == 0)))

    return {
        "threshold": float(threshold),
        "sample_size": int(len(targets)),
        "positive_predictions": tp + fp,
        "true_positives": tp,
        "false_positives": fp,
        "false_negatives": fn,
        "true_negatives": tn,
        "precision": tp / (tp + fp) if tp + fp else 0,
        "recall": tp / (tp + fn) if tp + fn else 0,
        "false_positive_rate": (
            fp / (fp + tn) if fp + tn else 0
        )
    }


def risk_distribution(
    probabilities,
    medium_threshold,
    high_threshold
):
    return {
        "low": int(np.sum(
            probabilities < medium_threshold
        )),
        "medium": int(np.sum(
            (probabilities >= medium_threshold)
            & (probabilities < high_threshold)
        )),
        "high": int(np.sum(
            probabilities >= high_threshold
        ))
    }


def main():
    artifact = joblib.load(MODEL_PATH)

    model = artifact["model"]

    validation = pd.read_csv(
        DATA_DIR / "reviews_validation.csv"
    )

    test = pd.read_csv(
        DATA_DIR / "reviews_test.csv"
    )

    validation_probabilities = model.predict_proba(
        validation["text_"]
    )[:, 1]

    test_probabilities = model.predict_proba(
        test["text_"]
    )[:, 1]

    medium_threshold = float(artifact["threshold"])

    high_threshold = select_high_threshold(
        validation["target"],
        validation_probabilities,
        medium_threshold
    )

    validation_metrics = evaluate_threshold(
        validation["target"],
        validation_probabilities,
        high_threshold
    )

    test_metrics = evaluate_threshold(
        test["target"],
        test_probabilities,
        high_threshold
    )

    distribution = risk_distribution(
        test_probabilities,
        medium_threshold,
        high_threshold
    )

    # Reliability diagram
    observed, predicted = calibration_curve(
        test["target"],
        test_probabilities,
        n_bins=10,
        strategy="quantile"
    )

    fig, ax = plt.subplots(figsize=(7, 6))

    ax.plot(
        predicted,
        observed,
        marker="o",
        label="Calibrated Linear SVM"
    )

    ax.plot(
        [0, 1],
        [0, 1],
        linestyle="--",
        label="Perfect calibration"
    )

    ax.set_xlabel("Mean Predicted Probability")
    ax.set_ylabel("Observed Positive Proportion")
    ax.set_title("Review Model Calibration")
    ax.legend()

    fig.tight_layout()

    fig.savefig(
        FIGURES_DIR / "review_calibration_curve.png",
        dpi=150
    )

    plt.close(fig)

    report = {
        "target_precision": TARGET_PRECISION,
        "minimum_positive_predictions": (
            MIN_POSITIVE_PREDICTIONS
        ),
        "medium_threshold": medium_threshold,
        "high_threshold": high_threshold,
        "validation_high_threshold_metrics": (
            validation_metrics
        ),
        "test_high_threshold_metrics": test_metrics,
        "test_risk_distribution": distribution
    }

    artifact["medium_threshold"] = medium_threshold
    artifact["high_threshold"] = high_threshold
    artifact["high_threshold_metrics"] = test_metrics

    joblib.dump(
        artifact,
        MODEL_PATH,
        compress=3
    )

    with open(
        METRICS_DIR / "review_threshold_metrics.json",
        "w",
        encoding="utf-8"
    ) as file:
        json.dump(report, file, indent=4)

    print("\n=== REVIEW RISK THRESHOLDS ===")
    print(json.dumps(report, indent=4))

    print("\nReview thresholds saved successfully.")


if __name__ == "__main__":
    main()
