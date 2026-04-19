# Smallest Multiple

REST API that finds the smallest positive number evenly divisible by all numbers in a sequential range.

> 2520 is the smallest number that can be divided by each of the numbers from 1 to 10 without any remainder.
> 360360 is the smallest number that can be divided by each of the numbers from 1 to 15 without any remainder.
> What is the smallest positive number that is evenly divisible by all of the numbers from 1 to 25?

## Prerequisites

- **JDK 25** — e.g. [Eclipse Temurin 25.0.2](https://adoptium.net/)
- `JAVA_HOME` must point to a full JDK 25 installation (with `javac`, not a JRE-only install)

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

## API Usage

| Parameter     | Default | Description                          |
|--------------|---------|--------------------------------------|
| `minDivisor` | 1       | Lower bound of the range (inclusive) |
| `maxDivisor` | 25      | Upper bound of the range (inclusive) |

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

### Error Responses

Invalid parameters return a `400 Bad Request` with an RFC 7807 `ProblemDetail` body:

```bash
curl http://localhost:8080/smallest-multiple?minDivisor=0&maxDivisor=10
```

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Invalid range"
}
```

Common invalid inputs: `minDivisor` < 1, `maxDivisor` < `minDivisor`, non-integer values.

## How It Works

The service computes the least common multiple (LCM) across the given range using the Euclidean algorithm for greatest common divisor (GCD):

```
LCM(a, b) = a / GCD(a, b) * b
```

Iterating across the range gives the result instantly — well within the 30-second upper limit, even for large divisors.

## Project Structure

- `SmallestMultipleController` — REST endpoint, returns a JSON record `{from, to, result}`
- `SmallestMultipleService` — LCM computation via iterative GCD; validates input ranges
- `GlobalExceptionHandler` — maps `IllegalArgumentException` → 400 Bad Request with `ProblemDetail` body
- `SmallestMultipleApplication` — Spring Boot entry point