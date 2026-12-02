# API Contract Surface Source Audit

**Document ID:** ZP-REBUILD-035  
**Version:** 1.0  
**Date:** 2026-12-03  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — OAD-018 and OAD-028 remain OPEN  
**Baseline commit:** `1dd8fa4ad4611fc28d9c5ac61cee3384b35d9852`  
**Related:** ZP-ARCH-006, GAP-064–GAP-067; OAD-018, OAD-024, OAD-028, OAD-027

## 1. Purpose and evidence boundary

This audit inventories the HTTP controller surface in the legacy `com.zirocraft.billingsoftware` namespace and compares observed request/response shapes, validation, collection behavior, and OpenAPI security metadata with the proposed API engineering baseline in `docs/architecture/06_API_CONTRACT_STRATEGY.md`.

The repository's isolated `com.zirocraft.pos` namespace remains a foundation rather than the active packaged HTTP runtime. The Maven Spring Boot plugin still names `com.zirocraft.billingsoftware.BillingsoftwareApplication` as the packaged main class. Findings below therefore describe the legacy HTTP surface only; they do not certify the future POS API.

Evidence is source-level. No endpoint was invoked against a running server, no generated OpenAPI JSON was captured, and no client compatibility test was run. This audit does not approve endpoint removal, payload changes, role changes, status semantics, versioning, or a replacement API contract.

## 2. Controller and operation inventory

The inspected controller tree contains ten `@RestController` classes and the following HTTP operations. The effective deployment context path is `/api/v1.0`; controller mappings below are relative to that context path.

| Controller | Operations | Observed contract shape |
|---|---|---|
| Authentication | `POST /login`, `POST /login/select-store`, `POST /refresh`, `POST /logout` | Typed response DTOs for login/session issuance; refresh/logout accept `Map<String,String>`; request parameters do not consistently activate declared Bean Validation |
| Orders | `POST /orders/create`, `PUT /orders/update/{orderId}`, `GET /orders/pending`, `POST /orders/pay/{orderId}`, `GET /orders/recent`, `GET /orders/summary`, `GET /orders/search`, `GET /orders/top-products`, `DELETE /orders/void/{orderId}`, `PUT /orders/{orderId}/items/{itemId}/kitchen-status`, `PUT /orders/{orderId}/fulfillment-status` | Mix of entity responses, DTO response, unpaged lists, paged response, query-string commands, and typed `OrderRequest` |
| Shifts | `GET /shifts/current/{userId}`, `POST /shifts/open`, `POST /shifts/expense`, `POST /shifts/close`, `GET /shifts/history`, `GET /shifts/expenses/all` | Entity responses and untyped `Map<String,Object>` command bodies; unpaged collections |
| Items | `GET /items`, `POST /admin/items`, `PUT /admin/items/{itemId}`, `DELETE /admin/items/{itemId}` | DTO responses; paged list; multipart JSON-string/file requests |
| Categories | `GET /categories`, `POST /admin/categories`, `DELETE /admin/categories/{categoryId}` | DTO responses; unpaged list; multipart JSON-string/file request |
| Recipes | `POST /admin/recipes`, `GET /admin/recipes/item/{itemId}` | Typed request and response DTOs; unpaged list |
| Users | `POST /admin/users/register`, `GET /admin/users`, `DELETE /admin/users/{id}` | DTO responses and paged list; registration request has validation constraints but controller does not activate `@Valid` |
| Settings | `GET /admin/settings`, `PUT /admin/settings` | Direct `SettingEntity` response and request |
| Audit | `GET /admin/audit-logs` | Direct `AuditLogEntity` list; unpaged |
| Deprecated ingredients | `POST /admin/ingredients`, `GET /admin/ingredients` | Deprecated POST currently throws `UnsupportedOperationException`; GET returns paged DTO response |

The inventory is based on all ten controller source files in the inspected tree. It does not include static resources, actuator endpoints, or framework-generated documentation endpoints.

## 3. Request and response DTO boundary

### 3.1 Verified explicit DTO use

The legacy code does use request/response DTOs in several places, including `OrderRequest`, `RecipeMapRequest`, `ItemRequest`/`ItemResponse`, `CategoryRequest`/`CategoryResponse`, and `UserRequest`/`UserResponse`. This is partial evidence of a DTO pattern, not a consistent boundary.

### 3.2 Direct persistence-model transport

The following controller operations expose or accept persistence entities directly:

- `OrderController`: checkout, update, pending orders, payment, recent orders, search, and fulfillment status return `OrderEntity` or `OrderItemEntity` in observed method signatures; summary and top-products use DTOs, while void returns a string.
- `ShiftController`: current/open/close/history return `ShiftEntity`; expense creation/list returns `ExpenseEntity`.
- `SettingController`: GET and PUT use `SettingEntity` directly.
- `AuditController`: GET returns `List<AuditLogEntity>`.

Some nested order entity fields have interim Jackson exclusions documented in architecture strategy §21. That containment is scoped to selected nested relations and does not establish a complete endpoint-specific property allow-list, standalone Shift/Audit DTO boundary, or stable public schema.

### 3.3 Generic map request bodies

Generic maps are used for refresh/logout token payloads and Shift open/expense/close commands. The Shift controller reads values by string key and converts them at runtime. This leaves required-field, type, range, precision, unknown-field, and writable-property semantics outside a typed request schema. The audit does not claim every malformed value succeeds; it records the absence of a consistent typed contract at the controller boundary.

These observations support GAP-064 (explicit DTO boundary). They do not authorize a global serialization change or a direct replacement of legacy responses without consumer analysis.

## 4. Request validation evidence

The inspected DTOs contain Bean Validation constraints. For example, `AuthRequest` declares `@NotBlank` and `@Email`; `UserRequest` declares required name/email/password/role constraints; `OrderRequest` and `RecipeMapRequest` contain nested validation constraints.

Controller activation is inconsistent:

- `OrderController` checkout/update parameters use `@Valid`.
- `RecipeController` save uses `@Valid`.
- `AuthController.login` receives `AuthRequest` without `@Valid`.
- `UserController.registerUser` receives `UserRequest` without `@Valid`.
- `AuthController.selectStore` and refresh/logout use request DTO/map structures without a consistent validation boundary.
- Shift commands use generic maps rather than typed validated request models.
- Multipart Item/Category endpoints parse JSON strings manually; complete constraint activation and file metadata/size/content validation are not established by this controller inspection.

Thus DTO annotations alone do not prove that constraints execute for every HTTP request. GAP-065 records the transport validation inconsistency. The audit does not prescribe exact validation messages or business rules.

## 5. Collection and pagination evidence

Four paginated list endpoints expose `page` and `size` request parameters with defaults: Items (50), Users (50), deprecated Ingredients (100), and Orders recent history (5). The Item and User services construct Spring Data `PageRequest.of(page, size)` directly from caller values. No shared maximum page-size policy or controller-level upper bound was found in the inspected paths.

Other collection operations return unpaged lists, including pending/search orders, categories, shift history, expenses, recipe lines, and audit logs. The source does not establish a common maximum result count, stable sort contract, cursor contract, or documented filtering/sorting semantics for these collections.

A paginated response wrapper exists with content, total counts, current page, page size, and navigation booleans. Its existence does not impose maximum sizes or stable ordering on each endpoint. Invalid negative page/zero size may be rejected by Spring Data, but no consistent client-facing boundary contract was found; oversized positive values are not capped in the inspected service calls.

These findings support GAP-066. This audit does not assume every collection is expected to be paginated identically; bounded behavior must be selected per use case.

## 6. OpenAPI and transport-security declaration

`OpenAPIConfig` declares HTTP bearer JWT scheme `bearerAuth` and adds it as a document-level/global `SecurityRequirement`. No operation-specific `@SecurityRequirement` override was found in the controller source.

At the same time, `SecurityConfig` explicitly permits these routes without an access-token bearer requirement: `/login`, `/login/select-store`, `/refresh`, `/logout`, and `/uploads/**`. These operations have their own credential/token semantics; `permitAll` means the Spring Security filter chain does not require an already-authenticated bearer principal, not that all operations are anonymous in the business sense.

Under OpenAPI security inheritance, a document-level requirement applies to operations unless overridden. Consequently, the generated description is configured to advertise bearer authentication globally, including for public login/token routes. No endpoint-level security override or automated generated-OpenAPI contract test was found in the inspected source/test tree.

The configured server base is `/api/v1.0`, matching the current servlet context-path configuration. This confirms a configured prefix only; it does not resolve OAD-018 version semantics or coexistence policy. GAP-067 records the documentation/security declaration drift and absence of a regression gate. It does not assert that runtime authorization is bypassed.

## 7. Contract verification coverage

The repository includes focused tests for selected legacy security, error mapping, tenant isolation, and domain behavior. The inspected test tree did not contain a dedicated generated-OpenAPI contract test or a complete controller contract suite that asserts, per operation:

- exact request and response schemas and status codes;
- endpoint-specific authentication/security requirements;
- DTO forbidden-property allow-lists by role and scope;
- Bean Validation activation and stable field-error behavior;
- pagination maximums, sorting, and empty-page semantics;
- compatibility against a pinned OpenAPI artifact and known frontend consumers.

A source search of the test tree found no OpenAPI configuration/contract test class. This is an evidence gap, not proof that no external consumer tests exist.

## 8. Findings

- **GAP-064 (P1): Explicit API request/response DTO boundary.** Multiple Order, Shift, Settings, and Audit operations couple wire responses/requests to JPA entities; generic maps further weaken request schemas.
- **GAP-065 (P1): Consistent request validation at transport boundary.** Several DTO constraints are not activated with `@Valid`, and Shift commands lack typed validated bodies.
- **GAP-066 (P1): Bounded collection and pagination contract.** Multiple collection endpoints are unpaged and paginated endpoints do not enforce a maximum size or common ordering contract.
- **GAP-067 (P2): OpenAPI operation-level security and contract verification.** A global bearer requirement conflicts with explicitly public token/bootstrap routes; no generated contract test was found.

GAP-062 (error response semantics) and GAP-063 (version compatibility governance) remain separate findings from the previous audit and are not duplicated here.

## 9. Remediation sequence and decision boundaries

1. Preserve the existing legacy API behavior until frontend/client consumers and compatibility constraints are inventoried.
2. Define endpoint-specific request/response DTOs and property allow-lists for the new POS runtime; do not serialize persistence entities as a shortcut.
3. Apply typed request models and Bean Validation at transport boundaries, with domain invariants rechecked in owning application services.
4. Set bounded pagination, stable ordering, and filters according to endpoint workload and consumer needs.
5. Generate the OpenAPI document from the actual application context, explicitly describe public/token-authenticated/bearer-authenticated operations, pin the generator/tooling version, and test the artifact in CI.
6. Keep function/object/property authorization, tenant/store scope, and error/version policy under their existing OAD gates.

OAD-018 and OAD-028 remain OPEN. OAD-024 and OAD-027 remain relevant to property authorization and audit requirements. No API, role, pagination, validation-message, error, or version policy is approved by this source audit.

## 10. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-03 | Initial read-only inventory of legacy HTTP controllers, DTO boundaries, validation, pagination, OpenAPI security declarations, and test coverage | READ-ONLY |
