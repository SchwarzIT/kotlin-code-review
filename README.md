# Coupon Service - Technical Challenge

This service manages coupons and baskets, applying business rules for discounts following Domain-Driven Design (DDD) principles.

## Architecture & Design Decisions

### 1. Hexagonal Architecture (Ports & Adapters)
The application is structured to decouple the **Business Logic (Domain)** from the **Infrastructure**.
- **Domain Layer**: Pure Kotlin code. No framework dependencies. Contains Aggregates, Value Objects, Domain Errors and Repository Interfaces (Ports).
- **Application Layer**: Orchestrates use cases.
- **Infrastructure Layer**: Contains the implementation of the ports (H2 Adapters, Rest Controllers).

### 2. Servlet Stack over Reactive Stack
**Decision:** I chose the standard **Servlet (Blocking)** stack with Spring MVC.
**Rationale:**
- **Domain Complexity**: The priority was to demonstrate clear DDD patterns. The imperative model reduces cognitive load and keeps the domain logic readable.
- **Persistence**: Used **JPA/Hibernate** for robust transaction management and strict consistency.
- **Pragmatism**: For the defined scope, a reactive approach would introduce unnecessary complexity without significant performance benefits.

---

## Getting Started:

### Prerequisites

- **JDK 21**
- **Gradle** (Wrapper included)
- **Spring Boot 3.x**

To get started with this Kotlin Spring Boot project, follow these steps:

### 1. Clone the repository:

```bash
 git clone https://github.com/SchwarzIT/kotlin-code-review.git
```

### 2. Navigate to the project directory:

```bash
 cd kotlin-code-review
```

### 3. Build the project using Gradle:

```bash
 ./gradlew clean build
```

### 4. Run the application:

```bash
./gradlew bootRun
```

### 5. Access the application in your browser:

- For the **REST API** endpoints, navigate to `http://localhost:8080/api/`.
- For the **Swagger UI** documentation, navigate to `http://localhost:8080/swagger-ui/index.html`.
- For the **H2 Console**, navigate to `http://localhost:8080/h2-console`

## **API Documentation:**

The API has been updated to follow RESTful conventions.

### Coupons (CouponResource - v2)

#### Create a Coupon
- **Method:** POST
- **URL:** /api/v2/coupons/create
- **Body:**
```JSON
{
"code": "SUMMER2025",
"discount": 10.00,
"minBasketValue": 50.00
}
```
- **Response:** 201 Created with the created coupon data.

#### Get Coupons
- **Method:** GET
- **URL:** /api/v2/coupons/
- **Params:** codes (List of strings, e.g., ?codes=SUMMER2025,WELCOME10)
- **Response:** List of found coupons.

### Baskets (BasketController - v2)

#### Apply Coupon to Basket
- **Method:** POST
- **URL:** /api/v2/baskets/{basketId}/coupons
- **Body:**
```JSON
{
"couponCode": "SUMMER2025"
}
```
- **Description:** Applies a specific coupon to a basket. It performs validations (coupon existence, expiration, minimum basket value) and recalculates the total.
- **Response:** `200 OK` with the updated Basket state (including applied coupons and new total).
- **Errors:**
  - `404 Not Found`: If the basket or coupon does not exist.
  - `400 Bad Request`: If the coupon is not applicable (e.g., minimum basket value not reached) or the code format is invalid.

# Technical decisions

To see the technical decisions taken for these enhancements see TECH_DECISIONS.md

# Next steps

To see the next steps that can be done for this project, see the section Future Considerations at TECH_DECISIONS.md
