# Sky Zone Owings Mills — Facilities & Maintenance

A web app replacing the "Sky Zone Owings Mills Facilities & Maintenance Log"
spreadsheet: work orders, daily walkthroughs, a PM schedule, and a live
dashboard, shared by maintenance staff and park leadership.

## Why this exists

The spreadsheet's three working tabs (Work Log, Daily Walkthrough, PM
Schedule) map directly onto this app's data model — see the entities under
`apps/api/src/main/java/com/skyzone/maintenance/domain/`. The one rule that
mattered enough to build around: **a work order under a safety hold cannot
move back into service without a recorded leadership approval.** That's
enforced server-side in `WorkOrderService`, not just hidden in the UI.

## Structure

```
apps/api/   Spring Boot 3 (Java 21) + Spring Data JPA/Hibernate API (PostgreSQL)
apps/web/   Vue 3 + Vite + Pinia PWA (mobile-first, installable)
```

## Prerequisites

- Java 21+ and Maven (the bundled `./mvnw` wrapper handles the Maven version)
- Node.js 20+
- A local PostgreSQL server

## Setup

```bash
createdb skyzone_maintenance
cd apps/web && npm install
```

`apps/api/src/main/resources/application.properties` points at
`jdbc:postgresql://localhost:5432/skyzone_maintenance` with username
`wolkott` and no password — adjust `spring.datasource.*` if your local
Postgres differs. `spring.jpa.hibernate.ddl-auto=update` means the schema is
created/updated automatically on first run — no separate migration step.

## Running

```bash
cd apps/api && ./mvnw spring-boot:run   # http://localhost:8080
cd apps/web && npm run dev              # http://localhost:5173 (proxies /api to the API)
```

On first run against an empty database, a `CommandLineRunner`
(`config/DataSeeder.java`) seeds one location (Owings Mills) with three
accounts, all with password `skyzone123`:

- `admin@skyzone-owingsmills.test` (Admin)
- `leadership@skyzone-owingsmills.test` (Leadership)
- `tech@skyzone-owingsmills.test` (Maintenance)

It also seeds a work order already under an unapproved safety hold, so you
can exercise the approval workflow immediately. The seed is idempotent — it
only runs when the `users` table is empty.

## Key design decisions

- **Safety-hold approvals are their own table** (`SafetyHoldApproval`), not
  a free-text column — only Leadership/Admin can create one
  (`@PreAuthorize`), and `WorkOrderService` refuses to move a held work
  order into `IN_PROGRESS` or `COMPLETED` without one.
- **PM completions are append-only** (`PMCompletion`). The PM task itself
  only stores the recurring definition and computed `nextDue` — history of
  every occurrence survives.
- **Walkthrough findings can auto-create a linked work order** in the same
  request when marked "Needs Attention," instead of requiring staff to
  re-key the same issue.
- **Every table carries `locationId`** so adding a second Sky Zone location
  later is a config row, not a schema migration.
- **Dashboard numbers are live queries** (`DashboardController` /
  `WorkOrderRepository`), replacing the spreadsheet's hand-maintained
  `COUNTIF` formulas.
- **`spring.jpa.open-in-view=true`**: kept at the Spring Boot default so
  controllers can serialize a freshly created entity's associations (area,
  asset, reportedBy) straight off the entity without hand-written
  fetch-joins for every response. Fine at this app's scale.

## Not yet built

This is a working scaffold, not a production deployment:

- Auth is a simple JWT/bcrypt implementation (`JwtService`,
  `JwtAuthenticationFilter`) — swap for a managed provider
  (Clerk/Auth0/Cognito) before going live.
- Photo/report attachments have a schema (`Attachment`) but no upload UI —
  wire up pre-signed S3-compatible uploads.
- No notification delivery (email/SMS) yet for new safety holds or overdue
  PM — the dashboard surfaces these, but nothing pages anyone.
- No offline draft caching (IndexedDB) in the PWA yet.
