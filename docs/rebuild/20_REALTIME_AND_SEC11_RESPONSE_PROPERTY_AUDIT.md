# Realtime Exposure and Legacy API Property Audit

**Document ID:** ZP-REBUILD-022  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** VERIFIED SOURCE REVIEW / SECURITY GAP INVENTORY — not remediation approval  
**Baseline commit:** `fe519a5a7fe6a6e4dd52df7d209b91a8494aac73`

## 1. Scope and evidence boundary

This review inspects the current legacy source tree, Spring Security configuration, selected controllers/entities, and existing integration tests. It is not a penetration test, packaged-runtime inspection, or proof of every serialized response shape. Findings distinguish direct source evidence from behavior that still requires endpoint-level tests.

## 2. Realtime / WebSocket exposure

### Verified present
- The Maven dependency tree includes the Spring WebSocket starter.
- The complete inspected `src/main/java` tree contains no application WebSocket/STOMP configuration class, message broker configuration, or application WebSocket handler.
- `SecurityConfig` ends with `.anyRequest().authenticated()`; there is no explicit permit rule for `/ws-ziro/**`.
- `TenantIsolationIntegrationTest.websocketHandshakeRequiresStoreScopedAuthentication` requests `/ws-ziro/info` without credentials and asserts HTTP 401.

### Assessment
- The inspected evidence supports a **fail-closed legacy handshake path** for this tested unauthenticated SockJS info request.
- It does not establish that a live WebSocket/STOMP endpoint is configured, that authenticated handshakes are correctly store-scoped, or that every SockJS transport path is protected.
- The dependency alone does not create an application endpoint. Do not describe realtime/KDS as implemented or available based only on the dependency.
- Keep realtime disabled/not advertised until the product decision and full endpoint/transport authorization tests are complete. OAD-023 remains the decision gate.

### Required verification
1. Test unauthenticated and authenticated requests for `/ws-ziro/info`, `/ws-ziro/**`, websocket upgrade, and every enabled SockJS transport.
2. If no endpoint is intended, assert the packaged runtime has no registered handler/mapping and remove the unused starter only in a separately reviewed dependency change.
3. If realtime is later approved, require connection authentication, token expiry/revocation behavior, store binding on every subscription/message, destination-level authorization, origin policy, and cross-store negative tests.

## 3. SEC-11 — response entity and property authorization audit

### Verified controller return types

| Controller / route family | Direct response shape | Review concern |
|---|---|---|
| `OrderController` create, update, pay, recent, search, fulfillment | `OrderEntity`, `PaginatedResponse<OrderEntity>`, or `OrderItemEntity` | Persistence entities are used as API contracts; role-aware property filtering is not explicit |
| `ShiftController` current, open, close, history | `ShiftEntity` / `List<ShiftEntity>` | Shift financial totals and nested user relationships are represented by the entity itself |
| `AuditController` audit logs | `List<AuditLogEntity>` | Audit details, before/after JSON, IP/device metadata and nested actor are part of the entity model |
| `UserController` users | `UserResponse` | Uses an explicit response DTO; retain as the safer pattern |
| `ItemController`, `CategoryController`, `RecipeController` | `ItemResponse`, `CategoryResponse`, `RecipeLineResponse` | Explicit DTO pattern exists, but fields still need role/property review |

### Source-level observations
- `OrderEntity` contains customer/order totals, payment and fulfillment state, idempotency key, receipt snapshot JSON, void reason/actor/time, version, and nested shift/user/item relationships. Nested `shift` and `createdBy` use property exclusions, and `OrderItemEntity` hides its live catalog relation and cost snapshot.
- `OrderResponseIntegrationTest` checks selected checkout properties are absent (including cost, stock, selected shift cash totals, and selected user contact fields). It is a focused regression test, not a complete property allowlist across every endpoint and role.
- `ShiftEntity` itself has no endpoint-specific response DTO or class-level property exclusion. It contains opening balance, sales totals, expenses, expected/actual balance, variance, and opened/closed user relations. `ShiftController` returns it directly for several routes.
- `AuditLogEntity` includes `details`, `beforeData`, `afterData`, `terminalId`, `ipAddress`, and `deviceInfo`, with a nested `UserEntity`. `AuditController` returns entities directly. Access is owner-gated, but role gating does not define which audit properties each authorized role may see.
- `UserEntitySerializationTest` confirms selected authentication/security fields are ignored during serialization. It does not replace DTO contracts or prove every nested relationship is safe.
- `ShiftResponseIntegrationTest` only asserts that the password property is absent; it does not assert an allowlist for shift financial data or nested user metadata.
- `OrderController` derives the dashboard role from the first authority in the collection. This is a fragile role-selection contract if a principal can hold multiple authorities; role-specific projection must use an explicit policy rather than collection iteration order.

### Risk classification
- **P1 — explicit DTO/property allowlists missing:** direct entity serialization makes API output depend on persistence model evolution and Jackson annotations.
- **P1 — financial property exposure needs role-specific verification:** shift financial fields are returned through entity endpoints; current tests do not define which roles may view each field.
- **P1 — audit metadata exposure needs policy:** owner-only access is not equivalent to field-level authorization or data minimization.
- **P2 — test coverage incomplete:** current tests are negative checks for selected properties, not positive allowlists for every route, role, nested graph, and error case.

These are source-level risks and test gaps. This review does not claim every listed field is currently exposed in every serialized response; exact response JSON must be captured in endpoint tests before declaring a confirmed leak.

## 4. Required remediation sequence

1. Define response DTOs for order, shift, audit, and nested actor/line representations. Do not globally annotate entities to solve endpoint-specific policy.
2. Define role-aware field allowlists for operational vs supervisory/owner views. Keep authentication secrets, internal cost/margin, internal snapshots, and unnecessary personal/device metadata excluded by default.
3. Add endpoint integration tests that assert exact allowed property sets and forbidden properties for each role, including nested objects and collection endpoints.
4. Add negative tests for cross-store identifiers and ensure projection queries are store-scoped before serialization.
5. Replace dashboard authority iteration with an explicit, deterministic authorization/projection policy.
6. Update API documentation and the security test matrix with the approved response contracts.

## 5. Non-goals and safeguards

- No realtime endpoint is enabled by this audit.
- No entity-wide Jackson annotation changes are authorized by this document.
- No role catalogue, role grants, or OAD status is changed.
- POS remains independent from WMS and Central Platform authorization.
- OAD-023 remains open; OAD-004/OAD-024 continue to govern the unresolved role/scope model.

## 6. Revision history

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-02 | Initial source review of legacy realtime exposure and SEC-11 entity/response-property risks |
