# Changelog — ZiroPOS Architecture Documentation Pack v1.1-draft

Date: 2026-11-02

## Main change

Aligned the architecture documentation with the owner-confirmed V9
database schema artifact: `db/v9/ziropos_v9_schema.sql`.

## Documents updated

- README and master architecture plan: baseline identity and evidence boundary.
- Architecture constitution: schema-change and deployment-parity rules.
- Target package structure and dependency rules: persistence compatibility boundaries.
- Domain catalog: V9 table/domain inventory and modeling observations.
- Database strategy: V9 facts, table inventory, constraints, exceptions, and migration cautions.
- API and frontend strategies: SQL schema is not the public API or frontend authority.
- Refactor roadmap: cross-phase V9 constraints and migration gates.
- Verification matrix: artifact/fresh-install/mapping/deployment/upgrade evidence levels.
- Decision log: ADR-0008 accepted for the baseline artifact.
- Open decisions: OAD-017 narrowed to deployment parity and pre-V9 upgrade path.

## Evidence boundary

The V9 SQL artifact was inspected from the backend repository on
2026-11-02, blob SHA `c287d420c59414412bd8a8283fdf290d6121c4e1`.
The script says MySQL 8.4, creates/uses `ziropos_v9`, targets a new empty
database, and contains no `DROP` statements. Inspection counted 24
tables, 51 foreign-key declarations, 13 check constraints, and 31
unique-key declarations.

The owner confirmation and repository SQL inspection do not prove that
all deployed database instances match this file, nor do they establish
a safe upgrade path for populated pre-V9 databases. No source code, SQL,
GitHub repository content, or historical roadmap was modified by this
documentation-pack update.
