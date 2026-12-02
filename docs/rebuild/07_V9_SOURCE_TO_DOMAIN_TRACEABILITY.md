# V9 Source-to-Domain Traceability

**Status:** READ-ONLY SOURCE TRACE — not an implementation or ownership approval.
**Baseline:** `db/v9/ziropos_v9_schema.sql` on the rebuild branch.
**Purpose:** Connect each V9 table to observable legacy source artifacts and a candidate new-module owner without treating an entity annotation as proof of complete runtime use.

## 1. Evidence rules

- The SQL schema establishes that a table exists in the V9 baseline; it does not establish that the running application uses it.
- A JPA entity establishes an ORM mapping, not complete repository/service coverage or safe tenant scoping.
- Repository and service names below are source-tree evidence. Query semantics and every call site still require detailed review.
- “No direct entity found” means no matching entity was present in the inspected source-tree inventory; it does not prove no JDBC, native SQL, migration, or external consumer exists.
- Candidate owners are proposals only. OADs remain authoritative and open.

## 2. Table traceability matrix

| V9 table | Legacy entity / source mapping | Repository / service evidence | Candidate new owner | Trace status / caveat |
|---|---|---|---|---|
| `tbl_tenants` | `TenantEntity` | `TenantRepository` not present in inspected repository inventory; tenant config/filter and user/store services need call-site tracing | `core.tenant` | Entity mapping observed; repository/service path incomplete |
| `tbl_stores` | `StoreEntity` | `StoreRepository`; `StoreContext`, tenant configuration and authentication services | `core.store` | Entity mapping observed; membership and scope semantics remain OAD-001 |
| `tbl_users` | `UserEntity` | `UserRepository`; `AuthServiceImpl`, `UserServiceImpl`, `AppUserDetailService` | `core.identity` | Entity mapping observed; identity/membership separation requires redesign |
| `tbl_store_memberships` | `MembershipEntity` | `MembershipRepository`; auth/user services and role/access integration tests | `core.identity` + `core.authorization` | Mixed identity/access responsibility; OAD-001 and OAD-004 open |
| `tbl_account_tokens` | No matching entity in inspected source inventory | No matching repository/service identified | `core.identity` candidate | Unmapped V9 table; token purpose, hash, expiry, single-use and revocation must be specified |
| `tbl_store_policies` | No matching entity in inspected source inventory | No matching repository/service identified | Unresolved; possibly store policy/configuration | Unmapped V9 table; inspect every column and intended consumer; OAD-026 |
| `tbl_settings` | `SettingEntity` | `SettingRepository`; `SettingServiceImpl` | `core.store` settings or POS `platform` configuration | Mapping observed; ownership boundary needs explicit decision |
| `tbl_category` | `CategoryEntity` | `CategoryRepository`; `CategoryServiceImpl` | `core.catalog` | Mapping observed; verify global/store-level scope and category lifecycle |
| `tbl_items` | `ItemEntity` | `ItemRepository`; `ItemServiceImpl`, `OrderServiceImpl`, `InventoryEngine` | `core.catalog` plus inventory contracts | Mapping observed; item stock field overlaps ledger responsibility and needs redesign |
| `tbl_shifts` | `ShiftEntity` | `ShiftRepository`; `ShiftServiceImpl`, `OrderServiceImpl`, cleanup task | `core.shift` / operations | Mapping observed; OAD-008 and OAD-009 unresolved |
| `tbl_order_counters` | No matching entity in inspected source inventory | No matching repository/service identified | `core.order` candidate | Unmapped V9 table; inspect schema consumers and concurrency-safe numbering before reuse |
| `tbl_orders` | `OrderEntity` | `OrderRepository`; `OrderServiceImpl`, controllers, event listener | `core.order` plus vertical workflow contracts | Mapping observed; entity currently combines order, payment, fulfillment and void concerns |
| `tbl_order_items` | `OrderItemEntity` | `OrderRepository` and `OrderServiceImpl`; kitchen status flow | `core.order` + vertical fulfillment | Mapping observed; snapshot and kitchen lifecycle need separate invariants |
| `tbl_expenses` | `ExpenseEntity` | `ExpenseRepository`; cash/shift consumer paths require detailed call-site trace | `core.cash` / operations candidate | Mapping observed; OAD-009 and financial ownership unresolved |
| `tbl_stock_ledger` | `StockLedgerEntity` | `StockLedgerRepository`; `InventoryEngine`, `ItemServiceImpl`, order/recipe flows | `core.inventory` | Mapping observed; POS outlet stock only, not WMS warehouse stock. Opening stock in `ItemServiceImpl.add` has no ledger event; see ZP-REBUILD-023 |
| `tbl_recipes` | `RecipeEntity` | `RecipeRepository`; `RecipeServiceImpl`, inventory consumption | `business.fnb` | Mapping observed; immutable recipe version/effective-date policy required |
| `tbl_approvals` | No matching entity in inspected source inventory | No matching repository/service identified | `core.authorization` candidate | Unmapped V9 table; approval must bind actor, action, resource, scope, reason, expiry and one-time use |
| `tbl_audit_logs` | `AuditLogEntity` | `AuditLogRepository`; `AuditServiceImpl` and audit controller | `core.audit` | Mapping observed; define append-only guarantees and sensitive-field policy |
| `tbl_platform_memberships` | `PlatformMembershipEntity` | `PlatformMembershipRepository`; platform authorization/service paths need full trace | Unresolved POS SaaS control plane vs Central Platform | Mapping observed; do not infer operator semantics from table name |
| `tbl_platform_permissions` | `PlatformPermissionEntity` | `PlatformPermissionRepository` | Unresolved POS tenant-facing entitlement vs Central Platform | Mapping observed; owner and authority model unresolved |
| `tbl_platform_membership_permissions` | `PlatformMembershipPermissionEntity` and composite ID | `PlatformMembershipPermissionRepository` | Same unresolved platform boundary | Mapping observed; verify grants, revocation and scope |
| `tbl_platform_audit_logs` | `PlatformAuditLogEntity` | `PlatformAuditLogRepository` | Same unresolved platform boundary | Mapping observed; separate operator audit from tenant SaaS audit if required |
| `tbl_auth_sessions` | `AuthSessionEntity` | `AuthSessionRepository`; `AuthSessionService`, auth services | `core.identity` | Mapping observed; session scope and lifecycle are security-critical |
| `tbl_auth_refresh_tokens` | `RefreshTokenEntity` | `RefreshTokenRepository`; authentication/session services | `core.identity` | Mapping observed; rotation, reuse detection and revocation need adversarial tests |

## 3. Highest-priority trace gaps

0. Inventory has two balance representations: `tbl_items.stock` and `tbl_stock_ledger.balance_after`. Item creation does not append an opening ledger event, while manual adjustment and engine mutation do. The ledger cannot reconstruct the initial balance without a separate opening event/snapshot; see `21_INVENTORY_BALANCE_AND_LEDGER_SOURCE_AUDIT.md`.

1. Four V9 tables have no direct matching entity in the inspected source tree: `tbl_account_tokens`, `tbl_store_policies`, `tbl_order_counters`, and `tbl_approvals`. Their absence from the inspected tree is not proof of non-use.
2. Platform tables have entities and repositories, but the product/control-plane boundary is unresolved. Do not move them into a new module until their actual actor and authority model is traced.
3. Tenant/store scoping must be checked at every repository query and service entry point; entity-level `store_id` fields and Hibernate filters do not prove isolation.
4. The order entity currently carries payment, fulfillment, receipt, and void state. A new design should separate aggregate responsibilities while preserving a coherent transaction contract.
5. Item stock and stock ledger may represent overlapping inventory state. Establish a single source of truth before designing persistence.
6. Expense and shift/cash consumers need an end-to-end trace, not just entity/repository existence.

## 4. Required next evidence

- Search all source, SQL, migration, report, and configuration files for each table name.
- Record every repository method, native query, service caller, controller, scheduled job, and event listener.
- Trace query predicates for tenant/store scope and soft-delete behavior.
- Compare entity columns, nullability, precision, indexes, FKs and enum values against the V9 SQL.
- Classify each mapping as complete, partial, stale, orphaned, or unknown only after consumer tracing.
- Attach adversarial tests to each security-sensitive query and transaction boundary.

No OAD is closed or implicitly approved by this mapping.


## 5. Order lifecycle and unmapped-table follow-up (2026-12-02)

The follow-up source trace is recorded in `22_ORDER_LIFECYCLE_AND_V9_TABLE_SOURCE_AUDIT.md`.

- Runtime order numbering uses a store/business-date count query plus one; it does not consume `tbl_order_counters`. The V9 counter is only referenced by test cleanup in the inspected tree.
- Checkout has both an application idempotency pre-check and V9 unique key `(store_id,idempotency_key)`; concurrent duplicate response and rollback behavior remain untested.
- The current order request accepts integer quantity only. V9 order-line, item stock, stock ledger and recipe quantities use decimal precision; existing `intValue()` conversions make fractional semantics unsafe to assume.
- Checkout, active-order edit, pending payment and void paths are present. No refund/return/cancel endpoint or production refund implementation was found in the inspected source tree; V9 status/action enums are schema vocabulary only.
- The four unmapped tables have distinct lifecycle questions: token security, typed policy registry, atomic order numbering, and one-time sensitive-action approvals. No ownership/mapping is accepted by this audit.


## 6. Employee Shift and Cash accountability follow-up (2026-12-02)

The detailed source trace is recorded in `23_EMPLOYEE_SHIFT_AND_CASH_ACCOUNTABILITY_SOURCE_AUDIT.md`.

- Legacy `ShiftEntity` and V9 `tbl_shifts` combine employee shift lifecycle with opening/actual cash, cash/non-cash sales, expenses, expected balance and variance. No separate Cash Session implementation was found in the inspected source tree, despite OAD-009's owner-approved separation principle.
- `/shifts/**` route authorization includes cashier, supervisor, admin and owner. Shift close/expense service methods validate the actor as a member of the active store but do not explicitly compare the actor to the shift owner or require a separate delegation permission. Cross-store denial is tested; same-store cross-member policy is not.
- Expense/open/close inputs are untyped maps without explicit controller/service amount validation. V9 has a positive expense CHECK but no equivalent checks for shift opening/actual cash.
- Shift open, expense creation and close do not call `AuditServiceImpl`; stale-shift detection is not a substitute for business-action audit evidence.
- Shift open assigns `LocalDate.now()`, not a Store-local Business Calendar result; OAD-006 governs the target Business Date contract.
- Shift and expense endpoints return persistence entities directly; broader property allowlist issue remains tracked under GAP-017.



## 7. Tenant and platform audit distinction (2026-12-02)

- Tenant `tbl_audit_logs` maps to mutable `AuditLogEntity` and standard `AuditLogRepository`; inspected V9 DDL defines no append-only UPDATE/DELETE triggers for this table.
- Platform `tbl_platform_audit_logs` maps to `@Immutable PlatformAuditLogEntity` and V9 has database triggers rejecting UPDATE and DELETE.
- Observed tenant audit service call sites include item create/delete, recipe update, asynchronous order event handling and stale-shift detection. Shift open, expense and close have no explicit audit calls.
- `OrderEventListener` uses `@Async @EventListener`; no transactional event listener or durable outbox is established by this source path.
- `AuditController` catches all read exceptions and returns an empty list, obscuring retrieval failure.
- These are source-level distinctions and gaps, not evidence of production audit rows being altered or lost. OAD-027 remains the policy gate.



## 8. Audit, payment, and financial finalization follow-up (2026-12-02)

The detailed source trace is recorded in `24_AUDIT_PAYMENT_AND_FINANCIAL_FINALIZATION_SOURCE_AUDIT.md`.

- Tenant audit is mutable and lacks the append-only DDL controls present on platform audit; critical order audit is asynchronous via `@Async @EventListener`, not a durable outbox. Shift/expense lifecycle audit calls are absent, and audit read failures are returned as empty results.
- Legacy payment is a single order-level method/status; pending settlement rejects PARTIAL. No payment-attempt, settlement, refund or cash-movement model was found in the inspected source tree/V9 schema.
- Paid-order void reverses stock and shift aggregates, but no customer/provider refund or settlement reversal is implemented by that path. V9 REFUNDED/REFUND enum vocabulary is not proof of a refund workflow.
- Shift close records physical cash and variance for a shift; no period-level readiness/finalization run or immutable financial snapshot was found.
- OAD-010, OAD-027, OAD-031 and OAD-035 remain open/partially resolved as recorded in the canonical OAD register. No schema, payment gateway, accounting or runtime policy is approved by this source audit.


## 9. Pricing, tax, discount, and receipt follow-up (2026-12-02)

The detailed source trace is recorded in `25_PRICING_TAX_DISCOUNT_AND_RECEIPT_SOURCE_AUDIT.md`.

- The legacy PricingEngine applies service charge before tax and rounds gross totals to the nearest 500; rounding quantum and defaults are hardcoded rather than policy-driven.
- Store settings lazily default to Rp, 11% tax, 5% service and Rp100,000 float. Settings update has no inspected rate validation and does not update currency symbol/day-close hour.
- Checkout uses server catalog prices, ignoring client price/total for calculation. It always sets discount to zero; no discount application path was found. Per-line tax/discount/service/modifier snapshot fields are unpopulated in inspected paths.
- Active-order edit updates subtotal using current catalog price but leaves existing line base/final price snapshots unchanged, potentially producing inconsistent receipt lines.
- Receipt serialization failure is swallowed; a paid order may persist without a snapshot. Snapshot does not include payment method or currency identity; recovery/reprint/versioning behavior is not established.
- OAD-015 remains partially resolved; no tax, currency, discount, commercial, API, runtime or schema policy is approved by this audit.


## 10. Customer, loyalty, promotion, and voucher follow-up (2026-12-02)

The detailed source trace is recorded in `26_CUSTOMER_LOYALTY_PROMOTION_AND_VOUCHER_SOURCE_AUDIT.md`.

- Customer is represented only by optional free-text `customer_name` on Order (default `Walk-in`); no customer master, stable reference, API, or customer order-history query was found.
- Internal `UserEntity` and store `MembershipEntity` are authentication/operator authorization records, not customer identities or loyalty membership.
- No loyalty account/points ledger or promotion/campaign/voucher/redemption model or V9 tables were found. Checkout sets discount to zero.
- Canonical OAD register has no dedicated customer/CRM/loyalty/promotion OAD. OAD-014/015 do not imply approval of these capabilities. Owner decision is required before implementation or schema work.
- GAP-039–GAP-041 record the verified absence and required decision gates; no runtime/API/schema/commercial policy is approved.


## 11. Catalog, product, category, and recipe follow-up (2026-12-02)

The detailed source trace is recorded in `27_CATALOG_PRODUCT_CATEGORY_AND_RECIPE_SOURCE_AUDIT.md`.

- V9 has Category and Item as its catalog tables; Item combines catalog fields and stock. Variants, modifiers/add-ons, bundles, unit conversion, serial/lot/expiry and service-duration models were not found. OAD-014 remains OPEN.
- Item update silently ignores supplied categoryId; category update API is absent; multipart controllers do not invoke Bean Validation.
- Category soft-delete does not guard active item references. Asset operations are performed before DB outcome and are not transactionally coordinated.
- No per-store SKU/barcode uniqueness contract or enforcement was found.
- Recipe save replaces all current mappings; no retained revision/consumption snapshot or cycle/self-reference rejection was found. OAD-013 and OAD-030 remain open.
- No runtime/API/schema/catalog/asset/inventory/vertical policy is approved by this source audit.


## 12. Identity, membership, and authorization follow-up (2026-12-02)

The detailed source trace is recorded in `28_IDENTITY_MEMBERSHIP_AND_AUTHORIZATION_SOURCE_AUDIT.md`.

- `tbl_users` maps to global internal login identity; `tbl_store_memberships` maps directly to store membership and role. Neither is customer identity. No tenant-membership or separate store-assignment relation exists in V9; OAD-001/OAD-004 remain OPEN.
- Store roles are enforced by selected HTTP route matchers and reloaded from the database per request. The inspected application services do not demonstrate a centralized permission evaluator or complete OAD-024 role-grant lifecycle enforcement.
- Platform membership, permission, and append-only audit persistence exist, but platform authentication/session, permission evaluation, enforcement, and audit production were not found in the inspected production tree. Platform entities are scaffolding, not proof of an active control plane.
- `tbl_account_tokens` is unmapped. Password reset, email verification, invitation tokens, MFA, and a complete supervisor PIN attempt/approval lifecycle were not found.
- STORE refresh rotation/reuse detection and membership revalidation exist. Ordinary-request idle-session activity update and password-change invalidation are not established. No identity, authorization, MFA, PIN, JWT, schema, or runtime policy is approved.


## 13. Store configuration, lifecycle, and Business Calendar follow-up (2026-12-02)

Detailed evidence: `29_STORE_CONFIGURATION_LIFECYCLE_AND_BUSINESS_CALENDAR_SOURCE_AUDIT.md`.

- `tbl_tenants` maps to TenantEntity with status, but store selection and TenantFilter do not enforce Tenant status. `tbl_stores` maps to StoreEntity with tenant_id/basic profile only; no Store status, timezone, operating mode, or vertical assignment is represented.
- `tbl_settings` maps partially to SettingEntity/SettingServiceImpl. GET creates hard-coded defaults, PUT omits currency symbol/day-close hour, and day-close hour has no production consumer. `tbl_store_policies` has JSON key/value DDL but no production entity/repository/service consumer (OAD-026/OAD-033 OPEN).
- No Business Calendar/policy/period/cursor implementation was found. Shift creation uses JVM-default LocalDate; orders inherit Shift date; selected recent-order/dashboard windows use fixed Asia/Jakarta and created_at. OAD-006 principles are owner-approved but detailed design remains open.
- GAP-053–GAP-057 added. No lifecycle, timezone, policy, Business Calendar, schema, or runtime change approved.


## 14. Terminal, device trust, and POS session follow-up (2026-12-02)

Detailed evidence: `30_TERMINAL_POS_SESSION_AND_DEVICE_TRUST_SOURCE_AUDIT.md`.

- STORE authentication sessions and hashed refresh-token rotation are implemented. Access tokens carry a session ID; each protected request checks session revocation/expiry and revalidates user and Store membership.
- Session device fields contain User-Agent and remote IP metadata only. No terminal registry, device fingerprint verification, or terminal-to-session binding was found in the V9 runtime.
- Client-supplied OrderRequest.terminalId flows through OrderEvent into AuditLogEntity.terminalId without a registered-terminal lookup; this is unverified attribution, not trusted device identity.
- Legacy db/schema.sql contains tbl_terminals/tbl_shift_sessions and terminal references, while the V9 Testcontainers schema and mapped Shift/Order entities do not. The two schema artifacts must not be conflated or treated as deployed-database parity.
- Ordinary access requests do not update lastSeenAt; successful refresh does. PASSWORD_CHANGED is declared but no session-revocation consumer was found. GAP-052 is refined; GAP-058–GAP-059 added.
- OAD-007 remains OPEN. No terminal, device, session, API, schema, JWT, or runtime policy is approved by this audit.


## 15. Fulfillment and Kitchen workflow authority follow-up (2026-12-02)

Detailed evidence: `31_FULFILLMENT_AND_KITCHEN_WORKFLOW_AUTHORITY_SOURCE_AUDIT.md`.

- Order commitment, payment and fulfillment are stored as separate fields; item Kitchen progress is stored separately on each OrderItem.
- Fulfillment accepts client-supplied enum values and rejects only ordinal backward movement. No explicit transition graph, prerequisites, derived-state contract or vertical/channel applicability is enforced.
- Kitchen status accepts any enum value, including VOID, without an item transition contract or demonstrated reason/reversal semantics. Parent fulfillment is not shown to derive from item states.
- Route-level role lists exist, but service methods do not receive the acting principal or enforce action-level permission/station assignment. Async events use Order creator email rather than an established acting-operator identity.
- No dedicated transition matrix, station/actor authorization, audit-failure, or concurrency integration coverage was found in the inspected test tree.
- GAP-060–GAP-061 added. OAD-029 remains OPEN; OAD-023/OAD-027 remain separate realtime and audit gates. No state, role, station, schema, API or runtime policy is approved.


## 16. HTTP error mapping and API versioning follow-up (2026-12-02)

Detailed evidence: `32_HTTP_ERROR_MAPPING_AND_API_VERSIONING_SOURCE_AUDIT.md`.

- `ApiErrorResponse` exposes statusCode/message/path/optional details/local timestamp, but no stable application code or correlation ID.
- `BusinessException` universally maps to 400, including selected not-found outcomes; Category deletion separately maps BusinessException to 404. Equivalent semantics are inconsistent.
- `ResponseStatusException` reasons are returned verbatim. Category JSON parsing and User registration append caught exception messages; User registration catches broad Exception and maps it to 400.
- `TenantFilter` uses `sendError`; JwtRequestFilter leaves invalid-token requests unauthenticated; SecurityConfig has no custom AuthenticationEntryPoint/AccessDeniedHandler. Filter-chain rejections are not proven to use ApiErrorResponse.
- `/api/v1.0` is configured as servlet context path; controller mappings are unversioned. OAD-018 still lacks approved version/coexistence/deprecation semantics.
- GAP-062–GAP-063 added. OAD-018/OAD-028 remain OPEN; no error or versioning behavior is approved.
