# Phase Dependency Matrix (v1.2-draft)

**Document ID:** ZP-GOV-MTX-002

**Scope:** archival analysis of proposed dependency edges among the 23 phases in the superseded historical v1.2-draft and candidate contract-gate nodes collected during that historical architecture review.
**Status:** HISTORICAL / ARCHIVAL — NOT AN ACTIVE ROADMAP DEPENDENCY AUTHORITY. The graph was checked for structural cycles only; neither source authority nor semantic correctness is established.

**Source provenance and authority limitation (verified 2026-11-06):** the superseded historical draft `docs/governance/07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md` contains Section 1A and the candidate `CG-*` definitions. The active owner-approved roadmap `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` does not carry those gate definitions forward. The `CG-*` nodes and their source edges are historical/proposed material only. They do not create active prerequisites, phase blocks, or implementation gates. The edge graph is retained for historical traceability and structural analysis only; no Owner decision is needed to retire its active authority because it has no such authority. If a current requirement needs cross-phase coordination, define it from current authoritative documents and decisions in the relevant active specification; do not revive this historical graph by default.

## 1. Classifications

- **EXPLICIT:** written in the cited source (roadmap text, register `Blocks:` field, or constitution). If the cited source is the superseded historical v1.2-draft, this classification records historical textual provenance only; it does not grant active-roadmap authority.
- **VERIFIED:** supported by a real schema constraint, code path, or test.
- **INFERRED:** technical analysis, not written as a requirement.
- **UNRESOLVED:** the historical edge cannot be established from a current authoritative source. This label is a provenance/analysis result only; it does not ask the Owner to approve or resolve this archival graph.

**Kind:** `EXIT` = implementation exit of the named phase or a register OAD. `CG` = contract-gate node carried forward from the superseded historical v1.2-draft into this supporting matrix; it is not currently defined by the active approved roadmap.

## 2. Declared edges (machine-checked)

Each row states that the Dependent cannot pass its gate until the Prerequisite is satisfied as stated by Kind.

| # | Dependent | Prerequisite | Kind | Classification | Source |
|---|---|---|---|---|---|
 | 1 | P1 | P0 | EXIT | EXPLICIT | Superseded v1.2-draft: Roadmap Phase 1 preconditions; not independently re-established in active roadmap | 
 | 2 | CG-18 | P0 | EXIT | UNRESOLVED | UNRESOLVED — Section 1A exists only in superseded v1.2-draft, not active roadmap | 
 | 3 | CG-18 | P1 | EXIT | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 4 | P2 | P1 | EXIT | EXPLICIT | Superseded v1.2-draft: Roadmap Phase 2 explicit deps; not independently re-established in active roadmap | 
| 5 | P2 | OAD-001 | EXIT | EXPLICIT | Register OAD-001 blocks Phase 2 |
 | 6 | P3 | P2 | EXIT | EXPLICIT | Superseded v1.2-draft: Roadmap Phase 3 preconditions; not independently re-established in active roadmap | 
 | 7 | P3 | CG-18 | CG | UNRESOLVED | Phase 3 inferred deps (recovery audit); candidate CG node has no approved source definition | 
 | 8 | P4 | P3 | EXIT | EXPLICIT | Superseded v1.2-draft: Roadmap Phase 4 (role from membership, VERIFIED in JwtRequestFilter); not independently re-established in active roadmap | 
 | 9 | P5 | P4 | EXIT | EXPLICIT | Superseded v1.2-draft: Roadmap Phase 5 (INFERRED ordering); not independently re-established in active roadmap | 
 | 10 | P6 | P5 | EXIT | EXPLICIT | Superseded v1.2-draft: Roadmap Phase 6; not independently re-established in active roadmap | 
| 11 | P7 | P4 | EXIT | INFERRED | Phase 7 inferred deps |
 | 12 | P7 | P6 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 7 preconditions; not independently re-established in active roadmap | 
 | 13 | P8 | P6 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 8 preconditions; not independently re-established in active roadmap | 
 | 14 | P8 | P7 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 8 preconditions; not independently re-established in active roadmap | 
 | 15 | P8 | CG-18 | CG | UNRESOLVED | Phase 8 inferred deps (audit); candidate CG node has no approved source definition | 
 | 16 | P9 | P2 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 9 preconditions; not independently re-established in active roadmap | 
| 17 | P9 | OAD-014 | EXIT | EXPLICIT | Register OAD-014 blocks Phase 9 |
 | 18 | CG-9 | OAD-014 | EXIT | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 19 | CG-11 | CG-9 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 20 | CG-11 | CG-18 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 21 | CG-11 | OAD-015 | EXIT | UNRESOLVED | Register OAD-015; candidate CG node has no approved source definition | 
 | 22 | CG-10 | CG-11 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 23 | CG-10 | CG-18 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 24 | CG-10 | OAD-010 | EXIT | UNRESOLVED | Register OAD-010; candidate CG node has no approved source definition | 
 | 25 | P10 | P8 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 10 preconditions; not independently re-established in active roadmap | 
 | 26 | P10 | P9 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 10 preconditions; not independently re-established in active roadmap | 
 | 27 | P10 | CG-10 | CG | UNRESOLVED | Phase 10 exit requires its contract; candidate CG node has no approved source definition | 
 | 28 | P10 | CG-11 | CG | UNRESOLVED | Superseded v1.2-draft: Phase 10 preconditions; candidate CG node has no approved source definition; not independently re-established in active roadmap | 
 | 29 | P10 | CG-18 | CG | UNRESOLVED | UNRESOLVED — Phase 10 candidate CG-18 prerequisite; no approved definition or acceptance evidence | 
 | 30 | P11 | P9 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 11 explicit deps (price reference); not independently re-established in active roadmap | 
| 31 | P11 | P5 | EXIT | INFERRED | Phase 11 inferred deps (tax config) |
 | 32 | P11 | CG-18 | CG | UNRESOLVED | Phase 11 inferred deps (discount approval); candidate CG node has no approved source definition | 
 | 33 | P12 | P10 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 12 explicit deps (allocation to order balance); not independently re-established in active roadmap | 
 | 34 | P12 | P11 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 12 preconditions; not independently re-established in active roadmap | 
 | 35 | CG-12 | CG-10 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 36 | CG-12 | CG-11 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 37 | CG-12 | OAD-011 | EXIT | UNRESOLVED | Register OAD-011; candidate CG node has no approved source definition | 
 | 38 | CG-8 | CG-18 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 39 | CG-14 | CG-9 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 40 | CG-14 | CG-10 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 41 | CG-14 | CG-18 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 42 | CG-13 | CG-8 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 43 | CG-13 | CG-10 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 44 | CG-13 | CG-12 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 45 | CG-13 | CG-14 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 46 | CG-13 | CG-18 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 47 | P14 | P9 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 14 preconditions; not independently re-established in active roadmap | 
 | 48 | P14 | P10 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 14 preconditions; not independently re-established in active roadmap | 
 | 49 | P14 | CG-13 | CG | UNRESOLVED | Superseded v1.2-draft: Phase 14 explicit deps (movement types, contract only); candidate CG node has no approved source definition; not independently re-established in active roadmap | 
 | 50 | P14 | CG-14 | CG | UNRESOLVED | Phase 14 deliverable D14-1; candidate CG node has no approved source definition | 
 | 51 | P13 | P8 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 13 explicit deps (cash adjustment); not independently re-established in active roadmap | 
 | 52 | P13 | P10 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 13 explicit deps (void command semantics); not independently re-established in active roadmap | 
 | 53 | P13 | P12 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 13 explicit deps (payment reversal); not independently re-established in active roadmap | 
 | 54 | P13 | P14 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 13 explicit deps (inventory consequences); not independently re-established in active roadmap | 
 | 55 | P13 | CG-13 | CG | UNRESOLVED | UNRESOLVED — Phase 13 candidate CG-13 prerequisite; no approved definition or acceptance evidence | 
 | 56 | P13 | CG-18 | CG | UNRESOLVED | Superseded v1.2-draft: Phase 13 explicit deps (audit minimum contract); candidate CG node has no approved source definition; not independently re-established in active roadmap | 
 | 57 | P15 | P4 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 15 preconditions (capabilities); not independently re-established in active roadmap | 
 | 58 | P15 | P10 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 15 preconditions; not independently re-established in active roadmap | 
 | 59 | P15 | P14 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 15 preconditions; not independently re-established in active roadmap | 
 | 60 | P15 | CG-19 | CG | UNRESOLVED | Superseded v1.2-draft: Phase 15 preconditions (API conventions); candidate CG node has no approved source definition; not independently re-established in active roadmap | 
 | 61 | P15 | CG-23 | CG | UNRESOLVED | Superseded v1.2-draft: Phase 15 explicit deps (OAD-023); candidate CG node has no approved source definition; not independently re-established in active roadmap | 
 | 62 | P16 | P9 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 16 preconditions; not independently re-established in active roadmap | 
 | 63 | P16 | P10 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 16 preconditions; not independently re-established in active roadmap | 
| 64 | P16 | P13 | EXIT | INFERRED | Phase 16 inferred deps (refund in retail) |
 | 65 | P16 | P14 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 16 preconditions; not independently re-established in active roadmap | 
 | 66 | P17 | P4 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 17 preconditions; not independently re-established in active roadmap | 
 | 67 | P17 | P9 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 17 preconditions; not independently re-established in active roadmap | 
 | 68 | P17 | P10 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 17 preconditions; not independently re-established in active roadmap | 
| 69 | P18 | P2 | EXIT | EXPLICIT | Phase 18 exit covers identity, scope |
| 70 | P18 | P3 | EXIT | EXPLICIT | Phase 18 exit covers identity |
| 71 | P18 | P4 | EXIT | EXPLICIT | Phase 18 exit covers permission |
| 72 | P18 | P8 | EXIT | EXPLICIT | Phase 18 exit covers shift |
| 73 | P18 | P10 | EXIT | EXPLICIT | Phase 18 exit covers money |
| 74 | P18 | P13 | EXIT | EXPLICIT | Phase 18 exit covers corrections |
| 75 | P18 | P14 | EXIT | EXPLICIT | Phase 18 exit covers stock |
| 76 | P18 | OAD-019 | EXIT | EXPLICIT | Register OAD-019 |
 | 77 | CG-19 | CG-18 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
 | 78 | CG-19 | OAD-018 | EXIT | UNRESOLVED | Register OAD-018; candidate CG node has no approved source definition | 
 | 79 | CG-19 | OAD-028 | EXIT | UNRESOLVED | Register OAD-028 (proposed); candidate CG node has no approved source definition | 
| 80 | P19 | P10 | EXIT | EXPLICIT | Phase 19 stabilization (published endpoints) |
| 81 | P19 | P11 | EXIT | EXPLICIT | Phase 19 stabilization |
| 82 | P19 | P12 | EXIT | EXPLICIT | Phase 19 stabilization |
| 83 | P19 | P13 | EXIT | EXPLICIT | Phase 19 stabilization |
| 84 | P19 | P14 | EXIT | EXPLICIT | Phase 19 stabilization |
| 85 | P19 | P15 | EXIT | EXPLICIT | Phase 19 stabilization (KDS endpoints) |
| 86 | P19 | P16 | EXIT | EXPLICIT | Phase 19 stabilization |
| 87 | P19 | P17 | EXIT | EXPLICIT | Phase 19 stabilization |
 | 88 | P19 | CG-19 | CG | UNRESOLVED | UNRESOLVED — cited Section 1A is absent from active roadmap v1.2 | 
| 89 | P20 | P19 | EXIT | INFERRED | Phase 20 stable behavior |
 | 90 | P21 | P19 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 21 preconditions; not independently re-established in active roadmap | 
| 91 | P21 | OAD-017 | EXIT | EXPLICIT | Register OAD-017 |
| 92 | P21 | OAD-022 | EXIT | EXPLICIT | Register OAD-022 |
| 93 | P21 | OAD-032 | EXIT | EXPLICIT | Register OAD-032 (proposed) |
 | 94 | P22 | P19 | EXIT | EXPLICIT | Superseded v1.2-draft: Phase 22 preconditions; not independently re-established in active roadmap | 
| 95 | P22 | P4 | EXIT | INFERRED | Phase 22 inferred deps |
| 96 | P22 | P7 | EXIT | INFERRED | Phase 22 inferred deps |
| 97 | P22 | P15 | EXIT | INFERRED | Phase 22 inferred deps (KDS) |

## 3. Structural check and control run

Check: the graph over phase nodes and contract-gate nodes was tested for cycles with depth-first search. Register OAD identifiers are external inputs and are not graph nodes.

- Declared graph: **97 edges, no cycles** in the graph-only check recorded for this draft. This establishes only that the current edge list is acyclic; it does not validate the dependencies as product requirements.
- **FAILED active-authority validation:** Section 1A and `CG-*` definitions exist in the superseded historical v1.2-draft, but not in the active owner-approved roadmap v1.2. Rows that rely on the historical definitions are marked UNRESOLVED above.
- **Control run:** the recorded control run on the pre-review edge set detected cycles. This supports the graph-check method's ability to detect a cycle, but does not restore active-roadmap authority to the historical gate definitions.

Limit: no CG node or CG-dependent edge may be treated as an approved roadmap gate until the owner explicitly adopts a revised source definition and its phase dependencies. The graph's acyclic property is not an approval or a proof of semantic correctness.

## 4. Resolution of review findings

| Finding | Resolution | Where |
|---|---|---|
| DOC-R03 (13 and 14 cycle) | The draft graph records candidate CG-13/CG-14 edges and a Phase 13-to-14 exit dependency. These are graph-edit assumptions only; the cited Section 1A source exists only in the superseded historical draft, not active roadmap v1.2. | Rows 45, 49, 54; source unresolved |
| DOC-R04 (13 and 18 cycle) | The draft graph records candidate CG-18 dependencies; OAD-027 is PARTIALLY RESOLVED and its technical audit contract remains open. CG-18 appears in the superseded historical draft but has no active-roadmap authority. | Rows 2, 3, 46, 56; source unresolved |
| DOC-R05 (10 and 12) | The graph records Phase 12 depending on Phase 10. The relationship must still be confirmed against the authoritative phase specifications; the cycle check alone does not establish it. | Row 33; semantic confirmation pending |
| Phase 15 and 19 (KDS and API) | The graph records candidate CG-19/CG-23 relationships; the gate definitions appear in the superseded draft, not active roadmap v1.2. | Rows 60, 61, 77, 88; source unresolved |

## 5. Historical notes (not active blockers)

- OAD-027 is PARTIALLY RESOLVED: the owner requirement is recorded, but the technical audit contract remains open. Do not describe CG-18 as accepted or as a defined roadmap gate; first establish its authoritative definition and obtain the required owner decision.
- OAD-010 and OAD-029 remain open. Their relationship to candidate CG-10 must not be represented as an approved gate until the gate is formally defined and accepted.
- OAD-013 remains open. Its relationship to candidate CG-14 must not be represented as an approved gate until the gate is formally defined and accepted.
- The BOM owner question (Phase 14 versus Phase 15) remains unresolved and is not closed by this matrix.
- The historical CG nodes are not active roadmap gates and this matrix does not request their adoption. If a concrete current cross-phase requirement arises, establish it from the current authoritative specifications and the relevant Owner-approved decision; do not use this historical edge graph as its source.
