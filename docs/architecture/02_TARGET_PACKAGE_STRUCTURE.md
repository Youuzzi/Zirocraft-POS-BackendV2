# ZiroPOS — Target Backend Package Structure

**Document ID:** ZP-ARCH-002  
**Version:** 1.4 (namespace alignment with 2026-11-30 owner direction)  
**Status:** PROPOSED — Package blueprint pending full owner approval  
**Target root package:** `com.zirocraft.pos` (current owner-directed namespace)  
**Architecture style:** Modular Monolith  
**Applies to:** Backend source organization and module placement

**Related documents:**
- `00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md` — approved product direction and high-level architecture.
- `01_ARCHITECTURE_CONSTITUTION.md` — approved architecture principles and constraints.
- `03_DOMAIN_CATALOG_AND_BOUNDARIES.md` — candidate domain ownership and boundaries.
- `04_DEPENDENCY_AND_INTEGRATION_RULES.md` — allowed dependencies and module communication.
- `05_DATABASE_AND_MIGRATION_STRATEGY.md` — persistence and schema migration constraints.
- `07_FINAL_BACKEND_REFACTOR_ROADMAP.md` — approved implementation sequence and phase controls.
- `09_VERIFICATION_AND_QUALITY_MATRIX.md` — verification expectations.

---

## 1. Purpose and authority

This document defines the **target physical package organization** of the ZiroPOS backend. It translates the approved Modular Monolith direction into a package-level blueprint.

It defines:
- The five top-level package groups and their responsibilities.
- The intended placement of shared Core, business-vertical, SaaS Platform, and technical Infrastructure code.
- A reusable internal module shape.
- Package ownership and placement rules.
- Constraints that must be satisfied before package migration.

This document does **not**:
- Claim that the target structure already exists in the repository.
- Define every domain's complete data model, state machine, or business policy.
- Replace the domain ownership catalog in Document 03.
- Replace the dependency and integration rules in Document 04.
- Authorize database schema changes, business behavior changes, or broad package relocation by itself.

The hierarchy is a target blueprint, not a command to create every directory or placeholder class immediately. A package is introduced when a real responsibility has an identified owner and implementation need.

## 2. Target root and top-level hierarchy

The owner-approved target root package is:

```text
com.zirocraft.pos
│
├── bootstrap/
│   ├── application/
│   ├── modules/
│   └── validation/
│
├── core/
│   ├── tenant/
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
│   │
│   ├── fnb/
│   │   ├── table/
│   │   ├── reservation/
│   │   ├── kitchen/
│   │   ├── fulfillment/
│   │   └── recipe/
│   │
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
    │
    ├── security/
    │   ├── token/
    │   ├── credential/
    │   └── web/
    │
    ├── messaging/
    │   ├── publisher/
    │   └── consumer/
    │
    ├── web/
    │   ├── exception/
    │   ├── filter/
    │   └── documentation/
    │
    ├── monitoring/
    │   ├── logging/
    │   ├── metrics/
    │   └── health/
    │
    └── integration/
        ├── email/
        ├── payment/
        └── external/
```

The five top-level groups have distinct responsibilities:

| Package group | Responsibility |
|---|---|
| `bootstrap` | Application entry point, module composition, wiring, and startup checks |
| `core` | Shared business capabilities and domain concepts with genuinely common semantics |
| `business` | Workflows and policies specific to Retail, F&B, and Service verticals |
| `platform` | SaaS product configuration, business profile, capabilities, and subscription/entitlement |
| `infrastructure` | Technical adapters and framework integrations for persistence, security, messaging, web, monitoring, and external systems |

The groups are logical boundaries within **one deployable backend application**. They do not imply separate services, independent deployments, or a microservices architecture.

## 3. Internal module organization

A module may use the following internal structure when its complexity and responsibilities justify it:

```text
<module>/
├── api/
│   ├── controller/
│   ├── request/
│   └── response/
│
├── application/
│   ├── command/
│   ├── query/
│   ├── usecase/
│   └── port/
│       └── outbound/
│
├── domain/
│   ├── model/
│   ├── policy/
│   ├── service/
│   └── event/
│
└── contract/
    ├── inbound/
    └── outbound/
```

Not every module needs every subpackage. Small modules may use a simpler structure. Do not create empty directories or placeholder classes merely to achieve visual symmetry.

### 3.1 Package responsibilities

- **`api`:** inbound transport boundary, such as HTTP controllers and request/response DTOs. It translates transport input into application commands or queries; it must not own domain rules.
- **`application`:** use-case orchestration, command/query handling, authorization coordination, and transaction coordination.
- **`domain`:** business models, invariants, policies, domain services, and domain events. It must not depend on web, ORM, or external provider frameworks.
- **`application/port/outbound`:** interfaces needed by a module's use cases for persistence or external technical operations. Infrastructure provides their implementations.
- **`contract`:** intentional stable interfaces or messages exposed for communication across module boundaries. Contracts express business intent and must not expose persistence entities.
- **Infrastructure adapters:** live in the top-level `infrastructure` group, not as a second business-logic layer inside every domain module.

A repository port may be owned by the application/domain module while its JPA implementation resides in `infrastructure/persistence/adapter`. The owning module must define the required behavior; the adapter must implement it without taking ownership of domain policy.

### 3.2 Layering principles

The intended direction within a module is:

```text
api → application → domain
          ↑
          └── uses module-owned ports/contracts

infrastructure adapters → implement outbound ports
bootstrap → composes and wires modules/adapters
```

This is a conceptual placement rule. Exact allowed and forbidden dependencies, including cross-module access, are governed by Document 04.

## 4. Top-level package responsibilities

### 4.1 `bootstrap` — composition root

Owns:
- The Spring Boot application entry point and startup lifecycle.
- Module configuration and composition.
- Wiring of module implementations and infrastructure adapters.
- Startup validation of required application configuration and module availability.

Placement rules:
- `application`: application entry point and bootstrap-level startup configuration.
- `modules`: explicit module registration/composition where needed.
- `validation`: startup/configuration validation only.

Request validation belongs at the relevant API boundary and domain invariants belong in the domain. Bootstrap must not become a general-purpose validation package or contain business use cases.

### 4.2 `core` — shared business capabilities

Core contains domain concepts that are genuinely shared across more than one business vertical and have compatible semantics.

| Module | Intended responsibility |
|---|---|
| `tenant` | Tenant identity, lifecycle, ownership, and tenant scope |
| `store` | Store/branch identity, store lifecycle metadata, and store membership context |
| `identity` | User identity, account lifecycle, invitations, and credential lifecycle concepts |
| `authorization` | Roles, permissions, scoped assignments, and effective authorization concepts |
| `catalog` | Shared item/product catalog concepts and contracts |
| `order` | Shared order identity, common order primitives, and order invariants |
| `payment` | Shared payment records, allocations, payment lifecycle, and refund relationship concepts |
| `inventory` | Shared stock movement, stock ledger, reservation primitives, and inventory integrity |
| `cash` | Shared cash movement and reconciliation primitives |
| `audit` | Audit records, actor attribution, and historical traceability |

A module's presence in this target catalog does not prove that the corresponding domain is fully implemented or that every vertical must use it.

Core placement test:
1. More than one vertical needs the concept.
2. The concept has materially equivalent meaning and invariants across those verticals.
3. A shared owner and stable contract can be identified.
4. Sharing does not force vertical-specific policy into Core.

If those conditions are not met, keep the concept in its owning vertical until evidence justifies extraction. Similar names do not prove shared domain semantics.

### 4.3 `business` — vertical-specific workflows

Business modules own policies and workflows that exist because a business vertical operates differently.

- **`retail`:** retail checkout, barcode/scanning workflow, returns/exchanges, and retail-specific inventory policy.
- **`fnb`:** tables/zones, reservations, kitchen stations, kitchen ticket/preparation workflow, recipes/BOM, and food-specific fulfillment.
- **`service`:** appointments, availability/scheduling, staff or service assignment, and service delivery/fulfillment.

Vertical modules may use approved Core and Platform contracts. Core must not import or depend on a vertical module.

A vertical may contain a subdomain with a name also present in Core—for example, `business/retail/inventory` and `core/inventory`. This is intentional only when the responsibilities differ:
- Core owns shared stock records, movements, and integrity primitives.
- Retail owns retail-specific stock triggers and checkout/return policy.
- F&B owns recipe/ingredient consumption and food-production policy.

Do not duplicate the same business invariant in multiple modules. The owning domain and contract must be explicit.

### 4.4 `platform` — SaaS product capabilities

| Module | Intended responsibility |
|---|---|
| `businessprofile` | Declared business type/profile and product setup metadata |
| `capability` | Capability catalog and tenant/store capability enablement/evaluation |
| `subscription` | Plan/package definitions, subscription lifecycle, and entitlement sources |
| `configuration` | Validated tenant/store configuration, inheritance, and precedence |

A plan or entitlement determines product availability; it does not grant a user permission. Platform configuration must not become an untyped key/value dumping ground for critical business policy.

Platform modules do not replace Tenant, Store, Identity, Authorization, or vertical domain ownership.

### 4.5 `infrastructure` — technical implementations and adapters

| Package | Intended responsibility |
|---|---|
| `persistence` | ORM/database configuration, migration integration, and persistence adapters |
| `security` | Framework-level security integration, token handling, credential hashing/verification adapters, and web security integration |
| `messaging` | Technical event/message publishers and consumers |
| `web` | HTTP filters, exception translation, and API documentation integration |
| `monitoring` | Structured logging, metrics, health indicators, and telemetry integration |
| `integration` | Adapters for email, payment providers, and other external systems |

The distinction between similarly named packages is important:
- `core/payment` owns internal payment domain behavior and payment records.
- `infrastructure/integration/payment` connects that domain to an external payment provider.
- `core/identity` owns identity/account lifecycle concepts.
- `infrastructure/security/token` and `credential` implement technical token and credential mechanisms.

Infrastructure implements technical contracts. It must not become the owner of business policy or be used as a shortcut for cross-module access.

## 5. Concepts requiring domain placement confirmation

The following concepts must not be assigned merely because a package name appears convenient. Their high-level domain ownership may already be recorded in Document 03; this section distinguishes that domain ownership from the still-proposed physical package placement, detailed lifecycle, and implementation contracts:

- Store Operating Hours and actual Store Session.
- Terminal and POS Session.
- Employee Shift and Cash Session.
- Business Date policy — Core / Business Calendar ownership is approved at the high-level domain boundary in Document 03; detailed package placement and technical contracts remain proposed.
- Pricing — Core / Pricing ownership is approved at the high-level domain boundary in Document 03; tax, discount, service-charge, rounding, jurisdictional, and vertical-specific policies remain subject to detailed design.
- Reservation and availability semantics shared across verticals, if any.
- Procurement — Core / Procurement ownership is approved at the high-level domain boundary in Document 03; shared lifecycle contracts, vertical workflows, and accounts-payable boundaries remain subject to detailed design.
- Notification preferences and delivery policy.
- File/media ownership and storage.
- Reporting and analytics.
- Data export and import.
- Integration/webhook lifecycle.

A concept may ultimately belong to Core, a vertical, Platform, or Infrastructure depending on its domain ownership. Infrastructure is appropriate for technical delivery/storage adapters, not for owning the business meaning of the data.

## 6. Package naming and organization rules

1. Use lowercase Java package names.
2. Organize first by domain/module ownership, not by universal technical-layer roots such as `controller`, `entity`, `repository`, or `service`.
3. Do not create a universal `common`, `shared`, or `utils` dumping ground.
4. Place a helper beside its owner unless it is a genuinely shared, narrowly scoped technical component.
5. Do not duplicate domain models to avoid defining module contracts.
6. Do not expose JPA entities or persistence-specific types as cross-module APIs.
7. Do not allow circular module dependencies.
8. Keep module boundaries testable and enforceable.
9. Use explicit contracts for cross-module communication.
10. Do not create a package before its responsibility and owner are understood.
11. Do not create separate deployable applications merely because the package tree has separate top-level groups.
12. Do not treat package names as proof of domain ownership; ownership must match the approved domain catalog and dependency rules.

## 7. Current repository versus target structure

The owner-approved target root package in this document is `com.zirocraft.pos`. The current repository package remains `com.zirocraft.billingsoftware` until a separately planned and authorized migration. The repository tree inspected on 2026-11-05 still uses `com.zirocraft.billingsoftware` under `src/main/java`, with broad technical packages such as `controller`, `entity`, `repository`, `service`, `config`, and `filter`.

Therefore:
- The hierarchy in Section 2 is a **proposed target**, not a description of current code.
- The current package root and source layout must be included in the eventual file-by-file mapping.
- Changing the Java root package is a controlled migration with implications for component scanning, entity scanning, configuration, tests, serialization/reflection, and build/runtime wiring.
- No package move, root-package rename, or code change is authorized merely by approving this design document.

## 8. Migration constraints

Package migration is a separately planned implementation activity and must follow the approved roadmap and applicable phase gates.

Before moving a bounded module:
1. Inventory current source, test, resource, and configuration references.
2. Map each file to an approved target owner and package.
3. Identify component/entity scanning, reflection, serialization, dependency injection, and test references affected by the move.
4. Review dependency cycles, module contracts, transaction boundaries, and API behavior.
5. Confirm that the move does not silently change business behavior or public API contracts.
6. Prepare a file-by-file migration plan with rollback/recovery considerations.
7. Move one bounded scope at a time.
8. Run focused tests, the required broader test suite, and build checks.
9. Verify runtime wiring and externally observable API compatibility.
10. Record completed moves, exceptions, and remaining legacy paths.

Do not combine broad package relocation with unrelated business behavior changes unless the approved roadmap phase explicitly requires and authorizes that scope.

Package migration does not authorize physical database changes. Schema ownership, V9 compatibility, migrations, and data preservation are governed by Document 05.

## 9. Acceptance criteria for this package blueprint

This package blueprint is ready to be used as an implementation reference when:
- The five top-level package responsibilities are understood and accepted.
- Each proposed module has a clear owner and does not duplicate another module's invariant.
- The distinction between shared Core and vertical-specific Business behavior is maintained.
- Platform entitlement/configuration is kept distinct from user authorization and domain policy.
- Infrastructure adapters do not own business rules.
- Internal module layering is applied proportionally rather than mechanically.
- Dependency rules are consistent with Document 04.
- Domain ownership is reconciled with Document 03.
- Migration is treated as a separately authorized, evidence-backed activity.

---

## Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | Previous version | Initial target package hierarchy and package responsibility draft | Superseded by review draft |
| 1.1 | 2026-11-05 | Aligned the five-group hierarchy with the approved Modular Monolith direction; clarified module layering, ownership, current-versus-target state, infrastructure adapters, and migration constraints | Review draft |
| 1.2 | 2026-11-05 | Recorded owner approval of `com.zirocraft.pos` as the target Java root package; clarified that approval applies to this naming decision only, not the complete package blueprint or migration | Package-name decision approved; document remains proposed |
| 1.3 | 2026-11-05 | Clarified that high-level ownership for Business Calendar, Pricing, and Procurement is recorded in Document 03 while their physical package placement and detailed contracts remain subject to review; complete package blueprint remains PROPOSED | Historical draft |
| 1.4 | 2026-11-30 | Reconciled the Java root package to `com.zirocraft.pos` and delegated current implementation-facing package guidance to ZP-REBUILD-010 | Active proposal; current namespace direction recorded |

## Owner direction and document approval

**Current namespace direction (2026-11-30):** The project owner explicitly directed that all new POS implementation be built under `com.zirocraft.pos`. The earlier 2026-11-05 package-name decision for `com.zirocraft.ziropos` is superseded and must not be used for new code.

**Blueprint status:** PROPOSED. The five-group Modular Monolith blueprint remains an engineering proposal and must be reconciled with the current domain catalog and OAD register. The current implementation-facing package guidance is maintained in `docs/modular-monolith/01_MODULE_STRUCTURE_AND_BOUNDARIES.md` (ZP-REBUILD-010).

**Migration boundary:** New code is developed beside the legacy package. This document does not authorize deleting legacy runtime wiring before the new bootstrap, build, tests, configuration, and replacement capabilities are independently verified.

**Database/schema authorization:** Not granted by package structure documentation; governed separately by the database and migration strategy.
