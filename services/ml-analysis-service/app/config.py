from pathlib import Path

from pydantic_settings import (
    BaseSettings,
    SettingsConfigDict
)


ROOT = Path(__file__).resolve().parents[1]


class Settings(BaseSettings):

    service_name: str = "ml-analysis-service"
    service_port: int = 8083

    models_dir: Path = ROOT / "models"

    rabbitmq_host: str = "localhost"
    rabbitmq_port: int = 5672
    rabbitmq_user: str = "trustlens"
    rabbitmq_password: str

    listing_queue: str = "listing.analysis.queue"
    review_queue: str = "review.analysis.queue"

    kafka_bootstrap_servers: str = "localhost:9092"
    kafka_results_topic: str = "analysis.results"

    model_config = SettingsConfigDict(
        env_file=ROOT.parent.parent / ".env",
        extra="ignore"
    )

    @property
    def listing_model_path(self) -> Path:
        return self.models_dir / "listing_model.joblib"

    @property
    def review_model_path(self) -> Path:
        return self.models_dir / "review_model.joblib"
