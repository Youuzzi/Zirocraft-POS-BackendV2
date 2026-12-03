# ZiroPOS --- Open Architecture Decisions

**Document ID:** ZP-GOV-OAD-REG-001\
**Status:** OPEN --- Requires product owner and technical review

------------------------------------------------------------------------

## Purpose

This register contains unresolved questions that must be answered before
the affected implementation phase. An unresolved question is not
permission for an AI agent or developer to invent a default.

For each item, record an owner, deadline/phase, decision, rationale, and
ADR reference.

**Historical-reference clarification (2026-11-06):** R-01 through R-05 are CLOSED. Legacy `AC*` identifiers and the former roadmap G-C/CG gate concept are archival only; they are not current acceptance criteria or standing gates. Phase references that remain in individual `Blocks` fields are explicit current-roadmap scope references and must be read from the relevant OAD entry, not inferred from legacy AC numbering. No OAD status is changed by this clarification.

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

**Status:** OPEN — decision brief prepared; owner decision required.

**Question:** Is business vertical selected once per Tenant, configured
per Store, or may a Tenant operate multiple verticals across its Stores?
May one Store operate multiple verticals concurrently?

**Current recommendation (ZP-REBUILD-018, 2026-12-02; not owner-approved):**
Allow a Tenant to operate multiple business verticals across its Stores,
with one primary vertical per Store for the initial product model.
Keep the Tenant-scoped Business Profile (organization identity) separate
from Store vertical selection and Store operating configuration. Defer
multiple concurrent verticals within one Store until a concrete use case
and explicit cross-workflow invariants are approved.

**Why it matters:** Affects Business Profile ownership, Store context,
vertical workflow routing, catalog semantics, reporting attribution,
capability evaluation, and later plan rules.

**Blocks:** Business Profile and vertical-scope finalization, Store
vertical assignment design, and capability-aware vertical activation.
It does not approve schema, API, entitlement, catalog, or runtime changes.
OAD-001 and OAD-003 remain separate dependencies.

### OAD-003 --- Plan and Capability Scope

**Status:** OPEN — decision brief prepared; owner decision required.

**Question:** Is the commercial subscription owned by the Tenant, each
Store independently, or by a Tenant with layered Store entitlements?
Which capabilities and limits are Tenant-wide, Store-scoped, or pooled?
Under what rules may a Store override an inherited Tenant default?

**Current recommendation (ZP-REBUILD-019, 2026-12-02; not owner-approved):**
Anchor the commercial subscription to the Tenant. Tenant entitlements
provide the inherited baseline and contracted ceiling for eligible Stores.
Allow Store-specific grants, opt-outs, restrictions, and allocations only
where the capability and plan explicitly support Store scope. A Store
must never exceed the Tenant's contracted ceiling. Each capability and
quota must declare its scope and effective-resolution rules.

**Why it matters:** Determines subscription ownership, entitlement
inheritance, Store add-ons, pooled/per-Store quota semantics, effective
capability evaluation, lifecycle handling, and persistence design.

**Blocks:** Capability and subscription entitlement persistence,
effective capability resolution, Store-level add-on/override policy,
and quota enforcement design. OAD-020 separately governs billing scope.
No schema, API, billing, or runtime behavior is approved by this brief.

### OAD-004 --- Role Assignment Scope

**Question:** Are roles assigned globally within a tenant, per store,
per terminal, or through multiple scopes?

**Why it matters:** Determines user assignment model and effective
permission calculation.

**Blocks:** Authorization implementation.

### OAD-005 --- Store Session Ownership and Necessity

**Status:** OPEN — concept intentionally deferred; not a mandatory Core domain.

**Question:** Is there a distinct store-wide operational lifecycle that cannot be represented by Store lifecycle/configuration, Business Date, Register Session, Employee Shift, or Cash Session? If such a lifecycle exists, which users/system actors may start, suspend, resume, close, or recover it, and what independent invariants does it enforce?

**Why it matters:** Avoids creating a second and conflicting representation of whether a Store is "open". A Store may trade across calendar dates and may have registers, shifts, and cash sessions that start/end independently.

**Current direction (owner-approved 2026-11-05; ADR-0011):** Do not create Store Session as a mandatory Core domain. It remains optional and evidence-gated. A proposal must identify a real store-wide resource/responsibility, independent lifecycle and state transitions, owner/actor, tenant/store scope, audit/recovery behavior, and at least one invariant not already enforced by existing lifecycle owners. Candidate scenarios such as site-wide safety/lockdown or a coordinated store-wide operating window are hypotheses to test, not approved requirements.

**Do not use Store Session merely for:** opening hours, Business Date, daily Z-report, register open/close, employee attendance, or cash accountability.

**Blocks:** Any implementation that introduces a Store Session domain, table, API, or mandatory workflow. It does not block implementation of the already distinct Store, Business Date, Register, Employee Shift, or Cash lifecycles.

### OAD-006 --- Business Date Policy and Business Calendar

**Status:** PARTIALLY RESOLVED — owner-approved principles recorded 2026-11-05; detailed technical design remains open.

**Question:** How should Business Calendar own and calculate Store-scoped Business Dates while Store remains authoritative for its timezone, operating mode, and configuration?

**Owner-approved principles (2026-11-05):**
- Business Calendar is the shared owner of Business Date policy application and date calculation. Store remains authoritative for Store identity, timezone, operating mode, and Store configuration; consuming domains retain ownership of their business events and data.
- ZiroPOS will support both CALENDAR_DAY (00:00 Store-local) and FIXED_LOCAL_CUTOFF (a Store-configured local cutoff) as initial Business Date policy options.
- Business Date policy is independent from Scheduled/Continuous operating mode and Store opening hours. Both operating modes may use either policy.
- The product foundation will support global IANA timezone identifiers, not only Indonesia or Asia. The architecture will handle timezone rules, including DST where applicable.
- Each consuming domain chooses the semantically correct event instant; Business Calendar applies the shared Store policy to resolve its Business Date.
- Historical Business Date attribution must be protected from silent retroactive changes.

**Technical baseline proposed for detailed design (not yet individually approved):**
- Bind each immutable Business Date Policy version to the exact effective Store configuration/timezone version.
- Use half-open persisted period intervals; the boundary instant belongs to the new period. Resolve accepted event instants against the persisted interval, not solely by recalculating the current cutoff formula.
- Keep Business Date Period operational states (ACTIVE, ENDED) separate from reconciliation review and financial finalization states.
- Treat the first period after a recurring policy change as an explicitly anchored bridge period when needed to preserve continuous Business Date labels/sequences; it may be shorter or longer than 24 elapsed hours.
- Resolve DST gaps at the first valid instant after the gap and overlaps using the earlier offset; implement with explicit timezone-rule inspection rather than implicit conversion defaults.
- Use a Store-scoped calendar cursor/state record as the proposed serialization anchor; period transition/materialization and confirmed business-fact attribution share the application use case's consistency boundary.
- Preserve device-claimed occurrence time, signed server-time anchor/clock-quality evidence, and server receipt time separately; offline time must be validated and may remain provisional.
- Prefer a continuous sequence of Business Date periods, including empty periods after calendar activation, subject to Store lifecycle policy.
- Do not automatically close Register Sessions, Employee Shifts, Cash Sessions, Orders, Store lifecycle, or finalize financial periods.
- Make timezone/cutoff changes effective-dated and non-retroactive. A temporary trading extension does not move the Business Date boundary unless an explicit one-time approved override is recorded.
- For MySQL 8.4, evaluate DATETIME(6) with an enforced UTC convention for long-lived instants; do not assume TIMESTAMP is an unbounded UTC storage type.

**Still required before implementation:**
- Final approval of exact DST gap/overlap resolution and timezone-change activation semantics.
- Domain-by-domain confirmation of event attribution rules (Order, Payment, Refund, Cash, Inventory, etc.), including timestamp source and late/correction behavior.
- Offline trust thresholds, maximum offline duration, sequence/clock-skew validation, and manual-review/fallback policy.
- Whether empty periods are required for all Store lifecycle states, and exact calendar activation/suspension behavior.
- Authorization, separation-of-duties, and approval rules for policy changes/one-time boundary overrides.
- Detailed aggregates, API contracts, physical schema, MySQL locking/uniqueness constraints, migration plan, and verification evidence.

**Why it matters:** Business Date affects sales attribution, payment reporting, cash movements, inventory events, daily reports, auditability, and multi-Store reporting. An inconsistent or retroactively mutable policy can corrupt historical reports and financial reconciliation.

**Blocks:** Business Calendar implementation, Business Date attribution in consuming domains, and production financial reporting based on Business Date. It does not block independent Store, Register, Employee Shift, Cash Session, Order, or Payment lifecycle design.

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

**Status:** PARTIALLY RESOLVED — Core Cash ownership and separation from Employee Shift approved 2026-11-05; cash-point scope and lifecycle details remain OPEN.

**Owner-approved direction (2026-11-05):** Cash is a distinct Core domain. Cash Session is a lifecycle separate from Employee Shift; handover and accountability transfer belong to Cash. Exact drawer/register/cash-point scope, cardinality, state transitions, reconciliation, and vertical-specific procedures remain subject to detailed design.

**Question:** Is cash session bound to a drawer, terminal, employee,
store, or a combination? Can multiple employees share a drawer?

**Why it matters:** Defines expected balance and reconciliation.

**Blocks:** Cash session implementation.

### OAD-010 --- Order Lifecycle

**Status:** PARTIALLY RESOLVED — high-level lifecycle separation and cross-date direction approved 2026-11-05; detailed vertical/channel rules remain OPEN.

**Owner-approved direction (2026-11-05):** Order commitment/acceptance and fulfillment are separate lifecycle dimensions. Payment state is not an Order state. A committed Order retains its origin and history; later payment, preparation, fulfillment, amendment, or cancellation must not silently rewrite earlier facts. The target must support scheduled orders, partial fulfillment, and traceable amendments after acceptance.

**Question:** Which states are shared across verticals, and which are
vertical-specific? What are the rules for editing after payment,
preparation, or fulfillment?

**Why it matters:** Prevents one status model from conflating order,
payment, kitchen, and fulfillment.

**Technical baseline for further design (proposal only; not Owner-approved):**
- Separate draft, submitted/received, accepted/committed, rejected/cancelled, preparation, and fulfillment facts where their invariants differ; do not force them into one universal status.
- Proposed Order-origin Business Date is assigned at the domain-defined acceptance/commit event, not at draft creation or an unapproved submission.
- Scheduled orders may be accepted now and released to preparation later; preserve both instants.
- Later payment, preparation, fulfillment, or cancellation events do not rewrite the original Order-origin attribution.

**Still requires Owner/domain review:** exact shared Order states, acceptance criteria per channel/vertical, post-payment editing, cancellation/void boundary, and rules for split/partial fulfillment.

**Blocks:** Order core and vertical integration.

### OAD-011 --- Payment Timing Policy

**Status:** PARTIALLY RESOLVED — high-level Order/Payment separation and configurable timing direction approved 2026-11-05; detailed payment gates and provider mapping remain OPEN.

**Owner-approved direction (2026-11-05):** Order and Payment are independent lifecycles. The design must distinguish payment attempts, authorization, successful capture/collection, provider settlement/payout, and server receipt. One Order may have multiple partial/split payments, and payment timing/release rules must be configurable by relevant business context rather than forced into one universal pay-first/pay-later flow. Authorization alone is not universally proof of successful payment.

**Question:** Which channels/business types support pay-first,
pay-later, deposits, partial payment, or pay-at-counter?

**Why it matters:** Payment timing affects order, kitchen, fulfillment,
and cash policy.

**Technical baseline for further design (proposal only; not Owner-approved):**
- Separate payment attempt, authorization, successful capture/charge, provider settlement/payout, and server callback receipt.
- Authorization is not universally proof of completed payment. Provider-specific state mapping must define the successful-payment event.
- For cash tender, record the accepted payment event separately from the corresponding Cash drawer movement; coordinate them without merging domain ownership or double-counting.
- One Order may have multiple partial/split Payment events, each with its own event identity, timestamp, amount, and Business Date attribution.
- Payment settlement is a separate reconciliation/reporting event and does not rewrite the earlier customer-payment event.

**Still requires Owner/domain review:** pay-first/pay-later/deposit/partial-payment rules by vertical/channel, when preparation may start, when an order may be fulfilled, and which provider event constitutes successful payment for each integration.

**Blocks:** Payment and F&B workflow finalization.

### OAD-012 --- Refund and Void Semantics

**Question:** Which roles can request/approve refunds or voids? What are
the rules for partial refund, cash refund, gateway refund, and inventory
restoration?

**Why it matters:** Financial and inventory integrity.

**Technical baseline for further design (proposal only; not Owner-approved):**
- Distinguish refund request, approval, execution/success, provider settlement, and server receipt.
- A cash refund becomes an operational cash-out event when the cash disbursement is accepted/recorded; a gateway refund uses the provider-confirmed refund-success event. Provider settlement remains separate.
- Link each refund/reversal to the original payment and preserve the original event and Business Date.
- Distinguish voiding an uncaptured authorization from refunding/reversing a captured payment; they are not interchangeable.
- A partial refund is a separate amount-bearing event; inventory restoration is a separate Inventory movement governed by the relevant vertical policy.

**Still requires Owner/domain review:** roles and approval/SoD, refund limits, partial/multiple refunds, cash vs gateway execution, failed/retried refunds, void window, chargeback handling, and whether/when returned goods restore sellable stock.

**Blocks:** Refund/void implementation.

### OAD-013 --- Inventory Consumption Timing

**Question:** When is stock consumed for retail, F&B, and service? How
are waste, post-production void, and returns handled?

**Why it matters:** Stock ledger correctness and operational reporting.

**Technical baseline for further design (proposal only; not Owner-approved):**
- Separate reservation/allocation (availability control), physical on-hand movement, and financial inventory posting.
- Core Inventory records authorized movements; the owning vertical decides when its workflow triggers physical consumption.
- A retail sale may reserve stock before physical issue; pickup/delivery/partial fulfillment may create one or more physical issue events.
- F&B recipe consumption must be tied to an explicitly selected operational point (for example, preparation start, completion, or another controlled posting point); order acceptance alone must not be assumed to consume stock.
- Service materials are consumed at the domain-defined issue/use event. Waste, spoilage, return, reversal, and adjustment are distinct movement reasons/events.
- Every partial receipt/issue/transfer/return can create its own movement and Business Date attribution.

**Still requires Owner/domain review:** trigger points for Retail, F&B, and Service; reservation expiry/release; post-production void; waste timing; returns and quality disposition; and whether financial inventory posting is in scope for the initial release.

**Blocks:** Inventory and F&B implementation.

### OAD-014 --- Catalog and Product Model

**Status:** OPEN — decision brief prepared; owner decision required (ZP-REBUILD-042, 2026-12-04).

**Question:** Which attributes are universal, and which are
vertical-specific (variants, modifiers, recipes, serials, expiry,
service duration)?

**Decision brief recommendation (not owner-approved):** Option C — a small shared Catalog identity/presentation core with typed vertical-owned extensions. Pricing, Inventory, Order, and vertical workflows retain their own facts and invariants. Reject a universal Product aggregate containing every vertical field and an untyped JSON attribute bag as the default. See `docs/rebuild/42_OAD_014_CATALOG_MODEL_DECISION_BRIEF.md`. The brief does not approve schema, API, persistence, or runtime changes.

**Why it matters:** Avoids a universal entity overloaded with unrelated
fields.

**Blocks:** Catalog foundation.

### OAD-015 --- Pricing and Tax Jurisdiction

**Status:** PARTIALLY RESOLVED — Core / Pricing high-level domain ownership approved 2026-11-05; detailed commercial, tax, jurisdictional, and vertical-specific policies remain OPEN.

**Owner-approved direction (2026-11-05):** Pricing is a distinct Core domain. This resolves the high-level ownership question only; it does not settle currency coverage, tax jurisdiction and inclusion rules, discount eligibility/stacking, service-charge/gratuity treatment, rounding by tender, effective dating, calculation order, or accounting/reporting treatment.

**Question:** Which currencies, tax models, service charges, discounts,
inclusive/exclusive pricing, and rounding rules must be supported
initially?

**Why it matters:** Financial calculation and legal/business
requirements.

**Blocks:** Pricing implementation.

### OAD-016 --- Procurement Ownership

**Status:** PARTIALLY RESOLVED — Core / Procurement high-level domain ownership approved 2026-11-05; detailed shared contracts and vertical-specific workflows remain OPEN.

**Owner-approved direction (2026-11-05):** Procurement is a distinct Core domain at the high-level ownership boundary. Supplier/purchasing/receiving shared contracts, vertical-specific workflows, inventory receipt coordination, and any accounts-payable boundary remain subject to detailed design.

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

**Status:** PARTIALLY RESOLVED — baseline principles accepted by ADR-0011; event-by-event inventory remains OPEN.

**Question:** Which concrete events require durable asynchronous delivery, and which can remain direct synchronous contracts or in-process notifications?

**Accepted baseline (2026-11-05):** Use a transactional outbox or proven equivalent when a committed state change must reliably trigger asynchronous work. Store the outbox record in the same local transaction as the source change; expect at-least-once delivery and require idempotent consumers, retry/backoff, poison-event handling, observability, retention, and ordering only where justified. An outbox is not required for every event, does not create distributed atomicity with providers, and does not mandate a message broker.

**Still required:** Inventory each candidate event with producer/owner, consumers, business criticality, delivery guarantee, duplicate semantics, ordering requirement, retry/replay policy, failure owner, payload/data-minimization rules, retention, and monitoring. Identify events that may remain synchronous or best-effort in-process.

**Why it matters:** Determines outbox, publisher, retry, and operational complexity without overengineering the Modular Monolith.

**Blocks:** Final event catalog and production-grade durable event infrastructure, but not ordinary synchronous module contracts.

### OAD-020 --- Subscription Billing Scope

**Status:** OPEN — decision brief prepared; owner decision required.

**Question:** Is initial subscription functionality limited to
entitlement configuration, or does it include invoicing, payment
collection, grace periods, and suspension?

**Current recommendation (ZP-REBUILD-020, 2026-12-02; not owner-approved):**
Use a staged subscription lifecycle. The initial commercial foundation
should manage Tenant-anchored subscriptions, plan/entitlement assignment,
contract dates, invoice records, and auditable manual payment-status
reconciliation where required. Do not integrate an automated payment
gateway or store payment credentials in the initial scope. Define
configurable grace and suspension policy, but require explicit, auditable
platform action for suspension until automated collection, dunning, and
recovery behavior are separately approved. Keep entitlement enforcement
in POS and billing governance in the Central Platform; platform billing
must not directly mutate POS business data.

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

---

## Additional decisions identified during v1.2 drafting (OAD-023–OAD-033 remain OPEN; proposals only, none accepted)

Entries below were added in v1.2-draft to close identifiers cited by roadmap v1.2 and to record gaps found by the Professional Architecture Documentation Validation Audit. Each entry records a question and options. A recommended default is labelled as RECOMMENDED and is not an accepted decision.

### OAD-023 --- WebSocket/STOMP Authentication and Subscription Authorization

**Status:** OPEN

**Question:** How are realtime connections authenticated, and how is each subscription authorized by tenant, store, and station?

**Known (VERIFIED):** `/topic/kitchen` receives order event payloads including actor email. `WebSocketConfig` has no inbound channel interceptor. `/ws-ziro/**` is `permitAll` at HTTP level. Connection origin is hardcoded to `http://localhost:5173`.

**Why it matters:** Kitchen and order data can reach unauthorized clients.

**Blocks:** Realtime KDS (Phase 15) and frontend realtime integration (Phase 22).

**RECOMMENDED default (not accepted):** Authenticate CONNECT with the same token model as HTTP; authorize each subscription by tenant, store, and station; exclude payment and total fields from kitchen topics; make allowed origins configuration.

### OAD-024 --- Administrative Role Assignment and Least Privilege

**Status:** OPEN

**Question:** Which roles may create, modify, or remove which other roles?

**Known (VERIFIED):** `/admin/**` is accessible to ADMIN and OWNER. An ADMIN can create and delete other ADMINs; only OWNER is protected from deletion.

**Options:** (a) ADMIN may assign up to SUPERVISOR; only OWNER assigns ADMIN. (b) ADMIN cannot create or delete ADMIN.

**Blocks:** Phase 4 authorization model.

**RECOMMENDED default (not accepted):** Option (a).

### OAD-025 --- Supervisor PIN Lifecycle

**Status:** OPEN

**Question:** How are supervisor PINs created, delivered, locked, reset, and attributed to approvals?

**Known (VERIFIED):** PIN is generated at user creation and not delivered. `pin_attempts` and `pin_locked_until` are read but never written. `verifySupervisorPin` has no caller. Approval returns only a boolean.

**Blocks:** Phase 3 (PIN credential), Phase 4 (approval permission), Phase 7 (PIN re-authentication).

**RECOMMENDED default (not accepted):** PIN set by the user through a token flow; lockout after a fixed failed-attempt threshold with a recorded reset path; every approval records approver identity and the approved action.

### OAD-026 --- Store Policy Key Registry (`tbl_store_policies`)

**Status:** OPEN

**Question:** Is `tbl_store_policies` (JSON key-value) a permitted configuration mechanism, and under what registry rules?

**Known (VERIFIED):** Table exists in V9 with `policy_key` and `policy_value JSON`. No entity or repository maps it. Constitution-level guidance in document 03 rejects an untyped key-value dumping ground.

**Options:** (a) Keep as a registry-controlled store with typed schema per key, validator, owner, and access rule. (b) Migrate keys into typed columns through an approved migration.

**Blocks:** Phase 5 configuration model.

**RECOMMENDED default (not accepted):** Option (a) if keys are few and registered; otherwise option (b).

### OAD-027 --- Audit Contract (content, atomicity, timing)

**Status:** PARTIALLY RESOLVED — Owner requirement recorded 2026-11-05; technical contract remains open.

**Owner requirement (2026-11-05):** Critical transactions and comparable high-impact actions must have clear, sufficiently complete, easy-to-review history so an authorized reviewer can reconstruct what happened and audit it. This applies across domains, not only Order/Payment. The requirement includes money-impacting actions, important state changes, approvals/overrides, access/permission changes, and other actions with material operational or security impact.

**Technical baseline proposed for review (not individually approved):**
- Distinguish business audit trail, security event log, operational/diagnostic log, and financial/inventory ledger. They serve different purposes and must be correlated, not conflated.
- A successful critical business mutation and its audit fact should commit atomically in the same local transaction; an audit failure must not leave a critical business mutation committed without its required audit evidence.
- Denied/failed attempts and security events must also be recorded through a reliable security-logging path even when no business mutation commits.
- Audit facts should identify actor (human/system/provider), effective/delegating actor where relevant, tenant/store, target resource, action/event type, outcome, event and recorded times, origin/device/channel, reason, before/after state or meaningful field-level change, approval/exception, and correlation/causation/idempotency references as applicable.
- Audit history must be append-only by application policy, tamper-evident, access-controlled, monitored, and corrected through linked compensating/correction records rather than silent edits/deletes.
- Sensitive credentials, tokens, payment-card data, and unnecessary personal data must not be copied into audit payloads; define masking/minimization and retention rules.
- Domain modules remain owners of business facts and emit domain-meaningful audit facts through an approved shared contract; a central audit capability must not become owner of all domain state.

**Still required before implementation:** exact event taxonomy/severity, actor/delegation model, before/after payload policy, atomicity/failure behavior by event class, tamper-evidence/storage mechanism, read/export permissions, retention/legal basis, privacy controls, and operational monitoring.

**Question:** What must every audit record contain, must it commit in the same transaction as the business change, and must the audit contract be accepted before order and refund transitions are implemented?

**Known (VERIFIED):** Audit calls exist only in `ItemServiceImpl` and `RecipeServiceImpl`, plus an async listener for order events. Audit runs in a separate transaction. `tbl_audit_logs` has no actor email column; `before_data` and `after_data` are unused. Roadmap v1.1 places audit at Phase 18, after order and refund (Phase 10 and 13).

**Why it matters:** Phases 10 and 13 would be designed without an audit contract if the order is kept, which is an ordering conflict.

**Options:** (a) Accept the audit contract design in Phase 0 and 1, with implementation in Phase 18. (b) Keep Phase 18 ordering and accept the risk.

**Blocks:** Phase 10, 13, and 18 design. The former roadmap G-C/CG gate reference was retired by Owner disposition on 2026-11-06; this OAD does not establish a separate standing cross-phase gate.

**RECOMMENDED default (not accepted):** Option (a).

### OAD-028 --- HTTP Error Mapping and Stable Error Code Registry

**Status:** OPEN

**Question:** Which HTTP status applies to not-found, conflict, validation, authorization, and unexpected failures, and what is the stable error code set?

**Known (VERIFIED):** `BusinessException` maps to 400, including "not found" and "already paid". `ApiErrorResponse` has no error code or correlation ID. Document 06 §4 proposes 404 and 409 as target mapping.

**Blocks:** Phase 19 contract and client error handling.

**RECOMMENDED default (not accepted):** Follow document 06 §4 and add stable codes and correlation ID; migrate existing responses with a compatibility window under OAD-018.

### OAD-029 --- Fulfillment and Kitchen-Status Authority

**Status:** OPEN

**Question:** Is fulfillment derived by the backend from item states, or may an authorized actor set it directly?

**Known (VERIFIED):** `updateOrderFulfillmentStatus` accepts any client status that moves forward. Item kitchen status accepts any value. Both require order `ACTIVE`.

**Options:** (a) Fulfillment derived only from item states. (b) Derived by default; supervisor manual override recorded with reason and audit.

**Blocks:** Phase 10 order-core/fulfillment contract decisions and Phase 15 F&B fulfillment/KDS decisions. Current acceptance criteria must be authored in the applicable active specifications.

**RECOMMENDED default (not accepted):** Option (b).

### OAD-030 --- Recipe Revision History and Consumption Snapshot

**Status:** OPEN

**Question:** Must recipe (BOM) changes be retained as revisions, and must each sale record the revision used?

**Known (VERIFIED):** Recipe save deletes all rows for the item and reinserts them. Audit records only the count of ingredients.

**Blocks:** Phase 15 recipe-history behavior and Phase 14 inventory audit. Current acceptance criteria must be authored in the applicable active specifications.

**RECOMMENDED default (not accepted):** Revision table with effective dates; each order item records the recipe revision it consumed.

### OAD-031 --- `payment_method` Baseline Status and Payment Table Migration

**Status:** OPEN

**Question:** Is the `payment_method` column on `tbl_orders` accepted as an interim part of the V9 baseline, or is it reverted in favor of a payment table?

**Known (VERIFIED):** Column exists in `db/v9/ziropos_v9_schema.sql` (blob `c287d420…`), added by commit `29fb375`. ADR-0008 accepts the blob but does not mention the column. V9 has no payment table. Existence of the column is not evidence that payment design is final.

**Options:** (a) Accept as interim baseline with a documented migration to a payment table. (b) Revert the column and design payment only through an approved migration.

**Blocks:** Phase 12 and any change to payment fields on `tbl_orders`.

**RECOMMENDED default (not accepted):** Option (a), with the provenance recorded in ADR-0008 and the changelog.

### OAD-032 --- Schema Management Mode

**Status:** OPEN

**Question:** Which Hibernate schema mode is permitted in production?

**Known (VERIFIED):** `src/main/resources/application.properties` sets `spring.jpa.hibernate.ddl-auto=update`. Constitution §13 forbids uncontrolled ORM auto-DDL for production. The historical LOCKED roadmap requires `validate`. The proposed roadmap does not state it.

**Options:** (a) `validate` in every deployed profile, with migrations reviewed. (b) Leave `update` and record as an accepted exception (not recommended).

**Blocks:** Production-readiness claims for schema changes and applicable Phase 21 schema-management/production-hardening work.

**RECOMMENDED default (not accepted):** Option (a). See ADR-0010 (PROPOSED).

### OAD-033 --- Ownership of Four V9 Tables Without Entity Mapping

**Status:** OPEN

**Question:** Who owns `tbl_order_counters`, `tbl_store_policies`, `tbl_approvals`, and `tbl_account_tokens`, and when are they mapped or retired?

**Known (VERIFIED):** None of the four has an entity or repository. `tbl_order_counters` is not referenced by source code; order numbers are generated with a count query.

**Blocks:** Phase 1 ownership map, Phase 3 token flow, and Phase 10 order-number generation.

**RECOMMENDED default (not accepted):** Map `tbl_order_counters` to the order domain for a locked counter (Phase 10); map `tbl_account_tokens` to identity (Phase 3); decide `tbl_store_policies` under OAD-026; map `tbl_approvals` to authorization approvals (Phase 4).

### OAD-034 --- Roadmap Authority Transition

**Status:** DECIDED — CLOSED (owner-approved 2026-11-04; see ADR-0009 ACCEPTED)

**Question:** Which roadmap is the primary implementation authority, and how is the historical LOCKED roadmap treated?

**Known (VERIFIED):** The historical roadmap header previously stated LOCKED and PRIMARY. Roadmap v1.2 was previously marked PROPOSED pending owner approval. The project owner has now explicitly approved roadmap v1.2, provided execution remains aligned with the established ZiroPOS product vision.

**Accepted decision:** Option (b). Roadmap v1.2 at `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` is the primary implementation authority. The historical roadmap is annotated as HISTORICAL / SUPERSEDED AS PRIMARY and preserved; it is not deleted or renamed. Requirement traceability remains in `LEGACY_TO_NEW_ROADMAP_PRESERVATION_MATRIX.md`.

**Scope limit:** This decision approves the roadmap direction and baseline phase sequence only. It does not accept unrelated proposed ADRs, close unrelated OADs, approve every architecture document, or mark any implementation phase complete.

**Blocks:** Roadmap authority is resolved under ADR-0009 (ACCEPTED). Other phase-specific OPEN decisions continue to block only the affected implementation choices.

**Owner approval:** Explicitly given in the project conversation on 2026-11-04. See ADR-0009 (ACCEPTED).


### OAD-035 --- Financial Finalization Readiness, Snapshot, and Ownership

**Status:** OPEN — coordination pattern accepted; detailed financial/reporting policy and data ownership unresolved.

**Question:** What defines a finalizable period, which domain-owned readiness evidence is required, how is consistency protected between readiness review and final commit, and which bounded context owns finalization-run metadata, immutable reporting snapshots, period identity, and post-finalization adjustments?

**Accepted baseline (ADR-0011):** Start with an application-level Period Finalization Coordinator. It gathers scoped readiness through domain contracts and coordinates a durable, idempotent, recoverable run. It does not own or rewrite Order, Payment, Cash, Inventory, or other source-domain facts. Business Date is not automatically identical to a financial reporting period. Unknown or stale readiness is not READY. A dedicated Finance domain is not introduced merely to host the coordinator.

**Still required before implementation:**
- Define reporting-period identity and relationship to one or more Business Dates.
- Assign owners for run metadata, immutable snapshot, and adjustment records.
- Define readiness contract/version, source watermark or equivalent consistency mechanism, and invalidation behavior when source facts change.
- Classify blocking exceptions versus policy-approved exceptions and define approval/separation-of-duty rules.
- Define final snapshot contents, report semantics, retention, and whether accounting ledger requirements exist.
- Define idempotency, retry, crash recovery, late-event treatment, and monitoring.

**Finance-domain evaluation triggers:** chart of accounts, double-entry ledger, journal posting, accounts payable/receivable, accruals, revenue recognition, statutory close, consolidated multi-entity close, or financial statements that must be authoritative independently of operational reports.

**Why it matters:** Prevents false finality, duplicate financial effects, silent history mutation, and a coordinator becoming a god module.

**Blocks:** Financial finalization implementation and claims of authoritative financial close. It does not block the owner-approved operational Business Date and independent session lifecycles.
