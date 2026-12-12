# CampusHub – Runnable Scenarios

## Overview

CampusHub includes a runnable demonstration class, `FacadeDemo`, that demonstrates the main reservation workflows through the `CampusHubFacade`.

The demo combines multiple design patterns and shows how they work together in realistic campus resource-booking scenarios.

## Demo Class

- **Package:** `com.campushub.scenarios`
- **Class:** `FacadeDemo`
- **Entry point:** `public static void main(String[] args)`

## Prerequisites

- Java Development Kit (JDK) compatible with the project's configured Java version.
- Maven.
- Project dependencies available.
- The project database must be accessible and writable.

## Running the Demo

From the project root directory, run:

```powershell
.\mvnw.cmd compile
```

Then run `FacadeDemo.main()` from the IDE (VS Code or another Java IDE) using the project's configured classpath and dependencies.

The demo initializes the database, applies schema extensions, and seeds sample data if the database is empty.

## Demonstrated Scenarios

### 1. Study Room Booking

A student books a study room for the following day at 10:00 AM.

- **Patterns demonstrated:** Factory Method, Builder, Chain of Responsibility.
- **Expected behavior:** The booking request is processed through the facade and the relevant reservation workflow.

### 2. Booking Conflict and Waitlist

Another student attempts to book the same study room at the same time.

- **Pattern demonstrated:** Strategy.
- **Expected behavior:** The conflicting booking is handled, and the student can join the waitlist for the requested time range.

### 3. Rejected Laboratory Booking

A student whose safety training has expired attempts to book a chemistry lab.

- **Pattern demonstrated:** Chain of Responsibility.
- **Expected behavior:** The booking request is rejected because the safety training is expired.

### 4. Laboratory Booking Requiring Approval

A student with valid safety training attempts to book the chemistry lab.

- **Pattern demonstrated:** Chain of Responsibility.
- **Expected behavior:** The request enters the pending state for review and approval.

### 5. Equipment Loan

A student requests to borrow a portable projector.

- **Patterns demonstrated:** Factory Method and Builder.
- **Expected behavior:** The equipment-loan booking workflow is executed.

### 6. External Calendar Export

The demo exports the first reservation to an external calendar.

- **Pattern demonstrated:** Adapter.
- **Expected behavior:** The calendar export operation is invoked through the application's calendar integration.

### 7. Cancellation and Waitlist Notification

The first reservation is cancelled.

- **Patterns demonstrated:** State and Observer.
- **Expected behavior:** The reservation is cancelled, the time slot is freed, and the waitlist promotion workflow is triggered.

## Design Patterns Covered

| Design Pattern | Demonstrated Workflow |
|---|---|
| Factory Method | Study room and equipment booking |
| Builder | Building reservation requests |
| Strategy | Booking conflict handling |
| Chain of Responsibility | Booking validation and approval |
| Adapter | External calendar export |
| State | Reservation cancellation |
| Observer | Waitlist notification and promotion |
| Facade | Unified access through `CampusHubFacade` |

## Notes

- The demo uses sample users and resources identified by their seeded email addresses and resource names.
- The requested booking date is calculated dynamically as the next day.
- The demo assumes the first reservation has ID `1` when exporting and cancelling it.
- Exact output may vary depending on the database state and whether sample data already exists.
- The demo should be run against a suitable development database, not production data.