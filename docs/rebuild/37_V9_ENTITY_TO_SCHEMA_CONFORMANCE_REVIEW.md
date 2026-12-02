# V9 Entity-to-Schema Conformance Review

**Document ID:** ZP-REBUILD-039  
**Version:** 1.0  
**Date:** 2026-12-03  
**Status:** PHASE 1 WORKING TRACE — PARTIAL / NOT EXIT-ACCEPTED  
**Baseline:** `main` after PR #58 merge `4765a3867874eb27456df7fecdfa415916738c8c`  
**Scope:** Focused comparison of legacy JPA entity mappings against `db/v9/ziropos_v9_schema.sql`.

## 1. Purpose and limits

This review compares the V9 DDL with 20 inspected legacy entity classes and the shared `BaseTenantEntity`. It focuses on identity relationships, tenant/store scope, columns, inherited mappings, and schema-only tables.

This is not a complete Hibernate boot/validation run against MySQL, not a complete audit of all repository queries, and not proof that the current packaged runtime uses the V9 schema. The default runtime and the POS profile differ; see ZP-REBUILD-037. The conclusions below are source/DDL conformance findings only.

No Java, SQL, migration, endpoint, or frontend code is changed. No OAD is closed, and no source move, deletion, or cutover is authorized.

## 2. Confirmed high-risk relationship mismatches

### 2.1 Store-member identity versus global user identity

V9 deliberately models a global user separately from their store membership. Several operational tables then reference a membership using a composite key `(store_id, user_id)`, not the global `tbl_users(id)` key.

| Entity field | Legacy JPA association | V9 DDL foreign key | Finding |
|---|---|---|---|
| `ShiftEntity.user` | `UserEntity`, join `user_id` | `(store_id,user_id) -> tbl_store_memberships(store_id,user_id)` | Mapping target is semantically wrong |
| `ShiftEntity.openedBy` | `UserEntity`, join `opened_by` | `(store_id,opened_by) -> tbl_store_memberships(store_id,user_id)` | Mapping target is semantically wrong |
| `ShiftEntity.closedBy` | `UserEntity`, join `closed_by` | `(store_id,closed_by) -> tbl_store_memberships(store_id,user_id)` | Mapping target is semantically wrong |
| `OrderEntity.createdBy` | `UserEntity`, join `created_by` | `(store_id,created_by) -> tbl_store_memberships(store_id,user_id)` | Mapping target is semantically wrong |
| `OrderEntity.voidBy` | `UserEntity`, join `void_by` | `(store_id,void_by) -> tbl_store_memberships(store_id,user_id)` | Mapping target is semantically wrong |
| `ExpenseEntity.user` | `UserEntity`, join `user_id` | `(store_id,user_id) -> tbl_store_memberships(store_id,user_id)` | Mapping target is semantically wrong |
| `StockLedgerEntity.createdBy` | `UserEntity`, join `created_by` | `(store_id,created_by) -> tbl_store_memberships(store_id,user_id)` | Mapping target is semantically wrong |

This is not a cosmetic ORM annotation issue. The database's composite FK encodes that the actor must have a membership in the same store as the operation. A plain `UserEntity` association does not represent that invariant. Any replacement must model actor membership and store scope explicitly, including how revoked/suspended memberships and historical actor references behave.

By contrast, `AuditLogEntity.user` references `tbl_users(id)` in V9. That mapping is intentionally a global identity reference in the current schema and must not be mechanically changed to membership without a separate policy decision.

### 2.2 Tenant/store base class and filter semantics

`BaseTenantEntity` contributes `store_id`, `external_id`, `deleted_at`, `created_at`, and `updated_at` to subclasses. Its `tenantFilter` condition is `store_id = :tenantId`.

- The actual predicate is store-scoped, although the filter name and parameter say tenant. This naming can lead callers to pass a tenant ID where a store ID is required.
- `deletedFilter` uses `deleted_at = 0`. This assumes the stored soft-delete sentinel is zero.
- The base `@PrePersist` rejects a missing `storeId` and initializes `deletedAt` to zero. This is useful fail-fast behavior, but does not normalize existing null rows.
- `tbl_items.deleted_at` is nullable in V9 DDL, unlike several other store-scoped tables that declare it NOT NULL DEFAULT 0. Null item rows will not satisfy `deleted_at = 0` and can be hidden when the filter is enabled.

The filter activation sites, parameter values, query paths, and existing-data null distribution remain to be audited. Do not treat the presence of Hibernate filters as proof of tenant isolation.

## 3. Additional mapping and schema risks

| Area | Observed source / DDL evidence | Risk / required verification |
|---|---|---|
| Order idempotency | `OrderEntity.idempotencyKey` declares `unique = true`; V9 DDL defines unique `(store_id,idempotency_key)` | Entity metadata expresses a global unique constraint, not the store-scoped uniqueness contract. Confirm no schema-generation path relies on this annotation; test concurrent same-key requests in one store and across different stores. |
| Item soft delete | `ItemEntity` inherits the base `deleted_at = 0` filter; V9 `tbl_items.deleted_at` is nullable | Null values are not visible under the filter; establish data normalization and consistent DDL policy before rollout. |
| Order-line quantity | `OrderItemEntity.quantity` is `BigDecimal`; V9 uses `DECIMAL(19,4)`; prior order audit found request/service integer conversions | Persistence precision does not guarantee fractional quantity support end-to-end. Trace request validation, calculation, stock consumption, and tests before claiming support. |
| Expense integrity | V9 has `CHECK (amount > 0)`; entity enforces non-null but no equivalent Bean Validation is established by the inspected declaration | Confirm service/controller validation and database integration tests for zero/negative values. |
| Shift variance | V9 includes `variance`; `ShiftEntity` maps a default-named `variance` column | Column presence aligns; calculation, close-time snapshot, and reconciliation semantics remain governed by open shift/cash decisions. |
| Platform role vocabulary | V9 CHECK permits `MANAGEMENT`, `CUSTOMER_SUCCESS`, `BILLING`, `ENGINEERING`; legacy `PlatformRole` is the mapped enum | This is a legacy vocabulary. Reconcile it with the current platform governance model through an explicit decision; do not silently remap roles or grant authority. |
| Platform membership permissions | Composite permission entity and ID map a join table with grant metadata | Verify composite ID columns, uniqueness, revocation semantics, and permission evaluator call sites; an entity/repository alone does not prove enforcement. |
| Store settings | `SettingEntity` maps `tbl_settings`; V9 makes `store_id` unique and stores one row per store | Verify repository assumptions and bootstrap behavior for stores without a settings row. |
| Store entity | `StoreEntity` has scalar `tenantId`, not a JPA relation to `TenantEntity`; V9 has a tenant FK | ORM navigation is absent; verify service-level tenant ownership validation and repository query scope. |

## 4. Entity/table coverage observed

The following 20 entity-to-table mappings were inspected against the V9 DDL:

| V9 table | Entity | Mapping note |
|---|---|---|
| `tbl_tenants` | `TenantEntity` | Direct table/column mapping observed |
| `tbl_stores` | `StoreEntity` | Tenant FK represented as scalar `tenantId` |
| `tbl_users` | `UserEntity` | Global identity mapping observed |
| `tbl_store_memberships` | `MembershipEntity` | Inherits store scope and audit timestamps from `BaseTenantEntity` |
| `tbl_settings` | `SettingEntity` | Store settings mapping observed |
| `tbl_category` | `CategoryEntity` | Inherits store and soft-delete fields |
| `tbl_items` | `ItemEntity` | Inherits store and soft-delete fields; nullable deleted_at caveat |
| `tbl_shifts` | `ShiftEntity` | Actor associations mismatch membership FKs |
| `tbl_orders` | `OrderEntity` | Creator/voider associations mismatch membership FKs; idempotency uniqueness metadata differs |
| `tbl_order_items` | `OrderItemEntity` | Decimal quantity mapped; end-to-end integer conversion risk remains |
| `tbl_expenses` | `ExpenseEntity` | Actor association mismatch membership FK |
| `tbl_stock_ledger` | `StockLedgerEntity` | Creator association mismatch membership FK |
| `tbl_recipes` | `RecipeEntity` | Store/item relations present; full composite-FK ORM mapping needs verification |
| `tbl_audit_logs` | `AuditLogEntity` | User relation targets global identity as DDL specifies |
| `tbl_platform_memberships` | `PlatformMembershipEntity` | Role vocabulary constrained by legacy CHECK |
| `tbl_platform_permissions` | `PlatformPermissionEntity` | Permission code mapping observed |
| `tbl_platform_membership_permissions` | `PlatformMembershipPermissionEntity` + composite ID | Composite mapping needs detailed verification |
| `tbl_platform_audit_logs` | `PlatformAuditLogEntity` | Platform audit mapping observed |
| `tbl_auth_sessions` | `AuthSessionEntity` | User/session scope mapping observed |
| `tbl_auth_refresh_tokens` | `RefreshTokenEntity` | Session/token mapping observed |

Four V9 tables had no direct matching entity in the inspected entity inventory:

- `tbl_account_tokens`
- `tbl_store_policies`
- `tbl_order_counters`
- `tbl_approvals`

Their absence from the inspected entity directory does not prove they are unused. Search all Java, SQL, JDBC/native query, configuration, and test sources before assigning a final disposition.

A tenant repository was not present in the inspected repository inventory despite `TenantEntity` existing. This is a repository/service coverage gap to trace, not proof the table is unreachable.

## 5. Required follow-up before Phase 1 exit

1. Inspect all repository query definitions and every service/controller caller for the affected actor associations.
2. Verify exact composite FK mappings and whether Hibernate can validate the intended join metadata against the V9 schema.
3. Run schema validation against a clean MySQL 8.4 database using the intended POS runtime profile; do not substitute H2-only validation.
4. Verify filter enable/disable lifecycle and parameter source for every request and worker path.
5. Inspect actual V9 data/import fixtures for null `deleted_at` values and define a consistent sentinel policy.
6. Reconcile platform role vocabulary only through the applicable owner decision; do not change enum values or grants as part of this audit.
7. Trace the four schema-only tables through all SQL/native queries, service methods, tests, and documentation.
8. Extend concurrency and isolation tests to cover membership-scoped actors, idempotency keys, and cross-store rejection.

## 6. Phase 1 status

This review identifies concrete mapping risks but is a partial source/DDL comparison. Phase 1 remains OPEN. No migration readiness, Hibernate compatibility, tenant-isolation acceptance, role-policy approval, or legacy deletion readiness is claimed.
