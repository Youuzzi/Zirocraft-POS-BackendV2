# V9 Database Table Ownership and Mapping Audit

**Document ID:** ZP-REBUILD-005  
**Version:** 1.1  
**Status:** READ-ONLY BASELINE MAPPING — OWNERSHIP PROPOSALS NOT ACCEPTED  
**Baseline:** `db/v9/ziropos_v9_schema.sql`, main, blob `c287d420c59414412bd8a8283fdf290d6121c4e1`  
**Related:** ZP-ARCH-005, ZP-REBUILD-001, ZP-REBUILD-002, OAD-001, OAD-026, OAD-032, OAD-033

## 1. Purpose and evidence boundary

This document classifies the 24 tables defined by the owner-confirmed V9 SQL baseline into candidate domain ownership. It is a mapping aid, not a declaration that the current runtime database matches this script or that the new modular monolith must preserve the V9 schema.

The V9 script is a fresh-install schema artifact, not an in-place upgrade migration. Runtime parity, Hibernate behavior, upgrade path, backup/restore and out-of-band drift remain separate verification requirements under ZP-ARCH-005.

## 2. Table inventory and candidate ownership

| V9 table | Candidate owner | Mapping confidence | Evidence / unresolved issue |
|---|---|---|---|
| tbl_tenants | core.tenant | High (conceptual) | Tenant identity/lifecycle; OAD-001 controls tenant/store model |
| tbl_stores | core.store | High (conceptual) | Store identity/lifecycle; OAD-001 controls relationships |
| tbl_users | core.identity | Medium | V9 describes global identity, but membership and authorization need redesign |
| tbl_store_memberships | core.identity + core.authorization | Medium | Membership is not equivalent to permission or operational assignment; OAD-001/OAD-004 |
| tbl_account_tokens | core.identity | Proposed | No entity/repository mapping; token purpose and lifecycle must be verified; OAD-033 |
| tbl_store_policies | platform POS configuration or core.store policy | Unresolved | No entity/repository mapping; determine actual policy semantics and OAD-026; OAD-033 |
| tbl_settings | platform POS configuration / core.store settings | Unresolved | Inspect key semantics and ownership before deciding |
| tbl_category | core.catalog | Medium | Shared catalog candidate; vertical-specific taxonomy remains open |
| tbl_items | core.catalog with vertical extensions | Medium | Shared item identity may coexist with vertical-specific data |
| tbl_shifts | core.shift / operations (candidate) | Unresolved | Shift and cash session separation; OAD-008/OAD-009 |
| tbl_order_counters | core.order | Proposed | No entity/repository mapping; count-based numbering has concurrency risk; OAD-033 |
| tbl_orders | core.order + vertical-owned lifecycle | Medium | Current table mixes commercial, payment, fulfillment and void concerns; OAD-010/OAD-031 |
| tbl_order_items | core.order snapshot + vertical attributes | Medium | Preserve historical snapshots; separate vertical-specific fields only after usage audit |
| tbl_expenses | core.cash / operations (candidate) | Unresolved | Determine expense ownership, shift linkage and cash impact; OAD-009 |
| tbl_stock_ledger | core.inventory | High (conceptual) | POS outlet stock ledger; do not conflate with WMS warehouse inventory |
| tbl_recipes | business.fnb | High (conceptual) | Recipe revision and effective-date semantics unresolved; OAD-030 |
| tbl_approvals | core.authorization approval capability | Proposed | No entity/repository mapping; approval must be scoped and one-time; OAD-033 |
| tbl_audit_logs | core.audit | High (conceptual) | Store audit evidence; retention and durability contract remain open |
| tbl_platform_memberships | POS platform operator/admin context OR separately governed platform context | Unresolved | Verify whether this is tenant-facing POS SaaS or central operator authority; never infer from table name |
| tbl_platform_permissions | Same boundary as platform memberships | Unresolved | Permission catalog owner and actor population need source tracing |
| tbl_platform_membership_permissions | Same boundary as platform memberships | Unresolved | Role/permission assignment scope requires OAD-004 and platform boundary audit |
| tbl_platform_audit_logs | Platform audit boundary | Unresolved | Must identify whether tenant-facing POS admin or central operator audit |
| tbl_auth_sessions | core.identity | Medium | Authentication session lifecycle; confirm token/session coupling |
| tbl_auth_refresh_tokens | core.identity | Medium | Refresh rotation/reuse/revocation semantics need security design |

“High” indicates clear conceptual responsibility, not approval of schema or package structure. “Proposed” indicates a likely owner based on the documented OAD but still requires owner decision where stated.

## 3. Four unmapped tables explicitly tracked by OAD-033

The following four tables have no entity or repository mapping according to the current architecture decision record:

1. `tbl_order_counters`: candidate Order ownership. Verify whether the V9 table is used by any deployment or external process; design concurrency-safe numbering before use.
2. `tbl_store_policies`: unresolved. Inspect every column, SQL default and historical consumer; OAD-026 is the relevant policy decision.
3. `tbl_approvals`: candidate Authorization ownership. Define actor/action/resource/scope/expiry/reason/one-time consumption before mapping.
4. `tbl_account_tokens`: candidate Identity ownership. Establish token purpose, expiry, one-time semantics, hashing and revocation before mapping.

Do not silently drop, repurpose or map these tables just because no current JPA entity exists.

## 4. Important schema boundary observations

- V9 contains 24 tables, 51 foreign-key declarations, 13 check constraints and 31 unique-key declarations as counted in ZP-ARCH-005.
- V9 uses both global and store-scoped records. A blanket `store_id NOT NULL` rule is invalid.
- Selected composite foreign keys constrain store-scoped parent/child references, but database constraints do not replace application authorization or query scoping.
- V9 stores payment status and method on `tbl_orders`; it has no dedicated payment table. A separate Payment domain is a target design decision, not an existing schema fact.
- V9 order lines contain historical price/cost/tax/discount snapshots and kitchen/void fields. Their actual runtime use must be traced before any split.
- The V9 SQL baseline must not be treated as proof of live database parity or as an upgrade script.

## 5. Required follow-up evidence

| Evidence task | Why it is needed | Gate |
|---|---|---|
| Trace every table and column to source references, native SQL, reports and external integrations | Avoid retiring live behavior | Phase 1 / OAD-033 |
| Inspect all FK, unique, check and index definitions | Understand integrity and concurrency guarantees | Phase 1 / OAD-032 |
| Compare V9 SQL with actual deployed schema snapshots | Detect drift | Before database-changing phase |
| Identify owner and lifecycle for each sensitive/global table | Avoid cross-domain ownership | OAD-001/OAD-004/OAD-026/OAD-033 |
| Establish schema migration and Hibernate validation policy | Prevent uncontrolled schema mutation | OAD-032 |
| Define backup, restore and rollback proof | Protect existing data | Before cutover |

## 6. Explicit non-goals

- No SQL, entity, repository, migration or schema file is changed by this audit.
- No table is approved for deletion, retention, rename or merge.
- No OAD is closed.
- No tenant/store, role, platform-operator or payment model is silently selected.
- No database cutover or legacy runtime switch is authorized.


## 7. Official database and migration engineering baseline

The references below govern how database behavior is verified; they do not select the future POS schema or close OAD-032/OAD-033.
- [MySQL 8.4 InnoDB Locking and Transaction Model](https://dev.mysql.com/doc/refman/8.4/en/innodb-locking-transaction-model.html)
- [MySQL 8.4 Transaction Isolation Levels](https://dev.mysql.com/doc/refman/8.4/en/innodb-transaction-isolation-levels.html)
- [Flyway Versioned Migrations](https://documentation.red-gate.com/flyway/flyway-concepts/migrations/versioned-migrations)
- [Flyway Validate](https://documentation.red-gate.com/flyway/reference/commands/validate)

### 7.1 Database acceptance criteria

1. Record supported MySQL version, SQL modes, collation, timezone/session settings, isolation level, and storage engine for each environment.
2. Database integration and concurrency tests run against the supported MySQL version (preferably disposable Testcontainers). H2 tests cannot establish MySQL locking, isolation, constraint, or dialect correctness.
3. Protect concurrent invariants with suitable database mechanisms where possible: unique/check/foreign-key constraints, atomic conditional updates, or transactional locking. Application pre-checks alone are not race-safe.
4. For each multi-row command, document transaction ownership, isolation assumptions, lock order, retryable failures, deadlock handling, and rollback behavior.
5. Test simultaneous duplicate submissions, conflicting updates, stock/cash contention, lock timeout, deadlock retry, and rollback after partial work. Use deterministic barriers/latches and bounded timeouts rather than sleeps.
6. Test money and inventory invariants before/after commit, rollback, retry, and reversal. A successful SQL commit does not prove domain correctness.
7. Tenant/store ownership constraints and query scoping are both required. Foreign keys and composite keys provide integrity, not authorization.
8. Validate actual lock behavior for critical SQL statements; an isolation level is not a substitute for explicit domain concurrency design.

### 7.2 Migration acceptance criteria

1. Applied versioned migrations are immutable. Correct deployed history through a new forward migration; do not edit an already-applied migration.
2. CI validates migration naming/order/checksums and runs the full migration sequence against an empty supported MySQL database.
3. Where upgrades are supported, CI also starts from a representative prior schema/data fixture and applies forward migrations; fresh-install success alone is insufficient.
4. Migration tests verify constraints, indexes, defaults, nullability, foreign keys, and application compatibility—not merely Flyway success.
5. Hibernate schema validation agrees with the migration-managed schema. Runtime schema auto-update is not a substitute for reviewed migrations.
6. Backup/restore and rollback/forward-recovery procedures are exercised before data cutover. Destructive migrations require a separately reviewed recovery plan.
7. Retain Flyway validation/checksum evidence with release artifacts. Successful validation proves migration-history consistency, not data correctness or application behavior.

### 7.3 V9 evidence boundary

The V9 SQL remains a historical fresh-install baseline. It is not the new POS migration starting point, production parity evidence, or authorization policy. Each table/column disposition requires source traceability, ownership approval, and a migration/recovery plan. All four OAD-033 unmapped tables remain unresolved.

## 8. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-11-30 | Initial read-only mapping of V9 tables and candidate domain ownership | Prior revision |
| 1.1 | 2026-12-01 | Added MySQL 8.4 transaction/concurrency and Flyway migration acceptance criteria; retained V9 and OAD evidence boundaries | READ-ONLY BASELINE + PROPOSED ENGINEERING CRITERIA |
