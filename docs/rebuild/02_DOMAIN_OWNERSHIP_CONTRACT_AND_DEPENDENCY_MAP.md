# ZiroPOS Domain Ownership, Contract, and Dependency Map

**Document ID:** ZP-REBUILD-002  
**Status:** PROPOSED DESIGN MAP — NOT AN IMPLEMENTATION APPROVAL  
**Applies to:** com.zirocraft.pos Modular Monolith  
**Version:** 1.1  
**Related:** ZP-ARCH-007, ZP-ARCH-016, ZP-REBUILD-001, ZP-REBUILD-011, OPEN_ARCHITECTURE_DECISIONS.md

## 1. Purpose

This document maps candidate domain ownership, dependency direction, cross-module contracts, and unresolved decision gates. It enables architecture, documentation, test strategy, and legacy behavior discovery to proceed in parallel without prematurely creating persistence models or committing to unresolved product rules.

It does not approve schema design, tenant/store cardinality, role assignment, order/payment state machines, or module implementation. All OADs retain their current status.

## 2. Design principles

1. Modular Monolith: one deployable application and one controlled composition root; modules remain logically isolated.
2. Domain ownership: each capability has one authoritative module for its state and invariants.
3. Dependency direction: callers depend on published module APIs/contracts, not another module's repositories or entities.
4. Core is not a dumping ground: a capability belongs in Core only when its semantics are genuinely shared by multiple business verticals.
5. Vertical policy remains vertical: Retail/F&B/Service decide their own workflow rules and call shared capabilities through explicit contracts.
6. Infrastructure implements ports; domain/application policy does not depend on adapters.
7. No cross-product coupling: POS outlet inventory is owned by POS. WMS remains an independent product and system of record for warehouse inventory.
8. No speculative packages: create a package only with a real responsibility, owner, contract, and tests.

## 3. Candidate module ownership

| Candidate module | Owns | Explicitly does not own | Readiness / gate |
|---|---|---|---|
| core.identity | Principal identity, credentials, authentication lifecycle | Tenant/store membership policy, business permissions | Design can proceed; detailed credential/session decisions required |
| core.tenant | Tenant identity and lifecycle | Store assignment and user authorization policy | OAD-001 |
| core.store | Store identity and store lifecycle | Tenant membership cardinality, operational grants | OAD-001 |
| core.authorization | Permission vocabulary, evaluation contracts, scoped grants | Product-specific business workflow decisions | OAD-001 and OAD-004 |
| core.catalog | Shared item/category identity and catalog invariants | Vertical merchandising or menu policy | OAD-002; catalog ownership/uniqueness rules |
| core.pricing | Deterministic calculation primitives and quote contracts | Vertical discount campaigns and payment settlement | OAD-002, tax/pricing policy |
| core.order | Shared order identity, line snapshot primitives, lifecycle coordination contracts | Vertical fulfillment policy and payment settlement | OAD-010 and vertical workflow analysis |
| core.payment | Payment intent/attempt/settlement/refund concepts and contracts | Cash drawer/shift reconciliation | Payment OADs; not ready for persistence |
| core.inventory | POS outlet stock ledger, movement and reservation contracts | WMS warehouse stock or direct WMS mutation | Inventory invariants and POS ownership policy |
| core.audit | Actor/action/resource audit contract and durable evidence | Business event delivery transport | Audit contract decisions |
| core.realtime (candidate) | Authenticated subscription and destination authorization contract | Global unauthenticated topic broadcast | OAD-023; optional initial-release scope |
| core.media (candidate) | Media metadata, ownership, lifecycle contract | Local filesystem/path decisions | Storage and retention decisions |
| business.retail | Retail checkout, barcode and retail return policies | Shared catalog or payment persistence | OAD-002, OAD-010 |
| business.fnb | Tables, kitchen workflow, recipes/BOM, F&B fulfillment policies | Shared stock ledger implementation | OAD-010, OAD-029, OAD-030 |
| business.service | Service catalog, appointment and service fulfillment policies | Shared identity/pricing infrastructure | Product scope approval |
| platform | POS SaaS tenant-facing profile, configuration, capabilities, subscription experience | Central Platform operator control plane or operator identities | OAD-002/003 and product scope |
| infrastructure | Persistence adapters, external providers, messaging, storage adapters | Domain policy or cross-module business rules | Contract-first |
| bootstrap | Runtime composition, configuration, startup checks | Business logic and persistence ownership | Runtime switch only at approved cutover |

The table is a candidate ownership map, not a final package mandate. Modules marked candidate may be folded into another module if evidence shows they do not warrant independent ownership.

## 4. Dependency direction

Allowed high-level direction:

```text
bootstrap
  ├── composes core + business + platform
  └── selects infrastructure adapters

business verticals
  ├── call published core application APIs/contracts
  └── own vertical-specific policies

platform POS SaaS
  ├── consumes published core contracts
  └── does not become a hidden central operator control plane

core
  ├── owns shared business invariants
  ├── exposes explicit contracts/ports
  └── does not depend on business, platform, or infrastructure

infrastructure
  └── implements ports/contracts owned by application/domain modules
```

Rules:
- No core -> business, core -> platform, or core -> infrastructure dependency.
- No direct dependency from one vertical module to another vertical module.
- No cross-module repository/entity access.
- Cross-module calls use published application APIs or contracts, not internal implementation classes.
- Avoid synchronous module cycles; if two modules need each other's concepts, extract a stable contract to the correct owner or redesign the workflow.
- Infrastructure dependencies are injected at composition boundaries; infrastructure must not become a shared business utility layer.

The detailed Java-level collaboration rules for published contracts, commands, queries, events, failure semantics, and contract tests are defined in [Internal Module Contract Foundation](../modular-monolith/02_INTERNAL_MODULE_CONTRACT_FOUNDATION.md). This map remains the authority for candidate domain ownership and OAD gates; the module contract document does not decide domain ownership.

## 5. Contract inventory (to be designed before implementation)

| Contract | Provider / owner | Consumer | Required guarantees |
|---|---|---|---|
| Authenticated principal | Identity | Authorization, application APIs | Stable actor ID, credential/session state, no implicit tenant/store access |
| Active operational context | Store/context capability | Authorization and business commands | Explicit selected scope, validated against membership/assignment; fail closed |
| Permission decision | Authorization | All protected application use cases | Action + resource + scope + actor; deny on missing/failed policy data |
| Catalog item reference | Catalog | Orders, inventory, verticals | Stable opaque reference; no cross-module entity exposure |
| Price quote | Pricing | Order/checkout verticals | Deterministic calculation, currency/rounding context, reproducible inputs |
| Stock command/result | Inventory | Order/fulfillment verticals | Idempotent movement reference, atomic ledger mutation, explicit rejection |
| Order command/result | Order | Retail/F&B/Service | Valid transition, optimistic/concurrency control, stable order identity |
| Payment operation/result | Payment | Order/checkout | Explicit attempt/settlement outcome, idempotency, no inference from method string |
| Audit record | Audit | All modules | Actor, action, resource, scope, timestamp, correlation, durable failure semantics |
| Domain event | Owning module | Subscribers | Versioned schema, stable event ID, after-commit/outbox delivery, tenant/store scope |
| Media reference | Media | Catalog/tenant configuration | Opaque storage reference, ownership validation, access policy |
| Entitlement decision | POS platform capability | Tenant-facing product features | Explicit scope/inheritance policy; no authorization bypass |

Contract details remain open. This inventory intentionally does not prescribe Java interfaces or DTO shapes before domain invariants are agreed.

## 6. OAD dependency map

| OAD | Affected modules | Work that can proceed now | Work that must wait |
|---|---|---|---|
| OAD-001 Tenant/Store | tenant, store, identity membership, authorization | Read-only model comparison, threat model, vocabulary | Persistence, membership cardinality, store assignment, authorization finalization |
| OAD-002 Business type scope | platform, catalog, business verticals | Capability taxonomy and vertical workflow discovery | Tenant/store business type persistence and enforcement |
| OAD-003 Plan/capability scope | platform, authorization, feature gates | Entitlement vocabulary and evaluation use cases | Scope/inheritance schema and effective capability enforcement |
| OAD-004 Role assignment scope | authorization, identity membership | Permission/action/resource inventory | Role assignment schema and effective grant resolution |
| OAD-005 Store session | store, terminal, shift | Keep as optional candidate; analyze existing behavior | Making StoreSession a mandatory Core aggregate |
| OAD-006 Business Date | order, shift, reporting, pricing | Document timezone-independent principles and examples | Final technical persistence and tenant-local policy |
| OAD-007 Terminal/POS session | terminal, identity, authorization | Legacy behavior inventory | Terminal session lifecycle and device binding |
| OAD-008 Employee shift | shift, identity, authorization | Shift invariants and failure scenarios | Shift ownership and employee policy |
| OAD-009 Cash session | cash, payment, shift | Reconciliation concepts and accounting scenarios | Cash session scope and final lifecycle |
| OAD-010 Order lifecycle | order, retail/F&B/service, payment, inventory | Legacy transition inventory and failure matrix | Final state machine and command semantics |
| OAD-023 WebSocket/STOMP | realtime, identity, authorization, F&B | Threat model and scope inventory | Realtime implementation and public destination contract |
| OAD-024 Roles | authorization, platform, tenant-facing admin | Permission vocabulary; distinguish platform vs POS roles | Role catalogue and grants |
| OAD-027 Audit contract | audit, all modules | Evidence requirements and event fields inventory | Final audit schema/retention contract |
| OAD-029 Kitchen authority | F&B, realtime, order | Existing workflow inventory | Kitchen command authority and transition policy |
| OAD-030 Recipe history | F&B, inventory | Versioning requirements and migration implications | Recipe revision persistence and effective date behavior |
| OAD-031 Payment model | payment, order, cash | Payment concept separation and threat/failure analysis | Payment method/type/state model and settlement persistence |
| OAD-032 Schema mode | infrastructure/persistence | Compare migration approaches and deployment risks | ORM/schema generation policy |
| OAD-033 Unmapped V9 tables | persistence, domain owners | Read-only usage/ownership trace | Drop/retain/migrate decisions |

This is a focused impact map of the OADs relevant to current design work. The register remains authoritative for the complete OAD inventory and current statuses.

## 7. Parallel workstreams

These workstreams can proceed concurrently because they do not require unresolved persistence decisions:

- A — Domain behavior inventory: trace each legacy workflow and its user-visible contract.
- B — Security threat model: identity, tenant/store scope, authorization, realtime, upload, audit.
- C — Financial integrity: order/payment/stock/cash invariants, concurrency, idempotency and reversal scenarios.
- D — Vertical workflow mapping: Retail vs F&B vs Service, identify true shared semantics.
- E — Persistence feasibility: compare migration/schema options and inspect legacy table usage without changing schema.
- F — Documentation governance: ensure every new source change has matching docs, tests, and OAD references.

Parallel work does not mean parallel commits to the same files. Keep changes isolated by file/workstream and serialize conflicting updates.

## 8. Required design artifacts before implementation

1. Domain glossary and ownership table accepted.
2. Context map with permitted and forbidden dependencies.
3. Use-case and state-transition specifications for order, payment, inventory, shift/cash.
4. Authorization matrix: actor × action × resource × scope × decision.
5. Data ownership and lifecycle matrix.
6. Failure-mode and concurrency test matrix.
7. Persistence decision record and migration/rollback plan.
8. Owner approval for each blocking OAD and implementation checkpoint.

## 9. Non-goals and safety boundaries

- No code or schema implementation is authorized by this map.
- No OAD is closed or silently defaulted.
- No Central Platform operator implementation is introduced.
- No POS/WMS runtime coupling or shared inventory ownership is introduced.
- No legacy source/docs are deleted or rewritten.
- No production runtime cutover or PR merge is authorized.
