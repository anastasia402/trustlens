from pathlib import Path
import json

import pandas as pd
from sklearn.model_selection import train_test_split


ROOT = Path(__file__).resolve().parents[1]

DATA_PATH = ROOT / "data/raw/fake_reviews_dataset.csv"
OUTPUT_DIR = ROOT / "data/processed"
METRICS_DIR = ROOT / "reports/metrics"

RANDOM_STATE = 42


def main():
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    METRICS_DIR.mkdir(parents=True, exist_ok=True)

    df = pd.read_csv(DATA_PATH)

    original_size = len(df)

    df = df.dropna(
        subset=["category", "rating", "label", "text_"]
    ).copy()

    df = df[df["label"].isin(["CG", "OR"])]
    df = df[df["rating"].between(1, 5)]

    # Normalize text for duplicate detection
    df["text_"] = (
        df["text_"]
        .astype(str)
        .str.strip()
        .str.replace(r"\s+", " ", regex=True)
    )

    df = df[df["text_"].ne("")].copy()

    df["normalized_text"] = df["text_"].str.casefold()

    # Identify identical texts with conflicting labels
    label_counts = (
        df.groupby("normalized_text")["label"]
        .nunique()
    )

    conflicting_texts = label_counts[
        label_counts > 1
    ].index

    conflicting_rows = int(
        df["normalized_text"]
        .isin(conflicting_texts)
        .sum()
    )

    df = df[
        ~df["normalized_text"].isin(conflicting_texts)
    ].copy()

    # Remove remaining duplicate texts
    before_deduplication = len(df)

    df = df.drop_duplicates(
        subset=["normalized_text"]
    ).copy()

    duplicate_rows_removed = (
        before_deduplication - len(df)
    )

    df = df.drop(columns=["normalized_text"])

    # Binary target
    # 0 = Original Review
    # 1 = Computer Generated
    df["target"] = df["label"].map({
        "OR": 0,
        "CG": 1
    })

    train, temporary = train_test_split(
        df,
        test_size=0.30,
        random_state=RANDOM_STATE,
        stratify=df["target"]
    )

    validation, test = train_test_split(
        temporary,
        test_size=0.50,
        random_state=RANDOM_STATE,
        stratify=temporary["target"]
    )

    datasets = {
        "train": train,
        "validation": validation,
        "test": test
    }

    print("\n=== DATA CLEANING ===")
    print("Original sample size:", original_size)
    print("Conflicting rows removed:", conflicting_rows)
    print("Duplicate rows removed:", duplicate_rows_removed)
    print("Final sample size:", len(df))

    metrics = {
        "original_sample_size": original_size,
        "final_sample_size": len(df),
        "conflicting_rows_removed": conflicting_rows,
        "duplicate_rows_removed": duplicate_rows_removed,
        "random_state": RANDOM_STATE,
        "splits": {}
    }

    print("\n=== DATASET SPLITS ===")

    for name, dataset in datasets.items():

        dataset.to_csv(
            OUTPUT_DIR / f"reviews_{name}.csv",
            index=False
        )

        counts = dataset["label"].value_counts()
        proportions = dataset["label"].value_counts(
            normalize=True
        )

        metrics["splits"][name] = {
            "sample_size": len(dataset),
            "class_counts": counts.to_dict(),
            "class_proportions": proportions.to_dict()
        }

        print(f"\n{name.upper()}")
        print("Sample size:", len(dataset))
        print(counts)
        print(proportions)

    # Verify that identical texts cannot appear
    # in multiple datasets
    train_texts = set(train["text_"].str.casefold())
    validation_texts = set(
        validation["text_"].str.casefold()
    )
    test_texts = set(test["text_"].str.casefold())

    assert train_texts.isdisjoint(validation_texts)
    assert train_texts.isdisjoint(test_texts)
    assert validation_texts.isdisjoint(test_texts)

    print("\nDuplicate text leakage check: PASSED")

    with open(
        METRICS_DIR / "review_preprocessing.json",
        "w",
        encoding="utf-8"
    ) as file:
        json.dump(metrics, file, indent=4)

    print("\nPreprocessing completed successfully.")


if __name__ == "__main__":
    main()
