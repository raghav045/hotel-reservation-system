# Hotel Reservation System - Microservices

This repository contains a microservices-based Hotel Reservation System. Below are the instructions to set up and start the services in the correct order.

## Prerequisites

*   **Java 21**: Ensure JDK 21 is installed.
*   **PostgreSQL**: A running instance on `localhost:5432`.
*   **Docker**: Required for running Kafka and Zipkin .

## 1. Infrastructure Setup

### Database Initialization
Run the `dbinitiation.sql` script to create the necessary databases and users:
```bash
psql -U postgres -f dbinitiation.sql
```

### Kafka & Monitoring
Start the infrastructure components using Docker Compose:

*   **Kafka Broker**: `localhost:9092`
*   **Kafka UI**: `localhost:9080`
*   **Zipkin**: `localhost:9411` (Ensure Zipkin is running for distributed tracing)

---

## 2. Service Startup Order

Services must be started in the following order to ensure dependencies are available.

| Step | Service | Port | Description |
| :--- | :--- | :--- | :--- |
| **1** | [hrs-spring-config-server] | 8080 | Loads configurations from the `hrs-ms-config` repository. |
| **2** | [eureka-server] | 8761 | Service registry. Depends on Config Server. |
| **3** | **Business Services** | - | These can be started in any order once Eureka is up. |
| 3a | [hrs-hotel-management] | 8081 | Manages hotel data and room availability. |
| 3b | [hrs-customer-service] | 8082 | Manages customer profiles. |
| 3c | [hrs-reservation-system] | 8083 | Orchestrates the reservation saga. |
| 3d | [hrs-payment-system] | 8084 | Process payments and refunds. |

---

## 3. Configuration Management

The system uses a centralized configuration managed by `hrs-spring-config-server`.
*   **Config Source**: [hrs-ms-config]
*   **Profiles**: Default profile is `dev`.

### Key Credentials (Dev)
*   **Config Server**: `config` / `config`
*   **Eureka Server**: `eureka_user` / (Encrypted in config)
*   **Database**: Users defined in `dbinitiation.sql` (e.g., `hotel_user`, `customer_user`).

## 4. Useful Links

*   **Eureka Dashboard**: [http://localhost:8761](http://localhost:8761)
*   **Kafka UI**: [http://localhost:9080](http://localhost:9080)
*   **Prometheus Metrics**: Available at `/actuator/prometheus` on each service.
