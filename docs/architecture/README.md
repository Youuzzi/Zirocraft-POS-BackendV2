# ZiroPOS Architecture Documentation Pack

This package contains the proposed architecture and refactoring documentation for ZiroPOS.

**Package version:** 1.1-draft (database baseline aligned to owner-confirmed `db/v9/ziropos_v9_schema.sql`).

## Status warning

All documents are **PROPOSED DRAFTS** pending repository feasibility audit and explicit owner approval. They are not proof that the proposed architecture is implemented.

## Files

See `docs/architecture/` for the master plan, constitution, target package structure, domain catalog, dependency rules, database strategy, API strategy, revised roadmap, frontend strategy, verification matrix, and decision registers.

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
11. `decisions/ARCHITECTURE_DECISION_LOG.md`
12. `decisions/OPEN_ARCHITECTURE_DECISIONS.md`

## Database baseline update (v1.1)

The project owner confirmed that the database schema currently used as the ZiroPOS project baseline is:

`db/v9/ziropos_v9_schema.sql`

The file was inspected from the backend repository on 2026-11-02 (Git blob SHA `c287d420c59414412bd8a8283fdf290d6121c4e1`). The script identifies itself as a MySQL 8.4 schema for a **new, empty database**, creates/uses `ziropos_v9`, and explicitly says it has no `DROP` statements. It is therefore treated as the owner-confirmed schema baseline/fresh-install artifact, **not** as proof of a safe upgrade path or proof that every deployed database has zero drift.

The package records 24 tables, 51 foreign-key declarations, 13 check constraints, and 31 unique-key declarations found in the inspected script. These counts are inventory metadata, not a substitute for a full live-database comparison.

## Important

Do not delete/archive the historical repository roadmap or begin package migration until:
- The new architecture documents have been reviewed against current backend and frontend code.
- The historical roadmap has been reconciled against actual code and requirements.
- The existing database deployment/upgrade process and live schema parity are verified separately from the V9 baseline file.
- Open decisions blocking the next phase are resolved.
- The project owner explicitly approves the new authority documents.
