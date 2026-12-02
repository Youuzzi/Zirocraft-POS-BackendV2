# ZiroPOS — API Contract Strategy & Implementation Specification

**Document ID:** ZP-ARCH-006  
**Version:** 1.6  
**Status:** PROPOSED — Owner review required; validate against current backend and frontend contracts  
**Applies to:** Public/client-facing HTTP APIs, internal module contracts where relevant, webhooks, real-time interfaces, and frontend integration  
**Related documents:** Architecture Documents 01, 03–05, 07–09, 11; AI Implementation Authority; canonical ADR/OAD registers.

> **Authority notice:** This specification is a proposed cross-cutting API baseline. It does not approve every endpoint, domain lifecycle, status transition, payment policy, error mapping, or versioning choice. Existing behavior must be inventoried before migration. Open decisions remain open until accepted by the Owner through governance.

---

## 1. Purpose and contract philosophy

The API is a durable boundary between ZiroPOS backend capabilities and clients such as web frontend, POS terminal, mobile applications, partner integrations, and future consumers.

The API must expose business intent rather than persistence structure; preserve tenant/store isolation and backend authority; keep domain lifecycle and ownership explicit; support controlled evolution; provide testable request, response, error, and retry semantics; avoid leaking internal implementation details; and support multiple business verticals without forcing identical workflows where semantics differ.

An API contract is not merely a controller method signature or generated OpenAPI file. It includes authentication, authorization, scope, validation, state transitions, side effects, consistency, errors, idempotency, pagination, compatibility, and observable behavior.

## 2. Authority and decision boundaries

Binding constraints from approved ZiroPOS governance:
- Backend is authoritative for identity, authorization, tenant/store scope, business rules, lifecycle transitions, pricing, financial values, payment/refund state, inventory, and audit.
- Client-supplied actor, tenant/store ownership, role, permission, capability, total, price, stock, and protected status are untrusted.
- API DTOs must not mirror or expose JPA entities or V9 SQL columns automatically.
- Role ≠ Permission ≠ Capability ≠ Business Policy ≠ User Assignment.
- API design follows the Modular Monolith; internal module contracts do not automatically require network APIs.
- Business Date, Calendar Date, Order, Payment, Refund, Cash, Shift, Fulfillment, and other lifecycles remain distinct.

### 2.1 Open decisions

| OAD | Topic | API consequence |
|---|---|---|
| OAD-001 | Tenant/store relationship | Preserve fail-closed scope; membership cardinality remains open |
| OAD-004 | Role assignment scope | Do not finalize assignment scopes or role semantics |
| OAD-018 | Breaking API changes | Compatibility window and migration policy require Owner decision |
| OAD-019 / OAD-027 | Audit/event contract | Critical audit principles apply; complete event contract remains open |
| OAD-023 | WebSocket/STOMP security | Realtime authentication and subscription authorization require an explicit approved contract |
| OAD-025 | Supervisor PIN lifecycle | Do not finalize PIN challenge, approval, lockout, or re-authentication API behavior |
| OAD-024 | Authorization model | Do not invent final role/permission taxonomy |
| OAD-028 | HTTP error mapping and stable error registry | Candidate mapping in §8 remains a proposal |
| OAD-029 | Fulfillment/kitchen status authority | Do not choose status derivation or manual override ownership |
| OAD-031 | Payment persistence baseline | V9 payment fields are not the final payment contract |
| OAD-035 | Financial finalization | Do not infer detailed financial-close API semantics |

If a feature requires an unresolved decision, identify the exact dependency and stop that affected decision. Do not block unrelated work that can preserve approved constraints.

## 3. API boundary and request flow

Target flow:

~~~text
HTTP / WebSocket / Integration Request
  → Transport and request-size checks
  → Authentication
  → Tenant / Store / Terminal scope resolution
  → Function, object, and property authorization
  → Request DTO parsing and validation
  → Application command/query
  → Domain policy and invariants
  → Transaction / persistence / provider adapter
  → Response DTO or accepted-command result
  → Correlation, audit, and operational telemetry
~~~

Controllers/adapters handle transport concerns and delegate use cases. They must not own complex business workflows. Domain/application services enforce invariants independently of whether a request originates from HTTP, a job, or an integration.

### 3.1 API surface inventory

Maintain an inventory for public unauthenticated endpoints, authenticated user/client endpoints, tenant/store-scoped endpoints, terminal/POS-session endpoints, privileged administration/support endpoints, partner/provider integrations, inbound webhooks, health/readiness/metrics/management endpoints, and WebSocket handshake/subscription/message contracts.

For each route record method, path, purpose, actor type, authentication, scope, capability, permission, request/response schema, side effects, error responses, idempotency, rate-limit class, audit class, consumers, and deprecation status.

Do not expose internal module operations as public HTTP APIs without a real consumer and contract need.

## 4. Resource naming and HTTP semantics

Recommended conventions:
- Use nouns for resource collections and stable resource identifiers.
- Use HTTP methods consistently for resource retrieval and safe updates.
- Represent business commands explicitly when they trigger domain transitions or side effects; do not disguise financial commands as generic field updates.
- Use consistent pluralization and predictable nested-resource semantics.
- Avoid exposing database table names, entity class names, or internal package names.
- Do not encode secrets or personal data in URL paths or query strings.
- Avoid endpoints that combine unrelated lifecycle transitions.

Reconcile route taxonomy against existing frontend consumers before migration.

## 5. Request contract

### 5.1 DTO allow-list

Use dedicated request DTOs for create/update/command operations. Do not bind client JSON directly to persistence entities.

Every DTO defines required/optional properties, type/format/range/precision/maximum length, null-vs-omitted-vs-empty semantics, enum behavior, nested-object and collection semantics, validation mapping, and server-derived properties prohibited from client input.

Never accept client authority over actor identity, tenant/store ownership, role/permission, approval result, financial totals, stock outcome, protected state, server timestamps, or audit metadata.

### 5.2 Validation layers

1. Transport: content type, body size, parseability, encoding.
2. DTO: required fields, shape, lengths, numeric bounds, precision, format, allowed values.
3. Authorization: actor, scope, resource, property, capability, permission.
4. Domain: lifecycle transitions, business invariants, pricing, payment, inventory, approval, concurrency.
5. Persistence: foreign keys, unique constraints, optimistic/pessimistic concurrency, transaction boundaries.

Passing DTO validation does not imply that a business operation is valid.

### 5.3 Monetary and quantity values

- Authoritative monetary calculations use decimal arithmetic, never binary floating-point.
- Define currency, scale, rounding mode, tax basis, discount order, and line-vs-order rounding in the owning pricing/payment specification before implementation.
- API values must not allow precision/scale that the domain contract cannot represent.
- Quantities require domain-appropriate sign and precision rules. Negative quantities are not an implicit reversal mechanism.
- Server calculates or validates totals from authoritative price snapshots and policy.
- Do not accept a client total as the amount to persist or charge.

Exact tax, service charge, discount, and rounding policy remains in the owning domain decision/specification.

### 5.4 Time and Business Date semantics

Do not use one ambiguous date field for distinct concepts. Where relevant, distinguish server-recorded/accepted instant, source/provider event instant, client-observed/offline occurrence time, Business Date attribution, Calendar Date/timezone, and domain lifecycle timestamps.

A client cannot self-assert that its timestamp is verified or override Store Business Date policy. Server receipt time and source event time remain distinguishable. Provider timestamps require provider-specific verification and trust semantics.

## 6. Response contract

Use explicit response DTOs. Expose only fields required by the caller and authorized for that caller.

Define stable resource ID/type, relevant state and lifecycle timestamps with explicit meaning, pagination metadata, authorized actions/links, version/ETag or concurrency token where optimistic concurrency is used, and correlation/request ID where appropriate.

Do not serialize persistence graphs; expose internal fields without a use case; expose credentials, tokens, secret configuration, raw payment credentials, or internal exception details; return success-shaped empty results for failed operations; or imply a payment/refund/settlement completed when only a request was accepted.

For asynchronous operations distinguish accepted, processing, succeeded, failed, and outcome-unknown states where appropriate. A transport timeout does not prove the business command failed.

## 7. Command and lifecycle contracts

Clients submit intent; backend validates and owns authoritative state transitions.

Examples include create order, add/change/remove order line, submit payment request, request refund, request void/cancellation, open/close cash session, record cash movement, approve protected action, adjust inventory, and update fulfillment/kitchen progress.

Each command specification must define:
1. Purpose and actor.
2. Tenant/store/terminal scope.
3. Capability and permission.
4. Preconditions and business invariants.
5. Accepted input and server-derived values.
6. Allowed source and target states.
7. Transaction boundary and side effects.
8. Idempotency and concurrency.
9. Response/result semantics.
10. Error conditions.
11. Audit/event evidence.
12. Retry and recovery behavior.

Do not combine Order Status, Payment Status, Refund Status, Fulfillment Status, Kitchen Status, Cash Session, Employee Shift, and Business Date into one status field or implicit transition. OAD-029 remains authoritative for unresolved fulfillment/kitchen ownership.

## 8. Error contract — proposed baseline

A stable error envelope should contain, where appropriate:

~~~json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "The requested operation conflicts with the current resource state.",
  "instance": "/api/...",
  "code": "ORDER_STATE_CONFLICT",
  "correlationId": "opaque-request-id",
  "timestamp": "2026-11-06T09:30:00Z",
  "fieldErrors": [
    { "field": "quantity", "code": "OUT_OF_RANGE", "message": "Quantity is invalid." }
  ]
}
~~~

This is illustrative, not a frozen wire contract. Adopt RFC 9457 Problem Details as the preferred conceptual foundation, with stable ZiroPOS extension fields, subject to compatibility review.

Candidate status mapping (OAD-028 remains OPEN):

| HTTP | Candidate use |
|---|---|
| 400 | Malformed syntax or structurally invalid input |
| 401 | Missing, invalid, expired, or revoked authentication |
| 403 | Authenticated actor lacks permission/scope/capability, unless concealment policy uses 404 |
| 404 | Resource absent or intentionally concealed |
| 409 | State, duplicate-command, idempotency-key reuse, or concurrency conflict |
| 422 | Syntactically valid request rejected by domain validation, if adopted consistently |
| 429 | Rate/abuse limit exceeded; include retry guidance when safe |
| 500 | Unexpected internal failure |
| 502/503/504 | Upstream/dependency or temporary availability failure where applicable |

Rules:
- Never return 200 for failed operations.
- Never expose stack traces, SQL, secrets, internal paths, or raw exception messages.
- Use stable machine-readable error codes; clients must not parse human-readable text.
- Field errors use safe field paths and stable codes.
- Correlation IDs are generated/validated by trusted middleware; do not blindly trust client values.
- Concealment behavior for forbidden resources must be consistent.
- Log unexpected errors with correlation context and redacted sensitive payloads.

OAD-028 must be accepted before this mapping and registry are treated as final product-wide.

## 9. Idempotency, retries, and concurrency

### 9.1 Where required

Idempotency is required where retries could repeat side effects, especially order creation/submission, payment initiation/capture/refund/void, cash movements/handovers, inventory posting/adjustments, inbound webhooks, and other money/stock-impacting commands.

### 9.2 Contract requirements

For each command define key format/length, scope (tenant, actor/client, operation, resource as appropriate), uniqueness, retention, request fingerprint/canonicalization, same-key/same-payload behavior, same-key/different-payload behavior, concurrent request behavior, replay response, timeout/unknown-outcome recovery, expiry, and cleanup.

Candidate baseline:
- Same key + same normalized request: return original result or stable in-progress outcome without repeating side effects.
- Same key + different fingerprint: reject with stable conflict/validation error.
- Concurrent same-key requests: only one execution owns the command; others observe the same durable result or in-progress state.
- A unique database constraint is often necessary but is not the complete idempotency protocol.
- Do not expire keys while retries could still duplicate financial/inventory effects; retention follows domain and provider retry windows.

Every mutable aggregate declares its concurrency strategy: optimistic version, row lock, atomic conditional update, unique constraint, serialized command, or justified alternative. Stale updates must not silently overwrite newer state.

Idempotency does not replace concurrency control, and concurrency control does not replace idempotency.

## 10. Pagination, filtering, sorting, and search

Collection endpoints are bounded and predictable. Define default/max page size, stable sort/tie-breaker, allowed filter/sort fields, cursor vs offset pagination, tenant/store scope before pagination, invalid-filter behavior, maximum date range, and query complexity controls.

Do not accept arbitrary property names, SQL fragments, unbounded result sizes, or unbounded date ranges. Do not leak existence/count information across scopes. Choose exact limits from workload and UX requirements, not arbitrary assumptions.

## 11. API versioning and compatibility — proposed approach

The mechanism remains subject to OAD-018 and frontend/deployment audit.

Candidate recommendation:
- Use an explicit major version in the URL path (for example /api/v1) for externally consumed HTTP APIs if multiple deployed clients or independent integrations require parallel contract lifetimes.
- Within a major version, prefer additive backward-compatible changes.
- Treat removal/rename, type or semantic change, enum narrowing, authorization tightening that breaks valid clients, and changed lifecycle behavior as potentially breaking.
- Do not version internal Java module interfaces as HTTP APIs; govern them through module contracts and tests.

Before a breaking change: inventory consumers; identify behavioral/data migration impact; publish deprecation guidance; define compatibility period where needed; add contract/regression tests; coordinate releases; measure old-version use; and record Owner approval where OAD-018 requires it.

Do not add a version prefix or migrate all endpoints until the Owner accepts the strategy and current consumers are mapped.

## 12. OpenAPI and contract documentation

OpenAPI documents server/base paths and version, authentication/security requirements, scopes and tenant/store/terminal context, request/response schemas, validation constraints/examples, error responses/codes, lifecycle commands, idempotency/replay, pagination/filter/sort, deprecation, and webhook expectations.

Keep OpenAPI synchronized with runtime behavior. Prefer explicit schemas over entity introspection. Do not expose internal entity schemas. Validate generated OpenAPI in CI where practical. Add contract tests for critical endpoints and compatibility-sensitive behavior.

Generated OpenAPI is not proof that authorization, tenant isolation, or side effects work correctly.

## 13. Webhooks and external integrations

Inbound webhooks:
- verify provider signature using provider-prescribed raw-body and canonical URL rules;
- reject invalid signatures and unsupported events safely;
- deduplicate provider event IDs;
- tolerate retries and out-of-order delivery;
- persist durable receipt/processing state before acknowledging when required;
- map provider account/location to configured ZiroPOS tenant/store mapping;
- never trust webhook tenant/store fields without validating provider mapping;
- record provider event ID, receipt time, verified source, outcome, and correlation.

Outbound calls use explicit provider adapters and scoped credentials, bounded timeouts/retries, idempotency, safe error mapping, SSRF controls, and reconciliation for uncertain payment outcomes.

Provider-specific signatures, event ordering, retry windows, and API versioning come from official documentation for the exact provider/version.

## 14. Frontend and client governance

For every API change record frontend service/hook/page and terminal/mobile consumers, request/response changes, enum/state transition impact, authorization/capability visibility, error/retry behavior, loading/in-progress/unknown outcome behavior, rollout, compatibility, and rollback.

Frontend may provide provisional display calculations and UX. It is not authority for permission, tenant/store scope, prices, totals, status, or payment success.

Do not rename fields, change enum values, alter error semantics, or tighten scope without consumer review and compatibility analysis.

## 15. Observability and privacy

Requests should have traceable correlation context. Logs record route/template, method, status, duration, actor class, safe tenant/store context, and outcome without secrets or full sensitive payloads.

Do not log credentials, tokens, payment-card data, passwords, PINs, or unnecessary personal data. Audit events are not generic logs; follow the security/audit baseline and owning domain specification. Protect diagnostics.

## 16. Implementation and release gates

Before implementation identify current behavior and consumers; owner-approved requirement; actor/scope/capability/permission/business policy; request/response/error schemas; side effects/transaction/idempotency/concurrency/audit; unresolved OADs; and positive, negative, boundary, replay, concurrency, and cross-scope tests.

Before release:
- [ ] Route/method and purpose are inventoried.
- [ ] Request/response DTOs and null/omitted/collection semantics are explicit.
- [ ] Authentication and function/object/property authorization are enforced.
- [ ] Tenant/store scope is enforced for reads and writes.
- [ ] Input validation and domain invariants are tested.
- [ ] Error mapping is documented and tested.
- [ ] Idempotency/concurrency are tested for side-effecting commands.
- [ ] Audit evidence and actor attribution are correct where required.
- [ ] OpenAPI matches runtime behavior.
- [ ] Frontend/integration consumers are identified.
- [ ] Compatibility/deprecation is addressed.
- [ ] No secrets/sensitive data leak through responses or logs.
- [ ] Relevant build, integration, security, and contract tests pass.
- [ ] Residual risks and unverified claims are reported.

Use evidence labels precisely: VERIFIED, PARTIALLY VERIFIED, UNVERIFIED, INFERRED, and PROPOSED. A written contract or mocked test does not prove implementation behavior.

## 17. Roadmap alignment

| Phase | API contract focus |
|---|---|
| 2 Tenant / Store Foundation | Trusted scope context and scoped resource access |
| 3 Identity & Account Lifecycle | Login, activation, recovery, access/refresh lifecycle |
| 4 Authorization & Capability | Permission/capability-aware operations |
| 5 Business Profile & Configuration | Scoped configuration and entitlement |
| 6–8 Operational lifecycles | Explicit commands, actor/scope, time and lifecycle semantics |
| 9 Catalog | Stable catalog read/write contracts |
| 10 Order Core | Order commands, line operations, lifecycle, idempotency, concurrency |
| 11 Pricing | Authoritative price/discount/tax/rounding snapshots |
| 12 Payment | Multi-payment foundation, attempts, provider references and retries |
| 13 Refund/Void | Separate linked refund/reversal commands and lifecycle |
| 14–17 Domain verticals | Domain-specific contracts without forcing identical workflows |
| 18 Audit/Events | Audit/event contracts and reliable delivery |
| 19 API Contract Stabilization | Consolidated external contract, error registry, compatibility, OpenAPI |
| 22 Frontend Integration | Consumer migration and end-to-end workflows |

This mapping supports roadmap v1.2; it does not create new phase gates or reorder work.

## 18. External references and industry patterns

External references inform design but do not become ZiroPOS policy automatically.

1. Square API Reference: https://developer.squareup.com/reference/square
2. Square idempotency: https://developer.squareup.com/docs/build-basics/common-api-patterns/idempotency
3. Square webhook overview and retry/deduplication: https://developer.squareup.com/docs/webhooks/overview
4. Square webhook signature validation: https://developer.squareup.com/docs/webhooks/step3validate
5. Toast Developer Guide: https://doc.toasttab.com/doc/devguide/index.html
6. Toast authentication and restaurant access: https://doc.toasttab.com/doc/devguide/authentication.html
7. Toast API reference: https://doc.toasttab.com/openapi/
8. Stripe idempotent requests: https://docs.stripe.com/api/idempotent_requests
9. OWASP API Security Top 10 (2023): https://owasp.org/API-Security/editions/2023/en/0x11-t10/
10. RFC 9457 — Problem Details for HTTP APIs: https://www.rfc-editor.org/rfc/rfc9457

Adaptation:
- Square idempotency demonstrates safe retries for payment/order-like mutations; ZiroPOS defines its own scope, persistence, replay, and concurrency semantics.
- Square webhook documentation accounts for duplicate delivery, retries, and signature verification. ZiroPOS must implement provider-specific verification and durable deduplication.
- Toast API scopes and explicit restaurant context are useful integration-scope examples, not a mandate for ZiroPOS internal user authentication.
- Stripe idempotency is a payment API pattern, not a substitute for ZiroPOS transaction/domain invariants.
- OWASP informs threat review; RFC 9457 informs error representation. Neither closes OAD-028 or OAD-018.

## 19. V9 schema is not the API contract

db/v9/ziropos_v9_schema.sql is the Owner-confirmed V9 fresh-install schema artifact, not an API specification. DTOs must not expose database entities or mirror SQL columns automatically.

Clients must not control store_id, actor IDs, role, payment status, fulfillment status, price snapshots, or other server-authoritative fields merely because related columns exist in V9. Map commands to approved domain behavior and derive response contracts from accepted API semantics.

## 20. Implementation-facing API engineering baseline

This section turns the strategy above into a review checklist for new HTTP adapters. It does not freeze endpoint-specific semantics or close OAD-018/OAD-028.

### 20.1 Controller and DTO rules

- Controllers are transport adapters: parse, validate transport input, resolve authenticated context through approved adapters, invoke one application use case, and map its result.
- Controllers must not contain multi-step domain workflows, direct repository calls, cross-module entity access, or authorization decisions based only on client-supplied identifiers.
- Use separate request and response DTOs. Do not reuse JPA entities, domain aggregates, or persistence projections as wire models.
- Use explicit allow-lists for writable properties. Unknown fields should be handled consistently and documented; never silently bind protected fields.
- Avoid exposing internal enum names or implementation class names as a public compatibility promise unless explicitly approved.
- Keep DTO constructors/mappers deterministic and free of persistence or remote I/O.

### 20.2 Validation and serialization

- Validate syntax/shape at the transport boundary and enforce business invariants again in the owning application/domain layer.
- Define maximum request sizes, collection sizes, string lengths, decimal precision, and pagination bounds.
- Distinguish omitted, explicit null, and empty values for partial updates; do not let serializer defaults accidentally define business behavior.
- Use explicit timezone/instant formats and documented currency/quantity representations.
- Do not serialize lazy relationships, bidirectional object graphs, stack traces, internal exception messages, credentials, or secrets.
- Return a stable error code and safe message; log internal diagnostics with correlation context rather than exposing them.

### 20.3 Pagination, filtering, and sorting

- Every collection endpoint must have bounded result sizes.
- Define default and maximum page size, stable sort order, allowed sort fields, and filter semantics.
- Never pass arbitrary client sort/property names directly into persistence query construction.
- Cursor pagination is preferred for large or frequently changing collections when stable cursor semantics are available; offset pagination may be used for bounded administrative views.
- Include total counts only when required and operationally acceptable; do not compute expensive counts by default.

### 20.4 Authentication, authorization, and scope

- Authentication identifies the principal; it does not grant access to every tenant, store, or resource.
- Resolve tenant/store scope from authenticated, server-validated context and explicit membership/assignment rules, not from an untrusted body field.
- Enforce function-level and object-level authorization in the owning application use case. Apply property-level allow-lists to prevent mass assignment.
- Fail closed when required authorization or scope data cannot be loaded.
- Do not reveal whether a resource exists outside the caller's permitted scope unless an approved policy explicitly allows it.
- Support access, privileged approvals, MFA, and realtime authorization remain governed by their respective OADs.

### 20.5 API review checklist

A new endpoint is not ready for implementation review until its specification identifies:
1. Consumer and business purpose.
2. Owning module and application use case.
3. Actor, authentication method, tenant/store scope, and authorization requirements.
4. Request/response schemas and writable-field allow-list.
5. Validation, pagination, filtering, and sorting rules.
6. Side effects, transaction boundaries, idempotency, and concurrency behavior.
7. Stable success and failure outcomes, including retry guidance.
8. Audit/event requirements and sensitive-data classification.
9. OpenAPI documentation and contract tests.
10. Compatibility and deprecation impact.

**Verification status:** standards/checklist only. Existing endpoints have not been audited or certified against this section.

## 21. Official standards and security alignment

The canonical HTTP API contract is aligned with:
- OpenAPI Specification: https://spec.openapis.org/oas/latest.html
- RFC 9457 Problem Details: https://www.rfc-editor.org/rfc/rfc9457.html
- OWASP API Security Top 10: https://owasp.org/www-project-api-security/

Implementation requirements:
1. Publish a machine-readable OpenAPI description for implemented client-facing HTTP APIs and verify that examples and schemas match runtime behavior.
2. Use RFC 9457 as the proposed standard error representation where appropriate. Preserve actual HTTP status semantics; do not put stack traces, SQL, secrets, internal class names, or cross-tenant details in problem responses.
3. Test object-level authorization for every endpoint that operates on client-supplied resource identifiers.
4. Test property-level authorization for sensitive request and response fields, and function-level authorization for privileged operations.
5. Keep HTTP APIs distinct from in-process module APIs, WebSocket/STOMP, and third-party webhook contracts; each surface requires its own security and compatibility review.
6. OpenAPI completeness is not evidence that authorization, business invariants, or tenant isolation are correct.

The OpenAPI document version used by generated artifacts must be pinned and reviewed; the latest online specification must not silently change a released API contract.

## 22. Standards-based API acceptance criteria

This section pins external contract references and turns them into reviewable API acceptance criteria. It does not close OAD-018 or OAD-028, nor claim current endpoints comply.

**Reference baseline**
- [OpenAPI Specification 3.2.1](https://spec.openapis.org/oas/v3.2.1.html): canonical description format for externally observable HTTP interfaces.
- [RFC 9457 — Problem Details for HTTP APIs](https://datatracker.ietf.org/doc/html/rfc9457): baseline model for machine-readable HTTP error details.
- [OWASP API Security Top 10 (2023)](https://owasp.org/API-Security/editions/2023/en/0x11-t10/): API abuse threat taxonomy.
- [OWASP ASVS 5.0.0](https://asvs.owasp.org/): testable application-security requirements; select and record a risk-appropriate verification scope before claiming conformance.

**API acceptance criteria**
1. Every externally consumed operation is represented in OpenAPI with method, path, purpose, request/response schema, success/error responses, and security requirements. CI validates it with the selected OpenAPI 3.2.1-compatible toolchain.
2. Every operation using a caller-supplied object identifier performs object-level authorization against the authenticated actor and resolved tenant/store scope (OWASP API1). Tests cover cross-tenant/store reads and mutations.
3. Function-level and property-level authorization are explicit. Tests attempt privileged operations through lower-privilege actors and writes to server-owned properties (OWASP API3/API5).
4. Authentication/session failures, authorization denials, throttling, and sensitive business-flow abuse are tested; API resource limits are bounded (OWASP API2/API4/API6).
5. Errors follow the accepted RFC 9457-compatible envelope, carry stable application error codes where appropriate, and exclude stack traces, SQL, secrets, and sensitive tenant data. Field extensions and status mapping remain subject to OAD-028.
6. Idempotency, duplicate handling, and retry semantics are documented and tested for money- or inventory-impacting commands, including timeout/unknown-outcome behavior.
7. OpenAPI security declarations describe transport authentication only; they do not replace tenant isolation, resource authorization, or service-layer enforcement.
8. API descriptions and examples use synthetic data and do not expose credentials, production identifiers, or internal persistence models.
9. Breaking changes are assessed against actual consumers and remain governed by OAD-018; schema compatibility does not guarantee behavioral compatibility.
10. API review evidence links OpenAPI validation, contract tests, authorization-negative tests, and affected OADs. A valid OpenAPI file alone is not evidence of secure runtime behavior.

**Compatibility note:** OpenAPI 3.2.1 is the current published specification identified by the official catalogue at this revision. Confirm generator, validator, Spring integration, and SDK compatibility before pinning a toolchain; do not claim 3.2.1 validation if the selected tooling supports only an earlier version.

## 23. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-11-06 | Expanded API strategy into implementation-oriented specification; documented OAD boundaries, request/response/error semantics, idempotency, compatibility, OpenAPI, webhook, frontend, evidence, and vendor references | Superseded |
| 1.1 | 2026-11-06 | Added explicit OAD-023 realtime API and OAD-025 supervisor PIN lifecycle decision boundaries | Superseded |
| 1.2 | 2026-11-30 | Added implementation-facing controller, DTO, validation, serialization, pagination, authorization, and endpoint review standards without closing OADs | PROPOSED |
| 1.3 | 2026-11-30 | Added official OpenAPI, RFC 9457, and OWASP API security alignment and verification requirements | Superseded |
| 1.4 | 2026-12-01 | Added version-pinned API acceptance criteria for OpenAPI, RFC 9457, OWASP API risks, authorization, idempotency, and evidence; OADs remain open | Prior revision |
| 1.5 | 2026-12-02 | Documented interim nested order shift and actor serialization containment; standalone shift response contract remains unchanged | Prior revision |
| 1.6 | 2026-12-03 | Added evidence status from ZP-REBUILD-035: legacy API surface inventory and verified DTO, validation, pagination, and OpenAPI security gaps; target rules remain proposed | PROPOSED |


## 21. Legacy order entity serialization containment status

The legacy order controller still returns JPA entities directly; this is not the target API architecture. As an interim fail-closed containment, nested order shift serialization excludes cash balances, sales/expense totals, variance, store metadata, and nested shift-user relations. Nested order actor summaries exclude email, phone, account status, and account-security metadata. This containment is deliberately scoped to relations serialized through `OrderEntity`; standalone shift endpoint serialization is not changed by this patch. These annotations reduce known exposure but do not replace explicit response DTOs or role-aware property authorization.

The remaining migration must inventory all order endpoints and their consumers, define stable response DTOs, and verify each role/scope contract without silently removing required business fields. This containment does not approve a new public API contract or close OAD-018/OAD-024.


## 24. Legacy API contract audit evidence status

The read-only audit in `docs/rebuild/33_API_CONTRACT_SURFACE_SOURCE_AUDIT.md` inventories the legacy controller surface and verifies gaps in explicit request/response DTO boundaries, transport validation, bounded collection pagination, and operation-level OpenAPI security declarations. The audit does not certify runtime behavior or replace endpoint-consumer compatibility analysis.

The source findings are recorded as GAP-064–GAP-067 in the current implementation gap register. They remain discovery evidence, not approval to change the legacy API. OAD-018 and OAD-028 remain OPEN. Any remediation must preserve the existing client contract until consumer impact and migration policy are approved, and must be implemented in the new POS runtime through the approved module/application contracts rather than extending legacy persistence coupling.
