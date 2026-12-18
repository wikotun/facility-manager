# Sky Zone Owings Mills — Facilities & Maintenance: architecture design

## What the spreadsheet is actually modeling

This isn't a generic task tracker — it's a single-location CMMS with one
safety-critical rule baked into the "Start Here" tab: **an attraction taken
out of service on a safety hold cannot return to use without documented
leadership authorization.** The three working tabs are a work-order log, a
daily inspection checklist, and a recurring PM schedule; the dashboard is
hand-computed `COUNTIF`s. This design carries that structure and that rule
into a real app, rather than reinventing it.

## Requirements

### Functional

- Maintenance staff: log/update work orders, complete daily walkthroughs,
  mark PM tasks done, attach photos, see "my assigned tasks."
- Leadership: read everything, approve/deny safety-hold reopenings, view
  live KPI dashboard, see overdue PM and escalations.
- A walkthrough finding with "Needs Attention" should be able to spawn a
  linked work order in one step — not force staff to re-key it.
- Safety-hold lifecycle is a *hard* server-side rule, not just a dropdown: a
  work order flagged `safety_hold = true` cannot move to a
  reopened/in-service state without a recorded approval from a
  Leadership/Admin user.
- PM due dates are computed (frequency + last completed), not manually
  tracked; overdue items notify the responsible person and leadership.
- Dashboard numbers are live queries, not formulas someone has to maintain.

### Non-functional

- Small user base (roughly a dozen to a few dozen staff/leadership at one
  park) — this does not need microservices.
- Mobile-first: staff are walking the gym floor, mechanical rooms, roof
  access — not sitting at a desk. Connectivity in some of those spots may
  be poor.
- Compliance/liability matters more than scale here — it's an indoor
  trampoline park; safety-hold history has to be immutable and
  attributable.
- Should be cheap to run and operate (no dedicated ops team).
- Sky Zone has many franchise locations — the data model should be ready
  for multi-location later without a rewrite now.

## Architecture pattern: modular monolith

Microservices would add deployment and operational complexity this team
doesn't need for a dozen-ish users at one site. A **modular monolith** — one
deployable service with clearly separated modules (Work Orders,
Walkthroughs, PM Scheduling, Notifications, Auth) — gives clean boundaries
now and an easy split into services later if Sky Zone ever rolls this out
chain-wide.

## Component diagram

```mermaid
flowchart TD
    StaffPWA["Staff PWA\n(mobile/tablet)"] --> AppServer
    LeadershipDash["Leadership dashboard\n(web)"] --> AppServer

    subgraph AppServer["Application server (modular monolith)"]
        Domain["Domain modules\nWork orders, walkthroughs, PM"]
        Jobs["Scheduled jobs\nOverdue PM, alerts, digests"]
    end

    AppServer --> Postgres[("PostgreSQL\nCore relational data")]
    AppServer --> Storage[("Object storage\nPhotos, report files")]
    AppServer --> AuthNotify["Auth & notifications\nLogin, SMS, email"]
```

## Data model (ERD)

```mermaid
erDiagram
  USERS ||--o{ WORK_ORDERS : assigned_to
  USERS ||--o{ WALKTHROUGHS : checked_by
  AREAS ||--o{ WORK_ORDERS : located_in
  AREAS ||--o{ PM_TASKS : located_in
  ASSETS ||--o{ WORK_ORDERS : involves
  ASSETS ||--o{ PM_TASKS : covers
  WALKTHROUGHS |o--o| WORK_ORDERS : escalates_to
  PM_TASKS ||--o{ PM_COMPLETIONS : generates
  PM_COMPLETIONS |o--o| WORK_ORDERS : recorded_as
  WORK_ORDERS ||--o| SAFETY_HOLD_APPROVALS : requires
  WORK_ORDERS ||--o{ ATTACHMENTS : has

  USERS {
    uuid id PK
    string name
    string role
  }
  AREAS {
    uuid id PK
    string name
  }
  ASSETS {
    uuid id PK
    string name
    uuid area_id FK
  }
  WORK_ORDERS {
    uuid id PK
    string work_type
    string priority
    string status
    bool safety_hold
    uuid assigned_to FK
  }
  WALKTHROUGHS {
    uuid id PK
    string result
    bool area_restricted
    uuid work_order_id FK
  }
  PM_TASKS {
    uuid id PK
    string frequency
    date next_due
  }
  PM_COMPLETIONS {
    uuid id PK
    date completed_at
    uuid pm_task_id FK
  }
  SAFETY_HOLD_APPROVALS {
    uuid id PK
    uuid approved_by FK
    timestamp approved_at
  }
  ATTACHMENTS {
    uuid id PK
    string url
  }
```

## Component breakdown

- **Staff PWA** (installable, mobile-first web app): work order entry,
  walkthrough checklist, PM completion, photo capture. Drafts cached
  locally (IndexedDB) so a form started in a low-signal mechanical room
  doesn't get lost — it syncs when connectivity returns.
- **Leadership dashboard**: same app, role-gated views — live KPIs,
  safety-hold approval queue, overdue PM, cost/labor reporting, CSV export.
- **Application server** (modular monolith; implemented as Spring Boot, see
  below — Node/TypeScript or Python would fit the same pattern equally
  well):
  - *Domain modules*: WorkOrders, Walkthroughs, PMSchedule, Assets/Areas,
    Users/Auth — own their tables and business rules.
  - *Scheduled jobs*: nightly job computes `next_due`/overdue status for PM
    tasks, recomputes dashboard aggregates, fires notifications (new
    safety hold, overdue PM, task assigned).
- **PostgreSQL**: the relational structure in the spreadsheet (rows
  referencing areas, assets, linked task IDs) maps directly to foreign
  keys — this is a relational problem, not a document one.
- **Object storage** (S3-compatible): photos and report links, uploaded
  via pre-signed URLs so large files never pass through the app server.
- **Auth & notifications**: managed identity provider for login + role
  claims (Maintenance / Leadership / Admin); email/SMS provider for
  safety-hold and overdue-PM alerts.

## Key design decisions

**1. Safety holds get their own table, not a boolean + free-text column.**
The spreadsheet's "Reopened By / Approval" is a single text cell — easy to
forget, impossible to audit. In the app, flipping `safety_hold` to closed
requires inserting a `SafetyHoldApproval` row (who, when, notes), and only
Leadership/Admin roles can create one. This is enforced in the WorkOrders
module's business logic, never just hidden by the UI.

**2. PM completions are append-only, not overwrites.**
The spreadsheet's "Last Completed" cell overwrites itself every cycle,
destroying history. The app keeps `PMTask` as the recurring definition and
`PMCompletion` as one row per occurrence — so you can actually answer "when
was this inflatable last serviced" six months from now.

**3. Walkthrough → work order linkage is structural, not a manually-typed
ID.**
"Work Log Task ID" in the walkthrough tab is a free-text field today. In
the app, marking a walkthrough item "Needs Attention" (especially with
"Area Restricted: Yes") offers to create the linked work order pre-filled
with area/asset/restriction, and the FK is real.

**4. Every table carries a `location_id` from day one.**
Nothing about the single-park scope today should force a schema migration
if this becomes a multi-location (or chain-wide) product later. It costs
nothing now and avoids a rewrite later.

**5. PWA with offline draft caching, not a native app.**
No app-store overhead, works on whatever staff device is handed to them,
and a service worker + IndexedDB draft cache covers the real pain point
(spotty signal in mechanical rooms) without building full offline sync,
which this scale doesn't justify.

## Risks & mitigations

| Risk | Mitigation |
|---|---|
| Someone bypasses safety-hold approval via direct API call | Enforce the rule in the domain module's state transition, not the UI; add an audit log entry on every status change regardless of entry point |
| Lost connectivity mid-entry | IndexedDB draft cache + sync-on-reconnect; last-write-wins with a visible conflict banner (write contention is low — each tech mostly owns their own tickets) |
| Dashboard drifts from source data (today's manual-formula problem) | Replace with on-demand aggregate queries or a materialized view refreshed by the nightly job — never hand-maintained counts |
| Photo/report uploads overload the app server | Direct-to-storage pre-signed uploads, not routed through the API |
| Future multi-location rollout requires a rewrite | `location_id` on every table from the start; tenant isolation is a `WHERE` clause now, not a migration later |

## Suggested stack

- **Frontend**: a PWA, installable, mobile-first layout — **implemented
  with Vue 3 + Vite + Pinia** (React would fit equally well; Vue was the
  team's preference)
- **Backend**: a modular monolith, REST API — **implemented with Spring
  Boot 3 (Java 21), Spring Data JPA/Hibernate, Spring Security** (Node/
  TypeScript or Python/FastAPI would fit the same pattern; Spring Boot was
  chosen because it's the team's existing stack)
- **Database**: PostgreSQL (managed — Neon/Supabase/RDS)
- **Storage**: S3-compatible object storage
- **Auth**: a hand-rolled JWT/bcrypt implementation for this scaffold
  (`JwtService`, `JwtAuthenticationFilter`, Spring Security role checks) —
  swap for a managed provider (Clerk/Auth0/Cognito) before going live
- **Hosting**: small managed PaaS (Render/Fly.io/Railway), or any host that
  runs a Spring Boot jar — avoids needing dedicated ops
- **Notifications**: SendGrid/Twilio for safety-hold and overdue-PM alerts
- **Observability**: Sentry for errors, a basic uptime check — given the
  safety angle, a failed safety-hold notification should itself raise an
  alert

This is a deliberately boring, low-ops stack — the interesting part of this
system is the safety-hold business rule and the audit trail, not the
infrastructure.

## UI screenshots

Screenshots of the running scaffold (Spring Boot `apps/api` + Vue
`apps/web`), logged in as Leadership:

### Dashboard

Live KPI counts replacing the spreadsheet's manual `COUNTIF` formulas.

![Dashboard](docs/screenshots/dashboard.jpg)

### Work log

Work order #1 shows a recorded safety-hold approval with timestamp, visible
only after a Leadership/Admin user clicked "Approve to reopen" — the button
itself only ever appears for those roles.

![Work log](docs/screenshots/work-log.jpg)

### Daily walkthrough

A "Needs Attention" finding auto-created and linked to work order #3 in the
same request.

![Daily walkthrough](docs/screenshots/walkthrough.jpg)

### PM schedule

A recurring PM task right after being marked complete: the next-due date
recomputed from its frequency, and the completion recorded in history.

![PM schedule](docs/screenshots/pm-schedule.jpg)

## Implementation status

A working scaffold of this design exists in this repository
(`apps/api`, `apps/web`) — see [README.md](README.md) for what's built,
what's verified end-to-end, and what's intentionally left for later
(managed auth, file uploads, notification delivery, offline sync).
