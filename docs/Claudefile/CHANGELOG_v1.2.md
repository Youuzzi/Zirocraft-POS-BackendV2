# Changelog — ZiroPOS Architecture Documentation Pack v1.2-draft

**Status:** PENDING OWNER APPROVAL. Nothing in this changelog is an approved decision.

## Summary

- Mechanical corrections applied to the current documents (unique-key count, version labels, duplicate section numbers).
- New proposed roadmap `07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md` covering phases 0 to 22 with dependencies, acceptance criteria, evidence labels, and stop conditions. The v1.1 roadmap is preserved unchanged.
- New matrices: legacy-to-new roadmap preservation; architecture decision traceability; phase dependency; phase acceptance criteria and evidence (generated).
- Open decision register extended with OAD-023 to OAD-034 (all OPEN, proposals only).
- ADR log extended with ADR-0009 and ADR-0010 (both PROPOSED, not accepted).
- Validation report added.

Not done in this version: a full rewrite of documents 00–06, 08, and 09. Their substantive gaps are listed in the validation report, section 5.

## Files changed in place (current documents)

| File | Change | Reason | Finding |
|---|---|---|---|
| `00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md` | Version label changed from `1.0-draft` to `1.2-draft (PENDING OWNER APPROVAL)` | Version mismatch with package | DOC-01 |
| `03_DOMAIN_CATALOG_AND_BOUNDARIES.md` | Second section numbered "8" renumbered to "9" | Duplicate numbering | DOC-09 |
| `05_DATABASE_AND_MIGRATION_STRATEGY.md` | "31 unique-key declarations" corrected to "32" | Measured in `db/v9/ziropos_v9_schema.sql` | DOC-15 |
| `06_API_CONTRACT_STRATEGY.md` | Section "10. V9 schema is not the API contract" renumbered to "12" | Duplicate numbering | DOC-20 |
| `README.md` | Package version changed to `1.2-draft (PENDING OWNER APPROVAL)`; unique-key count corrected to 32 | Version and count | DOC-02, DOC-38 |

## Files added

| File | Purpose |
|---|---|
| `07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md` | Proposed roadmap v1.2 (PENDING OWNER APPROVAL) |
| `matrices/LEGACY_TO_NEW_ROADMAP_PRESERVATION_MATRIX.md` | Preservation of legacy requirements, owner gates, work committed before phase exit |
| `matrices/ARCHITECTURE_DECISION_TRACEABILITY_MATRIX.md` | Bidirectional links: constitution, domain, phase, OAD |
| `matrices/PHASE_DEPENDENCY_MATRIX.md` | Dependencies with EXPLICIT, VERIFIED, INFERRED, UNRESOLVED labels |
| `matrices/PHASE_ACCEPTANCE_EVIDENCE_MATRIX.md` | Criteria and evidence status, generated from the roadmap |
| `reports/FINAL_DOCUMENTATION_VALIDATION_REPORT.md` | Validation results and open items |
| `CHANGELOG_v1.2.md` | This file |

## Files appended (existing entries untouched)

| File | Change |
|---|---|
| `decisions/OPEN_ARCHITECTURE_DECISIONS.md` | Added OAD-023 to OAD-034, all OPEN |
| `decisions/ARCHITECTURE_DECISION_LOG.md` | Added ADR-0009 and ADR-0010, both PROPOSED |

## Files not changed

- `decisions/` ADR-0001 to ADR-0008: unchanged. ADR-0008 remains ACCEPTED.
- Pre-existing OAD-001 to OAD-022: unchanged.
- `🔒 FINAL BACKEND REFACTOR ROADMAP.md` (LOCKED historical roadmap): **not modified, not deleted, not overwritten**.
- `07_FINAL_BACKEND_REFACTOR_ROADMAP.md` (v1.1-draft): unchanged; superseded in draft only after owner approval.
- `CHANGELOG_v1.1.md`: unchanged. It is a historical record. Its "31" figure is corrected in this changelog, not by editing history.
- `01_ARCHITECTURE_CONSTITUTION.md`, `02_TARGET_PACKAGE_STRUCTURE.md`, `04_DEPENDENCY_AND_INTEGRATION_RULES.md`, `08_FRONTEND_ARCHITECTURE_AND_INTEGRATION.md`, `09_VERIFICATION_AND_QUALITY_MATRIX.md`: unchanged in this version (see validation report for remaining revisions).
- `db/`, source code, schema, configuration, tests, and Git: not touched.

## Decisions that remain OPEN

See `decisions/OPEN_ARCHITECTURE_DECISIONS.md`. The owner must decide OAD-034 (roadmap authority) before roadmap v1.2 can be adopted.

## Verification of this version

See `reports/FINAL_DOCUMENTATION_VALIDATION_REPORT.md`.
