from pathlib import Path
import json

import matplotlib

matplotlib.use("Agg")

import matplotlib.pyplot as plt
import pandas as pd


ROOT = Path(__file__).resolve().parents[1]

DATA_PATH = ROOT / "data/raw/fake_reviews_dataset.csv"
FIGURES_DIR = ROOT / "reports/figures"
METRICS_DIR = ROOT / "reports/metrics"


def main():
    FIGURES_DIR.mkdir(parents=True, exist_ok=True)
    METRICS_DIR.mkdir(parents=True, exist_ok=True)

    df = pd.read_csv(DATA_PATH)

    print("\n=== DATASET OVERVIEW ===")
    print("Shape:", df.shape)
    print("\nData types:")
    print(df.dtypes)

    print("\n=== MISSING VALUES ===")
    missing_values = df.isna().sum()
    print(missing_values)

    duplicate_rows = int(df.duplicated().sum())
    duplicate_texts = int(df.duplicated(subset=["text_"]).sum())

    print("\n=== DUPLICATES ===")
    print("Duplicate rows:", duplicate_rows)
    print("Duplicate texts:", duplicate_texts)

    df = df.dropna(
        subset=["category", "rating", "label", "text_"]
    ).copy()

    df = df[df["label"].isin(["CG", "OR"])]
    df = df[df["rating"].between(1, 5)]

    df["text_"] = df["text_"].astype(str)
    df = df[df["text_"].str.strip().ne("")].copy()

    df["character_count"] = df["text_"].str.len()
    df["word_count"] = df["text_"].str.split().str.len()

    print("\n=== CLASS DISTRIBUTION ===")
    class_counts = df["label"].value_counts()
    class_proportions = df["label"].value_counts(normalize=True)

    print(class_counts)
    print(class_proportions)

    print("\n=== DESCRIPTIVE STATISTICS ===")

    descriptive_statistics = df[
        ["rating", "character_count", "word_count"]
    ].describe(percentiles=[0.25, 0.5, 0.75, 0.95])

    print(descriptive_statistics)

    print("\n=== STATISTICS BY CLASS ===")

    class_statistics = df.groupby("label")["word_count"].agg(
        [
            "count",
            "mean",
            "median",
            "std",
            "var",
            "min",
            "max"
        ]
    )

    print(class_statistics)

    print("\n=== CATEGORY DISTRIBUTION ===")

    category_distribution = pd.crosstab(
        df["category"],
        df["label"]
    )

    print(category_distribution)

    # Class distribution
    fig, ax = plt.subplots(figsize=(7, 5))

    class_counts.plot(kind="bar", ax=ax)

    ax.set_title("Review Class Distribution")
    ax.set_xlabel("Review Class")
    ax.set_ylabel("Number of Reviews")
    ax.tick_params(axis="x", rotation=0)

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "review_class_distribution.png",
        dpi=150
    )
    plt.close(fig)

    # Rating distribution
    fig, ax = plt.subplots(figsize=(8, 5))

    pd.crosstab(
        df["rating"],
        df["label"]
    ).plot(kind="bar", ax=ax)

    ax.set_title("Rating Distribution by Review Class")
    ax.set_xlabel("Rating")
    ax.set_ylabel("Number of Reviews")
    ax.tick_params(axis="x", rotation=0)

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "review_rating_distribution.png",
        dpi=150
    )
    plt.close(fig)

    # Review length distribution
    fig, ax = plt.subplots(figsize=(9, 5))

    for label in ["CG", "OR"]:
        values = df.loc[
            df["label"] == label,
            "word_count"
        ]

        ax.hist(
            values,
            bins=50,
            alpha=0.5,
            label=label,
            density=True
        )

    ax.set_title("Review Length Distribution")
    ax.set_xlabel("Number of Words")
    ax.set_ylabel("Probability Density")
    ax.legend()

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "review_length_distribution.png",
        dpi=150
    )
    plt.close(fig)

    # Category distribution
    fig, ax = plt.subplots(figsize=(10, 7))

    category_distribution.plot(
        kind="barh",
        ax=ax
    )

    ax.set_title("Review Distribution by Category")
    ax.set_xlabel("Number of Reviews")
    ax.set_ylabel("Category")

    fig.tight_layout()
    fig.savefig(
        FIGURES_DIR / "review_category_distribution.png",
        dpi=150
    )
    plt.close(fig)

    # Export statistical results
    metrics = {
        "dataset": "fake_reviews_dataset",
        "original_sample_size": int(len(pd.read_csv(DATA_PATH))),
        "valid_sample_size": int(len(df)),
        "missing_values": missing_values.to_dict(),
        "duplicate_rows": duplicate_rows,
        "duplicate_texts": duplicate_texts,
        "class_counts": class_counts.to_dict(),
        "class_proportions": class_proportions.to_dict(),
        "descriptive_statistics": (
            descriptive_statistics.to_dict()
        ),
        "class_statistics": (
            class_statistics.to_dict(orient="index")
        ),
        "category_distribution": (
            category_distribution.to_dict(orient="index")
        )
    }

    with open(
        METRICS_DIR / "review_eda.json",
        "w",
        encoding="utf-8"
    ) as file:
        json.dump(metrics, file, indent=4)

    print("\nEDA completed successfully.")


if __name__ == "__main__":
    main()
