# CampusHub – UML Class Diagram

This document presents the main classes, relationships, and concrete participants involved in the ten GoF design patterns implemented in CampusHub.

## 1. Factory Method Pattern

```mermaid
classDiagram
    class ResourceCreator {
        <<abstract>>
        +createResource(name) BookableResource
        +openForBooking(name) BookableResource
    }

    class StudyRoomCreator
    class LaboratoryCreator
    class EquipmentCreator

    class BookableResource {
        <<abstract>>
        -name: String
        +getTypeName() String
        +getConflictStrategy() ConflictCheckStrategy
        +needsSafetyReview() boolean
        +needsAdminApproval() boolean
        +describe()
    }

    class StudyRoom
    class Laboratory
    class EquipmentUnit

    ResourceCreator <|-- StudyRoomCreator
    ResourceCreator <|-- LaboratoryCreator
    ResourceCreator <|-- EquipmentCreator

    BookableResource <|-- StudyRoom
    BookableResource <|-- Laboratory
    BookableResource <|-- EquipmentUnit

    ResourceCreator ..> BookableResource : creates
```

## 2. Builder Pattern

```mermaid
classDiagram
    class ReservationBuilder {
        <<abstract>>
        #request: ReservationRequest
        +getRequest() ReservationRequest
        +createNewRequest(userId, resourceId, start)
        +buildDuration()
        +buildPurpose()
        +buildApprovals()
    }

    class StudySessionBuilder
    class LabSessionBuilder
    class EquipmentLoanBuilder

    class ReservationDirector {
        -builder: ReservationBuilder
        +setBuilder(builder)
        +getRequest() ReservationRequest
        +constructRequest(userId, resourceId, start)
    }

    class ReservationRequest {
        -userId: int
        -resourceId: int
        -startTime: LocalDateTime
        -endTime: LocalDateTime
        -purpose: String
        -safetyReviewNeeded: boolean
        -adminApprovalNeeded: boolean
        +getDurationHours() double
    }

    ReservationBuilder <|-- StudySessionBuilder
    ReservationBuilder <|-- LabSessionBuilder
    ReservationBuilder <|-- EquipmentLoanBuilder

    ReservationDirector --> ReservationBuilder : uses
    ReservationBuilder --> ReservationRequest : builds
```

## 3. Adapter Pattern

```mermaid
classDiagram
    class CalendarExporter {
        <<interface>>
        +exportReservation(reservation, resourceName)
    }

    class CalendarAdapter {
        -externalCalender: ExternalCalendarService
        +exportReservation(reservation, resourceName)
    }

    class ExternalCalendarService {
        +addEntry(title, startEpochSeconds, durationMinutes)
    }

    CalendarExporter <|.. CalendarAdapter
    CalendarAdapter --> ExternalCalendarService : delegates to
```

## 4. Facade Pattern

```mermaid
classDiagram
    class CampusHubFacade {
        -reservationService: ReservationService
        -bookingProxy: ReservationProxy
        -director: ReservationDirector
        -approvalPlanner: ApprovalPlanner
        -checkInService: CheckInService
        -calendarExporter: CalendarExporter
        -publisher: ReservationEventPublisher
        -reservationDAO: ReservationDAO
        -reservationResourceDAO: ReservationResourceDAO
        -resourceDAO: ResourceDAO
        -prerequisiteDAO: PrerequisiteDAO
        -userPrereqDAO: UserPrerequisiteDAO
        -waitlistDAO: WaitlistDAO
        -approvalRequestDAO: ApprovalRequestDAO
        -approvalStepDAO: ApprovalStepDAO
        +book()
        +bookStudyRoom()
        +bookLab()
        +borrowEquipment()
        +cancelReservation()
        +checkIn()
        +joinWaitlist()
        +exportToCalendar()
    }

    class ReservationService
    class ReservationProxy
    class ReservationDirector
    class ApprovalPlanner
    class CheckInService
    class CalendarExporter
    class ReservationEventPublisher
    class ReservationDAO
    class ReservationResourceDAO
    class ResourceDAO
    class PrerequisiteDAO
    class UserPrerequisiteDAO
    class WaitlistDAO
    class ApprovalRequestDAO
    class ApprovalStepDAO

    CampusHubFacade --> ReservationService
    CampusHubFacade --> ReservationProxy
    CampusHubFacade --> ReservationDirector
    CampusHubFacade --> ApprovalPlanner
    CampusHubFacade --> CheckInService
    CampusHubFacade --> CalendarExporter
    CampusHubFacade --> ReservationEventPublisher
    CampusHubFacade --> ReservationDAO
    CampusHubFacade --> ReservationResourceDAO
    CampusHubFacade --> ResourceDAO
    CampusHubFacade --> PrerequisiteDAO
    CampusHubFacade --> UserPrerequisiteDAO
    CampusHubFacade --> WaitlistDAO
    CampusHubFacade --> ApprovalRequestDAO
    CampusHubFacade --> ApprovalStepDAO
```

## 5. Proxy Pattern

```mermaid
classDiagram
    class ReservationBooking {
        <<interface>>
        +book(user, resourceId, start, end, purpose) boolean
    }

    class ReservationProxy {
        -realBooking: ReservationBooking
        -lastMessage: String
        +book(user, resourceId, start, end, purpose) boolean
        +getLastMessage() String
        +maxHoursFor(user) int$
    }

    class RealReservationBooking {
        -reservationService: ReservationService
        +book(user, resourceId, start, end, purpose) boolean
    }

    class ReservationService

    ReservationBooking <|.. ReservationProxy
    ReservationBooking <|.. RealReservationBooking

    ReservationProxy --> ReservationBooking : delegates to
    RealReservationBooking --> ReservationService : uses
```

## 6. Strategy Pattern

```mermaid
classDiagram
    class ConflictCheckStrategy {
        <<interface>>
        +hasConflict(newRes, existingReservations) boolean
    }

    class StandardConflictStrategy
    class LabBufferConflictStrategy

    class ReservationService {
        -conflictStrategy: ConflictCheckStrategy
        +setConflictStrategy(strategy)
        +makeReservation()
        +modifyReservation()
    }

    class BookableResource {
        <<abstract>>
        +getConflictStrategy() ConflictCheckStrategy
    }

    class StudyRoom
    class Laboratory
    class EquipmentUnit

    ConflictCheckStrategy <|.. StandardConflictStrategy
    ConflictCheckStrategy <|.. LabBufferConflictStrategy

    ReservationService --> ConflictCheckStrategy : uses
    BookableResource ..> ConflictCheckStrategy : provides

    StudyRoom ..> StandardConflictStrategy : returns
    EquipmentUnit ..> StandardConflictStrategy : returns
    Laboratory ..> LabBufferConflictStrategy : returns
```

## 7. Observer Pattern

```mermaid
classDiagram
    class ReservationObserver {
        <<interface>>
        +onEvent(event)
    }

    class NotificationObserver {
        +onEvent(event)
        -titleOf(type) String
        -categoryOf(type) String
    }

    class WaitlistPromotionObserver {
        -waitlistService: WaitlistService
        -reservationDAO: ReservationDAO
        +onEvent(event)
    }

    class ReservationEventPublisher {
        -observers: List~ReservationObserver~
        +getInstance() ReservationEventPublisher
        +subscribe(observer)
        +unsubscribe(observer)
        +publish(event)
    }

    class ReservationEvent {
        -type: EventType
        -reservationId: int
        -resourceId: int
        -userId: int
        -message: String
    }

    class EventType
    class WaitlistModule
    class WaitlistService
    class ReservationDAO
    class DatabaseConnection

    ReservationObserver <|.. NotificationObserver
    ReservationObserver <|.. WaitlistPromotionObserver

    ReservationEventPublisher --> ReservationObserver : notifies
    ReservationEventPublisher ..> ReservationEvent : publishes
    ReservationEvent --> EventType : has type
    WaitlistModule ..> ReservationEventPublisher : registers observers

    NotificationObserver ..> DatabaseConnection : saves notifications
    WaitlistPromotionObserver --> WaitlistService : requests next offer
    WaitlistPromotionObserver --> ReservationDAO : retrieves reservation
```

## 8. State Pattern

```mermaid
classDiagram
    class Reservation {
        -currentState: ReservationState
        +setState(state)
        +getCurrentState() ReservationState
        +approve()
        +reject()
        +checkIn()
        +cancel()
        +getStatus() String
    }

    class ReservationState {
        <<interface>>
        +approve(reservation)
        +reject(reservation)
        +checkIn(reservation)
        +cancel(reservation)
        +getStatusName() String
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

    Reservation --> ReservationState : delegates state operations to
```

## 9. Chain of Responsibility Pattern

```mermaid
classDiagram
    class ApprovalHandler {
        <<abstract>>
        -next: ApprovalHandler
        +stepName() String
        #check(ctx) ApprovalResult
        +setNext(next) ApprovalHandler
        +handle(ctx) ApprovalResult
        +resumeAfter(stepName, ctx) ApprovalResult
    }

    class EligibilityHandler {
        +stepName() String
        #check(ctx) ApprovalResult
    }

    class SafetyReviewHandler {
        +stepName() String
        #check(ctx) ApprovalResult
    }

    class AdminApprovalHandler {
        +stepName() String
        #check(ctx) ApprovalResult
    }

    class ApprovalPlanner {
        -chain: ApprovalHandler
        +plan(ctx) ApprovalPlan
    }

    class ApprovalContext {
        -durationHours: double
        -maxHoursForRole: int
        -trainingRequired: boolean
        -trainingValid: boolean
        -safetyReviewNeeded: boolean
        -adminApprovalNeeded: boolean
    }

    class ApprovalResult {
        -status: Status
        -reason: String
        -stoppedAt: String
        +passed() ApprovalResult
        +rejected(reason) ApprovalResult
        +pending(reason) ApprovalResult
        +at(step) ApprovalResult
        +isFinal() boolean
    }

    class ApprovalPlan {
        -rejection: String
        -steps: List~String~
        +rejected(reason) ApprovalPlan
        +approved(steps) ApprovalPlan
        +isRejected() boolean
        +needsApproval() boolean
    }

    ApprovalHandler <|-- EligibilityHandler
    ApprovalHandler <|-- SafetyReviewHandler
    ApprovalHandler <|-- AdminApprovalHandler

    ApprovalPlanner --> ApprovalHandler : starts chain
    ApprovalHandler --> ApprovalHandler : next handler
    ApprovalHandler ..> ApprovalContext : checks
    ApprovalHandler ..> ApprovalResult : returns
    ApprovalPlanner ..> ApprovalPlan : creates
    ApprovalPlanner ..> ApprovalResult : processes
```

## 10. Singleton Pattern

```mermaid
classDiagram
    class ReservationEventPublisher {
        -instance: ReservationEventPublisher$
        -observers: List~ReservationObserver~
        -ReservationEventPublisher()
        +getInstance() ReservationEventPublisher$
        +subscribe(observer)
        +unsubscribe(observer)
        +publish(event)
    }

    class CampusHubFacade
    class WaitlistModule

    CampusHubFacade --> ReservationEventPublisher : gets shared instance
    WaitlistModule --> ReservationEventPublisher : gets shared instance
```

## 11. Integrated Pattern Relationships

The following diagram summarizes how the patterns cooperate in the reservation workflow.

```mermaid
classDiagram
    class CampusHubFacade
    class ResourceCreator
    class BookableResource
    class ReservationDirector
    class ReservationBuilder
    class ReservationRequest
    class ReservationProxy
    class RealReservationBooking
    class ReservationBooking
    class ReservationService
    class ConflictCheckStrategy
    class ApprovalPlanner
    class ApprovalHandler
    class Reservation
    class ReservationState
    class CalendarExporter
    class CalendarAdapter
    class ExternalCalendarService
    class ReservationEventPublisher
    class ReservationObserver
    class NotificationObserver
    class WaitlistPromotionObserver

    CampusHubFacade --> ResourceCreator : selects creator
    ResourceCreator ..> BookableResource : creates resource

    CampusHubFacade --> ReservationDirector : configures request
    ReservationDirector --> ReservationBuilder : uses builder
    ReservationBuilder --> ReservationRequest : builds

    CampusHubFacade --> ReservationProxy : requests booking
    ReservationProxy --> ReservationBooking : delegates through interface
    ReservationBooking <|.. ReservationProxy
    ReservationBooking <|.. RealReservationBooking
    RealReservationBooking --> ReservationService : calls

    BookableResource ..> ConflictCheckStrategy : provides strategy
    ReservationService --> ConflictCheckStrategy : uses

    CampusHubFacade --> ApprovalPlanner : requests approval plan
    ApprovalPlanner --> ApprovalHandler : runs approval chain

    ReservationService ..> Reservation : creates and updates
    Reservation --> ReservationState : delegates state operations

    CampusHubFacade --> CalendarExporter : exports reservation
    CalendarExporter <|.. CalendarAdapter
    CalendarAdapter --> ExternalCalendarService : adapts external service

    CampusHubFacade --> ReservationEventPublisher : publishes events
    ReservationEventPublisher --> ReservationObserver : notifies observers
    ReservationObserver <|.. NotificationObserver
    ReservationObserver <|.. WaitlistPromotionObserver
```

## Pattern Summary

| Category | Design Pattern |
|---|---|
| Creational | Factory Method |
| Creational | Builder |
| Structural | Adapter |
| Structural | Facade |
| Structural | Proxy |
| Behavioral | Strategy |
| Behavioral | Observer |
| Behavioral | State |
| Behavioral | Chain of Responsibility |
| Creational | Singleton |

**Total: 10 distinct GoF design patterns documented.**