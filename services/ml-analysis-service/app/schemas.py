from datetime import datetime
from decimal import Decimal
from typing import Annotated, Literal, Any
from uuid import UUID

from pydantic import (
    BaseModel,
    Field,
    ConfigDict
)


class ListingPayload(BaseModel):

    id: UUID
    externalId: str
    sellerId: UUID

    title: str = Field(min_length=1)
    description: str | None = None
    category: str | None = None
    brand: str | None = None

    price: Decimal = Field(gt=0)
    currency: str = Field(min_length=3, max_length=3)

    condition: int = Field(ge=1, le=5)
    shippingIncluded: bool

    createdAt: datetime


class ReviewPayload(BaseModel):

    id: UUID
    externalId: str
    sellerId: UUID
    listingId: UUID

    reviewerId: str
    rating: int = Field(ge=1, le=5)
    text: str = Field(min_length=1)

    createdAt: datetime


class BaseAnalysisCommand(BaseModel):

    commandId: UUID
    analysisRequestId: UUID
    correlationId: UUID

    schemaVersion: Literal[1]
    timestamp: datetime


class ListingAnalysisCommand(BaseAnalysisCommand):

    entityType: Literal["LISTING"]
    payload: ListingPayload


class ReviewAnalysisCommand(BaseAnalysisCommand):

    entityType: Literal["REVIEW"]
    payload: ReviewPayload


AnalysisCommand = Annotated[
    ListingAnalysisCommand | ReviewAnalysisCommand,
    Field(discriminator="entityType")
]


class AnalysisResultPayload(BaseModel):

    model_config = ConfigDict(
        allow_inf_nan=False
    )

    analysisRequestId: UUID
    entityId: UUID
    sellerId: UUID

    entityType: Literal["LISTING", "REVIEW"]

    riskScore: float = Field(ge=0, le=100)
    riskLevel: Literal["LOW", "MEDIUM", "HIGH"]

    details: str = Field(min_length=1)

    scoringMethod: str = Field(
        min_length=1,
        max_length=100
    )

    modelVersion: str = Field(
        min_length=1,
        max_length=100
    )

    datasetVersion: str = Field(
        min_length=1,
        max_length=150
    )

    statisticalMetrics: dict[str, Any] = Field(
        min_length=1
    )


class AnalysisCompletedEvent(BaseModel):

    eventId: UUID
    eventType: Literal["AnalysisCompleted"] = (
        "AnalysisCompleted"
    )

    schemaVersion: Literal[1] = 1

    correlationId: UUID
    timestamp: datetime

    payload: AnalysisResultPayload
