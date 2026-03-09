# Warehouse Inventory & Product Management System

This project is a Warehouse Inventory and Product Management System built with Spring Boot and PostgreSQL. It allows you to manage products, articles, and stock safely, even in concurrent environments.

## Prerequisites
Before running the application locally, make sure you have:
- **Docker & Docker Compose** installed
- **Java 21+** (only for local builds)
- **Maven** (for building and running tests locally)

## Running the Application
The easiest way to run the system is using Docker Compose:

1. **Clone the repository:**
   ```sh
   git clone <https://github.com/mumubarak/capgemini-warehouse.git>
   cd capgemini
   ```
2. **Start the application and database:**
   ```sh
   docker-compose up --build
   ```
   This will start both the PostgreSQL database and the Spring Boot application.

3. **Access the API via Swagger UI:**
   [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

## How Stock Is Handled
The system ensures safe, atomic stock decrement to prevent overselling:
- The `ArticleRepository` performs a single SQL update to reduce stock only if enough is available:
  ```java
  @Modifying
  @Query("update Article a set a.stock = a.stock - :amount where a.artId = :artId and a.stock >= :amount")
  int decrementStock(@Param("artId") String artId, @Param("amount") int amount);
  ```
- This avoids race conditions, even if multiple threads or service instances try to sell products simultaneously.

## Testing Using the API (Swagger)
After the application is running:
- Open Swagger UI:
  - [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
  - or [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- Test endpoints, for example selling a product:
  - **POST** `/v1/products/sell`
- Responses indicate success or return validation/stock errors.


## Possible Enhancements & Production Considerations

**Security:**
- Add OAuth2/JWT for authentication/authorization
- Enforce HTTPS/TLS for all endpoints

**Test Container**
- **Integration tests** use [Testcontainers](https://www.testcontainers.org/) for database isolation.
- **Unit and edge case tests** ensure correctness of stock operations.

**Transaction Management:**
- For distributed deployments, consider distributed locks (e.g., Redis) for strict ordering
- Explore Saga patterns for multi-step processes

**Microservices & DDD:**
- Split the system into separate services (Products, Articles, Sales)
- Use an API Gateway for routing and aggregation

**Observability:**
- Centralized logging (ELK stack)
- Add correlation/transaction IDs for tracing

**Reliability:**
- Implement rate limiting, circuit breakers, and health checks
- Use environment variables for all configurations

**Orchestration:**
- Use Kubernetes for container orchestration in production.

**Infrastructure:**
- Use Terraform for infrastructure provisioning and management.

## Assumptions
- The system prioritizes correctness and safety in concurrent and multi-instance scenarios.
- Optimistic locking is not required because the atomic SQL update ensures safe stock updates.
- The architecture is ready for future modularization and microservices migration.
