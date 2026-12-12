
# CampusHub – Design Patterns Matrix

## 1. Design Patterns Classification

| Category | Design Pattern | Main Implementation Classes |
|---|---|---|
| Creational | Factory Method | `ResourceCreator`, `LaboratoryCreator`, `EquipmentCreator`, `StudyRoomCreator` |
| Creational | Builder | `ReservationBuilder`, `ReservationDirector`, `LabSessionBuilder`, `EquipmentLoanBuilder`, `StudySessionBuilder` |
| Structural | Adapter | `CalendarAdapter`, `CalendarExporter`, `ExternalCalendarService` |
| Structural | Facade | `CampusHubFacade` |
| Structural | Proxy | `ReservationBooking`, `RealReservationBooking`, `ReservationProxy` |
| Behavioral | Strategy | `ConflictCheckStrategy`, `StandardConflictStrategy`, `LabBufferConflictStrategy` |
| Behavioral | Observer | `ReservationEventPublisher`, `ReservationObserver`, `NotificationObserver`, `WaitlistPromotionObserver` |
| Behavioral | State | `ReservationState`, `PendingState`, `ApprovedState`, `RejectedState`, `CancelledState`, `CheckedInState` |
| Behavioral | Chain of Responsibility | `ApprovalHandler`, `EligibilityHandler`, `SafetyReviewHandler`, `AdminApprovalHandler` |

## 2. Purpose of Each Pattern

| Design Pattern | Purpose in CampusHub |
|---|---|
| Factory Method | Creates different resource types through specialized creators. |
| Builder | Constructs reservation requests using different builders depending on the reservation type. |
| Adapter | Connects the booking system to an external calendar service through a compatible interface. |
| Facade | Provides a unified interface for the main system operations. |
| Proxy | Controls access to resource booking before delegating to the real implementation. |
| Strategy | Allows different reservation conflict-checking algorithms to be used. |
| Observer | Notifies registered observers when reservation and waitlist events occur. |
| State | Changes reservation behavior according to its current state. |
| Chain of Responsibility | Passes approval requests through multiple validation handlers. |

## 3. Pattern Categories

### Creational Patterns
- Factory Method
- Builder

### Structural Patterns
- Adapter
- Facade
- Proxy

### Behavioral Patterns
- Strategy
- Observer
- State
- Chain of Responsibility

**Total: 9 Design Patterns**
