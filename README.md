# NBD

A small Spring Boot online store demonstrating Redis-backed user sessions and shopping carts.

## Requirements

- Java 17
- Maven 3.9+
- Docker with Docker Compose

## Run the application

Start Redis:

```bash
docker compose up -d redis
```

Start the application from the repository root:

```bash
mvn spring-boot:run
```

Open [http://localhost:8081](http://localhost:8081).

The application uses H2 for persistent users, products, and orders. All accounts have user access. Demo products and images are packaged from `demo-data/` and loaded on startup.

## Main pages

- `/` — product catalogue
- `/products/{id}` — product details
- `/login` — sign in
- `/register` — create an account
- `/cart` — shopping cart
- `/checkout` — place an order
- `/orders` — purchase history
- `/session/status` — check the current session
- `/swagger-ui.html` — interactive API documentation
- `/v3/api-docs` — OpenAPI JSON specification

## Redis model

- Spring Session stores authenticated sessions in Redis.
- Each cart uses the key `cart:session:{sessionId}`.
- Cart values are stored in a Redis Hash: `productId -> quantity`.
- Sessions and carts expire after five minutes of inactivity.
- Logging out or completing checkout clears the cart.

## Tests

Run all tests with:

```bash
mvn test
```

The tests cover Redis cart operations, cart validation and authorization, session status, TTL refresh, and application-context startup.

To run the real-Redis integration tests, start Redis and set:

```bash
NBD_REDIS_INTEGRATION_TESTS=true mvn test
```
