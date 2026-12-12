# CampusHub – Runnable Scenarios

## 1. Overview

This document describes the runnable scenarios used to demonstrate the CampusHub reservation system and its implemented GoF design patterns.

The main demonstration is provided by `FacadeDemo`, which uses `CampusHubFacade` to execute reservation workflows through the integrated system components.

Additional automated tests verify specific pattern behavior, including Proxy access control and Singleton instance management.

## 2. Main Demo Class

**Class:** `com.campushub.scenarios.FacadeDemo`

**Main method:** `main(String[] args)`

The demo initializes the database, applies schema extensions, seeds sample data if the database is empty, and then executes the reservation scenarios.

### Prerequisites

- JDK installed.
- Maven wrapper available in the project.
- Database initialized by the application.

### How to Run

Compile the project:

```powershell
.\mvnw.cmd compile
```

Then open the project in the IDE and run:

`com.campushub.scenarios.FacadeDemo.main()`

The demo initializes the database and prepares sample data before executing the scenarios.

## 3. Demonstrated Scenarios

### Scenario 1: Study Room Booking

**Action:** A student books a study room for the following day at 10:00 AM.

**Patterns involved:**
- Factory Method
- Builder
- Chain of Responsibility
- Proxy (integrated through the booking flow)
- Facade

**Expected behavior:**
- The appropriate resource creator is selected.
- The reservation request is constructed using the corresponding builder.
- Approval requirements are evaluated.
- The booking is processed through the reservation proxy.
- The facade coordinates the workflow.

### Scenario 2: Booking Conflict and Waitlist

**Action:** Another student attempts to book the same study room at the same time, then joins the waitlist.

**Patterns involved:**
- Strategy
- Facade

**Expected behavior:**
- The conflict-checking strategy detects that the time slot is already occupied.
- The second booking is rejected because of the conflict.
- The student can join the waitlist for the requested time slot.

### Scenario 3: Laboratory Booking with Expired Safety Training

**Action:** A student whose safety training has expired attempts to book a laboratory.

**Pattern involved:**
- Chain of Responsibility

**Expected behavior:**
- The eligibility handler checks the user's requirements.
- The invalid training status causes the request to be rejected.

### Scenario 4: Laboratory Booking Requiring Approval

**Action:** A user with valid safety training attempts to book a laboratory.

**Pattern involved:**
- Chain of Responsibility

**Expected behavior:**
- The eligibility check passes.
- The approval chain evaluates the safety review and administrative approval requirements.
- The reservation is created with a pending approval status when review is required.

### Scenario 5: Equipment Loan

**Action:** A student borrows a portable projector.

**Patterns involved:**
- Factory Method
- Builder
- Proxy (integrated through the booking flow)
- Facade

**Expected behavior:**
- The equipment creator constructs the appropriate resource.
- The equipment loan builder prepares the reservation request.
- The facade coordinates the booking workflow.

### Scenario 6: External Calendar Export

**Action:** The demo exports the first reservation to the external calendar service.

**Pattern involved:**
- Adapter

**Expected behavior:**
- `CalendarAdapter` implements the application's `CalendarExporter` interface.
- It converts the reservation information into the format expected by `ExternalCalendarService`.
- The external service receives the calendar entry.

### Scenario 7: Cancellation and Waitlist Notification

**Action:** The demo cancels the first reservation.

**Patterns involved:**
- State
- Observer
- Singleton

**Expected behavior:**
- The reservation's state handles the cancellation transition.
- The facade publishes cancellation and slot-release events.
- The registered observers receive the events.
- The waitlist promotion observer processes the released slot and attempts to offer it to the next eligible waitlisted user.
- The notification observer handles supported notification events.
- The event publisher is obtained through its Singleton instance.

## 4. Additional Automated Test Scenarios

Some pattern behaviors are verified through JUnit tests rather than separate steps in `FacadeDemo`.

### Scenario 8: Reservation Proxy Access Control

**Test class:** `com.campushub.access.ReservationProxyTest`

**Pattern:** Proxy

**Run command:**

```powershell
.\mvnw.cmd -Dtest=ReservationProxyTest test
```

**Tested behaviors:**
- Suspended accounts cannot make reservations.
- Reservations with past start times are denied.
- Student booking duration is limited to two hours.
- Teaching assistant booking duration is limited to three hours.
- Staff booking duration is limited to four hours.
- Faculty booking duration is limited to six hours.
- Role-based duration limits are returned correctly.
- Denial messages are updated correctly.
- Valid bookings are allowed.
- Overlapping bookings are rejected.

### Scenario 9: Reservation Event Publisher and Singleton

**Test class:** `com.campushub.waitlist.ReservationEventPublisherTest`

**Patterns:** Observer and Singleton

**Run command:**

```powershell
.\mvnw.cmd -Dtest=ReservationEventPublisherTest test
```

**Tested behaviors:**
- `getInstance()` returns the same publisher instance.
- Subscribed observers receive published events.
- Unsubscribed observers do not receive events.
- All subscribed observers receive the published event.
- Reservation event data is stored correctly.

## 5. Design Patterns Covered

| Design Pattern | Category | Demonstration / Verification |
|---|---|---|
| Factory Method | Creational | FacadeDemo – study room and equipment booking |
| Builder | Creational | FacadeDemo – construction of reservation requests |
| Adapter | Structural | FacadeDemo – external calendar export |
| Facade | Structural | FacadeDemo – coordination through CampusHubFacade |
| Proxy | Structural | Integrated booking flow and ReservationProxyTest |
| Strategy | Behavioral | FacadeDemo – booking conflict detection |
| Observer | Behavioral | FacadeDemo cancellation flow and ReservationEventPublisherTest |
| State | Behavioral | FacadeDemo – reservation cancellation |
| Chain of Responsibility | Behavioral | FacadeDemo – eligibility and approval checks |
| Singleton | Creational | ReservationEventPublisherTest – shared publisher instance |

## 6. Notes and Limitations

- The demo uses sample users and resources identified by their seeded email addresses and resource names.
- The requested booking date is calculated dynamically as the next day.
- The demo uses reservation ID `1` for the calendar export and cancellation steps. The database should contain the expected first reservation for these steps to demonstrate the intended workflow.
- The output depends on the current database contents and whether sample data has already been seeded.
- The demo is intended for development and demonstration purposes, not production deployment.
- Proxy access-control rules and Singleton instance behavior are also verified through their dedicated automated test classes.
