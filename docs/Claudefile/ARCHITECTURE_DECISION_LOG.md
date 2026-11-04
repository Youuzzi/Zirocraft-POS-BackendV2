# ZiroPOS --- Architecture Decision Log

**Document ID:** ZP-ARCH-010\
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

**Status:** PROPOSED\
**Date:** 2026-11-02

### Context

ZiroPOS requires shared platform foundations and multiple specialized
business workflows. Distributed services would add operational
complexity before module boundaries and domain behavior are proven.

### Proposed decision

Start with a Modular Monolith using shared core, specialized business
domains, platform modules, and infrastructure adapters.

### Alternatives

-   Continue with unrestricted layered monolith.
-   Split into microservices immediately.
-   Separate application per business vertical.

### Consequences

-   Requires explicit module boundaries and dependency enforcement.
-   Allows simpler transactions and deployment initially.
-   Future service extraction remains possible if justified by evidence.

### Approval

Pending project owner approval.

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

**Status:** PROPOSED — pending owner approval. Not accepted.
**Date:** 2026-11-04 (v1.2-draft)

### Context

The historical roadmap `🔒 FINAL BACKEND REFACTOR ROADMAP.md` states LOCKED and PRIMARY. The proposed roadmap v1.2-draft (`07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md`) replaces v1.1-draft. Master plan §3 and §12 require owner approval before a new roadmap becomes primary.

### Proposed decision

1. The historical roadmap is preserved unchanged. It is not deleted, overwritten, or renamed.
2. Until owner approval, the historical roadmap remains the reference for requirements it states, and v1.2-draft is PENDING OWNER APPROVAL.
3. After approval, v1.2 becomes primary. The historical roadmap is annotated as superseded by a dated note, and its requirements are carried through `LEGACY_TO_NEW_ROADMAP_PRESERVATION_MATRIX.md`.
4. Any requirement not carried forward requires an explicit REMOVED WITH APPROVAL entry.

### Consequences

- No phase is started under v1.2 until approval.
- Work already performed before approval is listed for owner review, not reversed.

### Owner approval

Pending.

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
