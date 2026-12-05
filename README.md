
# High-Precision Bond Pricing Engine

A Java-based bond pricing engine built using Spring Boot. The application calculates bond prices, accrued interest, yield to maturity (YTM), duration and convexity through REST APIs.

## Features

- Bond modelling using Java records
- Coupon cash-flow generation
- Support for annual, semiannual, quarterly and monthly coupon frequencies
- Multiple day-count conventions:
  - Actual/365 Fixed
  - Actual/360
  - 30/360 US
  - Actual/Actual ISDA
- Dirty price calculation
- Clean price calculation
- Accrued interest calculation
- Yield to Maturity calculation using the bisection method
- Macaulay duration
- Modified duration
- Convexity
- REST API with request validation and centralized exception handling
- Automated unit and integration tests

## Technology Stack

- Java 21
- Spring Boot 4
- Maven
- Spring Web
- Jakarta Bean Validation
- JUnit 5
- Mockito
- Spring Boot Test

## Project Architecture

```text
src/main/java/com/yubi/bondpricing/
|
+-- api/
|   +-- controller/
|   +-- dto/
|   +-- exception/
|
+-- config/
|
+-- convention/
|
+-- domain/
|   +-- model/
|
+-- pricing/
|
+-- risk/
|
+-- schedule/
```

### Main Components

| Component | Responsibility |
|---|---|
| Bond | Represents bond attributes |
| CashFlowGenerator | Generates coupon and principal payments |
| DayCountCalculator | Calculates year fractions |
| PresentValueCalculator | Calculates discounted cash flows |
| AccruedInterestCalculator | Calculates accrued coupon interest |
| BondPricingService | Coordinates bond pricing |
| YieldToMaturityCalculator | Solves for yield using bisection |
| BondRiskCalculator | Calculates duration and convexity |

## Prerequisites

- Java 21
- Maven Wrapper (included)

Verify Java:

```bash
java -version
```

## Build and Run

Clone the repository:

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd bond-pricing-engine
```

Run automated tests:

```bash
./mvnw clean test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean test
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

Health check:

```text
http://localhost:8080/actuator/health
```

## API Documentation

### 1. Bond Pricing API

**Endpoint**

```http
POST /api/v1/bonds/price
```

**Sample Request**

```json
{
  "bondId": "BOND001",
  "faceValue": 1000,
  "couponRate": 0.08,
  "issueDate": "2025-01-01",
  "maturityDate": "2030-01-01",
  "frequency": "SEMIANNUAL",
  "dayCountConvention": "ACTUAL_365_FIXED",
  "valuationDate": "2026-01-01",
  "annualYield": 0.075
}
```

**Sample Response**

```json
{
  "dirtyPrice": 1016.87324582,
  "accruedInterest": 0,
  "cleanPrice": 1016.87324582,
  "macaulayDuration": 3.50760333,
  "modifiedDuration": 3.38082248,
  "convexity": 14.00839525
}
```

### 2. Yield to Maturity API

**Endpoint**

```http
POST /api/v1/bonds/yield-to-maturity
```

**Sample Request**

```json
{
  "bondId": "BOND001",
  "faceValue": 1000,
  "couponRate": 0.08,
  "issueDate": "2025-01-01",
  "maturityDate": "2030-01-01",
  "frequency": "SEMIANNUAL",
  "dayCountConvention": "ACTUAL_365_FIXED",
  "valuationDate": "2026-01-01",
  "marketPrice": 1016.87324582
}
```

Note: The market price supplied to the YTM endpoint is the dirty price.

**Sample Response**

```json
{
  "bondId": "BOND001",
  "marketPrice": 1016.87324582,
  "yieldToMaturity": 0.0750000000032014
}
```

## Financial Concepts

### Dirty Price

The present value of all future bond cash flows, including accrued interest.

### Clean Price

```text
Clean Price = Dirty Price - Accrued Interest
```

### Yield to Maturity

YTM is calculated by finding the annual yield that makes the present value of future cash flows equal to the supplied dirty market price.

The implementation uses the bisection method, a numerical root-finding algorithm.

### Macaulay Duration

The present-value-weighted average time to receive the bond's cash flows.

### Modified Duration

Measures the approximate sensitivity of bond price to changes in yield.

### Convexity

Measures the curvature of the relationship between bond price and yield.

## Testing

Run all tests:

```powershell
.\mvnw.cmd clean test
```

Current test status:

- 28 tests executed
- 0 failures
- 0 errors

## Current Assumptions and Limitations

- Regular coupon schedules are supported; irregular first coupon periods are not yet supported.
- Coupon payments are rounded to two decimal places.
- Present value and risk calculations currently use simplified Actual/365 timing.
- The 30/360 US implementation does not yet cover every month-end edge case.
- Numerical calculations use a combination of BigDecimal and double precision.
- The YTM solver is designed for conventional bonds with positive future cash flows.
- The YTM endpoint expects a dirty market price.

These limitations are documented to make the current calculation assumptions explicit.

## Future Improvements

- Improve day-count convention edge-case handling.
- Support irregular coupon schedules and stub periods.
- Introduce schedule-aware discounting.
- Improve numerical precision and calculation consistency.
- Add more financial benchmark tests.
- Add OpenAPI/Swagger documentation.

## Author

Developed as a bond pricing engine project using Java and Spring Boot.
