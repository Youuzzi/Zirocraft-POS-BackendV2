# ZiroPOS New Modular Monolith Package Blueprint

**Document ID:** ZP-ARCH-016  
**Version:** 0.4  
**Status:** PROPOSED — Initial implementation blueprint derived from owner-approved direction  
**Applies to:** New source namespace `com.zirocraft.pos`  
**Related:** ZP-ARCH-000, ZP-ARCH-001, ZP-ARCH-002, ZP-ARCH-007, ZP-ARCH-012, ZP-ARCH-013, ZP-ARCH-014, ZP-ARCH-015

---

## 1. Purpose

This document defines the initial physical organization for the new implementation. It is intentionally a blueprint: packages are introduced only when a real responsibility, owner, and implementation need are defined.

The approved root package is `com.zirocraft.pos`. The new namespace is isolated from `com.zirocraft.billingsoftware`.

## 2. Top-level package groups

```text
com.zirocraft.pos
├── bootstrap/
├── core/
├── business/
├── platform/
└── infrastructure/
```

| Group | Responsibility | Must not own |
|---|---|---|
| `bootstrap` | Application entry point, composition, module wiring, startup validation | Business workflows or domain policy |
| `core` | Shared POS business capabilities with genuinely common semantics | Vertical-specific workflows or technical adapters |
| `business` | Retail, F&B, and Service-specific workflows and policies | Shared identity, tenant, or payment authority |
| `platform` | POS SaaS business profile, product capability, entitlement, subscription, and tenant configuration | Central Platform operator identity or unrestricted customer-data access |
| `infrastructure` | Persistence adapters, framework security integration, web transport, messaging, storage, monitoring, and external adapters | Business policy and domain ownership |

These groups are internal boundaries in one deployable application. They do not represent separately deployed services.

## 3. Candidate Core domains

The following are candidate ownership areas, subject to domain specifications and open-decision closure:

- Tenant and tenant lifecycle.
- Store/branch and store context.
- POS customer identity and account lifecycle.
- POS authorization, roles, permissions, and scoped assignments.
- Shared catalog foundations.
- Order lifecycle.
- Pricing and commercial rules.
- Payment, allocation, refund, and financial correction.
- Store/outlet inventory and stock ledger.
- Employee responsibility and shift.
- Cash session and reconciliation.
- Audit and operational event contracts.

A candidate domain is not automatically approved for implementation. Detailed state machines, data ownership, and cross-module contracts must be specified first.

## 4. Candidate Business domains

- **Retail:** checkout, barcode, returns, retail-specific receiving and inventory workflows.
- **F&B:** table service, reservations, kitchen workflow, recipes, ingredient consumption, and fulfillment.
- **Service:** service catalog, appointment scheduling, and service fulfillment.

Vertical modules may depend on approved Core contracts. Core must never depend on a vertical module.

## 5. POS SaaS Platform boundary

The `platform` group in this repository refers only to POS product capabilities such as business profile, tenant-facing configuration, feature capabilities, plans, subscriptions, and entitlements.

It is not the ZiroCraft Central Platform control plane.

The six internal operator roles defined in ZP-ARCH-014 remain outside POS tenant authorization. This blueprint does not authorize implementation of Central Platform operator identity, roles, support grants, or platform console functionality.

## 6. Module internal shape

A module may use the following structure where justified:

```text
<module>/
├── api/                 # inbound transport adapters and DTOs
├── application/         # use cases, orchestration, transaction boundary
├── domain/              # models, invariants, policies, domain events
└── contract/            # intentional public module contracts
```

Outbound ports may be owned by the module's application layer. Technical implementations belong in `infrastructure`.

Do not create every subpackage mechanically. Do not create empty packages, placeholder entities, generic service layers, or cross-module repository shortcuts.

## 7. Dependency direction

The intended dependency direction is:

```text
business modules ───────► approved core contracts
platform modules ───────► approved core contracts (only where required)
core modules ───────────► core contracts only
infrastructure adapters ► module-owned outbound ports
bootstrap ──────────────► composition of modules and adapters
```

Core must not depend on Business. Core and Business must not depend on Infrastructure implementations. Cross-module communication must use explicit contracts or an approved integration mechanism, not direct access to another module's internal persistence model.

The exact dependency matrix and enforcement mechanism will be specified before the first cross-module implementation.

## 8. Persistence and runtime isolation

- New persistence models and adapters belong to the new implementation and must not map legacy tables by accident.
- No schema migration or live database change is authorized by this package blueprint.
- Database technology, schema baseline, migration tooling, identifier strategy, and legacy data transition require separate evidence and decisions.
- The legacy Spring Boot entry point and runtime configuration remain authoritative until the new application passes the cutover gate.
- The new `com.zirocraft.pos.bootstrap.PosApplication` is now introduced as a separately selectable entry point. Maven explicitly retains the legacy class as the packaged default until a separately approved cutover. The POS runtime uses a dedicated `pos` profile and namespace-restricted scanning; its context smoke test uses H2.

## 9. First implementation increment

The first production classes introduced under the new namespace are opaque `TenantId` and `StoreId` value objects. They validate only that an identifier is present and non-blank.

These types deliberately do not decide:
- Whether the database uses numeric, UUID, or another identifier representation.
- Whether one tenant may own multiple stores.
- Whether users may be members of multiple tenants or stores.
- How the active store is selected.
- How tenant/store scope is propagated or enforced.

Those questions remain subject to OAD-001 and the approved tenant/store design. No persistence mapping or schema migration is included in this increment.

ArchUnit tests enforce initial dependency guardrails: the new namespace must not depend on legacy, Core must not depend on Business or Infrastructure, and Business must not depend on Infrastructure. The Business-to-Infrastructure rule permits an empty Business package during this foundation stage; once Business production classes exist, ArchUnit evaluates the rule against them and still fails on violations. These rules are guardrails, not proof that every future module boundary has been specified.

## 10. Introduction rule

A package or module may be created when its first real implementation is ready to land with:

1. A documented domain owner and responsibility.
2. Defined public contracts and dependency rules.
3. Explicit persistence and transaction ownership where applicable.
4. Security and tenant-scope requirements.
5. Acceptance tests and relevant architecture tests.
6. Documentation updated in the same change.

This blueprint is versioned and will be refined as domain discovery and owner checkpoints produce evidence.

| Version | Date | Description | Status |
|---|---|---|---|
| 0.4 | 2026-11-30 | Recorded isolated POS Spring Boot entry point, POS-specific runtime profile, explicit legacy packaged main class, and H2 context smoke test | Active proposal |
