# ZiroPOS --- Verification and Quality Matrix

**Document ID:** ZP-ARCH-009\
**Status:** PROPOSED --- Tailor test execution to repository and
deployment environment

------------------------------------------------------------------------

## 1. Purpose

This document defines what evidence is required before a domain or phase
can be considered complete. It prevents build success, mock tests, or
code inspection from being overstated as production behavior proof.

## 2. Evidence labels

  -----------------------------------------------------------------------
  Label                               Meaning
  ----------------------------------- -----------------------------------
  VERIFIED                            Claim is supported by reproducible
                                      evidence appropriate to that claim

  PARTIALLY VERIFIED                  Only a limited path, layer, or
                                      scenario is proven

  UNVERIFIED                          Evidence is insufficient

  INFERRED                            Conclusion is based on structure or
                                      indirect evidence

  PROPOSED                            Future design, not implemented
                                      behavior
  -----------------------------------------------------------------------

Every report must include evidence location, test command/environment
where relevant, and limitations.

## 3. Verification levels

1.  **Static/source inspection:** confirms code structure or
    implementation details, not necessarily runtime behavior.
2.  **Unit test:** verifies isolated logic with dependencies
    controlled/mocked.
3.  **Repository/data test:** verifies persistence mapping and query
    behavior.
4.  **Integration test:** verifies multiple real components together.
5.  **HTTP/API test:** verifies externally observable request/response
    and security behavior.
6.  **End-to-end test:** verifies complete user workflow across
    frontend/backend.
7.  **Concurrency test:** verifies simultaneous operations and race
    behavior.
8.  **Operational test:** verifies deployment, monitoring, recovery,
    backup, and runtime behavior.

Use the lowest level that can genuinely prove the claim, but do not use
a lower level to claim a higher-level property.

## 4. Quality matrix

  -----------------------------------------------------------------------
  Area                                Minimum evidence
  ----------------------------------- -----------------------------------
  Tenant isolation                    HTTP/integration tests across
                                      tenants and stores; read/write and
                                      invalid context

  Authentication                      Login, expiry, refresh, revoke,
                                      logout, inactive/suspended account

  Authorization                       Role/permission/scope combinations;
                                      denied requests at backend

  Capability                          Enabled/disabled capability
                                      combinations independent of role

  Account provisioning                Invitation, expiry, one-time use,
                                      activation, reset/recovery

  Store Session                       Lifecycle transitions, extension,
                                      stale review, overnight/timezone

  Business Date                       Boundary tests and store policy
                                      scenarios

  Terminal/POS Session                Terminal scope, user binding,
                                      lock/re-auth, revocation

  Employee Shift                      Start/end, overlap policy,
                                      transfer, stale review

  Cash Session                        Opening, movement, expense,
                                      expected/actual, variance,
                                      reconciliation

  Catalog                             Scope, availability, identifiers,
                                      data integrity

  Order                               Valid/invalid transitions, line
                                      update semantics, duplicate and
                                      concurrent requests

  Pricing                             Decimal precision, rounding,
                                      discounts, tax, snapshots

  Payment                             Partial/split, failure, retry,
                                      duplicate, allocation, settlement

  Refund/Void                         Original reference, partial/full
                                      reversal, reason, approval, ledger
                                      effects

  Inventory                           Stock ledger, concurrency,
                                      rollback, transfer, waste,
                                      adjustment

  F&B                                 Kitchen ticket, station routing,
                                      item status, fulfillment, recipe
                                      consumption

  Retail                              Barcode, checkout,
                                      returns/exchange, stock and
                                      financial reversal

  Service                             Availability, booking conflict,
                                      reschedule, cancellation,
                                      completion

  Audit                               Actor, scope, reason, correlation,
                                      immutable history

  API                                 DTO validation, error schema, auth,
                                      compatibility, OpenAPI

  Frontend                            Real API integration, capability
                                      UX, errors, accessibility,
                                      end-to-end

  Migration                           Fresh install, upgrade from prior
                                      schema, data verification, recovery

  Observability                       Logs, metrics, health, correlation,
                                      alerting
  -----------------------------------------------------------------------

## 5. Security test principles

Tests must include: - Missing authentication. - Invalid/expired token. -
Revoked session. - Wrong tenant. - Wrong store. - Missing tenant
context. - Client-supplied actor/store/role manipulation. - Disabled
capability. - Missing permission. - Inactive/suspended account. - Direct
endpoint access bypassing UI. - Background job without explicit scope.

## 6. Financial and inventory test principles

For money/stock-impacting flows, assert: - Before state. - Command
input. - Actor and scope. - Database rows/ledger movements. - After
state. - Audit records. - Rollback behavior. - Duplicate behavior. -
Concurrent behavior.

A response body alone is not sufficient evidence that database, cash,
payment, or inventory state is correct.

## 7. Test environment requirements

Document: - Database engine/version. - Schema/migration setup. -
Container/runtime dependencies. - Environment variables and secrets
handling. - Test isolation and cleanup. - Timezone/clock control. -
External service mocks or test sandboxes. - CI equivalence to local
commands.

Test data must be deterministic. Tests must not rely on production
credentials or external mutable state.

## 8. Checkpoint reporting template

``` text
PHASE:
CLAIM:
STATUS: VERIFIED / PARTIALLY VERIFIED / UNVERIFIED / INFERRED / PROPOSED

EVIDENCE:
- Source files:
- Tests:
- Commands:
- Environment:
- Runtime output:

WHAT IS PROVEN:
WHAT IS NOT PROVEN:
LIMITATIONS:
RISKS:
REMAINING WORK:
RECOMMENDATION: READY / BLOCKED
```

## 9. Release gate

A release cannot be declared ready while: - Critical tenant isolation
defects remain. - Critical authorization bypass remains. - Financial
totals or ledger movements are inconsistent. - Migration integrity is
unknown. - Critical transaction rollback behavior is untested. - Secrets
or credentials are exposed. - Required audit records are missing. -
High-severity defects have no explicit owner-approved mitigation.

## 10. Test suite governance

-   Keep tests aligned with documented business invariants.
-   Avoid test volume as a success metric.
-   Prefer a small number of high-value scenario tests over many
    redundant tests.
-   Preserve failing evidence and logs for diagnosis.
-   Do not weaken assertions merely to obtain a green build.
-   Separate diagnostic tests from permanent regression tests.
-   Name tests by behavior and expected outcome.


## 11. V9 schema baseline verification

The owner-confirmed baseline file is `db/v9/ziropos_v9_schema.sql`
(MySQL 8.4, empty-database creation script). Database verification must
separate these claims:

- **Artifact verified:** the repository file and its DDL have been
  inspected.
- **Fresh-install verified:** the script executes successfully against
  an empty supported MySQL 8.4 database and produces the expected
  tables, keys, checks, and triggers.
- **Application mapping verified:** entity/repository behavior is
  compatible with the resulting schema.
- **Deployment parity verified:** each target environment's live schema
  matches the expected V9 version.
- **Upgrade verified:** an existing prior-version database can be
  upgraded through a documented, tested migration path without data
  loss.

Passing one level does not imply the later levels have passed. A fresh
install from V9 is not evidence that an older populated database can be
upgraded by rerunning the V9 script.

Required high-value checks include: composite-FK cross-store rejection;
unique `(store_id, order_number)` and `(store_id, idempotency_key)`
behavior; one-open-shift-per-store-member constraint; positive order-line
quantity and recipe quantity checks; non-negative order total;
positive expense amount; token-hash uniqueness; session scope/expiry
checks; and append-only enforcement specifically on
`tbl_platform_audit_logs`. Verify nullability and soft-delete behavior
per table rather than applying a global assumption.



## 12. Critical auditability verification requirements

These are proposed acceptance requirements. They do not claim that current audit implementation satisfies them. OAD-027 governs the remaining design decisions.

- Verify every designated critical business mutation produces exactly one durable audit fact with stable identity, correct tenant/store scope, target resource, event type, actor, outcome, timestamps, and correlation references.
- Verify a successful critical business mutation and its required audit fact commit or roll back together. Inject audit persistence failure and prove that no unaudited critical mutation remains committed.
- Verify rejected/denied attempts and suspicious actions are recorded as failed/denied security events without being misrepresented as successful business mutations.
- Verify before/after values or field-level changes accurately represent the committed mutation; verify high-impact approvals, discounts, refunds, cash variances, inventory adjustments, policy changes, role/permission changes, and manual overrides preserve reason and approval evidence where required.
- Verify human, system, provider, and delegated actors are distinguishable; system actions never appear under a real employee identity.
- Verify a single operation can be reconstructed across Order, Payment, Cash, Inventory, approval, and provider callback events using correlation/causation/idempotency references.
- Verify retries and duplicate callbacks do not duplicate either the business effect or its audit evidence.
- Verify audit history cannot be edited/deleted through ordinary application permissions; correction creates a linked record preserving original history.
- Verify audit reads, searches, exports, privileged configuration changes, and cross-store access are authorized and themselves auditable.
- Verify tenant/store isolation for audit queries and exports.
- Verify secrets, credentials, tokens, full payment-card data, and prohibited personal data are not written to audit payloads; verify masking/redaction and log-injection defenses.
- Verify tampering, deletion, disabled logging, storage exhaustion, and audit subsystem failure are detected or handled according to the approved criticality policy.
- Verify retention, archive, backup, and restore preserve audit continuity and integrity according to the approved retention policy.

Separate evidence must be collected for domain ledger correctness, security-event logging, operational diagnostics, and audit history; one log stream must not be used as proof of all four.

## 13. Business Calendar verification requirements

The following are proposed acceptance scenarios for the Business Calendar design. They are verification requirements, not evidence that implementation already exists. Detailed test IDs and fixtures should be created when the relevant implementation phase is authorized.

### 13.1 Policy calculation and period identity
- Verify CALENDAR_DAY changes at exactly 00:00 Store-local time.
- Verify FIXED_LOCAL_CUTOFF immediately before, exactly at, and immediately after the configured boundary (including fractional-second precision where supported).
- Verify one Store's policy does not affect another Store, including Stores in different IANA timezones.
- Verify every accepted event instant resolves to exactly one persisted half-open period interval.
- Verify Business Date label is not treated as the period's unique identity; period ID and Store-scoped sequence remain stable.
- Verify Scheduled and Continuous Stores can independently use either initial Business Date policy.

### 13.2 Policy changes and historical protection
- Verify a 04:00-to-05:00 cutoff change activates only at the approved old-policy boundary and creates the explicitly anchored bridge period (25 hours in the illustrative case).
- Verify the first Business Date label and Store sequence remain continuous across a bridge period, with no duplicate, skipped, overlapping, or unbounded periods.
- Verify an event inside a bridge period resolves by the persisted interval, not by recalculating the new cutoff formula.
- Verify saving a future policy draft does not activate it early.
- Verify historical period boundaries and committed event attribution remain unchanged after Store timezone changes and timezone-rule database updates.
- Verify a mid-period emergency override requires the approved actor, reason, exact instant, old/new versions, first label/sequence, and audit evidence.

### 13.3 Timezone and DST
- Verify normal local boundaries use the single valid offset.
- Verify a cutoff in a DST gap resolves to the first valid instant after the gap under the proposed rule.
- Verify a cutoff in a DST overlap uses the earlier offset/first occurrence under the proposed rule.
- Verify the runtime implementation uses explicit timezone-rule inspection and does not accidentally substitute a library's different gap adjustment behavior.
- Verify the timezone/rules version and resolved offset/instant are retained as provenance for each materialized boundary.

### 13.4 Persistence and concurrency
- Verify MySQL UTC instant persistence round-trips correctly when connection/session timezone settings differ.
- Verify the chosen long-lived timestamp representation supports dates beyond the MySQL TIMESTAMP 2038 upper bound.
- Verify simultaneous scheduler and request-triggered transitions for one Store result in one active period, one transition identity, and no overlapping intervals.
- Verify duplicate transition requests and retries are idempotent.
- Verify concurrent business commands at the cutoff cannot commit with a stale or missing period reference.
- Inject failure between period transition steps and verify transaction rollback or deterministic recovery without a second active period.
- Verify a confirmed business fact and its period attribution commit atomically under the application use case's consistency boundary.

### 13.5 Downtime, offline, and late events
- Verify missed boundaries are caught up in order and repeated catch-up does not duplicate periods.
- Verify empty periods are materialized according to the approved Store calendar activation/lifecycle policy.
- Verify offline events with valid signed time-anchor and sequence evidence receive the correct historical attribution.
- Verify tampered device wall clock, expired anchor, reboot without defensible clock continuity, sequence gap, replay, and policy-version mismatch produce provisional/review-required outcomes.
- Verify uncertain offline timestamps are not silently replaced with server receipt time.
- Verify late events can reference an ENDED period without reactivating it.
- Verify a late event affecting a finalized financial snapshot creates a linked adjustment/supplementary record and does not mutate the original snapshot.

### 13.6 Reporting, authorization, and audit
- Verify Store-local Business Date reports are distinguishable from common UTC/time-window reports across multiple timezones.
- Verify Order, Payment capture/settlement, Refund, Cash movement, Inventory posting, and server receipt timestamps remain separately reportable where applicable.
- Verify unauthorized users cannot change timezone, Business Date policy, or create a boundary override through either UI or direct API.
- Verify policy changes, overrides, corrections, catch-up, and system-initiated transitions retain actor, reason, version, correlation, and before/after evidence.
- Verify provisional/review-required events are visibly excluded or separately identified in confirmed operational/financial reporting until resolved.

### 13.7 Domain event-time attribution
- Verify a draft Order does not receive confirmed Order-origin attribution merely from draft creation.
- Verify submitted-but-unapproved Orders remain distinguishable from accepted/committed Orders where the channel requires approval.
- Verify a scheduled Order preserves acceptance time separately from scheduled release, preparation, and fulfillment times.
- Verify a later Payment or Refund event does not rewrite the Order's original Business Date attribution.
- Verify Payment attempt, authorization, capture/charge success, provider settlement/payout, and server callback receipt are separately recorded when applicable.
- Verify provider-specific payment status mapping does not treat authorization as successful capture unless the provider/channel contract explicitly defines it so.
- Verify cash tender/payment and its associated Cash movement are correlated, independently attributable, and not double-counted.
- Verify refund request, approval, execution/success, and provider settlement are distinct; a failed or pending refund is not reported as a completed refund.
- Verify voiding an uncaptured authorization is not represented as a refund of captured funds.
- Verify inventory reservation changes availability without falsely creating a physical stock movement.
- Verify partial fulfillment produces distinct physical Inventory movements with correct event times and source references.
- Verify F&B/Service consumption triggers follow the approved vertical policy and are not implicitly tied to Order creation.
- Verify Inventory physical movement time remains distinct from financial inventory posting/valuation time.
- Verify a provider event timestamp is retained with its source and validation evidence; server receipt time remains separately queryable.
- Verify reports explicitly choose the relevant event basis (Order accepted, Payment success, settlement, Refund success, Cash movement, physical stock movement) rather than silently filtering every domain by Order date.
