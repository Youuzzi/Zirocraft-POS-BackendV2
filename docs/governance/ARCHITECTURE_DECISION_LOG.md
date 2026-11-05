# ZiroPOS --- Architecture Decision Log

**Document ID:** ZP-GOV-ADR-REG-001\
**Status:** Active draft register\
**Rule:** Only explicitly approved decisions are marked ACCEPTED.

------------------------------------------------------------------------

## How to use this log

Record each material architecture decision. Do not silently edit an
accepted decision. If it changes, add a superseding entry and link the
previous decision.

Each entry includes: - ID and date. - Status: PROPOSED, ACCEPTED,
SUPERSEDED, or REJECTED. - Context/problem. - Decision. -
Alternatives. - Consequences. - Evidence. - Owner approval.

## ADR-0001 --- Modular Monolith as Initial Architecture

**Status:** ACCEPTED — high-level initial architecture direction only\
**Proposed:** 2026-11-02\
**Owner approval:** 2026-11-05

### Context

ZiroPOS requires shared platform foundations and multiple specialized
business workflows. Distributed services would add operational
complexity before module boundaries and domain behavior are proven.

### Accepted decision

Start with one primary backend application as a Modular Monolith using
shared core, specialized business domains, platform modules, and
infrastructure adapters. Consider service extraction only when real
business, scale, team, deployment, or operational evidence justifies it.

### Alternatives

-   Continue with unrestricted layered monolith.
-   Split into microservices immediately.
-   Separate application per business vertical.

### Consequences

-   Requires explicit module boundaries and dependency enforcement.
-   Allows simpler transactions and deployment initially.
-   Future service extraction remains possible if justified by evidence.

### Approval

**Approved by the project owner on 2026-11-05.** The high-level Modular
Monolith direction is recorded in Document 00 and the approved
constitutional principles in Document 01.

**Scope limit:** This acceptance confirms the initial architecture
style and one-primary-application direction only. It does not approve
the complete package blueprint in Document 02, every domain placement,
database/API design, or any implementation/package migration. Those
remain governed by their owning documents and roadmap gates.

------------------------------------------------------------------------

## ADR-0002 --- Shared Core Must Not Depend on Business Verticals

**Status:** PROPOSED\
**Date:** 2026-11-02

### Context

F&B, Retail, and Service workflows overlap in some primitives but have
distinct lifecycle and operational rules.

### Proposed decision

Shared core may expose stable contracts used by vertical modules. Core
must not import or depend on specialized business modules.

### Consequences

-   Vertical-specific workflows remain isolated.
-   Similar concepts must be evaluated for semantic equivalence before
    sharing.
-   Cross-vertical reuse requires explicit design.

### Approval

Pending.

------------------------------------------------------------------------

## ADR-0003 --- Role, Permission, and Capability Are Separate

**Status:** PROPOSED\
**Date:** 2026-11-02

### Context

The platform must support plan-enabled features and user-level
authorization independently.

### Proposed decision

Model role, permission, capability, and user assignment as distinct
concepts.

### Consequences

-   Effective access requires both product entitlement and user
    authorization.
-   Frontend visibility is not a security control.
-   The exact assignment scopes and persistence model require further
    design.

### Approval

Pending.

------------------------------------------------------------------------

## ADR-0004 --- Backend Is the Business and Security Authority

**Status:** PROPOSED\
**Date:** 2026-11-02

### Context

Client state can be manipulated and cannot establish authoritative
business truth.

### Proposed decision

Backend validates scope, authorization, business policies, financial
calculations, inventory changes, and lifecycle transitions.

### Consequences

-   API contracts must carry intent, not trusted calculated outcomes.
-   Frontend may show provisional values but backend
    recomputes/validates.
-   Security tests must call endpoints directly.

### Approval

Pending.

------------------------------------------------------------------------

## ADR-0005 --- Lifecycle Separation

**Status:** PROPOSED\
**Date:** 2026-11-02

### Context

The previous roadmap identifies distinct store, employee, cash, order,
payment, kitchen, and fulfillment lifecycles.

### Proposed decision

Keep separate lifecycles and state transitions where ownership and
invariants differ.

### Consequences

-   More explicit domain contracts.
-   Avoids hidden transitions and overloaded status enums.
-   Exact aggregates and state machines remain subject to domain design.

### Approval

Pending.

------------------------------------------------------------------------

## ADR-0006 --- Evidence-Based Checkpoint Governance

**Status:** PROPOSED\
**Date:** 2026-11-02

### Context

Build success or source inspection alone cannot prove every runtime or
security claim.

### Proposed decision

Use explicit evidence labels and phase checkpoints. No phase advances
past a blocking unresolved risk without owner approval.

### Consequences

-   Reports include coverage and limitations.
-   Diagnostic tests are distinguished from regression tests.
-   AI agents cannot silently alter roadmap or claim unobserved
    behavior.

### Approval

Pending.

------------------------------------------------------------------------

## ADR-0007 --- Target Package Hierarchy

**Status:** PROPOSED\
**Date:** 2026-11-02

### Context

The project needs a stable package blueprint before broad package
migration.

### Proposed decision

Use top-level `bootstrap`, `core`, `business`, `platform`, and
`infrastructure`, with the detailed hierarchy in
`02_TARGET_PACKAGE_STRUCTURE.md`.

### Consequences

-   Existing files require file-by-file mapping.
-   Do not create empty placeholder classes.
-   Package migration occurs only after dependency and
    reflection/component-scan analysis.

### Approval

Pending.

------------------------------------------------------------------------

## ADR-0008 --- V9 SQL Artifact Is the Owner-Confirmed Database Baseline

**Status:** ACCEPTED — owner-confirmed baseline artifact; deployment parity and upgrade path remain unverified\
**Date:** 2026-11-02

### Context

The project owner explicitly confirmed that ZiroPOS uses
`db/v9/ziropos_v9_schema.sql`. The file was fetched from the backend
repository on 2026-11-02 (Git blob SHA
`c287d420c59414412bd8a8283fdf290d6121c4e1`). Its header identifies it as
a MySQL 8.4 schema for a new, empty database, creates/uses `ziropos_v9`,
and states that it contains no `DROP` statements.

### Decision

Treat `db/v9/ziropos_v9_schema.sql` as the owner-confirmed V9 schema
artifact and fresh-install baseline for architecture and code review.
Do not treat it as an in-place upgrade migration, and do not claim that
all deployed database instances match it until live schema comparison
has been performed.

### Consequences

-   Architecture and refactor documents must use V9 as their current
    schema reference rather than the historical `db/schema.sql` claim.
-   Database-changing work must preserve V9 constraints and data
    semantics or provide an approved migration decision.
-   Live `information_schema` / `SHOW CREATE TABLE` parity, deployed
    schema inventory, Hibernate DDL behavior, and upgrade/recovery path
    remain verification tasks.
-   The existence of a fresh-install DDL script does not prove a safe
    upgrade from any prior populated database.

### Evidence

-   Owner confirmation in the architecture-planning conversation.
-   Repository file inspection: `db/v9/ziropos_v9_schema.sql`, blob SHA
    above.

### Owner approval

Accepted by explicit owner confirmation of the file currently used.

------------------------------------------------------------------------

## Decision entry template

``` text
ADR-XXXX — Title
Status:
Date:
Context:
Decision:
Alternatives:
Consequences:
Evidence:
Migration / compatibility impact:
Owner approval:
Supersedes:
```

---

## ADR-0009 --- Roadmap Authority Transition

**Status:** ACCEPTED — owner-approved 2026-11-04.
**Date:** 2026-11-04

### Context

The historical roadmap `🔒 FINAL BACKEND REFACTOR ROADMAP.md` states LOCKED and PRIMARY. The proposed roadmap v1.2-draft (`07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md`) replaces v1.1-draft. Master plan §3 and §12 require owner approval before a new roadmap becomes primary.

### Accepted owner decision

1. Roadmap v1.2 at `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` is approved as the primary implementation roadmap.
2. The historical Phase 0–18 roadmap is preserved, not deleted, overwritten, or renamed. Its header is annotated as historical/superseded so it is no longer mistaken for the active primary roadmap.
3. Historical requirements remain traceable through `LEGACY_TO_NEW_ROADMAP_PRESERVATION_MATRIX.md`. A requirement not carried forward must be explicitly recorded as removed with owner approval.
4. Approval applies to the roadmap's direction and baseline phase sequence, provided execution remains aligned with the established ZiroPOS product vision. It does not approve every architecture document, accept unrelated proposed ADRs, close unrelated OADs, or waive phase gates.

### Consequences

- Roadmap v1.2 is the active primary implementation authority from 2026-11-04.
- The historical roadmap remains preserved as a historical record and requirement source for the preservation matrix, not as the active phase sequence.
- Work already performed before this approval is not automatically reversed; it remains subject to evidence and phase review.
- OADs unrelated to roadmap authority remain at their existing statuses.

### Owner approval

Approved by the project owner in the conversation on 2026-11-04: “saya setuju dengan roadmap 1.2v selagi masih sejalan dengan ide saya.”

**Cross-reference:** OAD-034.

---

## ADR-0010 --- Schema Management Mode: `validate` in Deployed Profiles

**Status:** PROPOSED — pending owner approval. Not accepted.
**Date:** 2026-11-04 (v1.2-draft)

### Context

Constitution §13 forbids uncontrolled ORM auto-DDL for production. The historical roadmap requires `spring.jpa.hibernate.ddl-auto=validate`. The repository sets `update` in the main properties file (VERIFIED). ADR-0008 accepts V9 as the fresh-install baseline and states that deployment parity and upgrade are unverified.

### Proposed decision

1. Every deployed profile uses `spring.jpa.hibernate.ddl-auto=validate`.
2. Schema changes go through reviewed migration scripts approved under ADR-0008.
3. `update` is recorded as a gap in the verification matrix until changed. It is not an accepted state.

### Consequences

- Local development profile may be considered separately under OAD-032; this ADR does not decide it.
- Startup fails on schema drift; this is intended.

### Owner approval

Pending.

**Cross-reference:** OAD-032; ADR-0008.


---

## ADR-0011 --- Operational Lifecycle Coordination and Event Delivery Boundaries

**Status:** ACCEPTED — owner-approved 2026-11-05  
**Date:** 2026-11-05

### Context

ZiroPOS must support Scheduled and Continuous Store operations without coupling Business Date transition, Register Session, Employee Shift, Cash Session, Orders, Payments, and financial finalization into one universal open/close workflow. The Modular Monolith also needs explicit transaction ownership and reliable post-commit processing without introducing distributed-system complexity prematurely.

### Accepted decision

1. **Domain ownership and transaction ownership are separate.** Each domain owns its authoritative data and business invariants. An application use case may coordinate a short local atomic transaction through approved module contracts. It may not bypass ownership through cross-module repository access.
2. **Long-running coordination is not one giant transaction.** Workflows spanning separate commits must persist process/run state, explicit step outcomes, idempotency, retry/recovery, and auditable exceptions. A saga/process manager is used only when independently committed or long-running steps justify it.
3. **Durable event delivery is conditional.** When a committed change must reliably trigger asynchronous work, persist an outbox record in the same local transaction as the source change (or use a proven equivalent). Delivery is expected to be at-least-once; consumers must be idempotent. Not every synchronous module call or in-process notification requires an outbox. A message broker is not mandated at this stage.
4. **Business Date transition has a narrow boundary.** The Store supplies authoritative timezone and Store-level configuration references. A shared Business Calendar/operational boundary owns Business Date policy/period/transition. Transition advances the Business Date and records its own outcome; it does not automatically close Store lifecycle, Register Sessions, Employee Shifts, Cash Sessions, or Orders.
5. **Cash Handover is owned by Cash.** Cash owns the handover lifecycle and atomically records the accountability transfer and the cash facts that must agree. Employee Shift and Register workflows interact through contracts and cannot directly mutate Cash-owned data.
6. **Financial finalization starts as application-level orchestration.** A Period Finalization Coordinator collects domain-owned readiness through contracts, applies approved policy, and coordinates a durable finalization run. It does not own or rewrite source-domain facts and is not a ledger. Finalization-run metadata, immutable snapshot, period identity, and adjustment ownership must be assigned explicitly before implementation. A dedicated Finance domain is evaluated only if accounting/ledger/financial-close requirements justify it.
7. **Store Session is optional and evidence-gated.** It is not a mandatory Core domain. Introduce it only when a distinct store-wide operational use case, owner, lifecycle, invariants, and value cannot be represented by existing Store, Business Date, Register, Employee Shift, and Cash lifecycles.

### Consequences

- Business Date transition, Cash Handover, and financial finalization have different owners and atomicity boundaries.
- A coordinator may orchestrate contracts but must not become a god module or a new source of truth for domain facts.
- Readiness evidence must be scoped and version/time-qualified; unknown or stale evidence is not READY.
- Finalization is idempotent and recoverable; retries must not create duplicate snapshots or financial effects.
- Finalized history is immutable through ordinary operations; late events/corrections use linked adjustments.
- Store Session may be omitted entirely if no qualifying use case is demonstrated.
- Outbox, retries, monitoring, retention, and consumer deduplication are part of the reliability design when durable async delivery is required.

### Evidence and references

- Owner-approved ZiroPOS operational lifecycle direction recorded on 2026-11-05.
- `docs/architecture/03_DOMAIN_CATALOG_AND_BOUNDARIES.md` v1.4.
- `docs/architecture/04_DEPENDENCY_AND_INTEGRATION_RULES.md` transaction ownership and event rules.
- `docs/architecture/05_DATABASE_AND_MIGRATION_STRATEGY.md` transaction/consistency rules.
- `docs/architecture/10_OPERATIONAL_LIFECYCLE_SPECIFICATION.md` v0.2.
- Oracle Retail Xstore 24/7 Trading Environment: rolling register close and deferred cash management patterns.
- AWS Prescriptive Guidance — Transactional Outbox and Saga patterns: dual-write risk, local transactions, idempotent consumers, and long-running orchestration.

### Migration / compatibility impact

No schema, API, package, runtime, broker, or implementation change is authorized by this ADR. Any implementation requires the relevant domain design, approved migration, roadmap phase gate, and verification evidence.

### Owner approval

Approved explicitly by the project owner in the conversation on 2026-11-05: agreement to the six proposed coordination directions, with a request to strengthen Financial Finalization and Store Session before documenting them.
