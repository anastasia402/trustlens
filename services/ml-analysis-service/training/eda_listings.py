from pathlib import Path
from collections import Counter
import json

import matplotlib

matplotlib.use("Agg")

import matplotlib.pyplot as plt
import numpy as np
import pandas as pd


ROOT = Path(__file__).resolve().parents[1]

DATA_PATH = ROOT / "data/raw/train.tsv"
FIGURES_DIR = ROOT / "reports/figures"
METRICS_DIR = ROOT / "reports/metrics"

CHUNK_SIZE = 50_000


def main():
    FIGURES_DIR.mkdir(parents=True, exist_ok=True)
    METRICS_DIR.mkdir(parents=True, exist_ok=True)

    total_rows = 0
    missing_values = Counter()
    category_counts = Counter()
    condition_counts = Counter()
    shipping_counts = Counter()

    non_positive_prices = 0
    missing_prices = 0

    price_chunks = []

    for chunk in pd.read_csv(
        DATA_PATH,
        sep="\t",
        chunksize=CHUNK_SIZE
    ):
        total_rows += len(chunk)

        missing_values.update(
            chunk.isna().sum().to_dict()
        )

        prices = chunk["price"]

        missing_prices += int(prices.isna().sum())

        non_positive_prices += int(
            (prices <= 0).sum()
        )

        valid_prices = prices[
            prices.notna()
            & np.isfinite(prices)
            & (prices > 0)
        ]

        price_chunks.append(
            valid_prices.to_numpy(dtype=np.float64)
        )

        categories = (
            chunk["category_name"]
            .fillna("Unknown")
            .str.split("/")
            .str[0]
        )

        category_counts.update(
            categories.value_counts().to_dict()
        )

        condition_counts.update(
            chunk["item_condition_id"]
            .value_counts()
            .to_dict()
        )

        shipping_counts.update(
            chunk["shipping"]
            .value_counts()
            .to_dict()
        )

    prices = pd.Series(
        np.concatenate(price_chunks),
        name="price"
    )

    log_prices = np.log1p(prices)

    q1 = float(prices.quantile(0.25))
    q3 = float(prices.quantile(0.75))
    iqr = q3 - q1

    lower_fence = q1 - 1.5 * iqr
    upper_fence = q3 + 1.5 * iqr

    outlier_count = int(
        (
            (prices < lower_fence)
            | (prices > upper_fence)
        ).sum()
    )

    statistics = {
        "sample_size": int(len(prices)),
        "mean": float(prices.mean()),
        "median": float(prices.median()),
        "standard_deviation": float(prices.std()),
        "variance": float(prices.var()),
        "minimum": float(prices.min()),
        "maximum": float(prices.max()),
        "q1": q1,
        "q3": q3,
        "iqr": iqr,
        "percentile_95": float(prices.quantile(0.95)),
        "percentile_99": float(prices.quantile(0.99)),
        "skewness": float(prices.skew()),
        "kurtosis": float(prices.kurt()),
        "log_price_skewness": float(log_prices.skew()),
        "lower_iqr_fence": lower_fence,
        "upper_iqr_fence": upper_fence,
        "iqr_outlier_count": outlier_count,
        "iqr_outlier_proportion": (
            outlier_count / len(prices)
        )
    }

    print("\n=== DATASET OVERVIEW ===")
    print("Total rows:", total_rows)
    print("Valid positive prices:", len(prices))
    print("Non-positive prices:", non_positive_prices)
    print("Missing prices:", missing_prices)

    print("\n=== MISSING VALUES ===")
    print(pd.Series(dict(missing_values)))

    print("\n=== PRICE STATISTICS ===")
    print(json.dumps(statistics, indent=4))

    print("\n=== CATEGORY DISTRIBUTION ===")
    print(pd.Series(dict(category_counts)).sort_values(
        ascending=False
    ))

    print("\n=== CONDITION DISTRIBUTION ===")
    print(pd.Series(dict(condition_counts)).sort_index())

    print("\n=== SHIPPING DISTRIBUTION ===")
    print(pd.Series(dict(shipping_counts)).sort_index())

    # Full price distribution
    fig, ax = plt.subplots(figsize=(9, 5))

    ax.hist(prices, bins=100)
    ax.set_title("Listing Price Distribution")
    ax.set_xlabel("Price (USD)")
    ax.set_ylabel("Frequency")

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "listing_price_distribution.png",
        dpi=150
    )
    plt.close(fig)

    # Central 99% of the price distribution
    p99 = prices.quantile(0.99)

    fig, ax = plt.subplots(figsize=(9, 5))

    ax.hist(prices[prices <= p99], bins=80)
    ax.set_title("Listing Price Distribution - Below P99")
    ax.set_xlabel("Price (USD)")
    ax.set_ylabel("Frequency")

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "listing_price_p99.png",
        dpi=150
    )
    plt.close(fig)

    # Log-transformed price distribution
    fig, ax = plt.subplots(figsize=(9, 5))

    ax.hist(log_prices, bins=100)
    ax.set_title("Log-Transformed Price Distribution")
    ax.set_xlabel("log(1 + price)")
    ax.set_ylabel("Frequency")

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "listing_log_price_distribution.png",
        dpi=150
    )
    plt.close(fig)

    # Category distribution
    fig, ax = plt.subplots(figsize=(10, 6))

    pd.Series(dict(category_counts)).sort_values().plot(
        kind="barh",
        ax=ax
    )

    ax.set_title("Listing Category Distribution")
    ax.set_xlabel("Number of Listings")

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "listing_category_distribution.png",
        dpi=150
    )
    plt.close(fig)

    metrics = {
        "dataset": "mercari-price-suggestion",
        "currency": "USD",
        "total_rows": total_rows,
        "missing_values": dict(missing_values),
        "non_positive_prices": non_positive_prices,
        "missing_prices": missing_prices,
        "price_statistics": statistics,
        "category_distribution": dict(category_counts),
        "condition_distribution": {
            str(k): int(v)
            for k, v in condition_counts.items()
        },
        "shipping_distribution": {
            str(k): int(v)
            for k, v in shipping_counts.items()
        }
    }

    with open(
        METRICS_DIR / "listing_eda.json",
        "w",
        encoding="utf-8"
    ) as file:
        json.dump(metrics, file, indent=4)

    print("\nListing EDA completed successfully.")


if __name__ == "__main__":
    main()
