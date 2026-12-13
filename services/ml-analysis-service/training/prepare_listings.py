from pathlib import Path
import json

import numpy as np
import pandas as pd

from sklearn.model_selection import train_test_split


ROOT = Path(__file__).resolve().parents[1]

DATA_PATH = ROOT / "data/raw/train.tsv"
OUTPUT_DIR = ROOT / "data/processed"
METRICS_DIR = ROOT / "reports/metrics"

RANDOM_STATE = 42
CHUNK_SIZE = 50_000
SAMPLE_SIZE = 200_000


def load_sample():
    rng = np.random.default_rng(RANDOM_STATE)

    sample = pd.DataFrame()

    total_rows = 0
    valid_rows = 0

    for chunk in pd.read_csv(
        DATA_PATH,
        sep="\t",
        chunksize=CHUNK_SIZE
    ):
        total_rows += len(chunk)

        chunk = chunk[
            chunk["price"].notna()
            & np.isfinite(chunk["price"])
            & (chunk["price"] > 0)
        ].copy()

        valid_rows += len(chunk)

        # Assign an independent random priority
        # to each valid observation.
        chunk["_priority"] = rng.random(len(chunk))

        sample = pd.concat(
            [sample, chunk],
            ignore_index=True
        )

        if len(sample) > SAMPLE_SIZE:
            sample = sample.nsmallest(
                SAMPLE_SIZE,
                "_priority"
            )

    sample = sample.drop(
        columns=["_priority"]
    ).reset_index(drop=True)

    return sample, total_rows, valid_rows


def price_statistics(df):
    prices = df["price"]

    return {
        "sample_size": int(len(df)),
        "mean": float(prices.mean()),
        "median": float(prices.median()),
        "standard_deviation": float(prices.std()),
        "variance": float(prices.var()),
        "minimum": float(prices.min()),
        "maximum": float(prices.max()),
        "q1": float(prices.quantile(0.25)),
        "q3": float(prices.quantile(0.75)),
        "percentile_95": float(prices.quantile(0.95)),
        "percentile_99": float(prices.quantile(0.99)),
        "skewness": float(prices.skew())
    }


def main():
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    METRICS_DIR.mkdir(parents=True, exist_ok=True)

    print("Sampling Mercari dataset...")

    df, total_rows, valid_rows = load_sample()

    print("\n=== SAMPLING RESULTS ===")
    print("Total rows:", total_rows)
    print("Valid rows:", valid_rows)
    print("Excluded rows:", total_rows - valid_rows)
    print("Sample size:", len(df))

    df["category_name"] = (
        df["category_name"].fillna("Unknown")
    )

    df["brand_name"] = (
        df["brand_name"].fillna("Unknown")
    )

    df["item_description"] = (
        df["item_description"].fillna("")
    )

    df["name"] = df["name"].fillna("")

    df["log_price"] = np.log1p(df["price"])

    # Price bins preserve the distribution
    # of inexpensive and expensive products.
    df["price_bin"] = pd.qcut(
        df["price"],
        q=10,
        labels=False,
        duplicates="drop"
    )

    train, temporary = train_test_split(
        df,
        test_size=0.30,
        random_state=RANDOM_STATE,
        stratify=df["price_bin"]
    )

    validation, test = train_test_split(
        temporary,
        test_size=0.50,
        random_state=RANDOM_STATE,
        stratify=temporary["price_bin"]
    )

    datasets = {
        "train": train,
        "validation": validation,
        "test": test
    }

    report = {
        "dataset": "mercari-price-suggestion",
        "currency": "USD",
        "random_state": RANDOM_STATE,
        "total_rows": total_rows,
        "valid_rows": valid_rows,
        "excluded_rows": total_rows - valid_rows,
        "sampling_method": "uniform_random_priority",
        "sample_size": len(df),
        "sampling_fraction": len(df) / valid_rows,
        "sample_statistics": price_statistics(df),
        "splits": {}
    }

    print("\n=== SAMPLE STATISTICS ===")
    print(json.dumps(
        report["sample_statistics"],
        indent=4
    ))

    for name, dataset in datasets.items():

        dataset = dataset.drop(
            columns=["price_bin"]
        )

        dataset.to_csv(
            OUTPUT_DIR / f"listings_{name}.csv",
            index=False
        )

        statistics = price_statistics(dataset)

        report["splits"][name] = statistics

        print(f"\n=== {name.upper()} ===")
        print(json.dumps(statistics, indent=4))

    train_ids = set(train["train_id"])
    validation_ids = set(validation["train_id"])
    test_ids = set(test["train_id"])

    assert train_ids.isdisjoint(validation_ids)
    assert train_ids.isdisjoint(test_ids)
    assert validation_ids.isdisjoint(test_ids)

    print("\nListing ID leakage check: PASSED")

    with open(
        METRICS_DIR / "listing_preprocessing.json",
        "w",
        encoding="utf-8"
    ) as file:
        json.dump(report, file, indent=4)

    print("\nListing preprocessing completed successfully.")


if __name__ == "__main__":
    main()
