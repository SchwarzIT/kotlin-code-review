# Code review kotlin

## Getting Started:

### Prerequisites

- JDK 1.8 or later
- Gradle 7.5
- Spring Boot 2.7.x

To get started with this Kotlin Spring Boot project, follow these steps:

### 1. Clone the repository:

```
 git clone https://github.com/SchwarzIT/kotlin-codereview.git
```

### 2. Navigate to the project directory:

```
 cd kotlin-codereview
```

### 3. Build the project using Gradle:

```
 ./gradlew clean
```

### 4. Run the application:

```
./gradlew build
```

### 5. Access the application in your browser:

- For the REST API endpoints, navigate to `http://localhost:8080/api/v1/`.
- For the Swagger UI documentation, navigate to `http://localhost:8080/swagger-ui/index.html`.

**Documentation:**

- `POST /api/v1/baskets/{basketId}/coupons` accepts a coupon code in the request body. It applies the coupon to the persisted basket and records the relation in `basket_coupon`.

- `POST /api/v1/coupons` accepts a coupon representation in the request body and creates a new coupon.

- `GET /api/v1/coupons?codes={code}` retrieves coupons filtered by coupon code.

**Postman:**

- Import `postman/coupon-api.postman_collection.json` to test the three public endpoints.
- Run the requests in order. The collection creates a unique coupon code, fetches it, then applies it to seeded basket `1`.
- Applying a coupon to the same seeded basket twice returns a conflict. Restart the app or reset the H2 database before rerunning the full collection.
