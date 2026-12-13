# ML Analysis Service

Machine learning microservice for marketplace price anomaly
detection and computer-generated review classification.

## Models

| Analysis | Model | Scoring method |
|---|---|---|
| Listing | LightGBM | Empirical residual percentile |
| Review | Calibrated Linear SVM | CG probability |

## Model Performance

### Listing Analysis
- Training samples: 140,000
- Test samples: 30,000
- Reference samples: 15,000
- MAE: 12.59 USD
- RMSLE: 0.5554
- R²: 0.2366

### Review Analysis
- Test samples: 6,061
- Accuracy: 94.75%
- Precision: 94.99%
- Recall: 94.48%
- F1-score: 94.74%
- ROC-AUC: 0.9883

## Datasets

- Mercari Price Suggestion Challenge:
  https://www.kaggle.com/competitions/mercari-price-suggestion-challenge/data
- Salminen Fake Reviews Dataset:
  https://osf.io/tyue9/

Place the downloaded datasets in:

- `data/raw/train.tsv`
- `data/raw/fake_reviews_dataset.csv`

## Model Training

```bash
python -m venv .venv
source .venv/bin/activate
pip install -r requirements-dev.txt

python -m training.eda_listings
python -m training.prepare_listings
python -m training.train_listing

python -m training.eda_reviews
python -m training.prepare_reviews
python -m training.train_review
python -m training.calibrate_review
```

The trained models are stored in `models/`.
Datasets and model artifacts are excluded from Git.

## Communication

RabbitMQ queues:
- `listing.analysis.queue`
- `review.analysis.queue`

Kafka output topic:
- `analysis.results`

## Endpoints

- `GET /health`
- `GET /health/readiness`
- `GET /models`

## Testing

```bash
python -m pytest tests/ --cov=app
```

46 automated tests, 76% code coverage.

## Deployment

From the repository root, after training the models:

```bash
docker compose up -d --build ml-analysis-service
```

## Limitations

Listing scores represent statistical price anomalies,
not fraud probabilities.

Review scores estimate computer-generated text probability
under the training and calibration data distribution.

Both models support human investigation rather than
automated fraud confirmation.
