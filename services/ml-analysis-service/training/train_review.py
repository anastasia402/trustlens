from pathlib import Path
import json
import time

import joblib
import pandas as pd
import numpy as np

import matplotlib

matplotlib.use("Agg")

import matplotlib.pyplot as plt

from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.naive_bayes import MultinomialNB
from sklearn.svm import LinearSVC
from sklearn.calibration import CalibratedClassifierCV
from sklearn.pipeline import Pipeline

from sklearn.metrics import (
    accuracy_score,
    precision_score,
    recall_score,
    f1_score,
    roc_auc_score,
    average_precision_score,
    confusion_matrix,
    ConfusionMatrixDisplay,
    brier_score_loss,
    log_loss,
    precision_recall_curve,
    RocCurveDisplay,
    PrecisionRecallDisplay
)


ROOT = Path(__file__).resolve().parents[1]

DATA_DIR = ROOT / "data/processed"
MODELS_DIR = ROOT / "models"
METRICS_DIR = ROOT / "reports/metrics"
FIGURES_DIR = ROOT / "reports/figures"

RANDOM_STATE = 42


def create_pipeline(classifier):
    return Pipeline([
        (
            "tfidf",
            TfidfVectorizer(
                lowercase=True,
                ngram_range=(1, 2),
                min_df=3,
                max_features=50000,
                sublinear_tf=True,
                dtype=np.float32
            )
        ),
        ("classifier", classifier)
    ])


def evaluate(y_true, probabilities, threshold=0.5):
    predictions = (
        probabilities >= threshold
    ).astype(int)

    return {
        "sample_size": int(len(y_true)),
        "threshold": float(threshold),
        "accuracy": float(
            accuracy_score(y_true, predictions)
        ),
        "precision": float(
            precision_score(
                y_true, predictions, zero_division=0
            )
        ),
        "recall": float(
            recall_score(
                y_true, predictions, zero_division=0
            )
        ),
        "f1": float(
            f1_score(
                y_true, predictions, zero_division=0
            )
        ),
        "roc_auc": float(
            roc_auc_score(y_true, probabilities)
        ),
        "average_precision": float(
            average_precision_score(
                y_true, probabilities
            )
        ),
        "brier_score": float(
            brier_score_loss(y_true, probabilities)
        ),
        "log_loss": float(
            log_loss(y_true, probabilities)
        ),
        "confusion_matrix": confusion_matrix(
            y_true, predictions, labels=[0, 1]
        ).tolist()
    }


def select_threshold(y_true, probabilities):
    precision, recall, thresholds = (
        precision_recall_curve(
            y_true, probabilities
        )
    )

    f1_scores = np.divide(
        2 * precision[:-1] * recall[:-1],
        precision[:-1] + recall[:-1],
        out=np.zeros_like(precision[:-1]),
        where=(
            precision[:-1] + recall[:-1]
        ) != 0
    )

    best_index = np.argmax(f1_scores)

    return float(thresholds[best_index])


def save_evaluation_figures(
    y_true,
    probabilities,
    threshold
):
    predictions = (
        probabilities >= threshold
    ).astype(int)

    fig, ax = plt.subplots(figsize=(6, 5))

    ConfusionMatrixDisplay.from_predictions(
        y_true,
        predictions,
        display_labels=["OR", "CG"],
        cmap="Blues",
        ax=ax
    )

    ax.set_title("Review Classification - Confusion Matrix")

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "review_confusion_matrix.png",
        dpi=150
    )
    plt.close(fig)

    fig, ax = plt.subplots(figsize=(7, 5))

    RocCurveDisplay.from_predictions(
        y_true,
        probabilities,
        ax=ax
    )

    ax.plot([0, 1], [0, 1], linestyle="--")
    ax.set_title("Review Classification - ROC Curve")

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "review_roc_curve.png",
        dpi=150
    )
    plt.close(fig)

    fig, ax = plt.subplots(figsize=(7, 5))

    PrecisionRecallDisplay.from_predictions(
        y_true,
        probabilities,
        ax=ax
    )

    ax.set_title("Review Classification - Precision-Recall")

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "review_precision_recall.png",
        dpi=150
    )
    plt.close(fig)


def main():
    MODELS_DIR.mkdir(parents=True, exist_ok=True)
    METRICS_DIR.mkdir(parents=True, exist_ok=True)
    FIGURES_DIR.mkdir(parents=True, exist_ok=True)

    train = pd.read_csv(
        DATA_DIR / "reviews_train.csv"
    )

    validation = pd.read_csv(
        DATA_DIR / "reviews_validation.csv"
    )

    test = pd.read_csv(
        DATA_DIR / "reviews_test.csv"
    )

    x_train = train["text_"]
    y_train = train["target"]

    x_validation = validation["text_"]
    y_validation = validation["target"]

    x_test = test["text_"]
    y_test = test["target"]

    classifiers = {
        "naive_bayes": MultinomialNB(),

        "logistic_regression": LogisticRegression(
            max_iter=1000,
            random_state=RANDOM_STATE
        ),

        "linear_svm": LinearSVC(
            random_state=RANDOM_STATE,
            max_iter=5000
        )
    }

    results = {}

    best_model = None
    best_model_name = None
    best_threshold = None
    best_f1 = -1.0

    for name, classifier in classifiers.items():
        print(f"\n=== TRAINING {name.upper()} ===")

        pipeline = create_pipeline(classifier)

        model = CalibratedClassifierCV(
            estimator=pipeline,
            method="sigmoid",
            cv=3,
            n_jobs=1,
            ensemble=False
        )

        start = time.perf_counter()

        model.fit(x_train, y_train)

        training_seconds = (
            time.perf_counter() - start
        )

        probabilities = model.predict_proba(
            x_validation
        )[:, 1]

        threshold = select_threshold(
            y_validation,
            probabilities
        )

        metrics = evaluate(
            y_validation,
            probabilities,
            threshold
        )

        metrics["training_seconds"] = (
            training_seconds
        )

        results[name] = metrics

        print(
            json.dumps(metrics, indent=4)
        )

        if metrics["f1"] > best_f1:
            best_f1 = metrics["f1"]
            best_model = model
            best_model_name = name
            best_threshold = threshold

    print("\n=== MODEL COMPARISON ===")

    comparison = pd.DataFrame(results).T

    print(
        comparison[
            [
                "accuracy",
                "precision",
                "recall",
                "f1",
                "roc_auc",
                "average_precision",
                "brier_score",
                "training_seconds"
            ]
        ].to_string()
    )

    print("\nSelected model:", best_model_name)
    print("Selected threshold:", best_threshold)

    # Evaluate only the selected model
    # on the independent test dataset.
    test_probabilities = best_model.predict_proba(
        x_test
    )[:, 1]

    test_metrics = evaluate(
        y_test,
        test_probabilities,
        best_threshold
    )

    print("\n=== FINAL TEST RESULTS ===")
    print(json.dumps(test_metrics, indent=4))

    save_evaluation_figures(
        y_test,
        test_probabilities,
        best_threshold
    )

    artifact = {
        "model": best_model,
        "model_name": best_model_name,
        "model_version": "review-model-v1",
        "dataset_version": "salminen-fake-reviews-v1",
        "scoring_method": "CALIBRATED_CG_PROBABILITY",
        "threshold": best_threshold,
        "positive_class": "CG",
        "negative_class": "OR",
        "test_metrics": test_metrics
    }

    joblib.dump(
        artifact,
        MODELS_DIR / "review_model.joblib",
        compress=3
    )

    report = {
        "random_state": RANDOM_STATE,
        "training_sample_size": len(train),
        "validation_sample_size": len(validation),
        "test_sample_size": len(test),
        "validation_results": results,
        "selected_model": best_model_name,
        "selected_threshold": best_threshold,
        "test_metrics": test_metrics
    }

    with open(
        METRICS_DIR / "review_model_metrics.json",
        "w",
        encoding="utf-8"
    ) as file:
        json.dump(report, file, indent=4)

    print("\nReview model saved successfully.")


if __name__ == "__main__":
    main()
