# ZiroPOS Architecture Documentation Pack

This package contains the ZiroPOS architecture and refactoring documentation.

**Package baseline:** architecture pack v1.1-draft; active implementation roadmap v1.2 (owner-approved 2026-11-04). The repository-wide Document Registry is maintained at `../governance/DOCUMENT_REGISTRY.md`.

## Status and authority

- [Document Registry](../governance/DOCUMENT_REGISTRY.md) is the authoritative source for controlled-document IDs, canonical paths, versions, and inventory membership. This README is navigation only.

- `07_FINAL_BACKEND_REFACTOR_ROADMAP.md` v1.2 is the **APPROVED PRIMARY IMPLEMENTATION ROADMAP**. Its phase sequence is the owner-approved baseline, subject to phase-specific evidence, open-decision gates, and owner checkpoints.
- Documents `00` and `01` are APPROVED within their stated scopes. Documents `02`–`06`, `08`–`11` remain PROPOSED unless a specific decision records a narrower approval. Document `12` records approved POS/WMS product independence; document `13` is a proposed future integration plan and does not authorize integration implementation. Document `14` records Central Platform operator-role vocabulary and authority boundaries; it does not authorize implementation. Document `15` records the approved strategic rebuild execution direction; document `16` is the proposed package blueprint. Roadmap approval does not approve the entire architecture document set.
- Canonical ADR and OAD registers are maintained under `docs/governance/`; files under `decisions/` are migration notices only.
- Approval of the roadmap does not mean any implementation phase is complete or authorize bypassing its exit criteria.
- These documents describe target direction and requirements; they are not proof that the architecture is implemented.

## Files

See `docs/architecture/` for the master plan, constitution, target package structure, domain catalog, dependency rules, database strategy, API strategy, revised roadmap, frontend strategy, verification matrix, operational lifecycle specification, Security Architecture & Implementation Baseline, the Central Platform Internal Operator Roles and Authority Boundaries, ZiroCraft Product Ecosystem & POS Independence, proposed POS–WMS Integration Readiness Plan, Strategic Rebuild Charter, New Modular Monolith Package Blueprint, and decision registers.

## Recommended review order

1. `00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md`
2. `01_ARCHITECTURE_CONSTITUTION.md`
3. `02_TARGET_PACKAGE_STRUCTURE.md`
4. `03_DOMAIN_CATALOG_AND_BOUNDARIES.md`
5. `04_DEPENDENCY_AND_INTEGRATION_RULES.md`
6. `05_DATABASE_AND_MIGRATION_STRATEGY.md`
7. `06_API_CONTRACT_STRATEGY.md`
8. `07_FINAL_BACKEND_REFACTOR_ROADMAP.md`
9. `08_FRONTEND_ARCHITECTURE_AND_INTEGRATION.md`
10. `09_VERIFICATION_AND_QUALITY_MATRIX.md`
11. `10_OPERATIONAL_LIFECYCLE_SPECIFICATION.md`
12. `11_SECURITY_ARCHITECTURE_AND_IMPLEMENTATION_BASELINE.md`
13. `12_ZIROCRAFT_PRODUCT_ECOSYSTEM_AND_POS_INDEPENDENCE.md`
14. `13_POS_WMS_INTEGRATION_READINESS_AND_ARCHITECTURE_PLAN.md`
15. `14_CENTRAL_PLATFORM_INTERNAL_ROLES.md`
16. `15_STRATEGIC_REBUILD_AND_NEW_CODEBASE.md`
17. `16_NEW_MODULAR_MONOLITH_PACKAGE_BLUEPRINT.md`
18. `../governance/ARCHITECTURE_DECISION_LOG.md`
19. `../governance/OPEN_ARCHITECTURE_DECISIONS.md`

## Database baseline update (v1.1)

The project owner confirmed that the database schema currently used as the ZiroPOS project baseline is:

`db/v9/ziropos_v9_schema.sql`

The file was inspected from the backend repository on 2026-11-02 (Git blob SHA `c287d420c59414412bd8a8283fdf290d6121c4e1`). The script identifies itself as a MySQL 8.4 schema for a **new, empty database**, creates/uses `ziropos_v9`, and explicitly says it has no `DROP` statements. It is therefore treated as the owner-confirmed schema baseline/fresh-install artifact, **not** as proof of a safe upgrade path or proof that every deployed database has zero drift.

The package records 24 tables, 51 foreign-key declarations, 13 check constraints, and 31 unique-key declarations found in the inspected script. These counts are inventory metadata, not a substitute for a full live-database comparison.

## Important

The historical repository roadmap is retained as a traceability artifact and marked HISTORICAL / SUPERSEDED AS PRIMARY. Do not delete it. Before implementation or package migration:
- The new architecture documents have been reviewed against current backend and frontend code.
- The historical roadmap is retained for provenance only; its legacy acceptance criteria, phase mappings, and gate catalogue are not active requirements. Re-establish any current requirement independently from the active roadmap and current authoritative specifications.
- The existing database deployment/upgrade process and live schema parity are verified separately from the V9 baseline file.
- Open decisions blocking the next phase are resolved.
- The applicable phase exit criteria and owner checkpoints are satisfied; approval of roadmap v1.2 alone does not approve every architecture document.


## API and security specification update (2026-11-06)

Document 06 v1.0 expands the API contract strategy into an implementation-oriented specification and remains PROPOSED pending Owner review. Document 11 v0.1 introduces the cross-cutting Security Architecture & Implementation Baseline and remains PROPOSED pending Owner review. Neither document closes unresolved OADs, approves detailed domain policy, proves current implementation compliance, or overrides roadmap v1.2. See each document's authority notice and decision-boundary sections.
