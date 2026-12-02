# Identity, Membership, Role, and Permission Enforcement Source Audit

**Document ID:** ZP-REBUILD-030  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — no identity, membership, role, permission, MFA, or platform-access policy approved  
**Source baseline:** `278743066c967813b6c9e85c415b485574e8dc12` (PR #48 merge; production source unchanged by that documentation-only merge)  
**Related:** OAD-001, OAD-004, OAD-024, OAD-025, OAD-027, OAD-028, ZP-REBUILD-013, ZP-REBUILD-014, ZP-REBUILD-015

## 1. Purpose and evidence boundary

This audit traces the legacy authentication and authorization implementation against V9 DDL, the current role proposal, decision briefs, and inspected integration tests. It distinguishes code that exists from target policies that remain unapproved. It is not a penetration test, production configuration review, or approval to implement a new identity/authorization model.

Evidence labels:
- **Verified present:** directly observed in source, DDL, or tests.
- **Verified absent from inspected tree:** no production class/path or table consumer was found in the complete recursive source inventory.
- **Not established:** requires runtime, concurrency, deployment, or broader adversarial evidence.
- **Decision blocked:** requires an owner decision or detailed design under an OPEN OAD.

## 2. Executive findings

1. The legacy model has one global `UserEntity` identity (unique email) and separate store-scoped `MembershipEntity` records. Customer identity is not represented by either; GAP-039 remains the customer-domain gap.
2. V9 persists `tbl_users` and direct `tbl_store_memberships`, but no tenant-membership or store-assignment relation. OAD-001's recommended explicit tenant membership + store assignment model is not implemented and remains OPEN.
3. The current store-role enum contains six values. HTTP route matchers use those role names, but the proposed role/permission vocabulary explicitly withholds approval of any final role-to-permission grants.
4. The legacy security chain enforces many route-level role checks, but the inspected service methods do not use a centralized permission evaluator or consistently re-authorize actor/target scope. This is not proof every service is callable externally; it is a target-boundary and direct-invocation gap.
5. Platform membership/permission entities, repositories, DDL, and immutable platform audit persistence exist. The inspected complete production tree contains no platform authentication controller/service/filter or permission evaluation path consuming them. Platform access is therefore not established as operationally enforced.
6. Login lockout, store selection, short-lived access JWTs, persisted sessions, hashed refresh tokens, rotation/reuse detection, and membership revalidation exist. MFA is absent from the inspected production source tree; PIN verification is a separate legacy supervisor-override helper and is not MFA.
7. Several security controls have positive tests, but the suite does not establish complete service-boundary authorization, platform isolation, role-governance delegation, MFA, PIN lockout, cross-tenant membership semantics, or concurrent token/role-change behavior.

## 3. Identity and membership model

### 3.1 Global POS login identity

**Verified present**
- `UserEntity` maps `tbl_users`; `email` and `external_id` are unique. Email is trimmed/lowercased on persistence. Password hash, email verification timestamp, password-change timestamp, login timestamp, failed-login count, lock deadline, and soft-delete marker are persisted.
- `AppUserDetailService` authenticates by normalized email and password, checks account status and lock deadline, and deliberately supplies no authorities at the global-login stage.
- `AuthController.login` authenticates credentials, resets failed-login state on success, and returns active store options derived from memberships.
- `UserEntity` is an internal login/account identity, not a customer profile. Customer identity remains a separate missing domain (GAP-039).

### 3.2 Store membership

**Verified present**
- `MembershipEntity` maps `tbl_store_memberships`, links one global user to one store, and stores one `StoreRole`, membership status, PIN hash/attempt/lock fields, and grantor user ID.
- V9 has a unique `(store_id, user_id)` constraint and a role CHECK constraint for OWNER, ADMIN, SUPERVISOR, KASIR, WAITER, and KITCHEN.
- Login store selection checks an active membership for the authenticated user and selected store. `JwtRequestFilter` reloads the active membership and current role on every authenticated request.
- `UserServiceImpl` creates a membership for the active store and soft-revokes membership on deletion while retaining the global identity.

**Verified absent / decision blocked**
- V9 has no `tbl_tenant_memberships` or `tbl_store_assignments`. The implemented legacy relation is direct user-to-store membership.
- `TenantEntity` and `StoreEntity` exist, but the inspected login and membership model does not prove an explicit tenant membership relationship.
- OAD-001 recommends Option B for owner review (multi-store tenant, multi-tenant identity membership, explicit store assignment), but remains OPEN. OAD-004's assignment-scope recommendation also remains OPEN. Do not infer that the current direct store membership resolves either decision.

## 4. Role and permission enforcement

### 4.1 Store role vocabulary

- `StoreRole` contains `ROLE_OWNER`, `ROLE_ADMIN`, `ROLE_SUPERVISOR`, `ROLE_KASIR`, `ROLE_WAITER`, and `ROLE_KITCHEN`.
- `SecurityConfig` applies route matchers for selected order, shift, admin, item, and category paths, followed by `.anyRequest().authenticated()`.
- `JwtRequestFilter` loads the membership's current role from the database and builds a single Spring authority. Role changes therefore affect newly authenticated requests without trusting a role claim embedded in the access JWT.
- `RoleAccessIntegrationTest` covers selected positive/negative examples: Kitchen can update kitchen status but cannot open shifts/read ingredients; Waiter can update fulfillment; Cashier cannot read all expenses; Supervisor can read ingredients/all expenses.

### 4.2 Service-boundary and governance limitations

- `@EnableMethodSecurity` is enabled, but the inspected business service methods (including `UserServiceImpl` role assignment and `AuthServiceImpl.verifySupervisorPin`) do not declare a centralized permission evaluator or method-level role/permission contract.
- `UserController` routes are protected through the broad `/admin/**` matcher, but `UserServiceImpl.createUser` only rejects creation of OWNER. It does not implement the proposed OAD-024 grant/change/suspend/revoke authority ceiling for ADMIN, peer ADMIN, or OWNER assignments. The endpoint can create ADMIN if the caller reaches it as an authorized ADMIN; this is a verified code-path concern, not an approved target policy.
- Role assignment, identity creation, and store membership creation are combined in the legacy `createUser` service path. No separate invitation, membership grant, store assignment, or role-assignment lifecycle service was found.
- The proposed role catalogue says role is not permission and service-layer evaluation is required. It deliberately does not approve the final role-to-permission matrix.
- Existing tests are endpoint-level examples. They do not invoke protected application services directly, prove resource ownership checks at the mutation boundary, cover every route, or test concurrent role changes and last-owner protection.

**Conclusion:** current route-level checks provide partial legacy controls, not a complete target permission model. OAD-004 and OAD-024 remain OPEN; do not implement a guessed role matrix or delegation policy.

## 5. Central Platform operator boundary

**Verified present**
- V9 defines `tbl_platform_memberships`, `tbl_platform_permissions`, `tbl_platform_membership_permissions`, and `tbl_platform_audit_logs`.
- Entities and repositories exist for platform memberships, permissions, membership-permission grants, and platform audit.
- `PlatformMembershipEntity` links to the same `UserEntity` used for POS login, stores a `PlatformRole`, and has grant/revoke metadata.
- `PlatformMembershipPermissionEntity` links a platform membership to a permission code.
- `PlatformAuditLogEntity` is Hibernate `@Immutable`; V9 DDL installs UPDATE/DELETE rejection triggers for platform audit rows.
- The inspected `PlatformRole` enum contains MANAGEMENT, CUSTOMER_SUCCESS, BILLING, and ENGINEERING.

**Verified absent from inspected production tree**
- No platform login/session issuance service, platform-specific authentication filter, platform authorization evaluator, platform membership administration service/controller, or platform permission enforcement path was found.
- The inspected platform entities/repositories have no production call sites outside their own declarations/repositories.
- The current four-value legacy `PlatformRole` enum does not match the six-role Central Platform proposal (PLATFORM_OWNER, PLATFORM_ADMIN, PLATFORM_SUPPORT, PLATFORM_BILLING_ADMIN, PLATFORM_SECURITY_ADMIN, PLATFORM_AUDITOR). This is a discovery mismatch, not authorization to replace it.
- `SessionScope` includes STORE and PLATFORM, but the inspected `AuthSessionService` only opens STORE sessions; no PLATFORM session lifecycle is established.

**Conclusion:** persistence scaffolding and append-only audit controls are not equivalent to an enforceable platform control plane. POS tenant roles must not be reused as platform operator roles. The six-role platform proposal and support-grant safeguards remain separate architecture/governance work.

## 6. Authentication, PIN, and session lifecycle

### 6.1 Password login and lockout

- Login is two-step: password authentication returns a short-lived selection token; selecting a store rechecks active membership and creates a store session.
- `AuthController` increments failed-login count after bad credentials and locks the account after five failures for 15 minutes. On success it resets the counter and lock.
- `UserEntity` includes `emailVerifiedAt` and `passwordChangedAt`, but the inspected login flow does not require verified email or use password-changed-at to invalidate prior sessions.
- Failed-login update is a read/modify/write sequence without an atomic conditional update or explicit row lock in the inspected method. Concurrent attempts and lockout bypass resistance are not established by the current tests.

### 6.2 Supervisor PIN

- `MembershipEntity` stores `pin_hash`, `pin_attempts`, and `pin_locked_until`.
- `AuthServiceImpl.verifySupervisorPin` scans active override-role memberships in the active store, skips null/locked hashes, and returns true on a matching PIN.
- The inspected method does not increment `pin_attempts`, set `pin_locked_until`, bind the successful PIN to a specific supervisor actor, or record a durable approval event. The helper logs an attempt and success/failure, but a log line is not an approval/audit contract.
- PIN verification is not MFA and must not be treated as a substitute for authenticated actor identity, role assignment, or a future OAD-025 step-up policy.

### 6.3 Access and refresh sessions

**Verified present**
- Access JWT lifetime is 15 minutes; selection token lifetime is 5 minutes. Refresh token storage uses SHA-256 hashes, with unique token hashes.
- `AuthSessionEntity` records user, STORE/PLATFORM scope enum, store, idle and absolute expiries, revoke reason, device and IP metadata.
- `JwtRequestFilter` validates token type, active user, active persisted session, session-user/store binding, and current active membership; role is loaded from database.
- `AuthSessionService.rotate` locks refresh-token lookup, detects reuse and revokes the session, checks user/membership state, and rotates the token. Logout revokes the session. Integration tests cover rotation, reuse revocation, logout, and membership revocation.
- `TenantFilter` independently extracts store scope from the signed JWT, validates the store, sets StoreContext and Hibernate tenant/soft-delete filters, and clears StoreContext in `finally`.

**Not established / gaps**
- `JwtRequestFilter` checks idle expiry but does not update `last_seen_at` in the inspected request path. The idle timeout therefore appears to advance on refresh rather than ordinary activity; intended idle semantics need confirmation and tests.
- Access requests do not appear to check session scope equals STORE explicitly; they require store claim, session store binding and active membership. PLATFORM access enforcement is not implemented in the inspected path.
- `AuthSessionService.rotate` revalidates account and membership but does not explicitly compare current password version or revoke all sessions after password change.
- `AuthSessionService.openStoreSession` and the store-selection path are present; no MFA challenge, authenticator/WebAuthn credential, recovery-code, or risk-step-up service was found.
- `TenantFilter` runs before `JwtRequestFilter` and independently parses the bearer JWT for store scope. Tests cover selected cross-store behavior but not all malformed/missing claims, filter-order failures, or every request/async context cleanup case.

## 7. V9 table-to-code mapping

| V9 table | Observed mapping | Status / concern |
|---|---|---|
| `tbl_users` | `UserEntity`, `UserRepository`, `AppUserDetailService`, `AuthController` | Global internal login identity; not customer |
| `tbl_store_memberships` | `MembershipEntity`, `MembershipRepository`, `UserServiceImpl` | Direct store membership/role; no separate tenant membership/store assignment |
| `tbl_account_tokens` | No production entity/repository/service found | Password reset, email verification, invitation token lifecycle unmapped |
| `tbl_platform_memberships` | `PlatformMembershipEntity`, repository | Persistence only; no observed platform authentication/enforcement consumer |
| `tbl_platform_permissions` | `PlatformPermissionEntity`, repository | Vocabulary storage only; no observed evaluator |
| `tbl_platform_membership_permissions` | Entity, embedded ID, repository | Grant persistence only; no observed evaluator/lifecycle service |
| `tbl_platform_audit_logs` | `PlatformAuditLogEntity`, repository | Append-only persistence controls exist; producer and authenticated platform actor path not established |
| `tbl_auth_sessions` | `AuthSessionEntity`, repository, `AuthSessionService` | STORE session lifecycle implemented; PLATFORM lifecycle not established |
| `tbl_auth_refresh_tokens` | `RefreshTokenEntity`, repository, `AuthSessionService` | Hashed rotation/reuse/logout path implemented |

The V9 `tbl_store_policies` table is also unmapped and remains a separate policy-ownership gap already tracked in the gap register. This audit does not assign it to an owner module.

## 8. Existing test evidence and missing verification

### Existing evidence
- `AuthSessionIntegrationTest`: login, bad password, suspended user, store selection, wrong-store membership denial, selection-token rejection at business endpoint, refresh rotation, reuse detection, logout, and revoked-membership denial.
- `RoleAccessIntegrationTest`: selected role allow/deny route examples.
- `TenantIsolationIntegrationTest`: user in two stores receives distinct store-bound sessions; soft-deleted store token rejected; unauthenticated WebSocket handshake rejected.

### Missing tests
1. Direct invocation of application services with missing/insufficient permission.
2. Full endpoint × role × HTTP-method authorization matrix, including unlisted and newly added routes.
3. Cross-tenant membership and explicit store-assignment semantics after OAD-001/004 approval.
4. ADMIN cannot grant/change/revoke peer ADMIN or OWNER through every identity/membership API; last-owner and concurrent role-change protection.
5. Platform session issuance, platform-only access, denial of POS token to platform endpoints and vice versa, and per-permission platform authorization.
6. `tbl_account_tokens` issuance, hashing, expiry, one-time consumption, revocation, enumeration resistance, and invitation binding.
7. MFA enrollment, challenge, recovery, step-up, session binding, and risk/failure behavior after OAD approval.
8. PIN wrong-attempt increments, lockout, concurrency, actor attribution, replay, and durable approval evidence.
9. Atomic login lockout under concurrent bad-password attempts.
10. Session idle extension on authenticated activity, absolute expiry, password-change invalidation, and revocation races.
11. TenantFilter/JWT filter-order, malformed claim, missing claim, invalid store, exception cleanup, and async propagation.
12. Deny behavior when membership, role, permission, platform policy, or required audit evidence cannot be loaded.

## 9. Gap register additions

- **GAP-047 — P1 Platform operator authorization:** platform role/permission persistence exists but no platform login/session, evaluator, enforcement path, administration API, or observed audit producer.
- **GAP-048 — P1 Tenant membership and explicit Store assignment:** V9/legacy uses direct store membership; no tenant membership/store assignment tables. OAD-001 and OAD-004 remain OPEN.
- **GAP-049 — P1 Service-boundary permission and role governance:** route-level role matchers and selected tests exist, but no centralized application-service permission evaluator or complete OAD-024 grant lifecycle enforcement was found.
- **GAP-050 — P1 Credential recovery and account-token lifecycle:** V9 `tbl_account_tokens` is unmapped; password reset, email verification, and invitation token flows were not found.
- **GAP-051 — P1 MFA and supervisor PIN assurance:** no MFA implementation found; PIN attempt/lock fields are not updated by the inspected verifier and approval actor/evidence is not bound.
- **GAP-052 — P1 Session lifecycle consistency:** STORE session checks and refresh rotation exist, but ordinary-request idle activity update and password-change session invalidation are not established; PLATFORM session lifecycle is absent.

These are source findings and verification gaps, not claims of a confirmed exploit or production compromise.

## 10. Decision gates and implementation boundary

- OAD-001 remains OPEN: tenant/store membership and operational assignment cardinality are not approved.
- OAD-004 remains OPEN: role assignment scope/inheritance is not approved.
- OAD-024 remains OPEN: role-grant/change/suspend/revoke delegation is not approved.
- OAD-025 remains OPEN: supervisor PIN / step-up approval policy is not approved.
- OAD-027 remains partially resolved: audit durability and failure behavior require the canonical OAD register.
- Customer identity remains separate from internal POS login and platform operator identity; GAP-039 is not closed by this audit.
- Central Platform operator access must remain separate from POS tenant authorization.
- No identity schema, role catalogue, permission matrix, endpoint, JWT, MFA, PIN, platform session, or runtime policy change is authorized by this read-only audit.

## 11. Recommended verification sequence

1. Close owner decisions OAD-001, OAD-004, OAD-024 and OAD-025 before implementing their dependent membership, assignment, delegation, or step-up policies.
2. Define distinct principal types and session audiences for POS tenant users and Central Platform operators; do not assume a shared `UserEntity` means shared authorization.
3. Specify service-boundary authorization contracts with actor, tenant, store, action, resource ownership, capability, state, approval, and audit inputs.
4. Map each endpoint and application use case to explicit permission semantics; preserve deny-by-default and fail-closed behavior.
5. Design account-token lifecycle and MFA only after credential and recovery policies are approved.
6. Add MySQL 8.4 integration tests for uniqueness, concurrent grants/revocations, token rotation, lockout, last-owner protection, and audit atomicity.
7. Update architecture, API, threat matrix, V9 traceability, and operations documentation with each approved implementation change.

## 12. Source inventory reviewed

- Entities: `UserEntity`, `MembershipEntity`, `PlatformMembershipEntity`, `PlatformMembershipPermissionEntity`, `PlatformPermissionEntity`, `AuthSessionEntity`, `RefreshTokenEntity`, `PlatformAuditLogEntity`.
- Enums: `StoreRole`, `PlatformRole`, `UserStatus`, `MembershipStatus`, `SessionScope`, `SessionRevokeReason`.
- Security/auth: `SecurityConfig`, `TenantFilter`, `JwtRequestFilter`, `JwtUtil`, `AppUserDetailService`, `AuthController`, `AuthServiceImpl`, `AuthSessionService`.
- Membership: `UserController`, `UserServiceImpl`, `MembershipRepository`, platform repositories.
- DDL: `db/v9/ziropos_v9_schema.sql`.
- Tests: `AuthSessionIntegrationTest`, `RoleAccessIntegrationTest`, `TenantIsolationIntegrationTest`.
- Governance: OAD-001, OAD-004, OAD-024 briefs and POS role/permission vocabulary proposal.

