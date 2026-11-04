# ZiroPOS --- Final Backend Architecture & Refactoring Roadmap

**Document ID:** ZP-ARCH-007\
**Status:** APPROVED — PRIMARY IMPLEMENTATION ROADMAP (owner approval recorded 2026-11-04)\
**Supersedes:** Historical Phase 0–18 roadmap at `🔒 FINAL BACKEND REFACTOR ROADMAP.md` as the active execution authority; historical file is preserved.\
**Execution mode:** Controlled, evidence-driven, domain-by-domain migration

------------------------------------------------------------------------

## 1. Purpose

This roadmap evolves the previous Phase 0--18 backend refactor plan into
a broader architecture program aligned with:

**Modular Monolith + Shared Core + Specialized Business Domains +
Configurable Platform Layer.**

It preserves the previous roadmap's security, tenant isolation,
lifecycle, financial integrity, database, and checkpoint principles
while adding explicit architecture feasibility, domain ownership,
package migration, and vertical-specific implementation.

The project owner approved this roadmap on 2026-11-04 as the primary implementation sequence, provided that execution remains aligned with the established ZiroPOS product vision. Approval of this roadmap does not automatically approve the entire architecture documentation pack, accept proposed ADRs, close unrelated OADs, or mark any phase complete. Phase 0 remains responsible for evidence-based architecture feasibility and the required phase checkpoints.

## 2. Execution protocol

Every phase follows:

``` text
AUDIT
 → DEPENDENCY MAP
 → CURRENT BEHAVIOR / CONTRACT
 → CONFLICT ANALYSIS
 → DESIGN
 → CHECKPOINT APPROVAL
 → IMPLEMENT
 → TEST / TYPE CHECK
 → BUILD
 → VERIFY
 → CHECKPOINT
```

A blocked phase stops. Do not create undocumented workarounds.

## 3. Phase overview

  -----------------------------------------------------------------------
  Phase                   Name                    Main outcome
  ----------------------- ----------------------- -----------------------
  0                       Architecture            Current-state evidence
                          Feasibility &           and approved target
                          Documentation Freeze    architecture

  1                       Domain & Dependency     Complete component
                          Inventory               ownership and migration
                                                  classification

  2                       Tenant / Store          Proven tenant/store
                          Foundation              scope and isolation

  3                       Identity & Account      Secure account,
                          Lifecycle               credential, and session
                                                  lifecycle

  4                       Authorization &         Separate roles,
                          Capability Foundation   permissions,
                                                  capabilities, and
                                                  assignments

  5                       Business Profile &      Business type and
                          Configuration           scoped configuration
                          Foundation              model

  6                       Store Operations &      Explicit store session
                          Business Date           and business date
                                                  policy

  7                       Terminal & POS Session  Terminal binding and
                                                  POS session lifecycle

  8                       Employee Shift & Cash   Separate responsibility
                          Session                 and cash accountability

  9                       Shared Catalog          Stable cross-vertical
                          Foundation              catalog concepts

  10                      Order Core              Shared order lifecycle
                                                  and command/query
                                                  contracts

  11                      Pricing & Commercial    Authoritative pricing,
                          Rules                   tax, discount, and
                                                  rounding

  12                      Payment Foundation      Payment records,
                                                  allocation, retries,
                                                  and settlement

  13                      Refund, Void &          Explicit reversal and
                          Financial Corrections   correction semantics

  14                      Inventory & Stock       Auditable stock
                          Ledger                  movement and
                                                  consistency

  15                      Business Domain: F&B    Tables, reservation,
                                                  kitchen, recipe, and
                                                  fulfillment

  16                      Business Domain: Retail Retail checkout,
                                                  barcode, returns, and
                                                  policies

  17                      Business Domain:        Appointment and service
                          Service                 fulfillment foundation

  18                      Audit, Events &         Traceability and
                          Operational             reliable domain event
                          Observability           behavior

  19                      API Contract            Stable, documented
                          Stabilization           public backend
                                                  contracts

  20                      Architecture & Package  Approved target package
                          Migration Completion    structure and
                                                  dependency enforcement

  21                      Test, Security &        Cross-domain quality
                          Production Hardening    and release readiness

  22                      Frontend Integration &  Domain-by-domain
                          Product Workflow        frontend integration
                          Completion              
  -----------------------------------------------------------------------

The phase order is the owner-approved baseline sequence. Actual dependencies may demonstrate that a controlled reordering is necessary during Phase 0; any such reordering still requires an explicit decision log entry and owner approval before execution.

------------------------------------------------------------------------

## PHASE 0 --- ARCHITECTURE FEASIBILITY & DOCUMENTATION FREEZE

### Objective

Establish an evidence-based understanding of the current repository and
approve the target architecture before broad code changes.

### Audit scope

-   Backend packages and source files.
-   Frontend repository and API consumers.
-   Entities, repositories, services, controllers, DTOs, enums,
    utilities.
-   Security, tenant/store filters, authorization.
-   Database schema and migrations.
-   Transactions, locking, idempotency, scheduled tasks.
-   Events and external integrations.
-   Tests and build configuration.
-   Existing roadmap and architecture decisions.

### Required outputs

-   Current architecture inventory.
-   File/component classification.
-   Current domain map.
-   Dependency map.
-   Transaction boundary map.
-   Security boundary map.
-   Owner-confirmed V9 schema baseline inventory.
-   Live database parity, deployment-version, and upgrade-path assessment.
-   API/frontend contract map.
-   Target architecture documents.
-   Reconciliation of historical phases 0--18.
-   Open decisions list.

### Restrictions

Read-only. No package moves, source edits, schema edits, endpoint
changes, or deletions.

### Exit criteria

Owner approves the architecture document set and the next phase has no
unresolved blocking decision.

------------------------------------------------------------------------

## PHASE 1 --- DOMAIN & DEPENDENCY INVENTORY

### Objective

Convert repository findings into a file-by-file migration plan.

### Required classification

`KEEP`, `REFACTOR`, `RELOCATE`, `REDESIGN`, `REBUILD`, `DEPRECATE`,
`REMOVE`, `MISSING`, `UNVERIFIED`.

### Required maps

-   File-to-domain ownership.
-   Class-to-responsibility.
-   Dependency edges.
-   Repository/table ownership.
-   API consumers.
-   Transaction participants.
-   Scheduled/background execution.
-   Dead-code candidates with evidence.

### Restrictions

No deletion or relocation based only on naming or lack of obvious
references.

### Exit criteria

Every in-scope component has an owner, disposition, evidence level, and
migration risk.

------------------------------------------------------------------------

## PHASE 2 --- TENANT / STORE FOUNDATION

### Objective

Establish fail-closed tenant and store isolation.

### Scope

-   Tenant identity and lifecycle.
-   Store/branch identity.
-   Store membership and access scope.
-   Request context resolution.
-   Hibernate/filter/query scope.
-   Repository write scope.
-   Background and scheduled scope.
-   Cross-tenant relationship integrity.

### Required verification

-   At least two tenants and multiple stores.
-   Cross-tenant read/write rejection.
-   Cross-store read/write behavior according to explicit policy.
-   Missing/invalid context rejection.
-   Background job scope.
-   Database relationship integrity.
-   No implicit default store or tenant fallback.

### Exit criteria

Isolation behavior is demonstrated by integration tests against the real
supported database engine or an equivalent production-representative
environment.

------------------------------------------------------------------------

## PHASE 3 --- IDENTITY & ACCOUNT LIFECYCLE

### Objective

Separate identity, authentication, credentials, and sessions.

### Scope

-   Account creation and invitation.
-   Activation.
-   Password setup/reset.
-   PIN setup/reset.
-   Access token.
-   Refresh session and rotation.
-   Revocation and logout.
-   Inactive/suspended account behavior.
-   Session lifecycle and recovery.

### Security requirements

-   Creator never receives permanent credentials.
-   Setup/recovery tokens are purpose-bound, expiring, single-use, and
    stored safely.
-   Refresh tokens are type-enforced and revocable.
-   Password and PIN remain separate credential types.
-   Sensitive recovery actions are audited.

### Exit criteria

HTTP and integration tests cover activation, invalid/expired/reused
tokens, revocation, inactive users, and refresh rotation.

------------------------------------------------------------------------

## PHASE 4 --- AUTHORIZATION & CAPABILITY FOUNDATION

### Objective

Implement distinct role, permission, capability, and user assignment
concepts.

### Scope

-   Role definitions.
-   Permission definitions.
-   Scoped user assignments.
-   Tenant/store enabled capabilities.
-   Effective access evaluation.
-   Backend authorization enforcement.
-   Capability dependencies and unavailable-feature behavior.

### Authorization formula

``` text
Authenticated
AND Valid Scope
AND Capability Enabled
AND Permission Granted
AND Business Policy Allows
```

### Exit criteria

Tests prove that a valid role without a required capability is denied, a
capability without permission is denied, and client-side role
manipulation cannot grant access.

------------------------------------------------------------------------

## PHASE 5 --- BUSINESS PROFILE & CONFIGURATION FOUNDATION

### Objective

Establish business type and scoped configuration without creating a
universal untyped settings store.

### Scope

-   Business profile/type.
-   Tenant/store configuration.
-   Configuration validation.
-   Configuration inheritance and precedence.
-   Defaults and explicit overrides.
-   Capability/configuration interaction.

### Exit criteria

Configuration precedence, invalid values, store overrides, and business
profile changes are documented and tested.

------------------------------------------------------------------------

## PHASE 6 --- STORE OPERATIONS & BUSINESS DATE

### Objective

Separate planned operating hours, actual store session, and business
date.

### Scope

-   Operating schedule.
-   Store Session lifecycle.
-   Preparing/open/closing/closed states as approved.
-   Extension and early closure.
-   Business date policy.
-   Timezone and overnight operations.
-   Stale/anomaly detection.

### Rules

-   Store Session is not Employee Shift.
-   Business Date is not Calendar Date.
-   Expiry alone must not trigger financial mutation.
-   Store close must not silently close employee or cash sessions.

### Exit criteria

Tests cover overnight stores, timezone boundaries, extensions, stale
sessions, and explicit closure actions.

------------------------------------------------------------------------

## PHASE 7 --- TERMINAL & POS SESSION

### Objective

Define terminal identity and POS session lifecycle.

### Scope

-   Terminal registration/identity.
-   Store binding.
-   POS Session.
-   User binding and re-authentication.
-   Idle lock behavior.
-   Session revocation and terminal disablement.

### Rules

`Idle Lock ≠ Logout`.

Frontend lock is UX; backend must validate re-authentication and session
authorization for protected operations.

### Exit criteria

Tests cover invalid terminal, revoked session, user switch, PIN
re-authentication, and terminal/store mismatch.

------------------------------------------------------------------------

## PHASE 8 --- EMPLOYEE SHIFT & CASH SESSION

### Objective

Separate staff responsibility from cash drawer accountability.

### Employee Shift scope

-   Actual start/end.
-   Overlap policy.
-   Transfer and extension.
-   Stale/review state.
-   Actor attribution.

### Cash Session scope

-   Opening float.
-   Cash in/out.
-   Expenses.
-   Expected balance.
-   Actual balance.
-   Variance.
-   Reconciliation and adjustment.

### Prohibited behavior

No timer-based forced financial closure, automatic payment of active
orders, fake actor, or silent cash mutation.

### Exit criteria

Tests prove reconciliation, variance, stale review, transfer, and close
behavior without modifying historical transactions.

------------------------------------------------------------------------

## PHASE 9 --- SHARED CATALOG FOUNDATION

### Objective

Establish only the catalog concepts genuinely shared across verticals.

### Scope

-   Items/products.
-   Categories.
-   Units.
-   Identifiers/barcodes where shared.
-   Availability and store assortment.
-   Price reference contracts.

### Exit criteria

Ownership, store scope, variant behavior, and vertical extension points
are documented. Business-specific attributes are not forced into a
universal entity without evidence.

------------------------------------------------------------------------

## PHASE 10 --- ORDER CORE

### Objective

Establish a shared order lifecycle without combining payment, kitchen,
and fulfillment state.

### Scope

-   Order aggregate/identity.
-   Order lines.
-   Create/update/cancel/void command semantics.
-   Order status transitions.
-   Snapshots and source references.
-   Idempotency.
-   Concurrency behavior.

### Required lifecycle separation

-   Order Status.
-   Payment Status.
-   Fulfillment Status.
-   Kitchen/Preparation Status where applicable.
-   Sync Status where applicable.

### Exit criteria

Tests cover valid/invalid transitions, duplicate requests, concurrent
updates, line-level changes, and tenant/store scope.

------------------------------------------------------------------------

## PHASE 11 --- PRICING & COMMERCIAL RULES

### Objective

Make backend pricing authoritative and reproducible.

### Scope

-   Unit price snapshot.
-   Subtotal.
-   Discount.
-   Tax.
-   Service charge.
-   Rounding.
-   Grand total.
-   Price changes over time.
-   Approval policies for discounts.

### Exit criteria

Decimal precision and rounding rules are documented and tested for
boundary values and mixed adjustments.

------------------------------------------------------------------------

## PHASE 12 --- PAYMENT FOUNDATION

### Objective

Separate payment records and lifecycle from order lifecycle.

### Scope

-   Payment method registry/configuration.
-   Payment attempts and records.
-   Partial/split payment.
-   Allocation to order balance.
-   Retry and idempotency.
-   Payment failure/cancellation.
-   Gateway reference and settlement status where applicable.

### Exit criteria

Tests cover partial, split, duplicate, failed, retried, and concurrent
payments with correct remaining balance.

------------------------------------------------------------------------

## PHASE 13 --- REFUND, VOID & FINANCIAL CORRECTIONS

### Objective

Represent reversals and corrections explicitly.

### Separate concepts

-   Order cancellation.
-   Void.
-   Refund.
-   Expense.
-   Cash adjustment.
-   Payment reversal.

### Scope

-   Actor and reason.
-   Approval policy.
-   Original transaction reference.
-   Partial/full refund.
-   Cash/payment method semantics.
-   Inventory consequences.
-   Audit and reconciliation.

### Exit criteria

Tests prove that each operation affects the correct payment, cash,
inventory, and audit records without rewriting history.

------------------------------------------------------------------------

## PHASE 14 --- INVENTORY & STOCK LEDGER

### Objective

Create a traceable inventory foundation with explicit consumption
policies.

### Scope

-   Stock ledger.
-   Balance.
-   Reservation.
-   Adjustment.
-   Transfer.
-   Restock/receiving contracts.
-   Waste and spoilage.
-   Sale/void/refund relationship.
-   Concurrency and negative-stock policy.

### Exit criteria

Ledger reconciliation, concurrent sale, duplicate command, rollback, and
correction scenarios are verified.

------------------------------------------------------------------------

## PHASE 15 --- BUSINESS DOMAIN: F&B

### Objective

Implement F&B workflows using shared core contracts without making them
universal requirements.

### Candidate scope

-   Zone/table.
-   Reservation.
-   Dining/takeaway/delivery modes.
-   Kitchen station.
-   KDS.
-   Preparation tickets and item-level status.
-   Recipe/BOM.
-   Food fulfillment.
-   Waste and post-production cancellation policy.

### Exit criteria

Tests cover pay-first/pay-later policy, item-level kitchen lifecycle,
multiple stations, order changes after dispatch, fulfillment, and
inventory consumption policy.

------------------------------------------------------------------------

## PHASE 16 --- BUSINESS DOMAIN: RETAIL

### Objective

Implement retail-specific workflows.

### Candidate scope

-   Barcode/scanning.
-   Retail checkout.
-   Returns and exchanges.
-   Serial/lot/expiry tracking if required.
-   Retail inventory policy.
-   Retail-specific pricing/promotion behavior.

### Exit criteria

Tests cover checkout, return/exchange, inventory reversal, barcode
uniqueness/scope, and financial reconciliation.

------------------------------------------------------------------------

## PHASE 17 --- BUSINESS DOMAIN: SERVICE

### Objective

Implement service scheduling and fulfillment without forcing service
workflows into F&B or retail models.

### Candidate scope

-   Appointment.
-   Availability.
-   Scheduling.
-   Staff/service assignment.
-   Reschedule/cancel.
-   Service completion.
-   Payment policy.

### Exit criteria

Tests cover booking conflicts, availability changes, cancellation,
rescheduling, and fulfillment state.

------------------------------------------------------------------------

## PHASE 18 --- AUDIT, EVENTS & OBSERVABILITY

### Objective

Make critical operations traceable and operational failures diagnosable.

### Scope

-   Immutable audit history.
-   Actor/scope attribution.
-   Correlation IDs.
-   Domain event contracts.
-   Reliable event publication where required.
-   Logging, metrics, health checks.
-   Sensitive data filtering.

### Exit criteria

Critical money, stock, identity, permission, and operational changes can
be traced end-to-end. Event retry/duplicate behavior is tested where
asynchronous processing exists.

------------------------------------------------------------------------

## PHASE 19 --- API CONTRACT STABILIZATION

### Objective

Publish stable backend contracts for frontend and external consumers.

### Scope

-   DTO boundaries.
-   Validation.
-   Error schema.
-   Authentication and scope semantics.
-   OpenAPI.
-   Versioning/compatibility.
-   Idempotency contract.
-   Deprecation process.

### Exit criteria

Contract tests pass and frontend consumers are mapped for all changed
endpoints.

------------------------------------------------------------------------

## PHASE 20 --- ARCHITECTURE & PACKAGE MIGRATION COMPLETION

### Objective

Move the implementation toward the approved target package hierarchy.

### Scope

-   File-by-file migration map.
-   Module boundaries.
-   Dependency enforcement.
-   Legacy package deprecation.
-   Architecture tests.
-   Persistence/security adapter placement.

### Rules

Package migration should not conceal behavior changes. Migrate one
bounded module at a time unless an approved dependency requires
coordinated movement.

### Exit criteria

No forbidden core-to-business dependency, no unexplained cycles, and all
moved modules pass tests/build/runtime checks.

------------------------------------------------------------------------

## PHASE 21 --- TEST, SECURITY & PRODUCTION HARDENING

### Objective

Verify cross-domain behavior and operational readiness.

### Scope

-   Tenant isolation.
-   Authentication and authorization.
-   Capability enforcement.
-   Financial integrity.
-   Inventory consistency.
-   Concurrency and idempotency.
-   Data migration.
-   Performance and resilience.
-   Logging, metrics, backup, recovery, and deployment readiness.

### Exit criteria

All release-critical risks are closed or explicitly accepted by the
owner with mitigation.

------------------------------------------------------------------------

## PHASE 22 --- FRONTEND INTEGRATION & PRODUCT WORKFLOW COMPLETION

### Objective

Integrate frontend domain by domain against stable backend contracts.

### Scope

-   API client and typed contracts.
-   Authentication/session.
-   Effective capabilities and permissions.
-   Order/POS workflows.
-   Payment/refund.
-   Shift/cash.
-   Inventory.
-   F&B KDS.
-   Retail workflows.
-   Service workflows.
-   Error/loading/empty states.
-   Responsive and accessibility behavior.

### Rules

-   Frontend does not become the business/security authority.
-   Mock data may remain as design scaffolding but must not be mistaken
    for production integration.
-   No big-bang frontend rewrite.
-   Each vertical is integrated against approved contracts.

### Exit criteria

Critical end-to-end workflows pass with real backend data and
authorization enforcement.

------------------------------------------------------------------------

## 4. Historical roadmap reconciliation

The previous Phase 0--18 plan is not discarded. The following is the
proposed mapping, subject to detailed repository audit:

  ------------------------------------------------------------------------
  Historical phase        Proposed destination    Treatment
  ----------------------- ----------------------- ------------------------
  Old 0 --- Domain &      New 0--1                Expand into feasibility
  Contract Freeze                                 audit and inventory

  Old 1 --- Tenant /      New 2                   Retain and strengthen
  Store Foundation                                

  Old 2 ---               New 3                   Retain and clarify
  Authentication /                                identity/session
  Account Provisioning                            separation

  Old 3 --- RBAC +        New 4                   Retain; add
  Capability Engine                               platform/configuration
                                                  relationship

  Old 4 --- Store         New 6                   Retain; ownership must
  Session + Business Date                         be resolved

  Old 5 --- Terminal /    New 7                   Retain; clarify backend
  POS Session / Idle Lock                         enforcement

  Old 6 --- Employee      New 8                   Retain; explicitly
  Shift + Cash Session                            separate domains

  Old 7 --- Order Engine  New 10                  Retain; separate
                                                  lifecycle dimensions

  Old 8 --- Order         New 10, 14              Split between order and
  Update + Inventory                              inventory
  Atomicity                                       

  Old 9 --- Payment +     New 11--12              Split pricing and
  Pricing + Discount                              payment

  Old 10 --- Refund /     New 13                  Retain; separate
  Void / Expense                                  correction concepts

  Old 11 --- Table /      New 15                  Move to F&B vertical
  Reservation                                     unless evidence shows
                                                  shared use

  Old 12 --- Kitchen /    New 15                  Move to F&B vertical;
  KDS / Fulfillment                               fulfillment contract
                                                  remains separately
                                                  designed

  Old 13 --- Inventory /  New 14--16              Split shared inventory,
  Recipe / Procurement                            F&B recipe, and
                                                  procurement decision

  Old 14 --- Audit /      New 18                  Retain and strengthen
  Domain Events                                   

  Old 15 --- API Contract New 19                  Retain and make
  Freeze                                          compatibility explicit

  Old 16 --- Architecture New 0, 20, cross-phase  Convert to continuous
  Decomposition                                   design plus final
                                                  migration gate

  Old 17 --- Test &       New 21                  Retain and expand
  Hardening                                       

  Old 18 --- Frontend     New 22                  Retain and integrate
  Integration                                     vertical by vertical
  ------------------------------------------------------------------------

### Historical rules preserved

-   No big-bang refactor.
-   Decompose by responsibility, not line count.
-   Preserve transaction semantics.
-   Backend is source of truth.
-   Frontend is not a security boundary.
-   Tenant isolation is server-side.
-   Role ≠ Capability ≠ Permission.
-   Store Session ≠ Employee Shift.
-   Employee Shift ≠ Cash Session.
-   Operating Hours ≠ actual Store Session.
-   Business Date ≠ Calendar Date.
-   Idle Lock ≠ Logout.
-   No hardcoded security fallback.
-   No silent financial mutation.
-   No automatic destructive cleanup without policy.
-   Every phase requires evidence and a checkpoint.

## 5. Phase checkpoint template

Every phase must report:

1.  Objective and scope.
2.  Current architecture findings.
3.  Roadmap alignment.
4.  Evidence and coverage limitations.
5.  Dependency map.
6.  Current behavior and contract.
7.  Conflicts and risks.
8.  Proposed design.
9.  Files/modules affected.
10. Database/API/frontend implications.
11. Migration and rollback plan.
12. Test plan.
13. Verification results.
14. Remaining risks.
15. READY or BLOCKED recommendation.
16. Owner approval status.

## 6. Stop conditions

Stop and report when: - Dependency conflict remains unresolved. -
Tenant/store scope is ambiguous. - Transaction semantics are unknown. -
Database authority is unclear. - Security depends on client-controlled
values. - Lifecycle transitions are not defined. - Migration could lose
or corrupt data. - API consumers are unknown. - Required verification
cannot be performed. - Proposed change contradicts an approved
architecture decision.

Do not invent a workaround. Record the blocker and wait for a decision.

## 7. Roadmap status

Current status (owner approval recorded 2026-11-04; ADR-0009 ACCEPTED):

``` text
ROADMAP STATUS: APPROVED — PRIMARY IMPLEMENTATION ROADMAP (v1.2)
PHASE ORDER: OWNER-APPROVED BASELINE SEQUENCE
TARGET ARCHITECTURE: GOVERNED BY THE APPROVED ROADMAP, ACCEPTED DECISIONS, AND PHASE-SPECIFIC OWNER CHECKPOINTS
PHASE COMPLETION: NONE CLAIMED BY THIS ROADMAP APPROVAL
IMPLEMENTATION: PHASE-GATED; NO BLANKET AUTHORIZATION OR WAIVER OF OPEN DECISIONS
```

Roadmap approval establishes the active implementation sequence; it does
not approve every architecture document, accept unrelated proposed ADRs,
close unrelated OADs, or mark any phase complete. Phase 0 must still
produce its required evidence and satisfy its exit criteria. Each phase
must pass its applicable decision gates and owner checkpoint before
advancing. Any later amendment or phase reordering requires a documented
owner-approved decision.


## V9 DATABASE BASELINE — CROSS-PHASE IMPLEMENTATION CONSTRAINTS

The project owner confirmed `db/v9/ziropos_v9_schema.sql` as the
current V9 schema artifact used by the project. It is a MySQL 8.4
fresh-database script for an empty database; it is not an upgrade
migration. The following constraints must be carried through the
roadmap until an approved migration changes them:

1. **Phase 0–1:** inventory all 24 V9 tables, their owning domains,
   foreign keys, unique keys, checks, indexes, and current application
   mappings. Record mismatches as evidence; do not assume entity classes
   are aligned just because the SQL exists.
2. **Phase 2:** prove tenant/store isolation at both application query
   boundaries and database relationship boundaries. Composite foreign
   keys protect selected same-store relationships, but global identity
   tables and nullable-scope session/token tables require their own
   explicit policies.
3. **Phase 3:** preserve the global `tbl_users` identity and
   `tbl_store_memberships` access model unless a separately approved
   identity migration replaces it. Keep store roles distinct from
   platform memberships/permissions.
4. **Order/payment phases:** V9 currently stores payment status and
   method on `tbl_orders`; it has no dedicated payment table. A separate
   payment ledger/attempt/allocation model is a target redesign and must
   include backfill, dual-read/write or staged cutover where needed,
   reconciliation, and recovery.
5. **Order/F&B phases:** `tbl_order_items` currently holds item and
   commercial snapshots plus kitchen/void fields. Any separation of
   order, production, and fulfillment state must preserve historical
   snapshots and define an explicit transition/migration plan.
6. **Inventory/F&B phases:** V9 recipes refer to ingredient stock items
   through `ingredient_item_id` in `tbl_items`. Do not introduce or
   assume a separate ingredient table without an approved model and
   migration.
7. **All database phases:** preserve DECIMAL precision, timestamp
   units, business-date semantics, key scopes, and table-specific soft
   delete behavior unless a decision explicitly changes them.
8. **Before rollout:** compare live `information_schema` / `SHOW CREATE
   TABLE` output with the V9 artifact, identify every deployed version,
   and test an actual upgrade path. The V9 empty-database script alone
   is not proof of upgrade safety.

These constraints are schema-derived observations, not assertions that
the current backend implements every capability represented by the
schema.
