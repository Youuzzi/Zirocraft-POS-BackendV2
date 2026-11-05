# ZiroPOS --- API Contract Strategy

**Document ID:** ZP-ARCH-006\
**Status:** PROPOSED --- Validate against current API and frontend usage

------------------------------------------------------------------------

## 1. Purpose

This document defines how backend APIs evolve while internal modules and
domain models are refactored. It protects frontend integration and
prevents persistence entities from becoming accidental public contracts.

## 2. API boundary

Target request flow:

``` text
HTTP Request
  → Authentication / Scope Resolution
  → API Controller
  → Request Validation
  → Application Use Case
  → Domain Rules
  → Persistence / External Adapters
  → Response DTO
```

Controllers should translate transport concerns and delegate use cases.
They should not own complex business workflows.

## 3. Request and response rules

1.  Use explicit request DTOs.
2.  Do not accept unrestricted JPA entities as request bodies.
3.  Never trust client-supplied actor identity, tenant scope, store
    scope, permission, financial total, or authoritative status.
4.  Validate required fields, ranges, precision, and format at the API
    boundary.
5.  Revalidate domain invariants in the application/domain layer.
6.  Return explicit response DTOs; avoid serializing persistence graphs.
7.  Avoid exposing internal entity relationships.
8.  Define null, omitted, empty, and deletion semantics explicitly.
9.  Use stable identifiers and predictable pagination/filter semantics.

10. Do not treat a client-supplied timestamp as authoritative business-event time by default. The server records its own accepted/receipt instant; verified provider timestamps and validated offline occurrence evidence require explicit source-specific contracts.
11. When a command produces multiple domain events, each event must have a distinct stable identity and event-specific timestamp semantics. Do not infer Payment, Refund, Cash, Inventory, or fulfillment event time from the parent Order timestamp.
12. Expose event timestamps and Business Date attribution as separate response concepts where relevant. Do not expose one ambiguous `date` field that clients may mistake for all lifecycle or accounting dates.

## 4. Error contract

Define a consistent error response containing, where appropriate: -
Stable error code. - Human-readable message safe for clients. - Field
validation errors. - Correlation/request ID. - Timestamp. - Optional
safe details.

Do not expose stack traces, SQL, secrets, tokens, or internal
infrastructure details.

HTTP status semantics must be consistent: - `400` for malformed or
invalid request input. - `401` for missing/invalid authentication. -
`403` for authenticated but unauthorized operations. - `404` when the
resource is absent or intentionally concealed according to security
policy. - `409` for state conflicts, duplicate/idempotency conflicts, or
concurrency conflicts where appropriate. - `422` may be used for
semantically invalid commands if adopted consistently. - `500` for
unexpected server failures.

The exact status mapping must be standardized and tested; the list above
is a design proposal, not a claim about current behavior.

## 5. API lifecycle and state transitions

Clients should submit commands, not dictate authoritative state.

Examples: - Create order. - Add/update/remove order line through
explicit semantics. - Request payment. - Request refund. - Open/close a
cash session. - Approve a discount or adjustment.

The server validates whether the transition is allowed. A client must
not be able to set `COMPLETED`, `REFUNDED`, or another protected state
simply by sending it in JSON.

## 6. Update semantics

For collection updates, document whether the request means: - Full
replacement. - Partial patch. - Additive update. - Explicit line-level
operations.

Omitted collection items must not be silently interpreted as deleted or
retained without a clear contract. For orders, explicit line commands
are generally safer than ambiguous full-cart replacement once
lifecycle/financial rules become complex.

## 7. Idempotency and concurrency

For commands that may be retried: - Define idempotency key scope. -
Define uniqueness constraints. - Define same-key/same-payload
behavior. - Define same-key/different-payload behavior. - Define
response replay behavior. - Define key expiry/retention. - Test
concurrent duplicate requests.

A database unique constraint alone does not define the complete API
behavior.

For event-producing commands, idempotency must be scoped to the domain event/command identity, not merely the parent aggregate. Retrying a payment, refund, cash movement, or inventory posting must not create a second business event or a second Business Date attribution. The same idempotent result must be returned or safely replayed according to the command contract.

If an API accepts an external/provider event timestamp or offline device-claimed timestamp, the contract must identify its source and validation status. A caller must not be allowed to submit a timestamp and thereby self-assert that it is verified or override the Store's Business Date policy.

## 8. Versioning and compatibility

Prefer additive, backward-compatible changes where practical.

For breaking changes: 1. Identify all consumers. 2. Publish migration
guidance. 3. Support a compatibility window if required. 4. Add contract
tests. 5. Coordinate frontend release. 6. Remove old behavior only after
usage and deployment evidence supports it.

Versioning strategy (URL, header, or another approach) remains an open
decision until current client requirements are audited.

## 9. OpenAPI

OpenAPI should describe: - Authentication requirements. - Tenant/store
scope behavior. - Request/response schemas. - Validation rules. - Error
responses. - State transition semantics. - Idempotency behavior. -
Pagination and filtering. - Deprecated endpoints.

Generated documentation must match actual runtime behavior and tests.

## 10. Frontend contract governance

For every API change, record: - Frontend service/hook/page consumers. -
Request and response impact. - State management impact. - Error handling
impact. - Permission/capability display impact. - Rollout and
compatibility requirements.

Do not change backend field names or enum values without checking
frontend usage and serialization behavior.

## 11. API release gate

An API change is ready when: - Request/response semantics are
documented. - Validation and authorization are tested. - Error mapping
is tested. - Tenant/store scope is tested. - Idempotency/concurrency is
tested when relevant. - OpenAPI is updated. - Frontend consumers are
identified. - Backward compatibility or migration plan is approved.


## 10. V9 schema is not the API contract

`db/v9/ziropos_v9_schema.sql` is the owner-confirmed persistence
baseline. API request/response DTOs must not expose database entities
or mirror SQL columns automatically. In particular, clients must not
control `store_id`, actor IDs, role, payment status, fulfillment status,
price snapshots, or other server-authoritative fields merely because
related columns exist in V9. Map commands to domain behavior and derive
response contracts from approved API semantics.
