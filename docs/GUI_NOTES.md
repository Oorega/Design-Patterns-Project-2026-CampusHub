# CampusHub GUI – Navigation & Backend Integration Notes

Everything lives in `com.campushub.presentation` (+ `Main`). All data is simulated in memory.

## Structure

| Package | Contents |
|---|---|
| `navigation` | `SceneManager` (login ⇄ shell), `NavigationManager` (swaps screens inside the shell), `ScreenId` (all screens, sidebar group, role access), `ScreenFactory`, `AppContext` (session, role, toasts) |
| `controllers` | FXML controllers: `LoginController`, `ShellController` |
| `screens` | The 19 content screens (all extend `BaseScreen`) |
| `components` | Reusable UI: `Sidebar`, `TopBar`, `Card`, `StatCard`, `DataTable`, `StatusBadge`, `ResourceCard`, `ReservationCard`, `NotificationRow`, `EmptyState`, `FormField`, `ModalDialog`, `ToastHost`, `Buttons`, `Icon` … |
| `demo` | In-memory view models + `DemoDataStore` (sample data & simulated actions) |
| `util` | `Theme` (css + bundled fonts), `Formats`, `ResourceFilter` |
| `resources` | `css/theme.css` (the only stylesheet), `fonts/Poppins-*.ttf`, `fxml/login.fxml`, `fxml/shell.fxml` |

## Sidebar / navigation

GENERAL: Dashboard · RESOURCES: Resource Catalog, Search & Availability, My Reservations, Calendar, Waitlists ·
MANAGEMENT: Manage Resources (admin), Approval Management (staff/admin), Check-In Management (staff/admin),
User Management (admin), Utilization Reports (admin) · PERSONAL: Notifications, My Profile, Settings.

Detail/form screens (Resource Details, Add/Edit Resource, Create Reservation, Reservation Details, Approval Details)
are opened from list screens via `navigation().navigate(ScreenId.X, param)` and keep their parent highlighted.
The **Demo role** dropdown in the top bar switches role at runtime; sidebar and access update immediately.

## Where the backend plugs in

| GUI location | Replace with |
|---|---|
| `LoginController.attemptLogin()` | Accounts: authentication; set role/user in `AppContext` |
| `AppContext.currentUser()` / `switchRole()` | Authenticated session (remove the demo-role switcher) |
| `DemoDataStore.resources()`, `add/update/deleteResource` | Resources module services/repositories (Factory Method for creation) |
| `SimulatedAvailability` (Search, Catalog, Resource Details) | Real availability: reservations, operating hours, maintenance, policies |
| `DemoDataStore.createReservation / updateReservation / cancelReservation` (Create/My/Details screens) | Reservation facade: eligibility chain, conflict check, Builder, State transitions |
| `DemoDataStore.decide` + `ApprovalActions` | Approvals module (multi-stage, safety review) |
| `DemoDataStore.joinWaitlist / leaveWaitlist` | Waitlist service (fair queue ordering, notifications) |
| `DemoDataStore.checkIn / markNoShow` | Check-in service and release rules |
| `DemoDataStore.notifications()` | Notification service (Observer) |
| `CalendarScreen` (reads reservations) | Calendar adapter + reservation queries |
| `ReportData` | Reporting module computing utilization/cancellation/no-show figures |
| `DemoDataStore.users()`, `UsersScreen`, `ProfileScreen` | Accounts repository |

Screens only talk to `DemoDataStore` through `BaseScreen.store()`; swap that seam for service interfaces when ready.
The `*Item` records are UI view models and intentionally do not collide with future domain classes.

## Fonts
Poppins (Regular/Medium/Bold) is bundled. Poppins **SemiBold is not bundled** (not available when this was built);
add `Poppins-SemiBold.ttf` to `resources/fonts` and register it in `Theme.FONTS` if wanted. **Aptos is proprietary**
and cannot be bundled; `theme.css` falls back to Segoe UI on Windows when Aptos is not installed.
