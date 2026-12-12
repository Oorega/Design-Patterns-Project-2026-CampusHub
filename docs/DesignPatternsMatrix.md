# CampusHub – Design Patterns Matrix

## 1. Design Patterns Matrix

| Category | Design Pattern | Design Problem | Participating Classes | Usage Scenario | Benefit | Trade-off |
|---|---|---|---|---|---|---|
| Creational | Factory Method | Creating different resource types without coupling the client to their concrete classes. | `ResourceCreator`, `LaboratoryCreator`, `EquipmentCreator`, `StudyRoomCreator`, `BookableResource`, `Laboratory`, `EquipmentUnit`, `StudyRoom` | Creating a laboratory, equipment unit, or study room through its specialized creator. | Encapsulates resource creation and makes it easier to introduce new resource types. | Requires additional creator classes and may increase the number of classes. |
| Creational | Builder | Constructing different reservation requests with different configurations. | `ReservationBuilder`, `ReservationDirector`, `LabSessionBuilder`, `EquipmentLoanBuilder`, `StudySessionBuilder` | Building study room, laboratory, and equipment reservation requests with their respective builders. | Separates construction from representation and supports different reservation configurations. | Introduces additional builder classes and requires more setup code. |
| Creational | Singleton | Ensuring that the application uses one shared reservation event publisher instance. | `ReservationEventPublisher`, `CampusHubFacade`, `WaitlistModule` | Obtaining the shared publisher through `ReservationEventPublisher.getInstance()` so components use the same event publisher. | Provides a single shared access point for publishing and subscribing to reservation events. | Introduces shared global state and can make testing and lifecycle management more difficult. |
| Structural | Adapter | Making the internal calendar interface compatible with an external calendar service. | `CalendarAdapter`, `CalendarExporter`, `ExternalCalendarService` | Exporting a reservation to an external calendar through the application's calendar interface. | Allows integration with an external service without changing the existing client interface. | Adds an extra layer and may require maintenance when the external service changes. |
| Structural | Facade | Simplifying access to multiple booking and reservation subsystems. | `CampusHubFacade` | Calling facade operations such as `bookStudyRoom()`, `bookLab()`, and `borrowEquipment()` instead of coordinating subsystem operations directly. | Provides a unified entry point and reduces coupling between clients and subsystems. | The facade can become too large if too many responsibilities are added to it. |
| Structural | Proxy | Controlling access to the real reservation booking implementation. | `ReservationBooking`, `RealReservationBooking`, `ReservationProxy` | Sending a reservation booking request through the proxy before delegating to the real booking implementation. | Centralizes access control and separates access-related logic from the real implementation. | Adds another layer of indirection and may increase complexity. |
| Behavioral | Strategy | Supporting different conflict-checking rules for different resource booking requirements. | `ConflictCheckStrategy`, `StandardConflictStrategy`, `LabBufferConflictStrategy` | Applying standard conflict checking or laboratory buffer-time checking when processing reservations. | Makes conflict-checking algorithms interchangeable and easier to extend. | Requires separate strategy classes and a mechanism to select the appropriate strategy. |
| Behavioral | Observer | Keeping different components informed about reservation and waitlist events. | `ReservationEventPublisher`, `ReservationObserver`, `NotificationObserver`, `WaitlistPromotionObserver` | Notifying observers when a reservation is cancelled or a slot is released, allowing notification and waitlist promotion workflows to respond. | Reduces coupling between event publishers and their subscribers. | Event flows can become harder to trace when many observers are registered. |
| Behavioral | State | Managing reservation behavior according to its current lifecycle state. | `ReservationState`, `PendingState`, `ApprovedState`, `RejectedState`, `CancelledState`, `CheckedInState` | Changing reservation behavior as it moves through pending, approved, rejected, cancelled, and checked-in states. | Organizes state-specific behavior and avoids large conditional statements. | Adding new states may require additional classes and careful transition management. |
| Behavioral | Chain of Responsibility | Processing booking approval through multiple validation and review steps. | `ApprovalHandler`, `EligibilityHandler`, `SafetyReviewHandler`, `AdminApprovalHandler` | Passing a laboratory booking request through eligibility, safety review, and administrative approval handlers. | Separates validation steps and allows the approval workflow to be extended. | The processing order must be configured correctly, and requests may pass through several handlers. |

## 2. Design Patterns Classification

### Creational Patterns
- Factory Method
- Builder
- Singleton

### Structural Patterns
- Adapter
- Facade
- Proxy

### Behavioral Patterns
- Strategy
- Observer
- State
- Chain of Responsibility

## 3. Summary

CampusHub implements **10 distinct GoF Design Patterns** across all three GoF categories:

- **3 Creational Patterns**
- **3 Structural Patterns**
- **4 Behavioral Patterns**

These patterns address resource creation, reservation construction, shared event publishing, external calendar integration, subsystem access, booking access control, conflict checking, event notifications, reservation lifecycle management, and approval workflows.
