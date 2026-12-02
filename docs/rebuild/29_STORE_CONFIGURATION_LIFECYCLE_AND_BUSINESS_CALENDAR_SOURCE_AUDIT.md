# Store Configuration, Lifecycle, and Business Calendar Source Audit

**Document ID:** ZP-REBUILD-031  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — no Store lifecycle, timezone, Business Calendar, policy registry, or reporting-date policy approved  
**Source baseline:** `945ce3d97b2bce4d9d0f6b52b522a56714da5f58` (PR #49 merge; source tree unchanged by the documentation-only merge)  
**Related:** OAD-001, OAD-002, OAD-003, OAD-005, OAD-006, OAD-026, OAD-027, OAD-032, OAD-033; ZP-REBUILD-005, ZP-REBUILD-023

## 1. Purpose and evidence boundary

This audit traces the legacy Tenant/Store entities, V9 DDL, store settings and policy tables, authentication/store selection, business-date assignments, and date-based reporting. It compares observed behavior with the owner-approved OAD-006 principles while keeping technical proposals and unresolved decisions separate.

This is not a production database parity check, timezone/DST test, or approval to create Store lifecycle, configuration, or Business Calendar modules.

Evidence labels:
- **Verified present:** directly observed in source, V9 DDL, or tests.
- **Verified absent from inspected tree:** no matching production source consumer or implementation was found in the complete recursive production source inventory / code search.
- **Not established:** needs runtime, deployment, or adversarial verification.
- **Decision blocked:** requires owner decision or detailed design under an OPEN OAD.

## 2. Executive findings

1. `TenantEntity` and `StoreEntity` are legacy persistence models. Tenant has status, business segment, size tier, and plan code; Store has tenant ID and basic profile/contact fields, but no status, timezone, operating mode, or vertical assignment.
2. Store selection checks active user and active store membership, then checks that the Store is not soft-deleted. It does not load or enforce Tenant status. `TenantFilter` validates Store existence/deletion and logs tenant ID, but does not enforce Tenant status.
3. V9 `tbl_settings` contains `day_close_hour`, but code search found the field only in `SettingEntity`; no business-date calculation consumes it. The settings GET path creates a row with hard-coded defaults, and PUT updates only a subset of fields.
4. V9 `tbl_store_policies` is a JSON key/value table with a unique store/key constraint and an updater reference. No entity, repository, service, registry, or runtime consumer was found. OAD-026 remains OPEN.
5. No Business Calendar, Business Date Policy, Business Date Period, or calendar cursor implementation was found. Shift opening uses JVM-default `LocalDate.now()`; orders inherit the Shift's Business Date. Some dashboard/recent-order queries instead use hard-coded `Asia/Jakarta` calendar-day/time windows based on `created_at`.
6. The result is inconsistent date authority: Store-local timezone and Business Date policy are owner-approved principles, but the legacy model does not implement them. OAD-006's technical and domain-attribution details remain open.

## 3. Tenant and Store model

### 3.1 Tenant

**Verified present**
- V9 `tbl_tenants` stores external ID, name, business segment, size tier, plan code, ACTIVE/SUSPENDED/CLOSED status, timestamps, and soft-delete marker.
- `TenantEntity` maps these fields and defaults status to ACTIVE.
- `TenantStatus` is an enum used only by `TenantEntity` in the inspected production tree.

**Limitations**
- No inspected service or repository consumer enforces Tenant status during store selection or authenticated Store requests.
- No Tenant lifecycle service/API was found in the inspected production source tree.
- Business segment at Tenant level does not settle OAD-002's Tenant-vs-Store vertical scope. OAD-002 remains OPEN.
- `plan_code` on Tenant is not evidence of a functioning subscription or entitlement evaluator; OAD-003/OAD-020 remain separate and OPEN.

### 3.2 Store

**Verified present**
- V9 `tbl_stores` has tenant ID, external ID, name, phone, address, timestamps, and soft-delete marker; FK references `tbl_tenants`.
- `StoreEntity` maps the same fields and stores tenant ID as a scalar.
- `StoreRepository` offers lookups by tenant and deleted marker, and by ID and deleted marker.

**Verified absent from inspected model**
- No Store status/lifecycle enum or active/suspended/closed field.
- No Store timezone/IANA zone ID, operating mode, opening-hours configuration, or Store vertical assignment.
- No explicit Store lifecycle application service was found.

OAD-005 explicitly rejects introducing a mandatory Store Session merely to represent opening hours, Business Date, Register, Shift, or Cash state. This audit does not recommend adding one. Store lifecycle state, Business Calendar, Register Session, Employee Shift, and Cash Session must remain distinct concepts.

## 4. Store selection and tenant-state enforcement

- `AuthController.selectStore` validates the selection token's user is ACTIVE, verifies an ACTIVE membership for the selected Store, and verifies the Store exists with `deleted_at = 0`.
- The selected Store's `tenant_id` is not used to load/check the associated Tenant status in this flow.
- `TenantFilter` extracts Store ID from signed JWT, loads Store by ID and `deleted_at = 0`, logs Store and Tenant IDs, activates Hibernate store/deleted filters, and clears StoreContext in `finally`.
- The filter does not load or check `TenantEntity.status`.
- The integration test verifies selected cross-store isolation and soft-deleted Store token rejection; it does not establish that suspended/closed Tenant status denies existing or new Store sessions.

**Conclusion:** Store-level membership and soft-delete checks exist, but Tenant lifecycle enforcement and Store lifecycle semantics are not established. This is a source-level gap, not proof that a suspended Tenant is currently exploitable in a deployed environment.

## 5. Settings and Store Policy registry

### 5.1 `tbl_settings` / `SettingEntity`

V9 contains one settings row per Store (unique `store_id`) with:
- store name,
- currency symbol,
- tax rate,
- service rate,
- default float amount,
- day-close hour,
- created/updated timestamps.

The entity maps these fields, including `dayCloseHour` as SQL TIME.

**Observed service behavior**
- `SettingServiceImpl.getSettings()` creates and persists a default row when none exists. This means a GET can mutate configuration state.
- Defaults include `storeName = "ZiroShop"`, `defaultFloatAmount = 100000`, `currencySymbol = "Rp"`, `taxRate = 11`, and `serviceRate = 5`.
- `updateSettings()` changes store name, default float, tax rate, and service rate only. It does not update currency symbol or day-close hour.
- `SettingController` accepts/returns the JPA entity directly and has no explicit request DTO or validation annotations in the inspected controller.
- Code search found `dayCloseHour` only in `SettingEntity`; no service or calculation reads it.

**Implications**
- GET-side default creation is not a read-only operation and can silently establish business defaults.
- The persisted `day_close_hour` currently does not drive Business Date.
- Currency symbol and day-close hour are present in storage but not writable through the inspected update service.
- The legacy settings model mixes commercial/pricing defaults, cash float, receipt/store profile and an unused day-close field. It is not a complete typed Store configuration contract.

### 5.2 `tbl_store_policies`

V9 defines:
- `store_id`,
- `policy_key VARCHAR(64)`,
- `policy_value JSON NOT NULL`,
- optional `updated_by_user_id`,
- timestamps,
- unique `(store_id, policy_key)`,
- FKs to Store and User.

No production entity, repository, service, registry/validator, or runtime consumer was found. OAD-026 explicitly asks whether this table is permitted and what typed key registry rules apply; it remains OPEN. OAD-033 also lists it among the four V9 tables without entity mapping.

Do not start writing policy JSON, invent keys, or map this table until the owner decides between a registry-controlled typed policy store and typed columns.

## 6. Business Date and timezone behavior

### 6.1 Owner-approved principles

OAD-006 records the following owner-approved principles (2026-11-05):
- Business Calendar owns shared Store-scoped Business Date policy application/calculation.
- Store owns its identity, timezone, operating mode, and Store configuration.
- Initial policies include CALENDAR_DAY and FIXED_LOCAL_CUTOFF.
- Business Date policy is independent of operating mode and opening hours.
- Global IANA timezone identifiers and DST handling are required.
- Consuming domains choose the semantically correct event instant; Business Calendar resolves its Business Date.
- Historical Business Date attribution must not silently change retroactively.

These principles are authoritative; detailed technical proposals in OAD-006 remain proposals until individually approved.

### 6.2 Legacy implementation

- No Business Calendar or Business Date policy/period/cursor class was found in the recursive production source inventory.
- `ShiftServiceImpl.openShift` sets `businessDate(LocalDate.now())`, which uses the JVM default timezone rather than a Store-owned IANA zone or persisted policy.
- `OrderServiceImpl.createOrder` copies `shift.getBusinessDate()` to the order. Therefore an incorrect shift date propagates to orders.
- `OrderServiceImpl` defines `JKT_ZONE = Asia/Jakarta`. Recent-order and dashboard date windows use this fixed zone and query `created_at`, not the order's `business_date`.
- The V9 `tbl_shifts` and `tbl_orders` tables persist a DATE business_date, but there is no persisted policy version, effective interval, or calendar period association.
- `SettingEntity.dayCloseHour` is unused and cannot be treated as an implemented FIXED_LOCAL_CUTOFF policy.

**Conclusion:** Shift Business Date follows server/JVM local date, while selected reporting windows follow Jakarta calendar time and creation timestamps. Neither is a Store-specific Business Calendar implementation. No claim is made that every report or every event currently uses these two paths; the finding is bounded to the inspected methods.

## 7. V9 table-to-code mapping

| V9 table | Observed mapping | Status / concern |
|---|---|---|
| `tbl_tenants` | `TenantEntity`, `TenantStatus` | Persistence exists; lifecycle service/enforcement not found |
| `tbl_stores` | `StoreEntity`, `StoreRepository`, `TenantFilter` | Store lookup/scope exists; lifecycle, timezone and operating config absent |
| `tbl_settings` | `SettingEntity`, `SettingRepository`, `SettingServiceImpl` | Partial settings API; GET creates defaults; day-close unused; some fields not updated |
| `tbl_store_policies` | No production entity/repository/service | Unmapped; OAD-026 and OAD-033 unresolved |
| `tbl_shifts` | `ShiftEntity`, `ShiftServiceImpl` | Stores Business Date, but creation uses JVM-local date |
| `tbl_orders` | `OrderEntity`, `OrderServiceImpl` | Copies Shift Business Date; selected reports query created_at using Jakarta zone |

## 8. Missing verification

1. Suspended/closed Tenant denies store selection, refresh, existing access token, background work, and all protected Store operations.
2. Store lifecycle transitions, soft-delete/reactivation, retention and audit policy.
3. Supported IANA timezone validation and effective-dated Store timezone changes.
4. CALENDAR_DAY and FIXED_LOCAL_CUTOFF boundaries, including exact cutoff instant semantics.
5. DST gap/overlap handling and timezone database updates.
6. Business Date continuity and transition behavior when cutoff/timezone changes.
7. Offline event clock trust, late-arriving events, server receipt vs occurrence time, and manual review.
8. Business Date attribution for Order, Payment, Refund, Cash, Inventory, Shift, and reports.
9. Historical Business Date immutability and correction/override audit.
10. MySQL 8.4 precision, UTC convention, transaction locking, unique cursor/period constraints, and concurrent period transitions.
11. Settings GET side-effect tests, defaults governance, DTO validation, and full update/readback for supported fields.
12. Any approved `tbl_store_policies` key registry, validator, owner, permissions and audit behavior.

## 9. Gap register additions

- **GAP-053 — P1 Store timezone and operating configuration:** Store model and V9 lack timezone, operating mode, and Store vertical assignment despite OAD-006 assigning Store ownership of timezone/operating configuration. OAD-002 remains OPEN for vertical scope.
- **GAP-054 — P1 Business Calendar and Business Date policy:** no calendar/policy/period/cursor implementation; Shift uses JVM-local date and orders inherit it. OAD-006's detailed design remains open.
- **GAP-055 — P1 Store configuration and policy registry:** settings GET persists hard-coded defaults, update omits currency/day-close fields, day-close is unused, and V9 JSON policy table has no consumer. OAD-026/OAD-033 remain OPEN.
- **GAP-056 — P1 Business Date reporting attribution:** selected report windows use hard-coded Asia/Jakarta and created_at rather than Store policy/business_date. Event attribution rules are not consistently implemented or verified.
- **GAP-057 — P1 Tenant/Store lifecycle enforcement:** Tenant status exists only as persisted enum/entity; store selection and TenantFilter check Store soft deletion but do not enforce associated Tenant status. Store has no explicit lifecycle status.

These are source and verification gaps, not proof of a production incident or confirmed exploit.

## 10. Decision gates and implementation boundary

- OAD-001 remains OPEN: Tenant/Store and membership cardinality are not approved.
- OAD-002 remains OPEN: Tenant-vs-Store vertical assignment is not approved.
- OAD-003 and OAD-020 remain OPEN: plan/capability and billing scope are separate.
- OAD-005 remains intentionally deferred; do not create a mandatory Store Session to paper over Store/Business Date state.
- OAD-006 is PARTIALLY RESOLVED: principles are owner-approved, but technical policy, DST, event attribution, offline trust, schema, and lifecycle details remain open.
- OAD-026 remains OPEN: do not use `tbl_store_policies` before a typed registry decision.
- OAD-027 remains partially resolved; policy-change and Business Date override audit semantics need detailed design.
- OAD-032/OAD-033 remain OPEN; no schema/migration or table disposition is approved here.
- No Tenant/Store lifecycle, timezone, settings, policy, Business Calendar, reporting, API, schema, or runtime change is authorized by this read-only audit.

## 11. Recommended verification sequence

1. Confirm Store lifecycle and Tenant suspension semantics without introducing Store Session as a surrogate.
2. Complete OAD-006 detailed technical design: timezone versioning, cutoff/DST semantics, period materialization, late/offline event attribution, and historical correction controls.
3. Resolve OAD-026 and OAD-033 before mapping the JSON policy table.
4. Separate typed Store profile/configuration, Business Calendar policy, commercial pricing defaults, and Cash float configuration by domain ownership.
5. Define a single Business Date resolution contract for each consuming domain; reports must declare whether they use event instant, Business Date, or receipt time.
6. Add MySQL 8.4 tests for tenant lifecycle enforcement, policy changes, calendar transitions, concurrency, rollback, and historical immutability.
7. Update API, data ownership, audit, operations, and timezone documentation with each approved implementation.

## 12. Source inventory reviewed

- Tenant/Store: `TenantEntity`, `StoreEntity`, `TenantStatus`, `StoreRepository`, `AuthController.selectStore`, `TenantFilter`.
- Configuration: `SettingEntity`, `SettingRepository`, `SettingController`, `SettingServiceImpl`, V9 `tbl_settings` and `tbl_store_policies`.
- Business Date: `ShiftEntity`, `ShiftServiceImpl.openShift`, `OrderEntity`, `OrderServiceImpl.createOrder`, `getRecentOrdersPaginated`, `getDashboardSummaryFiltered`.
- Verification: `TenantIsolationIntegrationTest`, recursive production source inventory, repository code search for `dayCloseHour`, `LocalDate.now`, `businessDate`, and `TenantStatus`.
- Governance: canonical OAD-001, OAD-002, OAD-003, OAD-005, OAD-006, OAD-026, OAD-027, OAD-032, OAD-033; ZP-REBUILD-005 and OAD-001 decision brief.

