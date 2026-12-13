from datetime import datetime, timezone
from threading import Event
from uuid import uuid5, NAMESPACE_URL

import json
import logging
import time

import pika

from confluent_kafka import Producer
from pydantic import TypeAdapter, ValidationError

from app.config import Settings

from app.schemas import (
    AnalysisCommand,
    AnalysisResultPayload,
    AnalysisCompletedEvent
)

from app.listing_analyzer import ListingAnalyzer
from app.review_analyzer import ReviewAnalyzer


logger = logging.getLogger(__name__)

command_adapter = TypeAdapter(AnalysisCommand)


class MessagingService:

    def __init__(
        self,
        settings: Settings,
        listing_analyzer: ListingAnalyzer,
        review_analyzer: ReviewAnalyzer
    ):
        self.settings = settings

        self.listing_analyzer = listing_analyzer
        self.review_analyzer = review_analyzer

        self.stop_event = Event()
        self.connected = Event()

        self.producer = Producer({
            "bootstrap.servers": (
                settings.kafka_bootstrap_servers
            ),
            "client.id": "ml-analysis-service",
            "acks": "all",
            "enable.idempotence": True,
            "delivery.timeout.ms": 10000
        })

    def publish_result(
        self,
        event: AnalysisCompletedEvent
    ):
        errors = []

        def delivery_callback(error, message):
            if error is not None:
                errors.append(str(error))

        value = json.dumps(
            event.model_dump(mode="json"),
            allow_nan=False
        )

        self.producer.produce(
            topic=self.settings.kafka_results_topic,
            key=str(event.payload.sellerId),
            value=value,
            on_delivery=delivery_callback
        )

        remaining = self.producer.flush(12)

        if remaining:
            raise RuntimeError(
                "Kafka delivery confirmation timed out"
            )

        if errors:
            raise RuntimeError(
                f"Kafka delivery failed: {errors[0]}"
            )

    def process_command(self, command):
        payload = command.payload.model_dump(
            mode="python"
        )

        if command.entityType == "LISTING":
            analysis = self.listing_analyzer.analyze(
                payload
            )
        else:
            analysis = self.review_analyzer.analyze(
                payload
            )

        result = AnalysisResultPayload(
            analysisRequestId=command.analysisRequestId,
            entityId=command.payload.id,
            sellerId=command.payload.sellerId,
            entityType=command.entityType,
            **analysis
        )

        # Deterministic event ID for duplicate deliveries.
        event_id = uuid5(
            NAMESPACE_URL,
            f"trustlens:analysis-completed:"
            f"{command.analysisRequestId}"
        )

        return AnalysisCompletedEvent(
            eventId=event_id,
            correlationId=command.correlationId,
            timestamp=datetime.now(timezone.utc),
            payload=result
        )

    def on_message(
        self,
        channel,
        method,
        properties,
        body
    ):
        delivery_tag = method.delivery_tag

        try:
            command = command_adapter.validate_json(
                body
            )

            expected_type = (
                "LISTING"
                if method.routing_key == "analysis.listing"
                else "REVIEW"
            )

            if command.entityType != expected_type:
                raise ValueError(
                    "Routing key and entity type mismatch"
                )

            event = self.process_command(command)

        except (ValidationError, ValueError):
            logger.exception(
                "Invalid or unsupported analysis command"
            )

            channel.basic_nack(
                delivery_tag=delivery_tag,
                requeue=False
            )
            return

        except Exception:
            logger.exception("Analysis failed")

            channel.basic_nack(
                delivery_tag=delivery_tag,
                requeue=False
            )
            return

        # Retry transient Kafka publishing failures.
        for attempt in range(1, 4):

            try:
                self.publish_result(event)
                break

            except Exception:
                logger.exception(
                    "Kafka publishing attempt %s failed",
                    attempt
                )

                if attempt == 3:
                    channel.basic_nack(
                        delivery_tag=delivery_tag,
                        requeue=False
                    )
                    return

                time.sleep(2)

        # Acknowledge only after confirmed Kafka delivery.
        channel.basic_ack(
            delivery_tag=delivery_tag
        )

        logger.info(
            "Analysis completed: request=%s type=%s "
            "score=%s level=%s",
            command.analysisRequestId,
            command.entityType,
            event.payload.riskScore,
            event.payload.riskLevel
        )

    def run(self):
        while not self.stop_event.is_set():

            connection = None

            try:
                credentials = pika.PlainCredentials(
                    self.settings.rabbitmq_user,
                    self.settings.rabbitmq_password
                )

                connection = pika.BlockingConnection(
                    pika.ConnectionParameters(
                        host=self.settings.rabbitmq_host,
                        port=self.settings.rabbitmq_port,
                        credentials=credentials,
                        heartbeat=120,
                        blocked_connection_timeout=30,
                        socket_timeout=5,
                        connection_attempts=1
                    )
                )

                channel = connection.channel()

                # Risk Service owns the queue topology.
                channel.queue_declare(
                    queue=self.settings.listing_queue,
                    passive=True
                )

                channel.queue_declare(
                    queue=self.settings.review_queue,
                    passive=True
                )

                channel.basic_qos(
                    prefetch_count=1
                )

                channel.basic_consume(
                    queue=self.settings.listing_queue,
                    on_message_callback=self.on_message,
                    auto_ack=False
                )

                channel.basic_consume(
                    queue=self.settings.review_queue,
                    on_message_callback=self.on_message,
                    auto_ack=False
                )

                self.connected.set()

                logger.info(
                    "RabbitMQ consumers started"
                )

                while not self.stop_event.is_set():
                    connection.process_data_events(
                        time_limit=1
                    )

            except Exception:
                logger.exception(
                    "RabbitMQ connection failed"
                )

            finally:
                self.connected.clear()

                if connection and connection.is_open:
                    try:
                        connection.close()
                    except Exception:
                        logger.exception(
                            "Connection close failed"
                        )

            self.stop_event.wait(5)

    def stop(self):
        self.stop_event.set()
