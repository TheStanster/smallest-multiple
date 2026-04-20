# Smallest Multiple

REST API that finds the smallest positive number evenly divisible by all numbers in a sequential range.

> 2520 is the smallest number that can be divided by each of the numbers from 1 to 10 without any remainder.
> 360360 is the smallest number that can be divided by each of the numbers from 1 to 15 without any remainder.
> What is the smallest positive number that is evenly divisible by all of the numbers from 1 to 25?

## Prerequisites

- **JDK 25** — e.g. [Eclipse Temurin 25.0.2](https://adoptium.net/)
- `JAVA_HOME` must point to a full JDK 25 installation (with `javac`, not a JRE-only install)
- **Spring Boot 4.0.5** (managed by the project — no separate install needed)

Adjust the `JAVA_HOME` path in the commands below to match your installation. The examples use `~/.jdks/temurin-25.0.2`.

No separate Maven install is needed — the project includes a Maven wrapper.

## Build

```bash
JAVA_HOME=~/.jdks/temurin-25.0.2 ./mvnw clean package
```

## Run

```bash
JAVA_HOME=~/.jdks/temurin-25.0.2 ./mvnw spring-boot:run
```

The server starts on port 8080 by default.

## Test

Run all tests:

```bash
JAVA_HOME=~/.jdks/temurin-25.0.2 ./mvnw test
```

Run a single test class:

```bash
JAVA_HOME=~/.jdks/temurin-25.0.2 ./mvnw test -Dtest=SmallestMultipleServiceTest
```

Run the performance proof (verifies all ranges up to 1..10,000 complete within the 30-second limit):

```bash
JAVA_HOME=~/.jdks/temurin-25.0.2 ./mvnw test -Dtest=PerformanceProofTest
```

## API Documentation

Interactive Swagger UI and the OpenAPI JSON spec are available when the server is running:

- **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## API Usage

| Parameter     | Default | Description                                      | Constraints            |
|--------------|---------|--------------------------------------------------|------------------------|
| `minDivisor` | 1       | Lower bound of the range (inclusive)              | ≥ 1                    |
| `maxDivisor` | 25      | Upper bound of the range (inclusive)              | ≥ 1, must be ≥ `minDivisor` |

**Default — divisible by all numbers from 1 to 25 (the assignment question):**

```bash
curl http://localhost:8080/smallest-multiple
```

```json
{"from":1,"to":25,"result":26771144400}
```

**Divisible by 1–10 (assignment example):**

```bash
curl http://localhost:8080/smallest-multiple?maxDivisor=10
```

```json
{"from":1,"to":10,"result":2520}
```

**Divisible by 1–15 (assignment example):**

```bash
curl http://localhost:8080/smallest-multiple?maxDivisor=15
```

```json
{"from":1,"to":15,"result":360360}
```

**Custom range — divisible by 5–10:**

```bash
curl http://localhost:8080/smallest-multiple?minDivisor=5&maxDivisor=10
```

```json
{"from":5,"to":10,"result":2520}
```

**Large range — divisible by 1–50 (exceeds `long` precision):**

```bash
curl http://localhost:8080/smallest-multiple?maxDivisor=50
```

```json
{"from":1,"to":50,"result":3099044504245996706400}
```

The result is returned as a plain JSON number regardless of size — Jackson serializes `BigInteger` without quotes or scientific notation.

### Error Responses

Invalid parameters return a `400 Bad Request` with an RFC 9457 `ProblemDetail` body. There are two types:

**Bean Validation error** — caught at the controller layer for parameter constraint violations:

```bash
curl http://localhost:8080/smallest-multiple?minDivisor=-1
```

```json
{
  "detail": "minDivisor must be greater than or equal to 1",
  "instance": "/smallest-multiple",
  "status": 400,
  "title": "Bad Request"
}
```

**Business rule violation** — caught in the service layer, e.g. `maxDivisor` less than `minDivisor`:

```bash
curl http://localhost:8080/smallest-multiple?minDivisor=10&maxDivisor=5
```

```json
{
  "detail": "Invalid range",
  "instance": "/smallest-multiple",
  "status": 400,
  "title": "Bad Request"
}
```

Common invalid inputs: `minDivisor` < 1, `maxDivisor` < `minDivisor`, non-integer values.

## How It Works

The service computes the least common multiple (LCM) across the given range using the Euclidean algorithm for greatest common divisor (GCD):

```
LCM(a, b) = a / GCD(a, b) * b
```

Iterating across the range gives the result instantly — well within the 30-second upper limit, even for large divisors.

### Overflow handling

Ranges beyond 1..42 produce results that exceed `Long.MAX_VALUE` (9.2 × 10^18). The service handles this with a two-tier strategy:

1. **Long fast-path** — starts with `long` arithmetic, checking for overflow before each multiplication (`quotient > Long.MAX_VALUE / i`). This is the common case and has zero overhead for small ranges.
2. **BigInteger fallback** — if overflow is detected, the entire computation restarts using `java.math.BigInteger` arithmetic, which has no upper bound.

The return type is `BigInteger`, so every result is exact regardless of size. Jackson serializes `BigInteger` as a plain JSON number (no quotes, no scientific notation).

## Project Structure

- `SmallestMultipleController` — REST endpoint with `@Validated` parameter constraints and OpenAPI annotations (`@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`); returns a JSON record `{from, to, result}`
- `SmallestMultipleService` — LCM computation via iterative GCD with long fast-path and BigInteger overflow fallback; validates cross-field business rules
- `GlobalExceptionHandler` — maps both `ConstraintViolationException` (Bean Validation) and `IllegalArgumentException` (business rules) → 400 Bad Request with `ProblemDetail` body
- `SmallestMultipleApplication` — Spring Boot entry point

### Test classes

- `SmallestMultipleServiceTest` — unit tests for LCM correctness, edge cases, invalid ranges, overflow handling, and BigInteger cross-validation
- `SmallestMultipleControllerTest` — MockMvc integration tests for the REST API, including error responses and endpoint performance proofs
- `PerformanceProofTest` — standalone performance proofs asserting correctness and sub-30s completion for ranges 1..25 through 1..10,000