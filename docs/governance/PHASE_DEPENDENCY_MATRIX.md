# Phase Dependency Matrix (v1.2-draft)

**Document ID:** ZP-GOV-MTX-002

**Scope:** dependency edges among the 23 phases and the contract gates defined in roadmap section 1A.
**Status:** PENDING OWNER APPROVAL with the roadmap. Machine-checked for structure only.

## 1. Classifications

- **EXPLICIT:** written in a document (roadmap text, register `Blocks:` field, or constitution).
- **VERIFIED:** supported by a real schema constraint, code path, or test.
- **INFERRED:** technical analysis, not written as a requirement.
- **UNRESOLVED:** cannot be determined from current evidence. None of the revised edges is left UNRESOLVED; the items previously UNRESOLVED are resolved by contract gates or listed in section 5.

**Kind:** `EXIT` = implementation exit of the named phase or a register OAD. `CG` = contract gate in roadmap section 1A (design accepted, implementation not required).

## 2. Declared edges (machine-checked)

Each row states that the Dependent cannot pass its gate until the Prerequisite is satisfied as stated by Kind.

| # | Dependent | Prerequisite | Kind | Classification | Source |
|---|---|---|---|---|---|
| 1 | P1 | P0 | EXIT | EXPLICIT | Roadmap Phase 1 preconditions |
| 2 | CG-18 | P0 | EXIT | EXPLICIT | Section 1A CG-18 (phase 0 and 1 exit) |
| 3 | CG-18 | P1 | EXIT | EXPLICIT | Section 1A CG-18 |
| 4 | P2 | P1 | EXIT | EXPLICIT | Roadmap Phase 2 explicit deps |
| 5 | P2 | OAD-001 | EXIT | EXPLICIT | Register OAD-001 blocks Phase 2 |
| 6 | P3 | P2 | EXIT | EXPLICIT | Roadmap Phase 3 preconditions |
| 7 | P3 | CG-18 | CG | INFERRED | Phase 3 inferred deps (recovery audit) |
| 8 | P4 | P3 | EXIT | EXPLICIT | Roadmap Phase 4 (role from membership, VERIFIED in JwtRequestFilter) |
| 9 | P5 | P4 | EXIT | EXPLICIT | Roadmap Phase 5 (INFERRED ordering) |
| 10 | P6 | P5 | EXIT | EXPLICIT | Roadmap Phase 6 |
| 11 | P7 | P4 | EXIT | INFERRED | Phase 7 inferred deps |
| 12 | P7 | P6 | EXIT | EXPLICIT | Phase 7 preconditions |
| 13 | P8 | P6 | EXIT | EXPLICIT | Phase 8 preconditions |
| 14 | P8 | P7 | EXIT | EXPLICIT | Phase 8 preconditions |
| 15 | P8 | CG-18 | CG | INFERRED | Phase 8 inferred deps (audit) |
| 16 | P9 | P2 | EXIT | EXPLICIT | Phase 9 preconditions |
| 17 | P9 | OAD-014 | EXIT | EXPLICIT | Register OAD-014 blocks Phase 9 |
| 18 | CG-9 | OAD-014 | EXIT | EXPLICIT | Section 1A CG-9 |
| 19 | CG-11 | CG-9 | CG | EXPLICIT | Section 1A CG-11 |
| 20 | CG-11 | CG-18 | CG | EXPLICIT | Section 1A CG-11 |
| 21 | CG-11 | OAD-015 | EXIT | EXPLICIT | Register OAD-015 |
| 22 | CG-10 | CG-11 | CG | EXPLICIT | Section 1A CG-10 |
| 23 | CG-10 | CG-18 | CG | EXPLICIT | Section 1A CG-10 |
| 24 | CG-10 | OAD-010 | EXIT | EXPLICIT | Register OAD-010 |
| 25 | P10 | P8 | EXIT | EXPLICIT | Phase 10 preconditions |
| 26 | P10 | P9 | EXIT | EXPLICIT | Phase 10 preconditions |
| 27 | P10 | CG-10 | CG | EXPLICIT | Phase 10 exit requires its contract |
| 28 | P10 | CG-11 | CG | EXPLICIT | Phase 10 preconditions |
| 29 | P10 | CG-18 | CG | EXPLICIT | Phase 10 preconditions (CG-18 accepted) |
| 30 | P11 | P9 | EXIT | EXPLICIT | Phase 11 explicit deps (price reference) |
| 31 | P11 | P5 | EXIT | INFERRED | Phase 11 inferred deps (tax config) |
| 32 | P11 | CG-18 | CG | INFERRED | Phase 11 inferred deps (discount approval) |
| 33 | P12 | P10 | EXIT | EXPLICIT | Phase 12 explicit deps (allocation to order balance) |
| 34 | P12 | P11 | EXIT | EXPLICIT | Phase 12 preconditions |
| 35 | CG-12 | CG-10 | CG | EXPLICIT | Section 1A CG-12 |
| 36 | CG-12 | CG-11 | CG | EXPLICIT | Section 1A CG-12 |
| 37 | CG-12 | OAD-011 | EXIT | EXPLICIT | Register OAD-011 |
| 38 | CG-8 | CG-18 | CG | EXPLICIT | Section 1A CG-8 |
| 39 | CG-14 | CG-9 | CG | EXPLICIT | Section 1A CG-14 |
| 40 | CG-14 | CG-10 | CG | EXPLICIT | Section 1A CG-14 |
| 41 | CG-14 | CG-18 | CG | EXPLICIT | Section 1A CG-14 |
| 42 | CG-13 | CG-8 | CG | EXPLICIT | Section 1A CG-13 |
| 43 | CG-13 | CG-10 | CG | EXPLICIT | Section 1A CG-13 |
| 44 | CG-13 | CG-12 | CG | EXPLICIT | Section 1A CG-13 |
| 45 | CG-13 | CG-14 | CG | EXPLICIT | Section 1A CG-13 |
| 46 | CG-13 | CG-18 | CG | EXPLICIT | Section 1A CG-13 |
| 47 | P14 | P9 | EXIT | EXPLICIT | Phase 14 preconditions |
| 48 | P14 | P10 | EXIT | EXPLICIT | Phase 14 preconditions |
| 49 | P14 | CG-13 | CG | EXPLICIT | Phase 14 explicit deps (movement types, contract only) |
| 50 | P14 | CG-14 | CG | EXPLICIT | Phase 14 deliverable D14-1 |
| 51 | P13 | P8 | EXIT | EXPLICIT | Phase 13 explicit deps (cash adjustment) |
| 52 | P13 | P10 | EXIT | EXPLICIT | Phase 13 explicit deps (void command semantics) |
| 53 | P13 | P12 | EXIT | EXPLICIT | Phase 13 explicit deps (payment reversal) |
| 54 | P13 | P14 | EXIT | EXPLICIT | Phase 13 explicit deps (inventory consequences) |
| 55 | P13 | CG-13 | CG | EXPLICIT | Phase 13 preconditions (CG-13 accepted) |
| 56 | P13 | CG-18 | CG | EXPLICIT | Phase 13 explicit deps (audit minimum contract) |
| 57 | P15 | P4 | EXIT | EXPLICIT | Phase 15 preconditions (capabilities) |
| 58 | P15 | P10 | EXIT | EXPLICIT | Phase 15 preconditions |
| 59 | P15 | P14 | EXIT | EXPLICIT | Phase 15 preconditions |
| 60 | P15 | CG-19 | CG | EXPLICIT | Phase 15 preconditions (API conventions) |
| 61 | P15 | CG-23 | CG | EXPLICIT | Phase 15 explicit deps (OAD-023) |
| 62 | P16 | P9 | EXIT | EXPLICIT | Phase 16 preconditions |
| 63 | P16 | P10 | EXIT | EXPLICIT | Phase 16 preconditions |
| 64 | P16 | P13 | EXIT | INFERRED | Phase 16 inferred deps (refund in retail) |
| 65 | P16 | P14 | EXIT | EXPLICIT | Phase 16 preconditions |
| 66 | P17 | P4 | EXIT | EXPLICIT | Phase 17 preconditions |
| 67 | P17 | P9 | EXIT | EXPLICIT | Phase 17 preconditions |
| 68 | P17 | P10 | EXIT | EXPLICIT | Phase 17 preconditions |
| 69 | P18 | P2 | EXIT | EXPLICIT | Phase 18 exit covers identity, scope |
| 70 | P18 | P3 | EXIT | EXPLICIT | Phase 18 exit covers identity |
| 71 | P18 | P4 | EXIT | EXPLICIT | Phase 18 exit covers permission |
| 72 | P18 | P8 | EXIT | EXPLICIT | Phase 18 exit covers shift |
| 73 | P18 | P10 | EXIT | EXPLICIT | Phase 18 exit covers money |
| 74 | P18 | P13 | EXIT | EXPLICIT | Phase 18 exit covers corrections |
| 75 | P18 | P14 | EXIT | EXPLICIT | Phase 18 exit covers stock |
| 76 | P18 | OAD-019 | EXIT | EXPLICIT | Register OAD-019 |
| 77 | CG-19 | CG-18 | CG | EXPLICIT | Section 1A CG-19 |
| 78 | CG-19 | OAD-018 | EXIT | EXPLICIT | Register OAD-018 |
| 79 | CG-19 | OAD-028 | EXIT | EXPLICIT | Register OAD-028 (proposed) |
| 80 | P19 | P10 | EXIT | EXPLICIT | Phase 19 stabilization (published endpoints) |
| 81 | P19 | P11 | EXIT | EXPLICIT | Phase 19 stabilization |
| 82 | P19 | P12 | EXIT | EXPLICIT | Phase 19 stabilization |
| 83 | P19 | P13 | EXIT | EXPLICIT | Phase 19 stabilization |
| 84 | P19 | P14 | EXIT | EXPLICIT | Phase 19 stabilization |
| 85 | P19 | P15 | EXIT | EXPLICIT | Phase 19 stabilization (KDS endpoints) |
| 86 | P19 | P16 | EXIT | EXPLICIT | Phase 19 stabilization |
| 87 | P19 | P17 | EXIT | EXPLICIT | Phase 19 stabilization |
| 88 | P19 | CG-19 | CG | EXPLICIT | Section 1A CG-19 |
| 89 | P20 | P19 | EXIT | INFERRED | Phase 20 stable behavior |
| 90 | P21 | P19 | EXIT | EXPLICIT | Phase 21 preconditions |
| 91 | P21 | OAD-017 | EXIT | EXPLICIT | Register OAD-017 |
| 92 | P21 | OAD-022 | EXIT | EXPLICIT | Register OAD-022 |
| 93 | P21 | OAD-032 | EXIT | EXPLICIT | Register OAD-032 (proposed) |
| 94 | P22 | P19 | EXIT | EXPLICIT | Phase 22 preconditions |
| 95 | P22 | P4 | EXIT | INFERRED | Phase 22 inferred deps |
| 96 | P22 | P7 | EXIT | INFERRED | Phase 22 inferred deps |
| 97 | P22 | P15 | EXIT | INFERRED | Phase 22 inferred deps (KDS) |

## 3. Structural check and control run

Check: the graph over phase nodes and contract-gate nodes was tested for cycles with depth-first search. Register OAD identifiers are external inputs and are not graph nodes.

- Revised graph: **97 edges, no cycles.**
- Every contract gate referenced is defined in roadmap section 1A.
- **Control run:** the same method applied to the pre-review edges (P13 to P14, P13 to P18, P10 to P12, P15 to P19, and their reverses) **detects cycles**. The method is therefore capable of finding the defects it is used to rule out.

Limit: the check verifies the declared edge list, not whether each edge is the correct business dependency. Each edge must be confirmed at its phase checkpoint.

## 4. Resolution of review findings

| Finding | Resolution | Where |
|---|---|---|
| DOC-R03 (13 and 14 cycle) | 14 depends on CG-13 contract (row 49); 13 depends on 14 exit (row 54); void and refund stock integration is a joint gate after both exits | Section 1A DEP-13/14; rows 54 and 49 |
| DOC-R04 (13 and 18 cycle) | 13 depends on CG-18 (audit minimum contract); 18 depends on 13 exit | Section 1A CG-18, DEP-13/18 |
| DOC-R05 (10 and 12) | Direction fixed: 12 depends on 10 (row 33); no row exists for 10 depending on 12 (checked; expected absent) | Roadmap Phase 10 explicit deps; row 33 |
| Phase 15 and 19 (KDS and API) | 15 depends on CG-19 (conventions only); 19 stabilization depends on 15 exit | Section 1A DEP-19/15 |

## 5. Items still open

- OAD-027 must be decided to accept CG-18 as written. Without it, Phase 10 and Phase 13 cannot pass their preconditions.
- OAD-010 and OAD-029 must be decided before CG-10 is accepted.
- OAD-013 must be decided before CG-14 is accepted.
- The BOM owner question (Phase 14 versus Phase 15) is recorded in the Phase 14 unresolved note and is not closed by this matrix.
