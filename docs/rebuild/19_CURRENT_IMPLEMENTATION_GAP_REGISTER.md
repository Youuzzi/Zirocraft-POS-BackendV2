# Current POS Implementation Gap Register

**Document ID:** ZP-REBUILD-021  
**Version:** 2.6  
**Date:** 2026-12-02  
**Status:** VERIFIED SOURCE-BASELINE / GAP REGISTER — not implementation approval  
**Baseline commit:** `20b51e3c1eb0a09e9b1db4275db18b03bfb37f63`  
**Scope:** Current GitHub `main` source and controlled architecture/governance documents.

## 1. Purpose and evidence rules

This register translates the current repository state into an actionable gap map. It is a source inspection snapshot, not a target-state approval or a claim that all runtime paths have been exhaustively penetration-tested.

Evidence classifications:
- **Verified present:** directly observed in source/configuration.
- **Verified absent from inspected tree:** no matching source artifact exists in the complete Git tree snapshot; does not rule out external deployment configuration or runtime infrastructure.
- **Not yet verified:** requires call-site, database, deployment, or behavioral testing.
- **Decision blocked:** implementation depends on an OPEN or partially resolved OAD.

A green CI pipeline validates only its configured checks. It does not close any gap in this register.

## 2. Executive baseline

The repository is in a **legacy-containment plus new-runtime-foundation** stage, not yet a complete new POS modular monolith.

Verified baseline:
1. The new `com.zirocraft.pos` namespace contains a dedicated `PosApplication`, package boundary markers, opaque `TenantId`/`StoreId` value objects, context smoke tests, and ArchUnit rules.
2. The new POS application scans only `com.zirocraft.pos`; it does not import or component-scan the legacy namespace.
3. The Maven packaged default main class is still `com.zirocraft.billingsoftware.BillingsoftwareApplication`. The POM explicitly says the default artifact remains legacy until the new-runtime cutover gate.
4. Legacy `application.properties` still configures `spring.jpa.hibernate.ddl-auto=update` and `spring.jpa.open-in-view=true`; it uses `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`.
5. The legacy `SecurityConfig` enables method security and a stateless JWT chain, but contains route-level role rules tied to legacy role names and a CORS localhost fallback.
6. Legacy `StoreContext` and `TenantConfig` are two separate ThreadLocal holders for store scope. Their coexistence requires an explicit compatibility/cleanup plan and complete call-site tracing.
7. No complete Tenant, Store, Identity, Membership, Authorization, Subscription, Entitlement, Order, Payment, Cash, Inventory, or Audit module exists under the new POS namespace in the inspected tree.
8. The WebSocket starter dependency is present in the POM, but no WebSocket/STOMP configuration class appears in the inspected source tree. The older threat matrix records a disabled legacy KDS containment state; keep that fail-closed posture unless current runtime evidence proves otherwise.

## 2A. Runtime and context verification pass (2026-12-02)

This pass inspected the current `main` source after PR #39. It is source/configuration evidence, not a locally executed packaged-JAR or production-runtime test.

### Runtime entry point and profiles

- **Verified configuration:** `pom.xml` explicitly configures Spring Boot Maven Plugin `mainClass=com.zirocraft.billingsoftware.BillingsoftwareApplication`; its adjacent comment says the packaged default remains legacy until the cutover gate.
- **Verified configuration:** the legacy entry point enables scheduling and async execution. The isolated `PosApplication` scans only `com.zirocraft.pos`.
- **Verified configuration:** `application-pos.properties` uses `POS_DB_URL`, `POS_DB_USERNAME`, and `POS_DB_PASSWORD`, with Hibernate `validate` and Open Session in View disabled. The default `application.properties` remains legacy and has `ddl-auto=update` and `open-in-view=true`.
- **CI packaging evidence:** the CodeQL workflow runs `./mvnw --batch-mode --no-transfer-progress -DskipTests package`; the quality workflow runs `-Pquality verify`. These commands build/package the project, but neither workflow retains the executable JAR as an artifact for manifest inspection.
- **Not yet verified:** the actual packaged JAR manifest/start-class and profile selection in deployment have not been inspected. The POM's configured main class is verified, while artifact/deployment behavior remains an evidence gap.

### Legacy store-context call-site trace

- `TenantFilter` clears `StoreContext` before processing, derives a store ID from the bearer token, validates the store, sets the context, and clears it in `finally`. It is registered in the Spring Security chain; servlet auto-registration is explicitly disabled in `SecurityConfig`.
- Store-scoped services/controllers and `AuditServiceImpl` read `StoreContext`. `OrderEventListener` establishes the event's explicit store ID on its async thread and clears it in `finally`.
- `ShiftCleanupTask` establishes a store scope for each active store and clears it in each loop iteration's `finally`. It is a scheduled job under the legacy application.
- `TenantConfig` declares an independent ThreadLocal and setter/getter/clear methods. Repository-wide source search found no production or test call sites beyond its own declaration; classify it as a **dead-code candidate**, not yet approved for deletion.
- **Test evidence and limits:** `TenantIsolationIntegrationTest` covers store-bound access tokens, session store binding, rejection of a soft-deleted store, and an unauthenticated legacy WebSocket handshake. It does not directly assert ThreadLocal cleanup, missing/invalid store-claim behavior, async listener cleanup, scheduled-job isolation, or TenantConfig usage. No dedicated tests for `OrderEventListener` or `ShiftCleanupTask` were found in the inspected test tree.
- **Residual risk:** cleanup is visible in the principal request/async/scheduled paths, but that does not prove context propagation across every executor or transaction boundary. The two context holders remain a maintenance hazard until callers and compatibility are exhaustively verified.

### Required follow-up

1. Build the exact CI packaging command and inspect the resulting executable JAR manifest/start-class; test each supported profile with safe test-only datasource settings.
2. Add focused tests for TenantFilter cleanup on success and exception, missing/invalid claims, async event scope isolation/cleanup, and scheduled per-store isolation/cleanup.
3. Confirm the absence of TenantConfig callers with a full repository search at the implementation commit; remove it only in a separate reviewed change with regression coverage.
4. Do not replace or consolidate context holders as a drive-by cleanup. Define the target Tenant/Store request context only under the approved tenant and authorization contracts.

## 2B. Realtime and SEC-11 response-property verification pass (2026-12-02)

- No application WebSocket/STOMP configuration or handler was found in the inspected legacy source tree. The WebSocket starter dependency is present. `SecurityConfig` applies `anyRequest().authenticated()`, and `TenantIsolationIntegrationTest` asserts an unauthenticated `/ws-ziro/info` request returns 401. This supports a fail-closed tested handshake path, not proof that all transport variants or authenticated store-scoped subscriptions are safe. Keep realtime disabled/not advertised; OAD-023 remains open.
- Several legacy controllers return persistence entities directly: `OrderController` returns `OrderEntity`/`OrderItemEntity`, `ShiftController` returns `ShiftEntity`, and `AuditController` returns `AuditLogEntity`. The User, Item, Category, and Recipe paths demonstrate explicit DTO usage.
- Existing order and user serialization tests exclude selected sensitive properties, but they are not complete role-specific response allowlists. `ShiftEntity` includes cash totals and variance; `AuditLogEntity` includes before/after JSON, details, IP/device metadata, and nested actor data. Direct entity responses make exposure dependent on persistence model and Jackson annotations.
- Treat these as P1 DTO/property-authorization risks and test gaps, not as proof every field leaks on every route. Add endpoint-level positive allowlists and negative forbidden-property assertions for each role, nested object, and collection route. Keep endpoint-specific DTOs; do not apply global entity serialization annotations.
- `OrderController.getSummary` selects the first authority from the authentication authority collection. Replace this with an explicit deterministic projection/authorization policy as part of the response-contract remediation.
- Detailed evidence and remediation sequence: `20_REALTIME_AND_SEC11_RESPONSE_PROPERTY_AUDIT.md`.

## 2C. Inventory balance and stock-ledger trace (2026-12-02)

- `ItemEntity.stock` (`tbl_items.stock`) and `StockLedgerEntity` (`tbl_stock_ledger`) both represent balance state. `StockLedgerRepository` is a bare JPA repository; no explicit reconciliation contract was found in the inspected source tree.
- `ItemServiceImpl.add` persists the requested initial stock and emits a general audit event, but does not create a stock-ledger opening event. Ledger history therefore cannot independently reconstruct the item balance from first creation without a trusted opening snapshot/event.
- `ItemServiceImpl.update` writes an `ADJUSTMENT` ledger row and updates item stock when the requested stock changes, within a transactional method.
- `InventoryEngine` locks the relevant item row, updates item balance and writes ledger entries transactionally. For BOM products it mutates ingredient items rather than finished-product stock; for products without recipes it mutates the product item.
- `OrderServiceImpl.voidOrder` calls the engine with `VOID`, which follows the engine's IN/restoration branch. Full exactly-once behavior across all order edit/refund/return states is not yet proven.
- The engine accepts integer absolute quantity while item/ledger quantities are decimal(19,4); fractional quantity behavior requires call-site and policy verification.
- Detailed evidence: `21_INVENTORY_BALANCE_AND_LEDGER_SOURCE_AUDIT.md`. No inventory source-of-truth decision is approved and no production data inconsistency is asserted.

## 2D. Order lifecycle and V9 unmapped-table verification pass (2026-12-02)

- Checkout, order edit, pending-payment finalization and void paths were traced through `OrderController`, `OrderServiceImpl` and `InventoryEngine`. Checkout/edit/void execute under service transactions and lock shift/order/item records in the observed paths; MySQL concurrency and rollback behavior still require dedicated tests.
- Order numbering uses a store/business-date count query plus one. It does not use V9 `tbl_order_counters`; that table is referenced by test cleanup only. V9's unique store/order-number key can reject collisions but does not make count-and-increment atomic.
- Checkout has an idempotency pre-check and V9 has a unique `(store_id, idempotency_key)` key. Concurrent duplicate behavior and deterministic rollback/API response are not covered by the inspected tests.
- Existing tests cover cash/non-cash/pending void, stock restoration, shift reversal, edit deltas, omitted cart lines, duplicate cart lines, invalid quantities/payment methods, closed shift and cross-store denial. They do not establish concurrent numbering/idempotency, deadlock/retry, fractional quantities, refund/return/cancellation, or approval/token/policy workflows.
- `OrderRequest.CartItem.qty` is Integer and edit/void paths use `BigDecimal.intValue()`, while V9 order-line, stock, ledger and recipe quantities are DECIMAL(19,4). Fractional POS sale-unit policy remains a decision.
- No refund implementation was found in the inspected production source tree. V9 contains `REFUNDED` and `REFUND` schema vocabulary; this is not evidence of a working refund flow. No separate refund, return or cancellation endpoint was found in the inspected OrderController.
- DDL and repository-wide source search confirm four unmapped V9 tables: `tbl_account_tokens`, `tbl_store_policies`, `tbl_order_counters`, and `tbl_approvals`. The order counter has test-fixture cleanup usage but no production consumer. Ownership and lifecycle remain open under OAD-026/OAD-033.
- Detailed evidence: `22_ORDER_LIFECYCLE_AND_V9_TABLE_SOURCE_AUDIT.md`. No runtime/schema/policy changes are authorized.

## 2E. Audit, payment, and financial finalization verification pass (2026-12-02)

- Tenant `AuditLogEntity` is mutable and uses a standard repository; V9 `tbl_audit_logs` has no append-only UPDATE/DELETE triggers. Platform audit differs: `PlatformAuditLogEntity` is `@Immutable` and V9 has UPDATE/DELETE rejection triggers for `tbl_platform_audit_logs`.
- Tenant audit service call sites are sparse. Shift open, expense creation and close have no explicit audit call. Order events use `@Async @EventListener` and call audit asynchronously; no transactional outbox or durable delivery guarantee is established.
- `AuditController` is owner-only but returns `AuditLogEntity` directly and converts all read exceptions into an empty list, obscuring failure.
- Legacy payment is represented by order-level `paymentStatus` and `paymentMethod`. Checkout records one method/status; pending payment permits only a single full settlement and rejects PARTIAL. No payment-attempt, settlement, refund, or cash-movement implementation/table was found in the inspected tree/V9 baseline.
- Paid-order void restores inventory and subtracts local shift sales aggregates; it does not establish an external cash/card refund or provider reversal. V9 `REFUNDED`/ `REFUND` vocabulary is not an implemented workflow.
- Shift close is a cash-count snapshot for one shift. No period finalization run, readiness snapshot, immutable financial report snapshot, or post-finalization adjustment implementation was found. OAD-035's coordinator pattern is accepted, but detailed period and data ownership remain open.
- Detailed evidence and missing verification: `24_AUDIT_PAYMENT_AND_FINANCIAL_FINALIZATION_SOURCE_AUDIT.md`. OAD-010, OAD-027, OAD-031 and OAD-035 remain decision gates; no runtime/schema/accounting/payment-gateway changes are authorized.
 
## 2F. Pricing, tax, discount, and receipt verification pass (2026-12-02)

- Legacy `PricingEngine` applies service charge to subtotal, tax to subtotal plus service, then rounds gross total to the nearest 500 using HALF_UP. The 500 quantum is hardcoded and is not currency/tender/policy-aware.
- `SettingServiceImpl` lazily creates defaults of Rp, 11% tax, 5% service and Rp100,000 float. `SettingController` accepts/returns the persistence entity; inspected service path has no rate/range validation. Updating settings copies store name, float, tax and service but not currency symbol/day-close hour.
- Checkout derives line price from the server catalog; client price and total are not trusted for persisted calculation. Checkout sets discount to zero; no discount/promotion application path was found in inspected production source.
- Per-line tax/discount/service/modifier snapshot columns exist in entity/V9 DDL but are not populated in inspected checkout/edit paths.
- Active-order edit recalculates subtotal using current catalog price but leaves existing line `basePrice`/`finalPrice` snapshots unchanged, creating a possible mismatch after catalog price changes.
- Receipt snapshot is created for paid checkout/payment; serializer exceptions are caught and only logged, allowing paid order persistence without a receipt snapshot. Snapshot omits payment method and currency identity; receipt recovery/reprint and policy-version behavior are unverified.
- OAD-015 remains partially resolved. Detailed evidence: `25_PRICING_TAX_DISCOUNT_AND_RECEIPT_SOURCE_AUDIT.md`. No tax, currency, discount, commercial, API, runtime or schema policy is approved.
 
## 2G. Customer, loyalty, promotion, and voucher verification pass (2026-12-02)

- No dedicated customer entity/repository/service/controller/API or V9 customer table was found. Orders accept only free-text `customerName`, defaulting to `Walk-in`; there is no stable customer ID or customer order-history contract in the inspected path.
- Global `UserEntity` is internal authentication identity and `MembershipEntity` is store-scoped operator authorization. Neither is a customer or loyalty account.
- No loyalty account, points ledger, earn/redeem, expiry, adjustment or reversal model was found in source or V9 DDL.
- No promotion/campaign/voucher entity, API, redemption service or V9 table was found. Checkout sets order discount to zero; existing discount columns are not evidence of a working promotion lifecycle.
- The canonical OAD register has no dedicated CRM/customer/loyalty/promotion decision. OAD-014 Catalog and OAD-015 Pricing do not approve those domains.
- Detailed evidence and missing tests: `26_CUSTOMER_LOYALTY_PROMOTION_AND_VOUCHER_SOURCE_AUDIT.md`. No customer identity, loyalty, marketing, promotion, voucher, discount or schema policy is approved.
 
## 2H. Catalog, product, category, and recipe verification pass (2026-12-02)

- V9 catalog has only Category and Item tables; Item combines catalog identity/pricing/cost with stock. No variant, modifier/add-on, bundle, unit conversion, price list, serial/lot/expiry, or service-duration extension was found. OAD-014 remains OPEN.
- Item update accepts `categoryId` in `ItemRequest` but never resolves or assigns it; no category update endpoint was found. Multipart controllers manually deserialize JSON and do not invoke Bean Validation with `@Valid`.
- Category soft-delete has no active-item guard/reassignment policy. The category image is deleted before the database soft-delete operation.
- Item create uploads before DB persistence; item image replacement deletes old file before new upload. External asset operations are not atomic with DB transactions and have no durable cleanup/reconciliation path.
- V9 has no per-store unique SKU/barcode constraints and ItemService has no duplicate check. Intended identifier uniqueness remains undecided.
- Recipe replacement deletes prior rows and inserts the submitted map; successful changes do not retain revisions or consumption-time snapshot. Audit stores only ingredient count. Self-reference/cycle prevention was not found. OAD-030 and OAD-013 remain open.
- Detailed evidence and test gaps: `27_CATALOG_PRODUCT_CATEGORY_AND_RECIPE_SOURCE_AUDIT.md`. No catalog, schema, asset, inventory or vertical policy is approved.
 
## 2I. Identity, membership, role, and permission verification pass (2026-12-02)

- Legacy `UserEntity` is a global internal login identity; `MembershipEntity` is a direct store-scoped role assignment. Neither is a customer identity. V9 has no tenant-membership or separate store-assignment table; OAD-001/OAD-004 remain OPEN.
- The six legacy store roles are applied through route matchers and a current-role lookup on each request. Selected role tests pass, but no centralized application-service permission evaluator or complete OAD-024 assignment lifecycle enforcement was found.
- Platform membership/permission entities, repositories, DDL, and append-only platform audit storage exist, but no platform authentication/session/evaluation/enforcement consumer or audit producer was found in the inspected production tree. The four-value legacy PlatformRole enum differs from the six-role Central Platform proposal.
- Password login lockout, store selection, persisted STORE sessions, hashed refresh rotation/reuse detection, logout, and membership revalidation exist. MFA and account-token flows were not found. Supervisor PIN verification does not update its persisted attempt/lock fields or bind a durable approval to a specific actor.
- Access request checks validate persisted session and membership; ordinary-request `last_seen_at` update and password-change invalidation are not established. Detailed source evidence and missing tests: `28_IDENTITY_MEMBERSHIP_AND_AUTHORIZATION_SOURCE_AUDIT.md`.
- No identity, role, permission, platform access, MFA, PIN, JWT, API, schema, or runtime policy is approved by this audit.

## 2J. Store configuration, lifecycle, and Business Calendar verification pass (2026-12-02)

- Tenant has a persisted status, but inspected store selection and TenantFilter do not enforce it. Store has no lifecycle status, timezone, operating mode, or vertical assignment; OAD-001/OAD-002 remain OPEN.
- `tbl_settings.day_close_hour` is mapped but unused. Settings GET creates hard-coded defaults; update omits currency symbol and day-close hour. `tbl_store_policies` is an unmapped JSON registry table and OAD-026 remains OPEN.
- No Business Calendar, Business Date policy, period, or cursor exists. Shift opening uses JVM-default `LocalDate.now()`; orders inherit Shift date. Selected recent-order/dashboard windows use fixed Asia/Jakarta and `created_at`, not Store Business Date.
- GAP-053–GAP-057 added. Detailed evidence and missing tests: `29_STORE_CONFIGURATION_LIFECYCLE_AND_BUSINESS_CALENDAR_SOURCE_AUDIT.md`.
- OAD-006 owner-approved principles remain authoritative, but detailed DST, event attribution, offline trust, persistence and transition semantics remain open. No Store, calendar, settings, schema or runtime policy is approved by this audit.

## 3. Verified implementation gaps

| ID | Priority | Area | Current evidence | Gap / consequence | Required next evidence or action | Decision dependency |
|---|---|---|---|---|---|---|
| GAP-001 | P0 | Runtime cutover | POM explicitly configures legacy `mainClass`; `PosApplication` is separately selectable | New architecture is not the configured packaged default | Inspect executable JAR manifest/start-class and CI/deployment profile selection; define cutover, migration and rollback gates | OAD-017, OAD-032, OAD-033, OAD-034 |
| GAP-002 | P0 | Persistence safety | Legacy `application.properties` has `ddl-auto=update`; `open-in-view=true` | Legacy startup may mutate schema implicitly and retain persistence context across web response | Keep new runtime isolated; require explicit migration ownership and validate-only mode; test packaged profiles | OAD-017, OAD-032 |
| GAP-003 | P0 | New modular domain implementation | New namespace has only bootstrap, package markers, IDs and architecture rules | No complete new business module or production use case exists | Build the first approved vertical-agnostic Core slice only after OAD prerequisites and module contract | OAD-001, OAD-004, OAD-006, OAD-027, OAD-032 |
| GAP-004 | P0 | Tenant/store foundation | Legacy Tenant/Store entities and services exist; new namespace has only ID value objects; OAD-001 open | No approved new membership/cardinality model or end-to-end scoped query enforcement | Finish OAD-001 evidence and owner decision; then design Tenant, Store, membership and scoped repository contracts | OAD-001 |
| GAP-005 | P0 | Authorization enforcement | Legacy route rules use hard-coded `ROLE_*` authorities; OAD-004 and OAD-024 open; new namespace has no authorization module | No approved scoped assignment model or central application-layer evaluator in new runtime | Resolve role assignment and administrative governance; define permission vocabulary/evaluator; negative service-level tests | OAD-004, OAD-024, OAD-025 |
| GAP-006 | P0 | Realtime security | WebSocket dependency is present; no STOMP/WebSocket config class in inspected tree; OAD-023 open | Do not assume realtime capability is safely implemented or available | Preserve disabled/fail-closed posture; confirm no endpoint exposure in packaged runtime; decide whether realtime remains in MVP | OAD-023 |
| GAP-019 | P1 | Inventory opening balance and ledger completeness | Item creation persists initial `tbl_items.stock` but does not append an opening ledger row; later adjustments and order/BOM mutations write ledger entries | Ledger cannot reconstruct balances from first creation without an opening snapshot/event; `tbl_items.stock` and ledger after-balance can drift | Define approved opening event and reconciliation invariant; add transactional MySQL tests for every stock mutation path | OAD-026, OAD-032, OAD-033 |
| GAP-020 | P1 | Inventory source-of-truth and BOM semantics | Item balance and stock ledger both store balance representations; recipe path mutates ingredients rather than finished product stock | No explicit reconciliation contract; recipe changes/reversals and fractional quantities need defined semantics | Trace all mutation call sites; decide authority, idempotency, recipe revision and fractional quantity rules; test concurrency/rollback on MySQL | OAD-030, OAD-032, OAD-033 |
| GAP-021 | P1 | Order number allocation | Runtime uses count-by-store/business-date + 1; V9 `tbl_order_counters` has no production consumer; unique order number key exists | Concurrent checkout can calculate the same next number and one transaction can fail on uniqueness | Decide allocation invariant and implement atomic counter/locking only after OAD; add deterministic MySQL concurrency tests | OAD-010, OAD-032, OAD-033 |
| GAP-022 | P1 | Checkout idempotency under concurrency | Application pre-check plus V9 unique `(store_id,idempotency_key)` constraint; no concurrent duplicate integration test found | Concurrent duplicate requests may race at the constraint; deterministic response and rollback behavior are not established | Add same-key concurrent submission test and verify no duplicate order, stock mutation, or ledger row | OAD-010, OAD-032 |
| GAP-023 | P1 | Order lifecycle completeness | Checkout/edit/pay/void exist; no refund/return/cancel endpoint or production refund implementation found in inspected tree; V9 has REFUNDED vocabulary | Cancellation, return, refund, partial payment and post-fulfillment correction contracts remain incomplete/unverified | Resolve lifecycle and payment decisions before adding workflows; keep schema vocabulary distinct from implemented capability | OAD-009, OAD-010, OAD-031, OAD-035 |
| GAP-024 | P1 | Fractional order quantity contract | API quantity is Integer; service uses `BigDecimal.intValue()`; V9 order/stock/ledger/BOM quantities are DECIMAL(19,4) | Fractional quantities cannot be submitted and persisted fractional quantities would be truncated by current conversion paths | Decide supported sale units/precision and rounding; add conversion and MySQL persistence tests before widening API | OAD-010, OAD-030, OAD-032 |
| GAP-025 | P1 | Four unmapped V9 table lifecycles | No production mappings/consumers found for account tokens, store policies, order counters, approvals; counter appears only in test cleanup | Token, policy, numbering and sensitive-action approval lifecycle/ownership remain unresolved | Resolve table ownership and contracts; do not map/drop/repurpose by inference | OAD-026, OAD-033 |
| GAP-026 | P1 | Employee Shift vs Cash Session ownership | OAD-009 approves Cash as a distinct Core domain/lifecycle; legacy ShiftEntity/V9 tbl_shifts embed opening cash, cash/non-cash sales, expenses, expected/actual cash and variance; OrderServiceImpl also mutates shift revenue; V9 has no dedicated Cash Session/movement or payment table | Legacy model conflates employee shift and cash accountability; target boundaries, cash-point cardinality and handover remain incomplete | Complete OAD-009 detailed design; keep shift and cash lifecycle separate; do not split/migrate legacy tables before approved contract | OAD-008, OAD-009 |
| GAP-027 | P1 | Same-store shift action authorization | /shifts/** permits cashier, supervisor, admin and owner; close/expense service verifies store membership but does not compare actor with shift owner or enforce explicit delegation | Any authorized same-store member in those roles can attempt close/expense on another member's open shift; intended delegation policy is unapproved | Resolve OAD-008 role/ownership/transfer matrix; add same-store cross-member negative/positive tests and service-level enforcement | OAD-004, OAD-008, OAD-024 |
| GAP-028 | P1 | Shift/cash amount request validation | Expense/open/close accept untyped Map payloads and have no explicit non-null/range validation in controller/service; V9 only has expense CHECK(amount > 0), no equivalent shift amount checks | Invalid amounts may reach persistence and produce DB-level errors; stable domain validation and opening/actual cash rules are undefined | Define amount/precision/range rules; use typed validated request contracts and stable errors after owner policy; test null/zero/negative/precision/overflow | OAD-009, OAD-018 |
| GAP-029 | P1 | Shift and expense audit evidence | ShiftServiceImpl has no AuditServiceImpl calls for open, expense creation or close; tenant AuditLogEntity/Repository remain mutable and V9 tenant audit table has no append-only triggers; observed audit call sites are sparse; async order audit is not a durable outbox; AuditController hides read failures as an empty list | Business lifecycle events lack explicit durable actor-attributed audit evidence in inspected source | Define atomic audit events and failure policy; test successful and failed audit persistence before implementing | OAD-027, OAD-009 |
| GAP-030 | P1 | Store-local shift Business Date | openShift assigns LocalDate.now() using JVM default timezone; no Business Calendar/Store timezone resolution in the call path | Shift Business Date may not follow Store-local timezone/cutoff for multi-timezone operation | Integrate only through approved Business Calendar contract; add timezone, DST, cutoff and historical-attribution tests | OAD-006 |
| GAP-031 | P1 | Tenant audit integrity and delivery | Mutable tenant audit entity/repository; no V9 append-only tenant audit triggers; order audit is asynchronous without durable outbox evidence; sparse business-action calls; read failures hidden as empty history | Critical business history is not proven atomic, durable, tamper-resistant or complete | Define event/actor/atomicity/failure/retention contract; add failure-injection, replay, immutability and read-error tests | OAD-027 |
| GAP-032 | P1 | Payment records and settlement lifecycle | Legacy order stores one payment method/status; no payment attempt, settlement, refund or cash-movement entity/table/flow found; PARTIAL payment is rejected | Split tender, partial settlement, provider evidence, fees, settlement reconciliation and payment reversals are unsupported/unverified | Resolve OAD-010/OAD-031; design payment attempt/settlement lifecycle and MySQL idempotency/reconciliation tests before schema changes | OAD-010, OAD-031 |
| GAP-033 | P1 | Paid void versus refund semantics | Paid void restores stock and subtracts shift aggregates; no customer/provider refund flow; V9 REFUNDED/REFUND vocabulary only | Local order/shift reversal can be mistaken for returning funds; refund and void semantics are not established | Define paid cancellation, refund, partial refund, provider reversal, approval and idempotency contracts; add adversarial tests | OAD-010, OAD-027, OAD-031 |
| GAP-034 | P1 | Financial-period finalization | Shift close records physical cash and variance; no period finalization run, cross-domain readiness snapshot, immutable financial snapshot or adjustment flow found | Shift close cannot establish reconciled, immutable store-period financial reporting | Resolve period identity, domain readiness, source watermark, snapshot owner, exception policy and recovery before implementation | OAD-006, OAD-027, OAD-035 |
| GAP-035 | P1 | Pricing, tax, and rounding policy | Legacy formula applies service to subtotal, tax to subtotal plus service, and hardcodes nearest-500 rounding; lazy defaults hardcode Rp/11%/5% | Legacy formula/defaults are not established as approved currency-, jurisdiction-, tender- or effective-date-aware policy | Resolve currency, tax inclusion/jurisdiction, service charge, calculation order, tender rounding and effective dating; add boundary tests | OAD-015 |
| GAP-036 | P1 | Discount and per-line pricing lifecycle | Checkout forces order discount to zero; no discount/promotion application path found; line tax/discount/service/modifier snapshot fields are not populated in inspected paths | Discount eligibility/stacking and line-level calculation evidence are not implemented/verified | Define discount model, authority, stacking, allocation and snapshot semantics before implementing; add adversarial pricing tests | OAD-010, OAD-015 |
| GAP-037 | P1 | Editable order price snapshot consistency | Active-order edit recalculates subtotal from current catalog price but does not update existing line base/final price snapshots | Existing line snapshots can disagree with line subtotal and subsequent receipt after catalog price changes | Define accepted-order price amendment semantics; preserve price/policy provenance and test catalog price changes during pending order edits | OAD-010, OAD-015 |
| GAP-038 | P1 | Receipt snapshot reliability and completeness | Receipt serialization exceptions are swallowed; snapshot omits payment method/currency identity and has no verified recovery/reprint/versioning contract | Paid orders may persist without a receipt snapshot; receipt evidence may be incomplete or unrecoverable | Define receipt issuance/completeness/failure/recovery/reprint contract and test serialization failure, immutability and historical reproducibility | OAD-010, OAD-015, OAD-018, OAD-027 |
| GAP-039 | P1 | Customer identity and order relationship | Order stores only free-text `customer_name` with Walk-in default; no customer profile/master, stable customer reference, API or customer history contract found; internal users/store memberships are distinct | No reliable customer identity, deduplication, customer attribution or customer-scoped order history capability | Obtain owner decision on MVP and tenant/brand/store ownership; define separate customer identity, privacy, lifecycle and order-reference contracts before implementation | New owner decision required; do not infer from OAD-014/015 |
| GAP-040 | P2 | Loyalty account and points ledger | No customer loyalty account, points ledger, earn/redeem, expiry, adjustment or reversal lifecycle found in source/V9 DDL | Loyalty balances and point liability cannot be reconstructed or safely redeemed | Decide whether loyalty is in scope and its store/tenant/brand boundary; if approved, design append-only idempotent points ledger and void/refund reversal contract | New owner decision required |
| GAP-041 | P2 | Promotion and voucher lifecycle | No campaign/promotion/voucher model or redemption flow found; checkout discount remains zero and discount snapshot columns are not a redemption implementation | Eligibility, usage limits, stacking, secure voucher redemption, budget and reversal are undefined | Decide scope and commercial policy; coordinate with OAD-010/012/015/027 and payment/receipt snapshots before implementation | New owner decision required; related OAD-010/012/015/027 |
| GAP-042 | P1 | Catalog/product model and vertical extensions | Category/Item is a simple single-category item model with stock embedded; no variant/modifier/add-on, bundle, unit conversion, serial/lot/expiry, service-duration or vertical extension found | Current legacy model is not evidence of an approved universal catalog model | Resolve universal versus vertical-specific fields, product identity, variants/modifiers and units before target catalog implementation | OAD-014 |
| GAP-043 | P1 | Catalog lifecycle and request validation | Item update ignores request categoryId; no category update endpoint; multipart controllers bypass Bean Validation annotations; category soft-delete has no active-item policy | API accepts fields it does not apply and malformed data may bypass declared DTO validation; active items may reference hidden categories | Define category reassignment/deletion policy and validated API contracts; add multipart boundary and active-reference tests | OAD-014, OAD-018 |
| GAP-044 | P2 | SKU/barcode identity constraints | No per-store unique SKU/barcode DDL constraint or explicit duplicate check/normalization contract found | Duplicate identifiers can exist; lookup and scan behavior is undefined | Decide identifier cardinality, normalization, symbologies and per-store uniqueness before adding constraints | OAD-014 |
| GAP-045 | P1 | Catalog asset/database consistency | Upload/delete operations happen before DB transaction outcome; replacement deletes old file before new upload; no durable cleanup/reconciliation path found | Failed upload/DB operations can leave orphaned assets or persisted URLs pointing to missing files | Define storage lifecycle, staged replacement, cleanup/retry and reconciliation contract; test injected failures | OAD-018, OAD-027 |
| GAP-046 | P1 | Recipe revision and cycle integrity | Recipe updates delete/reinsert current mapping with count-only audit; no revision/consumption snapshot or self/cycle rejection found | Historical order consumption cannot be tied to a retained recipe revision; cyclic/self-referencing BOM behavior is not explicitly guarded | Resolve recipe revision/effective-date/consumption snapshot and cycle policy; add MySQL history, cycle and concurrency tests | OAD-013, OAD-030 |
| GAP-017 | P1 | Response DTO/property authorization (SEC-11) | Legacy Order, Shift, and Audit controllers return persistence entities directly; selected serialization exclusions/tests exist but no complete role-specific property allowlists | Persistence model changes can alter API output; shift financial and audit metadata fields lack explicit endpoint field policy | Introduce endpoint-specific DTOs, define role-aware property allowlists, and add positive/negative endpoint tests across nested and collection responses | OAD-004, OAD-024, OAD-018 |
| GAP-018 | P1 | Realtime endpoint verification | WebSocket starter exists; no app handler/config found; unauthenticated `/ws-ziro/info` test returns 401 | Tested handshake is fail-closed but authenticated transport/subscription/store authorization and packaged mappings remain unverified | Keep disabled; test all transport paths and packaged handler mappings before any activation | OAD-023 |
| GAP-007 | P1 | Scope context lifecycle | `TenantFilter`, `OrderEventListener`, and `ShiftCleanupTask` set/clear `StoreContext` in visible request/async/scheduled paths; `TenantConfig` has no discovered callers | Main-path cleanup is visible but not directly tested; duplicate holder remains dead-code/compatibility risk; full executor propagation is unproven | Add exception-path, async and scheduled cleanup/isolation tests; confirm dead-code candidate with full search; define one target context contract | OAD-001, OAD-004 |
| GAP-008 | P1 | Configuration hardening | Legacy CORS reads `CORS_ALLOWED_ORIGIN` directly and falls back to localhost; datasource/JWT use environment placeholders | Configuration validation, per-environment origins, startup failure semantics, and secrets management need explicit tests | Move new runtime configuration to typed properties; reject unsafe production defaults; profile-specific tests | OAD-022, OAD-023 |
| GAP-009 | P1 | Identity and credential lifecycle | Legacy identity/session/token entities exist; V9 trace identifies unmapped `tbl_account_tokens`; OAD-025 open | Account activation, recovery, PIN delivery/lockout and approval attribution are not a completed contract | Trace token consumers; decide PIN lifecycle; test expiry, replay, lockout and revocation | OAD-025 |
| GAP-010 | P1 | Audit durability | Legacy audit entities/services exist; OAD-027 only partially resolved; threat matrix requires audit failure policy | Entity presence does not prove atomic audit, append-only controls, or complete actor/scope evidence | Specify audit contract and mutation atomicity; inject audit persistence failure in critical flows | OAD-027 |
| GAP-011 | P1 | API contract and error model | Legacy controllers/DTOs coexist; OAD-018 and OAD-028 open | No approved new API compatibility/version/error registry contract | Define new API baseline and stable error catalogue before exposing new module endpoints | OAD-018, OAD-028 |
| GAP-012 | P1 | Order/payment/financial model | Legacy `OrderEntity` and service carry multiple lifecycle concerns; OAD-010–012 and OAD-031 remain detailed/open | Existing entity model is not evidence of target payment/refund/finalization semantics | Separate order commitment, payment attempts/settlement, fulfillment and financial finalization contracts; add concurrency/failure tests | OAD-010, OAD-011, OAD-012, OAD-031, OAD-035 |
| GAP-013 | P1 | Inventory ownership | Legacy item stock and stock ledger both exist; V9 trace flags overlapping source-of-truth risk | Potential dual balance authority and unclear reservation/physical issue/consumption semantics | Trace every stock mutation and report; define one ledger authority and vertical-owned trigger policies | OAD-013, OAD-029, OAD-030 |
| GAP-014 | P1 | Subscription and entitlement | OAD-003 and OAD-020 now have decision briefs but remain OPEN; no new module exists | Subscription/billing implementation is not authorized and must not be inferred from brief recommendations | Obtain owner decisions; keep billing control-plane and POS enforcement boundaries separate | OAD-003, OAD-020, OAD-024 |
| GAP-015 | P2 | Module boundary enforcement | ArchUnit rules exist; some rules use `allowEmptyShould(true)`; only a small number of real modules exist | Rules for empty packages cannot prove actual module isolation or contract discipline | As modules appear, remove/narrow empty allowances and add forbidden/allowed dependency tests | Architecture baseline; no OAD closure required |
| GAP-016 | P2 | Verification evidence | Context smoke test uses isolated H2; Testcontainers baseline exists for legacy; full new-module MySQL evidence absent | Context startup is not migration, MySQL transaction, authorization, or business correctness evidence | Add MySQL 8.4 Testcontainers evidence per implemented module and migration; add adversarial and concurrency suites | OAD-017, OAD-022 and relevant domain OADs |

| GAP-047 | P1 | Platform operator authorization | Platform role/permission entities, repositories, V9 tables, and immutable audit persistence exist; no platform auth/session/evaluator/enforcement or audit producer found | Platform persistence is not an enforceable Central Platform control plane; legacy four-role enum differs from six-role proposal | Define separate platform principal/session audience, permission evaluator, admin lifecycle, and audit producer after architecture approval | ZP-ARCH-014; platform governance |
| GAP-048 | P1 | Tenant membership and Store assignment | Legacy/V9 has direct user-to-store membership; no tenant-membership or separate store-assignment table | OAD-001 recommended model is not implemented; direct store membership cannot settle tenant membership or scope inheritance | Owner decision on OAD-001 and OAD-004; then model explicit membership/assignment lifecycle and cross-tenant integrity | OAD-001, OAD-004 |
| GAP-049 | P1 | Service-boundary authorization and role governance | Route-level matchers and selected role tests exist; no centralized service permission evaluator or complete OAD-024 grant lifecycle enforcement found | Direct application-service invocation and role-escalation paths lack a demonstrated uniform authorization contract | Define permission contracts and enforce actor/target/scope checks in application services after owner decisions | OAD-004, OAD-024, OAD-027 |
| GAP-050 | P1 | Account recovery and account-token lifecycle | V9 `tbl_account_tokens` has no observed production entity/repository/service consumer | Password reset, email verification, and invitation token lifecycle are not established | Specify hashed one-time token issuance, expiry, consumption, revocation, enumeration resistance, and audit before implementation | Credential/recovery OAD; OAD-027 |
| GAP-051 | P1 | MFA and supervisor PIN assurance | No MFA implementation found; PIN verifier does not update persisted attempts/lockout or bind approval evidence to actor | Sensitive step-up assurance is not demonstrated; PIN is not MFA or a complete approval record | Owner decision and detailed OAD-025 design; add enrollment/challenge/recovery and PIN adversarial tests | OAD-025, OAD-027 |
| GAP-052 | P1 | Session lifecycle consistency | STORE session/refresh flow exists; ordinary requests do not update lastSeenAt (successful refresh does); PASSWORD_CHANGED revoke reason has no observed consumer; PLATFORM lifecycle absent | Idle-timeout meaning depends on client refresh behavior, credential-change revocation is not established, and platform session scope remains scaffolding | Define idle/absolute/session audience semantics, password-change revocation, and platform session audience; implement MySQL-backed revocation/race tests after policy approval | OAD-005, OAD-025; credential lifecycle |

| GAP-053 | P1 | Store timezone and operating configuration | V9/StoreEntity have no timezone, operating mode, or Store vertical assignment; OAD-006 assigns timezone/operating config ownership to Store | Business Date and Store behavior cannot be resolved from a Store-owned configuration source; OAD-002 vertical scope is also open | Define Store configuration ownership and effective-dated timezone/operating attributes after OAD decisions | OAD-001, OAD-002, OAD-006 |
| GAP-054 | P1 | Business Calendar and Business Date policy | No calendar/policy/period/cursor implementation; Shift uses JVM-local date and orders inherit Shift Business Date | Legacy Business Date is not Store-policy-derived; DST, cutoff changes, late/offline events and historical attribution are unhandled/unverified | Complete OAD-006 detailed design and implement shared Business Date resolution with MySQL concurrency/immutability tests | OAD-006, OAD-027, OAD-032 |
| GAP-055 | P1 | Store configuration and policy registry | Settings GET persists hard-coded defaults; update omits currency/day-close fields; day-close unused; `tbl_store_policies` has no consumer | Read-side mutation and partial settings contract can establish incomplete configuration; JSON policy ownership/validation unresolved | Separate typed Store configuration from domain settings; decide OAD-026 registry vs typed columns before mapping | OAD-026, OAD-033 |
| GAP-056 | P1 | Business Date reporting attribution | Selected reports use fixed Asia/Jakarta and created_at windows while Order/Shift persist business_date | Reports can disagree with Store Business Date around timezone/cutoff boundaries; event-time semantics are not uniform | Declare date basis per report and use shared Business Calendar attribution where appropriate; test multi-zone/cutoff boundaries | OAD-006, OAD-015, OAD-027, OAD-035 |
| GAP-057 | P1 | Tenant and Store lifecycle enforcement | Tenant status exists, but store selection and TenantFilter check Store soft-delete only; Store has no lifecycle status | Tenant suspension/closure and Store lifecycle denial semantics are not established for existing/new sessions | Define Tenant/Store lifecycle transitions, session revocation, background-job behavior and audit after OAD-001 | OAD-001, OAD-027 |
| GAP-058 | P1 | Terminal registry and lifecycle | Legacy db/schema.sql defines tbl_terminals and tbl_shift_sessions, but the V9 Testcontainers schema has neither; no production terminal entity/repository/service/API consumer was found | Legacy DDL may be mistaken for an active runtime capability; terminal ownership, enrollment, lifecycle and Store scope are not implemented in the inspected runtime | Decide whether a terminal registry is required and define Store scope, enrollment, activation/deactivation, reassignment, deletion and audit before persistence/API work | OAD-007, OAD-004, OAD-027, OAD-032, OAD-033 |
| GAP-059 | P1 | Trusted terminal identity and session binding | OrderRequest accepts client-supplied terminalId and forwards it to audit without registry validation; STORE sessions store User-Agent/IP only and have no terminal/device binding | Audit attribution can be mistaken for verified device provenance; shared-terminal and per-device session security are undefined | Decide terminal/device identity and session-binding model, including shared terminal concurrency and revocation, before accepting terminalId as trusted context | OAD-007, OAD-004, OAD-025, OAD-027 |

| GAP-060 | P1 | Fulfillment authority and transition contract | Legacy Order fulfillment accepts client-supplied enum values and checks only ordinal monotonicity; OAD-029 remains OPEN | No explicit transition graph, prerequisites, derived-state contract, partial-fulfillment semantics, or vertical/channel applicability is enforced | Resolve OAD-029; define allowed transitions and derivation/override contract, then add adversarial and concurrency tests | OAD-010, OAD-029, OAD-027 |
| GAP-061 | P1 | Kitchen item transition and actor evidence | Legacy item Kitchen status accepts any enum value; service does not receive acting principal and async event uses Order creator email | Item VOID semantics, station authority, transition prerequisites, and reliable actor-attributed audit are not established | Define item lifecycle/station/actor contract; add transition, role, station, audit-failure and concurrent-update tests | OAD-023, OAD-027, OAD-029 |
| GAP-062 | P1 | Stable and consistent HTTP error contract | `ApiErrorResponse` has no stable machine-readable code or correlation ID; `BusinessException` broadly maps to 400; filter-chain failures may bypass the MVC advice envelope; exception-derived reasons can be returned verbatim | Equivalent failures can produce inconsistent status/envelope semantics, internal exception details may be exposed, and clients lack stable error identifiers across MVC/security paths | Classify business/authentication/authorization/not-found/conflict errors; define safe message and field-error rules, stable code registry, correlation propagation and uniform MVC/filter handling; add cross-layer contract and redaction tests after owner approval | OAD-018, OAD-028, OAD-027 |
| GAP-063 | P1 | API version compatibility governance | `server.servlet.context-path=/api/v1.0` exists, but controller mappings are unversioned and no approved coexistence, deprecation, sunset, compatibility-window or contract-test policy was found | The current path prefix does not establish version semantics or protect existing clients from breaking changes | Approve versioning mechanism and client coexistence/deprecation policy; publish canonical OpenAPI contract and compatibility checks before changing API paths or payloads | OAD-018 |

## 4. OAD decision readiness map

Decision briefs prepared and merged are recommendations only:
- OAD-001 — Tenant and Store Relationship: brief #29; Option B recommendation; OPEN.
- OAD-002 — Business Type Scope: brief #36; Option B recommendation; OPEN.
- OAD-003 — Plan and Capability Scope: brief #37; Option C recommendation; OPEN.
- OAD-004 — Role Assignment Scope: brief #30; Option C recommendation; OPEN.
- OAD-020 — Subscription Billing Scope: brief #38; Option B recommendation; OPEN.
- OAD-024 — Administrative Role Governance: brief #31; Option A + guardrails recommendation; OPEN.

Other high-impact partially resolved or open areas requiring detailed design include OAD-006 through OAD-019, OAD-023, OAD-025 through OAD-035. Their status must be checked in the current OAD register before implementation; this register does not restate or override their owner decisions.

## 5. Recommended execution sequence

### Track A — governance and domain decisions
1. Owner review of OAD-001, OAD-004 and OAD-024 because they gate tenant/store scope and authorization.
2. Continue detailed technical design for already partially resolved lifecycle principles without inventing unresolved business policy.
3. Review OAD-017/OAD-032/OAD-033/OAD-034 as one coordinated persistence and cutover gate.
4. Keep OAD-003/OAD-020 separate; do not build billing until scope and platform authority are approved.

### Track B — immediate source and runtime evidence
1. Verify the exact packaged artifact entry point and profile selection in CI.
2. Trace all legacy store-context set/get/clear call sites and async paths.
3. Verify the legacy realtime endpoint is unreachable in the current packaged runtime; preserve fail-closed behavior.
4. Complete the SEC-11 explicit DTO/property-authorization audit without applying global entity serialization changes.
5. Complete source-to-table tracing for unmapped V9 tables and dual inventory balance candidates.

### Track C — new runtime foundation
1. Implement only approved Tenant/Store/Identity/Authorization contracts after their OAD gates.
2. Keep new runtime database schema under explicit migration control and Hibernate validation.
3. Add MySQL 8.4 integration, tenant/store isolation, security-negative, audit atomicity, and concurrency tests alongside each module.
4. Make each main merge update its architecture, API, data ownership, verification and operations documentation.

## 6. Non-goals and safeguards

- This register does not authorize a production cutover, schema migration, payment gateway, subscription billing, new role catalogue, or realtime reactivation.
- Do not infer OAD approval from a merged decision brief.
- Do not combine Central Platform operator authorization with POS tenant authorization.
- Do not make POS depend on WMS or share their tenant IDs, database, runtime, or inventory ownership.
- Do not use legacy entity mappings as the target domain model.
- Do not count empty package markers or context startup as completed module implementation.

## 7. Review and update rule

Revalidate this register against current `main` before each implementation wave. Change a finding from “gap” to “implemented” only when source, tests, CI evidence, and documentation agree. Record exact commit and test evidence for each status transition.

## Revision history

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-02 | Initial verified source-baseline gap register for the isolated POS Modular Monolith |
| 1.1 | 2026-12-02 | Added source-level runtime entry-point and legacy store-context lifecycle verification; separated POM configuration evidence from packaged-JAR proof |
| 1.2 | 2026-12-02 | Added realtime handshake/source findings and SEC-11 direct-entity response/property authorization gaps |
| 1.3 | 2026-12-02 | Added opening-stock/ledger completeness, inventory source-of-truth and BOM mutation trace |
| 1.4 | 2026-12-02 | Added order lifecycle, counter/idempotency concurrency, fractional quantity and four unmapped V9 table findings |
| 1.5 | 2026-12-02 | Added Employee Shift/Cash Session boundary, same-store authorization, amount validation, audit evidence and Store-local Business Date findings |
| 1.6 | 2026-12-02 | Extended Cash boundary evidence to OrderServiceImpl revenue mutations and absence of V9 payment/cash-movement tables |
| 1.7 | 2026-12-02 | Added tenant audit immutability, async call-site, test-coverage and audit-read failure evidence | Prior revision |
| 1.8 | 2026-12-02 | Added payment/settlement, paid void versus refund, tenant audit delivery, and financial-period finalization source gaps | Prior revision |
| 1.9 | 2026-12-02 | Added pricing/tax policy, discount lifecycle, editable price snapshot consistency, and receipt reliability gaps | Prior revision |
| 2.0 | 2026-12-02 | Added customer identity/order association, loyalty ledger, and promotion/voucher lifecycle source gaps | Prior revision |
| 2.1 | 2026-12-02 | Added catalog model, catalog lifecycle/validation, SKU/barcode, asset consistency, and recipe revision/cycle gaps | Prior revision |
| 2.2 | 2026-12-02 | Added platform authorization, tenant membership/store assignment, service-boundary permission, account-token, MFA/PIN, and session lifecycle findings GAP-047–GAP-052 | Prior revision |
| 2.3 | 2026-12-02 | Added Store timezone/operating configuration, Business Calendar, settings/policy registry, Business Date reporting attribution, and Tenant/Store lifecycle enforcement findings GAP-053–GAP-057 | Prior revision |
| 2.4 | 2026-12-02 | Added terminal registry/device trust findings GAP-058–GAP-059 and refined session idle/password-change evidence in GAP-052 | Prior revision |
| 2.5 | 2026-12-02 | Added fulfillment authority and Kitchen item transition/actor evidence findings GAP-060–GAP-061 | Prior revision |
| 2.6 | 2026-12-02 | Added stable HTTP error contract and API version compatibility findings GAP-062–GAP-063 | Current revision |
