# Development Notes — Loan Evaluator Service

## Overall Approach

Built a layered Spring Boot REST service that evaluates loan applications through a clear pipeline:
**Validate → Check Eligibility → Classify Risk → Calculate Rate → Generate Offer → Persist Decision**

The project follows a test-driven, incremental development approach with focused commits at each logical step.

## Architecture

```
Controller Layer    → Receives and validates HTTP requests
Service Layer       → Orchestrates business logic
Domain Layer        → Entities, enums, and value objects
Repository Layer    → JPA-based persistence for audit trail
```

### Key Components

| Component               | Responsibility                                      |
|------------------------|-----------------------------------------------------|
| `LoanApplicationController` | REST endpoint with Bean Validation                 |
| `LoanApplicationService`    | Orchestrates the evaluation workflow               |
| `EligibilityEvaluator`      | Applies rejection rules (credit, age-tenure, EMI)  |
| `RiskClassifier`            | Maps credit score → risk band                      |
| `InterestRateCalculator`    | Computes final rate with premiums                  |
| `EmiCalculator`             | Standard EMI formula using BigDecimal              |
| `GlobalExceptionHandler`    | Translates exceptions to meaningful HTTP responses |

## Key Design Decisions

1. **Java Records for DTOs**: Used records for immutable, concise request/response objects. Records enforce immutability which is appropriate for data transfer.

2. **BigDecimal for all financial calculations**: As required, all monetary computations use `BigDecimal` with `scale = 2` and `RoundingMode.HALF_UP` to avoid floating-point precision issues.

3. **H2 In-Memory Database**: Chosen for simplicity in a submission context. The JPA entity stores the complete application decision for audit purposes, making it easy to swap to PostgreSQL or MySQL in production.

4. **Single responsibility components**: Each business rule (EMI calculation, risk classification, interest rate, eligibility) is in its own Spring component. This makes them independently testable and replaceable.

5. **Two-stage EMI check**: Eligibility uses base rate (12%) for the 60% EMI check, while offer generation uses the final calculated rate for the 50% EMI check. This ensures applicants aren't rejected based on premiums they might not receive.

6. **Validation at the boundary**: Bean Validation annotations on DTOs catch invalid input early, before any business logic executes. The `GlobalExceptionHandler` converts these into structured error responses.

## Trade-offs Considered

- **In-memory DB vs. file-based**: Chose in-memory for simplicity; data does not survive restarts, but this is acceptable for a demo/assessment service.
- **Records vs. classes for DTOs**: Records are more concise but less flexible (no inheritance). For this use case, the trade-off favors simplicity.
- **No Lombok**: Avoided Lombok to keep the build simple and explicit. The JPA entity uses standard getters/setters; DTOs use records.
- **Rejection reasons as comma-separated string in DB**: Simpler than a separate table for a single-offer model. In production, a normalized structure would be preferable.

## Assumptions

1. **Single offer model**: The specification asks for one offer based on requested tenure. No alternative tenures are explored.
2. **EMI eligibility check uses base rate (12%)**: The 60% EMI check during eligibility uses the base annual rate, not the final rate with premiums. This is a conservative approach — if an applicant can't afford the base rate EMI, they certainly can't afford a higher rate.
3. **Age-tenure calculation**: Tenure in months is converted to years using `Math.ceil()` for the age-tenure check (e.g., 13 months = 2 years).
4. **Loan amount 50,00,000**: Interpreted as 50 lakhs (5,000,000) in the Indian numbering system.
5. **Stateless evaluation**: Each request is evaluated independently with no session state.

## Improvements With More Time

1. **Persistent database** (PostgreSQL) with Flyway migrations for production readiness
2. **API documentation** with SpringDoc/OpenAPI (Swagger UI)
3. **Request logging and audit trail** with proper timestamps and traceability
4. **Rate limiting** to prevent abuse of the evaluation endpoint
5. **Configuration externalization** — move business rules (thresholds, premiums) to application properties for easier tuning without code changes
6. **More comprehensive edge-case tests** — boundary conditions, concurrent requests, database failure scenarios
7. **Docker support** with a Dockerfile and docker-compose for easy deployment
8. **Input sanitization** for the applicant name field to prevent injection attacks
9. **GET endpoint** to retrieve application status by ID for audit queries
10. **Structured logging** with correlation IDs for request tracing in production
