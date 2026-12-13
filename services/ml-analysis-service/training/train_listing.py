from pathlib import Path
import json
import time

import joblib
import numpy as np
import pandas as pd

import matplotlib

matplotlib.use("Agg")

import matplotlib.pyplot as plt

from lightgbm import LGBMRegressor

from sklearn.compose import ColumnTransformer
from sklearn.preprocessing import (
    OneHotEncoder,
    OrdinalEncoder,
    StandardScaler
)
from sklearn.pipeline import Pipeline
from sklearn.dummy import DummyRegressor
from sklearn.linear_model import Ridge
from sklearn.model_selection import train_test_split

from sklearn.metrics import (
    mean_absolute_error,
    mean_squared_error,
    median_absolute_error,
    r2_score
)

from app.listing_features import (
    extract_features,
    CATEGORICAL_FEATURES,
    NUMERICAL_FEATURES
)


ROOT = Path(__file__).resolve().parents[1]

DATA_DIR = ROOT / "data/processed"
MODELS_DIR = ROOT / "models"
METRICS_DIR = ROOT / "reports/metrics"
FIGURES_DIR = ROOT / "reports/figures"

RANDOM_STATE = 42


def create_models():
    linear_preprocessor = ColumnTransformer([
        (
            "categorical",
            OneHotEncoder(
                handle_unknown="ignore",
                min_frequency=10,
                sparse_output=True,
                dtype=np.float32
            ),
            CATEGORICAL_FEATURES
        ),
        (
            "numerical",
            StandardScaler(),
            NUMERICAL_FEATURES
        )
    ], sparse_threshold=1.0)

    tree_preprocessor = ColumnTransformer([
        (
            "categorical",
            OrdinalEncoder(
                handle_unknown="use_encoded_value",
                unknown_value=-1,
                min_frequency=10,
                dtype=np.int32
            ),
            CATEGORICAL_FEATURES
        ),
        (
            "numerical",
            "passthrough",
            NUMERICAL_FEATURES
        )
    ])

    return {
        "median_baseline": DummyRegressor(
            strategy="median"
        ),

        "ridge_regression": Pipeline([
            ("preprocessor", linear_preprocessor),
            (
                "regressor",
                Ridge(
                    alpha=10.0,
                    solver="lsqr"
                )
            )
        ]),

        "lightgbm": Pipeline([
            ("preprocessor", tree_preprocessor),
            (
                "regressor",
                LGBMRegressor(
                    objective="regression",
                    n_estimators=400,
                    learning_rate=0.05,
                    num_leaves=31,
                    min_child_samples=30,
                    colsample_bytree=0.9,
                    random_state=RANDOM_STATE,
                    n_jobs=2,
                    deterministic=True,
                    force_col_wise=True,
                    verbosity=-1
                )
            )
        ])
    }


def predict_log_price(model, features):
    predictions = model.predict(features)

    return np.maximum(predictions, 0.0)


def evaluate(actual_prices, predicted_log_prices):
    predicted_prices = np.expm1(
        predicted_log_prices
    )

    actual_log_prices = np.log1p(
        actual_prices
    )

    return {
        "sample_size": int(len(actual_prices)),

        "mae": float(
            mean_absolute_error(
                actual_prices,
                predicted_prices
            )
        ),

        "rmse": float(
            np.sqrt(
                mean_squared_error(
                    actual_prices,
                    predicted_prices
                )
            )
        ),

        "rmsle": float(
            np.sqrt(
                mean_squared_error(
                    actual_log_prices,
                    predicted_log_prices
                )
            )
        ),

        "median_absolute_error": float(
            median_absolute_error(
                actual_prices,
                predicted_prices
            )
        ),

        "r2": float(
            r2_score(
                actual_prices,
                predicted_prices
            )
        ),

        "log_r2": float(
            r2_score(
                actual_log_prices,
                predicted_log_prices
            )
        )
    }


def residual_statistics(residuals):
    return {
        "sample_size": int(len(residuals)),
        "mean": float(np.mean(residuals)),
        "median": float(np.median(residuals)),
        "standard_deviation": float(
            np.std(residuals, ddof=1)
        ),
        "variance": float(
            np.var(residuals, ddof=1)
        ),
        "minimum": float(np.min(residuals)),
        "maximum": float(np.max(residuals)),
        "p90": float(np.quantile(residuals, 0.90)),
        "p95": float(np.quantile(residuals, 0.95)),
        "p99": float(np.quantile(residuals, 0.99))
    }


def save_figures(
    actual_prices,
    predicted_prices,
    reference_residuals,
    test_residuals
):
    # Actual vs predicted prices
    fig, ax = plt.subplots(figsize=(7, 7))

    ax.scatter(
        actual_prices,
        predicted_prices,
        alpha=0.15,
        s=5
    )

    maximum = max(
        actual_prices.max(),
        predicted_prices.max()
    )

    ax.plot(
        [0, maximum],
        [0, maximum],
        linestyle="--"
    )

    ax.set_xscale("symlog")
    ax.set_yscale("symlog")

    ax.set_xlabel("Actual Price (USD)")
    ax.set_ylabel("Predicted Price (USD)")
    ax.set_title("Actual vs Predicted Listing Prices")

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "listing_actual_vs_predicted.png",
        dpi=150
    )
    plt.close(fig)

    # Reference residual distribution
    fig, ax = plt.subplots(figsize=(9, 5))

    ax.hist(
        reference_residuals,
        bins=80,
        density=True,
        alpha=0.7
    )

    for percentile in [90, 95, 99]:
        threshold = np.percentile(
            reference_residuals,
            percentile
        )

        ax.axvline(
            threshold,
            linestyle="--",
            label=f"P{percentile}: {threshold:.3f}"
        )

    ax.set_title("Absolute Log Residual Distribution")
    ax.set_xlabel("Absolute Log Residual")
    ax.set_ylabel("Probability Density")
    ax.legend()

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "listing_residual_distribution.png",
        dpi=150
    )
    plt.close(fig)

    # Empirical cumulative distribution
    fig, ax = plt.subplots(figsize=(9, 5))

    sorted_residuals = np.sort(
        reference_residuals
    )

    cumulative_probability = (
        np.arange(1, len(sorted_residuals) + 1)
        / len(sorted_residuals)
    )

    ax.step(
        sorted_residuals,
        cumulative_probability,
        where="post"
    )

    ax.set_title("Empirical Residual Distribution")
    ax.set_xlabel("Absolute Log Residual")
    ax.set_ylabel("Cumulative Probability")

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "listing_residual_ecdf.png",
        dpi=150
    )
    plt.close(fig)

    # Compare reference and test residuals
    fig, ax = plt.subplots(figsize=(9, 5))

    bins = np.linspace(
        0,
        max(
            reference_residuals.max(),
            test_residuals.max()
        ),
        80
    )

    ax.hist(
        reference_residuals,
        bins=bins,
        density=True,
        alpha=0.5,
        label="Reference"
    )

    ax.hist(
        test_residuals,
        bins=bins,
        density=True,
        alpha=0.5,
        label="Test"
    )

    ax.set_title("Reference vs Test Residuals")
    ax.set_xlabel("Absolute Log Residual")
    ax.set_ylabel("Probability Density")
    ax.legend()

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "listing_residual_comparison.png",
        dpi=150
    )
    plt.close(fig)


def main():
    MODELS_DIR.mkdir(parents=True, exist_ok=True)
    METRICS_DIR.mkdir(parents=True, exist_ok=True)
    FIGURES_DIR.mkdir(parents=True, exist_ok=True)

    train = pd.read_csv(
        DATA_DIR / "listings_train.csv"
    )

    validation = pd.read_csv(
        DATA_DIR / "listings_validation.csv"
    )

    test = pd.read_csv(
        DATA_DIR / "listings_test.csv"
    )

    # Separate model selection from residual calibration.
    selection, reference = train_test_split(
        validation,
        test_size=0.5,
        random_state=RANDOM_STATE
    )

    x_train = extract_features(train)
    y_train = np.log1p(train["price"].to_numpy())

    x_selection = extract_features(selection)
    selection_prices = selection["price"].to_numpy()

    x_reference = extract_features(reference)
    reference_prices = reference["price"].to_numpy()

    x_test = extract_features(test)
    test_prices = test["price"].to_numpy()

    models = create_models()

    results = {}

    best_model = None
    best_model_name = None
    best_rmsle = float("inf")

    for name, model in models.items():
        print(f"\n=== TRAINING {name.upper()} ===")

        start = time.perf_counter()

        if name == "lightgbm":
            model.fit(
                x_train,
                y_train,
                regressor__categorical_feature=[
                    0, 1, 2
                ]
            )
        else:
            model.fit(x_train, y_train)

        training_seconds = (
            time.perf_counter() - start
        )

        predictions = predict_log_price(
            model,
            x_selection
        )

        metrics = evaluate(
            selection_prices,
            predictions
        )

        metrics["training_seconds"] = (
            training_seconds
        )

        results[name] = metrics

        print(json.dumps(metrics, indent=4))

        if metrics["rmsle"] < best_rmsle:
            best_rmsle = metrics["rmsle"]
            best_model = model
            best_model_name = name

    print("\n=== MODEL COMPARISON ===")
    print(pd.DataFrame(results).T.to_string())

    print("\nSelected model:", best_model_name)

    # Independent reference residuals
    reference_predictions = predict_log_price(
        best_model,
        x_reference
    )

    reference_residuals = np.abs(
        np.log1p(reference_prices)
        - reference_predictions
    )

    reference_residuals = np.sort(
        reference_residuals
    )

    statistics = residual_statistics(
        reference_residuals
    )

    print("\n=== REFERENCE RESIDUAL STATISTICS ===")
    print(json.dumps(statistics, indent=4))

    # Final evaluation on the untouched test set
    test_predictions = predict_log_price(
        best_model,
        x_test
    )

    test_metrics = evaluate(
        test_prices,
        test_predictions
    )

    print("\n=== FINAL TEST RESULTS ===")
    print(json.dumps(test_metrics, indent=4))

    test_residuals = np.abs(
        np.log1p(test_prices)
        - test_predictions
    )

    # Empirical percentile scores
    test_scores = (
        np.searchsorted(
            reference_residuals,
            test_residuals,
            side="right"
        )
        / len(reference_residuals)
        * 100
    )

    risk_distribution = {
        "low": int(np.sum(test_scores < 90)),
        "medium": int(np.sum(
            (test_scores >= 90)
            & (test_scores < 99)
        )),
        "high": int(np.sum(test_scores >= 99))
    }

    print("\n=== TEST ANOMALY DISTRIBUTION ===")
    print(json.dumps(risk_distribution, indent=4))

    save_figures(
        test_prices,
        np.expm1(test_predictions),
        reference_residuals,
        test_residuals
    )

    artifact = {
        "model": best_model,
        "model_name": best_model_name,
        "model_version": "listing-model-v1",
        "dataset_version": "mercari-sample-200k-v1",
        "scoring_method": "EMPIRICAL_RESIDUAL_PERCENTILE",
        "currency": "USD",
        "reference_residuals": reference_residuals,
        "reference_statistics": statistics,
        "medium_threshold": 90.0,
        "high_threshold": 99.0,
        "test_metrics": test_metrics
    }

    joblib.dump(
        artifact,
        MODELS_DIR / "listing_model.joblib",
        compress=3
    )

    report = {
        "random_state": RANDOM_STATE,
        "training_sample_size": len(train),
        "selection_sample_size": len(selection),
        "reference_sample_size": len(reference),
        "test_sample_size": len(test),
        "selection_metric": "rmsle",
        "validation_results": results,
        "selected_model": best_model_name,
        "reference_statistics": statistics,
        "test_metrics": test_metrics,
        "test_anomaly_distribution": risk_distribution,
        "risk_thresholds": {
            "medium": 90.0,
            "high": 99.0
        }
    }

    with open(
        METRICS_DIR / "listing_model_metrics.json",
        "w",
        encoding="utf-8"
    ) as file:
        json.dump(report, file, indent=4)

    print("\nListing model saved successfully.")


if __name__ == "__main__":
    main()
