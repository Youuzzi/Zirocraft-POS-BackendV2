# Customer, Loyalty, Promotion, and Voucher Source Audit

**Document ID:** ZP-REBUILD-028  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — no CRM, customer identity, loyalty, promotion, voucher, or marketing policy approved  
**Baseline commit:** `6b86d5e9c5ac199191c9e3f71bec95c877015726`  
**Related:** ZP-REBUILD-024, ZP-REBUILD-027; OAD-014, OAD-015

## 1. Purpose and evidence boundary

This audit checks whether the legacy POS backend contains a customer identity/profile domain, customer-to-order relationship, loyalty ledger, promotion/discount rules, voucher issuance/redemption, or associated V9 persistence. It distinguishes customer-facing identities from internal POS/platform accounts and employee/store memberships.

Evidence is limited to the merged source tree at the baseline commit, the complete V9 DDL table inventory, inspected order request/entity/service/repository/controller and user/membership entities, selected order integration tests, and the canonical OAD register. Absence means no corresponding implementation artifact was found in the inspected repository tree; it is not a statement that the business does not need the capability.

## 2. Customer identity and order association

- No dedicated `CustomerEntity`, customer repository, customer service, customer controller, customer API contract, or customer table was found in the inspected production source tree/V9 schema.
- The order request accepts a free-text `customerName`; `OrderServiceImpl.createOrder` stores that value or the literal `Walk-in`. `OrderEntity` persists only `customer_name` for this association. No stable customer ID, contact point, address, identity verification, profile status, merge/deduplication key, or customer snapshot reference is stored on the order.
- Existing order listing/search paths are scoped by store, order number, date/time, status and fulfillment/payment state; no customer identity/history query contract was found in the inspected OrderRepository/controller/service paths.
- `UserEntity` is explicitly the global identity for people who authenticate to the POS/platform. `MembershipEntity` represents a user's role and access within a store. Neither is a customer profile or loyalty membership. Reusing internal login identities or staff memberships as customer records would conflate distinct security and data ownership boundaries.
- The current `customerName` field is suitable only as an optional receipt/order label; it does not establish a CRM/customer master capability.

## 3. Loyalty and customer membership

- No loyalty/member/customer account entity, repository, service, controller, API, V9 table, point balance, point ledger, earn/redeem transaction, tier, expiry, or adjustment model was found in the inspected source tree and V9 DDL.
- Store `MembershipEntity` and `tbl_store_memberships` are employee/operator authorization records. Platform memberships are internal platform-role assignments. Neither should be repurposed to mean a retail/customer loyalty membership.
- Without an append-only points transaction model, the backend has no source evidence for balance reconstruction, duplicate earn prevention, redemption reversal, expiry, manual adjustment approval, or cross-store/tenant loyalty scope.
- Whether loyalty is required for the initial POS release, and whether it is store-, tenant-, brand-, or cross-tenant scoped, remains a product-owner decision. No loyalty implementation or schema is approved by this audit.

## 4. Promotion, discount, and voucher

- No promotion, campaign, coupon, voucher, offer, eligibility, redemption, usage-limit, or stacking entity/repository/service/controller/API/table was found in the inspected source tree/V9 DDL.
- `OrderRequest` has no promotion/voucher code or discount authorization fields. Checkout sets `OrderEntity.discountAmount` to zero. The presence of the order-level `discount_amount` column and `OrderItemEntity.discountSnapshot`/V9 `discount_snapshot` columns is not evidence of a functioning discount or promotion lifecycle; the prior pricing audit found no population/application path in inspected checkout/edit code.
- No source contract establishes eligibility windows, eligible products/customers/stores, minimum spend, combinability/stacking, per-customer redemption limits, campaign budget, usage reservation, expiry, cancellation, refund reversal, or redemption idempotency.
- GAP-036 already records the generic discount/per-line pricing gap. This audit adds the missing upstream promotion/voucher domain evidence and explicitly avoids inventing policy for discount eligibility or redemption.

## 5. Tenant and data-boundary implications

- The V9 schema contains tenant/store, internal user, store membership and platform membership tables, but no customer, loyalty, promotion or voucher tables.
- If customer or loyalty records are introduced, the ownership boundary must explicitly decide whether they belong to a tenant, brand, individual store, or a customer identity shared across tenant stores. Store scoping, cross-store visibility, data portability, deletion/retention, and duplicate resolution cannot be inferred from current staff membership constraints.
- Customer identity must remain distinct from global internal `UserEntity`, `MembershipEntity`, and platform operator identity. Customer authentication, if ever required, needs its own explicit identity and credential boundary rather than silently inheriting staff login semantics.
- Promotion/voucher redemption must be designed with order pricing snapshots, payment/void/refund semantics, audit evidence, and concurrency/idempotency. It cannot be bolted onto `discount_amount` alone and assumed financially safe.

## 6. Existing test evidence and missing verification

### Existing evidence observed

- The inspected order integration tests focus on internal owner/cashier authentication, store isolation, checkout/edit/payment/void and inventory/shift effects.
- No customer profile, customer order history, loyalty earning/redemption, promotion eligibility, voucher issuance/redemption, or campaign budget test suite was found in the inspected test tree.

### Missing or unverified test families

1. Customer identity creation/update, duplicate detection/merge, contact verification, tenant/store isolation, data export/deletion and retention.
2. Customer order history access control and immutable attribution when a customer profile changes or is merged.
3. Loyalty earn/redeem idempotency, concurrent balance updates, ledger reconstruction, expiry, adjustment approvals, reversal after void/refund, and tenant/brand/store scope.
4. Promotion eligibility boundaries, timezone/effective dates, stacking/priority, item/category exclusions, min-spend calculation, usage caps, per-customer limits, budget exhaustion, and concurrent redemption.
5. Voucher issuance, secure token generation/storage, one-time or multi-use redemption, replay prevention, reservation/commit/release, cancellation, refund reversal and audit evidence.
6. Pricing/receipt snapshots that retain the applied promotion, discount allocation and policy version without changing historical orders when campaigns are edited.
7. MySQL 8.4 transaction, uniqueness, locking, rollback and concurrency tests for all customer/loyalty/redemption paths.

## 7. Gap register additions

- **GAP-039 — Customer identity and order relationship:** customer is currently a free-text order label with a Walk-in default; no customer profile/master, stable customer reference, customer API, or customer order-history contract was found. Internal users and store memberships are not customer identities.
- **GAP-040 — Loyalty account and points ledger:** no customer loyalty account, point transaction ledger, earning/redemption, expiry, adjustment or reversal lifecycle was found in source or V9 DDL.
- **GAP-041 — Promotion and voucher lifecycle:** no campaign/promotion/voucher model or redemption flow was found; discount amount is currently zero at checkout and existing discount snapshot columns are not a redemption implementation.

These findings complement GAP-036 (discount/per-line pricing), GAP-032/GAP-033 (payment/refund), and GAP-027/GAP-031 (authorization and audit). They do not replace those entries.

## 8. Decision and implementation guardrails

1. No dedicated customer/CRM/loyalty/promotion OAD currently exists in the canonical OAD register. Do not fabricate an OAD ID or treat OAD-014 Catalog and OAD-015 Pricing as approval for customer identity, loyalty, promotion, voucher, or marketing scope.
2. Before implementation, request an explicit owner decision on MVP inclusion and ownership/scope for Customer, Loyalty, Promotion and Voucher; record approved choices in the canonical OAD register.
3. Keep customer identities separate from internal `UserEntity`, store `MembershipEntity`, and platform operator membership.
4. Do not assume customer identity is global across tenants or that loyalty points can be shared across stores/tenants.
5. Do not add discount or voucher behavior by interpreting `discount_amount` or `discount_snapshot` columns as an approved policy.
6. Any approved redemption must coordinate atomically/idempotently with order pricing snapshots, payment, void/refund and audit contracts.
7. No runtime, API, schema, identity, marketing, pricing, discount, loyalty, voucher or commercial-policy changes are included in this audit.

## 9. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-02 | Initial read-only source audit of customer identity, loyalty ledger, promotion and voucher lifecycle | READ-ONLY SOURCE AUDIT |
