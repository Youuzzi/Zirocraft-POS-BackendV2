# ZiroPOS --- Architecture Constitution

**Document ID:** ZP-ARCH-001\
**Status:** PROPOSED --- Pending owner approval\
**Applies to:** Backend, frontend integration, database, automated jobs,
and engineering agents.

------------------------------------------------------------------------

## 1. Purpose

This constitution defines the principles that every ZiroPOS module and
contributor must follow. It exists to prevent security shortcuts, domain
leakage, hidden financial mutations, and inconsistent architecture
decisions.

These rules are intended to become binding after explicit approval.

## 2. System architecture

1.  ZiroPOS begins as a **Modular Monolith**.
2.  Modules must have explicit responsibilities and dependency
    boundaries.
3.  Shared core must not depend on specialized business domains.
4.  Infrastructure details must not become the owner of business policy.
5.  Microservices are not introduced without a documented decision
    supported by operational evidence.
6.  A package diagram is not permission to create unnecessary
    abstractions or empty classes.

## 3. Backend authority

The backend is the source of truth for:

-   Authentication and effective authorization.
-   Tenant and store scope.
-   Business rules and lifecycle transitions.
-   Pricing, tax, discounts, rounding, and financial totals.
-   Payment and refund state.
-   Inventory quantity and stock movements.
-   Shift and cash reconciliation.
-   Audit history.

The frontend may calculate provisional display values for UX, but the
backend must validate and calculate authoritative values before
committing business state.

Client-supplied identity, role, store ID, actor ID, permission, total,
or status is untrusted until validated server-side.

## 4. Tenant and store isolation

1.  Tenant isolation must be enforced server-side.
2.  Store-scoped operations must resolve an explicit authorized store
    scope.
3.  Missing or invalid context must fail closed.
4.  No default tenant/store fallback may silently grant access.
5.  Cross-tenant and unauthorized cross-store reads and writes must be
    rejected.
6.  Background jobs must declare whether they run per tenant/store or as
    an explicitly authorized system operation.
7.  Global/system operations must be explicit, narrowly scoped, logged,
    and tested.
8.  Database constraints should reinforce tenant integrity where
    technically possible; application checks remain necessary.

The exact relationship between tenant and store, including whether a
user can belong to multiple stores or tenants, must follow the approved
domain model and schema.

## 5. Role, permission, and capability separation

These concepts are distinct:

-   **Role:** A named responsibility or access bundle assigned to a user
    within a defined scope.
-   **Permission:** Authorization to perform a particular action on a
    resource.
-   **Capability:** A product feature or domain capability enabled for a
    tenant/store through product configuration or entitlement.
-   **User Assignment:** The actual role or scoped access assigned to a
    particular user.

A user action is permitted only when all applicable conditions are
satisfied:

``` text
Authenticated
AND Valid Tenant / Store Scope
AND Required Capability Enabled
AND Required Permission Granted
AND Business Policy Allows
```

A role does not automatically enable a product capability. A capability
does not automatically grant a user permission. A frontend-hidden menu
is not authorization.

## 6. Lifecycle separation

Do not conflate:

-   Operating Hours and actual Store Session.
-   Store Session and Employee Shift.
-   Employee Shift and Cash Session.
-   Business Date and Calendar Date.
-   POS Session and authentication session.
-   Idle Lock and Logout.
-   Order Status and Payment Status.
-   Payment and Refund.
-   Kitchen Preparation and Customer Fulfillment.
-   Void, Refund, Expense, and Cash Adjustment.

Each lifecycle requires its own owner, state transitions, invariants,
actor attribution, and tests.

## 7. Financial integrity

1.  No silent financial mutation.
2.  No fake actor identity.
3.  No implicit payment merely to close a shift or session.
4.  No rewriting historical financial records to make current balances
    appear correct.
5.  Corrections must be represented by explicit, attributable operations
    such as refund, reversal, adjustment, or reconciliation, according
    to approved policy.
6.  Every money-impacting operation must record actor, scope, time,
    reason where required, source reference, and resulting state.
7.  Money calculations must use an explicitly chosen decimal precision
    and rounding policy. Floating-point binary types must not be used
    for authoritative monetary calculations.
8.  Idempotency and concurrency behavior must be defined for
    money-impacting commands.

## 8. Inventory integrity

1.  Stock changes must be represented by traceable movements or an
    equivalent auditable ledger model.
2.  Current stock must not be the only historical record of inventory
    activity.
3.  Consumption timing must be defined by business policy and workflow.
4.  Voids, refunds, waste, returns, transfers, and adjustments must have
    explicit inventory semantics.
5.  Inventory and order changes that must be atomic must share a correct
    transaction boundary or use a documented consistency mechanism.
6.  Recipe/BOM behavior is business-specific where appropriate and must
    not be imposed on every business vertical.

## 9. Transaction boundaries and concurrency

Before decomposing a service or changing persistence behavior, identify:

-   The command's transaction boundary.
-   All participating aggregates and repositories.
-   Atomicity requirements.
-   Rollback semantics.
-   Locking or optimistic concurrency strategy.
-   Idempotency key scope and uniqueness.
-   External side effects.
-   Post-commit actions and failure recovery.

A sub-service does not automatically need its own transaction.
Transaction ownership must be intentional.

## 10. Time and business date

1.  Store operating schedules are planned configuration.
2.  Store sessions represent actual operational state.
3.  Employee shifts represent actual staff responsibility periods.
4.  Cash sessions represent cash-drawer accountability periods.
5.  Business date follows an explicit store/business policy.
6.  `LocalDate.now()` must not be treated as a universal business-date
    authority.
7.  Overnight operations and timezone boundaries must be explicitly
    tested.
8.  Extensions, stale sessions, and closures must have explicit
    actor/reason/policy semantics.

## 11. Background and scheduled processing

Scheduled work must not silently:

-   Pay orders.
-   Close shifts or cash sessions.
-   Delete business records.
-   Reassign ownership.
-   Rewrite historical state.
-   Change financial truth.

Where automated detection is useful, prefer:

``` text
DETECT
  → MARK STALE / ANOMALY
  → NOTIFY / REVIEW
  → EXPLICIT AUTHORIZED ACTION
```

Any automated mutation requires a separate approved policy, system actor
identity, audit, idempotency, and failure strategy.

## 12. API and frontend rules

-   API contracts must be explicit and documented.
-   Request DTOs must not expose persistence entities as unrestricted
    mass-assignment inputs.
-   Validation must occur at the API boundary and in domain invariants
    where necessary.
-   Errors must use predictable status and response formats.
-   Frontend must not bypass backend authorization.
-   Frontend business state must be derived from backend responses and
    explicit client state rules.
-   API changes must include frontend impact analysis and compatibility
    planning.

## 13. Persistence and schema rules

-   Schema changes require reviewed migrations.
-   ORM auto-DDL must not be used as an uncontrolled production schema
    authority.
-   Existing data must be preserved unless a reviewed migration
    explicitly transforms it.
-   Foreign key types, indexes, nullability, uniqueness, and tenant
    relationships must be verified.
-   Database schema and entity mapping must be tested together.
-   The owner-confirmed V9 schema baseline is
    `db/v9/ziropos_v9_schema.sql` (MySQL 8.4, fresh empty database).
-   This baseline is the reference for current V9 schema design, but it
    does not prove live database parity or provide an upgrade migration.
-   Deployment schema, migration history, and ORM behavior must still be
    verified before destructive or compatibility-sensitive changes.

## 14. Decomposition rules

Decompose by responsibility, domain ownership, dependency, and
transaction boundary---not by arbitrary line count.

Avoid: - God services/controllers/components/contexts. - Generic
`common` or `utils` dumping grounds. - Duplicate domain models with
unclear ownership. - Circular module dependencies. - Cross-domain
repository access. - Abstractions created without a real use case.

Small classes are not automatically good; large classes are not
automatically bad. The responsibility and coupling are what matter.

## 15. Auditability and observability

Critical events must be attributable and traceable. At minimum,
evaluate:

-   Who performed the action.
-   What action occurred.
-   When it occurred.
-   Tenant/store scope.
-   Target entity/reference.
-   Reason or approval where required.
-   Correlation/request identifier.
-   Before/after values or a safe change representation where
    appropriate.

Audit records must not be casually rewritten or deleted. Sensitive
secrets and credentials must never be stored in audit payloads.

## 16. Testing and evidence

-   Build success is not domain verification.
-   Security claims require security tests.
-   Tenant isolation claims require cross-scope tests.
-   Financial claims require transaction and ledger assertions.
-   Concurrency claims require concurrent execution tests.
-   API claims require HTTP-level contract tests where appropriate.
-   Every checkpoint reports VERIFIED, PARTIALLY VERIFIED, UNVERIFIED,
    INFERRED, or PROPOSED with evidence.

## 17. AI and contributor governance

An AI agent or contributor must:

1.  Read the relevant architecture documents before work.
2.  Inspect actual source and tests before making claims.
3.  Separate existing behavior from proposed design.
4.  Never silently change approved decisions.
5.  Never modify code during a read-only audit.
6.  Stop when required evidence or contract is missing.
7.  Report affected files, migration implications, tests, risks, and
    rollback.
8.  Wait for explicit approval at required checkpoints.

## 18. Amendment process

A constitutional rule can be changed only through a documented
Architecture Decision Record containing rationale, alternatives, impact,
evidence, migration implications, and owner approval.
