# Legacy-to-New Roadmap Preservation Matrix

**Document ID:** ZP-GOV-MTX-004
**Version:** 1.6
**Status:** HISTORICAL / ARCHIVAL — requirement-transition provenance only; not an active phase, acceptance, or evidence authority.

**Purpose:** preserve the historical review record of how requirements from the earlier Phase 0–18 roadmap were compared with the then-approved v1.2 roadmap. The recorded phase references and evidence are historical traceability annotations; they are not independent active phase gates, current acceptance criteria, or current implementation evidence.

**Historical-use limitation:** Do not use this matrix to create active phase dependencies, acceptance criteria, implementation tasks, or retest obligations. Current scope and acceptance must come from current authoritative documents and the active roadmap.

**Status values:** PRESERVED (carried into v1.2 unchanged in substance), REPLACED (moved to a different phase or split; scope is covered), REPLACED WITH OWNER APPROVAL (historical ordering/authority intentionally superseded by the owner-approved v1.2 sequence), DEFERRED (carried but scheduled later, with a stated risk), REMOVED WITH APPROVAL (not carried and requires explicit owner approval), UNRESOLVED (cannot be decided from evidence).

**Authority status:** Roadmap v1.2 at `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` is the owner-approved primary implementation roadmap (2026-11-04; ADR-0009 ACCEPTED). The historical roadmap is preserved as HISTORICAL / SUPERSEDED AS PRIMARY; it is not deleted or overwritten. This matrix retains requirement traceability.

## A. Requirements and principles

| ID | Legacy requirement (historical phase) | Status | New mapping | Evidence | Consequence if not preserved |
|---|---|---|---|---|---|
| L-01 | Modular Monolith (Phase 0, Architecture) | PRESERVED | Phase 0, 20; ADR-0001 | ADR-0001 (ACCEPTED — high-level initial architecture direction only, per canonical ADR register) | Microservice drift without decision |
| L-02 | No big-bang refactor (Phase 0) | PRESERVED | Global rule 1 | Roadmap v1.2 §1 | Unreviewable change |
| L-03 | `spring.jpa.hibernate.ddl-auto=validate` (historical Phase 1 and schema section, line ~1515) | UNRESOLVED | Phase 21 AC21-2; ADR-0010 (PROPOSED); OAD-032 (OPEN) | `application.properties` sets `update` (VERIFIED). The v1.2 roadmap does not establish the production schema mode; the historical `validate` requirement remains unresolved, not accepted or silently restored. | Uncontrolled production schema |
| L-04 | Schema authority is `db/schema.sql` (historical schema section) | REPLACED | V9 baseline per ADR-0008 (ACCEPTED) and owner confirmation G3 | ADR-0008; owner confirmation in this workspace | Two competing authorities if not recorded |
| L-05 | Tenant isolation is fail-closed; no `storeId=1` fallback (Phase 1) | PRESERVED | Phase 2 | `StoreContext` fail-closed (VERIFIED); fallback removed (VERIFIED by grep) | Data leakage |
| L-06 | Role ≠ Capability ≠ Permission (Phase 3) | PRESERVED | Phase 4; ADR-0003 | No capability model exists (VERIFIED) | Hardcoded role logic persists |
| L-07 | Store Session ≠ Employee Shift ≠ Cash Session (Phase 4, 6) | PRESERVED | Phase 6, 8; ADR-0005; ADR-0011 (Store Session remains optional/evidence-gated; Cash Handover has separate ownership) | Only employee shift exists (VERIFIED) | Cash accountability mixed with staff |
| L-08 | Business Date ≠ Calendar Date (Phase 4) | PRESERVED | Phase 6; OAD-006; ADR-0011 (narrow Business Date transition boundary) | `LocalDate.now()` in `openShift` (VERIFIED) | Wrong reports after midnight |
| L-09 | Idle Lock ≠ Logout (Phase 5) | PRESERVED | Phase 7 AC7-4 | Not implemented (UNVERIFIED) | Security and UX confusion |
| L-10 | No silent financial mutation (Phase 6, 8, 10) | PRESERVED | Phase 8, 13; constitution §7 | `openShift` closes previous shift silently (VERIFIED) | Unexplained cash change |
| L-11 | No fake actor identity (Phase 8) | PRESERVED | Phase 18 AC18-3; constitution §7 | Actor may be null in ledger and audit (VERIFIED) | Accountability loss |
| L-12 | No timer-based forced closure and no automatic payment (Phase 6, 8; "12 jam → force close" prohibited) | PRESERVED | Phase 6 AC6-4; Phase 8 AC8-4 | Cleanup is detect-only (VERIFIED); 12-hour threshold has no approved policy | Forced close of open cash |
| L-13 | Lifecycle separation: order, payment, production, fulfillment, inventory, cash (Phase 7) | PRESERVED | Phase 10, 12, 13, 14, 15; ADR-0005, ADR-0011; OAD-010 | `ACTIVE` used for production and payment (VERIFIED) | Dead KDS for pay-first orders |
| L-14 | Payment independent of order lifecycle (Phase 9) | PRESERVED | Phase 12 | No payment table (VERIFIED) | Split and partial payments impossible |
| L-15 | Refund, void, and cancel are distinct (Phase 10) | PRESERVED | Phase 13; OAD-012 | Void only; no refund (VERIFIED) | Financial corrections ambiguous |
| L-16 | Inventory movements are traceable through a ledger (Phase 13) | PRESERVED | Phase 14; constitution §8 | Ledger exists; actor may be null (VERIFIED) | Stock drift without explanation |
| L-17 | Snapshot of line price at creation (roadmap v1.1 decision D6, owner direction) | PRESERVED | Phase 11 AC11-1 | `updateOrder` reprices existing lines (VERIFIED) | Historical totals change |
| L-18 | Explicit removal of an item restores inventory and removes the line (Phase 8) | PRESERVED (direction) | Phase 10 AC10-5; OAD-010 | Omitted lines are retained (VERIFIED) | Stock locked; totals wrong |
| L-19 | KDS status per item and per station (roadmap v1.1 decision D2, owner long-term direction) | PRESERVED | Phase 15; OAD-023 | No station routing; no queue (VERIFIED) | Kitchen cannot be served |
| L-20 | Audit for critical actions (Phase 14) | PRESERVED | Phase 18; OAD-027 | Audit partial (VERIFIED) | Untraceable financial changes |
| L-21 | Reliable event delivery (Phase 14) | DEFERRED | Phase 18; OAD-019 | In-process async only (VERIFIED) | Lost events; phantom events |
| L-22 | Evidence-based checkpoint governance (Phase 0 and governance) | PRESERVED | Phase 0; ADR-0006 | Roadmap v1.2 §0 and §1 rule 8 | Claims without proof |
| L-23 | Frontend is not a security boundary (Phase 17) | PRESERVED | Phase 22; ADR-0004 | Frontend absent (VERIFIED); rule stated | UI-only authorization |
| L-24 | Target package hierarchy (Phase 16) | REPLACED | Phase 20; ADR-0007 (PROPOSED) | Legacy packages (VERIFIED) | Unplanned move |
| L-25 | Audit placed after order work (historical Phase 14 after Phase 7 and 8) | PRESERVED | Phase 18 retains the full audit and observability implementation; an earlier minimum audit-contract gate appears in the superseded historical v1.2-draft only and is not defined in the active roadmap v1.2. OAD-027 is PARTIALLY RESOLVED; technical contract remains open. | Roadmap v1.2 Phase 18; OAD-027 owner requirement recorded 2026-11-05. CG-18 is present in superseded historical v1.2-draft §1A, not in the active roadmap v1.2. | Without a separately approved minimum audit contract, affected money-impacting work could proceed without agreed actor, scope, atomicity, and audit evidence requirements |
| L-26 | Payment and pricing together (historical Phase 9) | REPLACED | Phase 11 and 12 | Split in v1.2 | None if both covered |
| L-27 | Refund, void, and expense together (historical Phase 10) | REPLACED | Phase 8 (expense), 13 (refund, void) | Split in v1.2 | None if both covered |
| L-28 | Table and KDS (historical Phase 11 and 12) | REPLACED | Phase 15 | Merged into F&B vertical | None if both covered |
| L-29 | Inventory, recipe, procurement (historical Phase 13) | REPLACED | Phase 14, 15, 16; OAD-016 | Recipe ownership UNRESOLVED between 14 and 15 | Unclear owner for BOM consumption |
| L-30 | API freeze (historical Phase 15) | REPLACED | Phase 19 | Contract stabilization | None if covered |
| L-31 | Test and hardening (historical Phase 17) | REPLACED | Phase 21 | Hardening | None if covered |
| L-32 | Frontend integration (historical Phase 18) | REPLACED | Phase 22 | Frontend last | None if covered |
| L-33 | Historical header: LOCKED and PRIMARY | REPLACED WITH OWNER APPROVAL | Historical roadmap annotated HISTORICAL / SUPERSEDED AS PRIMARY; v1.2 is primary; ADR-0009 ACCEPTED | Owner approval recorded 2026-11-04 | Two primary authorities |
| L-34 | Historical phase order is LOCKED | REPLACED WITH OWNER APPROVAL | Owner-approved v1.2 baseline phase sequence; any later reordering still requires a new decision | ADR-0009 ACCEPTED; roadmap v1.2 | Unrecorded reordering |
| L-35 | No destructive migration without rollback path (historical migration rules) | PRESERVED | Phase 21; roadmap v1.2 rule 5 | Rule restated | Data loss |

## B. Owner gates (not phases)

| Gate | Question | Status | Reference |
|---|---|---|---|
| G1 | Which roadmap is primary? | DECIDED — v1.2 APPROVED | OAD-034 CLOSED; ADR-0009 ACCEPTED |
| G2 | Keep `payment_method` as interim baseline or revert in favor of a payment table? | UNRESOLVED | OAD-031 |
| G3 | Schema authority | REPLACED (owner confirmed V9 baseline) | ADR-0008 |
| G4 | Creator sets permanent credentials? | UNRESOLVED — historical question only; do not use this row as current implementation direction | Historical AC3-1 provenance only; consult canonical OAD-004 for current decision status and requirements |
| G5 | PIN lockout and reset | UNRESOLVED | OAD-025 |
| G9 | ADMIN may create ADMIN? | UNRESOLVED | OAD-024 |
| G10 | Who may close or add expense to another employee's shift? | UNRESOLVED | OAD-008, OAD-009 |
| G13 | Status of work committed before its phase completed | UNRESOLVED | Section C below |
| G14 | Historical CG catalogue authority | CLOSED — RETIRED AS ACTIVE AUTHORITY (Owner disposition 2026-11-06) | Historical CG records remain archival only; see `ROADMAP_GOVERNANCE_RECONCILIATION_RECORD.md` (ZP-GOV-MTX-005) |

## C. Work already committed before its phase exit

These commits changed behavior or schema in areas owned by phases not yet completed. They are recorded for owner review, not reversed. Commit identifiers are those shown in the terminal output during this workspace session.

| Commit or range | Content (from commit message or session record) | Phase affected | Status |
|---|---|---|---|
| `4dcd1fa` | Category removal catches only business exceptions; stock ledger adjustment sets store and item | 9 | UNRESOLVED (owner review) |
| `1d20595` | Catalog write integration tests | 9 (tests) | UNRESOLVED (test evidence, owner review) |
| `6ae4cb6..29fb375` | Orders: update adds items to managed collection; void restores cash by stored method; `payment_method` column added to `tbl_orders` in V9 baseline | 8, 10, 12, 13, 14 | UNRESOLVED (G2; OAD-031; owner review) |
| `29fb375` | `fix(orders): simpan metode pembayaran di nota, void mengembalikan kas sesuai metode asli, update nota tanpa mengganti koleksi terkelola` | 10, 12, 13 | UNRESOLVED |
| `f886b92` | Architecture documentation pack v1.1 (documentation only) | 0 | Documentation only, no code |

Historical audit-environment note: the sandbox clone used during the original source audit had a different local HEAD (`775209f`) and staged changes. This is not a statement about the current GitHub branch or the owner's current local working tree; those states must be inspected independently.

## D. Historical open-issue snapshot (archive only; consult canonical registers)

| Topic | Historical question at the time of review (not a new decision request) | Current authoritative reference |
|---|---|---|
| Production Hibernate schema mode | Schema mode was unresolved in the historical review; compare deployed-profile validation with explicit exceptions and migration controls only through the current decision process | OAD-032 (OPEN); ADR-0010 (PROPOSED) |
| Item removal semantics | Explicit line-operation semantics were not settled in the historical review | OAD-010; OAD-029 |
| Audit ordering | Audit contract timing and implementation sequencing remained open in the historical review; the former G-C gate is retired | OAD-027 |
| BOM ownership 14 vs 15 | Domain ownership needed confirmation in the historical review | Current domain specifications and the active roadmap; do not infer from this archive |
| Financial finalization period, snapshot/run/adjustment ownership and readiness consistency | Detailed policy and ownership remained open; ADR-0011 supplied coordination direction only | OAD-035 (OPEN); ADR-0011 (ACCEPTED limited scope) |


## E. Governance audit note — 2026-11-06

The active approved roadmap v1.2 contains no Section 1A and defines no `CG-*` contract gates. The earlier attribution of CG-18 to roadmap Section 1A in L-25 was incorrect and has been removed. The Owner closed the historical CG/AC reconciliation items R-01 through R-05 on 2026-11-06. The CG catalogue, dependency graph, and 140 AC matrix remain archival only; no active gate, acceptance baseline, phase mapping, or automatic retest obligation is created. This note does not change any canonical ADR/OAD status.


## F. Owner disposition update — 2026-11-06

G14 is closed as a historical governance question. R-02 through R-05 are retired as pending recommendations: the 140 ACs, same-number phase correspondence, historical evidence statuses, and proposed standing gate system have no active authority. Preserve this matrix as historical requirement-transition traceability only; current implementation decisions must use the active roadmap and current authoritative specifications.

**Interpretation rule:** The status labels in Sections A–D describe the historical review at the time it was made. They do not independently determine present-day requirements or approval. Where a row cites an ADR/OAD, consult that canonical register for its current status and scope. In particular, `UNRESOLVED` in this archive is not a new Owner decision request and does not override a CLOSED/ACCEPTED/OPEN status in the canonical registers.


## G. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.4 | 2026-11-06 | Clarified historical traceability and archival-only authority following Owner closure of R-01 through R-05 | Prior revision |
| 1.5 | 2026-11-06 | Added explicit document-level archival status and clarified that row statuses do not override canonical ADR/OAD registers | Active draft |
