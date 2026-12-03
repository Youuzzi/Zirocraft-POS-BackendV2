# ZiroPOS --- Dependency and Integration Rules

**Document ID:** ZP-ARCH-004\
**Status:** PROPOSED --- Enforce after module boundaries are approved

------------------------------------------------------------------------

## 1. Purpose

This document defines how modules communicate and which dependencies are
allowed. It prevents a modular monolith from becoming a layered monolith
with unrestricted cross-package access.

## 2. Dependency principles

1.  Dependencies point toward stable business abstractions, not
    arbitrary implementation details.
2.  Shared core must not import specialized business modules.
3.  Business modules may depend on approved core contracts.
4.  Platform modules may provide entitlement/configuration services to
    application use cases through explicit contracts.
5.  Infrastructure implements technical interfaces and must not own
    business decisions.
6.  Cross-module repository access is prohibited unless an explicit,
    reviewed contract grants it.
7.  Circular dependencies are prohibited.
8.  Module boundaries must be testable.

## 3. Conceptual dependency map

``` text
                 ┌────────────────────┐
                 │    bootstrap       │
                 │ composition root   │
                 └─────────┬──────────┘
                           │ wires
        ┌──────────────────┼──────────────────┐
        ▼                  ▼                  ▼
     core/*             business/*         platform/*
        ▲                  │                  │
        │                  └──────┬───────────┘
        │                         │ uses approved contracts
        └─────────────────────────┘

                 infrastructure/*
          implements technical adapters
          and framework integration
```

The diagram is conceptual. The exact dependency graph must be generated
from the repository and validated before migration.

## 4. Allowed dependency rules

  ----------------------------------------------------------------------------
  From                    To                      Rule
  ----------------------- ----------------------- ----------------------------
  `bootstrap`             all approved modules    Allowed for
                                                  composition/wiring only

  `core`                  other core contracts    Allowed when no cycle or
                                                  ownership violation results

  `core`                  `business/*`            Forbidden

  `business/*`            approved `core`         Allowed
                          contracts               

  `business/*`            another business        Forbidden by default;
                          vertical                requires explicit
                                                  cross-vertical use case and
                                                  decision

  `platform`              core/platform contracts Allowed through explicit
                                                  interfaces

  `core`                  platform implementation Forbidden; core must not
                                                  depend on
                                                  subscription/configuration
                                                  implementation

  application/domain      infrastructure          Avoid direct dependency; use
                          implementation          ports/contracts where
                                                  appropriate

  infrastructure          domain/application      Allowed to implement
                          contracts               adapters

  frontend                backend internal        Forbidden; frontend consumes
                          packages                public API contracts only
  ----------------------------------------------------------------------------

## 5. Cross-module communication

Use the simplest mechanism that preserves boundaries:

1.  Direct application contract/interface for synchronous use cases.
2.  Domain/application event for decoupled follow-up work where
    asynchronous behavior is justified.
3.  Public API for external clients.
4.  Explicit integration adapter for third-party systems.

Do not introduce a message broker solely because an event concept
exists. In-process events may be sufficient initially. If asynchronous
delivery is required, define durability, retries, ordering,
deduplication, dead-letter handling, and observability.

## 6. Contract design

A cross-module contract should: - Express business intent rather than
persistence structure. - Avoid exposing JPA entities. - Define
identifiers and scope explicitly. - Define failure semantics. - Define
transaction assumptions. - Be versioned or evolved compatibly when
externally consumed. - Avoid leaking framework-specific types unless
deliberately accepted.

## 7. Transaction ownership

The application use case that coordinates an atomic business operation owns or explicitly coordinates its transaction boundary. This does not transfer ownership of the participating domains' data or business rules to the coordinator.

Keep three responsibilities distinct:

1. **Domain/data ownership:** the owning module defines and enforces invariants and is the only module allowed to mutate its authoritative data, through its public contract.
2. **Transaction ownership:** the application use case defines which local database changes must commit or roll back together for one atomic business operation.
3. **Process orchestration:** an application-level coordinator sequences multiple steps over time, handles waiting/retry/exception states, and does not hold a database transaction open while waiting for people, providers, devices, or background work.

For a short synchronous use case in the Modular Monolith, one application transaction may span multiple approved module contracts when all participants share the same local database transaction manager and the atomicity requirement is explicit. Each module still validates its own rules and performs its own writes. Cross-module repository access, direct entity mutation, and hidden side effects remain prohibited. A module contract must state whether it joins the caller's transaction or owns an independent transaction; transaction propagation must never be inferred from package boundaries.

Before introducing a module call, document: transaction initiator/owner; participating contracts; exact rows/facts that are atomic; isolation/locking expectations; failure and rollback behavior; whether any external side effect occurs before or after commit; idempotency key and retry behavior; and post-commit recovery. Keep the transaction short. Do not call payment providers, send email, wait for approval, or run long reconciliation while holding a database transaction.

For a multi-step process that spans separate commits, model a durable process/run state and explicit step outcomes. Use compensation only where a true business reversal exists; do not pretend a compensation erases an already-observed financial or audit fact. A saga/process manager is justified by long-running or independently committed steps, not by every cross-module method call.

Do not assume a call across package boundaries creates a separate transaction.

## 8. Event and side-effect rules

Choose the simplest communication mechanism that satisfies the use case:

- Direct module contract for an immediate synchronous answer or command.
- In-process event for non-critical local notification when loss on process crash is acceptable and no durable downstream obligation exists.
- Transactional outbox (or a demonstrably equivalent durable mechanism) when a committed state change must reliably trigger asynchronous work or publish an integration event.
- External broker only when scale, deployment topology, consumer independence, or delivery requirements justify its operational cost.

The outbox is not required for every event and is not event sourcing. When required, write the domain change and outbox record in the same local database transaction. A separate publisher delivers committed records and retries failures. Design for at-least-once delivery: consumers must be idempotent, use stable event/operation identity, and prevent duplicate business effects. Define retry/backoff, poison-message quarantine/dead-letter handling, replay controls, monitoring/alerting, retention, and ordering only where a specific aggregate requires it. Do not promise global ordering.

An outbox does not make a remote provider call atomic with the local database. For payments and other external effects, use provider idempotency/reference contracts and reconciliation for uncertain outcomes; preserve the distinction between command accepted, provider outcome known, and settlement confirmed.

Events should include, as applicable: stable event identifier; event type and schema version; aggregate/resource reference; tenant/store scope; occurred and recorded times; correlation/causation identifiers; aggregate sequence/version when ordering matters; and minimal payload required by consumers. Never publish secrets or unnecessary personal data.

Every proposed event must identify its producer, consumers, delivery guarantee, duplicate behavior, failure owner, and whether the consumer may safely process it later. OAD-019 remains open for the event-by-event inventory and delivery classification; the principles above are the approved baseline, not blanket approval to emit events everywhere.

## 9. Security context propagation

Every module operation that reads or writes tenant/store data must
receive or resolve an explicit authorized scope.

Background processing must not depend on a request thread-local context
that does not exist in the job execution environment.

System actors must be explicit and distinguishable from human users. A
system actor must not impersonate a real employee or administrator.

## 10. Dependency enforcement

Potential enforcement mechanisms, to be selected after feasibility
audit: - Package visibility and module conventions. - Build modules or
module descriptors if justified. - Architecture tests (for example,
ArchUnit). - Static dependency checks. - Code review checklist. - CI
rules preventing forbidden imports.

Choose enforcement proportional to the current repository and team size.

## 10A. Current CI-enforced dependency baseline

The implementation baseline is executable in `src/test/java/com/zirocraft/pos/architecture/NewCodeBoundaryTest.java`. It currently guards legacy isolation, Core direction, domain/application separation, framework and adapter isolation, bootstrap composition-root isolation, and vertical independence. The test suite is deliberately expanded as real modules appear; empty-package allowances are temporary staging controls, not implementation evidence.

## 11. Integration readiness checklist

A module integration is ready when: - The consuming use case is known. -
Contract owner is known. - Inputs and outputs are explicit. -
Scope/security requirements are explicit. - Transaction and failure
behavior are explicit. - No circular dependency is introduced. -
Integration tests cover success and failure. - Monitoring/correlation is
adequate for critical flows.


## 12. V9 persistence boundary

The owner-confirmed V9 SQL file is a shared physical persistence
baseline, not permission for every module to query or mutate every
table. Domain ownership and module contracts still govern access.
Composite foreign keys in V9 reinforce selected same-store references;
they do not replace application authorization, tenant/store query
scoping, or transaction-level invariants. Cross-domain reads/writes must
use an approved contract or explicitly documented query boundary.


## 13. Application-level lifecycle coordination

A coordinator is an application-layer use case/process manager, not an automatic new domain. It may coordinate approved contracts and durable process state, but it must not become a god module or own source-domain business facts.

For Business Date transition, the Business Calendar/Store-operational owner coordinates only the Business Date period transition and its own durable transition record. It must not close Register Sessions, Employee Shifts, Cash Sessions, Orders, or Store lifecycle as hidden side effects. A durable `BusinessDateAdvanced` event is required only when committed transition state must reliably notify asynchronous consumers; consumers may react within their own ownership boundaries.

For Cash Handover, Cash owns the handover command and the atomic accountability change. Any cash movement/snapshot, outgoing/incoming responsibility, acknowledgement, and handover state that must agree must commit together within Cash's transaction boundary. Employee Shift may request/validate a handover through the Cash contract but cannot write Cash tables or declare the transfer complete independently.

For financial finalization, a Period Finalization Coordinator gathers readiness through domain-owned contracts, evaluates the approved policy, and coordinates a durable finalization run. It does not directly mutate source domains. Readiness responses must be scoped and time/version-qualified; UNKNOWN, stale, or unavailable responses cannot be treated as READY. Finalization metadata and immutable report snapshot ownership must be assigned explicitly before implementation. The coordinator must be idempotent, retryable, observable, and recoverable after process failure.

A coordinator must not hold a single database transaction open across a long-running workflow. It must not make Business Date transition, Cash Handover, or financial finalization imply closure of other independent lifecycles.


## 14. Critical business audit contract

Auditability is a cross-cutting integration requirement, not permission for a central module to own every domain's business facts.

- The source domain defines the meaning of its critical business events and remains authoritative for the underlying Order, Payment, Cash, Inventory, Authorization, or other state.
- A shared audit capability may provide a common recording contract, schema conventions, integrity controls, query/export facilities, and monitoring. It must not infer business meaning from generic entity diffs or write directly into another domain's tables.
- For a successful critical state-changing command, the domain mutation and its required audit fact must commit in the same local transaction. If the required audit write fails, the critical mutation must roll back. Do not defer the only authoritative audit record to a best-effort asynchronous listener.
- For denied attempts, validation failures, suspicious actions, and other events where no business mutation commits, record the security/audit event through a separate reliable path; do not fabricate a successful business change.
- Where a business action also requires a durable integration event, the domain mutation, audit fact, and required outbox record should share the same transaction when all are local persistence responsibilities. The outbox is not a replacement for the audit fact.
- Every record must support correlation to the originating command and related events. Use stable event/operation identity, correlation ID, causation ID, and aggregate/resource reference where applicable.
- Human, system, provider, and delegated/impersonated actors must be distinguishable. A system actor must never be represented as a real employee. Preserve both the initiating actor and effective actor when delegation or approved impersonation is legitimate.
- Audit readers/exporters must use explicit tenant/store scope and authorization. Access to audit history, exports, and privileged audit configuration is itself auditable.
- Cross-module workflows must not make one module's audit write depend on unrestricted repository access to another module. Use an explicit contract and transaction boundary owned by the application use case.

The exact event taxonomy, storage/integrity design, retention, privacy controls, and failure policy remain subject to OAD-027. Audit records are not a replacement for domain ledgers, immutable payment-provider evidence, or operational logs; those records must be correlated where needed.

## 15. Business Date attribution contract

Business Date resolution is centralized behind the Business Calendar application contract. A consuming domain supplies the authorized Store scope, semantically correct event instant, event type/attribution basis, and time-evidence classification. Business Calendar resolves the instant against the effective, persisted Store period timeline and returns a stable period identity and Business Date label. Consumers must not reimplement cutoff arithmetic, infer a period from the current server date, or read Business Calendar persistence directly.

The request/response contract must make explicit, as applicable:
- Tenant and Store scope, validated against the caller's security context (never trusted solely from a request body).
- Absolute event instant and its source (server accepted, verified provider, validated device, or untrusted claim).
- Event type and domain-defined attribution basis.
- Effective Store configuration version, Business Date Policy version, IANA timezone, and resolved offset/rules context.
- Resolved Business Date Period ID, Store-scoped sequence, LocalDate label, and persisted interval boundaries.
- Resolution status: CONFIRMED, PROVISIONAL, REVIEW_REQUIRED, or ADJUSTMENT_REQUIRED; status names are conceptual until the contract is finalized.
- Whether the period already existed or was safely materialized during this operation.
- Correlation and idempotency identity for retries or period materialization.

The consuming domain owns the meaning and selection of the event instant. The following are proposed event categories for contract design; the domain-specific rules remain open under OAD-010 through OAD-013 and are described operationally in Document 10:
- Order: distinguish draft creation, submission receipt, acceptance/commitment, scheduled release, and fulfillment. Only the domain-defined accepted/committed event is the proposed Order-origin attribution.
- Payment: distinguish attempt initiation, authorization, successful capture/charge, and provider settlement/payout. Authorization is not universally equivalent to successful payment; provider-specific state mapping is required.
- Refund/void: distinguish request, approval, execution/success, authorization release, reversal, and provider settlement. A refund is a new linked event, not a rewrite of the original payment.
- Cash: distinguish payment tender, posted drawer movement, physical count, declaration, handover acknowledgement, and reconciliation. Payment and Cash records may be coordinated but retain separate ownership.
- Inventory: distinguish reservation/allocation, physical receipt/issue/consumption/transfer/return/waste/adjustment, and financial inventory posting. The vertical owns the trigger policy; Inventory owns the resulting movement record.
- Offline: distinguish device-claimed occurrence, validated occurrence, server receipt, and later review/correction.

A Business Calendar resolution request represents one specific domain event, not an entire Order/Payment/Refund aggregate. If one aggregate produces several events, each event requiring Business Date attribution receives its own stable event identity and its own resolution. A generic aggregate creation timestamp must never be reused as the timestamp for all its later events.

For a confirmed attribution, the conceptual request must carry a stable domain event ID (or equivalent immutable event key), event type, absolute occurred/accepted instant, timestamp source, validation/evidence classification, Store scope, and correlation to its source aggregate. The response returns the immutable Business Date Period ID, Store sequence, Business Date label, policy/configuration versions, and resolution status. The exact DTO, endpoint, and event taxonomy belong to the later API/domain contract design; this document defines the cross-module dependency and information requirements only.

The application use case owns the transaction boundary. When a business fact requires confirmed Business Date attribution, period resolution/materialization and persistence of that fact must participate in a consistency boundary that prevents the fact from committing with a missing, stale, or contradictory period reference. In the current Modular Monolith direction, this should normally be one local database transaction through module-owned application contracts; it must not be implemented by bypassing module boundaries or directly accessing another module's repository. If the fact is intentionally accepted provisionally (for example, an offline event awaiting validation), its provisional state and evidence must be explicit and must not masquerade as confirmed attribution.

A committed attribution is persisted with the business fact/event and is not recalculated from the current Store timezone or current policy. A correction must use an explicit audited correction/adjustment contract that preserves the original attribution and links the replacement decision.

For normal online commands, use a trusted server-side accepted instant unless a domain-specific verified external event time is authoritative. Provider callbacks must be authenticated and validated by the owning domain; preserve provider event time and server receipt time separately. Offline device timestamps are claims and require validation; uncertain timestamps must be provisional/review-required rather than silently substituted with server receipt time.

Business Calendar may publish a durable BusinessDateAdvanced event only when committed transition state must reliably trigger asynchronous consumers. The event notifies; it does not command consumers to close their independent lifecycles. If publication must be reliable, the transition and outbox record are committed atomically under the existing event-delivery rules.
