# TascaEats - Food Delivery 🍽️

**Software Systems Construction - Phase 3**
Faculty of Sciences, University of Lisbon · Computer Engineering · 2025/2026

---

## Team

| Name              | Student ID |
|-------------------|------------|
| Tiago Leite       | 61863      |
| Rodrigo Frutuoso  | 61865      |
| Simão Alexandre   | 61874      |

---

## Demonstration Videos

| Video                                               | Link           |
|-----------------------------------------------------|----------------|
| Full demo of Phase 1 use cases                      | [watch video](https://youtu.be/qX6VBcA2L3c) |
| Full demo of Phase 2 use cases                      | [watch video](https://youtu.be/iMTtWbE4Zqc) |
| Migration and Microservices Architecture (Phase 3)  | [watch video](https://youtu.be/0F5fZr_SWEQ) |

---

## Project Context

The Spanish consultancy **Compadres Sempre Saciados (CSS)** identified an opportunity in the Portuguese home delivery market and decided to create **TascaEats**, a food delivery system.

In **Phase 1**, the focus was on developing the backend as a monolithic system, exposing business logic exclusively through a **REST API**.

In **Phase 2**, the focus was on **backend refactoring** and developing two graphical interfaces:

- **Web Interface (Thymeleaf)** — Server-side rendering for customer-facing views and operations.
- **Native Interface (JavaFX + gRPC)** — Desktop application for administrative data entry and management.

### What's New in Phase 3: Migration to Microservices

As the system grew, we migrated the monolith to a **Microservices Architecture**, focusing on extracting the **Delivery** domain.

- **Domain Separation**: The Delivery domain was moved to the `tascaeats-delivery` microservice.
- **Asynchronous Communication**: We use **Apache Kafka** for event-driven communication between services.
- **Data Isolation**: Each service has its own PostgreSQL database.
- **Reverse Proxy**: **Nginx** is configured to route REST and gRPC requests centrally.
- **Eventual Consistency**: Services synchronize state via messages.

---

The project is organized into 4 Maven modules:

```
tascaeats/
├── pom.xml                  # Parent POM (multi-module)
├── nginx.conf               # Reverse proxy configuration
├── tascaeats-api/           # gRPC contracts (.proto) and generated classes
├── tascaeats-server/        # Monolith (Catalog, Orders, Users)
├── tascaeats-delivery/      # NEW: Delivery microservice (Kafka + isolated DB)
└── tascaeats-client/        # JavaFX client (native interface)
```

### Infrastructure Technologies (Phase 3)

| Component      | Technology     | Description |
|----------------|----------------|-------------|
| Reverse Proxy  | Nginx          | Single entry point (port 80) |
| Messaging      | Apache Kafka   | Asynchronous communication between services |
| Orchestration  | Docker Compose | Manages containers and internal network |
| Databases      | PostgreSQL     | Two isolated instances (Monolith and Delivery) |

### Communication

| Interface | Technology | Backend communication |
|-----------|-----------:|----------------------|
| Web       | Thymeleaf  | REST endpoints (server-side rendering via port `80`) |
| Native    | JavaFX     | gRPC (via port `9090`) |
| REST API  | Swagger    | HTTP REST (via port `80`) |

---

## Use Cases — Interface Distribution

### Web Interface (Thymeleaf)

| #     | Use Case                                         |
|-------|--------------------------------------------------|
| **B** | Customer registration                             |
| **I** | Search restaurant products (with filters)         |
| **J** | Create an order                                  |

### Both Interfaces

| #     | Use Case                                         |
|-------|--------------------------------------------------|
| **A** | Login with mock authentication                   |
| **E** | Search restaurants (with filters)                |
| **N** | Cancel an order                                  |

### Native Interface (JavaFX + gRPC)

| #     | Use Case                                         |
|-------|--------------------------------------------------|
| **C** | Register administrators and couriers             |
| **D** | Inspect, remove and update users                 |
| **F** | Manage restaurants                               |
| **G** | Manage menus                                     |
| **H** | Manage products                                  |
| **K** | Register and process payments                    |
| **L** | Update order state                               |
| **M** | Assign a courier to an order                     |
# TascaEats - Food Delivery 🍽️

**Software Systems Development - Phase 3**
Faculty of Sciences, University of Lisbon · Computer Engineering · 2025/2026

---

## Team

| Name              | Student ID |
|-------------------|------------|
| Tiago Leite       | 61863      |
| Rodrigo Frutuoso  | 61865      |
| Simão Alexandre   | 61874      |

---

## Demo Videos

| Video                                           | Link                                            |
|-------------------------------------------------|-------------------------------------------------|
| Full demonstration of Phase 1 use cases         | [watch video](https://youtu.be/qX6VBcA2L3c)     |
| Full demonstration of Phase 2 use cases         | [watch video](https://youtu.be/iMTtWbE4Zqc)     |
| Migration and Microservices Architecture (Phase 3) | [watch video](https://youtu.be/0F5fZr_SWEQ) |

---

## Overview

The Spanish consultancy **Compadres Sempre Saciados (CSS)** identified an opportunity in the home delivery market in Portugal and decided to create **TascaEats**, a food delivery system.

In **Phase 1** the focus was the backend implemented as a monolith exposing business logic via a **REST API**.

In **Phase 2** the focus was on **backend refactoring** and developing two graphical interfaces:

- **Web Interface (Thymeleaf)** — Server-side rendered views for customer interactions.
- **Native Interface (JavaFX + gRPC)** — Desktop application for administrative data management.

### Phase 3 Highlights: Migration to Microservices

As the system grew, we migrated the monolith to a **microservices architecture**, extracting the **Delivery** domain.

- **Domain Separation**: Delivery domain moved to the `tascaeats-delivery` microservice.
- **Asynchronous Communication**: Using **Apache Kafka** for event-driven messaging.
- **Data Isolation**: Each service has its own PostgreSQL database.
- **Reverse Proxy**: Nginx routes REST and gRPC requests centrally.
- **Eventual Consistency**: Services synchronize state via messages.

---

The project is organized as a Maven multi-module repository:

```
tascaeats/
├── pom.xml                  # Parent POM (multi-module)
├── nginx.conf               # Reverse proxy configuration
├── tascaeats-api/           # gRPC contracts (.proto) and generated classes
├── tascaeats-server/        # Monolith (Catalog, Orders, Users)
├── tascaeats-delivery/      # NEW: Delivery microservice (Kafka + isolated DB)
└── tascaeats-client/        # JavaFX client (native interface)
```

### Infrastructure Technologies (Phase 3)

| Component        | Technology     | Description                                 |
|------------------|----------------|---------------------------------------------|
| Reverse Proxy     | Nginx          | Single entry point (port 80)                |
| Messaging         | Apache Kafka   | Asynchronous communication between services |
| Orchestration     | Docker Compose | Container and network management            |
| Databases         | PostgreSQL     | Separate DB instances (Monolith & Delivery) |

### Communication

| Interface  | Technology | Backend communication            |
|------------|------------|----------------------------------|
| Web        | Thymeleaf  | REST endpoints (server-side)     |
| Native     | JavaFX     | gRPC (port `9090`)               |
| API REST   | Swagger    | HTTP (port `8080`)               |

---

## Use Cases — Interface Distribution

### Web Interface (Thymeleaf)

| #   | Use Case                                 |
|-----|------------------------------------------|
| B   | Customer registration                     |
| I   | Search products of a restaurant (filters) |
| J   | Create an order                           |

### Both Interfaces

| #   | Use Case                                 |
|-----|------------------------------------------|
| A   | Login with mock authentication            |
| E   | Search restaurants (filters)              |
| N   | Cancel an order                           |

### Native Interface (JavaFX + gRPC)

| #   | Use Case                                         |
|-----|--------------------------------------------------|
| C   | Register admins and couriers                      |
| D   | Inspect, remove, and update users                 |
| F   | Manage restaurants                                |
| G   | Manage menus                                      |
| H   | Manage products                                   |
| K   | Register and process payments                     |
| L   | Update order status                                |
| M   | Assign a courier to an order                       |

### API REST (Swagger)

All Phase 1 use cases remain available via the REST API:

| Resource      | Base URL           |
|---------------|--------------------|
| Authentication| `/api/auth`        |
| Users         | `/api/users`       |
| Restaurants   | `/api/restaurants` |
| Products      | `/api/products`    |
| Menus         | `/api/menus`       |
| Orders        | `/api/orders`      |
| Payments      | `/api/payments`    |
| Deliveries    | `/api/deliveries`  |
| Addresses     | `/api/addresses`   |
| Reviews       | `/api/reviews`     |

---

## Implemented Filters

### User Filters
- By name, user type, number of orders (customers), number of deliveries (couriers)

### Restaurant Filters
- By name, address, cuisine type, opening hours (open/closed), number of orders, number of reviews, average price

### Product Filters
- By name, price (min/max), category, availability, popularity (number of orders in a time window)

### Menu Filters
- By name, number of associated products, average product price

---

## Business Rules

1. Restrictive cancellation — Orders can be cancelled only when in state `CREATED` or `PAID`.
2. Product soft-delete — Products with order history are deactivated (not removed).
3. Closed restaurant → Does not accept orders.
4. Unavailable product → Cannot be added to orders.
5. Payment before preparation — Order does not progress to `PREPARING` without payment.
6. Single payment — An order can have only one payment.
7. Correct amount — The paid amount must match the order total.
8. Unique email — No two users may share the same email.
9. Role-based permissions — `CUSTOMER` creates orders, `RESTAURANT_ADMIN` manages restaurants, `COURIER` delivers.
10. Inactive users → Cannot log in or create orders.
11. Automatic courier assignment — The system selects an available courier.
12. Shared menus — Changes in a menu are reflected in all restaurants that share it.
13. Multiple addresses — A customer can have multiple addresses and choose one per order.
14. Multi-restaurant orders — An order may contain products from different restaurants.

---

## Tests

Integration tests (`@SpringBootTest`) run against an in-memory H2 database:

| Test Class                 | Service Tested       | Covered Use Cases                                   |
|---------------------------|----------------------|-----------------------------------------------------|
| `AuthServiceTest`         | `AuthService`        | A — Login (mock)                                    |
| `UserServiceTest`         | `UserService`        | B, C, D — User registration and management          |
| `RestaurantServiceTest`   | `RestaurantService`  | E, F — Restaurant search and management             |
| `ProductServiceTest`      | `ProductService`     | H, I — Menu management and product search           |
| `OrderServiceTest`        | `OrderService`       | J, L, N — Create, update and cancel orders          |
| `PaymentServiceTest`      | `PaymentService`     | K — Payment processing                              |
| `DeliveryServiceTest`     | `DeliveryService`    | M — Courier assignment                              |

To run tests:

```bash
mvn test -pl tascaeats-server
```

---

## Domain Entities

| Entity         | Description                                                      |
|----------------|------------------------------------------------------------------|
| `AppUser`      | User (Customer, Admin, Courier) with multiple addresses           |
| `Address`      | Address associated with a user                                   |
| `Restaurant`   | Restaurant with cuisine type, opening hours and reviews          |
| `Product`      | Product in the menu (with category)                              |
| `Menu`         | Shareable menu between restaurants                               |
| `Order`        | Multi-restaurant order with delivery address                     |
| `OrderItem`    | Line item (product + quantity)                                   |
| `Payment` (abstract) | Base payment (subtypes: Multibanco, MBWay, Cash)         |
| `Review`       | Restaurant review by a customer                                   |
| `Delivery`     | Delivery associated to an order and a courier                     |

### Class Diagram

The domain class diagram is available in the [`docs/`](docs/) folder:

- [`diagrama_classes.png`](docs/diagrama_classes.png) — Visual diagram
- [`diagrama_classes.mmd`](docs/diagrama_classes.mmd) — Mermaid source

---

## How to Run the Project

### Prerequisites

- Docker and Docker Compose installed
- Java 17+ and Maven 3.9+ (for the JavaFX client)

### 1. Start the services (Docker)

```bash
docker-compose up -d --build
```

To inspect the logs of the running services in real-time:
```bash
# Monolith logs
docker logs -f java_monolith

# Delivery microservice logs (with timestamps)
docker logs -f -t java_delivery
```

This brings up all required infrastructure:

| Service         | Host Port (Exposed) | Internal Port (Docker Network) | Description                                  |
|-----------------|---------------------|--------------------------------|----------------------------------------------|
| `nginx` (REST)  | `80`                | `80`                           | Entry point for REST (routes to Thymeleaf/Swagger) |
| `nginx` (gRPC)  | `9090`              | `9090`                         | Entry point for gRPC (routes to JavaFX)      |
| `pgserver`      | None                | `5432`                         | Monolith database                            |
| `pgdelivery`    | None                | `5432`                         | Delivery microservice database               |
| `kafka`         | None                | `9092`                         | Kafka broker                                 |
| `springbootapp` | None                | `8080` (REST) / `9090` (gRPC)  | Monolith                                     |
| `deliveryapp`   | None                | `8081`                         | Delivery microservice                        |

### 2. Access the interfaces

- Web (via proxy): http://localhost/
- Swagger (via proxy): http://localhost/swagger-ui.html
- JavaFX client: continues to target `localhost:9090` (now routed by Nginx)

### 3. Web Interface (Thymeleaf)

Open in your browser:

- Home: http://localhost/
- Login: http://localhost/login
- Restaurant search: http://localhost/search

The web interface allows: customer registration, searching restaurants and products (with filters), creating orders and cancelling orders.

### 4. API (Swagger)

- Swagger UI: http://localhost/swagger-ui.html

### 5. Run the JavaFX client (Native Interface)

Note: The Docker services should be running before launching the client.
Important: Before running the client for the first time (or after changing API/Protobuf code), ensure the project is installed to your local Maven repository:

```bash
mvn clean install -DskipTests
mvn javafx:run -pl tascaeats-client
```

This opens the JavaFX Management Panel, where you can:

| Screen                          | Functionality                                    |
|---------------------------------|--------------------------------------------------|
| C — Register Admins / Couriers | Create users with role Admin or Courier           |
| D — Manage Users               | Search, update and deactivate users               |
| F — Manage Restaurants         | Create restaurants and change open/closed status  |
| G — Manage Menus               | Create menus, add products, associate to restaurants |
| H — Manage Products            | Create and manage products per restaurant        |
| K — Payments                   | Register payments for orders                     |
| L — Order Status               | Update status (PREPARING → READY → ...)          |
| M — Assign Courier             | Assign a courier to an order                      |

### Access the database

```bash
docker exec -it pgserver psql -U user -d postgres
```

Useful `psql` commands:

- `\dt`                      — list tables
- `\d table_name`            — show table schema (e.g. `\d app_users`)
- `SELECT * FROM app_users;`  — query all rows of a table
- `\q`                       — quit `psql`

### Stop the application

```bash
docker-compose down
```

Note: `docker-compose down` removes containers and data. Use `docker-compose stop` to preserve data between restarts.

### Rebuild after code changes

```bash
docker-compose up -d --build
```

---
