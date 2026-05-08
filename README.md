# Trade System

Production-style Kafka-based trading system built with Java 17, Spring Boot, Kafka, Redis, PostgreSQL, and Docker.

## Flow

1. Market data enters Kafka on `market-data`.
2. Strategy generates BUY or SELL signals on `trading-signals`.
3. Risk engine approves or rejects on `risk-checks`.
4. Approved trades become broker orders on `broker-orders`.
5. Executed orders update positions on `position-updates`.
6. Every stage emits events to `live-updates` and `/api/live`.
7. Retryable Kafka consumers route terminal failures to DLT topics.

## Run

```bash
docker compose up --build
#Run only specific service
docker compose up -d --build trading-app

```

## Endpoints

- `POST /api/market-data`
- `GET /api/positions`
- `GET /api/orders`
- `GET /api/signals`
- `GET /api/live`
- `GET /actuator/health`

## Sample payload

```json
{
  "symbol": "AAPL",
  "price": 192.35,
  "volume": 150000,
  "timestamp": "2026-05-08T10:15:30Z"
}
```

