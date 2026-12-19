# StockWise

**StockWise** is a smart household inventory management backend built
with Java and Spring Boot. It uses a microservices architecture to
manage product data, inventory quantities, and stock movements.

## Architecture

StockWise consists of three services:

  Service               Port Responsibility
  ------------------- ------ -----------------------------------------
  API Gateway           8080 Entry point and request routing
  Product Service       8081 Product data management
  Inventory Service     8082 Inventory and stock movement management
  PostgreSQL            5432 Persistent data storage

``` text
                    Client
                      |
                      v
               +-------------+
               | API Gateway |
               |    :8080    |
               +-------------+
                  /       \
                 v         v
       +---------------+  +------------------+
       | Product       |  | Inventory        |
       | Service :8081 |<--| Service :8082    |
       +---------------+  +------------------+
                |                 |
                v                 v
       +---------------+  +------------------+
       | stockwise_    |  | stockwise_       |
       | product       |  | inventory        |
       +---------------+  +------------------+
                 \             /
                  v           v
                   +---------+
                   |PostgreSQL|
                   |  :5432   |
                   +---------+
```

Each service uses a separate logical PostgreSQL database. Both databases
run in the same PostgreSQL container.

## Technology Stack

-   Java 21
-   Spring Boot 3.5.9
-   Spring Data JPA
-   Spring Cloud Gateway Server MVC
-   PostgreSQL 16
-   Gradle
-   REST API
-   Swagger / OpenAPI
-   Docker Compose
-   JUnit 5 and Mockito

## Project Structure

``` text
stockwise/
├── api-gateway/
│   ├── src/
│   ├── build.gradle
│   └── settings.gradle
├── infrastructure/
│   └── postgres/
│       └── init-databases.sh
├── inventory-service/
│   ├── src/
│   ├── build.gradle
│   └── settings.gradle
├── product-service/
│   ├── src/
│   ├── build.gradle
│   └── settings.gradle
├── docker-compose.yml
├── .env.example
└── README.md
```

## Features

### Product Service

-   Create, retrieve, update, and delete products.
-   Retrieve a product by SKU.
-   Validate product data.
-   Prevent duplicate SKUs.

### Inventory Service

-   Create inventory records for existing products.
-   Retrieve all inventory records or a record by SKU.
-   Record stock-in and stock-out transactions.
-   Prevent stock quantities from becoming negative.
-   View stock movement history.
-   Retrieve low-stock summaries.
-   Retrieve inventory distribution.

### API Gateway

-   Route product requests to Product Service.
-   Route inventory requests to Inventory Service.
-   Provide a single entry point for API clients.

## Prerequisites

-   Java JDK 21
-   Docker Engine
-   Docker Compose
-   Git

## Configuration

Create a `.env` file in the project root:

``` dotenv
POSTGRES_USER=stockwise
POSTGRES_PASSWORD=change_me
POSTGRES_DB=stockwise_product
POSTGRES_PORT=5432
```

Use a secure local password. Do not commit `.env` to Git. The values
above are example development settings; make sure they match the
database credentials configured for both services.

## Getting Started

### 1. Clone the repository

``` bash
git clone https://github.com/dnnyftryn/stockwise.git
cd stockwise
```

### 2. Configure environment variables

Create `.env` in the project root using the configuration shown above.
You can start from `.env.example` if it is included in the repository.

### 3. Start PostgreSQL

``` bash
docker compose up -d
docker compose ps
```

The PostgreSQL initialization script creates these logical databases:

-   `stockwise_product`
-   `stockwise_inventory`

### 4. Start Product Service

In a separate terminal:

``` bash
cd product-service
./gradlew bootRun
```

Product Service runs on port `8081`.

### 5. Start Inventory Service

In another terminal:

``` bash
cd inventory-service
./gradlew bootRun
```

Inventory Service runs on port `8082`.

### 6. Start API Gateway

In another terminal:

``` bash
cd api-gateway
./gradlew bootRun
```

API Gateway runs on port `8080`.

## API Documentation

Swagger UI:

  Service             URL
  ------------------- ---------------------------------------------
  Product Service     http://localhost:8081/swagger-ui/index.html
  Inventory Service   http://localhost:8082/swagger-ui/index.html

## API Endpoints

All endpoints can also be accessed through API Gateway at
`http://localhost:8080`.

### Product Service

  Method   Endpoint                    Description
  -------- --------------------------- --------------------
  POST     `/api/products`             Create a product
  GET      `/api/products`             Get all products
  GET      `/api/products/sku/{sku}`   Get product by SKU
  PUT      `/api/products/{sku}`       Update product
  DELETE   `/api/products/{sku}`       Delete product

### Inventory Service

  Method   Endpoint                           Description
  -------- ---------------------------------- ----------------------------
  POST     `/api/inventory`                   Create inventory
  GET      `/api/inventory`                   Get all inventory
  GET      `/api/inventory/{sku}`             Get inventory by SKU
  POST     `/api/inventory/{sku}/stock-in`    Record stock-in
  POST     `/api/inventory/{sku}/stock-out`   Record stock-out
  GET      `/api/inventory/{sku}/history`     Get stock movement history
  GET      `/api/inventory/low-stock`         Get low-stock summary
  GET      `/api/inventory/distribution`      Get inventory distribution

## Example Requests

Get all products:

``` bash
curl -i http://localhost:8080/api/products
```

Get inventory by SKU:

``` bash
curl -i http://localhost:8080/api/inventory/SKU-TEST-001
```

Get stock movement history:

``` bash
curl -i http://localhost:8080/api/inventory/SKU-TEST-001/history
```

Check API Gateway health:

``` bash
curl -i http://localhost:8080/actuator/health
```

## Build

Run the build from each service directory:

``` bash
./gradlew clean build
```

Repeat for `product-service`, `inventory-service`, and `api-gateway`.

## Database Management

Stop PostgreSQL while preserving its volume:

``` bash
docker compose down
```

Start it again:

``` bash
docker compose up -d
```

To remove the container and its persisted database volume, use
`docker compose down -v`. This permanently deletes the local database
data.

## Notes

-   Product Service and Inventory Service use separate logical
    databases.
-   Inventory Service communicates with Product Service to validate
    product SKUs before creating inventory records.
-   Stock movements are recorded as IN and OUT transactions.
-   API Gateway routes requests to the corresponding backend service.
-   Keep local credentials and environment files out of version control.
