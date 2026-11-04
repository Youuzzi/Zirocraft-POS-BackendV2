# Final Documentation Validation Report — v1.2-draft

**Status:** PENDING OWNER APPROVAL. This report does not approve any decision.
**Basis:** `origin/main` at `f886b92` (architecture pack v1.1), read-only. No source code, schema, configuration, test, or Git history was changed. No commit or push was made.

## 1. What this version does

1. Applies six mechanical corrections to current documents (section numbers, version labels, unique-key count).
2. Adds a proposed roadmap v1.2 with phases 0 to 22, each with objective, scope, non-scope, preconditions, explicit and inferred dependencies, legacy impact, database and API and security impact, testable acceptance criteria, required test evidence, exit criteria, stop conditions, risks, and current status.
3. Adds four matrices: preservation, traceability, dependency, and acceptance evidence.
4. Adds open decisions OAD-023 to OAD-034 (all OPEN) and proposed ADR-0009 and ADR-0010 (PROPOSED).
5. Records the changes in `CHANGELOG_v1.2.md`.

## 2. What this version does not do

Documents `00`, `01`, `02`, `03`, `04`, `05`, `06`, `08`, and `09` are **not** rewritten in substance. Only the mechanical corrections listed in section 3 are applied. The gaps they still contain are listed in section 5. Calling this pack "fully refined" would be an overclaim.

## 3. Verification results (measured)

| Check | Result | Method |
|---|---|---|
| Unique-key declarations in V9 | **32** (documents previously said 31) | Count of `UNIQUE KEY` in `db/v9/ziropos_v9_schema.sql`; all names distinct; no column-level UNIQUE |
| Foreign keys in V9 | 51 (matches documents) | Count |
| Check constraints in V9 | 13 (matches documents) | Count |
| Tables in V9 | 24 (matches documents) | Count of `CREATE TABLE` |
| DROP statements in V9 | None (one match is a header comment) | Search |
| Tables cited in pack that are absent from V9 | None | Set comparison |
| Java class names cited in pack | None cited | Search |
| HTTP endpoints cited in pack | None cited | Search |
| Phases in roadmap v1.2 | 23 (0 to 22) | Heading count |
| Acceptance criteria in roadmap v1.2 | 140 | Deterministic extraction |
| Criteria by status (last tag) | VERIFIED 4; PARTIALLY VERIFIED 10; UNVERIFIED 72; CONTRADICTED 42; INFERRED 2; UNRESOLVED 1; no tag 9 (phases 0 and 1, documentary) | Extraction; see `PHASE_ACCEPTANCE_EVIDENCE_MATRIX.md` |
| Phases marked COMPLETE | None | Search of claims |
| OAD identifiers cited but missing from register | None | Set comparison |
| ADR identifiers cited but missing from log | None | Set comparison |
| Owner shorthand (`O-n`) left in roadmap | None (replaced with OAD-031, OAD-032, OAD-027) | Search |
| New entries marked ACCEPTED | None | Search |
| Duplicate section numbers in 03 and 06 | None | Search |
| File references in v1.2 matrices and changelog | Resolve | Path check |
| Files changed relative to v1.1 baseline | Exactly the intended set (section 4) | `diff -rq` |

Note: the phase acceptance matrix counts "last evidence tag" and therefore reports one status per criterion. A criterion that is UNVERIFIED with a partial sub-claim is counted as UNVERIFIED.

## 4. Files

**Changed in place:** `00` (version label), `03` (section 8 renumbered 9), `05` (count 31 to 32), `06` (section 10 renumbered 12), `README` (version label and count).

**Appended only:** `decisions/OPEN_ARCHITECTURE_DECISIONS.md` (OAD-023 to 034), `decisions/ARCHITECTURE_DECISION_LOG.md` (ADR-0009, 0010).

**New:** `07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md`, `CHANGELOG_v1.2.md`, four files under `matrices/`, this report.

**Unchanged:** `🔒 FINAL BACKEND REFACTOR ROADMAP.md`, `07_FINAL_BACKEND_REFACTOR_ROADMAP.md` (v1.1), `CHANGELOG_v1.1.md`, ADR-0001 to ADR-0008, OAD-001 to OAD-022, documents `01`, `02`, `04`, `08`, `09`, and `db/`, source, configuration, and tests.

## 5. Findings from the validation audit: status after this version

Identifiers are those used in the previous validation report and are not renamed.

| ID | Finding | Status in v1.2-draft |
|---|---|---|
| DOC-01 | Master plan version mismatch | **Resolved** (00 label) |
| DOC-02, DOC-15, DOC-38 | Unique-key count 31 versus 32 | **Resolved** in README and 05; v1.1 changelog kept as history, corrected in v1.2 changelog |
| DOC-09 | Duplicate "## 8" in 03 | **Resolved** |
| DOC-20 | Section numbering in 06 | **Resolved** |
| DOC-03 | Baseline described without `payment_method` provenance | **Addressed in OAD-031**; ADR-0008 text not yet amended (requires owner approval) |
| DOC-04, C-03 | `ddl-auto=update` not disclosed | **Addressed** in roadmap rule 7, OAD-032, ADR-0010; constitution §13 text not yet annotated |
| DOC-05 | Business date "MUST" depends on OAD-006 | **Open**: constitution text not annotated |
| DOC-06 | Constitution covers request DTO only | **Open**: constitution §12 not revised |
| DOC-07 | Constitution rules not linked to ADR or OAD | **Addressed** by traceability matrix; in-document links not yet added |
| DOC-08 | Package doc not validated against code | **Open** (UNVERIFIED; Phase 1 task) |
| DOC-10 | `tbl_store_policies` versus "no untyped store" | **Addressed** by OAD-026; document 03 text not yet revised |
| DOC-11, DOC-22 | HTTP mapping differs from code | **Addressed** by OAD-028 and Phase 19 AC19-3; document 06 §4 not yet annotated with current behavior |
| DOC-12 | Cash-movement table claimed in 03 without V9 table | **Addressed** in Phase 8 legacy note; document 03 §3.9 not yet annotated |
| DOC-13 | Audit described as domain-emitted | **Open**: document 03 §3.10 not yet annotated with current behavior |
| DOC-14 | Dependency rules not enforced by tests | **Addressed** by Phase 20 AC20-1; document 04 not yet annotated |
| DOC-16 | Four V9 tables without entity | **Addressed** by OAD-033 and Phase 1 AC1-2; document 05 §2.3 not yet annotated |
| DOC-17, DOC-18, DOC-19 | Consistent claims | No change needed |
| DOC-21 | Fulfillment set by client | **Addressed** by OAD-029, AC10-9, AC15-5 |
| DOC-23 | No error code or correlation ID | **Addressed** by OAD-028, Phase 18 AC18-5, Phase 19 AC19-4 |
| DOC-24 | Idempotency payload behavior undefined | **Addressed** by Phase 19 AC19-5; OAD-028 companion |
| DOC-27 (F-DOC-01) | Roadmap lacks preconditions, DoD, acceptance, test evidence | **Addressed** in roadmap v1.2 structure |
| DOC-28 | Roadmap cites no OAD or ADR | **Addressed** in roadmap v1.2 and traceability matrix |
| DOC-29 | `ddl-auto=validate` omitted from roadmap | **Addressed** (L-03, rule 7, Phase 21 AC21-2); owner must confirm (OAD-032) |
| DOC-33 | WebSocket not covered by documents | **Addressed** by OAD-023 and Phase 15 AC15-7; document 04 and 08 not yet revised |
| DOC-35 | Required tests in doc 09 absent from code | **Stated** as acceptance criteria with status; not claimed as present |
| DOC-36, DOC-37 | Token-hash uniqueness and V9 checks | Consistent; no change needed |
| DOC-41 to DOC-45 | ADR and OAD cross-reference gaps | **Addressed** by matrices; in-document references still missing in 00 to 09 |
| DOC-46, DOC-47 | Historical roadmap LOCKED; 12-hour rule | **Preserved** in matrix (L-12, L-33); owner decision OAD-034 |

Audit findings F-16, F-22, F-29 to F-45 are carried into the roadmap phases named in the legacy-to-new preservation matrix and the phase dependency matrix. Their status is unchanged from the audit: VERIFIED where a schema, code path, or test showed it; INFERRED or UNVERIFIED where it did not (for example F-13, F-44, and all runtime claims). Several are decisions, not defects (F-19, F-39); they are listed as OAD items and are not presented as defects.

## 6. Decisions the owner must make

| ID | Decision | Blocks |
|---|---|---|
| OAD-034 | Roadmap authority (historical LOCKED versus v1.2 PROPOSED) | Phase 0 AC0-1; all execution |
| OAD-031 | `payment_method` baseline status and payment-table migration | Phase 12 |
| OAD-032 | Schema management mode (`validate` in deployed profiles) | Phase 21 production claim |
| OAD-027 | Audit contract timing and content | Phase 10, 13, 18 |
| OAD-024 | Administrative role least privilege | Phase 4 |
| OAD-025 | Supervisor PIN lifecycle | Phases 3, 4, 7 |
| OAD-023 | WebSocket authorization | Phase 15 realtime KDS |
| OAD-026 | Store policy key registry | Phase 5 |
| OAD-028 | HTTP error mapping and error codes | Phase 19 |
| OAD-029 | Fulfillment authority | Phases 10, 15 |
| OAD-030 | Recipe revision history | Phases 14, 15 |
| OAD-033 | Ownership of four unmapped tables | Phases 1, 3, 10 |
| OAD-001 to OAD-022 | Pre-existing open decisions | As listed in register |

## 7. Remaining work before the pack can be called complete

1. Revise documents 00 to 06, 08, and 09 in substance: add in-document links to ADR and OAD identifiers; annotate current state versus target state; state current behavior in 03 §3.9, §3.10, 04, 05 §2.3, and 06 §4; correct constitution §10 and §12 and annotate §13 with the current violation.
2. Revise ADR-0008 text to record the `payment_method` provenance, after owner decision OAD-031.
3. Run Phase 1 file-by-file inventory before any claim in document 02 that maps legacy packages to target packages.
4. Obtain frontend repository access (roadmap AC0-5) before any claim in document 08 about the current frontend.
5. Obtain environment access for deployment parity (OAD-017) before any claim about deployed databases.

## 8. Remaining UNVERIFIED items

- Runtime behavior of F-04, F-07, F-09, F-12, F-13, F-16, F-29, F-44. Evidence is code and schema only.
- Test results in this version: none were run. The 67-test result is the owner's earlier run at `29fb375`.
- Live database parity and upgrade path (OAD-017).
- Frontend repository and all frontend claims.
- `AuthSessionService`, `FileUploadServiceImpl`, and the remaining parts of `ShiftServiceImpl` were not reviewed in full.
- Whether barcode uniqueness exists in V9 (Phase 16).
- The sandbox clone used for reading has a different local HEAD (`775209f`) and staged changes unrelated to this work. Those changes were not inspected or touched, and the local working tree of the owner was not inspected.

## 9. Statement

This version is a usable draft for governing the refactor **after** the owner resolves OAD-034 and approves the roadmap. It is not yet a complete professional documentation pack: sections 2 and 7 list what remains. No phase is COMPLETE. Implementation is not authorized.
