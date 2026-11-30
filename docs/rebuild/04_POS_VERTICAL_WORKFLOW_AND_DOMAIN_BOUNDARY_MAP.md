# POS Vertical Workflow and Domain Boundary Map

**Document ID:** ZP-REBUILD-004  
**Version:** 1.0  
**Status:** PROPOSED DISCOVERY MAP — NOT PRODUCT SCOPE OR IMPLEMENTATION APPROVAL  
**Related:** ZP-ARCH-007, ZP-REBUILD-001, ZP-REBUILD-002, OAD-002, OAD-010

## 1. Purpose

This map separates genuinely shared POS capabilities from Retail, Food & Beverage (F&B), and Service workflows. It is a discovery artifact for Phase 1 domain inventory and later phase design.

The roadmap names Shared Catalog, Order Core, Pricing, Payment, Inventory, and specialized verticals. This map does not establish that all three verticals must ship in the first release. OAD-002 remains open and controls business-type scope. OAD-010 and related decisions continue to control order lifecycle details.

## 2. Shared capability candidates

| Capability | Shared responsibility candidate | Vertical-specific responsibility | Boundary rule |
|---|---|---|---|
| Identity and authorization | Authenticate actor and evaluate scoped permissions | Workflow-specific permission requirements | No vertical may invent a separate identity authority |
| Tenant/store context | Resolve an explicitly authorized operational scope | Vertical may require extra context such as table or terminal | Request-supplied IDs are not proof of access |
| Catalog | Stable item/service references and common descriptive facts | Retail merchandising, F&B menu/recipe, Service offering configuration | Shared catalog must not absorb vertical policy |
| Pricing | Deterministic money, tax, discount and rounding primitives | Vertical price composition, modifiers, service fees and promotion eligibility | Quote inputs and snapshots must be explicit |
| Order | Shared identity, command coordination and immutable commercial snapshots | Vertical order semantics, fulfillment and transition policy | Shared Order Core must not become a universal workflow state machine |
| Payment | Payment attempt, allocation, settlement and refund contracts | Cash handling and vertical checkout experience | Payment method, attempt state and settlement evidence are distinct |
| Inventory | POS outlet stock ledger and movement contracts | Retail sale consumption; F&B ingredient consumption; Service material usage where applicable | POS owns outlet stock; no direct WMS inventory mutation |
| Audit | Common actor/action/resource/scope evidence | Domain-specific audit events and sensitive actions | Audit must retain source-domain ownership and correlation |
| Reporting | Common report access and export controls | Vertical metrics and business semantics | Reports must declare scope, business date and source semantics |

A capability should remain inside a vertical until at least two real workflows require the same stable invariant. Similar names alone do not prove shared semantics.

## 3. Retail workflow map

Candidate flow:

1. Maintain retail item, SKU/barcode and category information.
2. Resolve price, tax, discount and availability for a sale.
3. Build a retail cart and capture immutable line/price snapshots.
4. Validate cashier authority and active operational scope.
5. Confirm payment outcome using explicit payment evidence.
6. Commit order and corresponding POS stock movements atomically or through an explicitly designed recoverable process.
7. Issue receipt and publish after-commit events.
8. Handle return, exchange, void and refund through compensating records and explicit authority.

Retail-specific concerns:
- SKU/barcode uniqueness and scanning.
- Item variants, bundles and retail-specific discounts.
- Return/exchange eligibility and restock disposition.
- Sale of serialized, weighed or non-stock items only if product scope requires them.

Not decided: retail business type availability, product variants, bundle rules, returns policy, negative stock policy, offline checkout, and fiscal/tax obligations.

## 4. F&B workflow map

Candidate flow:

1. Maintain menu items, categories, modifiers and availability.
2. Maintain recipe/BOM revisions and ingredient relationships.
3. Capture order with table/service context when that service mode is enabled.
4. Send authorized fulfillment instructions to kitchen.
5. Track preparation/ready/served states through an explicitly authorized workflow.
6. Consume ingredients according to the approved recipe and consumption timing policy.
7. Complete payment and order closure using shared payment/order contracts.
8. Handle cancellation, waste, remakes and recipe changes with traceable adjustments.

F&B-specific concerns:
- Table and service modes.
- Modifiers, add-ons, combos and kitchen routing.
- Kitchen display / preparation tickets.
- Recipe revision and effective date.
- Ingredient consumption timing, waste and remake handling.
- Split/merged tickets only if included in product scope.

Not decided: kitchen authority, when stock is consumed, whether table management is in first release, recipe revision semantics, and exact fulfillment state machine.

## 5. Service workflow map

Candidate flow:

1. Maintain service offerings, duration and required resources.
2. Resolve availability or appointment slot if scheduling is in scope.
3. Create a service order with customer and service context.
4. Assign staff/resource and track service progress.
5. Apply service pricing, fees, discounts and taxes.
6. Capture payment and close service fulfillment.
7. Record consumable materials only where service policy requires stock movement.

Service-specific concerns:
- Appointment and scheduling.
- Staff/resource allocation.
- Service duration and completion evidence.
- Deposits, partial payments or cancellation fees only if approved.
- Consumables versus non-stock service items.

Not decided: whether Service is a target vertical at all, appointment scheduling scope, staff commission, resource booking, deposits, and cancellation policy.

## 6. Cross-vertical contract candidates

| Contract | Shared owner candidate | Vertical use |
|---|---|---|
| Product/service reference | Catalog | Retail item, menu item, service offering |
| Price quote | Pricing | Sale line, menu modifiers, service fee |
| Order command/result | Order | Shared identity and snapshots; vertical workflow remains local |
| Payment operation/result | Payment | Common payment evidence and settlement |
| Stock movement command/result | Inventory | Retail item, F&B ingredient, approved service material |
| Fulfillment instruction | Vertical owner | Retail handoff, kitchen ticket, service execution |
| Audit event | Audit contract | Trace every sensitive command and financial change |
| Domain event | Event owner | Publish only after commit with versioned payload and scope |

The provider owns its data and invariants. Consumers receive immutable references or contract results, not another module's ORM entities or repositories.

## 7. Shared versus vertical decision test

A concern belongs in Shared Core only when:
1. At least two approved verticals use it.
2. Its invariant and lifecycle mean the same thing in those verticals.
3. It can be expressed without vertical-specific branching in Core.
4. Its data owner and authorization boundary are unambiguous.
5. Contract tests can verify it independently.

Otherwise, keep it vertical-owned and extract a shared contract only when concrete reuse is demonstrated.

## 8. Open decision gates

- OAD-002: approved business types and first-release vertical scope.
- OAD-010: order lifecycle and shared/vertical transition boundary.
- OAD-006: Business Date policy and attribution.
- OAD-007 through OAD-009: terminal, shift and cash lifecycle.
- OAD-023 / OAD-029: realtime and kitchen authority.
- OAD-030: recipe history and effective-date behavior.
- OAD-031: payment model.
- OAD-035: financial finalization ownership and readiness.

No vertical-specific persistence, endpoint or implementation is authorized by this map.
