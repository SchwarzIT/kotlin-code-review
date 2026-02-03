# Technical Decisions - Shopping Cart and Coupon System

## Table of Contents
1. [General Architecture](#general-architecture)
2. [Domain Modeling](#domain-modeling)
3. [Persistence](#persistence)
4. [Application Layer](#application-layer)
5. [Infrastructure Layer](#infrastructure-layer)
6. [Summary of Applied Principles](#summary-of-applied-principles)
7. [Future Considerations](#future-considerations)

---

## General Architecture

### Hexagonal Architecture
Major migration implementing hexagonal architecture (ports and adapters pattern) was performed in order to achieve:

- Clear separation of responsibilities across layers
- Domain logic remains independent of infrastructure concerns
- Facilitates testing through port abstraction and mocking
- Enables implementation swapping without affecting domain logic

**Project Structure**:
The codebase is organized into three main layers: 
- **Domain Layer**: Pure Kotlin code with no framework dependencies. Contains Aggregates, Value Objects, Domain Errors and Ports.
- **Application Layer**: Orchestrates use cases and coordinates domain operations.
- **Infrastructure Layer**: Contains the implementation of the ports (H2 Adapters, REST Controllers).

Inside domain and application layer, a vertical slicing approach is applied.

```mermaid
graph TD
    subgraph DriverAdapters ["Infrastructure (Driver Adapters)"]
        REST[REST Controller]
        SWAGGER[Swagger UI]
    end

    subgraph AppLayer ["Application Layer"]
        Service[Basket/Coupon Service]
    end

    subgraph DomainLayer ["Domain Layer (Core)"]
        Model[Aggregates & Value Objects]
        Ports[Repository Interfaces]
    end

    subgraph DrivenAdapters ["Infrastructure (Driven Adapters)"]
        H2[H2 Database Adapter]
        JPA[Spring Data JPA]
    end

    REST -->|DTO to Domain| Service
    SWAGGER --> REST
    Service -->|Orchestrates| Model
    Service -->|Uses| Ports
    H2 -->|Implements| Ports
    H2 -->|Uses| JPA
    
    style DomainLayer fill:#653d63,stroke:#333,stroke-width:2px
    style DriverAdapters fill:#4f4f62,stroke:#333
    style DrivenAdapters fill:#4f4f62,stroke:#333
```

### Why NOT CQRS?
I have decided to avoid CQRS pattern for this application because the domain is relatively simple (shopping carts and coupons) and doesn't exhibit the characteristics that would justify CQRS complexity. There are no extreme scalability requirements, and read/write operations don't have sufficiently different needs to warrant separate models.

This decision needs to be reconsidered if the system were to scale to millions of requests or require complex analytical queries with different data models than operational data.

### Servlet Stack over Reactive Stack
I have decided to use the standard Servlet (Blocking) stack with Spring MVC over the reactive approach. The main points for this decision are the following:

- **Domain Complexity**: The priority was to build a robust and expressive domain application that suits the needs of the project in a flexible way. The imperative model reduces cognitive load and keeps the domain logic readable and straightforward.
- **Persistence**: JPA/Hibernate was chosen for robust transaction management and strict consistency guarantees.
- **Pragmatism**: For the defined scope and requirements, a reactive approach would introduce unnecessary complexity without providing significant performance benefits. The blocking model is simpler to reason about, debug, and maintain for this use case.

---

## Domain Modeling

### Aggregates

#### Coupon Aggregate
I think the use of a technical ID alongside business code is a good practice in this domain, as a possible extra feature is to edit the coupons code to ease the work of the marketing team.

This approach separates technical identity from business identification. The technical ID serves as a stable reference for relationships and database operations, while the business code provides meaningful identification for users. This design allows the business code to be modified without breaking existing references, providing flexibility for future evolution. An alternative approach using the code as the primary key was considered but rejected due to reduced flexibility for code changes and potential performance implications of string-based foreign keys.

#### Basket Aggregate
Simple basket containing total amount without individual product details, as the basket model aligns with the requirement that the system receives a total price rather than individual products. Applied coupons are stored with their historical information (code and discount amount at the time of application), creating an immutable audit trail. The basket exposes computed properties for total discount and final amount, keeping calculations encapsulated within the aggregate.

This decision of not having products can be reconsidered depending on the big picture of the microservices environment and the ownership of each aggregate.

### Value Objects

#### Money Value Object
Create a `Money` value object instead of using `BigDecimal` directly as the Money value object provides clear semantics and type safety. It prevents mixing BigDecimal values from different concepts and provides convenient operators for monetary calculations.

---

## Persistence

### Basket-Coupon Relationship
A Many-to-Many relationship with denormalized join table is used for this relation.
A single coupon can be applied to multiple baskets, and a basket can have multiple coupons applied. The join table stores a historical snapshot including the code and discount amount at the time of application. This denormalization eliminates the need for joins with CouponEntity when reading baskets, improving query performance. An alternative approach using a foreign key to CouponEntity was considered but rejected due to increased query complexity and the need for historical accuracy.

### Port Naming Convention
I usually use `ForFindingX` and `ForStoringX` instead of `XRepository` for port naming.
This naming convention is more expressive about purpose rather than pattern, remains independent of persistence technology, and naturally separates read from write operations without requiring full CQRS implementation.

### Store vs Upsert Semantics
Following the same intentional approach for port, using `store()` expresses that performs INSERT operations; idempotency is managed at the application layer
This approach maintains clear semantics where creation implies insertion. Errors become explicit rather than hidden, and idempotency is controlled at the application layer where business logic resides. The application service checks for existing records before attempting to store, returning the existing record if found (idempotent behavior) or creating a new one otherwise. An upsert approach was rejected as it would obscure potential logic errors and violate the principle of explicit behavior.

---

## Application Layer

### Application Services Over Individual Use Cases
For projects of this size, I prefer to use consolidated Application Services rather than individual Use Case classes per operation.
As for simple domains, consolidated services provide sufficient separation of responsibilities without the overhead of individual use case classes. This pragmatic approach reduces the number of files and classes while maintaining clear boundaries. Individual use cases would constitute over-engineering for this scale and could be introduced later if the complexity increases.

### Eliminating Unnecessary Wrapper Methods
Some unnecessary wrapper methods were cleaned as they were only gold-plating of ports.
Following the YAGNI principle (You Aren't Gonna Need It), methods that add no business logic or coordination should be eliminated. Services that need to query data should call the port directly rather than through an unnecessary intermediary method. This reduces code volume and cognitive load without sacrificing any functionality.

### Exception Handling Strategy
Domain-specific typed exceptions handled globally as typed exceptions (CouponNotFoundException, BasketNotFoundException, CouponNotApplicableException) provide clear semantics about what went wrong. Global exception handling through Spring's @RestControllerAdvice centralizes error response formatting and keeps controllers focused on happy path logic, avoiding scattered try-catch blocks.

---

## Infrastructure Layer

### Semantic HTTP Status Codes
In order to build a more RESTful API, I decided to use appropriate HTTP status codes for each operation type

**Implementation**:
- 201 Created for successful resource creation with Location header
- 404 Not Found for missing resources
- 400 Bad Request for validation failures
- 200 OK for successful queries and updates

This approach improves API usability and align with REST conventions. Clients can handle responses appropriately based on standard status codes without needing to parse response bodies for error detection.

---

## Summary of Applied Principles

### SOLID Principles
- **Single Responsibility Principle**: Each class has a single, well-defined responsibility
- **Open/Closed Principle**: Open for extension through ports, closed for modification
- **Liskov Substitution Principle**: Well-defined interfaces enable proper substitution
- **Interface Segregation Principle**: Specific ports (ForFinding, ForStoring) rather than bloated interfaces
- **Dependency Inversion Principle**: Dependencies on abstractions (ports) rather than concrete implementations

### Domain-Driven Design
- Aggregates with protected invariants and clear boundaries
- Value Objects for domain concepts requiring type safety
- Ports and adapters (hexagonal architecture)
- Application services coordinate use cases without business logic
- Business logic resides in the domain layer, not in services

### Clean Code Practices
- Expressive naming that reveals intent
- Small, focused functions with single responsibilities
- Immutability as the default approach
- Explicit error handling with typed exceptions
- YAGNI principle—avoiding speculative generality

### Pragmatism
- Appropriate pattern selection based on actual needs
- Application Services over individual Use Cases for simpler domains
- Code elimination when it provides no value
- Simplicity preferred over unnecessary complexity

---

## Future Considerations

### Testing Strategy (Out of Current Scope)
Black-Box ("E2E") tests should be implemented to ensure the whole service works as expected for each iteration

### Potential Enhancements (Out of Current Scope)
- Event sourcing if complete audit trail becomes required
- CQRS if read and write patterns diverge significantly
- Coupon caching if high concurrency becomes an issue
- Domain events for communication between bounded contexts
- Performance monitoring and optimization based on actual usage patterns
- Sanitization of the env variables, ie: using a secret manager + kubernetes Secrets/ConfigMaps
- Distributed Locking (e.g., via Redis or ShedLock) to handle global coupon usage limits strictly, preventing race conditions where the limit is exceeded due to concurrent requests
- Dynamic Rule Engine implementation (replacing current hardcoded checks) to support complex scenarios like "Buy X get Y", category-specific discounts, or time-window constraints without changing code
- API Rate Limiting (e.g., Bucket4j or API Gateway level) to prevent coupon code enumeration attacks (brute-force guessing of codes)