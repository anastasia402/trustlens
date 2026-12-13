from datetime import datetime, timezone
from uuid import uuid4

import pytest

from pydantic import TypeAdapter, ValidationError

from app.schemas import AnalysisCommand


adapter = TypeAdapter(AnalysisCommand)


@pytest.fixture
def listing_command():
    now = datetime.now(timezone.utc).isoformat()

    return {
        "commandId": str(uuid4()),
        "analysisRequestId": str(uuid4()),
        "correlationId": str(uuid4()),
        "schemaVersion": 1,
        "entityType": "LISTING",
        "timestamp": now,
        "payload": {
            "id": str(uuid4()),
            "externalId": "test-listing",
            "sellerId": str(uuid4()),
            "title": "Test product",
            "description": "Integration test",
            "category": "Electronics",
            "brand": "Apple",
            "price": 150.0,
            "currency": "USD",
            "condition": 3,
            "shippingIncluded": True,
            "createdAt": now
        }
    }


def test_valid_listing_command(listing_command):
    command = adapter.validate_python(
        listing_command
    )

    assert command.entityType == "LISTING"
    assert command.payload.price == 150


def test_invalid_schema_version(listing_command):
    listing_command["schemaVersion"] = 2

    with pytest.raises(ValidationError):
        adapter.validate_python(listing_command)


def test_invalid_entity_type(listing_command):
    listing_command["entityType"] = "SELLER"

    with pytest.raises(ValidationError):
        adapter.validate_python(listing_command)


def test_negative_price(listing_command):
    listing_command["payload"]["price"] = -100

    with pytest.raises(ValidationError):
        adapter.validate_python(listing_command)


def test_invalid_condition(listing_command):
    listing_command["payload"]["condition"] = 6

    with pytest.raises(ValidationError):
        adapter.validate_python(listing_command)


def test_missing_correlation_id(listing_command):
    del listing_command["correlationId"]

    with pytest.raises(ValidationError):
        adapter.validate_python(listing_command)


def test_valid_review_command(listing_command):
    listing_command["entityType"] = "REVIEW"

    listing_command["payload"] = {
        "id": str(uuid4()),
        "externalId": "test-review",
        "sellerId": str(uuid4()),
        "listingId": str(uuid4()),
        "reviewerId": "test-reviewer",
        "rating": 5,
        "text": "Test review text",
        "createdAt": listing_command["timestamp"]
    }

    command = adapter.validate_python(
        listing_command
    )

    assert command.entityType == "REVIEW"
    assert command.payload.rating == 5


def test_mismatched_payload(listing_command):
    listing_command["entityType"] = "REVIEW"

    with pytest.raises(ValidationError):
        adapter.validate_python(listing_command)
