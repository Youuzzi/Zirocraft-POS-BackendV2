# Legacy POS Domain Reuse and Redesign Audit

**Document ID:** ZP-REBUILD-001  
**Status:** READ-ONLY DISCOVERY — NOT AN IMPLEMENTATION APPROVAL  
**Baseline inspected:** `main` at 2026-11-30  
**New implementation:** `com.zirocraft.pos`  
**Legacy reference:** `com.zirocraft.billingsoftware`

## 1. Purpose and rules

This inventory records useful POS business knowledge and observed legacy risks before new modules are designed. Legacy source and documentation are reference material only. Do not copy legacy classes, persistence mappings, endpoint contracts, or authorization rules wholesale.

This document does not approve a database schema, tenant/store cardinality, role model, order state machine, payment model, or runtime cutover. OADs remain open until the product owner decides them. The legacy namespace and its documentation remain intact.

## 2. Observed legacy surface

The inspected production tree contains distinct concerns currently grouped under a single root:

- Configuration and request scope: `config`, `filter`.
- HTTP endpoints and DTOs: `controller`, `io`.
- Persistence: `entity`, `repository`.
- Application services and engines: `service`, `engine`.
- Events and cross-cutting concerns: `event`, `exception`, `util`.

Observed business capabilities include tenant/store and membership, user authentication and session/token lifecycle, catalog/category, item/stock, recipes/BOM, orders, pricing, shifts, expenses, audit, file uploads, and F&B kitchen/fulfillment workflows. These are evidence of existing product behavior, not a final Core/Business module allocation.

## 3. Domain disposition

| Capability | Preserve as business knowledge | Required redesign before implementation |
|---|---|---|
| Tenant, store, membership | Store-scoped operations and explicit membership concepts exist in legacy. | OAD-001 is open. Decide tenant/store cardinality, identity membership, store assignment, active context, and authorization scopes before persistence or access-control implementation. |
| Identity and sessions | Authentication, refresh/session revocation, membership status, and supervisor override are existing concerns. | Separate identity authentication from tenant membership and operational authorization. Define session lifecycle, token rotation/reuse behavior, recovery, MFA/risk policy, and revocation contracts. |
| Roles and permissions | Legacy has store roles and scattered endpoint/service authorization. | Do not reuse role strings as the new permission model. Establish permission ownership, scope, assignment, delegation, and deny-by-default rules; tenant administration must not imply posting rights. |
| Catalog and items | Categories, items, prices, cost, stock, and soft deletion are existing concepts. | Define ownership and uniqueness scope, validation, archival semantics, price history, and concurrency behavior. |
| Orders | Existing checkout includes server-side price calculation, line snapshots, shift association, idempotency key, order/payment/fulfillment fields, and void metadata. | Split order lifecycle, payment, and fulfillment state machines. Specify immutable commercial snapshots, legal transitions, concurrency, idempotency constraints, correction/refund semantics, and numbering allocation. |
| Inventory and ledger | Existing stock mutations lock items and record before/after balances; recipe ingredients can be consumed. | Design a single authoritative stock ledger, movement types, reversals, reservations, costing, unit conversion, BOM revisions, and reconciliation. Do not assume the legacy mutation engine is safe to reuse. |
| Pricing and tax | Pricing engine and stored totals exist. | Define deterministic price calculation, rounding, tax/service policy, discounts, price versions, and receipt reproducibility. |
| Shifts and cash | Opening balance, cash/non-cash sales, expenses, expected/actual cash, variance, and close actor are represented. | A new shift opening must not silently close an earlier shift. Define terminal/session relationship, business date, cash drawer ownership, reconciliation, approvals, and close invariants. OAD-005/007/008/009 remain relevant. |
| Recipes and F&B | Recipe-to-ingredient mapping and kitchen status exist. | Add versioned recipe history and effective dates; define ingredient consumption timing, substitutions, unit conversions, and kitchen event authority. |
| Audit and events | Order events feed audit and kitchen notification. | Use durable after-commit/outbox delivery, actor/tenant/store correlation, tamper-evident audit semantics, retries, and explicit event contracts. |
| Media and uploads | MIME sniffing, size limit, generated UUID filename, and local disk storage exist. | Enforce normalized server-generated object keys, path containment, tenant/store ownership, storage abstraction, access policy, malware scanning policy, and lifecycle cleanup. |
| Reporting | Dashboard and top-product reporting exist. | Define read models, date/timezone boundaries, permission scopes, pagination limits, and consistency expectations. |

## 4. Concrete findings from inspected source

### 4.1 Security and scope

- `SecurityConfig` permits `/ws-ziro/**` without authentication at the HTTP layer.
- `TenantFilter.shouldNotFilter` also skips `/ws-ziro`; the inspected `WebSocketConfig` exposes a STOMP endpoint and enables a simple broker. The inspected files do not establish an authenticated STOMP principal, destination authorization, or per-store subscription authorization.
- `TenantFilter` derives a numeric store ID from a JWT and activates a Hibernate filter using that store ID. The filter's own comment correctly notes that this alone does not prove every repository operation uses the same Hibernate session. New isolation must be proven with adversarial integration tests and explicit query scoping, not assumed from a filter.
- HTTP authorization is split between request matchers and method annotations. This is not a single auditable permission policy.
- Supervisor PIN verification iterates active privileged memberships in the current store. A new design must bind approval to a specific actor, action, resource, scope, expiry, and one-time use; a bare boolean verification is not a complete authorization record.

### 4.2 Orders, payment, and inventory

- `OrderServiceImpl.createOrder` checks idempotency with an exists-then-save sequence. The inspected entity marks `idempotency_key` unique globally, while the lookup includes store ID. This is a contract/constraint mismatch and a concurrency risk; new behavior needs a database-enforced scope matching the documented idempotency contract.
- Order number generation uses a date-scoped count plus one. Concurrent requests can race; the new design needs an atomic allocator or database-backed sequence strategy.
- The inspected checkout treats any payment type other than `PENDING` as paid and stores the supplied string after uppercasing. Payment method and payment status therefore need separate validated concepts and an explicit payment workflow.
- Checkout mutates inventory before saving the order, relying on transaction rollback. This coupling must be reconsidered alongside stock reservations, payment failure, order cancellation, and durable events.
- The inspected inventory engine uses store-scoped item lookup with pessimistic locking and records stock ledger before/after balances. Preserve the accounting intent, but independently specify ledger invariants, movement references, reversals, and concurrent update tests.
- Order entity currently combines order, payment, fulfillment, receipt snapshot, and void concerns. This is a legacy aggregate shape, not a requirement for the new domain model.

### 4.3 Shift and recipe behavior

- `ShiftServiceImpl.openShift` silently marks a previous open shift closed before creating another. This bypasses physical cash count and reconciliation. New shift opening must reject or explicitly reconcile an existing open shift; never silently close it.
- Shift close computes expected cash from opening balance, cash sales, and expenses, then records actual balance and variance. Preserve the reconciliation concept, but specify all cash movement categories and invariants.
- `RecipeServiceImpl.saveRecipeMap` deletes the current recipe mapping and inserts replacement rows. There is no revision history in this workflow. New recipe changes need immutable versions/effective dates and traceability.

### 4.4 Media and asynchronous events

- Upload service validates detected MIME and file size, but builds the storage path from the original filename after whitespace replacement and does not visibly enforce a normalized basename/path containment check. New storage must use generated object keys and verify containment.
- Order event listener is asynchronous and broadcasts every create/update to the global `/topic/kitchen` destination. It is invoked through an application event listener without an after-commit guarantee in the inspected code. New notifications must be tenant/store scoped, authenticated/authorized, and emitted through durable after-commit delivery.

## 5. Proposed new-module ownership candidates

These are candidates for design, not approved package creation:

- `core.identity`: person/account authentication and credential lifecycle.
- `core.tenant`: tenant identity and lifecycle, subject to OAD-001.
- `core.store`: store identity/context and scoped assignments, subject to OAD-001.
- `core.authorization`: permission evaluation and scoped grants.
- `core.catalog`: shared product/item/category foundations.
- `core.order`: shared order primitives and lifecycle contracts, only after vertical differences are understood.
- `core.pricing`: common pricing calculation contracts.
- `core.payment`: payment intent/attempt/allocation/refund concepts after OAD decisions.
- `core.inventory`: POS outlet inventory and stock ledger; it must remain independent from WMS warehouse inventory.
- `core.audit`: audit contracts and durable recording.
- `business.fnb`: table service, kitchen, recipe/BOM, and F&B fulfillment policies.
- `business.retail`: barcode, retail checkout, returns, and retail-specific workflows.
- `business.service`: service catalog, appointments, and fulfillment if product scope is approved.
- `platform`: POS SaaS capabilities only; not Central Platform operator control plane.

## 6. Priority design gaps

1. **P0 — Tenant/store and authorization boundary:** resolve OAD-001 and specify identity membership, store assignment, context selection, permission scopes, and fail-closed behavior.
2. **P0 — Order/payment/inventory invariants:** define separate lifecycles, transactional boundaries, idempotency, concurrency, stock reservation/movement/reversal, and audit semantics.
3. **P0 — Realtime security:** decide whether realtime is in initial release; if retained, define authenticated connection, store-scoped destinations, subscription authorization, and event delivery guarantees.
4. **P1 — Shift/cash reconciliation:** settle terminal, shift, business-date, cash-session, and supervisor approval relationships.
5. **P1 — F&B recipe and kitchen traceability:** version recipes and define consumption/fulfillment transitions.
6. **P1 — Media and reporting:** define secure storage ownership, retention, timezone, pagination, and reporting authorization.

## 7. Verification required before reusing any behavior

For each new capability, create tests for positive and negative paths, including cross-tenant/store access attempts, concurrent requests, rollback behavior, duplicate retries, stale tokens, revoked memberships, and audit/event failure. A matching legacy feature is not evidence that the new implementation is correct.

## 8. Explicit non-goals

This audit does not:
- Implement or migrate legacy code.
- Approve OAD-001 or any other open architecture decision.
- Approve a database/schema/migration strategy.
- Introduce a new runtime entry point or cut over production.
- Implement Central Platform operator roles or POS/WMS integration.
- Delete legacy source or documentation.
- Authorize merging PR #5.
