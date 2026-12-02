# Terminal, POS Session, and Device Trust Source Audit

**Document ID:** ZP-REBUILD-032  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — no terminal, device identity, session binding, or idle-lock policy approved  
**Source baseline:** 20b51e3c1eb0a09e9b1db4275db18b03bfb37f63  
**Related:** OAD-004, OAD-007, OAD-025, OAD-027, OAD-032, OAD-033; ZP-REBUILD-005, ZP-REBUILD-030

## 1. Purpose and evidence boundary

This audit traces the legacy terminal-related schema artifacts, the V9 schema used by MySQL integration tests, STORE authentication-session persistence and token validation, terminal metadata on order requests/events/audit, and existing session tests.

It is a source-level audit, not a production database parity check, device attestation assessment, penetration test, or approval to introduce a terminal registry or change session policy.

Evidence labels:
- **Verified present:** directly observed in source, schema, or tests.
- **Verified absent from inspected tree:** no production source consumer or implementation was found in the complete recursive source inventory and targeted code search.
- **Not established:** the available source does not prove the behavior; it must not be assumed.
- **Decision blocked:** implementation depends on an OPEN OAD.

## 2. Executive findings

1. A STORE-scoped authentication session exists and is bound to a user and selected Store. Access JWTs carry a session ID (sid); every protected request checks that the session exists, is not revoked, and is within idle and absolute expiry.
2. Refresh tokens are stored as SHA-256 hashes, rotated under a pessimistic row lock, and reuse of a consumed token revokes the entire session. Logout revokes the session and causes its access token to be rejected.
3. Session rows capture User-Agent as device_info and the request remote address as ip_address. No device fingerprint, registered terminal identifier, device attestation, or terminal-to-session binding was found.
4. terminalId is accepted as an ordinary OrderRequest field and copied into an asynchronous OrderEvent, then written to the tenant audit terminal_id column. No server-side registry lookup or validation establishes that the value identifies a registered device.
5. The legacy db/schema.sql snapshot contains tbl_terminals, tbl_shift_sessions, and terminal foreign keys on legacy Shift/Order structures. The V9 SQL used by the integration-test fixture contains tbl_auth_sessions and tbl_auth_refresh_tokens, but no tbl_terminals or tbl_shift_sessions; V9 Shift/Order mappings also have no terminal binding.
6. Idle expiry is extended in the refresh flow, not by ordinary authenticated requests: the only inspected lastSeenAt writes are session creation and successful refresh. PASSWORD_CHANGED exists as a revoke-reason enum and passwordChangedAt exists on User, but no password-change session-revocation consumer was found.
7. Existing integration tests cover login/store selection, refresh rotation/reuse, logout, membership revocation, and idle/absolute expiry. No terminal registration, device binding, terminal revocation, multi-user terminal, or password-change invalidation test was found.

## 3. Authentication session implementation

### 3.1 Session creation and token scopes

- AuthController.login verifies credentials and returns a short-lived selection token and active Store options. It does not create a STORE session yet.
- AuthController.selectStore validates the selection token, active user, active membership, and Store existence, then calls AuthSessionService.openStoreSession.
- openStoreSession creates a new AuthSessionEntity with scope STORE, user ID, Store ID, creation time, last-seen time, idle expiry, absolute expiry, User-Agent, and remote IP.
- The configured source constants are 12 hours for idle timeout and 7 days for absolute timeout. JwtUtil issues a 15-minute access token, a 12-hour refresh token, and a 5-minute selection token.
- The access and refresh JWTs include the session external ID in the sid claim and the Store ID in storeId. The selection token has no Store or session claim.
- SessionScope.PLATFORM exists in the enum and V9 schema, but the inspected login/session service creates only STORE sessions. No platform session issuance or validation flow was found in the inspected production tree.

### 3.2 Access-token validation

JwtRequestFilter validates the access-token type and then loads the user, session, and Store membership from persistence. It rejects a missing/revoked/expired session, mismatched session user or Store, inactive user, or inactive/missing membership. The role is reloaded from the membership record rather than trusted from a JWT role claim.

The session expiry check is performed on each authenticated request. However, this filter does not update lastSeenAt or idleExpiresAt.

### 3.3 Refresh rotation, reuse detection, and logout

- Refresh-token hashes are stored in tbl_auth_refresh_tokens; raw refresh tokens are not persisted by the entity.
- Rotation selects the token row with a pessimistic write lock.
- A previously used refresh token triggers REUSE_DETECTED and revokes the whole session.
- Expired token/session state is revoked with reason EXPIRED.
- User status and Store membership are revalidated during refresh. Inactive user or missing/revoked membership causes session revocation.
- A successful refresh updates lastSeenAt, extends idle expiry up to the fixed absolute expiry, marks the old token used, and issues a replacement.
- Logout finds the session through the supplied refresh token and revokes it. The access-token filter then rejects the revoked session.

The integration suite includes a concurrent same-token refresh test expecting exactly one success and one unauthorized response.

## 4. Device and terminal identity

### 4.1 Session device metadata

AuthSessionEntity.deviceInfo and ipAddress are optional descriptive fields. AuthController.selectStore populates them from the HTTP User-Agent header and getRemoteAddr(). No cryptographic device key, browser installation identifier, hardware identifier, signed device claim, device enrollment challenge, or fingerprint verifier was found.

These values are useful request/session metadata but do not establish a trusted device identity. User-Agent and remote IP are client/network-derived and may change or be shared.

### 4.2 Terminal request attribution

OrderRequest.terminalId is a plain String field. OrderServiceImpl.createOrder copies it into OrderEvent.terminalId; OrderEventListener passes it to AuditServiceImpl.log, which persists it in AuditLogEntity.terminalId.

No lookup against a registered terminal, Store ownership check for a terminal ID, active-terminal check, session claim comparison, or FK-backed terminal reference exists in this path. The audit value therefore represents client-supplied attribution, not verified terminal provenance.

The inspected OrderEntity has no terminal field. V9 tbl_orders has no terminal column; V9 tbl_shifts has no terminal column. Legacy db/schema.sql contains terminal columns on legacy order/shift tables, but those columns are not mapped by the current inspected entities.

### 4.3 Legacy terminal/session schema versus V9

The repository contains two materially different schema artifacts:

| Artifact | Terminal/session structures | Evidence boundary |
|---|---|---|
| db/schema.sql | tbl_terminals, tbl_shift_sessions, tbl_shifts.terminal_id, and legacy tbl_orders.terminal_id | Repository snapshot described by Database Freeze; not proof of deployed database parity or active runtime consumers |
| db/v9/ziropos_v9_schema.sql | tbl_auth_sessions, tbl_auth_refresh_tokens; no tbl_terminals or tbl_shift_sessions | Schema actually mounted by AbstractDatabaseIntegrationTest into MySQL 8.4 Testcontainers |

The legacy tbl_terminals definition includes Store ID, external ID, name, device type, active flag, last-active time, and soft-delete timestamps. Legacy tbl_shift_sessions references a terminal and user and carries session-token/fingerprint fields. No matching production JPA entity, repository, service, controller, or runtime consumer was found for these legacy tables.

Do not treat the existence of these legacy DDL structures as an implemented terminal registry. Conversely, do not claim that an external deployment has no such data: deployed-schema parity is outside this source audit.

## 5. Session activity, revocation, and concurrency boundaries

- lastSeenAt is assigned at STORE session creation and updated after successful refresh. No ordinary-request activity touch was found.
- The 12-hour idle window is therefore refreshed by the refresh endpoint, not by every authenticated business request. The effective meaning of “idle” depends on client refresh behavior and has not been separately specified or tested against continuous activity without refresh.
- UserEntity.passwordChangedAt is persisted, and SessionRevokeReason.PASSWORD_CHANGED is declared. No password-change flow invoking session revocation was found.
- The repository exposes lookup by session external ID and active sessions by user, but no operator-facing session inventory/revoke endpoint or device-revocation workflow was found in the inspected tree.
- openStoreSession creates a new session on each successful Store selection. No per-user, per-Store, per-terminal uniqueness or concurrent-session cap was found. This permits multiple session rows at the persistence level; it does not define the product's intended shared-terminal behavior.
- Session creation stores Store and user scope, but no terminal identifier. The OAD-007 question of one terminal serving multiple simultaneous users is not represented in the current runtime model.

## 6. Existing verification evidence

Observed tests:
- AuthSessionIntegrationTest: login and Store selection; wrong password and suspended user; selected Store token access; membership denial; selection-token denial on business endpoints; refresh rotation; reuse revokes the whole session; logout invalidates refresh and access; revoked membership blocks access/refresh.
- SessionExpiryIntegrationTest: idle expiry; absolute expiry; refresh-token expiry; successful refresh extends idle window; concurrent use of one refresh token allows only one successful rotation.
- AbstractDatabaseIntegrationTest: MySQL 8.4 Testcontainers loads db/v9/ziropos_v9_schema.sql and configures Hibernate ddl-auto=validate.

Not found in the inspected test tree:
- Terminal registration, rename, activation/deactivation, deletion, or cross-Store terminal denial.
- Session binding to a registered terminal or cryptographic device identity.
- Shared terminal with multiple simultaneous users, or a single-user terminal restriction.
- Session inventory, per-device logout/revocation, and terminal revocation invalidating sessions.
- Idle activity extension from ordinary authenticated requests.
- Password-change invalidation of existing access and refresh tokens.
- Device replacement, lost-device recovery, or offline terminal trust.

## 7. Gap register additions and updates

- **GAP-058 — Terminal registry and lifecycle:** legacy terminal DDL exists, but no corresponding V9 table or production entity/repository/service/API consumer was found. The target registry, if required, needs an owner decision and explicit lifecycle/scope contract.
- **GAP-059 — Trusted terminal identity and session binding:** client-supplied terminalId is copied into audit metadata without registry validation; STORE sessions store only User-Agent/IP metadata and are not bound to a terminal/device identity.

GAP-052 is expanded with the more precise evidence that ordinary requests do not update session activity, successful refresh does, and the declared password-change revoke reason has no observed consumer. This audit does not claim that the existing refresh-based expiry implementation is exploitable; it records a policy/verification mismatch that needs an explicit idle definition.

## 8. OAD-007 decision questions and implementation boundary

OAD-007 remains OPEN. The source audit does not select any of the following:
1. Whether a terminal is a registered physical device, browser installation/device identity, or logical workstation.
2. Whether a terminal is Store-scoped and whether a registered terminal can be reassigned or shared.
3. Whether one terminal may have multiple simultaneous user sessions, and whether one user may hold concurrent sessions across terminals/Stores.
4. Whether a session binds to a terminal, a device key, a browser installation, or only user + Store.
5. Required terminal enrollment, approval, replacement, deactivation, lost-device recovery, and administrator revocation actors.
6. Idle-lock semantics, activity definition, access/refresh lifetime, absolute lifetime, and behavior during network/offline periods.
7. Whether password change, membership/role change, account suspension, terminal deactivation, or Store lifecycle changes revoke existing sessions immediately.
8. Required audit evidence and retention for terminal enrollment, session issuance, lock, logout, revocation, and recovery.

Related gates remain separate: OAD-004 governs role-assignment scope; OAD-025 governs credential/MFA/PIN lifecycle; OAD-027 governs audit durability and evidence; OAD-032/OAD-033 govern persistence and schema disposition.

No terminal registry, session policy, authentication flow, JWT claim, API, database, schema, migration, or runtime behavior is changed or approved by this read-only audit.

## 9. Source inventory reviewed

- Authentication: AuthController, AuthSessionService, AuthSessionEntity, RefreshTokenEntity, AuthSessionRepository, RefreshTokenRepository, JwtUtil, JwtRequestFilter, SecurityConfig.
- Terminal attribution: OrderRequest, OrderServiceImpl.createOrder, OrderEvent, OrderEventListener, AuditServiceImpl, AuditLogEntity, OrderEntity, ShiftEntity.
- Schema: db/schema.sql, db/v9/ziropos_v9_schema.sql, Database Freeze, V9 table ownership audit.
- Tests: AuthSessionIntegrationTest, SessionExpiryIntegrationTest, AbstractDatabaseIntegrationTest.
- Governance: canonical OAD-007, OAD-004, OAD-025, OAD-027, OAD-032, OAD-033; identity/membership source audit.
