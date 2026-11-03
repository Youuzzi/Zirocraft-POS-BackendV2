# ZiroPOS --- Open Architecture Decisions

**Document ID:** ZP-ARCH-011\
**Status:** OPEN --- Requires product owner and technical review

------------------------------------------------------------------------

## Purpose

This register contains unresolved questions that must be answered before
the affected implementation phase. An unresolved question is not
permission for an AI agent or developer to invent a default.

For each item, record an owner, deadline/phase, decision, rationale, and
ADR reference.

## Blocking decisions

### OAD-001 --- Tenant and Store Relationship

**Question:** Can a tenant own multiple stores, and can users have
assignments across multiple tenants or stores?

**Why it matters:** Defines data ownership, membership, uniqueness,
query scope, and authorization.

**Required analysis:** Current schema, account model, business
requirements, cross-store operations.

**Blocks:** Tenant/store foundation and authorization finalization.

### OAD-002 --- Business Type Scope

**Question:** Is business type selected once per tenant, configurable
per store, or can one tenant operate multiple business types?

**Why it matters:** Affects capability evaluation, catalog, reporting,
workflow selection, and plan rules.

**Blocks:** Business profile and capability design.

### OAD-003 --- Plan and Capability Scope

**Question:** Are entitlements assigned at tenant level, store level, or
both? Can a store override tenant defaults?

**Why it matters:** Determines inheritance and effective capability
resolution.

**Blocks:** Capability and subscription persistence design.

### OAD-004 --- Role Assignment Scope

**Question:** Are roles assigned globally within a tenant, per store,
per terminal, or through multiple scopes?

**Why it matters:** Determines user assignment model and effective
permission calculation.

**Blocks:** Authorization implementation.

### OAD-005 --- Store Session Ownership

**Question:** Which users can open, extend, prepare, close, or reopen a
store session? Can stores operate across calendar dates?

**Why it matters:** Defines state machine and audit requirements.

**Blocks:** Store operations implementation.

### OAD-006 --- Business Date Policy

**Question:** How should business date roll over for overnight stores,
temporary extensions, and timezone changes?

**Why it matters:** Reporting, shift, order numbering, and
reconciliation depend on it.

**Blocks:** Business date implementation.

### OAD-007 --- Terminal and POS Session Model

**Question:** Is a terminal a registered physical device, browser/device
identity, or logical workstation? Can one terminal have multiple
simultaneous users?

**Why it matters:** Determines session binding, idle lock, device
revocation, and security.

**Blocks:** POS session implementation.

### OAD-008 --- Employee Shift Policy

**Question:** Are overlapping shifts allowed? Can an employee work at
multiple stores? Who can transfer or close a shift?

**Why it matters:** Defines accountability and audit.

**Blocks:** Employee shift implementation.

### OAD-009 --- Cash Session Ownership

**Question:** Is cash session bound to a drawer, terminal, employee,
store, or a combination? Can multiple employees share a drawer?

**Why it matters:** Defines expected balance and reconciliation.

**Blocks:** Cash session implementation.

### OAD-010 --- Order Lifecycle

**Question:** Which states are shared across verticals, and which are
vertical-specific? What are the rules for editing after payment,
preparation, or fulfillment?

**Why it matters:** Prevents one status model from conflating order,
payment, kitchen, and fulfillment.

**Blocks:** Order core and vertical integration.

### OAD-011 --- Payment Timing Policy

**Question:** Which channels/business types support pay-first,
pay-later, deposits, partial payment, or pay-at-counter?

**Why it matters:** Payment timing affects order, kitchen, fulfillment,
and cash policy.

**Blocks:** Payment and F&B workflow finalization.

### OAD-012 --- Refund and Void Semantics

**Question:** Which roles can request/approve refunds or voids? What are
the rules for partial refund, cash refund, gateway refund, and inventory
restoration?

**Why it matters:** Financial and inventory integrity.

**Blocks:** Refund/void implementation.

### OAD-013 --- Inventory Consumption Timing

**Question:** When is stock consumed for retail, F&B, and service? How
are waste, post-production void, and returns handled?

**Why it matters:** Stock ledger correctness and operational reporting.

**Blocks:** Inventory and F&B implementation.

### OAD-014 --- Catalog and Product Model

**Question:** Which attributes are universal, and which are
vertical-specific (variants, modifiers, recipes, serials, expiry,
service duration)?

**Why it matters:** Avoids a universal entity overloaded with unrelated
fields.

**Blocks:** Catalog foundation.

### OAD-015 --- Pricing and Tax Jurisdiction

**Question:** Which currencies, tax models, service charges, discounts,
inclusive/exclusive pricing, and rounding rules must be supported
initially?

**Why it matters:** Financial calculation and legal/business
requirements.

**Blocks:** Pricing implementation.

### OAD-016 --- Procurement Ownership

**Question:** Is supplier/purchase order/receiving shared core,
inventory platform, or vertical-specific initially?

**Why it matters:** Data ownership and stock receipt semantics.

**Blocks:** Procurement implementation.

### OAD-017 --- Existing-Database Upgrade and Deployment Parity

**Status:** PARTIALLY RESOLVED — the V9 baseline artifact is accepted by ADR-0008.

**Question:** Which documented migration sequence upgrades populated
pre-V9 databases to V9? Which schema version is deployed in each
environment, and how is drift detected or reconciled?

**Known:** `db/v9/ziropos_v9_schema.sql` is the owner-confirmed V9
fresh-install baseline. Its header says it is for an empty database;
it is not an upgrade script.

**Why it matters:** Prevents data loss, unsafe re-execution of fresh-
install DDL, and schema drift between environments.

**Blocks:** Destructive database changes, production rollout of schema
changes, and any claim that V9 is a verified upgrade path.

### OAD-018 --- API Versioning and Compatibility

**Question:** Will the product use URL versioning, header versioning, or
a compatibility-first unversioned API policy? Which clients must
coexist?

**Why it matters:** Frontend rollout and future integrations.

**Blocks:** Breaking API changes.

### OAD-019 --- Event Delivery Requirements

**Question:** Which events require durable asynchronous delivery, and
which can remain synchronous/in-process?

**Why it matters:** Determines outbox, broker, retry, and operational
complexity.

**Blocks:** Reliable event infrastructure decisions.

### OAD-020 --- Subscription Billing Scope

**Question:** Is initial subscription functionality limited to
entitlement configuration, or does it include invoicing, payment
collection, grace periods, and suspension?

**Why it matters:** Prevents platform scope from expanding prematurely.

**Blocks:** Subscription implementation.

### OAD-021 --- Initial Vertical and Release Strategy

**Question:** Which vertical is the first production-grade target: F&B,
Retail, or Service? Which end-to-end workflows define MVP?

**Why it matters:** Controls sequencing and prevents parallel incomplete
verticals.

**Blocks:** Vertical delivery planning.

### OAD-022 --- Deployment and Operations

**Question:** What are the intended production environments, database
hosting, backup requirements, monitoring, recovery objectives, and
release process?

**Why it matters:** Architecture decisions depend on operational
constraints.

**Blocks:** Production hardening and release.

## Decision record template

``` text
ID:
Question:
Owner:
Target phase:
Options:
Evidence / requirements:
Decision:
Rationale:
Impact:
ADR:
Status: OPEN / DECIDED / DEFERRED
```

## Rule

Do not silently close an item. A decision must be recorded in
`ARCHITECTURE_DECISION_LOG.md` and cross-referenced here.
