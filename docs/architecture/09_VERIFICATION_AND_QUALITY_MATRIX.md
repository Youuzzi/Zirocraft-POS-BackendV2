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
