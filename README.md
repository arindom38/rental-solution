# Rental Solution

An Australian rental property aggregation platform that collects listings from multiple sources, deduplicates them into a canonical property record, and exposes a unified search and market stats API.

---

## Table of Contents

- [Description](#description)
- [High-Level Design](#high-level-design)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Tech Stack](#tech-stack)
- [Data Sources](#data-sources)
- [API Reference](#api-reference)
- [Configuration](#configuration)
- [Running Locally](#running-locally)
- [Testing](#testing)
- [Known Limitations](#known-limitations)

---

## Description

Rental Solution aggregates rental listings (not sales) from Domain.com.au and realestate.com.au across all Australian states. When the same property appears on multiple platforms, it is stored once canonically — the detail endpoint shows up to 3 images from the primary source and links to every platform where the listing exists.

Key capabilities:
- Multi-source ingestion: Domain API (OAuth2) + realestate.com.au scraper (Jsoup)
- Address-based deduplication across sources
- Full-text and filtered search backed by Elasticsearch with Redis caching
- Rent average / median market stats per suburb, postcode, state
- Scheduled auto-ingestion + manual trigger endpoint
- Kafka event bus for future downstream consumers

---

## High-Level Design

```
                        ┌──────────────────┐
                        │   Client Apps    │
                        │ (Web / Mobile)   │
                        └────────┬─────────┘
                                 │ HTTPS REST
                                 ▼
                      ┌──────────────────────┐
                      │                      │
                      │   Rental Solution    │
                      │   Spring Boot API    │
                      │                      │
                      └───┬──────┬──────┬────┘
                          │      │      │
              ┌───────────┘      │      └────────────┐
              │ read/write       │ search/index       │ cache
              ▼                  ▼                    ▼
     ┌─────────────────┐  ┌───────────────┐  ┌──────────────┐
     │   PostgreSQL    │  │ Elasticsearch │  │    Redis     │
     │  (source of     │  │  (full-text   │  │  (5-min TTL  │
     │    truth)       │  │   search)     │  │   cache)     │
     └─────────────────┘  └───────────────┘  └──────────────┘
              │
              │ publish events
              ▼
     ┌─────────────────┐
     │      Kafka      │
     │ property.ingest │
     └─────────────────┘

     ┌────────────────────────────────────────────────┐
     │            Ingestion (Scheduled + Manual)      │
     │                                                │
     │  ┌─────────────────┐   ┌──────────────────┐    │
     │  │  Domain.com.au  │   │ realestate.com.au│    │
     │  │   (OAuth2 API)  │   │   (Web Scraper)  │    │
     │  └────────┬────────┘   └────────┬─────────┘    │
     │           └──────────┬──────────┘              │
     │                      │ deduplicate             │
     │                      ▼                         │
     │            Spring Boot API                     │
     └────────────────────────────────────────────────┘
```

---

## Architecture

Hexagonal (Ports & Adapters) architecture — the domain and application layers have zero framework dependencies; all I/O is isolated in adapters.

```
┌─────────────────────────────────────────────────────────────────────┐
│                          Inbound Adapters                           │
│                                                                     │
│   REST Controllers (PropertyController, MarketController,           │
│                      AdminController)                               │
└────────────────────────────────┬────────────────────────────────────┘
                                 │  Input Ports (Use Cases)
                                 ▼
┌─────────────────────────────────────────────────────────────────────┐
│                        Application Layer                            │
│                                                                     │
│   SearchPropertiesUseCase   GetPropertyUseCase   GetRentStatsUseCase│
│   PropertyIngestionService  DeduplicationService                    │
└──────┬───────────────────────────────────────────────────┬──────────┘
       │  Output Ports                                     │
       ▼                                                   ▼
┌──────────────────────┐                    ┌──────────────────────────┐
│   Domain Layer       │                    │   Outbound Adapters      │
│                      │                    │                          │
│   Property           │                    │  ┌─────────────────────┐ │
│   PropertySource     │                    │  │  Persistence        │ │
│   Listing            │                    │  │  (JPA + PostgreSQL) │ │
│   Address            │                    │  └─────────────────────┘ │
│   Features           │                    │  ┌─────────────────────┐ │
│   RawListing         │                    │  │  Search             │ │
│   Inspection         │                    │  │  (Elasticsearch)    │ │
└──────────────────────┘                    │  └─────────────────────┘ │
                                            │  ┌─────────────────────┐ │
                                            │  │  Cache              │ │
                                            │  │  (Redis)            │ │
                                            │  └─────────────────────┘ │
                                            │  ┌─────────────────────┐ │
                                            │  │  Messaging          │ │
                                            │  │  (Kafka)            │ │
                                            │  └─────────────────────┘ │
                                            │  ┌─────────────────────┐ │
                                            │  │  Source Adapters    │ │
                                            │  │  Domain API (OAuth2)│ │
                                            │  │  REA Scraper (Jsoup)│ │
                                            │  └─────────────────────┘ │
                                            └──────────────────────────┘
```

### Deduplication Flow

```
Source Adapter (Domain / REA Scraper)
        │
        │  List<RawListing>
        ▼
DeduplicationService
        ├── lookup by (source, externalId)  →  update existing listing
        └── lookup by canonical address key →  attach to existing property
                                           OR  create new property + listing
        │
        ▼
PostgreSQL (source of truth)  +  Elasticsearch (search index)  +  Kafka (event)
```

### Ingestion Schedule

| Source         | Schedule (cron)      | Default |
|----------------|----------------------|---------|
| Domain API     | `DOMAIN_INGESTION_CRON` | Every 2 hours |
| REA Scraper    | `SCRAPER_INGESTION_CRON` | Every 3 hours (offset 30 min) |

---

## Project Structure

```
src/main/java/com/rentalsolution/
├── domain/
│   ├── model/          # Property, Address, Features, RawListing, Inspection …
│   ├── event/          # Domain events (PropertyIngestedEvent)
│   └── exception/      # PropertyNotFoundException …
│
├── application/
│   ├── port/
│   │   ├── in/         # Use case interfaces (SearchPropertiesUseCase …)
│   │   └── out/        # Output port interfaces (PropertySearchPort …)
│   └── service/        # PropertyIngestionService, DeduplicationService …
│
├── adapter/
│   ├── inbound/
│   │   └── rest/       # PropertyController, MarketController, AdminController
│   └── outbound/
│       ├── persistence/ # JPA entities, repositories, mappers
│       ├── search/      # Elasticsearch document, PropertySearchAdapter
│       ├── cache/       # Redis cache adapter
│       ├── messaging/   # Kafka producer
│       └── source/
│           ├── domain/  # DomainAuthClient, DomainApiClient, DomainIngestionAdapter
│           └── scraper/ # RealEstateScraperAdapter (Jsoup)
│
└── infrastructure/
    ├── config/          # ElasticsearchConfig, KafkaConfig, CacheConfig …
    └── scheduler/       # Scheduled ingestion tasks
```

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 3.3.5 |
| Build | Maven |
| Architecture | Hexagonal (Ports & Adapters) |
| Database | PostgreSQL 16 + PostGIS 3.4 |
| Schema migrations | Flyway |
| Search | Elasticsearch 8.15.3 |
| Cache | Redis 7 (5-min TTL on search results) |
| Message bus | Apache Kafka (Confluent 7.7.1) |
| HTTP client | Spring WebFlux WebClient |
| Scraping | Jsoup 1.18.1 |
| Object mapping | MapStruct 1.6.2 |
| Boilerplate | Lombok 1.18.38 |
| Env loading | spring-dotenv 4.0.0 |
| Containers | Docker + Docker Compose |

---

## Data Sources

### Domain.com.au (Primary)
- Auth: OAuth2 Client Credentials (`api_listings_read` scope)
- Endpoint: `POST /v1/listings/residential/_search`
- Requires **Agents & Listings** package active in the Domain developer portal
- Credentials set via `DOMAIN_CLIENT_ID` / `DOMAIN_CLIENT_SECRET` in `.env`

### realestate.com.au (Scraper)
- Jsoup HTML scraper targeting listing cards with `data-testid` selectors
- 2-second delay between requests to respect rate limits
- No credentials required

---

## API Reference

### Properties

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/properties/search` | Search & filter rental listings |
| `GET` | `/api/v1/properties/{id}` | Full property detail with all sources |

#### Search query parameters

| Parameter | Type | Example |
|-----------|------|---------|
| `state` | string | `VIC` |
| `suburb` | string | `Melbourne` |
| `postcode` | string | `3000` |
| `weeklyRentMin` | int | `400` |
| `weeklyRentMax` | int | `900` |
| `propertyType` | string | `HOUSE`, `APARTMENT`, `UNIT` |
| `bedroomsMin` | int | `2` |
| `bathroomsMin` | int | `1` |
| `carSpacesMin` | int | `1` |
| `petFriendly` | boolean | `true` |
| `furnished` | boolean | `true` |
| `hasAirConditioning` | boolean | `true` |
| `hasPool` | boolean | `true` |
| `availableFrom` | date | `2025-07-01` |
| `listedWithinDays` | int | `7` |
| `inspectionDateFrom` | date | `2025-06-01` |
| `inspectionDateTo` | date | `2025-06-30` |
| `sortBy` | string | `weeklyRent`, `listedAt` |
| `page` | int | `0` |
| `pageSize` | int | `20` |

### Market

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/market/rent-stats` | Average, median, min, max rent |

Query params: `state`, `suburb`, `postcode`, `propertyType`, `bedrooms`

### Admin

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/admin/ingest` | Manually trigger ingestion (async, 202) |
| `POST` | `/api/v1/admin/seed` | Insert 4 sample properties for testing |

Ingest params: `source` (`domain` \| `realestate` \| `all`), `state` (optional, defaults to all states)

### Health

```
GET /actuator/health
```

---

## Configuration

Copy `.env.example` to `.env` and fill in your values:

```bash
cp .env.example .env
```

| Variable | Required | Description |
|----------|----------|-------------|
| `DOMAIN_CLIENT_ID` | Yes | Domain.com.au OAuth2 client ID |
| `DOMAIN_CLIENT_SECRET` | Yes | Domain.com.au OAuth2 client secret |
| `POSTGRES_DB` | No | Database name (default: `rental_solution`) |
| `POSTGRES_USER` | No | Postgres user (default: `rental_user`) |
| `POSTGRES_PASSWORD` | No | Postgres password (default: `rental_pass`) |
| `DOMAIN_INGESTION_CRON` | No | Cron for Domain ingestion (default: every 2h) |
| `SCRAPER_INGESTION_CRON` | No | Cron for REA scraper (default: every 3h) |
| `INGESTION_ENABLED` | No | Toggle scheduled ingestion (default: `true`) |

> **Domain credentials are never logged or exposed** — they are read exclusively from `.env` via spring-dotenv.

---

## Running Locally

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker Desktop

### 1. Start infrastructure

```bash
docker compose up -d
```

Wait for all services to be healthy:

```bash
docker compose ps
```

### 2. Configure environment

```bash
cp .env.example .env
# Edit .env and add your DOMAIN_CLIENT_ID and DOMAIN_CLIENT_SECRET
```

### 3. Build and run

```bash
./mvnw spring-boot:run
```

Or build a JAR first:

```bash
./mvnw clean package -DskipTests
java -jar target/rental-solution-0.0.1-SNAPSHOT.jar
```

The application starts on `http://localhost:8080`.

### 4. Verify

```bash
curl http://localhost:8080/actuator/health | jq .
```

All components (postgres, elasticsearch, redis) should report `UP`.

### Stop infrastructure

```bash
docker compose down
```

To also wipe persistent volumes (full reset):

```bash
docker compose down -v
```

---

## Testing

Run the full API test script (requires the app to be running and `jq` installed):

```bash
./test-api.sh
```

Or against a custom host:

```bash
API_BASE=http://localhost:9090 ./test-api.sh
```

### Recommended manual test sequence

```bash
# 1. Seed sample data (4 properties across VIC and NSW)
curl -s -X POST http://localhost:8080/api/v1/admin/seed | jq .

# 2. Search VIC listings
curl -s "http://localhost:8080/api/v1/properties/search?state=VIC" | jq .

# 3. Get detail for first result
PROP_ID=$(curl -s "http://localhost:8080/api/v1/properties/search?state=VIC" | jq -r '.data[0].id')
curl -s "http://localhost:8080/api/v1/properties/$PROP_ID" | jq .

# 4. Market stats
curl -s "http://localhost:8080/api/v1/market/rent-stats?state=VIC" | jq .

# 5. Trigger live scraper ingestion (async)
curl -s -X POST "http://localhost:8080/api/v1/admin/ingest?source=realestate&state=VIC" | jq .
```

---

## Known Limitations

- **Domain API access** requires the *Agents & Listings* package in the Domain developer portal. If only *Listings Management* is active, Domain ingestion returns 403 and falls back gracefully — the scraper remains the primary live source.
- The realestate.com.au scraper targets `data-testid` HTML attributes which may break if REA changes their markup.
- Elasticsearch index is created on startup with default settings; no custom analysers are configured in this MVP.
- No authentication on any endpoint — this is intentional for MVP; add Spring Security before production use.
- `availableFrom` is stored as a keyword in Elasticsearch (not a date field) to avoid type mapping conflicts; range queries on this field are lexicographic.
