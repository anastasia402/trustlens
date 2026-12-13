from contextlib import asynccontextmanager
from threading import Thread

import asyncio
import logging

from fastapi import FastAPI, Response

from app.config import Settings
from app.listing_analyzer import ListingAnalyzer
from app.review_analyzer import ReviewAnalyzer
from app.messaging import MessagingService


logging.basicConfig(
    level=logging.INFO,
    format=(
        "%(asctime)s %(levelname)s "
        "%(name)s - %(message)s"
    )
)


@asynccontextmanager
async def lifespan(app: FastAPI):

    settings = Settings()

    listing_analyzer = ListingAnalyzer(
        settings.listing_model_path
    )

    review_analyzer = ReviewAnalyzer(
        settings.review_model_path
    )

    messaging = MessagingService(
        settings,
        listing_analyzer,
        review_analyzer
    )

    worker = Thread(
        target=messaging.run,
        name="rabbitmq-consumer",
        daemon=True
    )

    app.state.settings = settings
    app.state.listing_analyzer = listing_analyzer
    app.state.review_analyzer = review_analyzer
    app.state.messaging = messaging

    worker.start()

    try:
        yield

    finally:
        messaging.stop()

        await asyncio.to_thread(
            worker.join,
            60
        )


app = FastAPI(
    title="TrustLens ML Analysis Service",
    version="1.0.0",
    lifespan=lifespan
)


@app.get("/health")
def health():
    return {
        "status": "UP",
        "service": "ml-analysis-service"
    }


@app.get("/health/readiness")
def readiness(response: Response):

    connected = (
        app.state.messaging.connected.is_set()
    )

    if not connected:
        response.status_code = 503

    return {
        "status": "UP" if connected else "DOWN",
        "modelsLoaded": True,
        "rabbitmqConnected": connected
    }


@app.get("/models")
def models():

    listing = app.state.listing_analyzer
    review = app.state.review_analyzer

    return {
        "listing": {
            "modelName": listing.model_name,
            "modelVersion": listing.model_version,
            "datasetVersion": listing.dataset_version,
            "scoringMethod": listing.scoring_method,
            "referenceSampleSize": len(
                listing.reference_residuals
            ),
            "testMetrics": listing.test_metrics,
            "mediumThreshold": listing.medium_threshold,
            "highThreshold": listing.high_threshold
        },

        "review": {
            "modelName": review.model_name,
            "modelVersion": review.model_version,
            "datasetVersion": review.dataset_version,
            "scoringMethod": review.scoring_method,
            "testMetrics": review.test_metrics,
            "mediumThreshold": review.medium_threshold,
            "highThreshold": review.high_threshold,
            "highThresholdMetrics": (
                review.high_threshold_metrics
            )
        }
    }
