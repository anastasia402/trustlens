from report_generator import generate_report, format_value


def test_generate_report():
    investigation = {
        "id": "test-investigation",
        "entityType": "LISTING",
        "status": "OPEN",
        "scoringMethod": "EMPIRICAL_RESIDUAL_PERCENTILE",
        "statisticalMetrics": {
            "referenceSampleSize": 15000,
            "residualPercentile": 100.0,
        },
    }

    pdf = generate_report(investigation)

    assert isinstance(pdf, bytes)
    assert pdf.startswith(b"%PDF-")
    assert len(pdf) > 0


def test_format_none():
    assert format_value(None) == "N/A"


def test_format_float():
    assert format_value(12.593626) == "12.5936"


def test_format_integer():
    assert format_value(15000) == "15000"


def test_format_string():
    assert format_value("HIGH") == "HIGH"


def test_generate_report_without_metrics():
    pdf = generate_report({"id": "test-investigation"})

    assert pdf.startswith(b"%PDF-")
