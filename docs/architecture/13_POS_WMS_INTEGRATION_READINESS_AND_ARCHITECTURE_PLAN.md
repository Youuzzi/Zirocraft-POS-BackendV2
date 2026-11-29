# POS–WMS Integration Readiness & Architecture Plan

**Document ID:** ZP-ARCH-013  
**Version:** 0.1  
**Status:** PROPOSED — Future architecture plan; implementation not authorized  
**Created:** 2026-11-30  
**Applies to:** Future optional collaboration between ZiroCraft POS and ZiroCraft WMS  
**Implementation gate:** Both products must be independently release-ready and the Project Owner must explicitly authorize the integration phase.

---

## 1. Purpose

This document defines a future planning baseline for optional POS–WMS collaboration. It preserves the product owner's integration vision and identifies the architecture, security, lifecycle, reliability, and verification work required before implementation.

It is not an implementation specification and does not assert that either product currently exposes the required capabilities.

The plan must be revised after separate source audits of POS and WMS. Feature-level implementation status is provisional until verified against the corresponding repository, database schema, tests, CI, and runtime behavior.

## 2. Vision, goals, and non-goals

The goal is to let a business use POS and WMS independently, then optionally connect them when a legitimate buyer–supplier or same-company workflow requires it.

Goals:
- Preserve POS and WMS as independent products with equal standing.
- Support standalone use of either product.
- Support collaboration within one company and across different companies.
- Exchange only business data required for an explicitly approved relationship.
- Preserve independent tenant isolation, authorization, data ownership, and workflows.
- Make integration failures recoverable, observable, and auditable.
- Keep either product usable when the other product is unavailable.

Non-goals:
- Merging the POS and WMS applications.
- Creating a shared database or cross-product transaction.
- Replacing either product's identity, tenant, authorization, customer, or inventory domain.
- Making WMS a required dependency of POS, or POS a required dependency of WMS.
- Creating an ecosystem-wide ERP, accounting, procurement, or marketplace scope without separate approval.

## 3. Product independence and deployment model

POS and WMS remain separately deployed applications with separate databases and product-owned domain models.

| Boundary | Required rule |
|---|---|
| Application | Separate backend applications and release lifecycles |
| Database | Separate databases; no cross-product SQL or foreign keys |
| Tenant | Each product owns its tenant identity and lifecycle |
| User identity | Each product owns its users, credentials, and account lifecycle |
| Authorization | Each product authorizes its own users and service operations |
| Customer/supplier records | Product-owned records; relationship mapping is explicit |
| Inventory | POS owns outlet stock; WMS owns warehouse stock |
| Workflow | Each product owns its own state transitions |
| Availability | Either product remains usable without the other |

A future integration may use synchronous APIs, asynchronous messages, webhooks, or a combination. The transport choice is an open decision and must be based on verified product capabilities and operational requirements.

## 4. Supported collaboration scenarios

### 4.1 POS standalone

A business operates stores/outlets using POS. It does not need a WMS account or integration. Sales, payments, local inventory, receiving, and reporting continue according to POS capabilities.

### 4.2 WMS standalone

A business operates warehouses using WMS. It does not need POS. Warehouse receiving, stock control, reservation, picking, packing, shipment, and warehouse reporting continue according to WMS capabilities.

### 4.3 Same-company POS + WMS

One legal/business organization uses POS for one or more stores and WMS for one or more warehouses.

The two product tenants may represent the same real-world company, but their identifiers and lifecycle remain product-specific. A verified organization relationship may associate them without merging them.

### 4.4 Cross-company POS + WMS

A restaurant, retailer, or other buyer uses POS while an independent supplier uses WMS. The buyer and supplier are separate companies and separate tenants in their respective products.

The integration relationship is a business-to-business authorization boundary. It must not grant the buyer general access to the supplier's WMS tenant or the supplier general access to the buyer's POS tenant.

## 5. Buyer–supplier relationship model

A business relationship is a mutually acknowledged relationship between product-specific parties. It is not equivalent to tenant membership, user membership, or a global trust grant.

### 5.1 Direct Invitation

Potential flow:

1. An authorized party identifies a supplier/buyer using a verified invitation target.
2. The initiating product creates an invitation request with a limited purpose and expiry.
3. The receiving party authenticates within its own product.
4. An authorized recipient reviews the requesting organization and requested scope.
5. The recipient accepts or rejects the invitation.
6. Acceptance creates a relationship in the relevant product-owned context, subject to the final ownership design.
7. The parties can suspend or revoke the relationship under an approved policy.

Invitation tokens must be unguessable, short-lived, single-purpose, and protected against replay. The invitation issuer, recipient identity proof, and storage owner remain open decisions.

### 5.2 Supplier Discovery / Directory

Potential flow:

1. A supplier explicitly opts in to a discoverable business profile.
2. The directory exposes only approved business information.
3. A buyer searches or browses suppliers.
4. The buyer submits a relationship request.
5. The supplier reviews and accepts or rejects it.
6. The resulting relationship is scoped and auditable.

A directory must not expose warehouse inventory, private customer lists, order history, pricing agreements, contact details, or other private data by default.

Directory ownership, listing verification, moderation, discoverability defaults, and commercial terms are open decisions. No directory is assumed to exist.

### 5.3 Relationship lifecycle

The following are conceptual states only; exact names and transitions are not approved:

- Pending invitation/request.
- Accepted/active.
- Rejected.
- Suspended.
- Revoked/terminated.
- Expired.

The final design must specify who may trigger each transition, whether both parties must acknowledge suspension or termination, the effect on in-flight requests, and retention/audit requirements.

## 6. Inventory ownership and invariants

### 6.1 POS-owned inventory

POS is authoritative for outlet/store inventory, local stock movements, receiving confirmation, and local adjustments within its own business rules.

### 6.2 WMS-owned inventory

WMS is authoritative for warehouse inventory, availability, reservations, picking, packing, shipment, and warehouse stock movements.

### 6.3 Cross-product invariants

1. A POS sale never directly mutates WMS inventory.
2. A replenishment request does not itself reserve or decrement WMS stock.
3. Only WMS can authorize and record warehouse reservation and warehouse movements.
4. A shipment notice does not prove the buyer physically received the goods.
5. POS records receipt and updates its own inventory only through its own receiving workflow.
6. Quantity discrepancies, damaged goods, short shipments, overages, and rejected receipts must be represented explicitly.
7. Retries must not create duplicate reservations, shipments, receipts, or stock movements.
8. Both products preserve their own ledger/audit history and local transaction guarantees.

No cross-product operation may bypass these invariants for convenience.

## 7. Replenishment and fulfillment lifecycle

The conceptual lifecycle is:

1. **Demand detection (POS):** POS identifies a replenishment need using POS-owned stock, sales, and configured policy.
2. **Request preparation (POS):** an authorized user or approved automation creates a request with buyer/supplier references, requested items, quantities, destination, and requested timing.
3. **Submission (POS):** POS records its outbound request and sends it through the approved integration mechanism.
4. **Request intake (WMS):** WMS authenticates the integration caller, validates the relationship and scope, maps external item/location references, and records the request.
5. **Acceptance decision (WMS):** WMS accepts, rejects, or proposes partial/changed fulfillment according to WMS policy and authorized supplier action.
6. **Reservation (WMS):** WMS alone determines availability and reserves warehouse stock.
7. **Warehouse execution (WMS):** WMS controls picking, packing, and shipment.
8. **Shipment communication (WMS):** WMS communicates shipment identity, contents, quantities, carrier/tracking data where available, and relevant status.
9. **Receipt (POS):** the buyer records actual received quantities and condition through POS receiving workflow.
10. **Reconciliation:** differences are recorded and communicated without overwriting either product's authoritative history.
11. **Completion:** each product closes its own workflow according to its own state machine.

The final state machine, partial fulfillment rules, cancellation cutoff, substitution policy, backorder handling, and commercial settlement behavior remain open decisions.

## 8. Tenant identity and business relationship mapping

POS tenant IDs and WMS tenant IDs are separate namespaces. They must never be assumed equal or interchangeable.

The eventual design must define:
- Product identifier and environment (for example, production versus sandbox).
- Product-specific tenant identifier.
- Stable external organization/business reference, if approved.
- Relationship identifier and relationship status.
- Which party is buyer and which is supplier for a given relationship.
- Store/location mapping on the POS side.
- Warehouse/location mapping on the WMS side.
- Product-specific item/SKU mapping.
- Effective dates, suspension/revocation, and audit history.

Mapping data must be owned by a clearly identified product or integration authority. Do not create a global tenant registry or shared identity service by assumption.

An external identifier is a reference to another product's resource, not permission to read or mutate it.

## 9. Authentication and authorization

Each product remains the authority for its local users and authorization decisions.

The integration design must distinguish:
- Human user authentication within POS or WMS.
- Product-to-product or integration-client authentication.
- Authorization to create or view a particular business request.
- Relationship-level permission and scope.
- Tenant/store/warehouse-level authorization inside the owning product.

Required controls:
- Strong service authentication and credential rotation.
- Least-privilege scopes and explicit relationship binding.
- Validation of the active relationship on every relevant operation.
- Tenant and resource ownership checks on both sides.
- Replay protection and request expiry where applicable.
- Revocation and credential-compromise procedures.
- Audit of who initiated, accepted, approved, or executed an action.
- No implicit trust from a valid tenant ID, external ID, webhook URL, or invitation link.

The identity protocol, token issuer, credential provisioning, scope vocabulary, user attribution, and authorization ownership are open decisions. Do not assume shared JWT secrets, shared user accounts, or cross-product token acceptance.

## 10. API contracts and versioning

Any future external contract must be explicit, documented, authenticated, and versioned.

The contract design should define:
- Resource and operation semantics.
- Request/response schemas and validation.
- Stable identifiers and external references.
- Authorization scope and relationship context.
- Idempotency behavior.
- Correlation and tracing metadata.
- Error taxonomy and retryability.
- Pagination, rate limits, and payload size limits where relevant.
- Compatibility and deprecation policy.
- Contract tests and consumer expectations.

API versioning must be reconciled with each product's current API conventions after both repositories are audited. This document does not select a URL, header, schema registry, or versioning mechanism.

## 11. External reference ID, idempotency, correlation ID, and audit

The future integration must distinguish:

| Identifier | Purpose |
|---|---|
| Local ID | Primary identifier owned by the local product |
| External reference ID | Identifier of the corresponding resource in the other product |
| Relationship ID | Identifies the accepted buyer–supplier/business relationship |
| Idempotency key | Prevents duplicate processing of a retried command |
| Correlation ID | Connects logs and workflow steps across both products |
| Message/event ID | Identifies one delivery unit for deduplication and diagnostics |

Requirements:
- Idempotency scope, retention, payload matching, and replay response must be specified.
- A reused key with a different semantic payload must be rejected or handled under an explicit policy.
- Correlation IDs must be propagated without becoming authorization credentials.
- Audit records must identify the local actor or integration principal, product, tenant scope, relationship, action, outcome, and relevant external references.
- Secrets and sensitive payload data must not be copied into logs.

Identifier formats and persistence ownership remain open.

## 12. Retry, delivery, and failure handling

The integration must assume networks and remote services fail and that messages may be delayed, duplicated, or delivered out of order.

The design must address:
- Connection and request timeouts.
- Bounded retry with backoff and jitter.
- Retryable versus permanent errors.
- Idempotent command handling.
- Duplicate and out-of-order delivery.
- Dead-letter or manual-recovery handling where asynchronous delivery is selected.
- Reconciliation for uncertain outcomes.
- Observability, alerting, and operator support.
- Credential expiry and relationship revocation.
- Remote downtime and prolonged disconnection.

A timeout does not prove that the remote operation failed. The caller must reconcile the operation using its idempotency key or a status query rather than blindly creating a new request.

Transport and delivery guarantee (synchronous API, at-least-once message delivery, webhook, polling, or hybrid) are open decisions. Exactly-once delivery must not be promised; effective-once business processing must be achieved through idempotency and durable state.

## 13. Shipment and receiving confirmation

Shipment and receipt are separate facts owned by different products.

WMS may report shipment identity, dispatch status, shipped lines and quantities, and carrier/tracking information where available.

POS may report receipt start, actual received quantities, damaged/missing/excess/substituted goods, and the local receiving outcome.

A shipment notice must never automatically post POS inventory unless the POS owner explicitly approves a safe receiving policy and the physical receipt evidence required by that policy.

Partial receipts, multi-package shipments, returns to supplier, damaged goods, and receiving disputes remain open.

## 14. Integration testing and verification

Readiness must be proven at multiple levels.

### 14.1 Contract tests

- Validate request/response schemas and compatibility.
- Verify authentication, scopes, relationship status, and tenant/resource ownership.
- Verify error semantics and retryability.
- Verify idempotency and duplicate handling.

### 14.2 Product-level tests

POS tests must prove that:
- POS remains usable with no WMS integration configured.
- POS sales affect only POS-owned inventory.
- Failed or unavailable WMS integration does not corrupt local POS transactions.
- Receipt posting is performed by POS-owned workflow.
- Cross-tenant and unauthorized relationship access is denied.

WMS tests must prove that:
- WMS remains usable without POS.
- Warehouse reservation and movements are controlled by WMS.
- A request from an unrelated or revoked buyer is denied.
- Duplicate/replayed requests do not create duplicate warehouse effects.
- Shipment status does not falsely imply POS receipt.

### 14.3 Cross-product tests

- Same-company mapping with distinct product tenant IDs.
- Cross-company buyer/supplier relationship.
- Invitation acceptance, rejection, expiry, suspension, and revocation.
- Supplier discovery opt-in and visibility boundaries.
- Full replenishment lifecycle.
- Partial fulfillment and partial receipt.
- Duplicate, delayed, reordered, and lost messages.
- Remote timeout with uncertain outcome and subsequent reconciliation.
- Credential rotation and compromise response.
- Audit correlation across products.
- Version compatibility during rolling upgrades.

### 14.4 Operational verification

A successful unit test or mock integration is not proof of a real cross-product integration. Before release, run controlled integration tests against isolated test environments for both products, with realistic failure injection and data reconciliation.

## 15. Implementation stages after both products are ready

This is a proposed future sequence, not an active POS or WMS roadmap.

| Stage | Scope | Exit evidence |
|---|---|---|
| I0 — Dual-product readiness audit | Audit both repositories, schemas, security, API, CI, operations, and relevant workflows | Source-grounded readiness reports for both products |
| I1 — Business relationship design | Decide party identity, invitation, directory, consent, relationship lifecycle, and revocation | Owner-approved domain model and ADRs |
| I2 — Integration contract design | Decide authentication, API/message contracts, versioning, identifiers, idempotency, and errors | Owner-approved contracts and threat model |
| I3 — Reliability foundation | Design delivery, retries, deduplication, reconciliation, observability, and support operations | Failure-mode analysis and tested reliability design |
| I4 — Limited pilot | Implement a narrow, opt-in buyer/supplier scenario in isolated environments | End-to-end evidence and rollback plan |
| I5 — Controlled expansion | Add approved scenarios, suppliers, locations, and operational capabilities | Compatibility, security, performance, and operational evidence |
| I6 — Ecosystem operations | Establish governance, support, lifecycle management, and ecosystem monitoring | Operational ownership and service-level expectations |

No stage begins automatically. Each requires a scoped proposal and explicit Project Owner authorization.

## 16. Open decisions

These questions must remain open until the Owner decides them with evidence from both products:

1. Which product or service owns the canonical business relationship record?
2. Is a relationship always bilateral, or can one party initiate and manage a scoped relationship under delegated authority?
3. What legal/business identity verification is required?
4. Is Supplier Discovery a public directory, authenticated directory, invitation-only catalog, or a combination?
5. What supplier data may be discoverable by default?
6. How are POS and WMS tenant identities mapped when one legal entity has multiple tenants, brands, or subsidiaries?
7. Can one buyer relate to multiple suppliers and one supplier to multiple buyers?
8. What is the scope of relationship authorization: tenant, store, warehouse, item, workflow, or a combination?
9. Which product initiates requests, and can WMS also initiate replenishment or fulfillment proposals?
10. What authentication protocol and service credential lifecycle will be used?
11. Will communication be synchronous API, webhook, queue/event delivery, polling, or hybrid?
12. Which API versioning and compatibility policy applies?
13. What are the canonical request, reservation, shipment, receipt, cancellation, and discrepancy states?
14. What happens to in-flight requests when a relationship is suspended or revoked?
15. What partial fulfillment, substitution, backorder, return, and dispute policies are required?
16. What data retention, privacy, audit, and deletion obligations apply?
17. What operational support, monitoring, availability, and service-level expectations apply?
18. Which commercial, billing, and supplier-discovery capabilities are in scope, if any?

These questions must not be resolved by inferred defaults or by this proposed plan.

## 17. Source and readiness status

### 17.1 Evidence labels

- **IMPLEMENTED:** directly demonstrated in the relevant product source and supported by appropriate tests/runtime evidence.
- **PARTIALLY IMPLEMENTED:** only a defined subset or path is demonstrated.
- **DOCUMENTED:** described in an authoritative product/architecture document, but implementation is not thereby proven.
- **NOT AVAILABLE:** source audit has established that the capability is absent.
- **NOT ASSESSED:** the relevant repository/source/runtime has not been inspected sufficiently to classify the capability.
- **OPEN DECISION:** product or technical policy requires Owner decision.

### 17.2 Baseline at creation

| Capability / constraint | POS documentation | POS source status | WMS documentation/source status |
|---|---|---|---|
| POS and WMS are independent products | DOCUMENTED in ZP-ARCH-012 | NOT ASSESSED in this documentation task | NOT ASSESSED; WMS repository was not audited |
| POS Modular Monolith direction | DOCUMENTED in ZP-ARCH-000 and owner decision | NOT ASSESSED for conformance | Not applicable |
| Separate product databases and tenant authorities | DOCUMENTED as required boundary | NOT ASSESSED across products | NOT ASSESSED |
| POS-owned outlet inventory | DOCUMENTED as required boundary | NOT ASSESSED for integration invariants | Not applicable |
| WMS-owned warehouse inventory | DOCUMENTED as required boundary | Not applicable | NOT ASSESSED |
| Buyer–supplier invitation | DOCUMENTED as future proposal | NOT ASSESSED / no implementation claim | NOT ASSESSED |
| Supplier discovery/directory | DOCUMENTED as future proposal | NOT ASSESSED / no implementation claim | NOT ASSESSED |
| Replenishment request and fulfillment exchange | DOCUMENTED as future proposal | NOT ASSESSED / no implementation claim | NOT ASSESSED |
| Cross-product authentication and authorization | Required by this plan | NOT ASSESSED | NOT ASSESSED |
| Cross-product API, idempotency, retry, and audit | Required by this plan | NOT ASSESSED | NOT ASSESSED |

This table is a documentation baseline only. It must be replaced or supplemented by source-grounded findings during I0. Do not relabel a capability IMPLEMENTED merely because a design document describes it.

### 17.3 Audit evidence required at I0

For each product, inspect:
- Repository structure, active branch, commit, and release state.
- Current modules and domain ownership.
- Tenant, store/warehouse, identity, and authorization implementation.
- Inventory data ownership and transaction boundaries.
- API endpoints, authentication, versioning, and error contracts.
- Database schema, migrations, external identifier support, and constraints.
- Outbox/inbox, event, webhook, retry, and idempotency mechanisms if any.
- Audit logging, correlation, observability, and operational recovery.
- Automated tests, CI, security checks, and deployment configuration.

The WMS repository must be audited independently. POS evidence cannot establish WMS readiness.

## 18. Governance and change control

- The active POS roadmap remains authoritative for POS delivery.
- This proposed plan does not reorder, block, or replace POS roadmap phases.
- WMS roadmap and decisions remain outside this repository's authority.
- Changes to accepted product independence or inventory ownership principles require explicit Owner approval and a dated decision record.
- Integration implementation requires a separate task authorization after readiness gates.
- Future implementation must update this plan with actual source paths, API contracts, schema references, test evidence, and accurate status classifications.

## 19. Related documents

- 00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md
- 07_FINAL_BACKEND_REFACTOR_ROADMAP.md
- 12_ZIROCRAFT_PRODUCT_ECOSYSTEM_AND_POS_INDEPENDENCE.md
- ../governance/DOCUMENT_REGISTRY.md

## 20. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 0.1 | 2026-11-30 | Initial future integration readiness and architecture proposal based on Owner-provided ecosystem vision | PROPOSED |
