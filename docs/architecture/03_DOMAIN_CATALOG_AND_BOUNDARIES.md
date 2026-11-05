# ZiroPOS — Domain Catalog and Boundaries

**Document ID:** ZP-ARCH-003  
**Version:** 1.8 (domain ownership consistency and editorial consistency revision)  
**Status:** PROPOSED — Partial owner decisions recorded; full domain catalog pending owner review  
**Applies to:** Backend domain ownership, business-vertical boundaries, and cross-domain collaboration  
**Baseline reference:** `db/v9/ziropos_v9_schema.sql` (physical schema artifact only)

**Related documents:**
- `00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md` — approved product direction and high-level architecture.
- `01_ARCHITECTURE_CONSTITUTION.md` — approved cross-cutting architecture principles.
- `02_TARGET_PACKAGE_STRUCTURE.md` — target package placement; the root package name is approved, while the complete package blueprint remains proposed.
- `04_DEPENDENCY_AND_INTEGRATION_RULES.md` — allowed module dependencies and integration patterns.
- `05_DATABASE_AND_MIGRATION_STRATEGY.md` — schema baseline, persistence ownership, and migration constraints.
- `07_FINAL_BACKEND_REFACTOR_ROADMAP.md` — approved implementation sequence and phase controls.
- `09_VERIFICATION_AND_QUALITY_MATRIX.md` — evidence and verification expectations.
- `10_OPERATIONAL_LIFECYCLE_SPECIFICATION.md` — detailed operational lifecycle behavior, cross-lifecycle invariants, exceptions, and recovery; this catalog remains authoritative for domain ownership.

---

## 1. Purpose and authority

This document catalogs **candidate domain boundaries** for ZiroPOS. It identifies the responsibilities that may belong to Core, Business verticals, and Platform, and highlights lifecycle and ownership decisions that must be resolved before implementation.

The catalog is a target-domain design aid. It is not proof that the current source code or V9 schema already implements these boundaries.

This document:
- Defines candidate domain responsibilities and explicit non-responsibilities.
- Distinguishes shared concepts from vertical-specific policies and store-level operating configuration.
- Identifies lifecycle ownership questions that remain open and records high-level owner-approved boundaries.
- Records a factual mapping of the current V9 SQL artifact, separately from the target domain model.
- Provides readiness criteria for later domain design and implementation.

This document does **not**:
- Approve every candidate domain or settle every unresolved product policy.
- Define complete aggregates, entities, state machines, APIs, or database schemas.
- Authorize database/schema changes or package migration.
- Claim that the current application enforces the target boundaries.
- Override Documents 01, 02, 04, or 05.

**Approval boundary:** The domain catalog remains PROPOSED until the project owner explicitly approves it. Open questions in this document must not be silently converted into implementation decisions.

## 2. Domain model context

The product direction describes a multi-tenant platform with business profiles, plans/entitlements, stores, capabilities, user assignments, and operational workflows.

The following is a conceptual relationship map, not a finalized cardinality or database ERD:

```text
ZiroPOS Platform
  └── Tenant
       ├── Business Profile
       ├── Plan / Entitlements
       └── Stores
            ├── Store Configuration
            ├── Capabilities
            ├── User Assignments
            └── Business Operations
```

The exact rules for tenant-to-store cardinality, business profile scope, plan assignment, capability inheritance, and user membership scope remain product/domain decisions. They must be specified explicitly before implementation rather than inferred from this diagram.

## 3. Core domains

Core contains concepts whose meaning and invariants are genuinely shared across supported business verticals. A concept must not be placed in Core merely because multiple modules use a similarly named table or utility.

### 3.1 Tenant

**Candidate ownership**
- Tenant identity and lifecycle.
- Tenant-level status and ownership boundary.
- Tenant context used to scope business data and platform operations.

**Outside this boundary**
- Individual store operations.
- Employee shifts and cash accountability.
- Orders and vertical-specific workflows.

**Open decisions**
- Tenant creation and closure lifecycle.
- Tenant-to-store cardinality and store transfer rules.
- Tenant ownership transfer and recovery.
- Whether any operational data may exist at tenant scope without a store.

### 3.2 Store

**Candidate ownership**
- Store/branch identity and store lifecycle metadata (for example, active, suspended, or permanently closed).
- Store-level operational context, including its authoritative timezone.
- Store operating configuration references, including the selected operating mode (Scheduled or Continuous), opening-hour policy where applicable, and the effective Business Date policy reference.
- Store membership scope and store-scoped configuration references.

**Outside this boundary**
- User credential lifecycle.
- Payment attempts, provider settlement, and cash accountability.
- Employee Shift and Register Session lifecycle.
- F&B kitchen workflow or other vertical-specific operations.

**Boundary rules**
- Operating Mode is a Store-level operating configuration, not a Business Type. A business vertical may provide defaults, but each Store's effective operating policy governs its actual operation within the tenant's entitlements and platform constraints.
- Scheduled and Continuous operation use the same shared domain foundation; Continuous operation does not imply that every register, employee, or cash session remains open indefinitely.
- Store lifecycle (active/suspended/closed) is not the same as an operational Store Session or a Business Date period.

**Open decisions**
- Whether users may hold memberships in multiple stores or tenants.
- Whether roles are always store-scoped or may also be tenant-scoped.
- Active-store selection, switching, transfer, suspension, and closure behavior.
- Whether an explicit Store Session concept is needed for a proven store-wide operational use case; it is not a mandatory Core domain and must not duplicate Store lifecycle, Business Date, Register Session, Employee Shift, or Cash Session.
- Detailed inheritance, effective dating, and validation rules for Store operating configuration.

### 3.3 Identity

**Candidate ownership**
- Global user identity and account lifecycle.
- Invitation, activation, credential setup, recovery, and account status concepts.
- Identity-related security contracts.

**Must remain distinct from**
- Authentication sessions and refresh-token lifecycle.
- Authorization roles, permissions, and assignments.
- Employee Shift and terminal/POS session.

**Security requirements**
- An inviter must not learn another user's permanent credential.
- Setup and recovery tokens must be purpose-bound, expiring, single-use, revocable, and stored safely (for example, as hashes).
- Account status and membership status must be evaluated independently where both apply.

### 3.4 Authorization

**Candidate ownership**
- Role and permission definitions.
- Scoped role assignments and permission evaluation.
- Effective authorization decisions for an authenticated actor.

**Does not own**
- Plan entitlements.
- Product capability enablement.
- Business invariants such as whether an order may be refunded in its current state.

The operation-level decision must evaluate all applicable conditions:

```text
Authenticated Actor
AND Valid Tenant / Store Scope
AND Required Capability Enabled (when applicable)
AND Required Permission Granted
AND Business Policy Allows
→ Execute Action
```

Role, Permission, Capability, and Business Policy are separate concepts. A role does not activate a product capability; a capability does not grant a user permission.

### 3.5 Catalog

**Candidate ownership**
- Shared item/product identity and catalog primitives.
- Categories, units, and common catalog references.
- Shared availability or sellability contracts only where semantics match.

**Outside this boundary**
- Retail barcode workflow and retail-specific stock policy.
- F&B recipe composition and ingredient-consumption policy.
- Service duration, appointment availability, or staff scheduling.

### 3.6 Order

**Candidate ownership**
- Shared order identity and order-line concepts where semantics are common.
- Common order commands, queries, and lifecycle invariants.
- Commercial transaction references and immutable snapshots needed to preserve the order record.

**Does not own**
- Payment attempt/settlement lifecycle.
- Kitchen preparation lifecycle.
- Inventory policy or stock ledger.
- Service appointment scheduling.

**Required lifecycle separation**

Order status, payment status, fulfillment status, kitchen/preparation status, and synchronization status are separate dimensions when their invariants differ. A single status field must not be overloaded to represent unrelated lifecycles.

**Cross-date boundary principle (owner-approved direction, 2026-11-05)**
- An Order must retain its identity and originating Business Date once assigned under the Store policy; a later payment or fulfillment event must not silently reassign the Order to a new Business Date.
- Order creation time, Business Date attribution, payment event time, and fulfillment time are distinct facts where their semantics differ.
- Open orders may cross a Business Date transition. Their continuation, transfer between registers or employees, and eventual completion must preserve traceability and must not require the entire Store or all registers to stop.

### 3.7 Payment

**Candidate ownership**
- Payment attempts and payment records.
- Payment allocations, including split and partial payments.
- Payment method references and payment lifecycle.
- Refund relationships, reversals, settlement references, and idempotency contracts.

**Does not own**
- Order lifecycle.
- Cash drawer accountability or cash-session reconciliation.
- External provider transport implementation.

**Required concerns**
- Partial and split payment.
- Retry and idempotency behavior.
- Gateway/provider references.
- Settlement and refund allocation.
- Rounding and currency precision.
- Failure, reversal, and reconciliation behavior.

The current V9 schema has payment summary fields on `tbl_orders`, but no dedicated payment-record table. The target Payment domain therefore remains a conceptual boundary requiring detailed design and a separately reviewed migration strategy.

**Cross-date boundary principle (owner-approved direction, 2026-11-05)**
- Payment owns payment attempts, payment events, and their financial lifecycle; it does not own the Store's Business Date policy.
- Payment event time, provider capture/settlement time, and server receipt time may differ and must not be collapsed into one timestamp.
- Payment events may occur on a different Business Date from the originating Order. The relationship to the original Order and the relevant event history must be preserved.
- A refund or reversal is a separately recorded financial event linked to the original payment; it must not silently rewrite the original sale or payment history.

### 3.8 Inventory

**Candidate ownership**
- Shared stock balances and stock movement semantics.
- Stock ledger and inventory integrity.
- Common reservation, adjustment, transfer, and reconciliation primitives where applicable.

**Does not own**
- The vertical-specific trigger or timing of stock consumption.
- Recipe/BOM policy.
- Retail checkout/return policy.

**Required concerns**
- Movement type/reason and source reference.
- Actor and tenant/store/location scope.
- Quantity precision and unit conversion.
- Concurrency and balance integrity.
- Waste, correction, transfer, reservation, and reconciliation.
- Reversal/restoration behavior after voids or refunds.

Core Inventory may own shared movement semantics. Retail and F&B retain their own policies for when and why those movements occur.

### 3.9 Cash

**Owner-approved high-level boundary (2026-11-05):** Cash is a distinct Core domain, separate from Employee Shift. The technical design of its aggregates, state transitions, persistence, and integration contracts is delegated for detailed architecture design; this approval does not finalize tables, APIs, or implementation.

**Candidate ownership**
- Cash drawer / cash point references and cash accountability records.
- Cash sessions and their open, handover, close, and reconciliation lifecycle.
- Cash movements, expected versus actual balances, variances, and controlled corrections.
- Handover records identifying the outgoing and incoming responsible actors, amounts, timestamps, and acknowledgements.
- Shared cash-management contracts that can be configured for different business operating models.

**Must remain distinct from**
- Employee Shift and staff responsibility / scheduled working time.
- Payment processor settlement.
- Store operating session and business date.
- Business-specific operational policy that determines when cash is collected, counted, transferred, or reconciled.

**Cross-business operating principles**
- Employee Shift and Cash Session are separate lifecycles. A shift may be associated with one or more cash sessions when operationally justified; the system must not assume that every break, clock-time boundary, or store closing automatically creates a new cash session.
- A cash drawer must not have conflicting active sessions. The exact scope of this invariant (for example, drawer, register, or another cash point) must be finalized in detailed design.
- A shift change can be handled through a controlled handover: record the outgoing responsibility, count/declare cash according to policy, record the incoming responsibility and acknowledgement, and preserve the audit trail.
- A cash session may be closed with reconciliation or transitioned through an approved handover procedure, depending on the operating policy. Handover must not silently transfer accountability or erase a variance.
- Closing a cash session does not inherently require the whole store to close. An employee should be able to complete the assigned cash handover/closing procedure and finish their shift, subject to the employer's scheduled work process.
- Small businesses may use a simpler single-operator workflow; larger businesses may require supervisor approval, dual acknowledgement, multiple drawers/registers, and stricter reconciliation.
- Vertical modules may configure operational procedures, but shared cash integrity, actor attribution, tenant/store scope, and audit requirements remain enforced by Core.

The current V9 schema stores several cash totals and balance fields on `tbl_shifts`. This physical coupling does not prove that Employee Shift and Cash Session are the same domain lifecycle, and it does not constrain the target design to preserve that coupling.

**Additional lifecycle boundary principles (owner-approved direction, 2026-11-05)**
- Cash Session has its own lifecycle and must not be opened, closed, or finalized solely because an Employee Shift or Business Date changes.
- Cash Session closure and cash reconciliation are separate concerns. A session may be operationally closed while its reconciliation remains pending, provided the operating policy permits this and the outstanding accountability remains visible and assigned.
- A completed handover must explicitly record the outgoing and incoming responsible actors and the acknowledgement required by policy. It must not silently erase an unresolved variance or transfer responsibility without evidence.
- Business Date finalization may evaluate outstanding cash sessions and reconciliations, but it does not own or rewrite their lifecycle. Any permitted exception must remain visible and attributable.
- Exact cash-point/register scope, concurrent-session constraints, and the detailed state machine remain subjects for the dedicated operational lifecycle design; this catalog does not finalize their persistence or API representation.

### 3.10 Audit

**Candidate ownership**
- Durable audit records.
- Actor, action, target, scope, time, and correlation attribution.
- Audit contracts and access semantics.

**Does not own**
- The business operation or its state transition.
- Authorization decisions themselves.
- Arbitrary application logging or telemetry.

Domain modules remain responsible for identifying meaningful business facts and emitting them through approved audit contracts. Audit storage and audit access must preserve scope and integrity.

### 3.11 Business Calendar

**Status:** Core bounded-context ownership direction approved by Owner (2026-11-05); detailed domain design remains proposed.

Business Calendar owns Business Date Policy versions, Business Date Period identity and lifecycle, deterministic date resolution, boundary calculation, transition history, idempotent activation, catch-up, and the shared contract through which consuming domains obtain Business Date attribution.

Store Domain remains authoritative for Store identity, IANA timezone, operating mode, and Store configuration versions. Business Calendar owns the Business Date Policy itself and binds each effective policy version to the exact Store configuration/timezone version used. The user interface may present Business Date settings within Store settings, but UI placement does not transfer policy ownership to Store Domain. Consuming domains select and own the semantics of their business-event instant; Business Calendar applies the common policy and resolves that instant to a persisted period.

Business Calendar enforces its own period and policy invariants; it does not own authorization decisions (Authorization), durable audit-record storage (Audit), report generation, Store opening/closing, Register Session, Employee Shift, Cash Session, Order/Payment lifecycle, provider settlement, accounting treatment, or Financial Finalization.

Business Date is Store-scoped and is not necessarily the Store's local Calendar Date. Operating Mode and opening hours do not determine Business Date. A Business Date Period becoming ENDED does not imply that other lifecycles have closed or that financial finalization is complete. A period has an immutable period ID and Store-scoped sequence; its LocalDate label is a reporting attribute, not by itself a globally unique identity. Period intervals, rather than a fresh calculation from the current Store settings, are the authoritative basis for resolving events once materialized.

The domain boundary is approved at principle level. Exact policy activation, DST resolution, event-specific attribution, offline trust, persistence, API, concurrency, and verification rules are elaborated in Documents 04, 05, 06, 09, and 10; they are not duplicated here.

## 4. Business-vertical domains

Business modules own workflows and policies that exist because a particular business vertical operates differently. They may use approved Core and Platform contracts, but Core must not depend on a vertical.

### 4.1 Retail

**Candidate subdomains**
- Retail checkout and sale policy.
- Barcode/scanning workflow.
- Returns and exchanges.
- Serial, lot, and expiry handling where required.
- Retail-specific inventory triggers and stock policy.
- Retail promotions and price rules where not shared.

Retail should reuse Core catalog, order, payment, and inventory contracts only where their semantics are genuinely common.

### 4.2 F&B

**Candidate subdomains**
- Zones and tables.
- Reservations and dining-session workflow.
- Kitchen stations and ticket routing.
- Kitchen display and preparation lifecycle.
- Recipe/BOM and ingredient consumption.
- Food-specific fulfillment.
- Dine-in, takeaway, and delivery policies.

KDS and kitchen state are not universal POS requirements. A retail order must not require kitchen states. Recipe and ingredient-consumption policy remains F&B-owned even if it invokes shared Inventory movement contracts.

### 4.3 Service

**Candidate subdomains**
- Appointment and booking.
- Availability and scheduling.
- Staff/service assignment.
- Service delivery and completion.
- Service-specific cancellation and rescheduling policy.

Service scheduling must not be forced into kitchen or retail inventory models. Whether a service booking creates a Core Order, a service-specific commercial contract, or both is an unresolved design decision.

## 5. Platform domains

Platform owns SaaS product configuration and entitlement concepts. It does not replace Core identity/authorization or vertical business policy.

### 5.1 Business Profile

**Candidate ownership**
- Declared business type/profile.
- Product setup metadata associated with the tenant or store, as decided by product policy.

Business type selection does not itself grant permissions or prove that a feature is enabled.

### 5.2 Capability

**Candidate ownership**
- Product capability catalog.
- Capability availability/evaluation for a tenant or store.
- Capability dependencies and compatibility rules, if required.

Examples are illustrative only: `TABLE_MANAGEMENT`, `KDS`, `MULTI_STATION`, and `ADVANCED_REPORTING`.

A capability is product availability, not a user authorization grant.

### 5.3 Subscription

**Candidate ownership**
- Plan/package definitions.
- Subscription lifecycle and assignment.
- Entitlement sources and effective plan state.
- Plan changes, renewal, suspension, and cancellation rules.

Billing-provider integration may be deferred. A plan code or platform permission alone is not a complete subscription/billing domain.

### 5.4 Configuration

**Candidate ownership**
- Validated tenant/store configuration.
- Configuration schema and supported values.
- Explicit inheritance, override, and precedence rules.

Configuration must not become an untyped key/value dumping ground for critical business policy. Domain invariants remain owned by their respective domains.

## 6. Lifecycle and ownership decision register

The following table deliberately distinguishes candidate ownership from unresolved decisions. These entries are not approved implementation assignments.

| Lifecycle / concept | Candidate owner | Must remain distinct from | Status / open decision |
|---|---|---|---|
| Tenant lifecycle | Core / Tenant | Store lifecycle | Candidate boundary |
| Store lifecycle | Core / Store | Actual Store Session | Candidate boundary |
| Store Operating Mode / policy | Core / Store semantics; configuration mechanism through approved Platform contracts where applicable | Business Type, Store lifecycle, Store Session | High-level direction approved: Store-level Scheduled/Continuous mode; detailed inheritance and policy schema remain open |
| Actual Store Session | No domain assigned; optional candidate only | Store lifecycle, Business Date, Register Session, Employee Shift, Cash Session | Explicitly deferred as a mandatory Core domain. Introduce only after a distinct store-wide use case, owner, lifecycle, invariants, and independent value are demonstrated |
| Business Date period and transition | Core / Business Calendar (owner-approved high-level boundary) | Calendar Date, Store lifecycle, Register Session, Employee Shift, Cash Session | Business Calendar ownership approved by Owner on 2026-11-05; detailed policy activation, cutoff rules, attribution, and transition mechanics remain subject to domain design |
| Register Session | Register/Terminal operational boundary (not yet assigned) | Authentication session, Employee Shift, Cash Session, Business Date | Must remain an independent lifecycle; domain/module ownership and device/register cardinality remain open |
| Identity lifecycle | Core / Identity | Authentication session, membership | Candidate boundary |
| Authentication session | Identity/security boundary; technical implementation in Infrastructure | POS Session, Employee Shift | Define session scope and lifecycle |
| Terminal / POS Session | Terminal/POS domain (not yet assigned) | Authentication session, Idle Lock | Decide whether this is a domain/module |
| Employee Shift | Workforce/operations domain (not yet assigned) | Cash Session, Store Session | Define responsibility, actor, and closure rules |
| Cash Session | Core / Cash (owner-approved high-level boundary) | Employee Shift, Register Session, Business Date, payment settlement | Separate lifecycle approved on 2026-11-05; closure and reconciliation are distinct concerns; detailed aggregate, cash-point scope, cardinality, handover, and reconciliation rules delegated to detailed design |
| Order | Core / Order | Payment, preparation, fulfillment | Candidate boundary |
| Payment | Core / Payment | Order status, cash accountability, Business Date policy | Target domain; payment event dates and settlement history remain distinct from Order attribution and Store Business Date policy |
| Refund / reversal | Payment (candidate) with Order/Inventory/Cash effects by contract | Void, expense, cash adjustment | Define separate operation semantics |
| Kitchen preparation | Business / F&B | Order status, customer fulfillment | Candidate boundary |
| Customer fulfillment | Vertical policy with shared contract if semantics match | Kitchen status | Define common contract and vertical-specific states |
| Stock movement | Core / Inventory | Order lifecycle | Candidate boundary; verticals own triggers |
| Pricing / commercial calculation | Core / Pricing (owner-approved high-level boundary) | Catalog price, order snapshot, payment | High-level ownership approved by owner on 2026-11-05; detailed policy scope, calculation lifecycle, and vertical-specific rules remain to be designed |
| Tax, discount, service charge, rounding | Core / Pricing owns the shared commercial-pricing boundary; detailed policy ownership and execution rules remain subject to domain design | Authorization, payment, order status, accounting/tax treatment | Pricing domain ownership approved at high level on 2026-11-05. Do not infer that every tax, discount, service-charge, or rounding rule is universally owned or calculated by one component: jurisdictional requirements, vertical workflows, tender-specific rounding, employee gratuity treatment, and accounting/reporting treatment require explicit contracts and policy ownership during detailed design |
| Procurement / supplier / receiving | Core / Procurement (owner-approved high-level boundary) | Inventory movement, expense, accounts payable | High-level ownership approved by owner on 2026-11-05; shared lifecycle contracts and vertical-specific workflows remain to be designed |
| Financial period finalization | Application-level Period Finalization Coordinator for orchestration; domain-owned readiness and facts; reporting/snapshot ownership must be explicitly assigned before implementation | Business Date transition, Cash Session reconciliation, Payment settlement, Order lifecycle | Owner-approved coordination pattern. Coordinator does not own or mutate source-domain facts; accounting/ledger scope and immutable snapshot ownership remain gated design decisions |
| Audit record | Core / Audit (candidate) | Domain state and application telemetry | Candidate boundary |

No unresolved lifecycle in this table should be implemented solely because it appears in the catalog. The relevant domain design must settle its owner, state transitions, invariants, data ownership, and contracts first.

## 7. Domain interaction examples

The flows below show collaboration, not a mandatory universal sequence. Exact ordering, atomicity, and optional steps depend on approved business policy.

### 7.1 F&B order

```text
F&B Order Intake
  → Core Order
  → Core Pricing / commercial calculation (high-level domain ownership approved; detailed policy rules remain subject to design)
  → Payment according to channel/store policy
  → F&B Kitchen Ticket and Preparation
  → F&B Fulfillment
  → Core Inventory movement through F&B consumption policy
  → Audit facts
```

Payment does not universally have to precede kitchen preparation, nor does preparation universally have to precede payment. The selected workflow must define valid transitions and failure/recovery behavior.

### 7.2 Retail sale

```text
Retail Checkout
  → Core Order
  → Core Pricing / commercial calculation (high-level domain ownership approved; detailed policy rules remain subject to design)
  → Payment according to retail policy
  → Retail inventory trigger
  → Core Inventory movement / ledger
  → Receipt and fulfillment
  → Audit facts
```

The timing of stock reservation, deduction, and restoration must be specified by retail policy and coordinated with the relevant transaction boundary.

### 7.3 Service booking

```text
Service Booking
  → Service Availability / Appointment
  → Commercial commitment (Core Order or service-specific contract; decision open)
  → Payment policy
  → Service delivery / completion
  → Audit facts
```

Do not assume that every appointment is immediately a paid order or that every service must use the same fulfillment states as Retail or F&B.

### 7.4 Store operations across a Business Date transition

```text
Store Operating Policy (Store timezone + effective Business Date rule)
  → Business Date period/transition
  → Order keeps its originating Business Date
  → Payment records its own event/capture/settlement times
  → Register Session, Employee Shift, and Cash Session continue or end
    according to their own lifecycle and applicable operating policy
  → Cash reconciliation and financial finalization are evaluated separately
  → Audit facts preserve actor, scope, occurrence, and correlation
```

This is a boundary illustration, not a universal transaction sequence. A Business Date transition does not automatically close the Store, Register Session, Employee Shift, Cash Session, or open Orders. The detailed state machine, exception handling, recovery, and report behavior belong in the dedicated Operational Lifecycle Specification.

## 8. Domain design readiness criteria

A domain is ready for detailed design or implementation only when:

1. Its purpose, owner, and non-responsibilities are explicit.
2. Its aggregates, state transitions, and invariants are documented.
3. Its data ownership and tenant/store scope are explicit.
4. Inbound and outbound contracts are defined.
5. Allowed dependencies comply with Document 04.
6. Transaction boundaries and concurrency behavior are understood.
7. Failure, retry, idempotency, and recovery behavior are defined where applicable.
8. Security and authorization requirements are explicit.
9. Audit and observability requirements are identified.
10. Verification evidence and acceptance criteria are agreed.
11. Required product decisions have explicit owner approval.
12. Persistence and migration impact is reviewed under Document 05.

## 9. Current V9 physical-schema mapping

This section records the physical tables present in the owner-confirmed V9 SQL artifact. It is a **schema inventory**, not a target domain map and not evidence that the running application fully implements these domains.

| Current concern | V9 physical tables | What this does and does not establish |
|---|---|---|
| Tenant and store | `tbl_tenants`, `tbl_stores` | Tenant/store records exist in the SQL artifact; full lifecycle policy is not established by table presence |
| Global identity and store membership | `tbl_users`, `tbl_store_memberships`, `tbl_account_tokens` | Global users, store memberships, and account tokens are represented |
| Store policy and settings | `tbl_store_policies`, `tbl_settings` | Store-level policy/settings storage exists; it does not by itself define a complete configuration domain |
| Catalog | `tbl_category`, `tbl_items` | Store-scoped categories/items are represented |
| Employee shift and numbering | `tbl_shifts`, `tbl_order_counters` | Shift and per-store/business-date numbering records exist; `tbl_shifts` also contains cash totals/balances |
| Order and line snapshots | `tbl_orders`, `tbl_order_items` | Order, payment summary fields, fulfillment fields, line snapshots, and kitchen/void fields are stored together |
| Expenses | `tbl_expenses` | Store/shift-linked expense records exist; this alone does not define a full Cash or Accounts Payable domain |
| Inventory and recipes | `tbl_stock_ledger`, `tbl_recipes` | Stock ledger and item-to-ingredient recipe relationships are represented |
| Sensitive-action approval | `tbl_approvals` | Approval requests for selected sensitive actions are represented |
| Store audit | `tbl_audit_logs` | Store-scoped audit records are represented |
| Platform membership and authorization | `tbl_platform_memberships`, `tbl_platform_permissions`, `tbl_platform_membership_permissions` | Internal platform roles/memberships and permissions are represented; this is not the tenant/store capability model |
| Platform audit | `tbl_platform_audit_logs` | Platform-level audit records are represented |
| Authentication sessions | `tbl_auth_sessions`, `tbl_auth_refresh_tokens` | Authentication session and refresh-token records are represented |

### 9.1 Database evolution and schema-growth principle

The V9 SQL artifact is a snapshot of the currently documented physical schema, not a permanent limit on the future database structure. The target database is expected to evolve as approved domain designs are translated into implementation and as validated product requirements emerge.

Accordingly:

- The current table inventory describes what exists in the referenced V9 SQL artifact at the time of this review. It must not be interpreted as a complete list of every table the final product will ever need.
- New tables, columns, relationships, indexes, constraints, or other persistence structures may be introduced when a clearly identified domain requirement justifies them.
- A new table is not required merely because a new domain name or package is introduced. Persistence should be designed around explicit ownership, lifecycle, invariants, query needs, and data integrity.
- Every proposed schema change must be assessed for tenant/store isolation, referential integrity, consistency with domain boundaries, security, auditability, concurrency, performance, and operational impact.
- Schema changes must follow the migration, compatibility, backup/recovery, and deployment controls defined by Document 05 and the approved implementation roadmap. Fresh-install schema changes must not be confused with safe upgrades of an existing database.
- When the physical schema changes, this document's V9 inventory and any related schema evidence must be updated or superseded with a clearly identified schema version and review date.

**Guiding principle:** the database should evolve deliberately to support approved product and domain requirements. The architecture must not be constrained indefinitely by the current V9 table inventory, but database growth must also not become uncontrolled or speculative.

### 9.2 Important V9 modeling observations

- **Payment:** V9 has no dedicated payment-attempt/payment-record table. `tbl_orders` contains `payment_status` and `payment_method` summary fields. A distinct Payment domain and any new payment tables remain target design work requiring an explicit migration plan.
- **Subscription and capability:** `tbl_tenants` contains a `plan_code`, and the platform permission seed includes plan/subscription-related permission codes. However, this SQL artifact does not define dedicated plan catalog, subscription lifecycle, invoice, or tenant/store capability-entitlement tables. Do not treat those SaaS domains as fully implemented based on a scalar plan code or permission names.
- **Order, kitchen, and fulfillment:** `tbl_orders` contains order, payment-summary, and fulfillment fields. `tbl_order_items` contains item/price/cost/discount/service/tax/modifier snapshots plus kitchen and void fields. This physical grouping does not settle target lifecycle ownership between Order, F&B preparation, and customer fulfillment.
- **Shift and cash:** `tbl_shifts` contains employee/store shift fields together with opening balance, sales totals, expense totals, expected balance, actual balance, and variance. The artifact has no separate `tbl_cash_sessions` table. This is a current schema coupling, not proof that Shift and Cash Session must remain one target domain.
- **Recipe ingredients:** `tbl_recipes` references `tbl_items` through `ingredient_item_id`. The artifact does not define a separate ingredient master table.
- **Identity and authorization:** `tbl_users` is global; store roles are held on `tbl_store_memberships`. Platform membership/permission tables are separate from store membership roles. This does not by itself define the complete future role/permission/capability model.
- **Pricing:** order and line tables store several monetary snapshots, while store settings contain tax/service rates. This does not establish a complete pricing policy owner, inheritance model, or calculation lifecycle.
- **Audit:** store audit and platform audit are separate physical tables. Their retention, access, completeness, and application-level enforcement require separate verification.

The complete column, key, enum, index, foreign-key, and constraint inventory must remain tied to the SQL artifact and be verified against the intended live/deployment databases before schema-changing work. A fresh-install SQL artifact is not, by itself, proof of upgrade safety or production parity.

## 10. Review questions requiring explicit owner decisions

The following questions must be resolved in the relevant product/domain design before the affected implementation phase:

1. What is the authoritative scope of Business Profile: tenant, store, or both with explicit inheritance?
2. Can a tenant operate multiple business verticals across its stores, or is business type fixed at tenant scope?
3. Are capabilities enabled at tenant scope, store scope, or both with defined inheritance and override rules?
4. Store Session, Register Session, and Terminal/POS Session must remain distinct concepts. The need and ownership of an explicit Store Session, and the domain/module ownership and lifecycle of Register/Terminal sessions, remain open. Employee Shift and Cash Session are distinct lifecycles; their detailed relationship must not conflate work time, device use, and cash accountability.
5. **High-level decision recorded:** Pricing is a distinct Core domain. Detailed ownership boundaries for base/catalog prices, price lists, tax, discount, service charge, rounding, effective dates, and vertical-specific policies remain to be designed.
6. Does Service booking create a Core Order, a service-specific commercial contract, or a linked combination?
7. **High-level decision recorded:** Procurement is a distinct Core domain. Its shared supplier/purchasing/receiving contracts, vertical-specific workflows, and any accounts-payable boundary remain to be designed.
8. Which concepts require tenant-level data without a store, and how are they protected from cross-tenant access?
9. Which Store operating-policy settings require tenant defaults, Store overrides, effective dates, or capability/plan constraints?
10. What exact rules assign Business Date to orders and late-arriving/offline events, and which operational or financial conditions must be satisfied before a period can be finalized?

These questions are intentionally visible. They must not be answered by assuming that the current schema or package tree already encodes the desired product policy.

### 10.1 Financial period finalization boundary

Financial finalization is initially an application-level orchestration use case, not a new Core domain by default. A `Period Finalization Coordinator` may collect readiness and exception information through explicit read-only/domain contracts, apply the approved finalization policy, and coordinate creation of a finalization run. It must not directly query or mutate another domain's repositories, rewrite Order/Payment/Cash/Inventory facts, or become the owner of accounting calculations that belong elsewhere.

The coordinator must distinguish the operational Business Date from a financial reporting period. They may be aligned by policy, but they are not assumed to be one-to-one. Each participating domain remains authoritative for its own facts and readiness. Readiness must expose its scope, source revision/watermark or equivalent consistency reference, evaluation time, policy context, and unresolved exceptions. Unknown or stale readiness is not equivalent to READY.

The finalization process must be idempotent, retryable, attributable, and auditable. A finalization attempt must have a stable identity; duplicate requests must not create duplicate final snapshots or postings. A finalized result is immutable through ordinary operations. Late-arriving events and corrections must be linked adjustments/supplementary records, not silent edits. The initial coordinator is not a general-purpose workflow engine or a substitute for a ledger. If ZiroPOS later requires accounting journals, chart of accounts, statutory close, accruals, or cross-period financial controls, evaluate a dedicated Finance/Financial Close domain through a separate owner decision.

Before implementation, explicitly assign ownership of finalization-run metadata, immutable report snapshot, period identity, source readiness contracts, and adjustment records. This document does not assume that the coordinator owns all of those data sets.

### 10.2 Store Session qualification gate

Store Session remains an optional concept, not a mandatory Core domain. It may be introduced only when a concrete store-wide operational lifecycle exists that cannot be represented correctly by Store lifecycle/configuration, Business Date, Register Session, Employee Shift, and Cash Session.

A proposal for Store Session must demonstrate: (1) a store-wide resource or operational responsibility whose state is independent of the other lifecycles; (2) a clear owner and accountable actor/system actor; (3) explicit start, suspend, resume, close, and exceptional-recovery semantics as applicable; (4) invariants that cannot be enforced by existing lifecycle owners; (5) meaningful behavior for both Scheduled and Continuous modes; (6) tenant/store authorization and audit requirements; and (7) evidence that the concept reduces ambiguity rather than adding a second representation of 'store open'.

Examples worth evaluating—not approved requirements—include a site-wide controlled operating window spanning multiple registers, a premises-level safety/lockdown state, or a coordinated store-wide service activation that must be tracked independently of Business Date. Each example must still be checked against Store lifecycle, facilities/access management, and configuration ownership before creating a domain.

Do not create Store Session merely to represent opening hours, a Business Date, a daily Z-report, a register session, employee attendance, or a cash session. Do not require every Store or vertical to open/close one. If no qualifying use case is demonstrated, omit the domain and keep the existing independent lifecycles.

---

## 11. External POS product documentation considered

The following official product documentation was reviewed as external evidence for the domain-boundary discussion. It documents product behavior and configuration in specific vendor systems; it is not a universal industry standard and does not, by itself, determine ZiroPOS domain ownership.

- **Oracle MICROS Simphony — Start of Day:** documents a configurable Business Date transition and explains how an operational business day differs from a calendar day. This supports treating Business Date as an explicit operational concept rather than deriving it blindly from midnight calendar boundaries.  
  https://docs.oracle.com/en/industries/food-beverage/simphony/19.8/simcg/c_reset_totals_sod.htm
- **Oracle MICROS Simphony — Start of Business Day:** describes operational business-day boundaries that may begin at times such as 3:00 a.m. or 4:00 a.m., distinct from the calendar day.  
  https://docs.oracle.com/en/industries/food-beverage/simphony/simcg/c_cruise_sod.htm
- **Toast — Check Reporting Data API:** exposes `startBusinessDate` and `endBusinessDate` as explicit reporting dimensions, represented as `YYYYMMDD`.  
  https://doc.toasttab.com/openapi/analytics/tag/Data-definitions/schema/CheckReportingDataRequest/
- **Toast — Accounting Reports Overview:** presents Sales Summary, Taxes, Payment Summary, and Service Charges as distinct report areas.  
  https://support.toasttab.com/en/article/Accounting-Reports-Overview?lang=en_US
- **Toast — Service Charges and Mandatory Gratuity:** distinguishes employer-kept service charges from mandatory gratuity and documents their different treatment in POS configuration, reporting, and payroll.  
  https://support.toasttab.com/en/article/Mandatory-Gratuity-and-Service-Charges-in-Toast-POS-and-Payroll
- **Odoo — POS Pricing Features:** documents pricelists and price rules separately from cash rounding configuration, including the option to apply cash rounding only to cash payment methods.  
  https://www.odoo.com/documentation/19.0/applications/sales/point_of_sale/pricing.html
- **Odoo — Flexible Taxes / Fiscal Positions:** documents POS tax selection and fiscal-position rules that adapt taxes according to customer/location/business context.  
  https://www.odoo.com/documentation/18.0/applications/sales/point_of_sale/pricing/fiscal_position.html

**Architectural interpretation for ZiroPOS:** these examples support the need to model Business Date explicitly and to preserve distinct commercial, tax, service-charge, and rounding semantics. They do not establish that every vendor uses the same internal bounded contexts, nor do they settle ZiroPOS jurisdictional, vertical, accounting, or implementation ownership. ZiroPOS retains the Owner-approved Core Pricing boundary while leaving detailed policy boundaries and execution contracts open for dedicated design.

---

## Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.2 | 2026-11-05 | Recorded owner approval of Cash as a distinct Core domain separate from Employee Shift; added cross-business cash-session, handover, and reconciliation principles with detailed technical design delegated; retained unresolved Store/Terminal session questions | PROPOSED — partial decisions approved; full catalog pending owner review |
| 1.3 | 2026-11-05 | Corrected document version metadata; clarified Store operating configuration, Business Date, Order/Payment cross-date boundaries, Cash Session versus reconciliation, Register/Store Session distinctions, and financial-finalization ownership as an open boundary; recorded owner-approved operational lifecycle direction without importing detailed state machines | PROPOSED — partial decisions approved; full catalog pending owner review |
| 1.4 | 2026-11-05 | Recorded owner-approved transaction/event coordination principles; defined application-level Period Finalization Coordinator boundaries and qualification gates; strengthened Store Session as optional and evidence-gated rather than mandatory Core | PROPOSED — partial decisions approved; full catalog pending owner review |
| 1.5 | 2026-11-05 | Added Business Calendar as a candidate Core bounded context and clarified Store configuration ownership, Business Date period identity, attribution, and lifecycle separation; detailed policy remains proposed and awaits owner approval | PROPOSED — partial decisions approved; full catalog pending owner review |
| 1.6 | 2026-11-05 | Recorded Owner approval of Business Calendar ownership principles; clarified the boundary between Store timezone/configuration, Business Date Policy ownership, Authorization/Audit responsibilities, and the role of persisted period intervals; detailed lifecycle and technical rules remain in their owning documents | PROPOSED — partial decisions approved; full catalog pending owner review |
| 1.7 | 2026-11-05 | Aligned the Business Date decision register with approved Business Calendar ownership; clarified that Core Pricing owns the high-level commercial boundary while detailed tax/discount/service-charge/rounding policies remain open; aligned F&B and Retail interaction examples; recorded official POS vendor documentation considered and its evidentiary limits | PROPOSED — partial decisions approved; full catalog pending owner review |
| 1.8 | 2026-11-05 | Corrected the ordering of V9 schema observations and database-evolution principles; no domain ownership or technical policy decision changed | PROPOSED — partial decisions approved; full catalog pending owner review |

## Owner approval

**Current status:** PROPOSED — Partial owner decisions recorded; the complete domain catalog remains pending explicit owner approval.

**Owner decisions recorded:**
- **2026-11-05 — APPROVED (high-level operating direction):** Scheduled and Continuous are Store-level operating modes, not separate Business Types or separate systems. The same Core operational foundation must support both, including across retail, F&B, cafe, and other supported verticals. Store timezone and Business Date policy are Store-specific; detailed policy inheritance and date-assignment rules remain subject to domain design.
- **2026-11-05 — APPROVED (lifecycle separation direction):** Business Date transition must not automatically close Store operations, Register Session, Employee Shift, Cash Session, or open Orders. Register rolling close and deferred reconciliation must be supported where the operating policy permits. Order origin attribution, payment event dates, and financial settlement dates must remain distinguishable.
- **2026-11-05 — APPROVED (financial integrity direction):** Finalized financial periods must not be silently edited or reopened for ordinary corrections. Late events and corrections must be represented through traceable adjustment or supplementary records, subject to detailed approval and reporting design.
- **2026-11-05 — APPROVED:** Pricing is a distinct Core domain at the high-level ownership/boundary level. Detailed pricing policies, calculation lifecycle, and vertical-specific rules remain subject to domain design.
- **2026-11-05 — APPROVED:** Procurement is a distinct Core domain at the high-level ownership/boundary level. Shared purchasing/receiving contracts and vertical-specific workflows remain subject to domain design.
- **2026-11-05 — APPROVED:** Cash is a distinct Core domain, with Cash Session treated as a lifecycle separate from Employee Shift. The owner delegated detailed technical design to the architecture lead, with the requirement that the resulting model be mature, flexible, and applicable across supported business types without conflicting with real operational workflows. This does not approve a final database schema, API, or implementation.
- **Still open for detailed design:** exact Cash Drawer/register/cash-point scope, Employee Shift-to-Cash Session cardinality, session opening/closing and handover state transitions, reconciliation rules, supervisor controls, and vertical-specific configuration.
- **2026-11-05 — APPROVED (coordination direction, ADR-0011):** Domain/data ownership is distinct from transaction ownership and process orchestration; short local atomic use cases may coordinate approved module contracts without cross-module repository access; long-running workflows require durable process state and recovery rather than a giant transaction. Use an outbox/equivalent only where durable asynchronous delivery is required, with idempotent consumers.
- **2026-11-05 — APPROVED (Business Date and Cash Handover ownership direction, ADR-0011):** Business Date transition has a narrow boundary and does not close independent lifecycles; Cash owns and atomically records handover/accountability transfer.
- **2026-11-05 — APPROVED (Financial finalization coordination direction, ADR-0011):** Start with an application-level Period Finalization Coordinator using domain-owned readiness contracts; it does not own source-domain facts or act as a ledger. Snapshot/run/period/adjustment ownership and finalization policy remain unresolved before implementation.
- **2026-11-05 — APPROVED (Store Session direction, ADR-0011):** Store Session is optional and evidence-gated, not a mandatory Core domain. It may be introduced only for a distinct store-wide lifecycle with independent owner, invariants, state transitions, and value that cannot be represented by existing lifecycles.
- **Still unresolved product/domain questions:** Terminal/POS Session ownership and lifecycle; the exact necessity, owner, and lifecycle of Store Session remain open only if a qualifying use case is later demonstrated.

These partial approvals do not claim that the current source code or V9 database already implements the target boundaries, and do not authorize package migration, schema changes, or implementation work outside the approved roadmap. The database-evolution principle records that future schema growth is expected when justified by approved requirements and controlled through Document 05 and the roadmap.

**Full document approval date:** Pending.
