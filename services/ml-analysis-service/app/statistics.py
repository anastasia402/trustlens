from decimal import Decimal, ROUND_HALF_UP

import numpy as np


def round_score(value: float) -> float:
    return float(
        Decimal(str(value)).quantize(
            Decimal("0.01"),
            rounding=ROUND_HALF_UP
        )
    )


def empirical_percentile(
    value: float,
    sorted_reference: np.ndarray
) -> float:

    if len(sorted_reference) == 0:
        raise ValueError("Reference distribution is empty")

    if not np.isfinite(value):
        raise ValueError("Value must be finite")

    count = np.searchsorted(
        sorted_reference,
        value,
        side="right"
    )

    return float(
        100.0 * count / len(sorted_reference)
    )


def classify_risk(
    score: float,
    medium_threshold: float,
    high_threshold: float
) -> str:

    if not 0 <= score <= 100:
        raise ValueError("Score must be between 0 and 100")

    if not 0 <= medium_threshold < high_threshold <= 100:
        raise ValueError("Invalid risk thresholds")

    if score >= high_threshold:
        return "HIGH"

    if score >= medium_threshold:
        return "MEDIUM"

    return "LOW"
