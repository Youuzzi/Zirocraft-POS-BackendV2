# ZiroPOS — Operational Lifecycle Specification

**Document ID:** ZP-ARCH-010  
**Version:** 0.7 (Order, Payment, and auditability design refinement)  
**Status:** PROPOSED — Owner-approved design direction recorded; detailed lifecycle rules pending review and approval  
**Applies to:** Store operating modes, Business Date, register operations, employee shifts, cash accountability, order/payment cross-date behavior, period finalization, and operational recovery  
**Document type:** Operational lifecycle specification (target behavior; not an implementation or persistence contract)

**Related documents:**
- `00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md` — approved product direction and high-level architecture.
- `01_ARCHITECTURE_CONSTITUTION.md` — cross-cutting architecture principles.
- `03_DOMAIN_CATALOG_AND_BOUNDARIES.md` — domain ownership and boundaries.
- `04_DEPENDENCY_AND_INTEGRATION_RULES.md` — module communication, transaction, and security boundaries.
- `05_DATABASE_AND_MIGRATION_STRATEGY.md` — persistence ownership, schema evolution, and migration safety.
- `06_API_CONTRACT_STRATEGY.md` — API contract principles.
- `07_FINAL_BACKEND_REFACTOR_ROADMAP.md` — approved implementation sequence and gates.
- `09_VERIFICATION_AND_QUALITY_MATRIX.md` — verification and quality expectations.

---

## 1. Purpose

This document defines the target operational behavior of ZiroPOS across scheduled and continuous operations. It establishes lifecycle boundaries, state-transition expectations, cross-lifecycle invariants, exception handling, and recovery principles.

Its purpose is to prevent unrelated operational cycles from being coupled to a single "open/close day" action. A store may continue trading while registers roll over, employees change shifts, cash is handed over or reconciled, orders remain open, payments settle later, and a prior Business Date awaits financial finalization.

This specification is intended to guide later domain design, API contracts, database design, implementation, and verification. It is not proof that current code or the V9 database already implements these behaviors.

## 2. Authority, scope, and decision status

### 2.1 Owner-approved direction recorded on 2026-11-05

The owner approved the following high-level design direction:

1. Scheduled and Continuous are configurable Store operating modes, not separate Business Types or separate systems.
2. The shared Core operational foundation must support both modes across supported verticals, subject to actual business operations, applicable law, plan entitlements, and platform constraints.
3. Business Date, Store lifecycle, any optional Store Session, Register Session, Employee Shift, Cash Session, Order, Payment, and financial finalization are distinct concepts/lifecycles.
4. A Business Date transition must not automatically close or terminate the other lifecycles.
5. Continuous operations must support register rolling close and deferred cash reconciliation where the operating policy permits.
6. Order origin attribution and payment/settlement event dates must remain distinguishable.
7. Operating-policy changes must be versioned and must not silently rewrite historical attribution.
8. Finalized financial periods must not be silently edited; corrections must be traceable adjustment or supplementary records.
9. Offline and recovery behavior must preserve event timing, receipt timing, transaction identity, and explicit pending/conflict states.
10. UMKM and enterprise workflows should use the same domain foundation with configurable controls, not separate core systems.

### 2.2 What this document proposes, not approves

The following details are proposed architecture and remain subject to review:

- The exact state names and transition guards in this document.
- The exact Business Date assignment algorithm for each event type.
- Whether an explicit Store Session domain is required.
- Register, drawer, and cash-point cardinality and concurrency rules.
- The exact policy for finalizing a period with unresolved exceptions.
- The approval thresholds and separation-of-duty requirements.
- The exact Business Calendar module/package placement and persistence model; proposed policy modes, defaults, timezone/DST resolution, effective-date changes, event-specific attribution, offline trust thresholds, and catch-up rules in Section 5.5–5.16.
- The detailed finalization readiness contracts, immutable snapshot owner, reporting-period model, and accounting/ledger scope.
- The event-by-event classification for synchronous, in-process, and durable asynchronous delivery.
- Database entities, columns, indexes, constraints, APIs, event schemas, and implementation sequence.

State names below are conceptual vocabulary. They are not approved database enums, API values, or instructions to create tables with identical names.

### 2.3 Out of scope

This document does not define:
- Detailed accounting standards or revenue-recognition policy.
- Payment-provider-specific capture, authorization, settlement, or dispute rules.
- Vertical-specific fulfillment workflows (for example, kitchen preparation, table service, appointment execution, or delivery dispatch).
- Final database schema, SQL migrations, endpoint definitions, UI screens, or role catalog.
- A promise that all payment methods can operate offline.
- Legal permission for a particular business to operate continuously in a given jurisdiction.

Those concerns must be handled by their owning domains, vertical specifications, provider integrations, and applicable compliance requirements.

## 3. Core terminology and lifecycle boundaries

| Concept | Responsibility | Must not be confused with |
|---|---|---|
| Store lifecycle | Whether a branch exists and is active, suspended, or permanently closed | A daily operating period or Business Date |
| Store Operating Mode | Store-level Scheduled or Continuous operating configuration | Business Type |
| Business Date | Operational date attribution for a Store under an effective policy | Calendar date, server date, or settlement date |
| Business Date Transition | The controlled process that advances the Store's active Business Date | The Business Date period itself |
| Store Session | A possible explicit operational session for the Store; necessity and ownership remain unresolved | Store lifecycle or Business Date |
| Register Session | A period during which a POS register/device is open for operation | Employee Shift or Cash Session |
| Employee Shift | A person's working period and work accountability | Register or cash accountability |
| Cash Drawer / Cash Point | The physical or logical location holding cash | A Cash Session |
| Cash Session | A period of accountability for cash associated with a defined cash point/accountability scope | Employee Shift or Register Session |
| Cash Handover | A recorded transfer of cash responsibility | Mere employee logout or shift completion |
| Cash Reconciliation | Comparison of expected cash and counted cash, including variance handling | Cash Session closure |
| Order | The commercial request/transaction and its lifecycle | Payment lifecycle |
| Payment | A payment attempt and financial events associated with it | Order status or cash drawer balance |
| Financial Period Finalization | The controlled finalization of a defined reporting/financial period, coordinated at application level using domain-owned readiness | Register close, Store close, Business Date transition, cash reconciliation, or payment settlement |

**Boundary principle:** lifecycles may coordinate through explicit business rules, but one lifecycle must not silently own or mutate another lifecycle's state.

## 4. Store operating configuration

### 4.1 Operating modes

A Store may use one of two broad operating modes:

- **Scheduled:** the Store follows configured operating hours and may have planned opening and closing periods.
- **Continuous:** the Store may continue trading across calendar and Business Date boundaries without requiring a full Store shutdown at each boundary.

These modes share the same domain foundation. Continuous mode does not mean every register, employee, or cash session remains open indefinitely.

A tenant may operate Stores with different modes. The Business Type may supply defaults, but the Store's effective configuration determines actual operating behavior, within plan/capability and platform constraints.

### 4.2 Store operating policy

The effective Store operating policy may include:

- Store timezone.
- Operating mode and, where relevant, opening hours.
- Business Date cutoff or calendar-date policy.
- Register rollover/grace-period policy.
- Cash accountability, handover, and reconciliation policy.
- Finalization requirements and exception-approval policy.
- Offline operation and delayed synchronization policy.

Policy inheritance, tenant defaults, Store overrides, and capability gating require separate detailed design. A change must be versioned and effective-dated.

### 4.3 Timezone and clock rules

1. Store-local timezone is authoritative for interpreting Store operating schedules and Business Date boundaries.
2. Server timestamps should be stored using a consistent instant/time representation; presentation and Business Date calculation use the Store timezone and the applicable policy version.
3. A device-supplied clock is evidence of claimed occurrence time, not automatically a trusted authority.
4. Daylight-saving transitions, where applicable, must be handled using timezone rules rather than fixed UTC offsets.
5. Tenant-wide reporting must distinguish Store-local Business Dates from absolute time windows, especially when Stores use different timezones.

## 5. Business Date lifecycle and transition

### 5.1 Business Date period states

The following conceptual states are proposed:

| State | Meaning |
|---|---|
| ACTIVE | The period is the Store's current Business Date for normal event attribution. |
| ENDED | The period is no longer current for normal new-event attribution. It may still receive explicitly validated late events under policy and may still be awaiting reconciliation or financial finalization. |

A Store has at most one ACTIVE Business Date Period and may have multiple ENDED periods. An ENDED period may still have outstanding reconciliation, late-event review, or financial finalization work. These are separate statuses/processes and must not be represented by changing the Business Date Period back to ACTIVE.

PENDING_REVIEW belongs to reconciliation/finalization or event-attribution review, not to the Business Date Period lifecycle. FINALIZED belongs to the Financial Finalization result, not to the Business Date Period. A Business Date Period becoming ENDED never implies that Cash, Payment, Register, Employee Shift, or Store lifecycles have closed.

### 5.2 Business Date assignment

Business Date assignment must be deterministic under a known Store policy version. The system must preserve:

- The relevant event's occurrence time and its source.
- Server receipt/acceptance time.
- Store timezone and effective policy version used.
- Assigned Business Date.
- Any trust/validation result and subsequent review decision.

A single timestamp must not be reused as the universal date for order creation, payment, provider capture, settlement, refund, fulfillment, and server receipt.

For an online event, the authoritative event time depends on the event's semantics and trusted server/provider evidence. For an offline event, device occurrence time may be used only under a defined validation policy. If the system cannot confidently assign a Business Date, it must retain the evidence and mark the event for review rather than silently inventing or rewriting attribution.

Once a Business Date attribution is committed, later policy changes must not silently recalculate it. A correction must be an explicit, audited operation.

### 5.3 Business Date Transition process

The transition is a separate process with conceptual states:

| State | Meaning |
|---|---|
| REQUESTED | A transition has been scheduled or requested. |
| RUNNING | The transition is being processed. |
| SUCCEEDED | The target Business Date is active and the prior period is recorded as no longer active. |
| FAILED_RETRYABLE | A transient failure occurred; a safe retry is possible. |
| NEEDS_REVIEW | The system found an ambiguity or conflict that must not be resolved automatically. |

Transition requirements:

1. Each Store/date-target/policy-version transition must have a stable unique operation identity.
2. Repeating the same request must not create duplicate periods or duplicate side effects.
3. The process must record start, completion/failure, actor (human or system), policy version, and correlation information.
4. A process interrupted by server failure must be recoverable by checking durable state, not by assuming that a scheduled time proves success.
5. A policy change must not take effect halfway through a transition. It must be rejected, deferred, or handled through an explicitly designed safe boundary.
6. A failed transition must not silently assign transactions to an uncertain period.

### 5.4 Cutoff example

For a Store configured with a 04:00 local cutoff:

| Local event time | Illustrative Business Date |
|---|---|
| 4 Nov, 23:00 | 4 Nov |
| 5 Nov, 00:30 | 4 Nov |
| 5 Nov, 03:59 | 4 Nov |
| 5 Nov, 04:00 | 5 Nov |
| 5 Nov, 04:30 | 5 Nov |

This example assumes a valid trusted event time and a policy that changes the Business Date at exactly 04:00. Boundary inclusivity, clock skew, DST, offline evidence, and delayed event rules must be explicitly defined before implementation.

### 5.5 Business Calendar ownership and shared contract

The proposed shared Core boundary is **Business Calendar**. It owns Business Date Policy versions, Business Date Period identity and operational state, date resolution, boundary calculation, transition history, and period catch-up. Store Domain remains authoritative for Store identity, timezone, operating mode, and Store configuration versions.

Each effective Business Date Policy version must bind to the exact Store configuration version used, including the Store timezone. Business Calendar must not keep an independently editable copy of Store timezone. The binding is a historical reference/snapshot for deterministic interpretation, not a transfer of Store ownership.

A consuming domain supplies the semantically correct event instant and attribution basis. Business Calendar performs the shared conversion and returns Store ID, Business Date Period ID, Business Date LocalDate label, policy version, Store configuration version, IANA timezone and resolved offset/boundary context, attribution basis, resolution status, and whether the period was safely materialized.

Order, Payment, Cash, Inventory, and vertical modules must not implement their own cutoff calculation or read Business Calendar persistence directly. They remain responsible for selecting the event instant that reflects their own business semantics.

### 5.6 Supported Business Date policy model

The initial policy model supports two explicit modes:

| Policy mode | Rule | Typical use |
|---|---|---|
| CALENDAR_DAY | Business Date changes at 00:00 Store-local time | Stores using ordinary calendar-day reporting |
| FIXED_LOCAL_CUTOFF | Business Date changes at a configured Store-local time, such as 04:00 | Overnight retail, cafe, restaurant, or continuous operations |

For a stable recurring policy with cutoff C, timezone Z, and trusted event instant T, the conceptual label rule is:
1. Convert T to Store-local date/time using the effective timezone rules for Z.
2. If local time is earlier than C, the ordinary recurring label is the previous local date.
3. Otherwise, the ordinary recurring label is the current local date.
4. Resolve T to the persisted Business Date Period whose half-open interval contains T; return that period's stored label and identity.

The fourth step is authoritative. The local-date formula derives the recurring boundary schedule; it is not a substitute for resolving against persisted period intervals. This distinction is necessary for policy-change bridge periods and explicitly approved exceptional boundaries, where a period's interval and first label are deliberately anchored to preserve continuity.

The interval for a Business Date Period is [periodStartInstant, periodEndInstant). The start is inclusive and the end is exclusive: an event exactly at the boundary belongs to the new Business Date. Every accepted event instant must resolve to exactly one persisted period interval.

A Business Date Period is not assumed to be exactly 24 elapsed hours. Calendar and timezone transitions, policy changes, and approved boundary overrides can produce periods of different elapsed duration.

The initial default for a new Store should be CALENDAR_DAY at 00:00 in its Store timezone unless onboarding or an approved vertical template explicitly selects another policy. A vertical may recommend a default; the effective Store policy must still be explicit and versioned. Proposed validation: CALENDAR_DAY has no editable cutoff; FIXED_LOCAL_CUTOFF requires one valid local time-of-day in the range 00:00:01–23:59:59. A zero cutoff is represented as CALENDAR_DAY to avoid two configuration modes with identical behavior.

### 5.7 Operating Mode is not Business Date policy

Scheduled and Continuous describe Store operating availability, not the Business Date calculation.

- A Scheduled Store may close at night while its Business Date policy changes at midnight or another configured cutoff.
- An overnight Store may trade from evening into the next calendar morning while retaining one Business Date until its configured cutoff.
- A Continuous Store may roll its Business Date while the Store remains open and registers are rolled one by one.
- Changing opening hours or extending trading hours does not automatically move the Business Date boundary.

A temporary trading extension therefore does not automatically extend the Business Date. If the business explicitly requires one exceptional Business Date boundary to move, use an approved, auditable one-time boundary override with a specific instant and affected period. Do not silently edit the recurring policy.

### 5.8 Timezone, DST, and boundary resolution

Store timezone must be an IANA timezone region identifier (for example, Asia/Jakarta), not only a fixed UTC offset. The region identifier carries political and historical timezone rules. The Store Domain owns the current timezone; Business Calendar binds each policy version to the applicable Store configuration version.

All event instants are represented on the absolute timeline. Business Date labels are Store-local dates. Preserve both rather than converting all timestamps into local date/time fields.

Where timezone rules produce a daylight-saving gap (a configured local cutoff does not exist) or overlap (a configured local cutoff occurs twice), boundary resolution must be explicit and deterministic. Proposed initial rules:
- Normal local time: use its single valid offset.
- Gap: resolve to the transition instant itself, which is the first valid instant after the gap. Do not confuse this with shifting the configured local time forward by the full gap duration.
- Overlap: choose the earlier offset/first occurrence. In Java's ZoneRules API, getValidOffsets(LocalDateTime) exposes zero, one, or two offsets; during an overlap the earlier offset is index 0. Use getTransition(LocalDateTime) to inspect gap/overlap details.
- Persist the resolved boundary instant, selected offset, timezone identifier, policy/configuration version, and timezone-rules version where available.

Do not rely on an implicit runtime default without a documented rule. Java's ZonedDateTime convenience conversion has defined gap/overlap behavior, but the implementation must explicitly verify that its behavior matches the approved ZiroPOS rule; do not assume that "shift by gap duration" means "first valid instant after the gap." Existing materialized period boundaries are immutable even if the IANA timezone database is later updated. Future boundaries use the applicable updated rules and record the rules version used.

### 5.9 Policy versioning, effective dates, and timezone changes

Business Date policies are immutable versions. A change creates a new version with Store ID and version identity, policy mode and local cutoff, bound Store configuration version and timezone identifier, effective-from instant, first Business Date label and sequence, first period boundary when a transition needs an explicit anchor, approval actor, reason, creation time, and correlation reference.

A recurring cutoff change should normally take effect at the next safe boundary under the currently active policy. The policy version becomes effective at that boundary, not when an administrator merely saves a draft. A change must not take effect halfway through a period by silently reinterpreting events already committed.

At activation, the new policy must define the first Business Date label and sequence explicitly. The first period under the new policy is a bridge period from the old policy's next boundary to the next boundary generated by the new recurring policy; it may therefore be shorter or longer than 24 elapsed hours. Example: when a Store changes from a 04:00 cutoff to a 05:00 cutoff, the old 04:00 boundary ends the prior period and starts the next sequential Business Date. That first new-policy period ends at 05:00 on the following local date, producing one 25-hour bridge period. Later periods follow the recurring 05:00 cutoff. This preserves a continuous Business Date label sequence and avoids duplicate/skipped labels. The persisted bridge interval, not a fresh cutoff formula, resolves events inside it.

A Store timezone change requires coordinated activation of a new Store configuration version and a matching Business Date policy binding at the same effective instant. Historical periods retain the old timezone/policy context and resolved boundaries. The new policy must explicitly define the first Business Date label and boundary so the transition cannot skip, duplicate, or overlap periods.

If a mid-period emergency change is unavoidable, it is a controlled exceptional transition: define the exact instant, old and new policy versions, first-period label/sequence, any shortened/extended period, impact on reports, approving actor, and audit trail. It must not be represented as an ordinary settings edit.

Tenant or Business Type templates may supply defaults for new Stores. A later template change does not silently mutate existing Store policies; existing Stores require explicit migration/activation.

### 5.10 Event-specific Business Date attribution

Business Calendar owns date resolution, not the business meaning of timestamps. Each domain owns the event definition, determines when that fact becomes effective, and supplies the relevant event instant and evidence. One aggregate may therefore have multiple independently attributed events and multiple Business Dates.

| Domain / event | Proposed operational event instant | Must remain separate |
|---|---|---|
| Order draft | No confirmed Order-origin attribution merely because a draft/cart was started | Draft created, draft updated, abandoned |
| Order submission / receipt | Server-accepted receipt of the submitted command; useful for intake/SLA analysis, not automatically the committed Order origin | Client submission claim, server receipt |
| Order acceptance / commitment | When the responsible Store/business workflow accepts the order as a real operational commitment. If approval is required, acceptance is the approval/commit event, not the earlier unapproved submission | Submitted, approved/accepted, rejected, committed snapshot |
| Scheduled Order | Acceptance may occur now while preparation/fulfillment is scheduled later; preserve both | Accepted time, scheduled fire/release time, preparation, fulfillment |
| Payment attempt | Attempt initiation is an operational event but is not proof of successful payment | Initiated, authorized, failed, expired |
| Successful Payment | For provider payments, the provider-confirmed successful capture/charge event according to the channel contract; for cash, the accepted cash-tender event recorded by the POS. Do not treat authorization alone as captured funds | Authorization, capture/charge success, provider settlement/payout, server callback receipt, cash drawer movement |
| Payment settlement | Provider/bank settlement or payout event when funds are settled to the merchant; it is a separate reconciliation/reporting event and does not rewrite the earlier customer-payment event | Capture/charge success, settlement batch/date, payout receipt |
| Refund | Successful refund execution: cash disbursement recorded for cash refunds, or provider-confirmed refund success for gateway refunds. A request or approval alone is not a completed refund | Request, approval, execution/success, provider settlement, original payment/sale |
| Void / cancellation | The accepted cancellation/void event, with separate rules for voiding an uncaptured authorization versus reversing/refunding a captured payment | Request, approval, authorization release, reversal/refund |
| Cash movement | The accepted and posted cash accountability movement (receipt, payout, float, drop, handover, adjustment); physical count time is separate evidence | Payment event, drawer movement, count observation, declaration, handover acknowledgement, server receipt |
| Inventory reservation | Reservation/allocation event; it changes availability, not necessarily physical on-hand quantity | Reservation, release, physical movement |
| Inventory physical movement | The actual domain-authorized stock-affecting posting: receipt, issue/consumption, transfer, return, waste, or adjustment. Partial fulfillment may produce multiple movements | Order acceptance, reservation, pick/preparation, physical issue/receipt, financial inventory posting |
| Inventory financial posting | The date/time cost or financial value is posted/recognized by the relevant financial process; it must not overwrite physical movement time | Physical movement, invoice, costing/valuation close |
| Offline event | Validated occurrence instant only when device/time evidence supports it; otherwise provisional/review-required | Device-claimed time, trusted time anchor, monotonic sequence, server receipt, validation/review |

The initial Order-origin proposal is the accepted/committed business event, not draft creation or an unapproved submission. A scheduled Order may be accepted on one Business Date and prepared/fulfilled on another. An Order remains linked to its origin period; later events do not reassign that origin.

Payment has more than one meaningful event. Midtrans distinguishes authorization from capture and settlement; its documentation describes capture as successful customer payment while settlement is the later point funds are credited to the merchant. Provider-specific state semantics must be mapped by the Payment integration, not generalized across all channels. DANA settlement records separately expose transaction time and settlement time.

Refund request, approval, successful execution, and provider settlement are distinct. A refund event must link to the original payment but must not rewrite the original sale/payment event or reuse its Business Date by default.

Inventory must distinguish reservation/availability from physical on-hand movement and from financial posting. Retail, F&B, and Service verticals determine when their own workflow triggers physical consumption; Core Inventory records the resulting authorized movement. A kitchen ticket, order acceptance, or reservation is not automatically a physical stock issue.

Cash and Payment are related but separate facts. A cash tender may create a successful Payment event and a corresponding Cash movement under one coordinated use case, but neither domain takes ownership of the other's lifecycle. The relationship must be correlated and must not double-count the same cash in reports.

These are proposed initial semantics, not approved domain policies. OAD-010 through OAD-013 remain open for owner review. Each owning domain must confirm its event definitions, timestamp source, late-event behavior, correction rules, and reporting meaning. These operational Business Dates do not by themselves determine revenue recognition, tax date, inventory valuation date, or accounting posting date.

### 5.11 Online, provider, and offline time trust

For normal online commands, use a trusted server-side accepted instant unless a domain-specific verified external event timestamp is authoritative. A client-supplied local clock is not sufficient proof of occurrence time.

For provider callbacks, preserve the provider event timestamp and provider reference, plus the server receipt time. The domain must validate the provider message and apply provider-specific event semantics; provider settlement time is not automatically the sale's Business Date.

For offline transactions, preserve device identity, stable event UUID and monotonic device sequence where available, device-claimed occurrence instant, last trusted server-time anchor and its signature/expiry, monotonic elapsed-time evidence where available, server receipt instant, validation result, policy/configuration snapshot, and final attribution decision.

A device wall clock by itself is not trustworthy evidence. The proposed validation model combines a server-issued signed time anchor, device identity, monotonic sequence/elapsed-time evidence, maximum permitted offline duration, clock-skew bounds, and duplicate/replay detection. Exact thresholds are policy/security design parameters and remain open; do not hardcode a universal threshold in this lifecycle document. If the device rebooted, lost its anchor, has a sequence gap, or otherwise cannot establish a defensible occurrence-time window, retain a provisional candidate and require review or an explicitly approved fallback. Never silently replace device occurrence time with receipt time and describe it as the true occurrence time.

Offline clients should receive the effective Store timezone and the versioned Business Date policy schedule needed for the expected offline window. If an event's claimed instant falls across a policy/timezone version change that the client cannot prove it knew, the event requires review rather than being silently attributed using either the stale client policy or the current server policy.

A validated offline event may be assigned to the Business Date implied by its occurrence instant, subject to the approved age/skew/sequence policy. If an offline event arrives after its target period has ENDED, apply the late-event policy. If the affected financial period is already FINALIZED, use a linked adjustment/supplementary record rather than reopening or rewriting the finalized snapshot.

### 5.12 Transition execution, concurrency, and idempotency

The Business Date transition is a Store-scoped operation. It must determine the expected target period from the effective policy and boundary instant; acquire a per-Store serialization mechanism or verify an optimistic version/cursor; validate the current period and policy/configuration version; mark the previous ACTIVE period ENDED and activate/materialize the next period atomically; record a durable transition record with previous/next period IDs, boundary instant, policy version, actor/system actor, reason, and correlation; write an outbox record in the same transaction only if reliable asynchronous notification is required; and commit without closing or mutating independent Store, Register, Employee Shift, Cash, Order, or Payment lifecycles.

The transition identity must be stable and idempotent. Duplicate scheduler runs, manual retries, concurrent requests, or process restarts must not create duplicate periods or multiple ACTIVE periods. Enforce the invariant with database constraints as well as application checks.

A request arriving just after cutoff must not use a stale active-period pointer. It must resolve its event instant against the effective period timeline and ensure the correct period exists before the business fact commits. The scheduler is a trigger for timely materialization and notification, not the sole authority for date attribution.

The preferred initial coordination design is a Store-scoped calendar cursor/state record used as the serialization anchor. A short transaction locks or version-checks this record, validates the effective policy/configuration version, materializes any missing period boundary, updates the active-period reference and revision, and commits the transition. A concurrent request either observes the committed new cursor or retries after a version conflict; it must never create a second active period. The exact locking strategy and physical schema remain Document 05/implementation design work.

Period resolution/materialization and the business fact's confirmed attribution must share the application use case's consistency boundary. If the system cannot establish a valid period, it must fail/retry or explicitly accept a provisional fact under a separate policy; it must not commit a normal confirmed fact with a null or stale Business Date.

### 5.13 Downtime and missed-boundary catch-up

If the scheduler or application is unavailable across one or more Business Date boundaries, recompute expected boundaries from the effective, versioned policy timeline; materialize missing periods in chronological order; mark prior periods ENDED and only the latest applicable period ACTIVE; use stable idempotency identities and preserve intended boundary instant separately from actual catch-up processing time; record the system actor, processing time, policy/configuration version, and reason; and do not close Register Sessions, Employee Shifts, Cash Sessions, Orders, or the Store as a catch-up side effect.

The proposed default is to preserve a continuous Store Business Date sequence, including periods with no transactions, because empty periods provide an explicit reporting and audit interval. A Store that is not yet operational or whose calendar has not been activated must be handled through an explicit calendar activation state, not by fabricating historical operating periods. Whether paused/suspended Stores continue materializing empty periods is a separate Store lifecycle policy.

A historical event can be attributed to an ended period without making that period ACTIVE again. If a required policy version or boundary cannot be reconstructed confidently, stop automatic catch-up for the affected scope and mark it NEEDS_REVIEW rather than inventing dates.

### 5.14 Reporting and cross-Store semantics

Business Date is Store-scoped. Two Stores in different timezones may have different active Business Dates at the same instant. A Tenant-wide report must declare whether it is grouped by each Store's local Business Date or by a common absolute time window.

A Business Date Period is not automatically a financial reporting period. A financial period may aggregate multiple Business Dates or use a separately approved accounting calendar. Do not assume one-to-one identity.

Reports must distinguish, where relevant, the Business Date Period ID/label, event instant, Store timezone, policy version, receipt/synchronization time, and any financial posting/adjustment date. Do not collapse these into a single date column.

### 5.15 Authorization, audit, and correction

Only authorized Store/Tenant roles or approved system actors may change Store operating timezone, Business Date policy, or create a one-time boundary override. High-impact changes require reason, effective instant, before/after values, approver, and audit correlation. Separation of duties may be required by plan/tenant policy.

Normal users cannot manually rewrite an ended period's boundary or committed event attribution. An attribution correction preserves original value, corrected value, reason, actor, approval, time, and affected report/financial impact. Reopening a finalized financial period is not a normal Business Date operation and requires a separate high-risk decision.

### 5.16 Business Date invariants

1. A Store has at most one ACTIVE Business Date Period at a time.
2. Period intervals for a Store do not overlap; a boundary belongs to exactly one period.
3. Business Date resolution is deterministic for a supplied Store, event instant, policy version, and Store configuration version.
4. Business Date policy, Store timezone, and operating mode are separate configuration concepts with explicit ownership.
5. Business Date transition does not close or finalize any independent lifecycle.
6. An ENDED period may receive validated late events under policy but never becomes ACTIVE again merely to accept them.
7. Business Date attribution and resolved historical boundaries are immutable through ordinary policy changes.
8. Transition, period creation, catch-up, and retries are idempotent and auditable.
9. Financial finalization and its immutable snapshot are separate from Business Date Period state.
10. A Store timezone or policy change cannot silently reinterpret historical events.
11. Untrusted event time is never silently treated as authoritative.
12. Every event's date basis is explicit; a generic creation timestamp is not a universal attribution rule.
13. Every accepted event instant resolves to exactly one persisted Store period interval; bridge periods and approved overrides are resolved by their persisted interval, not by recomputing the current cutoff formula.
14. Policy activation defines a continuous first period label/sequence and cannot create duplicate, skipped, overlapping, or unbounded periods.
15. An offline event without defensible time evidence cannot receive silently confirmed attribution.
16. A confirmed business fact cannot commit without a valid Business Date Period reference unless a separately authorized provisional workflow explicitly permits it.

## 6. Register Session lifecycle

### 6.1 Conceptual states

| State | Meaning |
|---|---|
| OPEN | The register is available for permitted operations. |
| CLOSING | Close checks and required register-level actions are in progress. |
| CLOSED | The register session is complete. |

A failed close must not be represented as a successful close. The system records the failure and permits a safe retry or review.

### 6.2 Invariants

- A register must not have conflicting concurrent active sessions for the same register identity.
- Register Session may span a Business Date transition if policy permits.
- Closing a Register Session does not automatically close its Cash Session, complete an Employee Shift, close the Store, or finalize a Business Date.
- An open Order must be completed, explicitly transferred, suspended, or otherwise handled under a defined policy before a register is considered safely closed. It must never be silently discarded.
- In Continuous mode, registers may roll over one by one. Where operationally possible, at least one usable register should remain available during rolling close.
- Register/device identity, Store scope, opening/closing actor, and relevant cash accountability association must be traceable.

The exact relationship between a register, physical cash drawer, assigned till, and cashier accountability remains a detailed design decision.

## 7. Employee Shift lifecycle

### 7.1 Conceptual states

| State | Meaning |
|---|---|
| PLANNED | A work period has been scheduled. |
| ACTIVE | The employee has started the shift. |
| COMPLETED | The employee's work period has ended. |
| CANCELLED | The planned shift was cancelled under policy. |

### 7.2 Invariants

- Employee Shift represents work time and employee responsibility, not cash drawer ownership by itself.
- A Business Date transition does not automatically end a shift.
- Closing a Register Session does not automatically complete a shift.
- Completing a shift does not automatically close or reconcile a Cash Session.
- If an employee's cash responsibility continues beyond the employee's work period, the system must require an explicit handover or an authorized exception with an accountable successor.
- The system must not assume that an employee remains on site beyond scheduled working time merely because store-level reconciliation is pending.

Multiple shifts and breaks must be supported without assuming that each boundary requires a new Business Date or Store Session.

## 8. Cash accountability lifecycle

### 8.1 Separate cash concepts

Cash accountability is modeled through distinct concepts:

- **Cash Drawer / Cash Point:** where cash is physically or logically held.
- **Cash Session:** period of accountability for a defined cash scope.
- **Cash Movement:** recorded inflow, outflow, pickup, payout, deposit, or transfer.
- **Cash Handover:** controlled transfer of responsibility.
- **Cash Reconciliation:** expected-versus-actual count and variance handling.

Cash Session's exact aggregate boundary (drawer, till, register, cashier, or a configurable combination) remains open for detailed design. The target model must not assume that every business uses the same physical arrangement.

### 8.2 Cash Session states

Conceptual states:

| State | Meaning |
|---|---|
| OPEN | Cash accountability is active and permitted cash movements may be recorded. |
| CLOSING | The session is undergoing its controlled close procedure. |
| CLOSED | Normal activity for that session has ended. |

Closure and reconciliation are separate dimensions. A Cash Session may be CLOSED while reconciliation is NOT_STARTED or IN_PROGRESS if the operating policy permits deferred reconciliation. The outstanding cash accountability must remain visible and assigned.

### 8.3 Reconciliation states

Conceptual states:

- NOT_STARTED
- IN_PROGRESS
- MATCHED
- VARIANCE_RECORDED
- REVIEW_REQUIRED
- APPROVED_EXCEPTION (only where an authorized policy explicitly permits it)

A variance is evidence of a difference, not an automatic loss write-off or proof of misconduct. The system must preserve expected amount, counted amount, difference, currency, count context, actor, time, reason, and review/approval history.

### 8.4 Handover

A handover must preserve:

- Outgoing responsible actor.
- Incoming responsible actor.
- Cash scope being handed over.
- Declared/count amount and currency where applicable.
- Time and Store/register context.
- Acceptance/acknowledgement.
- Variance or disagreement.
- Rejection/cancellation and resolution history, if applicable.

Conceptual handover states:

`INITIATED → COUNTED → ACCEPTED → COMPLETED`

Possible terminal exception states include REJECTED or CANCELLED. The prior responsibility must not disappear merely because a handover was initiated. The precise point at which accountability transfers must be defined by the approved policy and evidence of acceptance.

### 8.5 Cash invariants

- Employee Shift and Cash Session are independent lifecycles.
- Register Session and Cash Session are independent lifecycles.
- Business Date transition does not automatically close a Cash Session.
- Cash Session close does not automatically mean cash reconciliation is complete.
- Cash reconciliation does not automatically finalize the Business Date.
- Every cash movement must have a defined source/destination or accountable cash scope, amount, currency, actor/system actor, occurrence time, and audit reference.
- Transfers between till/drawer/safe/bank deposit must be represented as traceable movements, not unexplained balance edits.
- Concurrent active sessions against the same cash scope must be prevented or explicitly governed to avoid double accountability.
- UMKM and enterprise may use different approval/counting controls over the same core model.

## 9. Order lifecycle and cross-date behavior

### 9.1 Lifecycle separation

Order commitment and fulfillment are separate lifecycle dimensions. Payment, synchronization, refund, and settlement are also independent facts where their invariants differ; none should be overloaded into one universal Order status.

The conceptual commitment flow is DRAFT → SUBMITTED → ACCEPTED/COMMITTED, with REJECTED or CANCELLED outcomes where valid. These are conceptual stages, not approved API/database enums. Draft creation and submission receipt do not automatically mean the Store has accepted a business commitment. The Order-owning workflow defines the acceptance point for each channel/vertical.

Fulfillment progresses independently, conceptually through NOT_STARTED, IN_PROGRESS, PARTIALLY_FULFILLED, and FULFILLED, with cancellation of remaining obligations where permitted. Item/quantity-level progress may be required for split or partial fulfillment. Completing fulfillment does not imply payment settlement, and payment success does not imply fulfillment completion.

A scheduled Order may be accepted now and released to preparation later. Preserve acceptance, scheduled release, preparation, and fulfillment instants independently.

After acceptance, material changes to items, quantities, price, discount, or fulfillment commitment must be represented as traceable amendments/adjustments under authorization, not silent overwrites. Already fulfilled quantities and prior committed snapshots remain reconstructable. The exact amendment policy and state vocabulary remain subject to OAD-010.

### 9.2 Cross-date invariants

- An Order retains its identity and originating Business Date attribution once committed.
- A later payment, refund, fulfillment, or synchronization event must not silently reassign the Order to a new Business Date.
- Order creation time, Business Date attribution, payment event time, fulfillment time, and server receipt time are distinct facts where semantics differ.
- An Order may remain open across a Business Date transition.
- Transferring an open Order between registers or employees must preserve the original Order identity, history, actor attribution, and Business Date.
- Order cancellation or correction must preserve the original event history and reason.

### 9.3 Illustrative cross-date example

A Store uses a 04:00 cutoff:

| Event | Time / attribution |
|---|---|
| Order created | 5 Nov 03:58 |
| Order Business Date | 4 Nov |
| Business Date transition | 5 Nov 04:00 |
| Payment event | 5 Nov 04:05 |
| Payment Business Date | 5 Nov, if the applicable payment-event policy assigns it so |

The Order remains attributed to 4 November. The payment event is recorded with its own time and Business Date. This example does not decide revenue recognition or accounting treatment; those are separate policies.

## 10. Payment, refund, and settlement lifecycle

### 10.1 Payment is not Order status

Payment is an independent lifecycle and source of payment facts. An Order may be accepted while unpaid; a Payment may succeed while fulfillment remains incomplete. A summary payment state exposed to the UI is derived from authoritative Payment records and allocations, not manually set by a client or treated as the full payment history.

The conceptual stages distinguish payment request, payment attempt, authorization (where supported), successful capture/collection, provider settlement/payout, failure/expiry, and void/reversal. They are not a mandatory universal linear sequence: available stages and meanings depend on method/provider contract. Authorization alone is not universally proof that the customer has been charged or that funds are collected.

The target model should support multiple Payment records/attempts against one Order for deposit, partial payment, retry, and split tender. Each successful or failed attempt retains its own identity and history. For the initial design baseline, one Payment allocation belongs to one Order; cross-order pooled payments are deferred until a proven use case justifies the additional allocation model.

Payment timing is policy-driven by relevant Store/channel/order context. Candidate patterns include prepayment, deposit, partial payment, pay-at-counter, pay-later/credit, and split tender. Separate the Order acceptance gate from the fulfillment-release gate: a Store may accept an Order before payment but prohibit preparation, dispatch, or handover until the required payment/credit condition is met. Exact policy matrix, credit controls, and provider mapping remain subject to OAD-011.

### 10.2 Separate financial timestamps

Where applicable, preserve payment request time, attempt initiation time, authorization time, capture/collection success time, provider settlement/payout time, server callback/receipt time, and reconciliation time. Preserve provider references and status history. Cash tender acceptance and the corresponding Cash drawer movement are related but distinct domain facts.

The event that means "successfully paid" must be mapped explicitly for each payment method/provider. Do not infer success merely because the client initiated payment, a device queued it, a provider authorized it, or the merchant later received settlement.

### 10.3 Refunds and reversals

- A refund/reversal is a separately recorded financial event linked to the original payment.
- The original sale and payment history must not be silently rewritten.
- Partial refunds and multiple refund events must be representable.
- Void versus refund semantics depend on payment state, provider, payment method, and settlement rules; the Core must not hard-code a universal time-only rule.
- Refund reporting must distinguish original sale attribution from refund event date and provider settlement date.

## 11. Operational close, reconciliation, and financial finalization

### 11.1 Three distinct activities

1. **Operational close/rollover:** closes or rolls an operational unit such as a Register Session when required.
2. **Reconciliation and exception review:** checks cash, payments, open orders, offline events, failed processes, and outstanding accountability.
3. **Business Date / financial period finalization:** formally records the period's final reporting/financial result under the applicable policy.

These activities may be coordinated, but they are not interchangeable and need not occur at the same time.

### 11.2 Finalization states

Conceptual states:

| State | Meaning |
|---|---|
| NOT_STARTED | Finalization review has not begun. |
| REVIEW_PENDING | Required checks or exception handling remain. |
| READY_TO_FINALIZE | Required conditions are satisfied or permitted exceptions have been explicitly approved. |
| FINALIZED | Final result is committed and ordinary mutation is prohibited. |
| FAILED | Finalization attempt failed and requires safe retry or review. |

### 11.3 Finalization gates

The finalization policy must explicitly define treatment of:

- Open or unreconciled Cash Sessions.
- Recorded cash variances.
- Pending/failed payments and provider callbacks.
- Open/unpaid Orders.
- Offline transactions not yet received or validated.
- Inventory/fulfillment events that affect period reports.
- Failed Business Date transition or background jobs.
- Unresolved operational exceptions.

An unresolved condition must never disappear merely because the period is finalized. If a policy permits finalization with an exception, the exception, impact, approver, reason, and follow-up responsibility must remain visible.

Whether a particular exception blocks finalization depends on its business and financial impact and the Store/tenant policy. This document does not prescribe a universal "all sessions must be closed" rule.

### 11.4 Finalized period integrity

- A finalized period is immutable through ordinary editing.
- Late-arriving events and corrections are represented as append-only adjustment/supplementary records linked to the original event and affected period.
- A correction must record actor/system actor, reason, time, authorization, correlation, and impact.
- Reopening a finalized period is not a normal correction mechanism. If a controlled exceptional reopen is ever supported, it requires a separate high-risk decision, explicit authorization, and complete audit history.
- Reports must make original values, adjustments, and current restated views distinguishable.

### 11.5 Report dimensions

Reports must not collapse all activity into one date field. At minimum, the reporting model should distinguish where applicable:

- Order/Sale Business Date.
- Payment event date.
- Refund event date.
- Provider capture/settlement date.
- Cash Session accountability period.
- Register Session period.
- Employee Shift period.
- Server receipt/synchronization time.
- Adjustment posting date and affected original period.

Interim reports may be provisional and change as pending events resolve. Final reports must identify the finalized snapshot and subsequent adjustments without silently replacing historical output.

### 11.6 Period Finalization Coordinator — application-level boundary

The initial design uses an application-level **Period Finalization Coordinator**. This is an orchestration use case/process manager, not a new Core domain and not a central owner of all financial data.

Its responsibilities are limited to:
- Accept a finalization request for an explicitly identified Store and reporting-period scope, including the relevant Business Date(s), timezone/policy version, and requested finalization basis.
- Create or resume a durable finalization run with a stable run/operation identity, actor/system actor, correlation reference, and idempotency protection.
- Query participating domain contracts for scoped readiness and outstanding exceptions. Likely participants include Order, Payment, Cash, Inventory where period reporting requires it, offline synchronization, and operational transition processing. The participant list is policy- and report-dependent, not a hard-coded universal checklist.
- Evaluate the versioned finalization policy and classify each result as READY, BLOCKED, READY_WITH_APPROVED_EXCEPTION, UNKNOWN, or STALE. UNKNOWN, unavailable, or stale evidence must never be interpreted as READY.
- Present the reason, materiality, owner, age, and required next action for every blocking or approved exception.
- Coordinate review/approval and the final commit of the period result, while preserving source-domain ownership.
- Expose run status, progress, last successful step, retryability, and failure details for operations and support.

It must not:
- Directly read or mutate another domain's tables/repositories.
- Recalculate or rewrite Order, Payment, Cash, Inventory, or other source-domain facts.
- Close independent sessions merely to make readiness pass.
- Treat a queued payment as captured/settled, an open Order as paid, or a cash variance as resolved.
- Silently discard unknown, late, or conflicting events.
- Hold one database transaction open while waiting for provider callbacks, offline devices, employee actions, approvals, or long-running reconciliation.
- Claim to be an accounting ledger or statutory Finance function.

### 11.7 Readiness evidence and consistency

Each readiness response must identify, as applicable:
- Domain/source and exact Store/period scope evaluated.
- Evaluation timestamp and relevant policy/configuration version.
- Source revision, aggregate version, sequence, watermark, or another explicit consistency reference where available.
- Counts/identifiers or summarized categories of pending work and exceptions, without leaking unnecessary sensitive data.
- Whether the response is complete, provisional, stale, unavailable, or requires human review.
- The contract/version used to interpret the response.

The coordinator must not combine a fresh READY result from one domain with an unknown or stale result from another and call the whole period READY. If a source cannot provide a stable watermark or equivalent evidence, that limitation must be visible and the finalization policy must decide whether human review or a blocking state is required.

Because source-domain activity may continue while readiness is being collected, the finalization design must define a safe boundary between review and commit. Before implementation, choose and verify an appropriate mechanism such as source-domain period watermarks, a controlled cutoff/sequence, optimistic version checks, or explicit domain-issued readiness attestations. A finalization run must be invalidated/re-evaluated when relevant source facts change beyond the captured boundary. Do not solve this by taking broad locks across every domain.

### 11.8 Finalization lifecycle, idempotency, and recovery

A finalization run should distinguish at least:
- REQUESTED / REVIEW_PENDING — run exists and evidence is being collected or exceptions remain.
- READY_TO_FINALIZE — all required evidence is current and policy conditions are met, including any separately approved exceptions.
- FINALIZING — the immutable result is being committed through its explicitly owned persistence boundary.
- FINALIZED — the result/snapshot is committed and ordinary mutation is prohibited.
- FAILED_RETRYABLE — a transient technical failure occurred; safe retry is possible using the same run identity.
- FAILED_REVIEW_REQUIRED — evidence conflicts, policy is ambiguous, or safe automatic retry is not possible.

These are conceptual states, not approved enum/database/API values. A retry of the same logical request must resume or return the same run/result, not create a second finalization. A new run after a materially changed scope or policy must be explicitly linked to the previous attempt.

The final commit must be atomic for the finalization record and the immutable snapshot owned by that persistence boundary. If source domains require their own separately committed work, coordinate it through explicit steps and idempotent contracts; do not pretend those commits are one distributed transaction. Recovery must inspect durable step outcomes and continue only safe unfinished work. Unknown provider outcomes require reconciliation, not a blind repeat.

### 11.9 Period identity, snapshot, and post-finalization adjustments

A Business Date and a financial reporting period are related but not assumed to be identical. A Store may finalize one Business Date at a time, or a reporting policy may aggregate multiple Business Dates into a weekly/monthly/accounting period. The period identity, timezone, included Business Dates, policy version, and cutoff basis must be explicit and immutable for the run.

The immutable finalization snapshot is a reporting/finalization artifact, not a replacement for source-domain records and not automatically a double-entry accounting ledger. Its owning module/bounded context must be explicitly assigned before implementation. Source records remain owned by their domains.

Late-arriving events and corrections after finalization must be represented by linked adjustment/supplementary records with original event reference, affected period, posting/recognition date, actor/system actor, reason, authorization, correlation, and impact. Reports must distinguish the original finalized snapshot from later adjustments and any restated view. Ordinary correction must not mutate the original snapshot. Exceptional reopening, if ever needed, requires a separate high-risk owner decision and explicit controls.

### 11.10 When a Finance domain becomes justified

Reassess a dedicated Finance/Financial Close domain only when requirements establish responsibilities beyond coordinating operational readiness and preserving period reports—for example:
- A chart of accounts and general ledger.
- Double-entry journal posting and balancing.
- Accounts receivable/payable or accrual workflows.
- Revenue recognition, tax/accounting treatment, or statutory close requirements.
- Consolidated multi-Store or multi-entity financial close with formal controls.
- Period locks, adjustment journals, audit trails, and financial statements that must be authoritative independently of operational reports.

Until those requirements are approved, do not create a broad Finance domain merely to house a coordinator or aggregate data from other domains.

## 12. Offline operation and delayed synchronization

### 12.1 Evidence to preserve

For offline-originated events, preserve as applicable:

- Stable client-generated transaction/event identifier.
- Device identifier and application/device context.
- Claimed device occurrence time.
- Server received/accepted time.
- Store and tenant scope.
- Business Date attribution and policy version.
- Synchronization status and attempt history.
- Payment provider reference/status where applicable.
- Clock trust/validation result.
- Correlation and idempotency identifiers.

The field names above are semantic requirements, not approved column names.

### 12.2 Time trust and attribution

- Device time must not automatically override trusted server/provider time.
- A large clock discrepancy, missing timezone context, impossible ordering, or conflicting Store/policy context must trigger review.
- Preserve raw evidence even when the system cannot confidently assign the event to a Business Date.
- Do not silently backdate or move committed historical records.
- Offline card/payment support is provider-, device-, and configuration-dependent. ZiroPOS must not promise offline acceptance unless the provider contract supports it and risk controls are explicitly designed.

### 12.3 Idempotency and duplicate protection

- Each client-originated operation must have a stable identity across retries.
- Repeated delivery of the same operation must not create duplicate Orders, payments, cash movements, refunds, or Business Date transitions.
- Idempotency scope, retention, conflict behavior, and uniqueness constraints require detailed API/database design.
- Two distinct operations with identical payloads must not be mistaken for the same operation solely because their amounts and contents match.

### 12.4 Pending and failed states

Pending does not mean successful. A queued offline payment is not necessarily processed, captured, or settled. The system must expose its actual state and avoid reporting it as paid until supported evidence confirms the relevant state.

Recovery must retain failed attempts and provider responses, and must reconcile by stable external/client identifiers before attempting a new financial action.

## 13. Exception handling and recovery matrix

The following matrix defines target behavior. Whether an exception blocks finalization is policy-dependent unless stated otherwise.

| ID | Scenario | Required system behavior | Finalization implication |
|---|---|---|---|
| EX-01 | Cash Session remains open | Show session, cash scope, responsible actor, age, and reason; do not silently close it. | Review; policy decides whether it blocks. |
| EX-02 | Cash variance exists | Preserve expected/count values, difference, reason, actor, and approval history. | Blocks unless an explicit permitted exception is approved. |
| EX-03 | Order remains open | Preserve Order and original Business Date; require completion, transfer, suspension, or documented disposition. | Policy and materiality dependent. |
| EX-04 | Payment is pending | Do not report as successful/paid without confirming evidence; reconcile with provider where available. | May block affected financial finalization. |
| EX-05 | Offline event arrives late | Validate identity, time evidence, Store scope, and policy version; retain receipt time. | May require adjustment or review. |
| EX-06 | Register close fails | Keep session non-closed; retain failure details and allow safe retry/review. | Usually separate from period finalization; check policy. |
| EX-07 | Employee Shift ends without cash handover | Keep outstanding accountability assigned; require handover or authorized exception. | May block cash-related finalization. |
| EX-08 | Server is unavailable during cutoff | Recover from durable transition state and unique operation identity. | Do not finalize while the period assignment is ambiguous. |
| EX-09 | Policy changes during transition | Reject, defer, or resolve through an explicitly safe effective boundary. | Transition must use one known policy version. |
| EX-10 | Same event is delivered repeatedly | Deduplicate by stable operation identity; preserve retry evidence. | No impact if safely deduplicated. |
| EX-11 | Device clock is untrusted | Preserve claimed time, mark trust failure, and require defined review/assignment policy. | May block affected period. |
| EX-12 | Event arrives after period finalization | Create linked adjustment/supplementary record; preserve original final snapshot. | Original period remains finalized. |
| EX-13 | Provider succeeded but callback is delayed | Reconcile against provider reference/status; do not initiate a duplicate charge. | May remain pending until confirmed. |
| EX-14 | Handover is rejected | Preserve outgoing responsibility until a valid alternate handover/resolution occurs. | May block affected cash finalization. |
| EX-15 | Transition partially completed before crash | Inspect durable operation state and resume only idempotent unfinished work. | Keep transition status explicit until resolved. |
| EX-16 | Register is closing with open Orders | Require an explicit disposition/transfer; do not discard or silently reassign Orders. | Register close may be blocked by its own policy. |

## 14. Authorization, approval, and audit

### 14.1 Authorization

Backend authorization is authoritative. UI visibility is not an access-control boundary.

Permission checks must consider the authenticated actor, tenant/store scope, resource ownership, action, capability/plan constraints, and relevant policy. A role name alone does not grant every operational action.

### 14.2 High-risk actions

The following actions require explicit permission and auditable reason; some may require dual control according to policy:

- Approving cash variance or exception.
- Completing or overriding a cash handover.
- Adjusting a financial record.
- Finalizing a Business Date/financial period with unresolved exceptions.
- Changing Store timezone or Business Date policy.
- Reassigning a committed event's Business Date.
- Performing exceptional correction against a finalized period.

Dual control must prevent the same actor from satisfying both maker and approver roles when the policy requires independent approval.

### 14.3 Audit facts and reconstructable history

Owner requirement recorded 2026-11-05: critical transactions and comparable high-impact actions must have clear, sufficiently complete, easy-to-review history so an authorized reviewer can reconstruct what happened and audit it. This is a cross-domain product requirement.

For a critical action, the target audit trail should answer: who/what actor performed or initiated it; who was the effective/delegated actor where relevant; what action was attempted; which tenant, Store, resource, and fields were affected; when it occurred and when the server recorded it; where it originated (terminal/device/channel/provider); what the outcome was; why it was performed or rejected; what changed (before/after or meaningful field diff); who approved it; and which related command, event, Order, Payment, Cash, Inventory, or exception records belong to the same operation.

Examples of high-impact events include price/discount overrides, Order amendments and cancellation, Payment capture/void/refund, cash movements and variances, handover/reconciliation, stock adjustments/waste/returns, role/permission changes, policy changes, manual lifecycle overrides, exports of sensitive business reports, and privileged audit access. This is a risk-based baseline, not an exhaustive final taxonomy.

The domain that owns the business fact remains responsible for defining its event meaning. Shared audit infrastructure may standardize recording, integrity, search, and export but must not replace domain ledgers or become owner of every domain's state.

For successful critical state changes, the audit fact should be committed atomically with the business mutation. A best-effort asynchronous listener must not be the sole source of critical audit evidence. Denied/failed attempts and security events need their own reliable recording path even when no business mutation commits.

Audit history should be append-only in ordinary application workflows and tamper-evident, access-controlled, monitored, and correctable only through linked correction/compensating records. Do not log passwords, access tokens, secrets, full card data, or unnecessary personal data. Exact event taxonomy, atomicity/failure classes, retention, read/export permissions, privacy controls, and integrity mechanism remain subject to OAD-027 and Documents 04/05.

## 15. Owner and multi-Store operational visibility

A tenant-level operational view should provide Store-level drill-down and clearly distinguish:

- Store lifecycle and current operating mode.
- Active Business Date and prior periods awaiting finalization.
- Register availability and failed close/rollover operations.
- Employee shifts and unresolved responsibility handovers.
- Open Cash Sessions, reconciliation status, and variance.
- Open Orders and cross-date Orders.
- Pending, failed, or delayed payments.
- Offline events awaiting synchronization or review.
- Finalization state, outstanding exceptions, approver, and responsible owner.
- Failed/retryable background transitions and last successful processing time.

A dashboard must not present an unresolved value as final. It should expose why a period is pending and which actor/team is responsible for the next action.

Cross-Store reports must support both Store-local Business Date comparisons and a common absolute time range. The selected reporting basis must be explicit.

## 16. Configuration profiles: UMKM through enterprise

The Core lifecycle model is shared. Complexity is introduced through approved policy and capability configuration, not by creating separate foundational domains.

Examples of configurable controls:

| Control | Simpler profile | More controlled profile |
|---|---|---|
| Cash opening | Operator enters float | Supervisor verifies float |
| Cash handover | One outgoing/incoming acknowledgement | Dual acknowledgement and optional supervisor review |
| Cash count | Declared count | Blind count and controlled reveal |
| Variance | Owner review | Thresholds, reason codes, escalation, independent approval |
| Finalization | Authorized owner finalizes | Review queue and multi-step approval |
| Monitoring | Store dashboard | Multi-Store control center and exception escalation |

These are examples, not mandatory package definitions. Plan/Capability controls feature availability; Permission controls who may perform an action; Store policy controls the allowed operating procedure. These concepts must remain distinct.

## 17. Cross-lifecycle invariants

The following rules are proposed platform-level invariants:

| ID | Invariant |
|---|---|
| CL-01 | Business Date transition does not automatically close Register Session. |
| CL-02 | Business Date transition does not automatically complete Employee Shift. |
| CL-03 | Business Date transition does not automatically close Cash Session. |
| CL-04 | Business Date transition does not automatically close Store lifecycle or any optional Store Session. |
| CL-05 | Employee Shift completion does not automatically close Cash Session. |
| CL-06 | Register Session closure does not automatically close Cash Session. |
| CL-07 | Cash Session closure does not automatically imply reconciliation completion. |
| CL-08 | Cash reconciliation does not automatically finalize Business Date. |
| CL-09 | A prior period awaiting review does not automatically prevent the next Business Date from becoming active. |
| CL-10 | An Order retains its committed originating Business Date attribution. |
| CL-11 | Payment, refund, capture, settlement, and receipt events preserve their own timestamps and references. |
| CL-12 | Finalized period history is not silently mutated. |
| CL-13 | Every handover and financial correction preserves actor attribution and audit history. |
| CL-14 | Retried operations do not create duplicate business or financial effects. |
| CL-15 | Tenant/store authorization is enforced by backend contracts and persistence/query boundaries. |
| CL-16 | An unresolved exception remains visible even if policy permits the process to continue. |

## 18. Conceptual end-to-end scenario: Continuous Store

Illustrative minimarket with two registers and a 04:00 Store-local cutoff:

1. At 03:50, Business Date D is ACTIVE; Register 1 and Register 2 are active; Employee A is working; a Cash Session is open.
2. At 04:00, the Business Date transition succeeds. D becomes ENDED and D+1 becomes ACTIVE. No register, shift, cash session, or open Order is automatically closed.
3. At 04:10, Register 1 performs a controlled rolling close while Register 2 continues serving customers.
4. At 04:15, Employee A hands over cash responsibility to Employee B. The handover records count/acknowledgement and any variance. Employee A's shift may then complete.
5. At 04:30, the prior Cash Session may still be awaiting reconciliation. Its status and responsible reviewer remain visible; Store trading continues.
6. An Order created before cutoff but paid after cutoff retains its originating Business Date while the payment event records its own time/date.
7. Later, authorized personnel review cash, payments, offline events, and open Orders. The period is finalized only when its required conditions are met or permitted exceptions are approved.
8. After finalization, a late event is handled through a linked adjustment/supplementary record, not silent editing of the final period.

This is a target behavior example, not a universal sequence. Actual close timing, cash policy, and approval steps are configurable within approved platform constraints.

## 19. Domain ownership and unresolved design decisions

Document 03 remains authoritative for the domain catalog and boundary decisions. This specification does not independently assign ownership where the catalog has left it open.

The following questions require resolution before detailed implementation. The Business Calendar ownership, initial policy-option, global-timezone-foundation, domain-owned-event-time, and historical-protection principles in items 2–4 have been approved by the Owner on 2026-11-05; the remaining technical details are delegated for architecture design and are not yet implementation approvals.

1. Is there a concrete store-wide operational lifecycle that cannot be represented by Store lifecycle/configuration, Business Date, Register Session, Employee Shift, or Cash Session? If yes, what distinct resource, owner, state transitions, invariants, and operational outcome justify Store Session?
2. **Principle approved:** Business Calendar is the Core bounded-context owner of shared Business Date policy application and calculation; Store remains authoritative for Store identity, timezone, operating mode, and configuration. **Still to design:** final aggregate responsibilities, policy-version binding, period identity, transition/catch-up contracts, and detailed module interactions.
3. **Principle approved:** support both CALENDAR_DAY (00:00 Store-local) and FIXED_LOCAL_CUTOFF as initial policy options, independent of Scheduled/Continuous operating mode and opening hours. **Still to design:** defaults, configuration UX, policy validation, effective-date activation, and exceptional boundary changes.
4. **Principle approved:** establish a global IANA timezone foundation, preserve historical attribution, and let each consuming domain select its semantically correct event instant for Business Calendar to resolve. **Still to design:** exact DST gap/overlap behavior, timezone-change activation, per-domain timestamp rules, offline trust/validation, catch-up, and correction policies.
5. Which module/bounded context owns finalization-run metadata, immutable reporting snapshot, period identity, and post-finalization adjustment records? The application-level Period Finalization Coordinator orchestrates but does not automatically own these data.
6. What is the exact Register Session owner and how does it relate to terminal/device identity?
7. Is cash accountability primarily drawer-, till-, register-, cashier-, or policy-scoped, and what concurrent-session combinations are valid?
8. What are the supported Employee Shift-to-Cash Session and Register-to-Cash Session cardinalities?
9. Which exception categories block finalization by default, and which may be approved as exceptions?
10. What is the trusted-time and Business Date assignment policy for each online/offline event type?
11. How are Business Date attribution corrections represented and approved before versus after finalization?
12. What report snapshots, adjustment views, and audit retention rules are required?
13. Which controls are platform invariants, tenant policies, Store policies, vertical defaults, plan capabilities, or permissions?
14. Which lifecycle events require synchronous atomic transactions versus durable asynchronous processing?

Do not resolve these questions by adding schema or API fields before the owning domain and business rules are approved.

### 19.1 Store Session introduction gate

Store Session remains deferred and optional. A proposal must include a real operational scenario that spans the Store as a whole, explain why the existing independent lifecycles cannot model it, identify the resource and accountable owner, define state transitions and recovery, and show at least one invariant that cannot be enforced by existing owners. It must also show how Scheduled and Continuous Stores behave without forcing every Store or vertical into the concept. If these tests cannot be met, do not create a Store Session domain or persistence model.

### 19.2 Period Finalization Coordinator implementation gate

Before implementation, the design must assign the period/snapshot/run data owners; define the readiness contracts and consistency boundary; classify which exceptions block versus require approved exception; specify policy versioning and approval separation; define idempotency and recovery; and prove that late events create adjustments without mutating the final snapshot. The coordinator must not bypass source-domain contracts or hold a long-running cross-domain transaction.

## 20. Verification scenarios required before implementation acceptance

The eventual implementation must prove at least the following with automated tests and, where relevant, integration tests:

- A Business Date transition does not close an active Register Session, Employee Shift, Cash Session, or open Order.
- One Store can have a new active Business Date while a prior period remains pending review.
- A retry of the same transition cannot create a second active period or duplicate side effects.
- A transition interrupted by process/server failure can be recovered deterministically.
- A register can roll over while another register remains available, subject to configured operational constraints.
- A Register Session can close without silently closing its Cash Session.
- An Employee Shift can complete only after required responsibility handover or an explicitly authorized exception.
- Cash Session can close while reconciliation remains pending where policy permits, and the pending accountability remains visible.
- Cash handover rejection does not silently transfer responsibility.
- A cash variance cannot be erased by closing a session or finalizing a period.
- An Order created before cutoff retains its original Business Date after payment or fulfillment on a later date.
- Payment, refund, capture, settlement, and receipt dates remain distinguishable.
- Duplicate offline delivery does not duplicate Order, payment, cash movement, or refund.
- Untrusted device time cannot silently override Store policy.
- A late event after finalization creates a traceable adjustment/supplementary record and does not mutate the final snapshot.
- Backend authorization prevents cross-tenant/store access and unauthorized exception/finalization actions.
- Audit history identifies human and system actors and correlates related lifecycle actions.
- Multi-Store reporting can distinguish Store-local Business Date from common absolute time windows.

Detailed test IDs, fixtures, and traceability mapping belong in Document 09 and implementation-phase verification artifacts.

## 21. Relationship to other architecture documents

| Document | Responsibility relative to this specification |
|---|---|
| 03 — Domain Catalog and Boundaries | Defines domain ownership and boundaries. This document elaborates operational behavior without replacing it. |
| 04 — Dependency and Integration Rules | Governs how lifecycle-owning modules coordinate through contracts, events, and transactions. |
| 05 — Database and Migration Strategy | Governs persistence design, constraints, migration, idempotency storage, and historical data protection. |
| 06 — API Contract Strategy | Governs external command/query contracts and compatibility. |
| 07 — Final Backend Refactor Roadmap | Governs when and under what gates implementation work may proceed. |
| 09 — Verification and Quality Matrix | Defines test strategy and evidence required to prove lifecycle invariants. |

If a conflict is found, do not silently duplicate or override another document's authority. Record the conflict, identify the owning document/decision, and resolve it through the architecture decision process.

## 22. Research basis and operational references

The following vendor documentation informed the operational patterns in this specification. These references are evidence of real product patterns, not instructions to copy a vendor's implementation or proof that every pattern fits every ZiroPOS vertical.

1. **Oracle Retail Xstore — 24/7 Trading Environment (25.0).** Documents rolling register close, keeping at least one register available, distinction between retail period and register session, and deferred cash management.  
   https://docs.oracle.com/en/industries/retail/retail-xstore-point-of-service/25.0/rpxmo/24-7-trading-environment.htm
2. **Oracle Retail Xstore — 24/7 Trading Environment (23.0).** Provides additional detail on register rollover, reconciliation separation, and end-retail-period processing.  
   https://docs.oracle.com/en/industries/retail/retail-xstore-point-of-service/23.0/rpxmo/24-7-trading-environment.htm
3. **Shopify Help Center — Cash register management.** Describes register sessions, starting float, cash in/out, final count, and session reports.  
   https://help.shopify.com/en/manual/sell-in-person/shopify-pos/cash-register-management
4. **Shopify Help Center — Managing register sessions from the Shopify POS app.** Describes session close, counted cash, float, and session history.  
   https://help.shopify.com/en/manual/sell-in-person/shopify-pos/cash-register-management/register-sessions-in-shopify-pos
5. **Square Developer — Use the Point of Sale API in Offline Mode.** Describes queued offline payments, client transaction identity, reconnection processing, and limitations.  
   https://developer.squareup.com/docs/pos-api/cookbook/offline-mode
6. **Square Developer — Offline Payments (Mobile Payments SDK).** Describes queued/uploaded/failed-to-upload states, device-local queue behavior, and the risk of losing unprocessed offline payments if device data is removed.  
   https://developer.squareup.com/docs/mobile-payments-sdk/ios/offline-payments
7. **IANA Time Zone Database.** Defines the global regional timezone rule data and documents that political authorities can change boundaries, UTC offsets, and daylight-saving rules.  
   https://www.iana.org/time-zones
8. **Oracle Java SE — ZoneRules.** Documents normal, gap, and overlap cases and the explicit APIs for inspecting valid offsets and transitions.  
   https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/zone/ZoneRules.html
9. **MySQL 8.4 Reference Manual — DATE, DATETIME, and TIMESTAMP Types.** Documents the TIMESTAMP range and connection-timezone conversion behavior relevant to UTC persistence design.  
   https://dev.mysql.com/doc/refman/8.4/en/datetime.html
10. **Midtrans — Transaction Status.** Distinguishes authorization, capture, settlement, refund, partial refund, cancellation, and pending states; provider status semantics must be mapped explicitly.  
    https://docs.midtrans.com/reference/transaction-status
11. **DANA — Payment Services Settlement File Specification.** Separates transaction date/time from settlement date/time and identifies distinct capture, refund, cancel, and acquiring-order records.  
    https://dashboard.dana.id/api-docs-v2/guide/settlement-file/payment-services
12. **Square Developer — Orders API: Create Orders and Order Fulfillments.** Demonstrates draft versus open order states and separate fulfillment progression/timestamps.  
    https://developer.squareup.com/docs/orders-api/create-orders
    https://developer.squareup.com/docs/orders-api/fulfillments
13. **Toast Developer — Tracking Order Fulfillment.** Describes order receipt, kitchen firing, preparation, and delivery/provision as separate operational steps, including approval and scheduled-order cases.  
    https://doc.toasttab.com/doc/platformguide/platformOrdersTrackFulfillment.html
14. **Microsoft Learn — Inventory Posting Profiles.** Distinguishes physical inventory date from financial inventory date and describes separate physical and financial posting stages.  
    https://learn.microsoft.com/en-us/dynamics365/finance/general-ledger/inventory-posting-profiles

Vendor features and constraints may change. Re-check current provider documentation and contracts during detailed integration design.

## 23. Change history

| Version | Date | Changes | Status |
|---|---|---|---|
| 0.1 | 2026-11-05 | Initial operational lifecycle specification: Store operating modes, Business Date, transition process, Register Session, Employee Shift, Cash Session/handover/reconciliation, Order/Payment cross-date rules, finalization, offline/recovery, exception matrix, authorization/audit, and verification scenarios. | PROPOSED |
| 0.2 | 2026-11-05 | Strengthened application-level Period Finalization Coordinator boundary, readiness evidence, consistency barrier, idempotent recovery, period/snapshot ownership gates, Finance-domain qualification criteria, and evidence gate for optional Store Session; aligned transaction/event coordination with Documents 03–05 | PROPOSED |
| 0.3 | 2026-11-05 | Added Business Calendar candidate ownership, ACTIVE/ENDED Business Date Period lifecycle, CALENDAR_DAY/FIXED_LOCAL_CUTOFF policy, timezone/DST handling, effective-dated policy changes, event-specific and offline attribution, idempotent transition/catch-up, cross-Store reporting, and verification invariants | PROPOSED — detailed design pending owner review |
| 0.4 | 2026-11-05 | Recorded Owner approval of Business Calendar ownership direction, both initial Business Date policy options, independence from Scheduled/Continuous operating mode, global timezone foundation, domain-owned event instants, and protection against silent historical reattribution; detailed technical rules remain proposed | PROPOSED — detailed design continues |
| 0.5 | 2026-11-05 | Deepened period-interval resolution, policy-change bridge periods, explicit DST gap/overlap handling, offline time evidence, Store-scoped transition serialization, confirmed-attribution consistency, empty-period catch-up proposal, and cross-document persistence constraints | PROPOSED — technical refinement; owner review remains open |
| 0.6 | 2026-11-05 | Expanded event-time attribution across Order, Payment, Refund/Void, Cash, Inventory, and offline events; separated operational events from provider settlement, physical inventory movement, financial posting, and accounting/tax dates; aligned event-specific semantics with Documents 04–06, 09, and OAD-010–013 | PROPOSED — domain policies remain open for Owner review |
| 0.7 | 2026-11-05 | Recorded Owner-approved Order/Payment lifecycle direction and cross-domain auditability requirement; separated Order commitment from fulfillment, clarified payment gates and multiple payments, and expanded reconstructable critical-action history, atomic audit expectations, and audit integrity principles | PROPOSED — detailed policies and OAD-027 technical contract remain open |

## 24. Approval record

**Owner-approved design direction (2026-11-05):** The high-level operating and lifecycle separation principles in Section 2.1 and the coordination directions for transaction ownership, durable event delivery where required, Business Date transition boundaries, Cash Handover ownership, application-level financial finalization coordination, and optional/evidence-gated Store Session are recorded as approved direction. The Owner also approved the Order/Payment direction that Order commitment, fulfillment, and Payment remain distinct lifecycles; Order amendments and later events must preserve history; payment timing is policy-driven; and authorization is not universally equivalent to successful payment. The Owner stated that critical transactions and comparable high-impact actions must have clear, complete, easily auditable history across ZiroPOS domains. The Owner also approved the Business Calendar principles: Business Calendar owns shared Business Date policy application/calculation; both CALENDAR_DAY and FIXED_LOCAL_CUTOFF are supported as initial options independently of Scheduled/Continuous operating mode; the timezone foundation is global and IANA-based; consuming domains select their semantically correct event instants; and historical attribution is protected from silent retroactive changes.

**Technical design delegated for further architecture work (2026-11-05):** The Owner delegated detailed technical design to the architecture work, including exact timezone/DST resolution, policy-version activation semantics, per-domain event attribution rules, offline trust/fallback, catch-up, authorization, persistence, API, concurrency, verification, vertical-specific Order acceptance and fulfillment rules, payment timing matrices, provider success mapping, and the detailed audit contract (event taxonomy, atomicity/failure handling, integrity, retention, privacy, and audit access). These details remain proposals until reviewed at the appropriate decision gates. The Owner's approval of the principles does not mean every proposed implementation detail in Sections 5.5–5.16 is approved.

**Document approval:** Pending. Approval of the high-level direction does not approve every proposed state name, transition guard, exception policy, domain owner, database schema, API contract, or implementation detail in this document.

**Implementation authorization:** This document alone does not authorize implementation or bypass the approved roadmap, phase gates, architecture decisions, security review, or database migration requirements.
