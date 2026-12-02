# Pricing, Tax, Discount, and Receipt Source Audit

**Document ID:** ZP-REBUILD-027  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — no commercial, tax, discount, currency, or receipt policy approved  
**Baseline commit:** `ef10707777bdf8b6d293d174f2ed4791e0efd2b8`  
**Related:** ZP-REBUILD-021, ZP-REBUILD-024, ZP-REBUILD-026; OAD-010, OAD-015, OAD-018, OAD-027, OAD-035

## 1. Purpose and evidence boundary

This audit traces the legacy POS pricing calculation, store settings, order-line price snapshots, discount representation, and receipt snapshot creation against the V9 fresh-install DDL. It is a source review, not tax/legal advice, a production database parity check, or approval of commercial policy.

Evidence is limited to the current Git tree at the baseline commit, inspected PricingEngine, SettingService, SettingController, OrderService, entity/request/response paths, selected order integration tests, and V9 SQL. Absence means no corresponding implementation was found in the inspected source paths/tree.

## 2. Pricing and tax calculation

### 2.1 Current calculation

- `PricingEngine.calculate(subTotal)` reads the current store's `SettingEntity`, converts `taxRate` and `serviceRate` percentages to multipliers at scale 4 using HALF_UP, calculates service charge on subtotal, calculates tax on subtotal plus service charge, then rounds the gross total to the nearest 500 currency units using HALF_UP.
- The rounding quantum `500` is hardcoded. It is not selected by currency, payment tender, store policy, effective date, or configuration.
- Null tax/service rates are treated as zero. No explicit validation of negative rates, upper bounds, currency precision, or tax jurisdiction is performed in the inspected calculation path.
- The implementation therefore demonstrates one legacy formula and rounding behavior; it does not establish that this is the approved POS-wide policy or legally correct for every store, jurisdiction, vertical, or tender.

### 2.2 Store settings

- `SettingServiceImpl.getSettings()` lazily creates a row with hardcoded defaults: currency symbol `Rp`, tax rate 11%, service rate 5%, default float 100000, and store name `ZiroShop`.
- `SettingController` accepts and returns `SettingEntity` directly. The inspected controller/service path has no Bean Validation contract for rate bounds, precision, currency identity, or default-float range.
- `updateSettings` copies store name, default float, tax rate and service rate, but does not update currency symbol or day-close hour despite those fields existing in the entity/schema.
- V9 `tbl_settings` has a single row per store with currency symbol, tax/service rates, default float, and day-close hour. It has no effective-dated tax rule, jurisdiction, inclusive/exclusive flag, tender-specific rounding policy, tax component breakdown, or pricing-policy version.
- `tbl_store_policies` exists as an unmapped typed-policy candidate, but OAD-026/OAD-033 and the governance rules do not authorize treating it as an untyped pricing configuration store.

## 3. Order price and discount snapshots

- Checkout calculates line totals from the database catalog item's current `price`; client-supplied `CartItem.price` and request `totalAmount` are not used to calculate the persisted order total. This is a useful server-authoritative price boundary.
- New order lines set `basePrice` and `finalPrice` to the current catalog price; `costSnapshot` is stored separately and excluded from order-line JSON.
- Checkout always sets order `discountAmount` to zero. The inspected `OrderRequest` has no discount code, discount amount, promotion reference, or authorized override field. No discount/promotion calculation service or lifecycle was found in the inspected production source tree.
- `OrderItemEntity` and V9 `tbl_order_items` contain `tax_snapshot`, `discount_snapshot`, `service_snapshot`, and `modifier_snapshot`, but the inspected checkout/edit paths do not populate these fields. Their presence is schema/entity vocabulary, not evidence of applied per-line tax, discount, service, or modifier behavior.
- On active-order edit, the service recalculates line subtotal from the current catalog price. For an existing line, it updates quantity and subtotal but does not update `basePrice` or `finalPrice`. If the catalog price changes while the pending order is editable, persisted line subtotal can diverge from the stored line price snapshots. New lines receive current price snapshots. The pending-order flow later generates its receipt from these mixed values.
- Active-order edit recalculates tax/service/rounding using current settings but retains the order's discount amount. Since current checkout sets discount to zero and no discount application path was found, there is no verified discount lifecycle to reconcile. Price and policy version/effective-time attribution are not recorded on the order.
- Existing tests cover order creation/editing, stock deltas and pending payment, but no focused test suite was found for tax formula, inclusive/exclusive tax, rate validation, currency rounding, discount eligibility/stacking, price-change snapshot consistency, or tax/policy effective dating.

## 4. Receipt snapshot

- A receipt JSON snapshot is generated for immediately paid checkout and when a pending order is paid. Pending order creation/edit does not create a receipt snapshot, which is consistent with receipt generation at payment in this legacy flow.
- The snapshot contains order number, business date, customer/table, creation time/actor, item name/quantity/base price/final price/subtotal, order subtotal, tax, service, discount, rounding, total, payment status, fulfillment status, and order status.
- The snapshot does not include the payment method or currency identity/symbol. No tax jurisdiction/rate breakdown, discount explanation, promotion identity, policy version, or receipt schema/version marker is included.
- `generateReceiptSnapshot` catches every exception, logs a warning, and allows the enclosing order/payment transaction to continue. A paid order can therefore be committed without a receipt snapshot if serialization fails; the failure is not surfaced as a business result or durable repair task.
- The inspected tests verify selected response properties and order lifecycle outcomes, but do not assert receipt snapshot existence/content, serialization failure behavior, snapshot immutability, or reproducibility after catalog/settings changes.
- A snapshot is stored in `tbl_orders.receipt_snapshot_json`; the inspected source review did not establish a dedicated receipt issuance/reprint/versioning lifecycle or a durable regeneration/recovery contract.

## 5. Gap register additions

- **GAP-035 — Pricing, tax, and rounding policy:** fixed legacy formula (service on subtotal, tax on subtotal plus service, nearest-500 rounding) and hardcoded defaults are not jurisdiction-, currency-, tender-, or effective-date aware. OAD-015.
- **GAP-036 — Discount and per-line pricing lifecycle:** checkout forces order discount to zero; no discount/promotion application path found; per-line tax/discount/service/modifier snapshot columns remain unpopulated in inspected paths. OAD-010, OAD-015.
- **GAP-037 — Editable order price snapshot consistency:** active-order edits recompute subtotal using current catalog price but leave existing line base/final price snapshots unchanged, allowing receipt line snapshots and subtotal to disagree after catalog price changes. OAD-010, OAD-015.
- **GAP-038 — Receipt snapshot reliability and completeness:** receipt serialization failures are swallowed and do not fail or enqueue repair; snapshot omits payment method/currency/policy version and lacks verified lifecycle/reprint/recovery tests. OAD-010, OAD-015, OAD-018, OAD-027.

These findings complement GAP-012 (order/payment/financial model), GAP-023 (order lifecycle completeness), and GAP-032/GAP-033 (payment/refund evidence). They do not replace those entries.

## 6. Decision and implementation guardrails

1. OAD-015 remains partially resolved: Core/Pricing ownership is approved, but commercial, tax jurisdiction, discount, service-charge, currency, rounding, calculation-order, effective-date and reporting rules remain open.
2. Do not treat the legacy 11% tax, 5% service charge, nearest-500 rounding, or Rp currency symbol as approved defaults for the new POS runtime.
3. Do not implement discount stacking, inclusive/exclusive tax, tax exemptions, gratuity/service-charge treatment, or tender-specific rounding by inference.
4. Preserve server-authoritative catalog pricing; client price/total fields are not a trusted source for checkout.
5. Do not silently rewrite historical order line snapshots when catalog prices or store settings change. Resolve OAD-010/OAD-015 semantics and add deterministic tests before remediation.
6. Define receipt issuance, snapshot completeness, failure atomicity/recovery, reprint authorization, and versioning with the relevant audit/API contracts before implementation.
7. No runtime, API, schema, accounting, tax, discount, currency, or commercial-policy changes are included in this audit.

## 7. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-02 | Initial read-only source audit of pricing/tax formula, discount fields, editable price snapshots and receipt snapshot behavior | READ-ONLY SOURCE AUDIT |
