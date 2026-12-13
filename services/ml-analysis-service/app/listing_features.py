import numpy as np
import pandas as pd


CATEGORICAL_FEATURES = [
    "category_name",
    "main_category",
    "brand_name"
]

NUMERICAL_FEATURES = [
    "item_condition_id",
    "shipping",
    "title_length",
    "title_word_count",
    "description_length",
    "description_word_count",
    "has_brand",
    "has_description"
]

FEATURE_COLUMNS = (
    CATEGORICAL_FEATURES + NUMERICAL_FEATURES
)


def extract_features(df: pd.DataFrame) -> pd.DataFrame:
    features = pd.DataFrame(index=df.index)

    category = (
        df["category_name"]
        .fillna("Unknown")
        .astype(str)
        .str.strip()
        .replace("", "Unknown")
    )

    brand = (
        df["brand_name"]
        .fillna("Unknown")
        .astype(str)
        .str.strip()
        .replace("", "Unknown")
    )

    title = (
        df["name"]
        .fillna("")
        .astype(str)
    )

    description = (
        df["item_description"]
        .fillna("")
        .astype(str)
        .str.strip()
    )

    description = description.mask(
        description.str.lower().eq(
            "no description yet"
        ),
        ""
    )

    features["category_name"] = (
        category.str.lower()
    )

    features["main_category"] = (
        category.str.split("/").str[0].str.lower()
    )

    features["brand_name"] = brand.str.lower()

    features["item_condition_id"] = (
        df["item_condition_id"].astype(np.int32)
    )

    features["shipping"] = (
        df["shipping"].astype(np.int32)
    )

    features["title_length"] = title.str.len()

    features["title_word_count"] = (
        title.str.split().str.len()
    )

    features["description_length"] = (
        description.str.len()
    )

    features["description_word_count"] = (
        description.str.split().str.len()
    )

    features["has_brand"] = (
        brand.str.lower().ne("unknown")
    ).astype(np.int8)

    features["has_description"] = (
        description.ne("")
    ).astype(np.int8)

    return features[FEATURE_COLUMNS]
