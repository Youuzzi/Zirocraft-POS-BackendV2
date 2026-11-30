# ZiroCraft Product Ecosystem & ZiroPOS Independence

**Document ID:** ZP-ARCH-012  
**Version:** 1.0  
**Status:** APPROVED — Product Ecosystem Principles and POS Independence  
**Approved by:** Project Owner  
**Approval date:** 2026-11-29  
**Last updated:** 2026-11-30  
**Scope:** ZiroPOS product direction and its relationship to the ZiroCraft ecosystem.

---

## 1. Purpose and authority

This document records the current ZiroCraft product ecosystem direction relevant to ZiroPOS. It supplements the existing Master Architecture & Product Direction document. It does not replace the active POS implementation roadmap, change the approved Modular Monolith direction, or authorize integration implementation.

The central principle is:

**ZiroCraft products are independently usable products that may collaborate through explicit, optional integrations.**

This document records owner-provided product principles. It is not evidence that the described capabilities are already implemented in either product.

## 2. Product ecosystem

Two independently developed products may collaborate in the future:

- **ZiroCraft POS:** point-of-sale and store/outlet operations, including retail and F&B workflows.
- **ZiroCraft WMS:** warehouse management and warehouse operations.

POS and WMS have equal product standing. Neither is a subsystem, required dependency, or replacement for the other.

This repository owns ZiroPOS. It does not own WMS implementation, WMS database design, WMS authorization, or WMS operational policy.

## 3. Product independence

Each product must remain independently operable and independently evolvable.

| Concern | ZiroPOS | ZiroCraft WMS |
|---|---|---|
| Product responsibility | Sales and outlet/store operations | Warehouse operations |
| Backend | Independent POS backend | Independent WMS backend |
| Database | POS-owned database | WMS-owned database |
| Business domain | POS domain | Warehouse domain |
| Tenant identity | POS tenant model | WMS tenant model |
| Authorization | POS authorization authority | WMS authorization authority |
| Customer/account lifecycle | POS-owned | WMS-owned |
| Workflow | POS-owned | WMS-owned |
| Inventory ownership | Outlet/store inventory | Warehouse inventory |

The table expresses product ownership boundaries. It does not claim that every listed capability has been verified in source code.

### 3.1 Supported usage scenarios

1. **POS standalone:** a customer uses POS without WMS.
2. **WMS standalone:** a customer uses WMS without POS.
3. **Same-company POS + WMS:** one company uses POS for stores/outlets and WMS for a central warehouse.
4. **Cross-company POS + WMS:** a buyer, such as a restaurant or retailer, uses POS while an independent supplier uses WMS.

A customer must not be required to subscribe to, deploy, connect, or provision the other product to use their selected product.

### 3.2 No shared runtime or data dependency

The products must not require:
- A shared application process.
- A shared database or cross-product database transaction.
- Direct access to the other product's internal tables, repositories, ORM entities, or private services.
- Shared tenant IDs or assumptions that tenant identifiers are globally interchangeable.
- The other product's user accounts or authorization decisions as a prerequisite for local operation.

Future communication must use explicit integration boundaries and product-owned contracts.

## 4. Inventory ownership

### 4.1 POS inventory

POS owns stock quantities and stock movements for its stores/outlets. POS is authoritative for its local receiving confirmation and local inventory updates.

### 4.2 WMS inventory

WMS owns stock quantities and stock movements within warehouses. WMS is authoritative for warehouse availability, reservation, picking, packing, shipment, and warehouse fulfillment.

### 4.3 Forbidden cross-product behavior

- A POS sale must not directly decrement or otherwise mutate WMS warehouse inventory.
- A POS replenishment request is a request for fulfillment, not an instruction to change warehouse stock.
- POS must not assume that submitting a request reserves warehouse stock.
- WMS must not silently mutate POS outlet inventory.
- A shipment notice is not equivalent to POS receiving confirmation.
- Each product records and validates state changes for the inventory it owns.

The products may exchange business intent and fulfillment facts, but each product validates and records its own state transitions.

## 5. Optional business collaboration

A future integration may support relationships between a buyer and supplier.

Potential relationship-establishment mechanisms:

- **Direct Invitation:** a business invites a supplier to establish a relationship.
- **Supplier Discovery / Directory:** a business discovers a supplier listing and requests a relationship.

A relationship must not automatically grant data access. It requires explicit acceptance and a bounded authorization grant.

Any future design must provide:
- Explicit consent by the parties.
- Unambiguous mapping of product-specific tenant identities.
- Least-privilege access scope.
- Tenant isolation and authorization enforcement in each product.
- Review, suspension, and revocation controls.
- Auditability of relationship and integration actions.
- Privacy-preserving directory defaults.

Trust, verification, listing, approval, and revocation policies remain open decisions.

## 6. POS–WMS replenishment concept

The intended high-level collaboration is:

1. POS identifies an outlet replenishment need.
2. POS creates and submits a replenishment request.
3. WMS receives the request and validates the buyer/supplier relationship.
4. WMS decides whether and how much can be fulfilled.
5. WMS controls reservation, picking, packing, and shipment.
6. WMS communicates fulfillment and shipment facts.
7. POS records physical receipt, discrepancies, and receiving confirmation.
8. POS updates its own outlet inventory according to its receiving rules.

This is a target business concept. It does not define final state names, endpoint shapes, message schemas, reservation policy, partial shipment policy, or accounting treatment.

## 7. Architecture implications for ZiroPOS

The current approved ZiroPOS direction is a Modular Monolith: one primary backend application with explicit internal module boundaries. The ecosystem principle does not change that direction.

When integration is eventually designed:
- POS integration code must sit behind a POS-owned module boundary.
- An integration adapter must not own POS inventory or sales rules.
- External WMS identifiers must be treated as external references, not local POS primary keys.
- POS must remain usable when WMS is unavailable or disconnected.
- Integration failure must not corrupt or block unrelated standalone POS workflows.
- External communication must not bypass POS authorization, tenant/store scope, or audit controls.

Exact module placement is deferred until the POS source audit and relevant implementation milestone.

## 8. Delivery and governance constraints

This document does not authorize:
- Cross-repository audit of WMS.
- POS–WMS integration implementation.
- New integration tables, migrations, endpoints, services, events, queues, webhooks, or workers.
- Shared identity, shared tenant, or shared database designs.
- A change to the active ZiroPOS roadmap or its phase order.
- A claim that either product is integration-ready.

The POS product roadmap remains the active delivery authority. This document is a product boundary and future architecture constraint, not a new implementation phase.

## 9. Future readiness gate

A future integration project may be proposed only after:

1. ZiroPOS has independently met its agreed product and release-readiness criteria.
2. WMS has independently met its own product and release-readiness criteria.
3. Both repositories have been audited for the specific integration scope.
4. Source, schema, security, API, and operational evidence has been collected from both products.
5. The integration plan has been reconciled with those findings.
6. Open product and technical decisions have been presented to the Project Owner.
7. The Project Owner explicitly authorizes the integration design and implementation phase.

Passing one product's readiness gate does not imply the other product is ready.

## 10. Evidence and implementation status

This document records an owner-approved product direction. It is not an implementation audit.

| Concern | Documentation status | Source implementation status in this task |
|---|---|---|
| POS as an independently usable product | DOCUMENTED in POS product direction | NOT ASSESSED by this document |
| WMS as an independently usable product | DOCUMENTED as owner-provided ecosystem direction | NOT ASSESSED; WMS repository was not audited |
| Separate product backends and databases | DOCUMENTED as required boundary | NOT ASSESSED across both products |
| Separate tenant and authorization authorities | DOCUMENTED as required boundary | NOT ASSESSED across both products |
| Separate POS and WMS inventory ownership | DOCUMENTED as required boundary | NOT ASSESSED across both products |
| Optional replenishment collaboration | DOCUMENTED as future direction | NOT IMPLEMENTED / NOT ASSESSED |
| Direct invitation and supplier discovery | DOCUMENTED as future direction | NOT IMPLEMENTED / NOT ASSESSED |

Implementation claims must be reclassified only after inspecting the relevant source, tests, schema, and runtime evidence. WMS status must never be inferred from POS documentation.

## 11. Related documents

- 00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md — approved POS product direction and initial architecture.
- 01_ARCHITECTURE_CONSTITUTION.md — approved architecture principles.
- 07_FINAL_BACKEND_REFACTOR_ROADMAP.md — active POS implementation roadmap.
- 13_POS_WMS_INTEGRATION_READINESS_AND_ARCHITECTURE_PLAN.md — proposed future integration architecture and readiness plan.
- ../governance/DOCUMENT_REGISTRY.md — authoritative controlled-document inventory.

## 12. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-11-29 | Recorded owner-provided ZiroCraft ecosystem vision and POS/WMS independence boundaries | APPROVED |
