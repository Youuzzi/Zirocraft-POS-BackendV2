# ZiroPOS --- Master Architecture & Refactoring Plan

**Document ID:** ZP-ARCH-000\
**Status:** PROPOSED --- Pending repository feasibility audit and owner
approval\
**Version:** 1.0-draft\
**Scope:** Backend architecture, platform foundation, business domains,
frontend integration, database evolution, and engineering governance.

------------------------------------------------------------------------

## 1. Purpose

This document establishes the long-term architectural direction and the
controlled process for evolving ZiroPOS from its legacy POS
implementation into a professional, configurable, multi-tenant,
multi-business SaaS platform.

It is the entry point for the architecture documentation set. Detailed
rules are maintained in the companion documents listed in Section 3.

This plan is a target and governance document. It does **not** assert
that every target module, domain, entity, API, or capability already
exists in the repository.

## 2. Product vision

ZiroPOS aims to provide a shared SaaS foundation for businesses such as:

-   Food and beverage businesses, including cafés and restaurants.
-   Retail businesses.
-   Service businesses.
-   Small businesses through larger multi-branch operations.

The platform should support different business workflows without forcing
every business type into one universal workflow or creating a completely
separate application for every vertical.

The intended product model is:

``` text
Platform
  └── Tenant
       ├── Business Profile / Business Type
       ├── Plan / Entitlements
       └── Stores / Branches
            ├── Store Configuration
            ├── Enabled Capabilities
            ├── User Assignments
            └── Business Operations
```

The exact ownership and cardinality of these concepts must be confirmed
during domain design. The diagram is a conceptual target, not a verified
current database model.

## 2A. Confirmed database baseline (2026-11-02)

The owner-confirmed database baseline is `db/v9/ziropos_v9_schema.sql`
in the backend repository. The inspected file identifies MySQL 8.4,
creates/uses `ziropos_v9`, and explicitly targets a new, empty database
with no `DROP` statements. Treat it as the current V9 schema artifact
and fresh-install baseline, not as an upgrade migration.

The script contains 24 tables. Its main structural conventions include
global user identity with store membership, store-scoped operational
data, composite foreign keys for important same-store relationships,
`DECIMAL(19,4)` monetary/quantity fields, BIGINT epoch-millisecond
timestamps, separate `business_date`, and `deleted_at` soft-delete
columns where defined. The exact table inventory and exceptions are
recorded in `05_DATABASE_AND_MIGRATION_STRATEGY.md`.

**Evidence boundary:** the owner confirmed use of this file and the
repository artifact was inspected. A live `SHOW CREATE TABLE` /
`information_schema` comparison, deployed-version inventory, and safe
upgrade path have not yet been independently verified.

## 3. Documentation hierarchy and authority

The architecture documentation set is:

  -----------------------------------------------------------------------------------
  Document                                        Purpose
  ----------------------------------------------- -----------------------------------
  `00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md`        Overall direction, scope,
                                                  governance, and document authority

  `01_ARCHITECTURE_CONSTITUTION.md`               Non-negotiable architecture and
                                                  security principles

  `02_TARGET_PACKAGE_STRUCTURE.md`                Target package hierarchy and
                                                  package responsibilities

  `03_DOMAIN_CATALOG_AND_BOUNDARIES.md`           Domain ownership, concepts, and
                                                  lifecycle boundaries

  `04_DEPENDENCY_AND_INTEGRATION_RULES.md`        Allowed dependencies and module
                                                  interaction

  `05_DATABASE_AND_MIGRATION_STRATEGY.md`         Schema authority, data integrity,
                                                  migration and rollback strategy

  `06_API_CONTRACT_STRATEGY.md`                   API design, versioning, errors,
                                                  compatibility, and frontend
                                                  contracts

  `07_FINAL_BACKEND_REFACTOR_ROADMAP.md`          Phase-by-phase backend execution
                                                  plan

  `08_FRONTEND_ARCHITECTURE_AND_INTEGRATION.md`   Frontend module design and backend
                                                  integration

  `09_VERIFICATION_AND_QUALITY_MATRIX.md`         Required evidence, test levels, and
                                                  release gates

  `decisions/ARCHITECTURE_DECISION_LOG.md`        Accepted architecture decisions and
                                                  their rationale

  `decisions/OPEN_ARCHITECTURE_DECISIONS.md`      Unresolved questions requiring
                                                  explicit approval
  -----------------------------------------------------------------------------------

### Authority rules

1.  This master plan governs the purpose and relationship of the
    documentation set.
2.  The Architecture Constitution governs cross-cutting principles.
3.  The Target Package Structure governs intended package organization
    after feasibility and migration approval.
4.  The Domain Catalog and Dependency Rules govern ownership and module
    boundaries.
5.  The Database and API documents govern their respective
    contract-evolution strategies.
6.  The Refactor Roadmap governs implementation sequence only after
    approval.
7.  The repository is the authority for current implementation, current
    dependencies, and observed behavior.
8.  The project owner has confirmed `db/v9/ziropos_v9_schema.sql` as the
    database schema artifact currently used as the ZiroPOS project
    baseline. It is the reference for V9 schema structure and fresh
    database creation. This confirmation does not prove that every
    deployed database matches the file or that the script upgrades an
    existing database safely. Deployment parity and upgrade history
    remain separate verification obligations.
9.  No AI agent or contributor may silently resolve a conflict between
    documents and repository evidence.

If two documents conflict, stop the affected work, record the conflict,
and request an explicit decision. Do not choose whichever instruction is
more convenient.

## 4. Architectural direction

The target direction is:

**Modular Monolith + Shared Core + Specialized Business Domains +
Configurable Platform Layer.**

This is the intended starting architecture. Microservices are not a
default target. A future move to distributed services requires evidence
of operational, scaling, team, or isolation needs and a separate
architecture decision.

### 4.1 Top-level modules

``` text
com.zirocraft.ziropos
├── bootstrap/
├── core/
├── business/
├── platform/
└── infrastructure/
```

The complete proposed hierarchy and responsibilities are defined in
`02_TARGET_PACKAGE_STRUCTURE.md`.

### 4.2 Core principles

-   Shared core owns concepts that are genuinely common across supported
    business types.
-   Specialized business modules own workflows and policies unique to
    their vertical.
-   Platform modules own tenant-level product configuration,
    capabilities, plans, and entitlements.
-   Infrastructure provides technical adapters and runtime integration.
-   Backend services remain authoritative for security, business state,
    financial values, inventory state, and audit records.
-   Frontend remains a user experience and client application, not a
    security or financial authority.

## 5. Scope

### In scope

-   Backend modularization and domain boundaries.
-   Tenant/store isolation.
-   Identity, account lifecycle, authentication, and authorization.
-   Role, permission, capability, and user assignment separation.
-   Store operations, business date, terminal/POS session, employee
    shift, and cash session.
-   Catalog, order, pricing, payment, refund, inventory, and audit.
-   F&B, Retail, and Service business-specific domains.
-   Platform capability, business profile, subscription/plan, and
    configuration foundations.
-   Database evolution and data migration.
-   API contract governance.
-   Frontend integration and state ownership.
-   Testing, security hardening, observability, and operational
    readiness.

### Out of scope for the initial foundation

Unless separately approved, the following are not prerequisites for
stabilizing the core:

-   Microservices decomposition.
-   A complete self-service subscription billing platform.
-   A fully dynamic visual page builder.
-   Every possible business vertical.
-   A universal workflow engine for arbitrary customer-defined
    processes.
-   Premature distributed event infrastructure.
-   Empty placeholder classes for every conceptual future feature.

## 6. Architecture development strategy

The project must proceed in this order:

``` text
Repository Feasibility Audit
        ↓
Current Architecture & Dependency Inventory
        ↓
Domain Classification
        ↓
Target Architecture Design
        ↓
Open Decision Resolution
        ↓
Roadmap Reconciliation and Approval
        ↓
Migration Design
        ↓
Controlled Package / Domain Migration
        ↓
Domain-by-Domain Implementation
        ↓
Verification and Hardening
        ↓
Frontend Integration
        ↓
Release Readiness
```

No package relocation, schema rewrite, or broad implementation should
begin merely because the target diagram has been written.

## 7. Classification vocabulary

Every existing component and important architectural claim must use a
clear classification.

### Component disposition

-   **KEEP:** Retain in its current location/design for now.
-   **REFACTOR:** Improve internals while preserving the responsibility
    or contract.
-   **RELOCATE:** Move to a new package after dependency and migration
    analysis.
-   **REDESIGN:** Change the domain model or behavior while preserving
    relevant business requirements.
-   **REBUILD:** Replace an implementation because it cannot safely meet
    the target.
-   **DEPRECATE:** Keep temporarily while preventing new dependencies
    and planning removal.
-   **REMOVE:** Delete only after usage, data, and compatibility checks.
-   **MISSING:** Required concept or capability is not found in the
    inspected implementation.
-   **UNVERIFIED:** Available evidence is insufficient to classify
    confidently.

### Evidence status

-   **VERIFIED:** Directly supported by reproducible test/runtime
    evidence or precise source evidence appropriate to the claim.
-   **PARTIALLY VERIFIED:** Evidence supports only part of the claim or
    only a limited path.
-   **UNVERIFIED:** Evidence is insufficient.
-   **INFERRED:** Reasoned from structure or indirect evidence, not
    demonstrated behavior.
-   **PROPOSED:** A future design recommendation, not an existing
    implementation fact.

Do not use these labels interchangeably.

## 8. Engineering execution protocol

Every phase follows:

``` text
AUDIT
  → DEPENDENCY MAP
  → CURRENT BEHAVIOR / CONTRACT
  → CONFLICT ANALYSIS
  → DESIGN
  → DESIGN CHECKPOINT APPROVAL
  → IMPLEMENT
  → TEST / TYPE CHECK
  → BUILD
  → VERIFY
  → CHECKPOINT
```

A green build proves only that the build succeeded under the tested
conditions. It does not prove tenant isolation, authorization
correctness, accounting correctness, transaction integrity, or business
workflow correctness.

## 9. Change governance

Any change to an approved architecture rule, phase order, database
authority, domain boundary, or public API contract must include:

1.  The current approved decision.
2.  The evidence or new requirement motivating change.
3.  Alternatives considered.
4.  Security, data, transaction, API, and frontend impact.
5.  Migration and rollback impact.
6.  Tests required.
7.  Explicit owner approval.
8.  An entry in the Architecture Decision Log.

An AI agent may recommend a change but may not approve it on behalf of
the project owner.

## 10. Definition of architecture readiness

The architecture is ready for implementation only when:

-   Current repository inventory has documented coverage and
    limitations.
-   Target modules and domain responsibilities are defined.
-   Allowed and forbidden dependencies are explicit.
-   Critical transaction boundaries are mapped.
-   Tenant and store security boundaries are mapped.
-   Database authority and migration strategy are verified.
-   API compatibility strategy is defined.
-   Open decisions blocking the next phase are resolved.
-   The revised roadmap has explicit approval.

## 11. Definition of project success

ZiroPOS is not considered architecturally successful merely because it
has the desired folder structure.

Success requires demonstrable properties:

-   Cross-tenant and cross-store access is rejected.
-   Authorization is enforced server-side.
-   Capabilities and permissions are evaluated independently.
-   Financial and inventory changes are traceable.
-   Payment, refund, order, fulfillment, shift, and cash lifecycles are
    not conflated.
-   Business-specific workflows do not contaminate shared core.
-   Database changes preserve integrity and historical data.
-   API contracts are explicit and compatible with the frontend.
-   Critical workflows pass repeatable tests, including failure and
    concurrency scenarios.
-   The system can add a business vertical without destabilizing
    existing verticals.

## 12. Immediate next action

Perform a read-only feasibility audit and reconcile the existing Phase
0--18 roadmap against this target. Do not mutate source code, database
schema, API contracts, or package paths during that activity.

The owner must review and approve the final architecture documents
before they become the new primary implementation authority.
