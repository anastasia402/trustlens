from io import BytesIO
from datetime import datetime, timezone
from xml.sax.saxutils import escape

from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet
from reportlab.platypus import (
    SimpleDocTemplate,
    Paragraph,
    Spacer,
    Table,
    TableStyle,
)


def format_value(value):
    if value is None:
        return "N/A"

    if isinstance(value, float):
        return f"{value:.4f}"

    return str(value)


def create_table(data, styles):
    rows = [
        [
            Paragraph(escape(str(key)), styles["Normal"]),
            Paragraph(
                escape(format_value(value)),
                styles["Normal"],
            ),
        ]
        for key, value in data
    ]

    table = Table(rows, colWidths=[190, 310])

    table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (0, -1),
         colors.HexColor("#E8EEF5")),
        ("GRID", (0, 0), (-1, -1), 0.4,
         colors.HexColor("#CBD5E1")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("TOPPADDING", (0, 0), (-1, -1), 7),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 7),
    ]))

    return table


def generate_report(investigation: dict) -> bytes:
    buffer = BytesIO()

    document = SimpleDocTemplate(
        buffer,
        pagesize=A4,
        rightMargin=40,
        leftMargin=40,
        topMargin=40,
        bottomMargin=40,
    )

    styles = getSampleStyleSheet()
    styles["Title"].textColor = colors.HexColor("#173B57")
    styles["Heading2"].textColor = colors.HexColor("#173B57")

    elements = [
        Paragraph("TrustLens", styles["Title"]),
        Paragraph(
            "Investigation Statistical Report",
            styles["Heading2"],
        ),
        Paragraph(
            f"Generated: {datetime.now(timezone.utc).isoformat()}",
            styles["Normal"],
        ),
        Spacer(1, 18),
    ]

    elements.append(
        Paragraph("1. Investigation Overview", styles["Heading2"])
    )

    overview = [
        ("Investigation ID", investigation.get("id")),
        ("Assessment ID", investigation.get("assessmentId")),
        ("Entity ID", investigation.get("entityId")),
        ("Seller ID", investigation.get("sellerId")),
        ("Entity type", investigation.get("entityType")),
        ("Status", investigation.get("status")),
        ("Created at", investigation.get("createdAt")),
    ]

    elements.append(create_table(overview, styles))
    elements.append(Spacer(1, 16))

    elements.append(
        Paragraph("2. Risk Assessment", styles["Heading2"])
    )

    assessment = [
        ("Risk score (0-100)", investigation.get("riskScore")),
        ("Risk level", investigation.get("riskLevel")),
        ("Scoring method", investigation.get("scoringMethod")),
        ("Model version", investigation.get("modelVersion")),
        ("Dataset version", investigation.get("datasetVersion")),
    ]

    elements.append(create_table(assessment, styles))
    elements.append(Spacer(1, 10))

    elements.append(Paragraph(
        escape(investigation.get("details") or "N/A"),
        styles["Normal"],
    ))

    elements.append(Spacer(1, 16))

    elements.append(
        Paragraph("3. Statistical Metrics", styles["Heading2"])
    )

    metrics = investigation.get("statisticalMetrics") or {}

    if metrics:
        elements.append(
            create_table(sorted(metrics.items()), styles)
        )
    else:
        elements.append(
            Paragraph("No metrics available.", styles["Normal"])
        )

    elements.append(Spacer(1, 16))

    elements.append(
        Paragraph("4. Investigation Decision", styles["Heading2"])
    )

    decision = [
        ("Status", investigation.get("status")),
        ("Assigned analyst", investigation.get("assignedAnalystId")),
        ("Decision reason", investigation.get("decisionReason")),
        ("Resolved at", investigation.get("resolvedAt")),
    ]

    elements.append(create_table(decision, styles))
    elements.append(Spacer(1, 16))

    elements.append(
        Paragraph("5. Interpretation and Limitations", styles["Heading2"])
    )

    method = investigation.get("scoringMethod")

    if method == "EMPIRICAL_RESIDUAL_PERCENTILE":
        interpretation = (
            "The risk score represents the empirical percentile "
            "of the absolute log-price residual relative to the "
            "reference distribution. It measures price anomaly, "
            "not the probability of fraud."
        )

    elif method == "CALIBRATED_CG_PROBABILITY":
        interpretation = (
            "The risk score represents the calibrated estimated "
            "probability of the computer-generated review class. "
            "It does not establish fraudulent intent."
        )

    else:
        interpretation = (
            "The score must be interpreted according to its "
            "specific scoring methodology."
        )

    elements.append(
        Paragraph(interpretation, styles["Normal"])
    )

    elements.append(Spacer(1, 8))

    elements.append(Paragraph(
        "Automated assessments support human investigation. "
        "They do not constitute independent proof of fraud. "
        "Model performance metrics describe evaluation datasets "
        "and do not guarantee individual prediction accuracy.",
        styles["Normal"],
    ))

    document.build(elements)

    return buffer.getvalue()
