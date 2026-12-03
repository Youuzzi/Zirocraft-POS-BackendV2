# Modular Monolith — Module Structure and Package Boundaries

**Document ID:** ZP-REBUILD-010  
**Version:** 1.1  
**Status:** PROPOSED — engineering blueprint; module-level product decisions remain governed by the OAD register  
**Java root:** `com.zirocraft.pos`  
**Architecture:** one deployable Modular Monolith

## 1. Purpose

This document is the implementation-facing package blueprint for the new POS source tree. It supersedes illustrative folder sketches and aligns the older package blueprint with the explicitly selected Java namespace `com.zirocraft.pos`.

The example tree in chat showing only `core/tenant/domain/TenantId.java` and `core/store/domain/StoreId.java` was an illustration of legacy/new separation, not the final package structure.

A package is created when it represents a real responsibility with an owner and a useful verification boundary. Do not create empty folders, placeholder entities, or every possible layer mechanically.

## 2. Root layout

The target root is:

```text
src/main/java/com/zirocraft/
├── billingsoftware/                 # LEGACY; temporary during replacement
└── pos/                              # NEW POS; all new implementation
    ├── bootstrap/                    # application composition and startup
    ├── core/                         # shared POS business capabilities
    ├── business/                     # vertical-specific workflows
    ├── platform/                     # POS SaaS tenant-facing capabilities
    └── infrastructure/               # technical adapters and integrations
```

The legacy package is not a dependency of the new application. It remains physically present only while the old runtime and its replacement are being separated. New source code must never import, extend, scan, call, or map legacy classes.

## 3. Top-level ownership

| Package | Owns | Does not own |
|---|---|---|
| `bootstrap` | New Spring Boot entry point, composition root, module wiring, startup validation | Domain policy or business workflows |
| `core` | Shared POS capabilities with common business meaning and invariants | Vertical-only workflows or technical adapters |
| `business` | Retail, F&B, and Service vertical behavior | Shared identity, tenant, payment, or inventory authority |
| `platform` | POS business profile, capabilities, subscription, entitlements, tenant-facing configuration | Central ZiroCraft Platform operator control plane |
| `infrastructure` | Persistence, framework security adapters, web transport, messaging, storage, monitoring, external integrations | Business decisions and domain ownership |

These are package boundaries inside one application and one deployment unit. They are not microservices.

## 4. Candidate module map

The following is a domain ownership map, not authorization to implement every module immediately.

### Core

- `tenant`: tenant identity and lifecycle.
- `store`: store identity, store lifecycle metadata, store-local operating context.
- `identity`: POS user/account identity, credentials, authentication lifecycle.
- `authorization`: roles, permissions, scoped assignments, policy evaluation.
- `catalog`: shared product/service catalogue foundations.
- `pricing`: price lists, pricing rules, discounts and calculation contracts.
- `order`: shared order identity and lifecycle contracts.
- `payment`: payment attempts, allocations, settlement, refunds and corrections.
- `inventory`: POS outlet/store stock, movements and stock ledger.
- `businesscalendar`: store-local Business Date policy application.
- `register`: register/terminal lifecycle where approved.
- `shift`: employee operational responsibility and shift lifecycle.
- `cash`: cash session, movements and reconciliation.
- `audit`: security and business audit contracts/evidence.

The exact module set, ownership and lifecycle details must be reconciled with the domain catalog and OADs. In particular, tenant/store cardinality, membership scope, roles, register, shift, cash, order and payment policies are not to be guessed.

### Business verticals

- `business.retail`: checkout, returns, barcode and retail-only workflows.
- `business.fnb`: table service, reservations, kitchen, recipes and fulfillment.
- `business.service`: appointment, scheduling and service fulfillment.

A vertical may compose Core contracts. Core must not depend on a vertical.

### POS SaaS platform

- `platform.businessprofile`
- `platform.capability`
- `platform.subscription`
- `platform.configuration`

This is the POS product's tenant-facing SaaS capability. It is not the Central Platform operator console or its operator identity/roles.

## 5. Internal module shape

Use a module-first layout. A module may contain the following layers when the use case justifies them:

```text
<module>/
├── api/                 # inbound HTTP/WebSocket adapters and transport DTOs
├── application/         # commands, queries, use cases, orchestration
│   └── port/            # module-owned outbound ports
├── domain/              # aggregates, value objects, policies, domain events
└── contract/            # deliberately published cross-module contracts
```

Technical implementations of outbound ports live under the appropriate `infrastructure` adapter package and are wired by `bootstrap`.

Rules:

1. Domain code must not depend on Spring, JPA, HTTP, messaging frameworks, or infrastructure implementations.
2. Application code coordinates use cases and owns transaction boundaries; it must not expose persistence entities as API contracts.
3. API packages translate transport input/output and delegate to application use cases.
4. Cross-module consumers use published contracts, not another module's repositories or internal entities.
5. Do not create a generic shared `common` dumping ground. Shared code requires demonstrated common semantics and an explicit owner.
6. Do not split a module into every layer if it has no real responsibility for that layer yet.

## 6. Dependency rules

- `bootstrap` may depend on module composition/configuration entry points to wire the application.
- `core` may depend on stable contracts from other Core modules only when ownership and cycles are reviewed.
- `core` must not depend on `business`.
- `business` may depend on approved Core contracts; vertical-to-vertical dependencies are forbidden by default.
- `platform` may use approved Core contracts but Core must not depend on Platform implementations.
- Domain and application layers must not depend on Infrastructure implementations.
- Infrastructure adapters implement module-owned ports and may depend inward on the abstractions they implement.
- Circular module dependencies are prohibited.
- New source must not depend on `com.zirocraft.billingsoftware..`.

Architecture tests must enforce these rules as package groups become populated. Rules should be introduced with a clear owner and meaningful failure message; do not use permissive empty-package exceptions to hide real violations.

## 6A. Enforced dependency baseline

The current ArchUnit suite in `NewCodeBoundaryTest` enforces the following dependency directions in CI:

- New POS code cannot depend on the legacy `billingsoftware` namespace.
- Core cannot depend on business verticals, infrastructure implementations, or tenant-facing platform implementation.
- Domain packages cannot depend on application packages, Spring/JPA/Hibernate, infrastructure, or bootstrap.
- Application packages cannot depend on web transport, persistence/framework internals, infrastructure implementations, or bootstrap.
- Business and infrastructure packages cannot depend inward on bootstrap.
- Retail, F&B, and Service packages cannot depend on one another.

Some rules use ArchUnit's empty-package allowance while a target package has no implementation yet. This is intentional for staged construction, not proof that an empty module is implemented. As modules gain code, tests must add positive contract tests and narrow any temporary allowance that no longer serves a real purpose.

## 7. Current implementation footprint

At the time of this blueprint:

- `com.zirocraft.pos` contains documented top-level package boundaries, an isolated `bootstrap.PosApplication`, opaque `TenantId` and `StoreId` value objects, unit tests, a POS-specific runtime profile, and ArchUnit dependency rules.
- A Spring context smoke test starts the new application using an isolated in-memory H2 database; this is not production database or migration verification.
- No complete Tenant or Store lifecycle, persistence, API, or authorization module is claimed to exist.
- The packaged default application entry point and Maven artifact remain legacy for compatibility. The new POS entry point is separately selectable and scans only `com.zirocraft.pos`; its dedicated `pos` profile uses `POS_DB_URL`, `POS_DB_USERNAME`, and `POS_DB_PASSWORD` and Hibernate `validate` mode.
- Legacy source remains temporarily present for the old runtime and read-only behavior discovery; it is not an implementation dependency for the new namespace.

## 8. OAD and implementation gates

Before adding persistence, lifecycle behavior, APIs or authorization policies, consult `docs/governance/OPEN_ARCHITECTURE_DECISIONS.md`.

At minimum:
- OAD-001 gates tenant/store membership cardinality and authorization scope.
- OAD-002 gates business-type scope.
- OAD-003 gates plan/capability scope.
- OAD-004 gates role assignment scope.
- OAD-006 retains open technical Business Date design questions.
- OAD-007 through OAD-010 govern register, shift, cash and order lifecycle details.
- OAD-023, OAD-024, OAD-026, OAD-027, OAD-029 through OAD-035 govern additional security, role, policy, audit, kitchen, recipe, payment, schema and financial ownership decisions.

A value object may be introduced without resolving every lifecycle question, provided it does not encode a disputed cardinality, persistence strategy, or policy.

## 9. Change and verification policy

Every module addition or boundary change must include:

- A documented owner and responsibility.
- Updated module/domain dependency map.
- Unit tests for domain invariants.
- Architecture tests for dependency rules.
- Integration/security tests when persistence, API, identity or tenant scope is introduced.
- Updated canonical index and Document Registry.
- Explicit status separating PROPOSED, APPROVED, IMPLEMENTED and VERIFIED.

Legacy cleanup is performed in bounded changes after replacement capability, runtime wiring, tests and reference migration are verified. Do not delete the legacy runtime entry point or its required configuration before the new bootstrap can build and run independently.


## 10. Official framework alignment

Spring Modulith describes application modules as a published API plus internal implementation and required interfaces. Its verification can detect module cycles and disallowed access to internals; its module testing support can bootstrap a module and selected dependencies independently. ArchUnit provides bytecode-based architecture tests for package, layer, slice, and cycle rules.

POS adopts these as engineering concepts, not as an automatic dependency mandate:
- ArchUnit remains the current enforceable baseline in CI.
- Spring Modulith may be evaluated as a complementary verifier, module documentation generator, and module integration-test facility after checking compatibility with the repository's exact Spring Boot and Java versions.
- Do not create module APIs or package layers without a real owner, responsibility, consumer, and verification purpose.
- Package documentation, including meaningful `package-info.java`, explains intent; architecture tests enforce dependency boundaries.

Official references:
- https://docs.spring.io/spring-modulith/reference/fundamentals.html
- https://docs.spring.io/spring-modulith/reference/verification.html
- https://docs.spring.io/spring-modulith/reference/testing.html
- https://www.archunit.org/userguide/html/000_Index.html

