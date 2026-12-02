# HTTP Error Mapping and API Versioning Source Audit

**Document ID:** ZP-REBUILD-034  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — OAD-018 and OAD-028 remain open  
**Baseline commit:** `9b9d2d857fd7887135741e41043d7ba8047c53c2`  
**Related:** OAD-018, OAD-028; GAP-062–GAP-063

## 1. Purpose and evidence boundary

This audit compares the implemented HTTP error paths and version prefix with the proposed API contract in `docs/architecture/06_API_CONTRACT_STRATEGY.md`. It inspects `GlobalExceptionHandler`, `ApiErrorResponse`, exception types, SecurityConfig, TenantFilter, JwtRequestFilter, representative controllers, application context-path configuration, and the relevant unit/integration tests.

This is an inventory of current behavior, not approval of RFC 9457 adoption, a stable error-code registry, HTTP status semantics, API versioning strategy, or compatibility window. OAD-018 and OAD-028 remain open. No runtime, API, client, or schema behavior is changed.

## 2. Current error response contract

`ApiErrorResponse` serializes these fields: `statusCode`, `message`, `path`, optional `details`, and `timestamp`. It has no stable machine-readable `code`, no correlation/request identifier, and no RFC 9457 `type`, `title`, `instance` or standard `status` field. Timestamp is produced from `LocalDateTime.now()` using ISO_LOCAL_DATE_TIME, without an offset or UTC guarantee.

The global advice currently implements:

| Exception/path | HTTP status | Current response behavior |
|---|---:|---|
| `MethodArgumentNotValidException` | 400 | Generic validation message plus `details` map keyed by field |
| `HttpMessageNotReadableException`, type mismatch, missing parameter | 400 | Generic malformed-request message |
| `BusinessException` | 400 | Exposes the exception's user-facing message for every business failure |
| `ResponseStatusException` | Supplied status | Exposes `getReason()` directly |
| MVC `AccessDeniedException` | 403 | Generic access-denied message |
| `NoResourceFoundException` | 404 | Generic endpoint-not-found message |
| Other RuntimeException / Exception | 500 | Generic client message; exception details are logged server-side |

The explicit generic 500 response avoids returning exception text through the advice. However, this does not guarantee all failures pass through the advice.

## 3. Status mapping inconsistencies

### 3.1 Business failures

`BusinessException` is universally mapped to 400. Existing integration tests explicitly assert 400 for an unknown shift, unknown order, and unknown recipe product. The OAD register already records the verified mismatch: not-found and already-paid business failures are also mapped to 400. Category deletion instead catches BusinessException and converts it to 404. Thus equivalent not-found semantics vary by call path.

The proposed API strategy §8 distinguishes 404 for absent/concealed resources and 409 for state, duplicate-command, idempotency-key and concurrency conflicts. Those semantics remain proposed and cannot be applied globally without classifying current BusinessException call sites and consumer impact.

### 3.2 Authentication and authorization outside MVC advice

`JwtRequestFilter` catches invalid/expired token exceptions, leaves the SecurityContext unauthenticated, and continues the filter chain. `TenantFilter` directly invokes `response.sendError(401/403, ...)` for missing/invalid Store scope. `SecurityConfig` does not configure a custom `AuthenticationEntryPoint` or `AccessDeniedHandler`.

The `@RestControllerAdvice` handler for AccessDeniedException therefore does not establish one uniform response envelope for every Spring Security filter-chain rejection. Filter-chain errors may be rendered by Spring Security/container handling rather than `ApiErrorResponse`. Existing role integration tests often accept either 401 or 403, so they do not establish a single stable distinction for all unauthorized cases.

### 3.3 Reason/message leakage

`ResponseStatusException` is serialized with its reason verbatim. Two inspected controller paths construct reasons from caught exception messages:
- `CategoryController.addCategory` appends `JsonProcessingException.getMessage()` to a 400 reason.
- `UserController.registerUser` catches any Exception and appends `e.getMessage()` to a 400 reason.

The latter also collapses unexpected failures into a client error. These paths can expose parser, persistence, or internal diagnostic details despite the generic RuntimeException handler. `UserController.deleteUser` also catches broad Exception and maps it to 404, potentially misclassifying non-not-found failures.

This is a source-level exposure risk; the audit does not claim every exception message contains a secret or that a particular exploit was reproduced.

## 4. Validation and tests

The handler has focused unit tests for generic 500 redaction and BusinessException-to-400 behavior. Integration tests cover selected unknown-resource/business cases, malformed JSON, and wrong path type. They encode current legacy 400 behavior rather than a future stable registry.

Validation is not uniformly applied at the inspected controller boundary: `@Valid` is present on selected Order and Recipe requests, while the inspected User registration request has no `@Valid`. No evidence was found in the inspected tests for a complete matrix covering:
- stable error codes and correlation IDs across MVC, Security filters, and tenant-scope filters;
- consistent 400/401/403/404/409 semantics across equivalent outcomes;
- sanitization of exception-derived `ResponseStatusException` reasons;
- validation field-code stability and timestamp timezone semantics;
- unexpected persistence/serialization failures remaining generic 500;
- error-envelope compatibility across existing frontend consumers.

## 5. API versioning and compatibility evidence

`application.properties` configures `server.servlet.context-path=/api/v1.0`. Controller mappings themselves are unversioned (for example `/orders`, `/login`, `/admin/users`), so the effective HTTP base path currently carries a version-like prefix at the servlet context level.

OAD-018 remains unresolved: it asks which versioning mechanism and client coexistence policy the product will use. The existing prefix proves a current deployment path, not an accepted long-term strategy. The inspected source/docs do not establish:
- whether `v1.0` is intended as major, minor, or product-specific version semantics;
- whether multiple versions may coexist or how long old clients remain supported;
- deprecation notice, sunset, migration, or compatibility-window policy;
- contract tests preventing accidental path/response breaking changes;
- a canonical OpenAPI artifact and CI check that pins the currently deployed versioned surface.

Do not infer that OAD-018 is closed merely because a context path contains `v1.0`.

## 6. Findings

- **GAP-062 (P1): Stable and consistent HTTP error contract.** Error response has no stable code/correlation ID; business failures are broadly mapped to 400; security filter failures may bypass the advice envelope; exception-derived ResponseStatusException reasons can expose internal details and broad catches misclassify failures.
- **GAP-063 (P1): API version compatibility governance.** A `/api/v1.0` context path exists, but OAD-018's version meaning, coexistence, deprecation, compatibility window and contract-test policy are not established.

## 7. Decision and migration boundaries

Before changing runtime behavior, the owner-approved decisions must classify business error families and concealment rules; distinguish authentication from authorization failures; choose stable codes and safe field-error semantics; decide whether/how RFC 9457 applies; define correlation ID generation/propagation; and approve compatibility behavior for existing clients.

OAD-018 and OAD-028 remain OPEN. The recommendation in architecture document 06 §8 is not owner approval. No error status, envelope, code, timestamp, correlation, API version, deprecation, or compatibility behavior is authorized by this audit.

## 8. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-02 | Initial read-only source audit of HTTP error mapping, filter-chain failures, reason leakage, validation coverage and API version prefix | READ-ONLY |
