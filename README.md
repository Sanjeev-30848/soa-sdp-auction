# Online Auction Bidding Platform

A microservices-based Online Auction Bidding Platform developed using Spring Boot, Spring Cloud, PostgreSQL, JWT, Eureka, Feign, Resilience4j, and API Gateway.

The platform allows administrators to create auction rooms, add products, manage auctions, and allows users to participate in real-time bidding.

---

# Project Overview

The system supports three main roles:

- Admin - Creates and manages auction rooms and products.
- User - Joins auction rooms and places bids.
- Visitor - Can access publicly available information.

## Auction Flow

1. Admin creates an auction room.
2. Products are added to the auction.
3. Admin opens the auction room.
4. Users join the room.
5. Auction starts.
6. Users place bids on products.
7. The highest bidder wins the product.
8. Products without bids are marked as unsold.
9. Unsold products can be re-auctioned.
10. Auction results are stored and displayed.

---

# System Architecture

The project follows a microservices architecture where each service is responsible for a specific business functionality.

```text
                                                +----------------------+
                         |     API Gateway      |
                         |      Port: 9000      |
                         +----------+-----------+
                                    |
          +-------------------------+-------------------------+
          |                         |                         |
          v                         v                         v
 +----------------+        +----------------+        +----------------+
 |  User Service  |        | Product Service|        | Auction Service|
 |   Port: 9001   |        |   Port: 9002   |        |   Port: 9003   |
 +--------+-------+        +--------+-------+        +--------+-------+
          |                         |                         |
          |                         |                         |
          |                         |                  +------+------+
          |                         |                  |   Bidding   |
          |                         |                  |   Service   |
          |                         |                  |   Port: 9004 |
          |                         |                  +------+------+
          |                         |                         |
          +-------------------------+-------------------------+
                                    |
                                    v
                           +-------------------+
                           | Shared PostgreSQL |
                           |     Database      |
                           +-------------------+
```

## Run with Docker Compose

From the repository root, start the services and PostgreSQL with:

```sh
docker compose up --build
```

The API Gateway is available at `http://localhost:9000`, and the Eureka
dashboard is at `http://localhost:8761`. Stop the stack with
`docker compose down`. The PostgreSQL data is kept in a named volume.

Set `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_WEBHOOK_SECRET`,
`MAIL_USERNAME`, and `MAIL_PASSWORD` in the environment to enable the payment
and email integrations. The Compose defaults are intended for local
development.
