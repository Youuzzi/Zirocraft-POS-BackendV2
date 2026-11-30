# ZiroPOS Security and Financial Integrity Threat / Failure Matrix

**Document ID:** ZP-REBUILD-003  
**Version:** 1.1  
**Status:** PROPOSED DESIGN / TEST INPUT — NOT IMPLEMENTATION APPROVAL  
**Applies to:** New ZiroPOS Modular Monolith  
**Related:** ZP-REBUILD-001, ZP-REBUILD-002, ZP-ARCH-011, OPEN_ARCHITECTURE_DECISIONS.md

## 1. Purpose and boundary

This artifact converts observed legacy risks and target product boundaries into threat scenarios, financial invariants, and verification requirements. It is intended to guide future design and tests.

It does not prescribe a schema, select a payment provider, approve a role model, close an OAD, or authorize implementation. OAD-001 and all other open decisions remain open.

## 2. Security threat matrix

| ID | Asset / boundary | Threat scenario | Required design control | Required verification |
|---|---|---|---|---|
| SEC-01 | Identity | Expired, revoked, or rotated credential remains usable | Server-side session/token lifecycle and revocation semantics | Expired/revoked token rejected on every protected route |
| SEC-02 | Tenant/store context | Caller supplies another tenant/store identifier | Derive authorized scope from validated principal and explicit membership/assignment, never trust request IDs alone | Cross-tenant and cross-store IDOR tests for reads and writes |
| SEC-03 | Authorization | UI hides action but backend endpoint remains callable | Central application-layer permission evaluation, deny by default | Direct HTTP/service invocation negative tests |
| SEC-04 | Permission data | Permission/membership lookup fails or is unavailable | Fail closed; no fallback to permissive role defaults | Simulated repository/cache failure denies protected action |
| SEC-05 | Privileged approval | Shared supervisor PIN authorizes unrelated actions or actors | Bind approval to actor, action, resource, scope, expiry, reason, and one-time consumption | Replay, wrong-resource, expired, cross-store and brute-force tests |
| SEC-06 | Realtime | Unauthenticated client subscribes to global kitchen topic | Authenticate STOMP connection and authorize each destination/subscription by scope | Anonymous connect, cross-store subscribe, spoofed actor, revoked session tests |
| SEC-07 | Realtime events | Event is broadcast before transaction commits or after rollback | Durable after-commit/outbox publication | Rollback produces no event; retry does not duplicate business effect |
| SEC-08 | Upload | Crafted filename escapes storage root or overwrites another object | Server-generated opaque object key, canonical path containment, strict content validation | Traversal, separator, unicode, collision, spoofed MIME and oversized-file tests |
| SEC-09 | Audit | Sensitive action succeeds while audit evidence is silently lost | Explicit audit durability/failure policy and correlation metadata | Inject audit persistence failure and verify documented fail/queue behavior |
| SEC-10 | API input | Invalid quantity, amount, status, or nested line bypasses validation | Request validation plus domain invariant enforcement | Boundary-value and malformed payload tests |
| SEC-11 | Data exposure | Entity serialization exposes lazy relations or internal fields | Explicit response DTOs and field-level authorization | Contract tests for sensitive fields and cross-scope relations |
| SEC-12 | Abuse | Login, PIN, refresh, or expensive report endpoints are brute-forced | Distributed rate limits, lockout policy, abuse telemetry | Multi-instance rate-limit and lockout tests |
| SEC-13 | Configuration | CORS, debug endpoints, actuator or headers expose unsafe surface | Environment-specific secure defaults and startup validation | Production-profile configuration tests |
| SEC-14 | Tenant lifecycle | Suspended/deleted tenant or disabled membership continues operating | Lifecycle-aware authorization checks on every command | Suspended tenant, revoked assignment, disabled account tests |

## 3. Financial and inventory invariant matrix

| ID | Aggregate / flow | Invariant | Failure / concurrency scenario | Required verification |
|---|---|---|---|---|
| FIN-01 | Order identity | Order identity is unique within its explicitly approved scope | Concurrent checkouts generate same display number | Parallel creation test and database uniqueness/allocator test |
| FIN-02 | Idempotency | Same idempotency key and same scope cannot create duplicate business effect | Simultaneous duplicate requests | Concurrent retry test; exactly one order and one stock effect |
| FIN-03 | Idempotency misuse | Reusing a key with materially different payload is rejected or handled by documented policy | Same key, different cart/payment data | Payload fingerprint and mismatch test |
| FIN-04 | Price snapshot | Accepted order totals are reproducible from immutable quote/line snapshots | Catalog price changes after order creation | Historical receipt and report remain unchanged |
| FIN-05 | Money | Currency, scale, rounding mode, tax and service rules are explicit | Half-way rounding, negative/large values, currency mismatch | Deterministic property and boundary tests |
| FIN-06 | Payment | Payment method is not payment status; payment success is explicit evidence | Unknown string or pending method interpreted as paid | Invalid method, failed attempt, pending, partial and duplicate settlement tests |
| FIN-07 | Settlement | A payment attempt cannot be settled twice | Provider callback and user retry arrive concurrently | Idempotent callback/replay test |
| FIN-08 | Order lifecycle | Only documented state transitions are accepted | Void after fulfillment, pay after void, concurrent update/pay | Transition matrix and optimistic locking tests |
| FIN-09 | Inventory ledger | Every stock balance change has one traceable movement and actor/reference | Mutation succeeds but ledger write fails | Transaction rollback and ledger reconciliation test |
| FIN-10 | Inventory concurrency | Available stock cannot become negative unless an explicitly approved policy permits it | Concurrent sales exceed available stock | Parallel stock deduction test with pessimistic/atomic invariant |
| FIN-11 | Inventory reversal | Corrections/returns create compensating movements; historical movements are not silently rewritten | Duplicate refund or reversal | Idempotent compensating movement tests |
| FIN-12 | Recipe consumption | Recipe revision used by a sale is identifiable and reproducible | Recipe changes while order is being processed | Revision snapshot and effective-date test |
| FIN-13 | Shift opening | Opening a shift never silently closes an unreconciled prior shift | Two concurrent open-shift requests | Unique active shift policy and reconciliation-required test |
| FIN-14 | Cash reconciliation | Expected cash equals opening float plus cash inflows minus cash outflows under documented categories | Expense/payment/refund races with shift close | Concurrent close/movement and balance recomputation tests |
| FIN-15 | Business date | Business date follows approved store timezone and cutoff policy, not server local clock | DST/timezone boundary, midnight and delayed event | Fixed-clock timezone and cutoff tests |
| FIN-16 | Audit linkage | Financial state changes are traceable to actor, scope, command and correlation ID | Event delivery delayed or retried | Durable audit/event correlation and replay tests |
| FIN-17 | Transaction boundary | Order/payment/stock changes are atomic or use a documented saga/compensation | Process crash between external provider and local commit | Crash-point tests and reconciliation procedure |
| FIN-18 | Reporting | Reports use explicit business date/timezone and authorization scope | Cross-store aggregation or partial settlement | Scope, pagination, date-boundary and consistency tests |

## 4. Minimum adversarial test families

### Identity and authorization
- Anonymous, expired, revoked, disabled, and stale credentials.
- Tenant/store identifiers tampered in path, query, body, headers, and websocket destinations.
- Valid actor with missing membership, wrong assignment, insufficient permission, and revoked permission.
- Permission store unavailable, timeout, malformed policy, or cache stale.
- Privileged approval replayed, expired, or used for a different resource/action.

### Financial and inventory
- Duplicate requests sequentially and concurrently.
- Same idempotency key with different payload.
- Concurrent stock deductions at exact available quantity and one unit over.
- Transaction rollback after stock mutation but before order persistence.
- Payment callback duplicate, delayed, out-of-order, and after cancellation.
- Shift close racing with expense, cash movement, or checkout.
- Order update racing with payment, void, or fulfillment.
- Historical recipe/price change after a completed sale.

### Events and storage
- Database commit succeeds while message broker is unavailable.
- Transaction rolls back after event registration.
- Duplicate event delivery and consumer restart.
- Cross-store subscription attempt and session revocation during websocket session.
- Upload filename traversal, encoded separators, symlink/path escape, MIME spoofing, oversized file, and unauthorized object retrieval.

## 5. Design decisions that remain open

- Tenant/store cardinality and membership assignment: OAD-001.
- Business type and vertical selection: OAD-002.
- Capability/entitlement scope: OAD-003.
- Role assignment scope: OAD-004.
- Terminal, shift and cash ownership: OAD-005 through OAD-009.
- Order lifecycle: OAD-010.
- Realtime security and authority: OAD-023 and OAD-029.
- Role catalogue, audit contract, recipe history and payment model: OAD-024, OAD-027, OAD-030, OAD-031.
- Persistence/schema and legacy table disposition: OAD-032 and OAD-033.

The test families above are verification requirements for future design. They do not imply that the underlying product decisions have already been made.

## 6. Release-blocking posture

Before a capability is considered production-ready, its design must identify:
1. Its authoritative data owner and scope.
2. Its authorization decision point and failure behavior.
3. Its transaction/concurrency boundary.
4. Its idempotency and reversal behavior where relevant.
5. Its audit/event evidence.
6. Its positive, negative, adversarial, and failure-injection tests.
7. Its operational monitoring and recovery path.

No capability should be accepted solely because the happy-path integration test passes.


## 7. Official security standards mapping and release evidence

This matrix uses [OWASP ASVS 5.0.0](https://asvs.owasp.org/) as a source of verifiable application-security requirements and [OWASP API Security Top 10 (2023)](https://owasp.org/API-Security/editions/2023/en/0x11-t10/) as an API threat taxonomy. [OWASP Multi-Tenant Application Security](https://cheatsheetseries.owasp.org/cheatsheets/Multi_Tenant_Security_Cheat_Sheet.html) provides tenant-isolation guidance. These references inform target controls; they are not a certification or compliance claim.

| POS risk/control area | Reference focus | Minimum evidence before production acceptance |
|---|---|---|
| Identity and session lifecycle | ASVS authentication/session; API2 Broken Authentication | Expired, revoked, rotated, malformed, replayed, and wrong-audience credentials rejected; invalidation verified |
| Tenant/store isolation | OWASP Multi-Tenant guidance; API1 Broken Object Level Authorization | Cross-tenant/store read, create, update, delete, export, file, cache, and background-job tests deny access |
| Function and property authorization | ASVS access control; API3 Broken Object Property Level Authorization; API5 Broken Function Level Authorization | Direct service and HTTP tests prove denied operations and forbidden property writes cannot bypass authorization |
| Sensitive business flows | API6 Unrestricted Access to Sensitive Business Flows | Abuse/rate-limit tests for order submission, refund, void, discount, cash movement, inventory adjustment, and privileged approval |
| Resource consumption | API4 Unrestricted Resource Consumption | Request/body/page/date-range limits, bounded expensive operations, and throttling are tested |
| Security configuration and inventory | ASVS secure configuration; API8 Security Misconfiguration; API9 Improper Inventory Management | Route inventory, exposed management endpoints, CORS/security headers, dependency and configuration review |
| External provider and event trust | ASVS integration/input controls; API10 Unsafe Consumption of APIs | Signature verification, payload validation, timeout/retry policy, untrusted response handling, and event deduplication |
| Audit and sensitive data | ASVS data protection/logging | Privileged and financial actions produce attributable audit evidence; logs redact credentials, tokens, and sensitive payloads |

### 7.1 Mandatory security verification rules

1. Map each applicable ASVS requirement to an implementation location, test, and evidence link. Mark non-applicable requirements with rationale.
2. Select the target ASVS verification level through risk analysis and owner review. Do not infer a level or claim ASVS compliance from using the checklist.
3. Tenant context must be server-resolved and independently authorized for every tenant-owned resource. A valid JWT, route matcher, UI restriction, or request tenant ID is not sufficient proof.
4. Test authorization at the application/service boundary and transport boundary. Include direct invocation, forged identifiers, stale claims, revoked membership, and authorization-data read failures.
5. Fail closed when identity, tenant membership, store assignment, permission, or required policy cannot be established.
6. Security tests include allowed and denied cases. Happy-path-only access tests are incomplete.
7. Security exceptions require an owner, rationale, compensating control, expiry/review date, and evidence.
8. Tenant-scoped files, caches, queues, scheduled jobs, websocket subscriptions, exports, and audit search are security boundaries.

### 7.2 Risk-based release gate

A security-sensitive capability is blocked from production acceptance if an applicable critical/high-risk negative test is missing or failing; cross-tenant access is untested; authorization can be bypassed by direct service invocation; required authorization lookup fails open; or evidence is not reproducible.

OAD-001, OAD-004, OAD-023, OAD-024, OAD-025, OAD-027, and other security-relevant decisions remain authoritative. This mapping does not decide unresolved policy choices.

## 8. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-11-30 | Initial threat and financial integrity matrix | Prior revision |
| 1.1 | 2026-12-01 | Mapped threat areas to OWASP ASVS 5.0.0, API Security Top 10, and multi-tenant guidance; added evidence and risk-based release gates without claiming compliance | PROPOSED |