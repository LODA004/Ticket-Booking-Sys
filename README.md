# Ticket Booking System — Milestone 2

Software Testing (2010031410)

This small Java project tests booking logic without a database, external payment service or user interface.

## Build and test
Install JDK 17 or later and Apache Maven 3.9 or later. Run from the repository root:

```sh
mvn clean test
```

JUnit 5 and Mockito are fetched by Maven on the first run. An internet connection or a configured dependency cache is required. Check the test summary printed by Maven. The tests use mocked payment, notification and repository interfaces; no live transactions are made.

## Design
- `BookingRequest`: customer ID, event ID, quantity 1–5 and positive price in cents.
- `BookingManager.book`: validates the request, checks availability, calculates and charges the discounted final amount, saves a paid booking, sends confirmation and returns a status.
- `IPaymentGateway`: returns a nonblank transaction ID or throws the checked `PaymentException`. Null/blank IDs are defensively treated as failure.
- `IEventRepository` and `INotificationService`: persistence and confirmation ports injected through the constructor.
- `BookingResult`: SUCCESS, INVALID_REQUEST, SOLD_OUT or PAYMENT_FAILED. Failure has a null transaction ID.
- Monetary totals use long arithmetic; individual prices remain int.

## Milestone 2 discount extension

`BookingRequest` now also carries customer type, orders in the last year, and newsletter subscription. Its original four-argument constructor defaults to NEW, zero orders and no subscription. `DiscountCalculator.calculate` returns 5% base plus the newsletter, customer-type and loyalty bonuses, capped at 15%. It rejects null type, negative orders and infeasible NEW customers with 10 or more orders via IllegalArgumentException. BookingManager maps invalid customer information to INVALID_REQUEST before dependency use.

The subtotal and final charged amount remain in cents. Integer division discards a fractional cent from the discount. For example a subtotal of 505 cents with a 7% discount produces a discount of 35 cents and a final charge of 470 cents.

## Tests
`BookingManagerTest` verifies success and exact interactions, representative invalid requests with zero dependency use, sold-out events, payment exception and invalid transaction IDs, and valid quantity boundaries. The expected amounts are explicitly stated and updated for the new base discount. `DiscountCalculatorTest` automates six constrained pairwise rows and focused invalid, infeasible and cap scenarios. A focused booking test verifies the exact 470-cent charge.

## Repository and submission
The history in this reference repository records actual development steps by an assistant. It is not evidence of contribution by a named student. The group must review and run the tests, make meaningful commits under their own GitHub accounts, fill the contribution matrix and declarations honestly, and publish the same repository for both milestones. Use the instructor-provided starter and templates if required.

## Contributor Notes

Updated project documentation.

Milestone 1 remains available in the `milestone-1` tag. The cumulative report contains the design, observed reference TDD evidence and AI-use log. To create a Moodle repository bundle from the final checked commit:

```sh
git bundle create repository.bundle --all
git bundle verify repository.bundle
git rev-parse HEAD
```
