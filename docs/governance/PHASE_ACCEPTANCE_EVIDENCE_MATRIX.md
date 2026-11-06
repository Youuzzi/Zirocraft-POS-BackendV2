# Historical Phase Acceptance Criteria and Evidence Matrix (archival v1.2-draft record)

**Document ID:** ZP-GOV-MTX-003
**Status:** HISTORICAL / ARCHIVAL — not a current baseline, backlog, or acceptance authority.

**Source:** `docs/governance/07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md` (HISTORICAL DRAFT — SUPERSEDED AS IMPLEMENTATION AUTHORITY). The 140 unique AC identifiers and their phase grouping originate from that superseded draft. The active approved roadmap v1.2 does not carry those AC identifiers forward. This matrix is retained solely to preserve historical analysis and evidence annotations. It is not intended to be remapped or replaced as an active checklist. Any current acceptance criteria must be authored from current authoritative documents in their owning specifications or phase records.

AC0-1 records the historical roadmap-authority approval only; it does not satisfy the full Phase 0 exit criteria of the active roadmap (approval of the architecture document set and no unresolved blocking decision for the next phase).

**Contract-gate limitation (verified 2026-11-06):** references such as `CG-18`, `CG-19`, and `CG-13` originate in the superseded historical v1.2-draft, not the active approved roadmap. They are not approved current roadmap gates. Existing criterion statuses and totals below are preserved as historical evidence annotations; this note does not promote or demote any implementation evidence status.

**Historical counting rule:** each criterion's evidence status is recorded in this matrix against the superseded v1.2-draft baseline. Where no status was assigned in the historical source, the matrix records `NO TAG`. These statuses are not current phase-exit approvals.

**Evidence column** lists test methods confirmed to **exist** in `origin/main` at the matrix's recorded historical baseline. Existence is not a pass result. No test was executed in this review; every pass status is UNVERIFIED for this review. These historical test-existence references are not current implementation evidence. They do not need automatic refresh or retesting. If a current authoritative requirement requires verification at an implementation checkpoint, define and execute current evidence for that requirement independently.

## Historical evidence totals (140 archived criteria)

| Status | Count |
|---|---|
| VERIFIED | 5 |
| PARTIALLY VERIFIED | 10 |
| UNVERIFIED | 73 |
| CONTRADICTED | 42 |
| INFERRED | 1 |
| UNRESOLVED | 1 |
| NO TAG | 8 |

## Summary per phase

| Phase | Criteria | VERIFIED | PARTIAL | UNVERIFIED | CONTRADICTED | Other/NO TAG | Gates referenced |
|---|---|---|---|---|---|---|---|
| 0 | 5 | 1 | 0 | 0 | 0 | 4 | OAD-017, OAD-022 |
| 1 | 4 | 0 | 0 | 0 | 0 | 4 | — |
| 2 | 8 | 1 | 2 | 3 | 0 | 2 | OAD-001 |
| 3 | 8 | 2 | 0 | 5 | 1 | 0 | CG-18, OAD-004, OAD-025 |
| 4 | 5 | 0 | 1 | 3 | 1 | 0 | OAD-002, OAD-003, OAD-004, OAD-020, OAD-024 |
| 5 | 6 | 0 | 0 | 4 | 2 | 0 | OAD-002, OAD-003, OAD-020, OAD-026 |
| 6 | 5 | 0 | 1 | 3 | 1 | 0 | OAD-005, OAD-006 |
| 7 | 5 | 0 | 0 | 4 | 1 | 0 | OAD-007, OAD-025 |
| 8 | 7 | 0 | 1 | 2 | 4 | 0 | CG-18, OAD-008, OAD-009 |
| 9 | 4 | 1 | 1 | 2 | 0 | 0 | OAD-014 |
| 10 | 9 | 0 | 2 | 3 | 4 | 0 | CG-11, CG-18, OAD-010, OAD-013 |
| 11 | 6 | 0 | 0 | 3 | 3 | 0 | OAD-015 |
| 12 | 6 | 0 | 0 | 5 | 1 | 0 | OAD-011, OAD-031 |
| 13 | 6 | 0 | 1 | 3 | 2 | 0 | CG-13, CG-18, OAD-012, OAD-013 |
| 14 | 7 | 0 | 1 | 3 | 3 | 0 | CG-13, CG-18, OAD-013, OAD-016 |
| 15 | 8 | 0 | 0 | 5 | 3 | 0 | CG-19, OAD-010, OAD-011, OAD-013, OAD-021, OAD-023, OAD-030 |
| 16 | 4 | 0 | 0 | 4 | 0 | 0 | OAD-013, OAD-021 |
| 17 | 4 | 0 | 0 | 4 | 0 | 0 | OAD-021 |
| 18 | 7 | 0 | 0 | 2 | 5 | 0 | CG-18, OAD-019, OAD-027 |
| 19 | 9 | 0 | 0 | 2 | 7 | 0 | CG-19, OAD-018, OAD-028 |
| 20 | 4 | 0 | 0 | 4 | 0 | 0 | — |
| 21 | 8 | 0 | 0 | 4 | 4 | 0 | OAD-017, OAD-022, OAD-032 |
| 22 | 5 | 0 | 0 | 5 | 0 | 0 | OAD-021 |

COMPLETE is not claimed for any phase.

## Required test evidence per phase (from superseded historical v1.2-draft)

- **Phase 0:** documentary. No automated test is required in Phase 0. Evidence is the audit report set with file and line references.
- **Phase 1:** reproducible static-analysis output. No automated test is required in Phase 1.
- **Phase 2:** integration tests against MySQL 8.4 (Testcontainers). Negative tests and cross-tenant tests are mandatory.
- **Phase 3:** HTTP and integration tests for AC3-2, AC3-3, AC3-6, AC3-7, AC3-8.
- **Phase 4:** HTTP tests for AC4-1 through AC4-4, plus a negative test for every endpoint-role pair in the matrix.
- **Phase 5:** integration tests for AC5-1 through AC5-6, including a cross-store override test.
- **Phase 6:** boundary tests for timezone and overnight; negative test for automatic close.
- **Phase 7:** HTTP tests for invalid terminal, revoked session, user switch, PIN re-authentication, terminal and store mismatch.
- **Phase 8:** integration tests for AC8-1 through AC8-7, including a negative test that opening a second shift does not change the first shift's totals.
- **Phase 9:** integration and HTTP tests; cross-store negative tests.
- **Phase 10:** integration tests for AC10-1 through AC10-9; concurrency tests for AC10-3 with two threads; negative and cross-store tests.
- **Phase 11:** unit tests for the pricing engine (boundary and mixed cases); integration tests for AC11-1, AC11-3, AC11-6.
- **Phase 12:** integration tests for AC12-1 through AC12-6, including concurrency.
- **Phase 13:** integration tests for AC13-1 through AC13-6, including void after shift close.
- **Phase 14:** concurrency tests for AC14-3; reconciliation test for AC14-1; negative tests for AC14-2 and AC14-4.
- **Phase 15:** HTTP and integration tests for AC15-1 through AC15-6 and AC15-8; WebSocket authorization tests for AC15-7.
- **Phase 16:** integration tests for AC16-1 through AC16-4; cross-store barcode negative test.
- **Phase 17:** integration tests for AC17-1 through AC17-4, including concurrent booking.
- **Phase 18:** integration tests for AC18-1 to AC18-3; concurrency and failure tests for AC18-2 (business rollback leaves no audit row); event duplicate tests for AC18-4.
- **Phase 19:** contract tests for AC19-1 to AC19-6 and AC19-9; generated OpenAPI comparison for AC19-7.
- **Phase 20:** architecture test output; characterization test results per module.
- **Phase 21:** rehearsal reports; repeated concurrency runs; security test results per roadmap doc 09 §5.
- **Phase 22:** end-to-end test reports against a running backend; authorization tests from the UI perspective.

## Criterion-level matrix

| Phase | Criterion | Summary | Status | Existing test method(s) in origin/main |
|---|---|---|---|---|
| 0 | AC0-1 | owner approval of the primary roadmap is recorded in the decision log | VERIFIED | ADR-0009; OAD-034 |
| 0 | AC0-2 | every legacy requirement in the preservation matrix has a status (PRESERVED, REPLACED, DEFERRED, REMOVED WITH | NO TAG | — |
| 0 | AC0-3 | every OPEN decision that blocks Phase 1 has an owner decision or an explicit deferral | NO TAG | — |
| 0 | AC0-4 | environments that may contain deployed databases are listed by the owner (OAD-022) | NO TAG | — |
| 0 | AC0-5 | frontend repository access is confirmed or its absence is recorded | NO TAG | — |
| 1 | AC1-1 | every in-scope file has an owner, a disposition, an evidence level, and a migration risk | NO TAG | — |
| 1 | AC1-2 | every V9 table has an owning domain and an entity-mapping status. Known unmapped tables: | NO TAG | — |
| 1 | AC1-3 | dependency edges are reproducible by a documented command | NO TAG | — |
| 1 | AC1-4 | dead-code candidates are listed; none is deleted in Phase 1 | NO TAG | — |
| 2 | AC2-1 | at least two tenants and at least two stores per tenant exist in test data | VERIFIED | AbstractDatabaseIntegrationTest |
| 2 | AC2-2 | cross-tenant read and write are rejected | PARTIALLY VERIFIED | — |
| 2 | AC2-3 | cross-store read and write follow the approved policy | UNRESOLVED | — |
| 2 | AC2-4 | missing or invalid store context is rejected | PARTIALLY VERIFIED | tokenForSoftDeletedStoreIsRejectedByTenantFilter |
| 2 | AC2-5 | background job runs with explicit scope | UNVERIFIED | — |
| 2 | AC2-6 | database relationship integrity tests: composite FK rejects cross-store references; nullable-scope policy is e | UNVERIFIED | — |
| 2 | AC2-7 | no implicit default store or tenant | INFERRED | — |
| 2 | AC2-8 | cross-store tests exist for audit logs, settings, users, and tokens | UNVERIFIED | — |
| 3 | AC3-1 | the creator of an account never receives or sets its permanent password | CONTRADICTED | — |
| 3 | AC3-2 | activation succeeds with a valid token | UNVERIFIED | — |
| 3 | AC3-3 | invalid, expired, and reused tokens are rejected | UNVERIFIED | — |
| 3 | AC3-4 | revoked session and inactive user are rejected | VERIFIED | revokedMembershipBlocksAccessAndRefresh, suspendedUserCannotLogin |
| 3 | AC3-5 | refresh rotation and reuse detection | VERIFIED | refreshRotatesTokensAndNewAccessTokenWorks, reusingRotatedRefreshTokenRevokesWholeSession |
| 3 | AC3-6 | PIN is a separate credential type with lockout and reset | UNVERIFIED | — |
| 3 | AC3-7 | recovery actions are audited with actor and scope | UNVERIFIED | — |
| 3 | AC3-8 | re-creating a previously revoked membership does not produce a database unique-key error | UNVERIFIED | — |
| 4 | AC4-1 | a valid role without the required capability is denied | UNVERIFIED | — |
| 4 | AC4-2 | a capability without the required permission is denied | UNVERIFIED | — |
| 4 | AC4-3 | client-supplied role or claim manipulation cannot grant access | PARTIALLY VERIFIED | — |
| 4 | AC4-4 | an ADMIN cannot create or elevate another ADMIN, per the decision in OAD-024 | UNVERIFIED | — |
| 4 | AC4-5 | every protected endpoint declares its authorization in one place, not in three places | CONTRADICTED | — |
| 5 | AC5-1 | precedence is documented and tested | UNVERIFIED | — |
| 5 | AC5-2 | invalid values are rejected at the API boundary | UNVERIFIED | — |
| 5 | AC5-3 | store overrides do not leak to other stores | UNVERIFIED | — |
| 5 | AC5-4 | profile changes are audited | UNVERIFIED | — |
| 5 | AC5-5 | every key in | CONTRADICTED | — |
| 5 | AC5-6 | no silent default creation on read | CONTRADICTED | — |
| 6 | AC6-1 | store session lifecycle states are as approved | UNVERIFIED | — |
| 6 | AC6-2 | business date is derived from the store policy, not from | CONTRADICTED | — |
| 6 | AC6-3 | overnight and timezone-boundary tests pass | UNVERIFIED | — |
| 6 | AC6-4 | stale sessions are marked and never closed automatically | PARTIALLY VERIFIED | — |
| 6 | AC6-5 | store close does not close employee or cash sessions | UNVERIFIED | — |
| 7 | AC7-1 | terminal identity is server-verified; a client-supplied terminal identifier is ignored or rejected | CONTRADICTED | — |
| 7 | AC7-2 | terminal and store mismatch is rejected | UNVERIFIED | — |
| 7 | AC7-3 | revoked session and disabled terminal are rejected | UNVERIFIED | — |
| 7 | AC7-4 | idle lock and logout are distinct; idle lock requires re-authentication | UNVERIFIED | — |
| 7 | AC7-5 | protected operations require PIN re-authentication where OAD-025 requires it | UNVERIFIED | — |
| 8 | AC8-1 | opening while another OPEN shift exists returns an explicit conflict and changes nothing | CONTRADICTED | — |
| 8 | AC8-2 | close and expense are restricted to the authorized actor per OAD-008 | CONTRADICTED | — |
| 8 | AC8-3 | expected, actual, and variance are computed and asserted | PARTIALLY VERIFIED | addExpenseAndCloseShiftReturnOk |
| 8 | AC8-4 | stale sessions move to review and are never closed automatically | UNVERIFIED | — |
| 8 | AC8-5 | cash movements are represented; no silent cash mutation | UNVERIFIED | — |
| 8 | AC8-6 | open, close, and expense are audited with actor and scope | CONTRADICTED | — |
| 8 | AC8-7 | historical transactions are not modified by any shift operation | CONTRADICTED | — |
| 9 | AC9-1 | ownership, store scope, variant behavior, and extension points are documented | UNVERIFIED | — |
| 9 | AC9-2 | no business-specific attribute is forced into the shared entity without evidence | UNVERIFIED | — |
| 9 | AC9-3 | soft-deleted items are excluded from reads and cannot be written | PARTIALLY VERIFIED | softDeletedItemIsNotListed |
| 9 | AC9-4 | cross-store item and category writes are rejected | VERIFIED | ownerCannotDeleteItemOfAnotherStore, itemCannotBeCreatedInAnotherStoresCategory |
| 10 | AC10-1 | every valid transition succeeds and every invalid transition returns a conflict | UNVERIFIED | — |
| 10 | AC10-2 | duplicate checkout with the same key returns the original order; same key with different payload returns 409 | UNVERIFIED | — |
| 10 | AC10-3 | a concurrent update with a stale | UNVERIFIED | — |
| 10 | AC10-4 | line operations ADD_LINE, SET_QUANTITY, VOID_LINE work and update totals and stock once | PARTIALLY VERIFIED | updateOrderAdjustsStockByQuantityDelta |
| 10 | AC10-5 | omitted items are never silently removed or retained | CONTRADICTED | — |
| 10 | AC10-6 | paying a VOID order is rejected | CONTRADICTED | voidOfNonCashOrderReversesNonCashNotCash |
| 10 | AC10-7 | tenant and store scope on every command | PARTIALLY VERIFIED | ownerOfAnotherStoreCannotVoidOrder, checkoutRejectsItemFromAnotherStore |
| 10 | AC10-8 | order, payment, fulfillment, and kitchen dimensions are stored separately | CONTRADICTED | — |
| 10 | AC10-9 | a client cannot set fulfillment to a state the server has not derived | CONTRADICTED | — |
| 11 | AC11-1 | a line's unit price is immutable after creation, except by an approved and audited command | CONTRADICTED | — |
| 11 | AC11-2 | rounding is documented and tested at boundary values | UNVERIFIED | — |
| 11 | AC11-3 | tax rate and service rate are stored per order | CONTRADICTED | — |
| 11 | AC11-4 | mixed adjustments (discount, tax, service, rounding) produce the documented grand total | UNVERIFIED | — |
| 11 | AC11-5 | discount requires approval per policy and is audited | UNVERIFIED | — |
| 11 | AC11-6 | a settings change does not alter an existing order's total | CONTRADICTED | — |
| 12 | AC12-1 | an unregistered payment method is rejected | CONTRADICTED | — |
| 12 | AC12-2 | partial and split payments allocate correctly; remaining balance is correct | UNVERIFIED | — |
| 12 | AC12-3 | duplicate and retried payments are idempotent | UNVERIFIED | — |
| 12 | AC12-4 | a failed payment does not change the balance | UNVERIFIED | — |
| 12 | AC12-5 | concurrent payments on one order produce a correct balance | UNVERIFIED | — |
| 12 | AC12-6 | a payment never changes the order lifecycle except through the approved transition | UNVERIFIED | — |
| 13 | AC13-1 | each correction type is distinct in data and in API | CONTRADICTED | — |
| 13 | AC13-2 | every correction references its original transaction | UNVERIFIED | — |
| 13 | AC13-3 | partial refund cannot exceed the refundable amount | UNVERIFIED | — |
| 13 | AC13-4 | void after shift close creates an adjustment in the current shift and does not change the closed shift | CONTRADICTED | — |
| 13 | AC13-5 | every correction records actor, reason, and approver | PARTIALLY VERIFIED | — |
| 13 | AC13-6 | inventory effect of each correction follows the rule in OAD-013 | UNVERIFIED | — |
| 14 | AC14-1 | ledger reconciles to balance for every item after any sequence of operations | UNVERIFIED | — |
| 14 | AC14-2 | every movement has a non-null actor | CONTRADICTED | — |
| 14 | AC14-3 | concurrent sales do not oversell beyond the negative-stock policy | UNVERIFIED | — |
| 14 | AC14-4 | a duplicate command does not create a second movement | UNVERIFIED | — |
| 14 | AC14-5 | a failed operation leaves no partial movement | PARTIALLY VERIFIED | checkoutRejectsItemFromAnotherStore |
| 14 | AC14-6 | REFUND, RESTOCK, TRANSFER, WASTE are supported | CONTRADICTED | — |
| 14 | AC14-7 | movement direction does not depend on the sign of the quantity argument | CONTRADICTED | — |
| 15 | AC15-1 | pay-first and pay-later behave per capability | UNVERIFIED | — |
| 15 | AC15-2 | item lifecycle moves OPEN, PREPARING, READY, SERVED in order; no backward move | CONTRADICTED | — |
| 15 | AC15-3 | a kitchen station sees only its own queue | UNVERIFIED | — |
| 15 | AC15-4 | item changes after dispatch follow the OAD-010 rule | UNVERIFIED | — |
| 15 | AC15-5 | fulfillment is derived from item states and cannot be set directly by the client | CONTRADICTED | — |
| 15 | AC15-6 | recipe consumption follows the OAD-013 timing and is recorded with a recipe revision | UNVERIFIED | — |
| 15 | AC15-7 | a realtime subscription requires authentication and authorization for tenant, store, and station | CONTRADICTED | — |
| 15 | AC15-8 | a KITCHEN user cannot read payment or total fields | UNVERIFIED | — |
| 16 | AC16-1 | barcode is unique within a store and never across stores | UNVERIFIED | — |
| 16 | AC16-2 | retail checkout completes and reconciles to payment | UNVERIFIED | — |
| 16 | AC16-3 | a return reverses stock per OAD-013 and records the original sale | UNVERIFIED | — |
| 16 | AC16-4 | exchange is recorded as return plus sale with a single reference | UNVERIFIED | — |
| 17 | AC17-1 | booking conflicts are rejected | UNVERIFIED | — |
| 17 | AC17-2 | availability changes do not orphan existing bookings | UNVERIFIED | — |
| 17 | AC17-3 | cancellation and reschedule follow the policy and are audited | UNVERIFIED | — |
| 17 | AC17-4 | service completion updates fulfillment state only | UNVERIFIED | — |
| 18 | AC18-1 | identity, permission, money, stock, shift, and configuration changes each produce an audit record with actor a | CONTRADICTED | — |
| 18 | AC18-2 | audit is written in the same transaction as the business change, or is guaranteed by outbox, per OAD-019 and O | CONTRADICTED | — |
| 18 | AC18-3 | audit records never store a null actor for an authenticated action. `CONTRADICTED` (VERIFIED: | CONTRADICTED | — |
| 18 | AC18-4 | event retry and duplicate delivery are tested | UNVERIFIED | — |
| 18 | AC18-5 | correlation ID appears in logs and error responses | CONTRADICTED | — |
| 18 | AC18-6 | health and metrics endpoints exist and are protected | CONTRADICTED | — |
| 18 | AC18-7 | sensitive data is filtered from logs | UNVERIFIED | — |
| 19 | AC19-1 | no endpoint accepts or returns a persistence entity | CONTRADICTED | — |
| 19 | AC19-2 | every request body is validated at the boundary | CONTRADICTED | — |
| 19 | AC19-3 | HTTP status follows the approved table and is tested for each mapping | CONTRADICTED | — |
| 19 | AC19-4 | every error has a stable code and a correlation ID | CONTRADICTED | — |
| 19 | AC19-5 | idempotency contract is tested for same-key same-payload and same-key different-payload | CONTRADICTED | — |
| 19 | AC19-6 | list endpoints enforce a maximum page size | CONTRADICTED | — |
| 19 | AC19-7 | OpenAPI matches runtime behavior | UNVERIFIED | — |
| 19 | AC19-8 | frontend consumers are mapped for every changed endpoint | UNVERIFIED | — |
| 19 | AC19-9 | no error response contains exception text, SQL, stack traces, or secrets | CONTRADICTED | — |
| 20 | AC20-1 | no forbidden core-to-business dependency | UNVERIFIED | — |
| 20 | AC20-2 | no unexplained package cycle | UNVERIFIED | — |
| 20 | AC20-3 | each moved module passes its characterization tests, build, and runtime checks | UNVERIFIED | — |
| 20 | AC20-4 | legacy packages are deprecated with a removal date tied to a passing migration | UNVERIFIED | — |
| 21 | AC21-1 | every release-critical risk is closed or accepted by the owner in writing | UNVERIFIED | — |
| 21 | AC21-2 | production configuration uses | CONTRADICTED | — |
| 21 | AC21-3 | no literal secret exists in source or test resources | CONTRADICTED | — |
| 21 | AC21-4 | concurrency tests for order, shift, stock, and idempotency pass repeatedly | UNVERIFIED | — |
| 21 | AC21-5 | fresh-install and upgrade migrations are tested on representative data (OAD-017) | UNVERIFIED | — |
| 21 | AC21-6 | backup and restore are rehearsed and documented | UNVERIFIED | — |
| 21 | AC21-7 | health, metrics, and logs are available and protected | CONTRADICTED | — |
| 21 | AC21-8 | smoke test and integration tests use the baseline engine version | CONTRADICTED | — |
| 22 | AC22-1 | frontend inventory exists and is reviewed | UNVERIFIED | — |
| 22 | AC22-2 | every protected action is rejected by the backend when unauthorized, regardless of UI state | UNVERIFIED | — |
| 22 | AC22-3 | critical end-to-end workflows pass against real backend data | UNVERIFIED | — |
| 22 | AC22-4 | no mock data is used in a production workflow | UNVERIFIED | — |
| 22 | AC22-5 | error, loading, and empty states are handled for each workflow | UNVERIFIED | — |
