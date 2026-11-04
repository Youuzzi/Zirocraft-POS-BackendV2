# Changelog — Architecture Documentation Pack v1.2-draft (revision 2)

**Status:** PENDING OWNER APPROVAL. Nothing in this changelog is an approved decision.

## Git baseline (verified)

- Commit `6be61be` (`claudefile`) on `origin/main` adds nine files under `docs/Claudefile/`.
- `git show --numstat 6be61be`: 2329 insertions, **0 deletions**. Every file is new (`A`). No existing file was modified by that commit.
- No file under `docs/architecture/` was changed by `6be61be`. The canonical v1.1 pack is unchanged.
- Sandbox clone local `HEAD` is `775209f`, which is an ancestor of `origin/main` and does not contain `docs/architecture/`. It contains staged changes unrelated to this work; those were not inspected or touched.

## What is actually in Git versus what was only planned

| Item | In Git (`6be61be`) | Status |
|---|---|---|
| Nine files in `docs/Claudefile/` | Yes (added) | Revised in this revision (working copy, not yet committed) |
| Mechanical corrections to `00`, `03`, `05`, `06`, `README` | **No** | Applied only in a local copy outside the repository. **Not** in Git. Out of scope for this stage. Not claimed as applied to the repository. |
| Appended OAD-023–034 and ADR-0009–0010 in canonical registers | **No** | Canonical registers in `docs/architecture/decisions/` are unchanged. The copies in `docs/Claudefile/` contain the additions. |

The previous changelog stated that `00`, `03`, `05`, `06`, and `README` were "changed in place". That statement was incorrect for Git and is withdrawn.

## Files revised in this revision (within the nine-file scope)

1. `07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md`
   - Added section 1A: exit gates versus contract gates; contract list CG-0 to CG-23 with prerequisites; minimum audit contract CG-18; dependency identifiers DEP-10/12, DEP-13/14, DEP-13/18, DEP-19/15.
   - Changed dependency direction: Phase 10 no longer lists Phase 12 as a prerequisite.
   - Phase 13 no longer requires Phase 14 exit or Phase 18 exit; it requires CG-13, CG-18, and Phase 14 exit only for movement-type implementation.
   - Phase 14 now requires CG-13 (contract), not Phase 13 exit.
   - Phase 15 requires CG-19 (conventions), not Phase 19 exit.
   - Corrected decision reference for `ddl-auto=validate` from OAD-017 to OAD-032 and ADR-0010.
   - Replaced subfolder references with flat file names.
   - Acceptance criteria count unchanged: 140.
2. `PHASE_DEPENDENCY_MATRIX.md` — rewritten. Machine-checked edge table (97 edges), cycle check with control run, resolution table for DOC-R03 to DOC-R05 with corrected row citations.
3. `PHASE_ACCEPTANCE_EVIDENCE_MATRIX.md` — regenerated from the revised roadmap. Adds existing test method names, each confirmed to exist in `origin/main`.
4. `ARCHITECTURE_DECISION_TRACEABILITY_MATRIX.md` — rewritten. Constitution to decision, phase to gate, 44 audit findings to phase and criteria (all criterion references verified to exist), reverse OAD to phase table checked against register `Blocks:` fields.
5. `OPEN_ARCHITECTURE_DECISIONS.md` and `ARCHITECTURE_DECISION_LOG.md` — added a non-destructive notice identifying the canonical location. No entry text changed. Verified: ADR-0001 to 0008 and OAD-001 to 0022 are identical to the canonical entries (the only differences are the separator and the appended v1.2 section header).
6. `LEGACY_TO_NEW_ROADMAP_PRESERVATION_MATRIX.md` — unchanged in this revision (correction L-01 was already in the committed version).
7. `CHANGELOG_v1.2.md` and `FINAL_DOCUMENTATION_VALIDATION_REPORT.md` — rewritten to match Git.

## Acceptance-criteria status correction

- AC3-8 carried two status tags. It now carries one (UNVERIFIED), so the criteria totals become 4 VERIFIED, 10 PARTIALLY VERIFIED, 73 UNVERIFIED, 42 CONTRADICTED, 1 INFERRED, 1 UNRESOLVED, and 9 with no evidence tag (sum 140).

## Findings DOC-R01 to DOC-R08

See `FINAL_DOCUMENTATION_VALIDATION_REPORT.md`, section 3.

## Not changed

- Documents `00` to `09` in the canonical folder: not edited in this stage.
- Historical roadmap `🔒 FINAL BACKEND REFACTOR ROADMAP.md`: not touched.
- Roadmap v1.1 `07_FINAL_BACKEND_REFACTOR_ROADMAP.md`: not touched.
- `CHANGELOG_v1.1.md`: not touched.
- ADR-0001 to ADR-0008 and OAD-001 to OAD-022 entry text: not touched.
- Source code, schema, configuration, tests, Git history: not touched. No commit or push was made.
