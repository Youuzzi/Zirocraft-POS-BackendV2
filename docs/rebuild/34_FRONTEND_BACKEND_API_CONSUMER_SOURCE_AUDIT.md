# Frontend–Backend API Consumer Source Audit

**Document ID:** ZP-REBUILD-036  
**Version:** 1.1  
**Date:** 2026-12-10  
**Status:** READ-ONLY CROSS-REPOSITORY SOURCE AUDIT — no frontend/runtime remediation or API contract approval  
**Backend baseline commit:** `04280154efce5b61364d9b457e9252af764b8f56`  
**Frontend baseline commit:** `eaf36f5dd76ffe3cd36e18e3f13540099e7b2a07`  
**Repositories:** `Youuzzi/Zirocraft-POS-BackendV2`, `Youuzzi/Zirocraft-POS-FrontendV2`  
**Related:** ZP-ARCH-006, ZP-ARCH-008, ZP-REBUILD-035, GAP-047–GAP-071; OAD-001, OAD-004, OAD-018, OAD-024, OAD-028

## 1. Purpose and evidence boundary

This audit compares the actual frontend V2 API consumers, authentication/session state, authorization presentation helpers, and local feature contexts against the currently packaged legacy HTTP implementation and the documented future POS API direction.

The backend's new `com.zirocraft.pos` namespace is still a foundation, not the active packaged HTTP runtime. The Maven build continues to package `com.zirocraft.billingsoftware.BillingsoftwareApplication`. Therefore:
- Frontend-to-legacy comparisons below describe the currently present source-level integration contract, not a certified production deployment.
- No endpoint was invoked, no browser session was run, and no live network trace was captured.
- The frontend repository was inspected at its recorded `main` commit. The backend repository was inspected at its recorded `main` commit.
- No source, UI, API, persistence, role, or business workflow was changed by this audit. Version 1.1 revalidates the consumer findings against the exact current `main` commits above and records active DashboardPage and page-level mock-state evidence.

This audit records observed consumer drift. It does not approve preserving legacy endpoint shapes in the new POS runtime, changing owner decisions, or making the new backend imitate legacy persistence models.

## 2. Frontend integration inventory

The frontend is a React 18 / TypeScript / Vite application. The inspected source contains:
- A shared Axios client in `src/services/apiClient.ts`, configured with `/api/v1.0`, a 30-second timeout, bearer token injection, and a store header.
- Entity service wrappers for Auth, Order, Product, Category, and User.
- Separate React authentication and RBAC contexts, plus a Zustand auth store.
- Feature contexts for Product, Order, Payment, Discount, and Shift.
- Pages for cashier/POS, Kitchen, catalog, users, settings, finance, reports, audit, refunds, shifts, and related workflows.

The presence of service classes does not establish that every feature page uses them. Several contexts own local or seeded state independently of the service layer.

## 3. Authentication and session consumer findings

### 3.1 The mounted login path is a local mock

`src/App.tsx` mounts `AuthProvider` from `src/context/AuthContext.tsx`. `LoginPage` calls that context's `login(email, password)`. The inspected `AuthContext.login` looks up hardcoded demo users, compares a local password, generates a role/timestamp string as a token, and stores the result in `localStorage`. It does not call `AuthService.login`.

This generated token is not a backend-issued JWT and must not be treated as an authenticated backend session. The PIN login path also contains a hardcoded demo PIN and routes through the same local mock.

### 3.2 Auth state is split across incompatible stores

`apiClient.ts` reads `token` and `user` from Zustand `useAuthStore.getState()`. The mounted React `AuthContext` writes `authToken` and `authUser` directly to localStorage and does not call the Zustand store's `login` action. The Zustand store separately persists under `ziro-auth-storage`.

No synchronization bridge was found in the inspected application bootstrap. As written, the visible login flow does not populate the token source read by the Axios request interceptor.

### 3.3 Backend login is explicitly two-step

Legacy `AuthController` exposes:
1. `POST /login`: verifies credentials and returns `selectionToken`, expiry, and a list of eligible stores.
2. `POST /login/select-store`: accepts the selection token and selected store ID, verifies active membership, and issues access and refresh tokens.

The frontend `AuthService.login` models `POST /login` as if it immediately returns an access token, refresh token, and user. The inspected LoginPage does not use this service and has no store-selection step. Thus its declared login response is incompatible with the observed backend login response.

### 3.4 Refresh and logout paths/payloads drift

Backend mappings are `POST /refresh` and `POST /logout` relative to the `/api/v1.0` servlet context path. Frontend service methods call `/auth/refresh` and `/auth/logout`. The Axios 401 interceptor also posts to the absolute path `/api/v1.0/auth/refresh`. Those paths do not match the inspected controller mappings.

Backend logout accepts the refresh token in its request body to revoke the associated session. The frontend `AuthService.logout` sends no body. The interceptor's refresh payload shape contains a refresh token, but the route is mismatched. The interceptor also performs refresh outside the configured `apiClient` instance and has no observed single-flight coordination for concurrent 401 responses.

These findings establish frontend consumer drift; they do not establish whether an external reverse proxy rewrites paths.

## 4. Endpoint and payload compatibility

The following mismatches are directly visible in the frontend service and backend controller sources:

| Area | Frontend consumer | Observed backend controller | Result |
|---|---|---|---|
| Auth login | Assumes immediate `LoginResponse` with access/refresh tokens and user | `/login` returns selection token and store options; second store-selection call is required | Incompatible response and missing step |
| Auth refresh | Calls `/auth/refresh` | `/refresh` | Route mismatch |
| Auth logout | Calls `/auth/logout`, sends no refresh-token body | `/logout`, expects refresh token body for revocation | Route and payload mismatch |
| Product create/update | Sends JSON request body | Item controller requires multipart parts `item` and `file` (update permits optional file) | Media type and payload mismatch |
| Category create | Sends JSON request body | Category controller requires multipart `category` and `file` | Media type and payload mismatch |
| Category update | Calls `PUT /admin/categories/{id}` | Inspected CategoryController has no PUT mapping | Endpoint absent in inspected controller |
| Product search/filter | Sends `search` and `categoryId` query parameters to `GET /items` | Inspected ItemController accepts only `page` and `size` | Query contract unsupported by controller |
| Product list | Types response as `ApiResponse<PaginatedResponse<ProductResponse>>` | Controller returns `PaginatedResponse<ItemResponse>` directly | Envelope assumption mismatch |
| Category list | Types response as `ApiResponse<CategoryResponse[]>` | Controller returns `List<CategoryResponse>` directly | Envelope assumption mismatch |
| User update/detail/password | Calls PUT user, GET user by ID, and change-password routes | Inspected UserController exposes register, paginated list, and delete only | Three consumer operations have no matching controller mapping |
| Order payment | Sends payment method, amount paid, and notes as query parameters; expects PaymentResponse | Controller accepts `paymentType` only and returns OrderEntity | Request and response contract mismatch |
| Order create | `OrderRequest.shiftId` is optional and is forwarded as an optional query parameter | `POST /orders/create` requires `@RequestParam Long shiftId` | A request without `shiftId` cannot satisfy the controller; the request type permits that invalid state |
| Dashboard reads | Active `DashboardPage` calls `getOrderSummary`, `getTopProducts`, and `getRecentOrders` | Controller returns `DashboardSummaryDTO`, `List<TopProductDTO>`, and `PaginatedResponse<OrderEntity>` directly | All three service methods unwrap `ApiResponse.data`; the observed controller response is raw, so the active dashboard consumer is not aligned with the declared transport shape |

The global frontend `ApiResponse<T>` type assumes `success/message/data/statusCode/timestamp`. The inspected success controller methods return DTOs, entities, lists, or pagination objects directly rather than that envelope. No global success-response wrapper was established by the inspected controller signatures. Therefore service code reading `response.data.data` is not supported by the observed success response shape.

The legacy backend `PaginatedResponse<T>` was inspected directly: its `content`, `totalPages`, `totalElements`, `currentPage`, `pageSize`, `hasNext`, and `hasPrevious` fields match the frontend interface. This is a verified partial shape match for paged endpoints, not proof that all services return that wrapper or that the shared `ApiResponse.data` envelope exists. No automated consumer contract test pins this compatibility. This audit does not infer that every page currently renders a failure; it records the unverified cross-endpoint contract.

## 5. Authorization and feature-state ownership

### 5.1 Client-side role state is not an authorization authority

`RBACContext` derives its role from localStorage with a default role fallback, exposes a setter that writes a role to localStorage, and evaluates a frontend permission matrix. Its audit logging is explicitly a TODO for persistent backend delivery. `usePermission` and `useRBACGuard` are UI helpers only.

The route tree also uses role-name allow-lists, including a development role path. These mechanisms can shape navigation and user feedback but cannot authorize a backend command. Server-side authorization and tenant/store scope must remain authoritative. Existing backend authorization gaps GAP-047–GAP-052 and owner decision gates remain applicable; this audit does not duplicate them as new backend findings.

### 5.2 Local/demo feature state is not server truth

`ProductContext` initializes product and category state from static demo arrays and exposes local search/favorite helpers without loading from ProductService. `ShiftContext` creates local shift IDs, stores shift data in localStorage, updates cash/revenue in the browser, and accepts a hardcoded unlock PIN. The frontend tree also contains independent Order/Payment/Discount contexts; the presence of those contexts alone is not evidence of backend persistence.

Current page-level inspection also confirms mock-only or simulated feature state in `AdminDashboard`, `AuditLogsPage`, `CustomersPage`, `ExpensesPage`, `FinancePage`, `InventoryPage`, `KitchenDisplaySystem`, `KitchenSettings`, `PosWorkspacePage`, `ProductsPage`, `RecipesPage`, `RefundsPage`, `ReportsPage`, `SettingsPage`, `ShiftManagementPage`, `StockAdjustmentPage`, `SuppliersPage`, and `UsersPage`. Some corresponding legacy backend controllers do exist (for example Audit, Recipe, and Shift), but these pages do not call them in the inspected source. `CategoriesPage` does call `CategoryService`; `DashboardPage` calls `OrderService`; these are active consumer paths and must be assessed separately from mock-only pages.

Consequently, the current UI state for catalog, shift, cash, and related workflows must not be treated as authoritative persisted business state. This is especially important for financial, inventory, shift, and audit workflows. The new backend must own those transitions and return authoritative results.

## 6. Cross-repository target-state implications

1. Treat the frontend V2 source as a legacy consumer baseline to migrate, not as the canonical API contract.
2. Keep the future POS API contract in backend-owned, versioned OpenAPI/DTO artifacts; generate typed frontend clients from the approved contract or validate hand-maintained clients against it.
3. Define the two-step login/store-selection/session lifecycle in one approved contract and implement a single authoritative frontend session store. Token refresh must match the server route, rotation semantics, logout revocation, and concurrent-request behavior.
4. Use a single transport envelope policy (or explicit endpoint-specific raw responses) and test it; do not assume a universal `data.data` wrapper.
5. Align multipart file operations, typed request bodies, query filters, pagination fields, and status codes before enabling feature integration.
6. Replace demo/local feature state incrementally only after the owning backend module and workflow contract are implemented and verified.
7. Keep frontend permission checks for presentation only. Backend application services must enforce permission and Tenant/Store scope.
8. Keep POS and WMS independent products with separate APIs, identities, databases, authorization, and inventory ownership.

## 7. Findings added to the implementation gap register

- **GAP-068 (P1): Frontend authentication is not wired to the backend session lifecycle.** The mounted AuthProvider authenticates against local demo credentials and creates a client-generated token; it does not call AuthService or the two-step backend login/store-selection flow.
- **GAP-069 (P1): Frontend API endpoint and payload contracts drift from controller mappings.** Refresh/logout routes and logout body differ; multipart catalog operations, category update, user operations, product filters, and payment parameters do not match the inspected controller surface.
- **GAP-070 (P1): Frontend success-envelope and pagination assumptions are not pinned to backend responses.** Services assume a universal `ApiResponse.data` envelope while inspected controllers return direct values; frontend pagination field expectations are not contract-tested against the backend wrapper.
- **GAP-071 (P1): Demo/local feature state can be mistaken for persisted business truth.** Product and Shift contexts use seeded/local browser state, while RBAC role state and permission checks are client-controlled presentation mechanisms.

These are consumer-integration findings, not approval to remediate the frontend immediately. They do not replace GAP-064–GAP-067 (backend API design/validation/pagination/OpenAPI gaps) or GAP-047–GAP-052 (backend identity and authorization gaps).

## 8. Recommended remediation order

1. Finish the backend API contract and new-runtime module boundaries before binding the frontend to legacy controller signatures.
2. Approve and publish the auth/session/store-selection contract, including refresh rotation and logout revocation, then implement one frontend auth store.
3. Generate or verify a typed client from the approved OpenAPI document and add consumer contract tests to CI.
4. Reconcile each endpoint's method/path, content type, request schema, response schema, error shape, pagination, and authorization metadata.
5. Migrate catalog and operational contexts feature-by-feature to server-backed state, with loading/error/conflict/empty states and idempotent commands.
6. Add end-to-end tests against the new POS runtime for login, store selection, token rotation/revocation, authorization denial, order/payment, catalog, shift/cash, and audit behavior.
7. Do not perform frontend bulk rewrite, legacy endpoint cutover, or deletion as part of this read-only audit.

## 9. Decision and implementation boundaries

- OAD-001, OAD-004, OAD-018, OAD-024, and OAD-028 remain subject to their current owner status.
- No role assignment, permission grant, login policy, PIN policy, store selection policy, API versioning, pagination, payment, shift/cash, or audit policy is approved here.
- No code was changed in either repository.
- Legacy removal, runtime switching, and frontend migration remain separately gated by replacement readiness and verification.

## 10. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-03 | Initial read-only cross-repository frontend consumer, authentication/session, endpoint/payload, response-envelope, RBAC-presentation, and local-state audit | READ-ONLY |
| 1.1 | 2026-12-10 | Revalidated against backend main `04280154` and frontend main `eaf36f5`; recorded active DashboardPage order-consumer mismatches, optional shiftId versus required controller parameter, and explicit mock-only page inventory | READ-ONLY |
