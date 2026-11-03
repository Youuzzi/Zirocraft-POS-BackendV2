# ZiroPOS --- Target Package Structure

**Document ID:** ZP-ARCH-002\
**Status:** PROPOSED --- Validate against repository before package
migration\
**Root package:** `com.zirocraft.ziropos`

------------------------------------------------------------------------

## 1. Purpose

This document defines the intended physical organization of the backend
code. It describes package responsibilities and boundaries, not a
requirement to create every directory or class immediately.

The structure is a target blueprint. Existing packages must be mapped to
it before any move or rename.

## 2. Proposed complete hierarchy

``` text
com.zirocraft.ziropos
│
├── bootstrap/
│   ├── application/
│   ├── modules/
│   └── validation/
│
├── core/
│   ├── tenant/
│   │   ├── api/
│   │   ├── application/
│   │   ├── domain/
│   │   └── contract/
│   ├── store/
│   ├── identity/
│   ├── authorization/
│   ├── catalog/
│   ├── order/
│   ├── payment/
│   ├── inventory/
│   ├── cash/
│   └── audit/
│
├── business/
│   ├── retail/
│   │   ├── checkout/
│   │   ├── returns/
│   │   ├── barcode/
│   │   └── inventory/
│   ├── fnb/
│   │   ├── table/
│   │   ├── reservation/
│   │   ├── kitchen/
│   │   ├── fulfillment/
│   │   └── recipe/
│   └── service/
│       ├── appointment/
│       ├── scheduling/
│       └── fulfillment/
│
├── platform/
│   ├── businessprofile/
│   ├── capability/
│   ├── subscription/
│   └── configuration/
│
└── infrastructure/
    ├── persistence/
    │   ├── configuration/
    │   ├── migration/
    │   └── adapter/
    ├── security/
    │   ├── token/
    │   ├── credential/
    │   └── web/
    ├── messaging/
    │   ├── publisher/
    │   └── consumer/
    ├── web/
    │   ├── exception/
    │   ├── filter/
    │   └── documentation/
    ├── monitoring/
    │   ├── logging/
    │   ├── metrics/
    │   └── health/
    └── integration/
        ├── email/
        ├── payment/
        └── external/
```

This hierarchy is deliberately a planning view. Subpackages are created
only when their responsibilities exist and their dependencies are
understood.

## 3. Standard internal module pattern

A domain may use this internal shape where justified:

``` text
<module>/
├── api/
│   ├── controller/
│   ├── request/
│   └── response/
├── application/
│   ├── command/
│   ├── query/
│   └── service/
├── domain/
│   ├── model/
│   ├── policy/
│   ├── service/
│   └── event/
└── contract/
    ├── inbound/
    └── outbound/
```

Not every domain needs every directory. A small domain may have fewer
packages. Avoid creating empty folders and placeholder classes merely to
make all modules look symmetrical.

### Package responsibilities

-   `api`: transport boundary; HTTP-specific controllers and DTOs.
-   `application`: use-case orchestration, command/query handling,
    transaction coordination.
-   `domain`: business invariants, domain models, policies, and domain
    events.
-   `contract`: stable interfaces or messages used to communicate across
    module boundaries.
-   `infrastructure`: persistence, framework, network, and
    external-system adapters.

A repository interface may be owned by a domain/application module while
its JPA implementation resides in infrastructure. The exact choice must
be consistent and documented.

## 4. Top-level package responsibilities

### 4.1 `bootstrap`

Composition root and application startup: - Application entry point. -
Module wiring and configuration. - Startup validation. - Runtime
assembly.

It must not become a place for business logic.

### 4.2 `core`

Shared business concepts genuinely used across verticals.

  -----------------------------------------------------------------------
  Module                              Responsibility
  ----------------------------------- -----------------------------------
  `tenant`                            Tenant identity, lifecycle,
                                      ownership and tenant scope

  `store`                             Store/branch identity, store scope
                                      and store membership context

  `identity`                          User identity, account lifecycle,
                                      invitations and credential
                                      lifecycle contracts

  `authorization`                     Role, permission, user assignment
                                      and authorization evaluation

  `catalog`                           Shared item/product catalog
                                      concepts and catalog contracts

  `order`                             Shared order primitives and order
                                      lifecycle invariants

  `payment`                           Payment records, allocation,
                                      payment lifecycle and
                                      refund/payment contracts

  `inventory`                         Stock movement, stock ledger, stock
                                      reservation and shared inventory
                                      primitives

  `cash`                              Cash movement and reconciliation
                                      primitives

  `audit`                             Audit records, actor attribution
                                      and historical traceability
  -----------------------------------------------------------------------

A concept belongs in core only if it is meaningfully shared. Similar
names across verticals do not automatically mean the same domain model.

### 4.3 `business`

Vertical-specific workflows and policies.

-   `retail`: barcode flows, retail returns, retail checkout policies
    and retail-specific inventory operations.
-   `fnb`: tables, zones, reservations, kitchen stations, preparation,
    KDS, recipes/BOM and food fulfillment.
-   `service`: appointments, service scheduling, staff/service
    assignment and service fulfillment.

Business modules may use core contracts. Core must never import a
business module.

### 4.4 `platform`

Product-level configuration and entitlement: - `businessprofile`:
business type and business profile. - `capability`: available and
enabled product capabilities. - `subscription`: plan/package and
entitlement lifecycle. - `configuration`: tenant/store configuration,
validation, inheritance and precedence.

A plan/entitlement enables product availability; it does not replace
user authorization.

### 4.5 `infrastructure`

Technical implementations: - Persistence and database adapters. -
Security framework integration. - Messaging adapters. - HTTP
exception/filter/documentation infrastructure. - Monitoring and
observability. - External service integrations.

Infrastructure must implement contracts and technical mechanisms;
business policy remains with the owning domain.

## 5. Cross-cutting concepts that require explicit placement decisions

The following may not be forced into a package until ownership is
verified:

-   Store operating hours and Store Session.
-   Terminal and POS Session.
-   Employee Shift and Cash Session.
-   Business Date policy.
-   Pricing, tax, discount, service charge, and rounding.
-   Reservation and availability.
-   Procurement, supplier, purchase order, and receiving.
-   Notification preferences and delivery.
-   Files/media storage.
-   Reporting and analytics.
-   Data export and import.
-   Integration/webhook lifecycle.

Some may become additional core or platform modules; others may belong
to a vertical or infrastructure adapter. Record the decision before
implementation.

## 6. Package naming and code organization rules

1.  Use lowercase package names.
2.  Prefer domain ownership over technical-layer root packages such as
    `controller`, `entity`, or `service`.
3.  Avoid a universal `common` package.
4.  Avoid a universal `utils` package; place helpers beside their owner
    or in a narrowly defined technical module.
5.  Do not duplicate entities across modules to avoid defining
    contracts.
6.  Do not expose JPA entities as public cross-module APIs.
7.  Avoid circular dependencies.
8.  Keep module boundaries testable.
9.  Use explicit contracts for cross-module communication.
10. Do not create a package before its owner and responsibility are
    known.

## 7. Migration rule

Package migration is a separate controlled activity:

1.  Inventory current files and references.
2.  Map each file to a target owner.
3.  Identify public APIs, reflection, component scanning, entity
    scanning, serialization, and migration references affected by moves.
4.  Identify dependency cycles and transaction boundaries.
5.  Prepare a file-by-file move plan.
6.  Move one bounded module at a time.
7.  Run focused tests, full tests, and build.
8.  Verify runtime wiring and API compatibility.
9.  Record completion and remaining legacy paths.

Do not combine broad package relocation with unrelated business behavior
changes unless the approved phase explicitly requires it.


## 8. V9 database baseline compatibility

The target package structure must be introduced without assuming that
tables can be renamed or moved independently of the owner-confirmed
`db/v9/ziropos_v9_schema.sql` baseline. Persistence adapters/repositories
may be reorganized in code while the physical schema remains compatible.
Any table split, merge, rename, key change, or ownership transfer must
be a separately reviewed migration with data-preservation and rollback/
forward-recovery evidence. Package relocation alone is not permission
to alter the database.
