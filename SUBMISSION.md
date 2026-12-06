# Yubi Engineering Campus Challenge — Submission

**Problem 1: High-Precision Bond Pricing Engine**

- **Candidate:** Thamarai Selvi Geevananthan
- **Institution:** Vellore Institute of Technology (VIT Vellore)
- **Roll Number:** 23BDS0190
- **GitHub Repository:** https://github.com/Thamarai-selvi-01/bond-pricing-engine
- **Target Commit SHA:** e2059b195dd52a2fad86bee550ec597bbf5090e2

## 1. Problem Definition

The objective is to develop a deterministic bond pricing engine capable of generating cash flows, calculating clean and dirty prices, accrued interest, yield to maturity (YTM), and interest-rate risk metrics while supporting different coupon frequencies and day-count conventions.

## 2. Solution Approach and Use Case

The solution is implemented as a Java 21 Spring Boot REST application. It accepts bond details and valuation parameters through JSON APIs and returns pricing and risk results.

The engine also includes an illustrative market yield curve provider and a price-elasticity demand estimation module. These demonstrate how market data and demand modelling can integrate with the pricing system.

## 3. User Interface Design

The application exposes REST endpoints:

- `POST /api/v1/bonds/price` — calculates bond price and risk metrics.
- `POST /api/v1/bonds/yield-to-maturity` — estimates YTM from dirty market price.
- `GET /actuator/health` — reports application health.

JSON requests and responses provide a simple integration interface for external applications.

## 4. System Architecture and Technical Approach

The application follows a layered architecture:

- **Domain:** Bond, coupon frequency, day-count conventions and cash-flow models.
- **Schedule:** Generates maturity-anchored coupon schedules.
- **Convention:** Calculates day-count fractions.
- **Pricing:** Calculates present value, accrued interest and clean price.
- **Risk:** Calculates YTM, Macaulay duration, modified duration and convexity.
- **Market Data:** Supplies an illustrative yield curve with linear tenor interpolation.
- **Demand:** Implements a constant-elasticity demand model.

`BigDecimal` is used for monetary calculations and controlled rounding. YTM is solved using the bisection method. The yield curve uses a sorted map for tenor lookup.

## 5. Invariants, Concurrency and Edge Conditions

The test suite validates pricing invariants, including:

- Zero yield produces the undiscounted sum of future cash flows.
- Higher yields produce lower bond prices.
- Past cash flows do not affect present value.
- Negative yields above -100% are accepted.
- Invalid dates, prices and elasticity inputs are rejected.

The calculation services are stateless, supporting independent concurrent requests. The illustrative market curve is initialized once and treated as read-only.

## 6. Empirical Tests and Performance

The project contains **42 passing automated tests**, with zero failures or errors in the recorded test run.

Docker image: `bond-pricing-engine:1.0`

The container was built successfully and verified using:

`docker run hello-world`

The application also ran inside Docker, and `/actuator/health` returned `UP`.

The first uncached Docker build took approximately 409 seconds, including base-image downloads. Application throughput and latency benchmarks have not yet been measured; no unsupported performance claims are made.

## 7. Trade-offs and Scalability

The implementation prioritizes modularity, deterministic calculations and testability. The illustrative yield curve is not a live market feed. Fractional-period discounting and demand elasticity currently use Java mathematical functions involving `double`, limiting strict arbitrary-precision guarantees.

Irregular coupon stubs are not supported. The 30/360 US implementation has remaining February month-end edge cases. The present-value timing calculation uses ACT/365, independently of the selected bond day-count convention.

At 10x scale, market-data caching, parallel independent valuation, optimized numerical routines, observability and load testing would be important improvements.

## 8. AI Assistance Audit Log

AI assistance was used for implementation guidance, debugging, test design, Docker setup and documentation.

One important limitation identified during review was the use of `Math.log()` and `Math.exp()` with `double` in fractional-period discounting. Although monetary aggregation uses `BigDecimal`, the complete calculation is not arbitrary precision. This limitation was retained transparently in the documentation rather than claiming unsupported numerical accuracy.

All implementation changes were validated through Maven tests and Docker execution.