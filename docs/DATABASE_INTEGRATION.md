# GUI ↔ database integration

The GUI no longer has any demo data. Everything comes from `campushub.db` (SQLite).

* `Main` runs `DatabaseInitializer` → `SchemaExtensions.apply()` → `SampleDataSeeder.seedIfEmpty()` before the login screen.
* `SchemaExtensions` only **adds** tables (resource_ext, reservation_ext, user_ext, notifications, activity_log,
  approval_history, app_meta). Its one migration: an older `reservations` table whose status CHECK lacks `CHECKED_IN` is rebuilt once, keeping all rows.
* `SampleDataSeeder` (first run only, empty `users` table): the five sample accounts, buildings/resources, trainings. No reservations.
  All accounts start with password `campus123` (stored as PBKDF2 hashes). Admin: `salma.fathy@campushub.edu`.
* `CampusRepository` – all SQL and business rules (hours, maintenance, capacity, role limits, safety training, conflicts,
  15-min lab buffer, approvals, check-in/no-show, waitlist promotion). `CampusData` – JavaFX observable lists over it.
* Status mapping: DB `APPROVED` with an approval request → *Approved*, without → *Confirmed*; `CHECKED_IN` → *Confirmed* + check-in time;
  no-show (`check_ins.attendance_status = NO_SHOW`) → *Expired*. Teaching Assistant is stored in `user_ext` (users.user_type has no such value).
* Tests: `CampusRepositoryTest` uses a temporary database via `-Dcampushub.db=<file>`.
