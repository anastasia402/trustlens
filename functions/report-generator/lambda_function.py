import base64

from report_generator import generate_report


REQUIRED_FIELDS = {
    "id",
    "entityType",
    "riskScore",
    "riskLevel",
    "scoringMethod",
    "modelVersion",
    "datasetVersion",
    "statisticalMetrics",
    "status",
}


def lambda_handler(event, context):
    if not isinstance(event, dict):
        raise ValueError("Invalid event payload")

    investigation = event.get("investigation")

    if not isinstance(investigation, dict):
        raise ValueError("Investigation data is required")

    missing_fields = REQUIRED_FIELDS - investigation.keys()

    if missing_fields:
        raise ValueError(
            f"Missing required fields: {sorted(missing_fields)}"
        )

    score = investigation["riskScore"]

    if (
        isinstance(score, bool)
        or not isinstance(score, (int, float))
        or not 0 <= score <= 100
    ):
        raise ValueError("Invalid risk score")

    metrics = investigation["statisticalMetrics"]

    if not isinstance(metrics, dict) or not metrics:
        raise ValueError("Statistical metrics are required")

    pdf = generate_report(investigation)

    return {
        "fileName": f"investigation-{investigation['id']}.pdf",
        "contentType": "application/pdf",
        "encoding": "base64",
        "content": base64.b64encode(pdf).decode("ascii"),
    }
