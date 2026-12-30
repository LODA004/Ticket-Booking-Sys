# Ticket Booking System — Milestone 1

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
- `BookingManager.book`: validates the request, checks availability, charges the total, saves a paid booking, sends confirmation and returns a status.
- `IPaymentGateway`: returns a nonblank transaction ID or throws the checked `PaymentException`. Null/blank IDs are defensively treated as failure.
- `IEventRepository` and `INotificationService`: persistence and confirmation ports injected through the constructor.
- `BookingResult`: SUCCESS, INVALID_REQUEST, SOLD_OUT or PAYMENT_FAILED. Failure has a null transaction ID.
- Monetary totals use long arithmetic; individual prices remain int.

## Tests
`BookingManagerTest` verifies success and exact interactions, representative invalid requests with zero dependency use, sold-out events, payment exception and invalid transaction IDs, and valid quantity boundaries. The expected amounts are explicitly stated.

## Repository and submission
The history in this reference repository records actual development steps by an assistant. It is not evidence of contribution by a named student. The group must review and run the tests, make meaningful commits under their own GitHub accounts, fill the contribution matrix and declarations honestly, and publish the same repository for both milestones. Use the instructor-provided starter and templates if required.

The report contains the design, observed reference TDD evidence and AI-use log. To create a Moodle repository bundle from the final checked commit:

```sh
git bundle create repository.bundle --all
git bundle verify repository.bundle
git rev-parse HEAD
```
