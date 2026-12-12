
# CampusHub - UML Class Diagram

This document illustrates the main classes and relationships used to implement the nine design patterns in CampusHub.

## 1. Factory Method Pattern

```mermaid
classDiagram
    class ResourceCreator {
        <<abstract>>
    }
    class StudyRoomCreator
    class LaboratoryCreator
    class EquipmentCreator

    ResourceCreator <|-- StudyRoomCreator
    ResourceCreator <|-- LaboratoryCreator
    ResourceCreator <|-- EquipmentCreator

    class BookableResource {
        <<abstract>>
    }
    class StudyRoom
    class Laboratory
    class EquipmentUnit

    BookableResource <|-- StudyRoom
    BookableResource <|-- Laboratory
    BookableResource <|-- EquipmentUnit
```

## 2. Builder Pattern

```mermaid
classDiagram
    class ReservationBuilder {
        <<abstract>>
    }
    class StudySessionBuilder
    class LabSessionBuilder
    class EquipmentLoanBuilder

    ReservationBuilder <|-- StudySessionBuilder
    ReservationBuilder <|-- LabSessionBuilder
    ReservationBuilder <|-- EquipmentLoanBuilder

    class ReservationDirector
    class ReservationRequest
```

## 3. Adapter Pattern

```mermaid
classDiagram
    class CalendarExporter {
        <<interface>>
    }
    class CalendarAdapter
    class ExternalCalendarService

    CalendarExporter <|.. CalendarAdapter
```

## 4. Facade Pattern

```mermaid
classDiagram
    class CampusHubFacade {
        +book()
        +bookStudyRoom()
        +cancelReservation()
        +checkIn()
        +exportToCalendar()
        +joinWaitlist()
    }
```

## 5. Proxy Pattern

```mermaid
classDiagram
    class ReservationBooking {
        <<interface>>
    }
    class RealReservationBooking
    class ReservationProxy

    ReservationBooking <|.. RealReservationBooking
    ReservationBooking <|.. ReservationProxy
```

## 6. Strategy Pattern

```mermaid
classDiagram
    class ConflictCheckStrategy {
        <<interface>>
    }
    class StandardConflictStrategy
    class LabBufferConflictStrategy

    ConflictCheckStrategy <|.. StandardConflictStrategy
    ConflictCheckStrategy <|.. LabBufferConflictStrategy
```

## 7. Observer Pattern

```mermaid
classDiagram
    class ReservationObserver {
        <<interface>>
        +onEvent(event)
    }
    class NotificationObserver
    class WaitlistPromotionObserver
    class ReservationEventPublisher
    class ReservationEvent
    class EventType

    ReservationObserver <|.. NotificationObserver
    ReservationObserver <|.. WaitlistPromotionObserver
    ReservationEventPublisher --> ReservationObserver
    ReservationEventPublisher --> ReservationEvent
    ReservationEvent --> EventType
```

## 8. State Pattern

```mermaid
classDiagram
    class ReservationState {
        <<interface>>
    }
    class PendingState
    class ApprovedState
    class RejectedState
    class CancelledState
    class CheckedInState

    ReservationState <|.. PendingState
    ReservationState <|.. ApprovedState
    ReservationState <|.. RejectedState
    ReservationState <|.. CancelledState
    ReservationState <|.. CheckedInState
```

## 9. Chain of Responsibility Pattern

```mermaid
classDiagram
    class ApprovalHandler {
        <<abstract>>
    }
    class EligibilityHandler
    class SafetyReviewHandler
    class AdminApprovalHandler

    ApprovalHandler <|-- EligibilityHandler
    ApprovalHandler <|-- SafetyReviewHandler
    ApprovalHandler <|-- AdminApprovalHandler

    class ApprovalContext
    class ApprovalResult
    class ApprovalPlanner
```

## Notes

- `<|--` represents inheritance (extends).
- `<|..` represents interface implementation (implements).
- `-->` represents an association.
- The diagrams focus on the main classes involved in the nine design patterns.
