import base64

import pytest

from lambda_function import lambda_handler


@pytest.fixture
def valid_event():
    return {
        "investigation": {
            "id": "test-investigation",
            "entityType": "LISTING",
            "riskScore": 100.0,
            "riskLevel": "HIGH",
            "scoringMethod": "EMPIRICAL_RESIDUAL_PERCENTILE",
            "modelVersion": "listing-model-v1",
            "datasetVersion": "mercari-sample-200k-v1",
            "statisticalMetrics": {
                "referenceSampleSize": 15000,
                "residualPercentile": 100.0,
            },
            "status": "OPEN",
        }
    }


def test_successful_report_generation(valid_event):
    result = lambda_handler(valid_event, None)

    assert result["contentType"] == "application/pdf"
    assert result["encoding"] == "base64"
    assert result["fileName"] == "investigation-test-investigation.pdf"

    pdf = base64.b64decode(result["content"])

    assert pdf.startswith(b"%PDF-")


def test_invalid_event():
    with pytest.raises(ValueError):
        lambda_handler(None, None)


def test_missing_investigation():
    with pytest.raises(ValueError):
        lambda_handler({}, None)


def test_missing_required_field(valid_event):
    del valid_event["investigation"]["modelVersion"]

    with pytest.raises(ValueError):
        lambda_handler(valid_event, None)


@pytest.mark.parametrize(
    "score",
    [-1, 101, "invalid", None, True, float("nan")]
)
def test_invalid_risk_score(valid_event, score):
    valid_event["investigation"]["riskScore"] = score

    with pytest.raises(ValueError):
        lambda_handler(valid_event, None)


@pytest.mark.parametrize("metrics", [{}, None, []])
def test_invalid_metrics(valid_event, metrics):
    valid_event["investigation"]["statisticalMetrics"] = metrics

    with pytest.raises(ValueError):
        lambda_handler(valid_event, None)
