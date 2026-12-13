import json

from datetime import datetime, timezone
from unittest.mock import Mock, patch
from uuid import uuid4

import pytest

from app.config import Settings
from app.messaging import MessagingService
from app.schemas import ReviewAnalysisCommand


@pytest.fixture
def service():
    settings = Settings(
        rabbitmq_password="test-password"
    )

    listing = Mock()
    review = Mock()

    review.analyze.return_value = {
        "riskScore": 85.0,
        "riskLevel": "HIGH",
        "details": "Synthetic test result",
        "scoringMethod": "CALIBRATED_CG_PROBABILITY",
        "modelVersion": "test-model",
        "datasetVersion": "synthetic-test",
        "statisticalMetrics": {
            "computerGeneratedProbability": 0.85
        }
    }

    with patch("app.messaging.Producer"):
        return MessagingService(
            settings, listing, review
        )


@pytest.fixture
def command():
    now = datetime.now(timezone.utc)

    return ReviewAnalysisCommand(
        commandId=uuid4(),
        analysisRequestId=uuid4(),
        correlationId=uuid4(),
        schemaVersion=1,
        timestamp=now,
        entityType="REVIEW",
        payload={
            "id": uuid4(),
            "externalId": "test-review",
            "sellerId": uuid4(),
            "listingId": uuid4(),
            "reviewerId": "test-user",
            "rating": 5,
            "text": "Synthetic test review",
            "createdAt": now
        }
    )


def test_event_mapping(service, command):
    event = service.process_command(command)

    assert event.eventType == "AnalysisCompleted"

    assert event.correlationId == (
        command.correlationId
    )

    assert event.payload.analysisRequestId == (
        command.analysisRequestId
    )

    assert event.payload.entityId == command.payload.id
    assert event.payload.sellerId == command.payload.sellerId


def test_deterministic_event_id(service, command):
    first = service.process_command(command)
    second = service.process_command(command)

    assert first.eventId == second.eventId


def test_kafka_publish(service, command):
    event = service.process_command(command)

    service.producer.flush.return_value = 0

    service.publish_result(event)

    arguments = (
        service.producer.produce.call_args.kwargs
    )

    assert arguments["topic"] == (
        service.settings.kafka_results_topic
    )

    assert arguments["key"] == str(
        command.payload.sellerId
    )

    payload = json.loads(arguments["value"])

    assert payload["eventType"] == "AnalysisCompleted"


def test_kafka_timeout(service, command):
    service.producer.flush.return_value = 1

    with pytest.raises(RuntimeError):
        service.publish_result(
            service.process_command(command)
        )


def test_ack_after_publish(service, command):
    channel = Mock()

    method = Mock(
        delivery_tag=1,
        routing_key="analysis.review"
    )

    def publish(event):
        channel.basic_ack.assert_not_called()

    service.publish_result = Mock(
        side_effect=publish
    )

    service.on_message(
        channel,
        method,
        None,
        command.model_dump_json().encode()
    )

    channel.basic_ack.assert_called_once_with(
        delivery_tag=1
    )

    channel.basic_nack.assert_not_called()


def test_invalid_message_rejected(service):
    channel = Mock()
    method = Mock(delivery_tag=1)

    service.on_message(
        channel,
        method,
        None,
        b"invalid-json"
    )

    channel.basic_nack.assert_called_once_with(
        delivery_tag=1,
        requeue=False
    )

    channel.basic_ack.assert_not_called()


def test_failed_publish_rejected(service, command):
    channel = Mock()

    method = Mock(
        delivery_tag=1,
        routing_key="analysis.review"
    )

    service.publish_result = Mock(
        side_effect=RuntimeError("Kafka unavailable")
    )

    with patch("app.messaging.time.sleep"):
        service.on_message(
            channel,
            method,
            None,
            command.model_dump_json().encode()
        )

    assert service.publish_result.call_count == 3

    channel.basic_ack.assert_not_called()

    channel.basic_nack.assert_called_once_with(
        delivery_tag=1,
        requeue=False
    )
