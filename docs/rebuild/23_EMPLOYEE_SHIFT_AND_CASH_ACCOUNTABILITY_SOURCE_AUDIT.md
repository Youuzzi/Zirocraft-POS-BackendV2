# Employee Shift and Cash Accountability Source Audit

**Document ID:** ZP-REBUILD-025  
**Version:** 1.2  
**Date:** 2026-12-02  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — no shift, cash, role, or financial policy approved  
**Baseline commit:** `1e32066c4e6c7a92b1aa8470f8b67c833c4377a1`  
**Related:** OAD-006, OAD-008, OAD-009, OAD-027, OAD-035; GAP-017

## 1. Purpose and evidence boundary

This audit traces the legacy Employee Shift and cash-accountability implementation through `ShiftController`, `ShiftServiceImpl`, `ShiftEntity`, `ExpenseEntity`, `SecurityConfig`, the V9 DDL, scheduled stale-shift detection and existing integration tests.

It is a source/DDL/test inventory, not a production database inspection, penetration test, financial reconciliation, or approval of the future domain model. Absence of a source reference means no matching reference was found in the inspected Git tree. OAD-008 and OAD-009 remain authoritative for unresolved owner decisions.

## 2. Current legacy lifecycle

| Operation | Current source behavior | Scope / transaction evidence |
|---|---|---|
| Open shift | Creates an OPEN shift for the authenticated email with opening balance; initializes cash totals and expected balance | `READ_COMMITTED`; store-scoped user lookup; checks for an existing OPEN shift for the same email/store |
| Read current shift | Finds OPEN shift for authenticated email and active store | Store-scoped query; controller checks path `userId` equals authenticated principal |
| Add expense | Locks target shift, requires OPEN, stores expense and increments `totalExpenses`; recomputes expected cash | `READ_COMMITTED`; store-scoped shift lock and actor lookup; expense and shift update share service transaction |
| Close shift | Locks target shift, rejects non-OPEN shift and any ACTIVE order, calculates expected cash and variance, records closer and closes | `READ_COMMITTED`; store-scoped shift lock; actor must be a valid user in active store |
| Stale shift patrol | Hourly job detects OPEN shifts older than 12 hours and logs a warning/audit event | Iterates stores, sets and clears `StoreContext`; explicitly does not auto-close or auto-pay |

The legacy `ShiftEntity` and V9 `tbl_shifts` contain employee-shift state and cash-accountability fields in one record: opening balance, cash/non-cash sales totals, expenses, expected balance, actual balance and variance. The V9 table has one OPEN shift per membership/store uniqueness enforcement. This describes the legacy representation; it is not the approved target model.

## 3. OAD-009 conflict: cash ownership is embedded in Employee Shift

OAD-009 has an owner-approved principle: Cash is a distinct Core domain and Cash Session is a lifecycle separate from Employee Shift. Cash handover and accountability transfer belong to Cash. Cash-point scope, cardinality, state transitions and reconciliation details remain OPEN.

The legacy shift implementation embeds drawer accounting directly in `ShiftEntity` and `tbl_shifts`. `ShiftServiceImpl` computes expected cash as:

`openingBalance + totalSalesCash - totalExpenses`

and stores actual cash and variance on shift close. There is no separate Cash Session entity, repository, service or API in the inspected source inventory, and the V9 schema has no cash-session or cash-movement table (the cash-related tables are `tbl_shifts` and `tbl_expenses`). Cash revenue mutation is also distributed into `OrderServiceImpl.updateShiftRevenue`, which directly changes shift cash/non-cash totals and expected balance when order revenue is added or reversed. This is a verified legacy-to-approved-architecture gap, not an instruction to split or migrate tables immediately.

**Boundary:** Employee Shift should represent employee work/accountability lifecycle. Cash Session should own cash-point lifecycle, movements, handover and reconciliation according to the owner-approved principle. The detailed relationship between an employee shift and one or more cash sessions must wait for OAD-009 design decisions.

## 4. Authorization and actor-attribution findings

### 4.1 Same-store cross-member shift actions are not explicitly constrained

Security route rules permit `ROLE_KASIR`, `ROLE_SUPERVISOR`, `ROLE_ADMIN` and `ROLE_OWNER` for `/shifts/**`; only history and other unrelated route patterns have narrower role lists. The open, expense and close controller methods have no method-level `@PreAuthorize` restriction.

The service verifies that the closing/expense actor is a valid user in the current store, but it does not compare that actor to `shift.user` or require an explicit supervisor/manager permission. Therefore, at source level, any authorized same-store member with one of those route roles can attempt to close or add an expense to another member's OPEN shift. Cross-store attempts are rejected by store-scoped lookup and existing tests.

This may be intentional for supervisors/managers, but the current route set also includes cashiers. OAD-008 asks who may transfer or close a shift and remains a policy gate. Do not infer an owner-approved cross-member action policy from the current code.

### 4.2 Existing tests cover store isolation, not same-store authority

`ShiftIsolationIntegrationTest` covers opening shifts for one member in two stores, rejecting cross-store close, and rejecting cross-store expense. It does not test a cashier acting on another cashier's shift in the same store, nor supervisor/admin delegation, owner override, or transfer/handover.

### 4.3 Shift and expense actions lack explicit audit-service calls

`ShiftServiceImpl` does not inject or call `AuditServiceImpl` for shift open, expense creation or shift close. The hourly stale-shift job does log stale detection and processing errors, but that is not a durable event history for the business actions themselves.

The current source therefore does not establish durable actor-attributed audit records for opening, closing, expense creation, or cash reconciliation. The exact audit event contract, atomicity and append-only controls remain subject to OAD-027 and the future Cash design.

The underlying tenant audit infrastructure also has integrity/observability gaps:
- `AuditLogEntity` is mutable (`@Data`), `AuditLogRepository` is a standard `JpaRepository`, and V9 `tbl_audit_logs` has no append-only UPDATE/DELETE triggers in the inspected DDL. By contrast, `PlatformAuditLogEntity` is `@Immutable` and V9 defines database triggers preventing UPDATE/DELETE on `tbl_platform_audit_logs`.
- The observed `AuditServiceImpl` call sites are item create/delete, recipe update, asynchronous order-event handling, and stale-shift detection. No explicit audit call exists for shift open/expense/close. No audit-specific test class was found in the inspected test tree.
- `OrderEventListener` uses `@Async` with `@EventListener`; the inspected path is not a transactional event listener or durable outbox. This does not establish atomic audit persistence with the originating order transaction.
- `AuditController.getLogs` catches every exception and returns an empty list, making read failure indistinguishable from a genuinely empty audit history.

These findings strengthen the existing OAD-027/GAP-010 audit durability concern; they do not imply the platform audit table and tenant audit table share the same policy.

## 5. Amount validation and cash arithmetic

### 5.1 Expense amount

The controller parses `amount` from an untyped `Map<String,Object>`; neither controller nor `ShiftServiceImpl.addExpense` checks that it is non-null and strictly positive. V9 `tbl_expenses` defines `CHECK (amount > 0)`, which is a persistence guard if that schema constraint is deployed, but the API contract does not provide explicit validation or a stable domain error before persistence.

### 5.2 Opening and actual cash

The controller similarly parses opening and actual cash from untyped maps. No explicit non-negative validation was found in the controller or service. The inspected V9 `tbl_shifts` DDL has decimal columns but no CHECK constraints for non-negative opening balance, actual balance, or variance. Negative physical cash may represent a business exception or an adjustment in some future policy; this audit does not decide the rule.

### 5.3 Arithmetic scope

The legacy expected-cash formula includes opening balance, cash sales and expenses. Non-cash sales are stored separately and excluded from drawer cash, which is consistent with the field names. Order revenue changes are applied by `OrderServiceImpl.updateShiftRevenue`, not a Cash domain service. The inspected V9 table list has no dedicated payment, cash-session or cash-movement ledger table. Refunds, cash movements, paid-in/paid-out, cash transfer, cash handover, change float, tips and cash corrections are not represented as separate typed movement records. Do not extend the formula without the Cash Session movement contract.

## 6. Business Date attribution

`openShift` assigns `businessDate = LocalDate.now()`. This uses the JVM default timezone, not an explicit Store timezone or Business Calendar policy. OAD-006 makes Business Calendar the shared owner of Store-scoped Business Date calculation and supports Store-local timezone/cutoff policies; detailed technical design remains open.

The legacy assignment is therefore not sufficient evidence of correct Store-local Business Date attribution for global/timezone-aware operation. Shift start time is also captured from the server clock. The target design must define which accepted event instant Business Calendar uses and how historical attribution is protected.

## 7. API response and data exposure

The ShiftController returns `ShiftEntity` and `ExpenseEntity` directly for current shift, open, expense, close, history and expense-list responses. Existing `ShiftResponseIntegrationTest` checks that the serialized open-shift response does not include the user's password field. It does not define a complete endpoint/role-specific property allowlist for shift financial totals, variance, actor references, expense data, or nested relationships.

This is already tracked broadly by GAP-017 (SEC-11). No global Jackson entity annotation is recommended; use endpoint-specific DTOs and role-aware property contracts when the API remediation is authorized.

## 8. Existing test evidence and missing cases

### Existing coverage observed

- Shift opens successfully and response excludes the password field.
- A second OPEN shift for the same member/store is rejected without silently closing the first.
- Expense creation and shift close happy path succeeds.
- Opening shifts for one user in two different stores does not cross-close.
- Cross-store close and expense attempts are rejected.
- Stale-shift job is detection-only by source comment and implementation.

### Not established

- Same-store cross-member close/expense authorization matrix.
- Supervisor/admin/owner override and handover behavior.
- Negative, zero, null, excessive-precision or overflow amounts and stable API error mapping.
- Concurrent open-shift attempts and deterministic handling of the unique-key race.
- Audit persistence and atomicity for open/expense/close.
- Cash movement ledger, drawer reconciliation, handover, paid-in/paid-out, refund and correction flows.
- Store-local Business Date across non-default timezone, DST and configured cutoff.
- Role-specific response property allowlists for all shift/expense endpoints.
- MySQL concurrency and rollback behavior for expense/close races.

## 9. Decision and implementation boundaries

- OAD-008 (Employee Shift Policy) remains an open policy question.
- OAD-009 is partially resolved: Cash is a distinct Core domain separate from Employee Shift; cash-point scope and lifecycle details remain open.
- OAD-006 is partially resolved: Business Calendar owns Store-scoped Business Date policy; detailed technical design remains open.
- OAD-027 audit durability and OAD-035 financial finalization readiness remain separate design gates.
- No Cash Session schema, shift ownership/transfer rule, role matrix, expense approval rule, amount policy, Business Calendar integration, or runtime change is approved by this audit.
- No legacy data migration, table split, endpoint exposure, or financial reconciliation policy is authorized here.

## 10. Recommended verification sequence (proposal only)

1. Resolve OAD-008 shift ownership, cross-member close, delegation and transfer rules.
2. Complete OAD-009 Cash Session scope/cardinality/state/movement/handover/reconciliation design.
3. Specify amount validation and stable domain errors for expense/open/close requests.
4. Specify shift and cash audit event semantics, atomicity and failure policy under OAD-027.
5. Bind shift Business Date to the approved Store Business Calendar contract.
6. Add same-store authorization, MySQL concurrency/rollback, audit failure and timezone/cutoff integration tests.
7. Address direct entity response exposure under the existing SEC-11 DTO/property-allowlist work.

## 11. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-02 | Initial read-only source audit of Employee Shift, legacy cash embedding, authorization, amount validation, audit and Business Date gaps | READ-ONLY |
| 1.1 | 2026-12-02 | Added evidence that OrderServiceImpl mutates shift cash totals and V9 has no dedicated payment/cash movement tables | READ-ONLY |
| 1.2 | 2026-12-02 | Extended audit evidence to tenant audit mutability, asynchronous call sites, missing coverage and swallowed read failures | READ-ONLY |
