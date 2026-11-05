# ZiroPOS — Final Backend Refactor Roadmap (v1.2-draft)

**Document ID:** ZP-ARCH-007-v1.2-draft
**Status:** HISTORICAL DRAFT — SUPERSEDED AS IMPLEMENTATION AUTHORITY
**Superseded by:** `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` — owner-approved primary implementation roadmap v1.2 (2026-11-04; ADR-0009 ACCEPTED; OAD-034 DECIDED/CLOSED).
**Preservation:** This draft is retained for historical traceability. Do not use it as the active roadmap or infer implementation authorization from it. The approved roadmap and `LEGACY_TO_NEW_ROADMAP_PRESERVATION_MATRIX.md` are authoritative for current phase sequence and requirement traceability.

---

## 0. Authority and implementation status

| Item | Status |
|---|---|
| Roadmap authority | HISTORICAL DRAFT — superseded by the owner-approved primary roadmap in `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` |
| Phase order | Historical draft content only; use the approved primary roadmap for active execution |
| Target architecture | PROPOSED |
| Implementation authorization | NOT GRANTED |
| Phase COMPLETE | Not claimed for any phase in this document |

Phase status labels used below: `BLOCKED`, `NOT STARTED`, `PARTIALLY VERIFIED`, `VERIFIED`, `UNVERIFIED`. These describe evidence, not intent. A design document being finished does not make a phase complete.

Evidence labels: `VERIFIED` (reproduced by code, schema, or test), `INFERRED` (analysis), `UNVERIFIED` (insufficient evidence), `CONTRADICTED` (evidence disagrees with a stated requirement), `DECISION REQUIRED` (owner choice).

Dependency labels: `EXPLICIT` (written in a document), `VERIFIED` (supported by a real contract, schema, or code), `INFERRED` (technical analysis), `UNRESOLVED` (cannot be determined yet).

Blocking decisions are cited by ID from `OPEN_ARCHITECTURE_DECISIONS.md`. Where a decision is OPEN, dependent work is `BLOCKED` or `LIMITED` as stated in that phase.

---

## 1. Global rules (apply to all phases)

1. No big-bang refactor. Every phase is a bounded, reviewable change with a rollback path.
2. Backend is the authority for business state, authorization, and financial truth. Frontend is not a security boundary.
3. Role ≠ Capability ≠ Permission. Store Session ≠ Employee Shift ≠ Cash Session. Business Date ≠ Calendar Date. Idle Lock ≠ Logout.
4. No hardcoded security fallback, no default tenant or store, no silent financial mutation, no automatic destructive cleanup without an approved policy.
5. Every phase that changes persistence must state its migration and rollback path, and must not change V9 constraints without an approved migration decision (ADR-0008).
6. Every phase that touches money, stock, shift, identity, or permission must produce audit evidence and tenant/store isolation evidence before exit.
7. Schema management: production uses `ddl-auto=validate` (RECOMMENDED; see OAD-032, ADR-0010 and Preservation Matrix item L-03). Current configuration is `update` and is recorded as a gap (F-02), not as an accepted state.
8. Every phase exit requires evidence stored with file, class, method, schema object, test name, or commit reference.

---

## 1A. Dependency model: exit gates and contract gates

Phase dependencies in this roadmap use two kinds of gate. Mixing them caused the cycles found in review (DOC-R03 to DOC-R05). They are now separated.

- **Exit gate (EXIT(n)):** Phase n is implemented and its acceptance criteria are satisfied with evidence. A phase that depends on EXIT(n) must wait for the implementation.
- **Contract gate (CG-x):** a design or interface contract is written, reviewed, and accepted by the owner. Implementation is not required. A phase that depends only on CG-x may be built while the provider phase is still in progress, but must not claim its own exit until the contract it consumes is stable.

A contract gate never depends on an exit gate of a phase that depends on it. Integration tests that span two phases are run as a joint gate **after both exits**, not as a dependency of either phase.

### Contract gates

| Gate | Contract | Prerequisites | Decision |
|---|---|---|---|
| CG-0 | Roadmap governance and phase order | Owner decision | OAD-034 |
| CG-9 | Catalog and price-reference contract | OAD-014 | OAD-014 |
| CG-18 | **Audit minimum contract** (see below) | Phase 0 and Phase 1 exit | OAD-027 |
| CG-11 | Pricing contract: unit-price snapshot, tax and service rate snapshot, rounding rule | CG-9, CG-18, OAD-015 | OAD-015 |
| CG-10 | Order command and lifecycle contract: transitions, line operations, `expectedVersion`, idempotency | CG-11, CG-18, OAD-010, OAD-029 | OAD-010 |
| CG-8 | Cash adjustment and cash movement contract | CG-18, OAD-009 | OAD-009 |
| CG-14 | Stock movement type and direction contract (SALE, VOID, REFUND, ADJUSTMENT, RESTOCK, TRANSFER, WASTE) | CG-9, CG-10, CG-18, OAD-013 | OAD-013 |
| CG-12 | Payment contract: method registry, allocation, retry | CG-10, CG-11, OAD-011, OAD-031 | OAD-011, OAD-031 |
| CG-13 | Correction contract: cancel, void, refund, cash adjustment, payment reversal, original reference, approval | CG-8, CG-10, CG-12, CG-14, CG-18, OAD-012 | OAD-012 |
| CG-19 | API conventions: DTO rules, error model with stable code, correlation ID, idempotency, pagination | CG-18, OAD-018, OAD-028 | OAD-028 |
| CG-23 | Realtime authorization contract (WebSocket/STOMP) | OAD-023 | OAD-023 |

### Audit minimum contract (CG-18)

This contract is written early so that phases that change money, stock, identity, or shift state are designed to be auditable. Full audit coverage and event delivery are implemented in Phase 18.

Every audited action must record:
1. Action code from a registered list, and the domain it belongs to.
2. Tenant identifier and store identifier. Both are required; a missing scope is rejected.
3. Actor user identifier. It is non-null for every authenticated action. An action without an authenticated actor is recorded as a system action with an explicit system marker, never as a blank actor.
4. Server-verified terminal identifier where applicable. A client-supplied terminal value is recorded only as an unverified field and never used for authorization.
5. Target type and target identifier.
6. Business date and wall-clock timestamp (UTC).
7. Reason, for corrections, voids, approvals, and overrides.
8. Approver identifier, where an approval is required.
9. Before and after snapshot reference, for money, stock, shift, and configuration changes.
10. Correlation identifier, shared with the request and logs.

Atomicity rule (default, pending OAD-027): the audit row is written in the same database transaction as the business change. If the audit write fails, the business change fails. Asynchronous delivery is allowed only for events that are not themselves the audit record, and only through a durable outbox.

### Dependency gates used by the phases

- **DEP-10/12:** Phase 12 depends on Phase 10. Phase 10 does not depend on Phase 12. The payment allocation rule is defined in CG-12 and consumed by Phase 12.
- **DEP-13/14:** Phase 14 depends on CG-13 (contract). Phase 13 depends on Phase 14 exit. The void and refund stock integration is a joint gate run after both exits.
- **DEP-13/18:** Phase 13 depends on CG-18 (contract). Phase 18 depends on Phase 13 exit.
- **DEP-19/15:** Phase 15 depends on CG-19. Phase 19 stabilization depends on Phase 15 exit for the KDS endpoints.

### Acyclicity statement

The graph of EXIT and CG nodes is acyclic. This is checked by the script recorded in `PHASE_DEPENDENCY_MATRIX.md` (section 2). The check is structural: it verifies the declared edges, not the truth of each edge. Each edge's truth must still be confirmed by the owner at the relevant checkpoint.

---

## Phase 0 — Architecture feasibility and documentation freeze

- **Objective:** establish an evidence-based baseline and an owner-approved architecture set before any refactor.
- **Scope:** repository inventory; classification; dependency map; transaction-boundary map; security-boundary map; owner-confirmed V9 inventory; live-parity *plan*; API and frontend contract map; preservation matrix; open-decision register; this roadmap's approval.
- **Non-scope:** any change to Java source, SQL, configuration, tests, or Git history.
- **Preconditions:** none.
- **Explicit dependencies:** none. Phase 0 governs all other phases (EXPLICIT: roadmap v1.1 Phase 0 restrictions).
- **Inferred dependencies:** none.
- **Legacy components affected:** none modified. All components are inventoried.
- **Deliverables:** documentation pack v1.2 approved; preservation matrix complete; open-decision register with owner decision per blocking item; evidence reports (audit reports) referenced by file and line.
- **Database impact:** none. Live parity is planned here and verified in Phase 21 (OAD-017).
- **API impact:** none. Contract map is documented.
- **Security / tenant impact:** none. Boundary maps are documented.
- **Acceptance criteria:**
  - AC0-1: owner approval recorded in the decision log (status: PENDING).
  - AC0-2: every legacy requirement in the preservation matrix has a status (PRESERVED, REPLACED, DEFERRED, REMOVED WITH APPROVAL, or UNRESOLVED).
  - AC0-3: every OPEN decision that blocks Phase 1 has an owner decision or an explicit deferral.
  - AC0-4: environments that may contain deployed databases are listed by the owner (OAD-022).
  - AC0-5: frontend repository access is confirmed or its absence is recorded.
- **Required test evidence:** documentary. No automated test is required in Phase 0. Evidence is the audit report set with file and line references.
- **Exit criteria:** owner approval recorded; no unresolved blocking decision for Phase 1.
- **Stop conditions:** any blocking OAD open for the next phase; any owner instruction to change the roadmap authority without a decision-log entry.
- **Risks and rollback:** risk is a mistaken authority. Rollback is reverting to roadmap v1.1 and the historical roadmap, which are both preserved.
- **ADR / OAD references:** ADR-0006 (checkpoint governance); OAD-017; OAD-022.
- **Current status:** `BLOCKED` on AC0-1. Parts of AC0-2 and AC0-3 are done by the preservation matrix. Live parity is `UNVERIFIED`. Frontend is `UNVERIFIED` (repository not present in this workspace).

---

## Phase 1 — Domain and dependency inventory

- **Objective:** convert repository findings into a file-by-file migration plan with owner, disposition, evidence level, and migration risk.
- **Scope:** all main, test, and configuration files; all 24 V9 tables; all endpoints; all scheduled tasks; all event publishers and listeners; all transaction participants.
- **Non-scope:** no deletion, relocation, or rename based on naming alone.
- **Preconditions:** Phase 0 approved (AC0-1).
- **Explicit dependencies:** Phase 0 (EXPLICIT).
- **Inferred dependencies:** none beyond Phase 0.
- **Legacy components affected:** none modified. Inventory covers 122 main source files, 22 test source files, and configuration files.
- **Deliverables:**
  - D1-1: classification table with dispositions `KEEP`, `REFACTOR`, `RELOCATE`, `REDESIGN`, `REBUILD`, `DEPRECATE`, `REMOVE`, `MISSING`, `UNVERIFIED`.
  - D1-2: table ownership map (24 V9 tables; entity mapping status; consumer list).
  - D1-3: dependency edge list extracted from source.
  - D1-4: dead-code candidate list with evidence (example: `StoreContext.getStoreIdIfPresent` has no caller; `AuthServiceImpl.verifySupervisorPin` has no caller).
- **Database impact:** none. Ownership map only.
- **API impact:** none. Endpoint consumer list is produced; frontend consumers are `UNVERIFIED` until frontend access exists.
- **Security / tenant impact:** none directly. Inventory records which components read or write tenant scope.
- **Acceptance criteria:**
  - AC1-1: every in-scope file has an owner, a disposition, an evidence level, and a migration risk.
  - AC1-2: every V9 table has an owning domain and an entity-mapping status. Known unmapped tables: `tbl_order_counters`, `tbl_store_policies`, `tbl_approvals`, `tbl_account_tokens` (VERIFIED).
  - AC1-3: dependency edges are reproducible by a documented command.
  - AC1-4: dead-code candidates are listed; none is deleted in Phase 1.
- **Required test evidence:** reproducible static-analysis output. No automated test is required in Phase 1.
- **Exit criteria:** AC1-1 through AC1-4 satisfied.
- **Stop conditions:** a component cannot be classified because its owner domain is an OPEN decision.
- **Risks and rollback:** misclassification leads to a wrong refactor. Rollback is not applicable; no code changes.
- **ADR / OAD references:** ADR-0002 (shared core boundary); ADR-0007 (target package hierarchy, PROPOSED).
- **Current status:** `PARTIALLY VERIFIED`. Domain-level inventory exists. Per-file disposition does not.

---

## Phase 2 — Tenant and store foundation

- **Objective:** establish fail-closed tenant and store isolation at the application boundary and at the database relationship boundary.
- **Scope:** tenant identity; store identity; membership scope; request context resolution; query scope; repository write scope; background job scope; cross-tenant relationship integrity.
- **Non-scope:** business rules of any vertical.
- **Preconditions:** Phase 1 exit (AC1-2 at minimum for tenant tables).
- **Explicit dependencies:** Phase 1 (EXPLICIT: roadmap v1.1 Phase 2 "required verification"); OAD-001 (EXPLICIT: blocks tenant/store foundation).
- **Inferred dependencies:** Phase 3 depends on this phase for membership scope (INFERRED).
- **Legacy components affected:** `TenantFilter`, `JwtRequestFilter`, `StoreContext`, repositories, `ShiftCleanupTask`, V9 composite FKs, `tbl_account_tokens` and `tbl_auth_sessions` (nullable store scope).
- **Deliverables:**
  - D2-1: cross-store policy document (depends on OAD-001).
  - D2-2: tests for each acceptance criterion below.
  - D2-3: database policy for nullable-scope tables (`tbl_account_tokens` has no scope CHECK, VERIFIED; `tbl_auth_sessions` has one, VERIFIED).
- **Database impact:** possible CHECK constraint for `tbl_account_tokens` scope. Requires migration decision (ADR-0008).
- **API impact:** none intended. Error responses for invalid context must follow the error contract (Phase 19).
- **Security / tenant impact:** this phase is the tenant-isolation gate for all later phases.
- **Acceptance criteria:**
  - AC2-1: at least two tenants and at least two stores per tenant exist in test data. `VERIFIED` (AbstractDatabaseIntegrationTest seeds two tenants).
  - AC2-2: cross-tenant read and write are rejected. `PARTIALLY VERIFIED` (store-level tests; no explicit tenant-level assertion).
  - AC2-3: cross-store read and write follow the approved policy. `UNRESOLVED` (OAD-001).
  - AC2-4: missing or invalid store context is rejected. `PARTIALLY VERIFIED` (soft-deleted store token rejected; no test for a token without store claim).
  - AC2-5: background job runs with explicit scope. `UNVERIFIED` (no test for `ShiftCleanupTask`).
  - AC2-6: database relationship integrity tests: composite FK rejects cross-store references; nullable-scope policy is enforced. `UNVERIFIED` (no direct DB-constraint tests).
  - AC2-7: no implicit default store or tenant. `INFERRED` (code: `StoreContext` throws when unset; no explicit test).
  - AC2-8: cross-store tests exist for audit logs, settings, users, and tokens. `UNVERIFIED`.
- **Required test evidence:** integration tests against MySQL 8.4 (Testcontainers). Negative tests and cross-tenant tests are mandatory.
- **Exit criteria:** AC2-1 through AC2-8 satisfied; OAD-001 decided.
- **Stop conditions:** OAD-001 remains OPEN; any code path that resolves a store from client input without a server-side check.
- **Risks and rollback:** a missed scope check causes data leakage. Rollback is a revert of the isolating change; the phase must not introduce schema changes without migration approval.
- **ADR / OAD references:** ADR-0002; ADR-0004; OAD-001.
- **Current status:** `PARTIALLY VERIFIED`. AC2-1 is verified. AC2-2 and AC2-4 are partly verified. AC2-3 is blocked. AC2-5, AC2-6, and AC2-8 are unverified.

---

## Phase 3 — Identity and account lifecycle

- **Objective:** separate identity, credential, and session. No creator may receive or set a permanent credential for another user.
- **Scope:** account creation and invitation; activation; password setup and reset; PIN setup and reset; access token; refresh session and rotation; revocation; logout; inactive and suspended accounts; membership reactivation; recovery-action audit.
- **Non-scope:** role assignment policy (Phase 4), capability (Phase 4), terminal session (Phase 7).
- **Preconditions:** Phase 2 exit.
- **Explicit dependencies:** Phase 2 (INFERRED from ordering); V9 constraint 3 in roadmap v1.1: preserve global `tbl_users` and `tbl_store_memberships` unless a separate identity migration is approved (EXPLICIT); OAD-004 (EXPLICIT: role assignment scope, blocks authorization).
- **Inferred dependencies:** CG-18 for recovery-action audit (INFERRED).
- **Legacy components affected:** `UserServiceImpl.createUser` (accepts password from request; stores it); `UserServiceImpl.generatePin` (PIN is generated and not delivered); `AuthServiceImpl.verifySupervisorPin` (no caller, no lockout); `AuthController` (user-level lockout exists); `AuthSessionService` (not fully read in audit); `tbl_account_tokens` (table exists, no entity, no code path).
- **Deliverables:**
  - D3-1: invitation and activation flow using purpose-bound, expiring, single-use tokens stored as hashes (`tbl_account_tokens.token_hash` is UNIQUE, VERIFIED).
  - D3-2: password setup and reset flow.
  - D3-3: PIN lifecycle policy (OAD-025, PROPOSED).
  - D3-4: membership reactivation policy for a previously revoked member (F-29).
  - D3-5: audit for recovery actions.
- **Database impact:** no table change required for hash-based tokens (table exists). Membership reactivation may require a unique-key decision (`uk_store_memberships_store_user` does not include `deleted_at`, VERIFIED). Requires migration decision.
- **API impact:** new endpoints for invitation, activation, and reset. Contract per Phase 19.
- **Security / tenant impact:** credentials are sensitive; recovery is a high-risk path.
- **Acceptance criteria:**
  - AC3-1: the creator of an account never receives or sets its permanent password. `CONTRADICTED` (current `createUser` accepts a password from the creator, F-30).
  - AC3-2: activation succeeds with a valid token. `UNVERIFIED` (no activation flow exists).
  - AC3-3: invalid, expired, and reused tokens are rejected. `UNVERIFIED`.
  - AC3-4: revoked session and inactive user are rejected. `VERIFIED` (`revokedMembershipBlocksAccessAndRefresh`, `suspendedUserCannotLogin`).
  - AC3-5: refresh rotation and reuse detection. `VERIFIED` (`refreshRotatesTokensAndNewAccessTokenWorks`, `reusingRotatedRefreshTokenRevokesWholeSession`).
  - AC3-6: PIN is a separate credential type with lockout and reset. `UNVERIFIED` (lockout fields exist but are not written; F-31).
  - AC3-7: recovery actions are audited with actor and scope. `UNVERIFIED` (no audit call in `UserServiceImpl`, `AuthServiceImpl`, or `AuthSessionService`, F-41).
  - AC3-8: re-creating a previously revoked membership does not produce a database unique-key error. `UNVERIFIED` (runtime not shown; basis is an INFERRED reading of the schema; F-29).
- **Required test evidence:** HTTP and integration tests for AC3-2, AC3-3, AC3-6, AC3-7, AC3-8.
- **Exit criteria:** AC3-1 through AC3-8 satisfied; OAD-025 decided; OAD-004 decided.
- **Stop conditions:** OAD-004 or OAD-025 OPEN for the scope being implemented; any path that returns a permanent credential to a creator.
- **Risks and rollback:** account takeover through recovery flow. Rollback is disabling the new flow; existing sessions are unaffected.
- **ADR / OAD references:** ADR-0003; ADR-0004; OAD-004; OAD-025 (proposed).
- **Current status:** `PARTIALLY VERIFIED`. AC3-4 and AC3-5 are verified. AC3-1 is contradicted. AC3-2, AC3-3, AC3-6, AC3-7, and AC3-8 are unverified.

---

## Phase 4 — Authorization and capability foundation

- **Objective:** implement distinct role, permission, capability, and scoped assignment; enforce on the backend.
- **Scope:** role definitions; permission definitions; scoped user assignments; tenant and store enabled capabilities; effective-access evaluation; capability dependencies; unavailable-feature behavior; least-privilege administration.
- **Non-scope:** business-type templates (Phase 5); plan entitlements (OAD-003 and OAD-020).
- **Preconditions:** Phase 3 exit.
- **Explicit dependencies:** OAD-002 (business type scope, blocks business profile and capability design); OAD-003 (plan and capability scope, blocks capability persistence); OAD-004 (role assignment scope, blocks authorization implementation); OAD-024 (proposed: administrative least privilege).
- **Inferred dependencies:** Phase 3 (INFERRED: roles are read from membership, VERIFIED in `JwtRequestFilter`).
- **Legacy components affected:** `SecurityConfig` URL rules; `@PreAuthorize` annotations on controllers; `UserServiceImpl.normalizeAssignableRole`; string role checks in services (for example `getDashboardSummaryFiltered` checks `role.contains("USER")`, VERIFIED).
- **Deliverables:**
  - D4-1: permission catalog.
  - D4-2: capability catalog with dependency rules.
  - D4-3: effective-access evaluator applying the formula `Authenticated AND Valid Scope AND Capability Enabled AND Permission Granted AND Business Policy Allows`.
  - D4-4: least-privilege rule for administrative role assignment (OAD-024).
- **Database impact:** capability and permission persistence. Requires migration decision (ADR-0008); no current capability table exists (VERIFIED).
- **API impact:** effective-permission endpoint for frontend (contract per Phase 19).
- **Security / tenant impact:** central authorization path.
- **Acceptance criteria:**
  - AC4-1: a valid role without the required capability is denied. `UNVERIFIED` (no capability model).
  - AC4-2: a capability without the required permission is denied. `UNVERIFIED`.
  - AC4-3: client-supplied role or claim manipulation cannot grant access. `PARTIALLY VERIFIED` (role is read from membership in `JwtRequestFilter`, VERIFIED; no test for claim tampering).
  - AC4-4: an ADMIN cannot create or elevate another ADMIN, per the decision in OAD-024. `UNVERIFIED` (current behavior allows it, F-39; decision pending).
  - AC4-5: every protected endpoint declares its authorization in one place, not in three places. `CONTRADICTED` (current rules are in `SecurityConfig`, `@PreAuthorize`, and service string checks, VERIFIED).
- **Required test evidence:** HTTP tests for AC4-1 through AC4-4, plus a negative test for every endpoint-role pair in the matrix.
- **Exit criteria:** AC4-1 through AC4-5 satisfied; OAD-002, OAD-003, OAD-004, OAD-024 decided.
- **Stop conditions:** any OAD listed above OPEN; any endpoint authorized only in the frontend.
- **Risks and rollback:** over-permissive assignment. Rollback is restoring the previous role mapping under a feature flag, which is itself a decision.
- **ADR / OAD references:** ADR-0003; ADR-0004; OAD-002; OAD-003; OAD-004; OAD-024 (proposed).
- **Current status:** `PARTIALLY VERIFIED` for roles. Capability is `NOT STARTED`. AC4-5 is contradicted.

---

## Phase 5 — Business profile and configuration foundation

- **Objective:** establish business type and scoped configuration without an untyped key-value store.
- **Scope:** business profile and type; tenant and store configuration; configuration validation; precedence and inheritance; defaults and explicit overrides; capability and configuration interaction.
- **Non-scope:** plan entitlements (OAD-020).
- **Preconditions:** Phase 4 exit (for capability interaction).
- **Explicit dependencies:** OAD-002 (EXPLICIT: business profile and capability design); OAD-026 (proposed: store policy key registry); the constraint "not a universal untyped settings store" (EXPLICIT: roadmap v1.1 Phase 5 objective).
- **Inferred dependencies:** Phase 4 (INFERRED).
- **Legacy components affected:** `tbl_settings` (typed columns, VERIFIED); `tbl_store_policies` (JSON key-value, VERIFIED, no entity); `SettingServiceImpl.getSettings` (creates a default row on read, with the hardcoded store name `ZiroShop`, VERIFIED).
- **Deliverables:**
  - D5-1: precedence rule (platform default, then tenant, then store, then explicit override) documented with examples.
  - D5-2: key registry for `tbl_store_policies`: each key has a type, schema, validator, owner, and access rule (OAD-026). Alternative: migrate keys to typed columns (requires migration decision).
  - D5-3: business profile model per OAD-002.
- **Database impact:** possible migration of `tbl_store_policies` (requires migration decision).
- **API impact:** configuration read and write endpoints; contract per Phase 19.
- **Security / tenant impact:** configuration must be scoped and not writable by lower roles.
- **Acceptance criteria:**
  - AC5-1: precedence is documented and tested. `UNVERIFIED`.
  - AC5-2: invalid values are rejected at the API boundary. `UNVERIFIED`.
  - AC5-3: store overrides do not leak to other stores. `UNVERIFIED`.
  - AC5-4: profile changes are audited. `UNVERIFIED`.
  - AC5-5: every key in `tbl_store_policies` is registered, typed, and validated, or the table is removed by an approved migration. `CONTRADICTED` at present (no registry).
  - AC5-6: no silent default creation on read. `CONTRADICTED` (`SettingServiceImpl.getSettings`, VERIFIED).
- **Required test evidence:** integration tests for AC5-1 through AC5-6, including a cross-store override test.
- **Exit criteria:** AC5-1 through AC5-6 satisfied; OAD-002 and OAD-026 decided.
- **Stop conditions:** OAD-026 OPEN and any new key written to `tbl_store_policies`.
- **Risks and rollback:** misconfiguration changes financial calculation (tax, rounding). Rollback is restoring the previous configuration snapshot, which must be recorded.
- **ADR / OAD references:** ADR-0003; ADR-0004; OAD-002; OAD-003; OAD-026 (proposed).
- **Current status:** `NOT STARTED` as a model. Partial fields exist (`business_segment` on tenant, VERIFIED; typed `tbl_settings`, VERIFIED).

---

## Phase 6 — Store operations and business date

- **Objective:** separate planned operating hours, actual store session, and business date.
- **Scope:** operating schedule; store session lifecycle; preparing, open, closing, closed states as approved; extension and early closure; business-date policy; timezone and overnight operations; stale and anomaly detection.
- **Non-scope:** employee shift and cash session (Phase 8).
- **Preconditions:** Phase 5 exit (for timezone and profile).
- **Explicit dependencies:** OAD-005 (EXPLICIT: store session ownership, blocks store operations); OAD-006 (EXPLICIT: business date policy, blocks business date implementation); constitution §10 (EXPLICIT).
- **Inferred dependencies:** Phase 5 (INFERRED).
- **Legacy components affected:** `ShiftServiceImpl.openShift` uses `LocalDate.now()` for `businessDate` (VERIFIED); `OrderServiceImpl` uses a hardcoded `Asia/Jakarta` zone for daily ranges (VERIFIED); `ShiftCleanupTask` uses a 12-hour stale threshold (VERIFIED; detect-only; threshold has no approved policy).
- **Deliverables:**
  - D6-1: store session state model.
  - D6-2: business-date derivation rule from store timezone and cut-off policy (OAD-006).
  - D6-3: stale-detection rule that marks and notifies, and never mutates financial state (constitution §11).
- **Database impact:** store session table and timezone field. Requires migration decision.
- **API impact:** store session open and close commands; contract per Phase 19.
- **Security / tenant impact:** business date is tenant-scoped.
- **Acceptance criteria:**
  - AC6-1: store session lifecycle states are as approved. `UNVERIFIED` (no store session).
  - AC6-2: business date is derived from the store policy, not from `LocalDate.now()`. `CONTRADICTED` (VERIFIED).
  - AC6-3: overnight and timezone-boundary tests pass. `UNVERIFIED`.
  - AC6-4: stale sessions are marked and never closed automatically. `PARTIALLY VERIFIED` (detect-only behavior VERIFIED; no test).
  - AC6-5: store close does not close employee or cash sessions. `UNVERIFIED`.
- **Required test evidence:** boundary tests for timezone and overnight; negative test for automatic close.
- **Exit criteria:** AC6-1 through AC6-5 satisfied; OAD-005 and OAD-006 decided.
- **Stop conditions:** OAD-006 OPEN; any use of `LocalDate.now()` for business logic.
- **Risks and rollback:** wrong business date splits or merges daily reports. Rollback is restoring the previous derivation under a recorded decision.
- **ADR / OAD references:** constitution §10; OAD-005; OAD-006.
- **Current status:** `NOT STARTED`. Two contradictions exist in code.

---

## Phase 7 — Terminal and POS session

- **Objective:** define terminal identity and POS session lifecycle, and bind protected operations to a verified terminal and user.
- **Scope:** terminal registration and identity; store binding; POS session; user binding and re-authentication; idle lock; session revocation; terminal disablement.
- **Non-scope:** employee shift policy (Phase 8).
- **Preconditions:** Phase 4 and Phase 6 exit.
- **Explicit dependencies:** OAD-007 (EXPLICIT: terminal and POS session model, blocks POS session); roadmap v1.1 rule `Idle Lock ≠ Logout` (EXPLICIT).
- **Inferred dependencies:** Phase 6 (INFERRED: store session), Phase 3 (INFERRED: PIN re-authentication, OAD-025).
- **Legacy components affected:** `OrderServiceImpl` takes `terminalId` from the request body and writes it to the audit event (VERIFIED); no terminal entity exists (VERIFIED).
- **Deliverables:**
  - D7-1: terminal entity and registration policy.
  - D7-2: POS session entity and lifecycle.
  - D7-3: server-side terminal verification for every protected command.
- **Database impact:** terminal and POS session tables. Requires migration decision.
- **API impact:** terminal authentication flow; contract per Phase 19.
- **Security / tenant impact:** terminal identity must not be client-asserted.
- **Acceptance criteria:**
  - AC7-1: terminal identity is server-verified; a client-supplied terminal identifier is ignored or rejected. `CONTRADICTED` (VERIFIED).
  - AC7-2: terminal and store mismatch is rejected. `UNVERIFIED`.
  - AC7-3: revoked session and disabled terminal are rejected. `UNVERIFIED`.
  - AC7-4: idle lock and logout are distinct; idle lock requires re-authentication. `UNVERIFIED`.
  - AC7-5: protected operations require PIN re-authentication where OAD-025 requires it. `UNVERIFIED`.
- **Required test evidence:** HTTP tests for invalid terminal, revoked session, user switch, PIN re-authentication, terminal and store mismatch.
- **Exit criteria:** AC7-1 through AC7-5 satisfied; OAD-007 and OAD-025 decided.
- **Stop conditions:** OAD-007 OPEN; any protected endpoint that accepts a terminal identifier from the request body as authoritative.
- **Risks and rollback:** impersonation of a terminal. Rollback is disabling terminal binding for a store, which must be recorded.
- **ADR / OAD references:** ADR-0004; OAD-007; OAD-025 (proposed).
- **Current status:** `NOT STARTED`. One contradiction exists.

---

## Phase 8 — Employee shift and cash session

- **Objective:** separate staff responsibility from cash-drawer accountability, with reconciliation, variance, and no silent mutation.
- **Scope:**
  - Employee shift: actual start and end; overlap policy; transfer and extension; stale and review state; actor attribution.
  - Cash session: opening float; cash in and out; expenses; expected balance; actual balance; variance; reconciliation and adjustment.
- **Non-scope:** order payment (Phase 12).
- **Preconditions:** Phase 6 and Phase 7 exit.
- **Explicit dependencies:** OAD-008 (EXPLICIT: employee shift policy, blocks employee shift); OAD-009 (EXPLICIT: cash session ownership, blocks cash session); roadmap v1.1 Phase 8 prohibited behavior (EXPLICIT: no timer-based forced closure, no automatic payment, no fake actor, no silent cash mutation).
- **Inferred dependencies:** Phase 6 and Phase 7 (INFERRED); CG-18 for audit (INFERRED).
- **Legacy components affected:**
  - `ShiftServiceImpl.openShift` closes the caller's previous OPEN shift without reconciliation, without checking active orders, and with `actualBalance` and `variance` null (VERIFIED).
  - `ShiftServiceImpl.addExpense` has no shift-ownership check; any store role allowed by URL rules can add expense to any OPEN shift in the store (VERIFIED).
  - `ShiftServiceImpl.closeShift` has no ownership check (VERIFIED). It locks the shift (VERIFIED).
  - `tbl_shifts.status` is `ENUM('OPEN','CLOSED')`; `STALE` and `REVIEW` cannot be represented (VERIFIED).
  - No cash-movement table exists in V9 (VERIFIED). `db/schema.sql` has one, but it is archive and is not a design source (G3).
  - Shift service writes no audit records (VERIFIED: no audit call in `ShiftServiceImpl`).
  - Keep: `UNIQUE (store_id, open_user_id)` on `tbl_shifts` (VERIFIED): one OPEN shift per member per store.
- **Deliverables:**
  - D8-1: shift state model including `STALE` and `REVIEW` (requires migration decision).
  - D8-2: cash movement model: opening, sale, expense, cash in, cash out, drop, refund, closing (requires migration decision).
  - D8-3: explicit conflict response when opening while an OPEN shift exists, replacing silent close.
  - D8-4: close and expense authorization per OAD-008 and OAD-009.
- **Database impact:** shift status enum change; cash movement table; migration with preserved history (requires migration decision).
- **API impact:** open and close return explicit conflict errors; cash movement endpoints; contract per Phase 19.
- **Security / tenant impact:** actor attribution is required; cross-store isolation already tested (VERIFIED: `openingShiftInStoreBDoesNotCloseShiftInStoreA`).
- **Acceptance criteria:**
  - AC8-1: opening while another OPEN shift exists returns an explicit conflict and changes nothing. `CONTRADICTED` (VERIFIED).
  - AC8-2: close and expense are restricted to the authorized actor per OAD-008. `CONTRADICTED` at present (VERIFIED for expense and close).
  - AC8-3: expected, actual, and variance are computed and asserted. `PARTIALLY VERIFIED` (computed in `closeShift`; `ShiftResponseIntegrationTest` asserts only status OK).
  - AC8-4: stale sessions move to review and are never closed automatically. `UNVERIFIED`.
  - AC8-5: cash movements are represented; no silent cash mutation. `UNVERIFIED` (no movement model).
  - AC8-6: open, close, and expense are audited with actor and scope. `CONTRADICTED` (VERIFIED: no audit in shift service).
  - AC8-7: historical transactions are not modified by any shift operation. `CONTRADICTED` (VERIFIED: silent close of the previous shift).
- **Required test evidence:** integration tests for AC8-1 through AC8-7, including a negative test that opening a second shift does not change the first shift's totals.
- **Exit criteria:** AC8-1 through AC8-7 satisfied; OAD-008 and OAD-009 decided; migration approved.
- **Stop conditions:** OAD-008 or OAD-009 OPEN; any shift operation that changes a CLOSED shift.
- **Risks and rollback:** wrong variance; lost cash history. Rollback requires preserved migration history; rollback of status enum is forbidden without a data-preserving migration.
- **ADR / OAD references:** constitution §7, §11; OAD-008; OAD-009.
- **Current status:** `PARTIALLY VERIFIED`. Several acceptance criteria are contradicted by current behavior, which is recorded as a gap, not as an accepted state.

---

## Phase 9 — Shared catalog foundation

- **Objective:** establish only catalog concepts shared across verticals.
- **Scope:** items and products; categories; units; identifiers where shared; availability and store assortment; price reference contracts.
- **Non-scope:** vertical-specific attributes; recipe and BOM (Phase 15).
- **Preconditions:** Phase 2 exit.
- **Explicit dependencies:** OAD-014 (EXPLICIT: catalog and product model, blocks catalog foundation); Phase 10 overlap on price reference (EXPLICIT: roadmap v1.1 Phase 9 and Phase 10 scope).
- **Inferred dependencies:** Phase 2 (INFERRED).
- **Legacy components affected:** `tbl_items`, `tbl_category`; item and category services (store-scoped, VERIFIED); `CatalogWriteIntegrationTest` (6 tests, VERIFIED).
- **Deliverables:** catalog ownership document; store-scope rule; variant behavior decision; extension-point list for verticals.
- **Database impact:** none expected. Confirm barcode and SKU uniqueness scope per store (`tbl_items`; verify before stating).
- **API impact:** catalog read and write endpoints; contract per Phase 19.
- **Security / tenant impact:** item and category writes must be store-scoped (VERIFIED by tests).
- **Acceptance criteria:**
  - AC9-1: ownership, store scope, variant behavior, and extension points are documented. `UNVERIFIED` (documentation not present in v1.1).
  - AC9-2: no business-specific attribute is forced into the shared entity without evidence. `UNVERIFIED`.
  - AC9-3: soft-deleted items are excluded from reads and cannot be written. `PARTIALLY VERIFIED` (`softDeletedItemIsNotListed`).
  - AC9-4: cross-store item and category writes are rejected. `VERIFIED` (`ownerCannotDeleteItemOfAnotherStore`, `itemCannotBeCreatedInAnotherStoresCategory`).
- **Required test evidence:** integration and HTTP tests; cross-store negative tests.
- **Exit criteria:** AC9-1 through AC9-4 satisfied; OAD-014 decided.
- **Stop conditions:** OAD-014 OPEN for the vertical being implemented.
- **Risks and rollback:** a universal entity becomes a dumping ground. Rollback is not applicable without a schema change.
- **ADR / OAD references:** ADR-0002; OAD-014; constitution §8.
- **Current status:** `PARTIALLY VERIFIED`.

---

## Phase 10 — Order core

- **Objective:** establish a shared order lifecycle without combining payment, kitchen, and fulfillment state.
- **Scope:** order aggregate and identity; order lines; create, update, cancel, and void command semantics; order status transitions; snapshots and source references; idempotency; concurrency behavior; tenant and store scope; separated lifecycle dimensions.
- **Non-scope:** payment records (Phase 12); refund (Phase 13); kitchen queue (Phase 15).
- **Preconditions:** Phase 8 exit; Phase 9 exit; Contract CG-11 (pricing) accepted; contract CG-18 (audit minimum) accepted; Phase 9 exit.
- **Explicit dependencies:** OAD-010 (EXPLICIT: order lifecycle, blocks order core); Phase 9 price reference (EXPLICIT overlap). Phase 12 consumes the order contract; it is not a prerequisite of Phase 10 (see dependency gates, DEP-10/12).
- **Inferred dependencies:**
  - Phase 8 (VERIFIED: `tbl_orders.shift_id` is NOT NULL with a composite FK to `tbl_shifts`).
  - Phase 11 (INFERRED: totals and snapshots depend on the pricing contract; `updateOrder` reprices existing lines with `PricingEngine`, VERIFIED).
  - Phase 4 (VERIFIED: `@PreAuthorize` on order endpoints).
  - CG-18 (INFERRED: order transitions must emit audit; the full Phase 18 is not required for Phase 10 exit).
- **Legacy components affected:** `OrderServiceImpl` (create, update, pay, void, kitchen status, fulfillment status); `OrderEntity` (`order_status` mixes "open" and "unpaid", VERIFIED); `OrderController`; `OrderRequest`; `OrderEventListener`.
- **Known defects (VERIFIED from code, not yet proven at runtime):**
  - Paying a VOID order is not rejected (F-07).
  - `updateOrder` leaves omitted lines in place, excludes them from the total, and does not restore their stock (F-09).
  - `updateOrder` has no client version and no order lock (F-10).
  - Fulfillment status is supplied by the client (DOC-21).
  - Idempotency is check-then-act (F-14).
  - Order number is `count + 1` (F-15).
  - Request bodies are not validated (F-12).
  - `updateOrder` has no ownership check (VERIFIED).
- **Deliverables:**
  - D10-1: lifecycle table with allowed transitions for order, payment, fulfillment, kitchen.
  - D10-2: command contract: create, add line, set quantity, void line, void order, cancel order, with `expectedVersion` for mutating commands.
  - D10-3: idempotency contract: scope, retention, same-key same-payload replay, same-key different-payload conflict (409).
  - D10-4: order number generator using a locked counter (`tbl_order_counters`, which exists in V9 but is unused, VERIFIED).
- **Database impact:** version columns where missing; use of `tbl_order_counters`; no change to V9 constraints without migration decision.
- **API impact:** explicit line operations replace ambiguous full-cart replacement (doc 06 §6). Contract per Phase 19.
- **Security / tenant impact:** every command resolves store scope from the authenticated context and checks order ownership by store.
- **Acceptance criteria:**
  - AC10-1: every valid transition succeeds and every invalid transition returns a conflict. `UNVERIFIED` (no transition tests).
  - AC10-2: duplicate checkout with the same key returns the original order; same key with different payload returns 409. `UNVERIFIED`.
  - AC10-3: a concurrent update with a stale `expectedVersion` returns 409 and changes nothing. `UNVERIFIED`.
  - AC10-4: line operations ADD_LINE, SET_QUANTITY, VOID_LINE work and update totals and stock once. `PARTIALLY VERIFIED` (quantity change tested in `updateOrderAdjustsStockByQuantityDelta`; no explicit line-operation contract).
  - AC10-5: omitted items are never silently removed or retained. `CONTRADICTED` (F-09).
  - AC10-6: paying a VOID order is rejected. `CONTRADICTED` (F-07).
  - AC10-7: tenant and store scope on every command. `PARTIALLY VERIFIED` (`ownerOfAnotherStoreCannotVoidOrder`, `checkoutRejectsItemFromAnotherStore`).
  - AC10-8: order, payment, fulfillment, and kitchen dimensions are stored separately. `CONTRADICTED` (ACTIVE and COMPLETED are used for both production and payment, VERIFIED).
  - AC10-9: a client cannot set fulfillment to a state the server has not derived. `CONTRADICTED` (DOC-21).
- **Required test evidence:** integration tests for AC10-1 through AC10-9; concurrency tests for AC10-3 with two threads; negative and cross-store tests.
- **Exit criteria:** AC10-1 through AC10-9 satisfied; OAD-010 decided; pricing contract (Phase 11) and audit contract (Phase 18) accepted for the fields they own.
- **Stop conditions:** OAD-010 OPEN; any transition implemented without a table entry; the Phase 11 or Phase 18 contract not accepted.
- **Risks and rollback:** a wrong state machine loses money or stock. Rollback requires a versioned release with the previous behavior behind a flag, plus a reconciliation check on existing orders.
- **ADR / OAD references:** ADR-0005 (lifecycle separation); ADR-0004; OAD-010; OAD-013 (stock timing, downstream).
- **Current status:** `PARTIALLY VERIFIED`. Tenant and store scope is partly verified. Several acceptance criteria are contradicted by current code. No criterion is complete.

---

## Phase 11 — Pricing and commercial rules

- **Objective:** make backend pricing authoritative and reproducible, with a documented rounding and tax policy.
- **Scope:** unit price snapshot; subtotal; discount; tax; service charge; rounding; grand total; price changes over time; discount approval policy.
- **Non-scope:** payment allocation (Phase 12).
- **Preconditions:** Phase 9 exit (price reference); Phase 5 exit (configuration source).
- **Explicit dependencies:** OAD-015 (EXPLICIT: pricing and tax jurisdiction, blocks pricing implementation); Phase 9 price reference (EXPLICIT).
- **Inferred dependencies:** Phase 5 (INFERRED: tax and rounding configuration); Phase 3, Phase 4, and Phase 18 for discount approval (INFERRED: approval requires permission and audit).
- **Legacy components affected:** `PricingEngine` reads `tbl_settings` on every calculation (VERIFIED); rounding to Rp500 applies to all payment methods (VERIFIED); tax is computed on subtotal plus service (VERIFIED); `discountAmount` is always zero (VERIFIED); no tax or rate snapshot is stored on the order (VERIFIED: no column in `tbl_orders`).
- **Deliverables:**
  - D11-1: pricing specification with decimal precision, rounding rule, tax base, and service base, as decided in OAD-015.
  - D11-2: snapshot model: unit price, tax rate, service rate, rounding rule stored per order.
  - D11-3: discount approval policy.
- **Database impact:** snapshot columns on `tbl_orders` or a dedicated snapshot table; requires migration decision.
- **API impact:** price and total in responses are server-computed; contract per Phase 19.
- **Security / tenant impact:** settings are tenant and store scoped.
- **Acceptance criteria:**
  - AC11-1: a line's unit price is immutable after creation, except by an approved and audited command. `CONTRADICTED` (VERIFIED: `updateOrder` reprices existing lines at the current master price).
  - AC11-2: rounding is documented and tested at boundary values. `UNVERIFIED` (no pricing tests).
  - AC11-3: tax rate and service rate are stored per order. `CONTRADICTED` (VERIFIED: not stored).
  - AC11-4: mixed adjustments (discount, tax, service, rounding) produce the documented grand total. `UNVERIFIED`.
  - AC11-5: discount requires approval per policy and is audited. `UNVERIFIED` (discount is always zero).
  - AC11-6: a settings change does not alter an existing order's total. `CONTRADICTED` (VERIFIED: `updateOrder` recomputes with current settings).
- **Required test evidence:** unit tests for the pricing engine (boundary and mixed cases); integration tests for AC11-1, AC11-3, AC11-6.
- **Exit criteria:** AC11-1 through AC11-6 satisfied; OAD-015 decided.
- **Stop conditions:** OAD-015 OPEN; any pricing change that affects a closed order.
- **Risks and rollback:** wrong totals on reports and tax filings. Rollback requires a reconciliation of affected orders and is a decision, not a code revert.
- **ADR / OAD references:** constitution §7, §8; OAD-015.
- **Current status:** `UNVERIFIED` (no pricing tests). Several acceptance criteria are contradicted by current behavior.

---

## Phase 12 — Payment foundation

- **Objective:** separate payment records and lifecycle from order lifecycle.
- **Scope:** payment-method registry per store; payment attempts and records; partial and split payment; allocation to order balance; retry and idempotency; failure and cancellation; gateway reference and settlement status where applicable.
- **Non-scope:** refund and reversal (Phase 13).
- **Preconditions:** Phase 10 exit; Phase 11 exit; decision OAD-031 (payment_method baseline) recorded.
- **Explicit dependencies:** Phase 10 (EXPLICIT: allocation to order balance); OAD-011 (EXPLICIT: payment timing, blocks payment and F&B workflow).
- **Inferred dependencies:** Phase 11 (INFERRED: balance is grand total); Phase 8 (UNRESOLVED: whether cash movements are created by payment or by a separate cash command).
- **Legacy components affected:** `tbl_orders.payment_method` (VARCHAR(32), added by commit `29fb375`, VERIFIED); `PaymentMethod` enum (values CASH, QRIS, CARD, TRANSFER, EWALLET; not used by the order flow, VERIFIED); `updateShiftRevenue` treats any non-"CASH" string as non-cash (VERIFIED); no payment table exists in V9 (VERIFIED).
- **Deliverables:**
  - D12-1: payment-method registry per store with validation.
  - D12-2: payment table design (not in V9; requires migration decision).
  - D12-3: allocation rule: payments reduce the order balance; overpayment rule.
  - D12-4: retry and idempotency contract.
- **Database impact:** new payment tables; migration from `tbl_orders.payment_method` with preserved history (requires decision OAD-031).
- **API impact:** payment command endpoints; contract per Phase 19.
- **Security / tenant impact:** payment records are store-scoped; gateway credentials are not stored in the repository.
- **Acceptance criteria:**
  - AC12-1: an unregistered payment method is rejected. `CONTRADICTED` (VERIFIED: any string accepted).
  - AC12-2: partial and split payments allocate correctly; remaining balance is correct. `UNVERIFIED`.
  - AC12-3: duplicate and retried payments are idempotent. `UNVERIFIED`.
  - AC12-4: a failed payment does not change the balance. `UNVERIFIED`.
  - AC12-5: concurrent payments on one order produce a correct balance. `UNVERIFIED`.
  - AC12-6: a payment never changes the order lifecycle except through the approved transition. `UNVERIFIED`.
- **Required test evidence:** integration tests for AC12-1 through AC12-6, including concurrency.
- **Exit criteria:** AC12-1 through AC12-6 satisfied; OAD-011 and OAD-031 decided.
- **Stop conditions:** OAD-031 unresolved; any payment write that bypasses the allocation rule.
- **Risks and rollback:** wrong balance or double-counted payment. Rollback is forbidden without a reconciliation tool for payments created during the rollout window.
- **ADR / OAD references:** ADR-0005; ADR-0008; OAD-011.
- **Current status:** `NOT STARTED` as a model. Field-level fact: `payment_method` exists (VERIFIED). Existence of the field is not evidence that the payment design is final.

---

## Phase 13 — Refund, void, and financial corrections

- **Objective:** represent every reversal and correction explicitly, with original reference, actor, reason, and approval.
- **Scope:** order cancellation; void; refund (full and partial); expense; cash adjustment; payment reversal; actor and reason; approval policy; original-transaction reference; cash and payment method semantics; inventory consequences; audit and reconciliation.
- **Non-scope:** new payment methods (Phase 12).
- **Preconditions:** Phase 8, Phase 10, Phase 12 exit; Phase 14 exit (implementation of movement types, see DEP-13/14); CG-13 and CG-18 accepted. Phase 18 full exit is NOT a precondition.
- **Explicit dependencies:** Phase 12 (EXPLICIT: payment reversal); Phase 8 (EXPLICIT: cash adjustment); Phase 14 exit (EXPLICIT: inventory consequences); Phase 10 (EXPLICIT: cancel and void command semantics); CG-18 (EXPLICIT: audit minimum contract, not Phase 18 exit); OAD-012 (EXPLICIT: refund and void semantics, blocks refund and void).
- **Inferred dependencies:** Phase 13 void after shift close depends on Phase 8 adjustment model (INFERRED).
- **Legacy components affected:** `OrderServiceImpl.voidOrder` (VERIFIED: restores stock and reverses cash by stored method; does not check shift status; permitted to OWNER and ADMIN only through `OrderController`); no refund code exists (VERIFIED).
- **Deliverables:**
  - D13-1: correction-type table: cancel, void, refund, expense, cash adjustment, payment reversal, each with allowed states, actor, approval, and effect.
  - D13-2: rule for void after shift close: recorded as an adjustment in the current shift, not as an edit of the closed shift (OAD-012).
  - D13-3: refund command with original reference and maximum refundable amount.
- **Database impact:** refund and adjustment tables; requires migration decision.
- **API impact:** refund, void, and adjustment commands; contract per Phase 19.
- **Security / tenant impact:** approval requires an authorized approver; the approver is recorded.
- **Acceptance criteria:**
  - AC13-1: each correction type is distinct in data and in API. `CONTRADICTED` (void only; no refund; cancel is not a separate operation).
  - AC13-2: every correction references its original transaction. `UNVERIFIED`.
  - AC13-3: partial refund cannot exceed the refundable amount. `UNVERIFIED`.
  - AC13-4: void after shift close creates an adjustment in the current shift and does not change the closed shift. `CONTRADICTED` at present (VERIFIED: void subtracts from the order's shift without a status check).
  - AC13-5: every correction records actor, reason, and approver. `PARTIALLY VERIFIED` (void records reason and voidBy, VERIFIED; no approver).
  - AC13-6: inventory effect of each correction follows the rule in OAD-013. `UNVERIFIED`.
- **Required test evidence:** integration tests for AC13-1 through AC13-6, including void after shift close.
- **Exit criteria:** AC13-1 through AC13-6 satisfied; OAD-012 decided.
- **Stop conditions:** OAD-012 OPEN; any correction that edits a historical transaction.
- **Risks and rollback:** double refund; cash mismatch. Rollback requires reconciliation; reverse entries are used instead of deletes.
- **ADR / OAD references:** constitution §7; OAD-012; OAD-013.
- **Current status:** `PARTIALLY VERIFIED` (void only). Refund is `NOT STARTED`.

---

## Phase 14 — Inventory and stock ledger

- **Objective:** create a traceable inventory foundation with explicit consumption policies.
- **Scope:** stock ledger; balances; reservation; adjustment; transfer; restock and receiving contracts; waste and spoilage; sale, void, and refund relationship; concurrency; negative-stock policy.
- **Non-scope:** vertical-specific consumption triggers (Phase 15).
- **Preconditions:** Phase 9 exit; Phase 10 exit (for consumption source); CG-13 accepted (contract only; Phase 13 implementation is not required).
- **Explicit dependencies:** Phase 9 (EXPLICIT); Phase 10 exit and CG-13 (EXPLICIT: sale, void, refund movement types; contract only); OAD-013 (EXPLICIT: inventory consumption timing, blocks inventory and F&B); OAD-016 (EXPLICIT: procurement ownership, blocks procurement).
- **Inferred dependencies:** CG-18 for audit (INFERRED).
- **Legacy components affected:** `tbl_stock_ledger` with `transaction_type` in `('ADJUSTMENT','IN','OUT','WASTE')` (VERIFIED); `InventoryEngine.processStockMutation` decides direction from a string `type` and ignores the sign of the quantity (VERIFIED); movement actor falls back to null when the actor is not found (`orElse(null)`, VERIFIED); recipe consumption is implemented inside `InventoryEngine` (VERIFIED); negative balance is rejected (VERIFIED); `REFUND`, `RESTOCK`, `TRANSFER` are not implemented (VERIFIED).
- **Ownership note (UNRESOLVED):** roadmap v1.1 splits Old 13 into Phases 14, 15, and 16 but does not state which phase owns the recipe-to-stock consumption path. Current code places it in the shared engine.
- **Deliverables:**
  - D14-1: movement type enumeration (typed, not strings) covering SALE, VOID, REFUND, ADJUSTMENT, RESTOCK, TRANSFER, WASTE, with direction defined per type.
  - D14-2: actor required on every movement.
  - D14-3: reconciliation query: ledger sum equals balance for every item.
  - D14-4: negative-stock policy decision.
- **Database impact:** `transaction_type` enum extension; actor NOT NULL policy; requires migration decision (ADR-0008).
- **API impact:** adjustment, restock, waste commands; contract per Phase 19.
- **Security / tenant impact:** movements are store-scoped (VERIFIED for current ledger).
- **Acceptance criteria:**
  - AC14-1: ledger reconciles to balance for every item after any sequence of operations. `UNVERIFIED`.
  - AC14-2: every movement has a non-null actor. `CONTRADICTED` (VERIFIED: actor may be null).
  - AC14-3: concurrent sales do not oversell beyond the negative-stock policy. `UNVERIFIED`.
  - AC14-4: a duplicate command does not create a second movement. `UNVERIFIED`.
  - AC14-5: a failed operation leaves no partial movement. `PARTIALLY VERIFIED` (`checkoutRejectsItemFromAnotherStore` checks stock is unchanged after rejection).
  - AC14-6: REFUND, RESTOCK, TRANSFER, WASTE are supported. `CONTRADICTED` (VERIFIED: not implemented).
  - AC14-7: movement direction does not depend on the sign of the quantity argument. `CONTRADICTED` (VERIFIED).
- **Required test evidence:** concurrency tests for AC14-3; reconciliation test for AC14-1; negative tests for AC14-2 and AC14-4.
- **Exit criteria:** AC14-1 through AC14-7 satisfied; OAD-013 and OAD-016 decided for the scope implemented.
- **Stop conditions:** OAD-013 OPEN; any movement without an actor.
- **Risks and rollback:** stock drift. Rollback is a reconciliation adjustment, never deletion of ledger rows.
- **ADR / OAD references:** constitution §8; OAD-013; OAD-016.
- **Current status:** `PARTIALLY VERIFIED`.

---

## Phase 15 — F&B vertical

- **Objective:** implement F&B workflows on the shared core, without making them universal requirements.
- **Scope:** zones and tables; reservations; dining, takeaway, delivery modes; kitchen stations; KDS; preparation tickets and item-level status; recipe and BOM; food fulfillment; waste and post-production cancellation policy.
- **Non-scope:** retail and service verticals.
- **Preconditions:** Phase 4 exit (capabilities); Phase 10 exit; Phase 14 exit; CG-19 (API conventions) accepted before any KDS endpoint is published. Phase 22 is a consumer and is not a precondition.
- **Explicit dependencies:** OAD-010 (EXPLICIT: order lifecycle, blocks vertical integration); OAD-011 (EXPLICIT: payment timing, blocks F&B workflow); OAD-013 (EXPLICIT: blocks F&B implementation); OAD-021 (EXPLICIT: vertical strategy); OAD-023 (PROPOSED: WebSocket authorization, required before any realtime KDS).
- **Inferred dependencies:** Phase 4 for capability-based pay-first or pay-later policy (INFERRED); Phase 14 for recipe consumption (INFERRED).
- **Legacy components affected:**
  - `OrderEntity` and `OrderItemEntity` kitchen status (VERIFIED: `kitchen_status` enum includes OPEN, PREPARING, READY, SERVED, VOID).
  - `updateOrderItemKitchenStatus` requires order `ACTIVE` (VERIFIED), which excludes orders checked out as COMPLETED (VERIFIED).
  - `updateOrderFulfillmentStatus` requires `ACTIVE` (VERIFIED) and accepts any client status that moves forward (VERIFIED).
  - `station_name` exists and is never set (VERIFIED).
  - KITCHEN role has no GET access to orders (VERIFIED: `SecurityConfig`); no kitchen queue endpoint exists (VERIFIED).
  - WebSocket broadcast to `/topic/kitchen` on CREATE_ORDER only (VERIFIED); UPDATE_ORDER is never published (VERIFIED).
  - Recipe history is not kept; recipe save deletes all rows and reinserts (VERIFIED).
  - Modifiers: `modifier_snapshot` JSON column exists; no modifier logic exists (VERIFIED).
- **Deliverables:**
  - D15-1: pay-first and pay-later policy as a capability (requires OAD-011).
  - D15-2: item-level kitchen lifecycle with station routing.
  - D15-3: KDS queue endpoint per station, authorized by role and station (OAD-023).
  - D15-4: fulfillment derivation rule from item states (OAD-010).
  - D15-5: recipe revision history and consumption snapshot (OAD-030 to be proposed in the open-decision register).
- **Database impact:** station table; recipe revision table; requires migration decision.
- **API impact:** KDS queue and item-status commands; contract per Phase 19.
- **Security / tenant impact:** KDS must not show payment data; realtime channels require authorization (OAD-023).
- **Acceptance criteria:**
  - AC15-1: pay-first and pay-later behave per capability. `UNVERIFIED`.
  - AC15-2: item lifecycle moves OPEN, PREPARING, READY, SERVED in order; no backward move. `CONTRADICTED` at present (VERIFIED: item status accepts any value).
  - AC15-3: a kitchen station sees only its own queue. `UNVERIFIED` (no queue).
  - AC15-4: item changes after dispatch follow the OAD-010 rule. `UNVERIFIED`.
  - AC15-5: fulfillment is derived from item states and cannot be set directly by the client. `CONTRADICTED` (DOC-21).
  - AC15-6: recipe consumption follows the OAD-013 timing and is recorded with a recipe revision. `UNVERIFIED`.
  - AC15-7: a realtime subscription requires authentication and authorization for tenant, store, and station. `CONTRADICTED` (VERIFIED: no interceptor; `/ws-ziro/**` permitAll).
  - AC15-8: a KITCHEN user cannot read payment or total fields. `UNVERIFIED`.
- **Required test evidence:** HTTP and integration tests for AC15-1 through AC15-6 and AC15-8; WebSocket authorization tests for AC15-7.
- **Exit criteria:** AC15-1 through AC15-8 satisfied; OAD-010, OAD-011, OAD-013, OAD-023 decided.
- **Stop conditions:** OAD-023 OPEN (no realtime KDS); OAD-011 OPEN (no pay-first or pay-later behavior).
- **Risks and rollback:** unauthorized kitchen data access; wrong stock consumption. Rollback disables the KDS endpoint behind a capability.
- **ADR / OAD references:** ADR-0005; OAD-010; OAD-011; OAD-013; OAD-021; OAD-023.
- **Current status:** `NOT STARTED` as a vertical. Partial status endpoint exists (VERIFIED) with defects listed above.

---

## Phase 16 — Retail vertical

- **Objective:** implement retail-specific workflows on the shared core.
- **Scope:** barcode and scanning; retail checkout; returns and exchanges; serial, lot, and expiry tracking where required; retail inventory policy; retail pricing and promotion behavior.
- **Non-scope:** F&B-specific production.
- **Preconditions:** Phase 9, Phase 10, Phase 13, Phase 14 exit.
- **Explicit dependencies:** OAD-021 (EXPLICIT: vertical strategy).
- **Inferred dependencies:** Phase 11 for promotions (INFERRED); Phase 12 for payments (INFERRED).
- **Legacy components affected:** `tbl_items` (barcode and SKU uniqueness per store is documented in the legacy audit and must be re-verified against V9 before use, UNVERIFIED).
- **Deliverables:** barcode registry and scope rule; return and exchange commands; retail inventory reversal rule.
- **Database impact:** barcode uniqueness per store; requires verification against V9.
- **API impact:** barcode lookup and return endpoints; contract per Phase 19.
- **Security / tenant impact:** barcode lookup is store-scoped.
- **Acceptance criteria:**
  - AC16-1: barcode is unique within a store and never across stores. `UNVERIFIED`.
  - AC16-2: retail checkout completes and reconciles to payment. `UNVERIFIED`.
  - AC16-3: a return reverses stock per OAD-013 and records the original sale. `UNVERIFIED`.
  - AC16-4: exchange is recorded as return plus sale with a single reference. `UNVERIFIED`.
- **Required test evidence:** integration tests for AC16-1 through AC16-4; cross-store barcode negative test.
- **Exit criteria:** AC16-1 through AC16-4 satisfied; OAD-021 decided.
- **Stop conditions:** OAD-021 OPEN; barcode uniqueness not verified in V9.
- **Risks and rollback:** wrong stock after returns. Rollback requires reconciliation.
- **ADR / OAD references:** OAD-013; OAD-021.
- **Current status:** `NOT STARTED`.

---

## Phase 17 — Service vertical

- **Objective:** implement scheduling and service fulfillment without forcing service workflows into F&B or retail models.
- **Scope:** appointments; availability; scheduling; staff or service assignment; reschedule and cancel; service completion; payment policy.
- **Non-scope:** F&B and retail workflows.
- **Preconditions:** Phase 9 and Phase 10 exit; Phase 4 exit (staff assignment).
- **Explicit dependencies:** OAD-021 (EXPLICIT).
- **Inferred dependencies:** Phase 12 for payment policy (INFERRED).
- **Legacy components affected:** none. No appointment entity exists (VERIFIED).
- **Deliverables:** appointment model; availability rule; conflict rule.
- **Database impact:** appointment and availability tables; requires migration decision.
- **API impact:** booking endpoints; contract per Phase 19.
- **Security / tenant impact:** staff assignment is store-scoped.
- **Acceptance criteria:**
  - AC17-1: booking conflicts are rejected. `UNVERIFIED`.
  - AC17-2: availability changes do not orphan existing bookings. `UNVERIFIED`.
  - AC17-3: cancellation and reschedule follow the policy and are audited. `UNVERIFIED`.
  - AC17-4: service completion updates fulfillment state only. `UNVERIFIED`.
- **Required test evidence:** integration tests for AC17-1 through AC17-4, including concurrent booking.
- **Exit criteria:** AC17-1 through AC17-4 satisfied; OAD-021 decided.
- **Stop conditions:** OAD-021 OPEN.
- **Risks and rollback:** double booking. Rollback is disabling booking for a store behind a capability.
- **ADR / OAD references:** OAD-021.
- **Current status:** `NOT STARTED`.

---

## Phase 18 — Audit, events, and observability

- **Objective:** make critical operations traceable and operational failures diagnosable, with audit that is complete and does not lose records silently.
- **Scope:** immutable audit history; actor and scope attribution; correlation IDs; domain event contracts; reliable event publication where required; logging, metrics, and health checks; sensitive-data filtering; audit contract (atomicity, actor, failure behavior, before and after snapshot).
- **Non-scope:** business rules of any vertical.
- **Preconditions:** Phase 2 exit (scope); Phase 3 exit for identity audit; CG-18 (audit minimum contract) accepted before Phase 10 exit and Phase 13 exit. Full Phase 18 exit is downstream of Phase 13.
- **Explicit dependencies:** OAD-019 (EXPLICIT: event delivery requirements, blocks reliable event infrastructure); exit criteria of this phase cover identity, permission, money, stock, and operational changes (EXPLICIT).
- **Inferred dependencies:** Phase 3, 4, 8, 10, 13, 14 (INFERRED: they are the sources of audited changes). Resolved by splitting audit into CG-18 (minimum contract, early) and Phase 18 (full implementation, late). Owner approval of this split is required through OAD-027.
- **Legacy components affected:**
  - Audit calls exist in `ItemServiceImpl` (3) and `RecipeServiceImpl` (2) only (VERIFIED).
  - Order changes publish in-process events handled by an `@Async` listener (VERIFIED: `OrderEventListener`).
  - Audit writes run in a separate transaction from the business operation (VERIFIED: `AuditServiceImpl.log` is `@Transactional`; listener is `@Async`).
  - No outbox table is used; `tbl_domain_events` is in the archive schema only, not in V9 (VERIFIED).
  - No correlation ID exists (VERIFIED).
  - No actuator, health, or metrics dependency exists in `pom.xml` (VERIFIED).
  - `terminalId` in audit comes from the request body (VERIFIED).
  - Audit records do not store actor email; `user_id` is nullable (VERIFIED: `tbl_audit_logs` has no actor email column).
  - `before_data` and `after_data` columns exist and are not populated (VERIFIED).
- **Deliverables:**
  - D18-1: audit contract (fields, actor rule, scope rule, before and after rule, atomicity rule, failure rule).
  - D18-2: event contract per event type, with idempotency key and retry rule.
  - D18-3: correlation ID propagation.
  - D18-4: health and metrics endpoints.
- **Database impact:** audit column changes; outbox table if OAD-019 selects outbox; requires migration decision.
- **API impact:** correlation ID in error responses; contract per Phase 19.
- **Security / tenant impact:** audit is tenant and store scoped; logs must not contain tokens, passwords, PIN, or secrets.
- **Acceptance criteria:**
  - AC18-1: identity, permission, money, stock, shift, and configuration changes each produce an audit record with actor and scope. `CONTRADICTED` (VERIFIED: shift, user, settings, auth, and category services write no audit).
  - AC18-2: audit is written in the same transaction as the business change, or is guaranteed by outbox, per OAD-019 and OAD-027. `CONTRADICTED` at present (VERIFIED).
  - AC18-3: audit records never store a null actor for an authenticated action. `CONTRADICTED` (VERIFIED: `orElse(null)` path exists in the listener).
  - AC18-4: event retry and duplicate delivery are tested. `UNVERIFIED`.
  - AC18-5: correlation ID appears in logs and error responses. `CONTRADICTED` (absent, VERIFIED).
  - AC18-6: health and metrics endpoints exist and are protected. `CONTRADICTED` (absent, VERIFIED).
  - AC18-7: sensitive data is filtered from logs. `UNVERIFIED`.
- **Required test evidence:** integration tests for AC18-1 to AC18-3; concurrency and failure tests for AC18-2 (business rollback leaves no audit row); event duplicate tests for AC18-4.
- **Exit criteria:** AC18-1 through AC18-7 satisfied; OAD-019 and OAD-027 decided.
- **Stop conditions:** OAD-019 or OAD-027 OPEN for a flow being implemented; any financial change without audit.
- **Risks and rollback:** lost audit trail; phantom audit for rolled-back operations. Rollback is not allowed to remove audit rows; corrections are appended.
- **ADR / OAD references:** constitution §15; OAD-019; OAD-027 (proposed).
- **Current status:** `PARTIALLY VERIFIED` (audit exists for a subset of operations).

---

## Phase 19 — API contract stabilization

- **Objective:** publish stable backend contracts for frontend and external consumers.
- **Scope:** DTO boundaries; validation; error schema; authentication and scope semantics; OpenAPI; versioning and compatibility; idempotency contract; pagination and filter semantics; deprecation process.
- **Non-scope:** business behavior changes not required by the contract.
- **Preconditions:** CG-19 (API conventions) accepted early. Per-endpoint contracts require the owning phase's contract gate. Stabilization exit requires Phases 10 to 17 exits for the endpoints published.
- **Explicit dependencies:** OAD-018 (EXPLICIT: API versioning, blocks breaking changes); constitution §12 (EXPLICIT: request DTO); doc 06 §3 (EXPLICIT: response DTO).
- **Inferred dependencies:** Phases 10 to 17 (INFERRED).
- **Proposed decision:** OAD-028 (error mapping and stable error codes) required before this phase exits.
- **Legacy components affected:**
  - Controllers return persistence entities for shifts, orders, and expenses (VERIFIED).
  - Request bodies are not validated with `@Valid` (VERIFIED for checkout, update, shift open and close).
  - `BusinessException` maps to HTTP 400, including "not found" and "already paid" cases (VERIFIED).
  - `ApiErrorResponse` has `statusCode`, `message`, `path`, `timestamp`; no stable error code, no correlation ID (VERIFIED).
  - `UserController` converts all exceptions to 400 or 404 and includes exception text in the 400 message (VERIFIED).
  - Idempotency key is a body field, not a header (VERIFIED).
  - User listing accepts any `size` (VERIFIED).
- **Deliverables:**
  - D19-1: DTO for every endpoint.
  - D19-2: HTTP status mapping table, tested.
  - D19-3: stable error code registry.
  - D19-4: idempotency contract: scope, key location, retention, same-key same-payload, same-key different-payload.
  - D19-5: pagination maximum size and sort rules.
  - D19-6: OpenAPI generated and checked against runtime.
  - D19-7: frontend consumer map for each changed endpoint.
- **Database impact:** none expected.
- **API impact:** this phase defines it.
- **Security / tenant impact:** error responses must not expose internal details (doc 06 §4).
- **Acceptance criteria:**
  - AC19-1: no endpoint accepts or returns a persistence entity. `CONTRADICTED` (VERIFIED).
  - AC19-2: every request body is validated at the boundary. `CONTRADICTED` (VERIFIED).
  - AC19-3: HTTP status follows the approved table and is tested for each mapping. `CONTRADICTED` (VERIFIED: 400 for not found).
  - AC19-4: every error has a stable code and a correlation ID. `CONTRADICTED` (VERIFIED).
  - AC19-5: idempotency contract is tested for same-key same-payload and same-key different-payload. `CONTRADICTED` (no payload comparison, VERIFIED).
  - AC19-6: list endpoints enforce a maximum page size. `CONTRADICTED` (VERIFIED for users).
  - AC19-7: OpenAPI matches runtime behavior. `UNVERIFIED`.
  - AC19-8: frontend consumers are mapped for every changed endpoint. `UNVERIFIED` (frontend not available).
  - AC19-9: no error response contains exception text, SQL, stack traces, or secrets. `CONTRADICTED` (VERIFIED for user registration).
- **Required test evidence:** contract tests for AC19-1 to AC19-6 and AC19-9; generated OpenAPI comparison for AC19-7.
- **Exit criteria:** AC19-1 through AC19-9 satisfied; OAD-018 and OAD-028 decided.
- **Stop conditions:** OAD-018 OPEN for a breaking change; a consumer not mapped.
- **Risks and rollback:** frontend breakage. Rollback uses a compatibility window per doc 06 §8.
- **ADR / OAD references:** constitution §12; OAD-018; OAD-028 (proposed).
- **Current status:** `NOT STARTED` as a stabilized contract. Several contradictions exist.

---

## Phase 20 — Architecture and package migration completion

- **Objective:** move implementation toward the approved target package hierarchy, one bounded module at a time.
- **Scope:** file-by-file migration map from Phase 1; module boundaries; dependency enforcement; legacy package deprecation; architecture tests; persistence and security adapter placement.
- **Non-scope:** behavior changes. Package migration must not hide behavior changes (roadmap v1.1 Phase 20 rule).
- **Preconditions:** Phase 1 migration map approved; Phase 2 to Phase 19 behavior stable for the module being moved; characterization tests exist for the module.
- **Explicit dependencies:** ADR-0007 (PROPOSED: target package hierarchy); ADR-0002 (PROPOSED: shared core dependency rule); Phase 1 (EXPLICIT).
- **Inferred dependencies:** Phases 2 to 19 (INFERRED).
- **Legacy components affected:** all packages. Current layout is legacy (`config`, `controller`, `engine`, `entity`, `event`, `exception`, `filter`, `io`, `repository`, `service`, `util`; VERIFIED).
- **Deliverables:**
  - D20-1: architecture test that fails on forbidden dependency (ArchUnit or equivalent; not present in `pom.xml`, VERIFIED).
  - D20-2: move plan per module.
  - D20-3: characterization test suite per module.
- **Database impact:** none.
- **API impact:** none.
- **Security / tenant impact:** security adapters must keep the same authorization behavior.
- **Acceptance criteria:**
  - AC20-1: no forbidden core-to-business dependency. `UNVERIFIED` (no architecture test).
  - AC20-2: no unexplained package cycle. `UNVERIFIED`.
  - AC20-3: each moved module passes its characterization tests, build, and runtime checks. `UNVERIFIED`.
  - AC20-4: legacy packages are deprecated with a removal date tied to a passing migration. `UNVERIFIED`.
- **Required test evidence:** architecture test output; characterization test results per module.
- **Exit criteria:** AC20-1 through AC20-4 satisfied; ADR-0007 accepted.
- **Stop conditions:** ADR-0007 not accepted; a module moved without characterization tests.
- **Risks and rollback:** silent behavior change. Rollback is reverting the module move.
- **ADR / OAD references:** ADR-0002; ADR-0007.
- **Current status:** `NOT STARTED`.

---

## Phase 21 — Test, security, and production hardening

- **Objective:** verify cross-domain behavior and operational readiness; close or accept every release-critical risk.
- **Scope:** tenant isolation; authentication and authorization; capability enforcement; financial integrity; inventory consistency; concurrency and idempotency; data migration; performance and resilience; logging, metrics, backup, recovery, and deployment readiness.
- **Non-scope:** new features.
- **Preconditions:** Phases 2 to 19 exit for the scope being released.
- **Explicit dependencies:** OAD-017 (EXPLICIT: deployment parity and upgrade, blocks destructive changes and rollout); OAD-022 (EXPLICIT: deployment and operations, blocks production hardening).
- **Inferred dependencies:** all earlier phases (INFERRED).
- **Legacy components affected:**
  - `application.properties`: `ddl-auto=update` (VERIFIED; target `validate`, see OAD-032).
  - `SchemaContractValidationTest` contains a literal JWT secret (VERIFIED; the claim in the earlier commit history that literals were removed is only partly true).
  - `TestcontainersSmokeTest` uses MySQL 8.0.44 (VERIFIED), while baseline is 8.4.
  - `cleanDatabase` in the integration base class does not clear `tbl_approvals`, `tbl_store_policies`, `tbl_account_tokens`, or platform tables (INFERRED; no current test writes them).
  - No ArchUnit or architecture test (VERIFIED).
  - No backup or restore evidence in the repository (UNVERIFIED).
- **Deliverables:**
  - D21-1: release risk register with each risk closed or accepted by the owner.
  - D21-2: migration rehearsal on a copy of a representative populated database.
  - D21-3: backup and restore rehearsal.
  - D21-4: performance and concurrency test results.
- **Database impact:** migration scripts; rehearsal only.
- **API impact:** none.
- **Security / tenant impact:** secret removal from repository; secret rotation plan.
- **Acceptance criteria:**
  - AC21-1: every release-critical risk is closed or accepted by the owner in writing. `UNVERIFIED`.
  - AC21-2: production configuration uses `ddl-auto=validate`. `CONTRADICTED` (VERIFIED).
  - AC21-3: no literal secret exists in source or test resources. `CONTRADICTED` (VERIFIED).
  - AC21-4: concurrency tests for order, shift, stock, and idempotency pass repeatedly. `UNVERIFIED`.
  - AC21-5: fresh-install and upgrade migrations are tested on representative data (OAD-017). `UNVERIFIED`.
  - AC21-6: backup and restore are rehearsed and documented. `UNVERIFIED`.
  - AC21-7: health, metrics, and logs are available and protected. `CONTRADICTED` (VERIFIED: no actuator).
  - AC21-8: smoke test and integration tests use the baseline engine version. `CONTRADICTED` (VERIFIED).
- **Required test evidence:** rehearsal reports; repeated concurrency runs; security test results per roadmap doc 09 §5.
- **Exit criteria:** AC21-1 through AC21-8 satisfied or accepted in writing; OAD-017 and OAD-022 decided.
- **Stop conditions:** OAD-017 OPEN for any destructive change; any release-critical risk open without owner acceptance.
- **Risks and rollback:** data loss during migration. Rollback is the rehearsed restore.
- **ADR / OAD references:** constitution §13; ADR-0008; OAD-017; OAD-022.
- **Current status:** `NOT STARTED`. Several contradictions exist.

---

## Phase 22 — Frontend integration and product workflow completion

- **Objective:** integrate frontend domain by domain against stable backend contracts.
- **Scope:** API client and typed contracts; authentication and session; effective capabilities and permissions; order and POS workflows; payment and refund; shift and cash; inventory; F&B KDS; retail workflows; service workflows; error, loading, and empty states; responsive and accessibility behavior.
- **Non-scope:** backend business rules.
- **Preconditions:** Phase 19 exit for the endpoints in scope; frontend repository access confirmed (AC0-5).
- **Explicit dependencies:** Phase 19 (EXPLICIT: contracts are the integration basis); OAD-021 (EXPLICIT: vertical release strategy).
- **Inferred dependencies:** Phases 4, 7, 15 (INFERRED: capability display, terminal identity, KDS).
- **Legacy components affected:** none in this repository. The frontend repository is not present in this workspace (VERIFIED: no `.ts`, `.tsx`, or `package.json` in the repository).
- **Deliverables:**
  - D22-1: frontend inventory of pages, contexts, services, mock data, and API calls.
  - D22-2: per-vertical integration plan.
  - D22-3: removal of mock data from production workflows.
- **Database impact:** none.
- **API impact:** consumer of Phase 19 contracts.
- **Security / tenant impact:** frontend hides controls only; backend enforces (ADR-0004).
- **Acceptance criteria:**
  - AC22-1: frontend inventory exists and is reviewed. `UNVERIFIED`.
  - AC22-2: every protected action is rejected by the backend when unauthorized, regardless of UI state. `UNVERIFIED`.
  - AC22-3: critical end-to-end workflows pass against real backend data. `UNVERIFIED`.
  - AC22-4: no mock data is used in a production workflow. `UNVERIFIED`.
  - AC22-5: error, loading, and empty states are handled for each workflow. `UNVERIFIED`.
- **Required test evidence:** end-to-end test reports against a running backend; authorization tests from the UI perspective.
- **Exit criteria:** AC22-1 through AC22-5 satisfied; OAD-021 decided for the vertical integrated.
- **Stop conditions:** Phase 19 contract not stable for the endpoint; frontend repository not available.
- **Risks and rollback:** UI and backend divergence. Rollback uses the compatibility window.
- **ADR / OAD references:** ADR-0004; doc 08.
- **Current status:** `UNVERIFIED`.

---

## 2. Cross-phase gates

| Gate | Rule | Phases affected |
|---|---|---|
| G-A | No phase is COMPLETE without acceptance-criteria evidence (not design completion) | All |
| G-B | No phase proceeds while a blocking OAD for its scope is OPEN | All |
| G-C | Audit contract accepted before any money or stock transition is implemented | 10, 12, 13, 14, 18 |
| G-D | Tenant and store isolation evidence exists before any new domain write path is added | 3 onward |
| G-E | No schema change without a reviewed migration (ADR-0008) | 3, 5, 6, 8, 10, 11, 12, 13, 14, 15, 17, 18, 21 |
| G-F | No client-supplied authoritative value (status, actor, terminal, total, role) accepted | 7, 10, 13, 15, 19 |

## 3. Stop conditions (roadmap-wide)

Stop and record a blocker when any of the following is true, following roadmap v1.1 §6 and extended here:
1. A dependency conflict is unresolved.
2. Tenant or store scope for the change is ambiguous.
3. Transaction semantics for the change are unknown.
4. Database authority is unclear.
5. Security depends on a client-controlled value.
6. A lifecycle transition is not defined in the lifecycle table.
7. A migration could lose or corrupt data.
8. API consumers are unknown.
9. Required verification cannot be performed.
10. A proposed change contradicts an approved decision.

Do not invent a workaround. Record the blocker and wait for a decision.

## 4. Checkpoint template

Each phase checkpoint reports the fields of roadmap v1.1 §5 (objective, findings, alignment, evidence and limitations, dependency map, current behavior and contract, conflicts, proposed design, files affected, database and API and frontend impact, migration and rollback, test plan, verification results, remaining risks, READY or BLOCKED, owner approval status).

## 5. Roadmap status

```text
ROADMAP STATUS:           PENDING OWNER APPROVAL
PHASE ORDER:              PROPOSED
TARGET ARCHITECTURE:      PROPOSED
IMPLEMENTATION AUTHORIZATION: NOT GRANTED
```

After approval, record the approved version, the approval date, and the owner in the decision log. Any later amendment requires a documented decision.
