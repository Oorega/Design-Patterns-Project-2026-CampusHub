# CampusHub GUI notes

GUI code lives in `com.campushub.presentation` (+ `Main`). Data comes from SQLite; see `DATABASE_INTEGRATION.md`.

| Package | Purpose |
|---|---|
| `navigation` | AppContext (session), NavigationManager, SceneManager, ScreenId |
| `data` | CampusRepository (SQL + rules), CampusData (observable lists), ReportSummary, Result |
| `viewmodel` | Records/enums the screens display (ResourceItem, ReservationItem, Role, ...) |
| `components`, `screens`, `controllers`, `util` | UI building blocks, the 20 screens, login/shell controllers, theme/fonts/icons |

Sign in with a seeded account (password `campus123`); the role comes from the account, there is no role switcher.
