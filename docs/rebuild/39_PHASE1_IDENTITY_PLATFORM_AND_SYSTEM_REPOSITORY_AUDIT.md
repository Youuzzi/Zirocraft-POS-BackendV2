# Phase 1 Identity, Session, Platform, and System-Scoped Repository Audit

**Document ID:** ZP-REBUILD-041  
**Version:** 1.0  
**Date:** 2026-12-03  
**Status:** PHASE 1 WORKING AUDIT — PARTIAL / NOT EXIT-ACCEPTED  
**Audit type:** Read-only source, repository, and focused call-site inspection  
**Baseline commit:** `5fadd2a56feda353c599b43a29e3794fe1c380de` (PR #60 merge)  
**Scope:** Remaining identity/session, refresh-token, platform-membership/permission, platform-audit, system-scoped Store, tenant/settings repositories, plus targeted production SQL-access search.

## 1. Purpose and evidence boundary

This audit extends ZP-REBUILD-037 through ZP-REBUILD-040. It follows repository contracts for authentication sessions, refresh-token rotation, platform membership/permission persistence, platform audit, Store/Tenant access, and Store settings. It also checks selected service/filter/controller call sites and searches for direct SQL access patterns.

The review is limited to source declarations and inspected call paths at the stated baseline. It is not a runtime penetration test, a complete compiler/reference graph, a MySQL session/lock experiment, or proof that every repository is reachable or unreachable. Targeted code-search results may be incomplete or indexed asynchronously; absence of a search hit is not proof of absence.

No Java, SQL, schema, configuration, test, frontend, or runtime behavior was changed. No OAD/GAP was closed, no role or permission was granted, no persistence design was approved, and no legacy source was moved or deleted.

## 2. Identity and session repository contracts

### 2.1 AuthSessionRepository

The repository exposes:
- `findByExternalId(externalId)`
- `findByUser_IdAndRevokedAtIsNull(userId)`
- inherited JpaRepository operations.

The session external ID is globally unique in `tbl_auth_sessions`. The entity stores global `user_id`, immutable session `scope`, optional `store_id`, creation/last-seen timestamps, idle and absolute expiry, revocation metadata, device information, and IP address.

Observed consumers include `JwtRequestFilter` and `AuthSessionService`:
- The request filter resolves a session by the signed token's session ID, then checks that session user ID and store ID match the token/user before checking active membership through a store-scoped membership query.
- Refresh rotation resolves the session from the refresh-token row and rechecks active user status and active membership for the session's store.
- The session lookup itself is global by unique external ID; the caller performs the user/store binding checks. The repository method does not encode those checks in its own signature.

This is a deliberate identity/session lookup pattern in the observed flow, not by itself proof of a tenant data leak. The security invariant depends on every caller preserving the subsequent binding checks.

### 2.2 RefreshTokenRepository and rotation flow

The repository exposes:
- `findByTokenHash(tokenHash)`
- `findByTokenHashForUpdate(hash)`, a JPQL query with `PESSIMISTIC_WRITE`
- `findBySessionId(sessionId)`
- inherited JpaRepository operations.

The entity stores a globally unique SHA-256 token hash, session ID, issued/expiry/used/revoked timestamps, and replacement token ID. Raw refresh tokens are not stored in the mapped entity.

`AuthSessionService.rotate` is transactional and obtains the token row through the pessimistic-lock query before loading the session. It rejects reuse, revoked/expired state, inactive users, and inactive/missing store membership; then it issues a replacement token, marks the old token used, and links the replacement. The method declares `noRollbackFor = ResponseStatusException.class` so that a detected reuse/expiry revocation can persist even when the request is rejected.

`logout` looks up the token without the pessimistic-lock method, resolves the session, and revokes the session if not already revoked. `revokeSession` iterates token rows for the session and marks unused, non-revoked tokens revoked; used historical token rows remain as history.

The source shows an intentional serialization point for refresh rotation. It does not by itself prove database-specific lock behavior, concurrent rotate/logout outcomes, isolation level, or deadlock/retry behavior. Existing session tests should be supplemented with adversarial concurrent refresh, reuse, logout-versus-rotate, expiry-boundary, and rollback-persistence scenarios before this lifecycle is accepted.

## 3. Platform membership and permission persistence

### 3.1 Repository and entity surface

The inspected repository contracts are:
- `PlatformMembershipRepository.findByUser_IdAndRevokedAtIsNull(userId)`
- `PlatformMembershipRepository.findByUser_IdAndPlatformRoleAndRevokedAtIsNull(userId, role)`
- `PlatformMembershipPermissionRepository.findById_PlatformMembershipId(membershipId)`
- `PlatformPermissionRepository`, with inherited JpaRepository operations only.

The mapped entities represent global user-to-platform-role membership, a composite membership/permission join with grant metadata, and a permission catalogue keyed by code. The membership role is immutable after insert in the entity mapping; revocation metadata remains mutable. Permission join grant time is initialized on insert.

In the inspected application service/filter/controller set, no concrete platform membership grant/revoke workflow or permission-evaluation call site was identified. This is a bounded observation, not a complete proof that the repositories are unreachable: repository injection can exist outside the inspected set, and reflection/configuration can affect reachability. The platform persistence surface must therefore be treated as **declared but enforcement/workflow evidence incomplete**, not as an operationally complete Platform Administration module.

The current six-role Central Platform governance model is documented separately. The legacy enum/table vocabulary and these repository declarations must not be treated as approval to grant or translate roles. OAD-024 and other applicable platform/identity decisions remain authoritative and open where recorded.

### 3.2 Required follow-up

Before any platform repository is reused, removed, or expanded:
1. Complete a whole-production-source symbol/reference scan for all three repository types and their entity types.
2. Trace the actual authorization evaluator, role catalogue, grant/revoke commands, actor attribution, and audit writes.
3. Verify database uniqueness, FK behavior, revocation semantics, and concurrent last-owner/privilege-escalation cases.
4. Reconcile legacy role vocabulary only through the applicable owner decisions.
5. Add positive and negative tests proving no tenant membership or store role implies platform authority.

## 4. Platform audit versus tenant audit

`PlatformAuditLogEntity` is annotated `@Immutable`; its mapped fields are marked non-updatable. `PlatformAuditLogRepository` documents an insert/read-only convention and exposes a read method by actor. The V9 DDL previously inspected defines database triggers rejecting UPDATE and DELETE on `tbl_platform_audit_logs`.

The repository still extends JpaRepository, which exposes generic mutation methods at the Java API level. The entity annotation and database triggers are the actual enforcement layers; a comment is not. Verify trigger presence on every deployed database and exercise attempted UPDATE/DELETE through the application and direct database paths.

This differs from tenant `AuditLogEntity`: it is mutable, uses a standard JpaRepository, and the inspected V9 DDL has no corresponding append-only triggers. This difference is already recorded in earlier audit documents and remains an unresolved audit-integrity design issue; do not assume platform audit guarantees apply to tenant audit.

No concrete platform audit writer was identified in the inspected application service set. The existence of the entity, repository, and database trigger does not prove that platform security/governance actions are currently being recorded.

## 5. System-scoped Store, Tenant, and settings access

### 5.1 StoreRepository

`StoreRepository` explicitly documents system-scoped access without the Hibernate tenant filter. Its methods are:
- `findByDeletedAt(deletedAt)`
- `findByTenantIdAndDeletedAt(tenantId, deletedAt)`
- `findByIdAndDeletedAt(id, deletedAt)`.

Observed use includes:
- `TenantFilter` resolving the store identified by the signed token before activating request store scope.
- `ShiftCleanupTask` enumerating all non-deleted stores for a cross-store scheduled task.

This global access is necessary for those system-level operations, but it is a privileged persistence boundary. Future platform administration code must not treat a globally scoped StoreRepository as a tenant-scoped query API. Tenant/store ownership checks must be explicit at the service boundary.

### 5.2 TenantRepository gap

`TenantEntity` maps `tbl_tenants`, but the inspected repository inventory contains no dedicated `TenantRepository`. `StoreEntity` maps `tenant_id` as a scalar field and does not expose a JPA relationship to TenantEntity.

This does not establish that tenant data is unreachable: code may use another repository, direct entity manager access, or a system query. However, no explicit Tenant persistence port/repository was identified in the current repository inventory. Trace all tenant lifecycle reads/writes and the owner/tenant/store authorization path before designing a replacement.

### 5.3 SettingRepository

`SettingRepository.findByStoreId(storeId)` expresses store scope in its query method. The observed `SettingServiceImpl` injects this repository. This is stronger than a global settings finder, but the complete caller path, absent-row/bootstrap behavior, and ownership validation should remain in the Store configuration audit rather than being inferred from the repository signature alone.

## 6. Direct SQL and query mechanism search

Targeted production-source search found:
- `EntityManager` usage in `TenantFilter` to unwrap the Hibernate Session and enable filters.
- `JdbcTemplate` references in the inspected search results only in test support/schema-contract validation files.
- No production `createNativeQuery`, `nativeQuery = true`, `@Modifying`, or JdbcTemplate call site was identified by the targeted search.

This is not a definitive statement that the application contains no raw SQL. The search index may lag the default branch and the targeted pattern set is not a formal static-analysis proof. A complete source scan should include JDBC APIs, EntityManager query methods, Hibernate Session SQL APIs, database functions/procedures, migration scripts, and SQL embedded in resources.

## 7. Findings and follow-up evidence

| ID | Finding | Evidence level | Follow-up |
|---|---|---|---|
| ID-01 | Session lookups are global by unique external ID; user/store binding is enforced by callers after lookup | Direct repository and filter/service source | Add tests for mismatched user/store/session combinations at every entry point |
| ID-02 | Refresh rotation uses a pessimistic lock and explicit reuse/expiry revocation; logout uses an unlocked token lookup | Direct repository and service source | Verify MySQL concurrency, lock ordering, rollback, and logout/rotation races |
| PL-01 | Platform membership/permission repositories and entities exist, but no concrete grant/evaluation workflow was identified in the inspected application service set | Repository/entity declarations plus bounded call-site inspection | Complete whole-source references and authorization evaluator trace |
| PL-02 | Platform audit has entity immutability and V9 DB triggers, but repository API still exposes generic mutation methods and no writer was identified in inspected services | Entity/repository source and prior V9 DDL review | Verify deployed triggers, write call sites, and attempted mutation rejection |
| PL-03 | Tenant audit remains mutable and lacks the platform audit's inspected DB append-only triggers | Entity/repository and V9 DDL evidence, also recorded in prior audits | Resolve audit durability/integrity under OAD-027 and GAP-027 |
| SYS-01 | StoreRepository is deliberately system-scoped and used by request scope resolution and cross-store scheduled enumeration | Repository and consumer source | Keep it behind privileged application services; test tenant/actor authorization |
| SYS-02 | TenantEntity exists without a dedicated TenantRepository in the inspected repository inventory | Complete repository-path inventory and entity mapping | Trace tenant lifecycle persistence and define an explicit module-owned port |
| SQL-01 | Targeted search found no production native SQL/JdbcTemplate call site; EntityManager is used for Hibernate Session filter setup | Targeted source search only | Run a complete source/resource scan before declaring raw SQL inventory complete |

These IDs are local audit references, not canonical GAP IDs. They do not close or create GAP/OAD records.

## 8. Phase 1 status

This audit adds focused evidence for identity/session repositories, platform persistence declarations, system-scoped Store access, the missing explicit TenantRepository, and targeted SQL-access mechanisms. It does not complete the whole-repository reference graph, prove production lock behavior, establish a complete platform authorization workflow, or prove absence of raw SQL.

Phase 1 remains OPEN and NOT EXIT-ACCEPTED. No runtime readiness, tenant-isolation acceptance, authorization-policy approval, migration readiness, or legacy deletion readiness is claimed.

## 9. Source inventory reviewed

- Repositories: `AuthSessionRepository`, `RefreshTokenRepository`, `PlatformMembershipRepository`, `PlatformMembershipPermissionRepository`, `PlatformPermissionRepository`, `PlatformAuditLogRepository`, `AuditLogRepository`, `StoreRepository`, `SettingRepository`, `UserRepository`.
- Entities: `AuthSessionEntity`, `RefreshTokenEntity`, `PlatformMembershipEntity`, `PlatformMembershipPermissionEntity`, `PlatformMembershipPermissionId`, `PlatformPermissionEntity`, `PlatformAuditLogEntity`, `AuditLogEntity`, `StoreEntity`, `TenantEntity`.
- Consumers: `AuthSessionService`, `JwtRequestFilter`, `TenantFilter`, `AuditServiceImpl`, `AuditController`, `SettingServiceImpl`, `ShiftCleanupTask`.
- SQL/schema references: `db/v9/ziropos_v9_schema.sql` and the previously registered V9 entity-to-schema conformance review.
- Search targets: JDBC template, EntityManager, native-query, modifying-query, and repository method references.
