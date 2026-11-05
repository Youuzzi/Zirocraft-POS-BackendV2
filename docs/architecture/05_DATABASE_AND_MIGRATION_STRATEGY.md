# ZiroPOS --- Database and Migration Strategy

**Document ID:** ZP-ARCH-005\
**Status:** PROPOSED --- V9 baseline owner-confirmed; deployment parity and upgrade path remain unverified

------------------------------------------------------------------------

## 1. Purpose

This document governs database ownership, schema evolution, data
integrity, and migration safety while ZiroPOS moves toward the target
modular architecture.

The project owner confirmed that ZiroPOS currently uses
`db/v9/ziropos_v9_schema.sql` as its database schema artifact. The file
was inspected from the backend repository on 2026-11-02; Git blob SHA:
`c287d420c59414412bd8a8283fdf290d6121c4e1`.

## 2. Confirmed V9 baseline and inventory

### 2.1 Confirmed V9 baseline facts

- MySQL 8.4 is stated in the SQL header.
- The script creates and selects database `ziropos_v9`.
- The header states: new database, run against an empty database, and no
  `DROP` statements.
- The script defines 24 tables, 51 foreign-key declarations, 13 check
  constraints, and 31 unique-key declarations (inventory counts from
  the inspected file; re-count if the script changes).
- The file is the owner-confirmed V9 schema baseline and fresh-install
  artifact for this architecture package.

### 2.2 Evidence boundary — do not overclaim

Owner confirmation and repository inspection establish which SQL file
is being used as the project baseline. They do **not** independently
prove that every running database has exactly this structure, that no
manual schema drift exists, or that this script upgrades an older
installation. The script explicitly targets an empty database and must
not be treated as an in-place upgrade migration.

Still required before database-changing phases:

1. Capture `SHOW CREATE TABLE` / `information_schema` from each relevant
   environment and compare it with V9.
2. Identify the actual existing-database upgrade path, if one exists.
3. Verify whether Hibernate validates, generates, or mutates schema in
   each runtime profile.
4. Inventory out-of-repository/manual database changes.
5. Confirm backup/restore and recovery procedures.

Until those checks are complete, use the status **BASELINE CONFIRMED;
DEPLOYMENT PARITY / UPGRADE PATH UNVERIFIED**.

### 2.3 V9 table inventory and domain grouping

| Concern | Tables |
|---|---|
| Tenant/store | `tbl_tenants`, `tbl_stores` |
| Global identity and store membership | `tbl_users`, `tbl_store_memberships`, `tbl_account_tokens` |
| Store policy/settings | `tbl_store_policies`, `tbl_settings` |
| Catalog | `tbl_category`, `tbl_items` |
| Shift and order numbering | `tbl_shifts`, `tbl_order_counters` |
| Order and order lines | `tbl_orders`, `tbl_order_items` |
| Expenses | `tbl_expenses` |
| Inventory and recipes | `tbl_stock_ledger`, `tbl_recipes` |
| Sensitive action approvals | `tbl_approvals` |
| Store audit | `tbl_audit_logs` |
| Platform membership and authorization | `tbl_platform_memberships`, `tbl_platform_permissions`, `tbl_platform_membership_permissions` |
| Platform audit | `tbl_platform_audit_logs` |
| Authentication sessions and refresh tokens | `tbl_auth_sessions`, `tbl_auth_refresh_tokens` |

### 2.4 Confirmed schema conventions and notable exceptions

- `tbl_users` is global identity; store access is represented by
  `tbl_store_memberships`. Store roles are constrained to
  `ROLE_OWNER`, `ROLE_ADMIN`, `ROLE_SUPERVISOR`, `ROLE_KASIR`,
  `ROLE_WAITER`, and `ROLE_KITCHEN`. Platform roles are separate.
- Store-scoped operational tables generally carry `store_id`. Selected
  cross-table relationships use composite foreign keys containing
  `store_id`, preventing a child row from referencing another store's
  parent through those constraints. This does not replace query-level
  authorization.
- Important global tables do not carry `store_id`, including
  `tbl_tenants`, `tbl_users`, platform permission catalogs, platform
  membership/audit tables, and refresh tokens. `tbl_account_tokens`
  and `tbl_auth_sessions` have nullable store scope. Do not apply a
  blanket `store_id NOT NULL` rule to every table.
- `external_id` is `VARCHAR(36)` and unique on many entities, but not
  every table has that column. It is not a universal base-table rule.
- Monetary and quantity fields commonly use `DECIMAL(19,4)`. The SQL
  header defines timestamps as epoch milliseconds in `BIGINT`;
  `business_date` is a separate `DATE`. Validate every mapping and
  conversion at application boundaries.
- `deleted_at` is used with differing nullability/default conventions;
  do not assume a universal `0 = active` rule without checking each
  table definition.
- V9 has no dedicated payment table: `tbl_orders` stores
  `payment_status` and `payment_method`. A separate Payment domain is a
  target design decision, not an existing V9 table.
- `tbl_order_items` contains item/price/cost/tax/discount/service and
  modifier snapshots plus kitchen and void fields. `tbl_recipes` uses
  `ingredient_item_id` referencing `tbl_items`; no separate ingredient
  master table is defined in this script.
- `tbl_platform_audit_logs` has BEFORE UPDATE and BEFORE DELETE
  triggers that reject mutation. Do not generalize this append-only
  guarantee to `tbl_audit_logs` without further evidence.

These are facts about the SQL artifact, not proof that all corresponding
application behavior is implemented or correct.

## 3. Database principles

1.  Database schema changes require reviewed migrations.
2.  Existing data must be preserved unless an approved migration
    explicitly transforms it.
3.  ORM auto-DDL must not be an uncontrolled production schema
    authority.
4.  Entity mappings and schema must be verified together.
5.  Tenant/store relationships must be enforced through application
    scope and database constraints where possible.
6.  Foreign key type/sign compatibility must be checked.
7.  Unique constraints must reflect actual business scope.
8.  Indexes must support observed queries without redundant duplication.
9.  Soft delete must have explicit semantics and must not silently
    bypass uniqueness or tenant scope.
10. Historical financial and audit records must not be rewritten
    casually.

## 4. Database ownership

Each domain must own its tables and data semantics. Other modules must
not directly mutate those tables through ad hoc repository access.

A domain may expose a query or command contract for other modules. Read
models or reporting projections may be introduced when justified, with
freshness and consistency clearly documented.

## 5. Tenant and store integrity

Audit and design: - Tenant foreign keys. - Store foreign keys. - Whether
store belongs to tenant. - Composite foreign keys where needed to
prevent cross-tenant relationships. - Unique constraints scoped by
tenant/store. - Soft-deleted row behavior. - Background/system operation
constraints. - Query indexes for tenant/store filters.

Application filtering alone may be insufficient if invalid cross-tenant
references can be persisted. Database constraints should reinforce
critical relationships where feasible.

## 6. Data type and precision review

The previous roadmap proposes: - `BIGINT UNSIGNED` identifiers. -
`DECIMAL(19,4)` for money/quantity. - BIGINT application timestamps. -
`deleted_at` soft-delete convention.

These are **existing roadmap proposals**, not automatically verified
current schema facts or universal rules. Revalidate: - Actual column
types. - Java mapping compatibility. - Currency and quantity precision
requirements. - Rounding rules. - Timestamp unit and timezone
conventions. - Driver and database behavior. - Compatibility with
existing data.

Never mix seconds, milliseconds, and microseconds without an explicit
contract.

## 7. Migration lifecycle

Every migration must include:

1.  Purpose and linked architecture decision.
2.  Current schema assumptions.
3.  Preconditions.
4.  Forward migration.
5.  Data backfill/transform, if required.
6.  Constraints and indexes.
7.  Verification queries/tests.
8.  Rollback or forward-recovery plan.
9.  Deployment order.
10. Compatibility window for old and new application versions.

A rollback plan must be honest. Destructive data transformations may not
be safely reversible; in such cases define backup and forward-recovery
procedures.

## 8. Expand-and-contract strategy

For high-risk changes, prefer staged migration:

``` text
EXPAND
  → deploy compatible schema
  → deploy code that can read/write safely
  → backfill and verify
  → switch reads/writes
  → observe
  → CONTRACT after compatibility window
```

Do not remove old columns or constraints while an application version
still depends on them.

## 9. Transaction and consistency

For each domain operation, define: database transaction boundary; owning module and participating contracts; isolation expectations; locking strategy; optimistic versioning where relevant; unique/idempotency constraints; deadlock and retry behavior; and outbox or post-commit strategy for external effects.

The domain owns its authoritative data and invariants. An application use case may coordinate a local atomic transaction across approved contracts, but it must not bypass module ownership with direct cross-domain repository access. For a long-running process spanning multiple commits, persist process/run state and recoverable step outcomes rather than holding a database transaction open.

When a durable asynchronous event is required, the outbox record and the source-domain change must be committed in the same local transaction. Outbox delivery is normally at-least-once; consumer deduplication/idempotency, retry/backoff, poison-event handling, observability, retention, and any required aggregate ordering must be designed. An outbox does not provide distributed atomicity with an external payment provider or remote service.

For financial finalization, persist stable run/operation identity and enforce uniqueness so retries cannot create duplicate final snapshots or postings. Preserve source-domain ownership; finalization metadata, snapshot ownership, and adjustment ownership must be explicitly assigned. Finalized historical records must be protected from ordinary update/delete paths. Any schema implementation requires an approved migration and verification of concurrent requests, crash recovery, duplicate delivery, and post-finalization adjustments.

Financial and inventory operations require explicit atomicity and concurrency verification.

## 10. Schema migration checklist

-   [x] V9 schema artifact identified and owner-confirmed as project baseline.
-   [ ] Live database parity and deployed schema versions verified.
-   [ ] Existing-database upgrade path identified and tested.
-   [ ] Migration sequence reviewed.
-   [ ] Backup/restore approach confirmed for target environment.
-   [ ] Existing data impact analyzed.
-   [ ] Foreign keys and indexes reviewed.
-   [ ] Tenant/store integrity tested.
-   [ ] Entity mapping validated.
-   [ ] Migration tested against representative prior schema.
-   [ ] Fresh-install path tested.
-   [ ] Upgrade path tested.
-   [ ] Rollback/forward recovery documented.
-   [ ] API/application compatibility reviewed.
-   [ ] Deployment and monitoring plan approved.

## 11. Prohibited shortcuts

-   Editing a production schema manually without recording the
    migration.
-   Changing entity fields to make compilation pass without schema
    analysis.
-   Dropping tables/columns because no direct code reference was found.
-   Treating a successful `ddl-auto=create-drop` test as proof of
    production migration safety.
-   Assuming `db/v9/ziropos_v9_schema.sql` (explicitly for an empty
    database) safely upgrades an existing database.
-   Rewriting audit or financial history to align with a new model.

## 12. Required deliverables

Before a high-risk database phase: - Current schema inventory. -
Table/domain ownership map. - Relationship and constraint map. -
Migration sequence. - Data backfill plan. - Verification plan. -
Rollback/forward-recovery plan.


## 13. Audit persistence and historical integrity

The following are target persistence requirements, not an approved physical schema. OAD-027 remains the governing open decision for the detailed audit contract.

- Persist critical audit facts as durable records with stable event identity, tenant/store scope, source domain, target resource/aggregate identity, event type, actor identity/type, event time, recorded time, outcome, and correlation/causation references.
- Preserve the distinction between event occurrence time, server acceptance/recording time, provider time, and offline device-claimed time. Store source and validation classification with each relevant timestamp.
- For successful critical business mutations, the audit record must be committed atomically with the business state change. The transaction boundary belongs to the owning application use case; a later asynchronous listener is not sufficient as the only audit evidence.
- Keep audit history logically append-only. Corrections, reversals, and attribution changes create linked records that preserve the original fact, corrected value, actor, reason, approval, and time. Do not silently overwrite or hard-delete audit history through ordinary application workflows.
- Record before/after state or a meaningful field-level diff for changes where reconstruction requires it. Use explicit snapshots for high-impact financial/configuration actions where a diff alone would be ambiguous. Do not blindly serialize entire entity graphs.
- Protect audit data with restricted write/read permissions, tenant/store isolation, tamper detection/evidence, monitored access, secure backups/retention, and controlled export. A hash chain or signature may be evaluated, but must not be treated as sufficient by itself if the same privileged actor can alter both records and integrity keys.
- Minimize and redact sensitive data. Never persist passwords, access tokens, secrets, full payment-card data, or unnecessary personal data in audit payloads. Store references to protected business records rather than copying sensitive contents.
- Retention and deletion/anonymization must follow a documented legal, contractual, privacy, and product policy. No universal retention duration is assumed here.
- Audit records must be queryable by authorized tenant/store, actor, resource, event type, time range, outcome, and correlation/operation identity without allowing broad cross-tenant disclosure.

The physical schema, partitioning/indexing, archive strategy, tamper-evidence mechanism, and retention implementation require separate design and migration review. This section does not authorize a new table or alter the V9 baseline.

## 14. Business Calendar persistence and temporal integrity

The following are target persistence principles, not an approved physical schema.

### 14.1 Store-scoped policy versions
- Persist immutable Business Date Policy versions with an explicit Store configuration version reference, effective-from instant, policy mode, local cutoff where applicable, timezone identifier snapshot, and approval/audit metadata.
- Store Domain remains authoritative for Store timezone and operating configuration. A Business Date policy version binds to the exact Store configuration version used; it must not silently follow mutable configuration.
- New policy changes create a new version. Do not update a version already used to attribute events or create periods.
- Business Type or Tenant templates may supply defaults, but each operating Store must have an explicitly resolved effective policy version. Template changes must not silently change existing Stores.

### 14.2 Business Date Period identity and boundaries
- Persist an immutable period ID and Store-scoped monotonically increasing sequence separately from the Business Date LocalDate label.
- Persist resolved start/end instants, policy version, Store configuration version, timezone identifier, selected offset, and boundary-resolution metadata for each materialized period.
- Period intervals use half-open semantics: start inclusive, end exclusive. An event exactly at the boundary belongs to the new period.
- The persisted period interval is the authoritative resolver for an event instant. A local-date/cutoff calculation is used to derive the recurring boundary schedule and materialize periods; it must not bypass a persisted transition/bridge-period anchor.
- Do not use LocalDate alone as a global identity or assume a period is exactly 24 elapsed hours. A label is a reporting attribute; period ID and Store sequence identify the actual period.
- Historical resolved boundaries and committed event attribution must not be recalculated after timezone database updates or Store configuration changes.

### 14.3 Temporal storage
- Represent business event times as absolute instants and use one explicit UTC persistence convention across application, JDBC, and database connections.
- For the current MySQL 8.4 baseline, evaluate DATETIME(6) with an enforced UTC convention for long-lived event instants rather than relying blindly on TIMESTAMP: MySQL documents a TIMESTAMP upper bound in January 2038 and automatic conversion between the connection timezone and UTC, while DATETIME is not converted that way. The application/JPA mapping must therefore explicitly convert Instant to/from UTC and tests must verify round trips under different connection/session timezone settings.
- Use a date-only database type for the Business Date LocalDate label and a time-of-day type for a local cutoff. Store the IANA timezone identifier separately; a numeric offset is not a substitute for a timezone region and its rules.
- Preserve device-claimed occurrence time separately from server receipt/acceptance time and verified provider event time. Preserve the source and validation result for each timestamp.
- Record the timezone database/rules version where the runtime exposes it, and always preserve the resolved offset and instant for each materialized boundary. A rules-version string is diagnostic provenance, not a substitute for the persisted resolved boundary.

### 14.4 Concurrency and uniqueness
- Use a Store-scoped serialization anchor for Business Calendar writes. The preferred initial design is one durable calendar-state/cursor record per Store, locked for update during period transition/materialization; it carries the active period reference, effective policy/configuration version, and a monotonic revision.
- In one short transaction, validate the cursor and effective policy, end the previous active period, insert or locate the target period by stable identity, update the active-period reference/revision, and persist any required outbox record. Do not hold the lock while calling external providers or performing long-running work.
- Enforce one active-period reference per Store and unique period sequence/transition identity with database constraints. Prevent overlapping persisted intervals through transaction-level invariant checks and suitable uniqueness/guard structures; application checks alone are insufficient.
- Use a stable idempotency identity for a transition (Store, target boundary/period, policy version or explicit transition identity) so duplicate scheduler runs, concurrent requests, and retries cannot create duplicate periods.
- A transaction resolving an event at a just-crossed boundary must not trust a stale active-period pointer. It must resolve against the effective period timeline and ensure the correct period is materialized before committing the business fact.
- The exact physical schema and locking SQL remain a later design deliverable; this section defines persistence invariants, not an approved migration.

### 14.5 Policy changes and historical protection
- Policy and timezone changes are immutable, effective-dated versions and never retroactively recalculate committed Business Date attribution.
- A recurring cutoff/timezone policy change should normally activate at the next safe boundary generated by the currently effective policy. At that boundary, create a new policy-bound period with an explicit first Business Date label/sequence; the first period under the new policy may be a shortened or extended bridge period so that the label sequence remains continuous. Subsequent boundaries follow the new recurring policy. Example: moving a cutoff from 04:00 to 05:00 may create one 25-hour bridge period; it must not create a duplicate or skipped Business Date merely because the new cutoff is later.
- The persisted bridge-period interval is authoritative for event resolution. Do not independently reapply the new cutoff formula to events inside that first period.
- A Store timezone change must coordinate a new Store configuration version and matching Business Date policy binding at the same effective instant, with an explicit first period label and boundary.
- A mid-period emergency change is a controlled exceptional transition: define the exact instant, old/new policy versions, first label/sequence, shortened/extended period, report impact, approver, and audit trail. It is not an ordinary settings edit.
- One-time trading extensions do not automatically extend Business Date. If the business explicitly wants to move one boundary, represent it as an approved one-time boundary override, not an unrecorded edit to the recurring policy.
- Corrections to committed event attribution are append-only/audited and preserve the original value, corrected value, reason, actor, approval, and affected financial/reporting references.

### 14.6 Offline, late events, and finalization
- Persist device ID, device event identity/sequence, device-claimed occurrence time, server receipt time, validation result, and policy/configuration context used for final attribution.
- A validated offline event may be attributed to its actual Business Date even if received later, subject to Store late-event and finalized-period policy.
- An uncertain offline timestamp must remain provisional or require review. Do not silently replace it with receipt time and present it as the true occurrence time.
- If a late event targets an ENDED but not financially finalized period, process it through explicit late-event rules and retain its receipt/processing date.
- If it affects a finalized period, use a linked adjustment/supplementary record; do not reopen or rewrite the original period snapshot through ordinary processing.

### 14.7 Domain event time and attribution persistence
- Persist Business Date attribution against the specific immutable business event/fact that owns it, not only on a mutable aggregate header. An Order, Payment, Refund, Cash Session, or Inventory document may produce multiple independently dated events.
- Preserve, as applicable, separate fields for event occurrence/effective instant, server accepted/committed instant, server receipt instant, provider-reported event instant, provider settlement instant, and later validation/review/processing instant. Do not overload one `created_at` or `updated_at` field to represent these meanings.
- Store the event type, source domain, stable domain event identity, source aggregate reference, timestamp source/classification, evidence/validation status, resolved Business Date Period ID, and attribution policy/configuration versions. The exact physical columns or event table are a later schema decision.
- A domain event's Business Date reference is immutable after confirmed commit. Corrections append a linked correction/adjustment record with its own event identity and attribution; they do not overwrite the original event timestamp or period reference.
- Payment persistence must be able to distinguish authorization, capture/charge success, provider settlement/payout, refund success, reversal/void, and provider/server receipt timing when the payment channel exposes those events. Provider status mapping belongs to the Payment integration.
- Inventory persistence must distinguish reservation/allocation from physical stock movement and from financial inventory posting. A single Order may generate multiple physical inventory movements (for example, partial fulfillment) with separate event instants and references.
- A Cash movement linked to a Payment may share a correlation/use-case identity but remains a distinct domain fact. Persistence and reporting must prevent duplicate counting while preserving both domain records and their respective lifecycles.
- If the source provider does not supply a reliable event timestamp, preserve the known server accepted/receipt instant and mark its source honestly. Never fabricate provider event time or backdate a confirmed event from an untrusted client timestamp.
- Do not interpret operational Business Date fields as accounting posting date, tax date, revenue recognition date, or inventory valuation date. Those require separate domain/financial semantics and may use separate dates.
