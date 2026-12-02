# Order Lifecycle and Remaining V9 Table Source Audit

**Document ID:** ZP-REBUILD-024  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** READ-ONLY SOURCE AUDIT — no order, payment, approval, or schema policy approved  
**Baseline commit:** `67d20a85e3f0d19665438a8db7d38db318a39a1f`  
**Related:** ZP-REBUILD-005, ZP-REBUILD-007, ZP-REBUILD-021; OAD-009, OAD-010, OAD-026, OAD-031, OAD-033, OAD-035

## 1. Purpose and evidence boundary

This audit continues the inventory mutation trace by inspecting order creation, replacement-cart editing, pending payment finalization, void, fulfillment, the V9 schema definitions for four unmapped tables, and existing integration tests.

Evidence is from the repository source tree and V9 SQL baseline at the stated commit. It is not a production database inspection, concurrency benchmark, payment-provider verification, or approval of a target domain model. A source search with no matching production reference means only that no matching reference was found in the inspected repository tree.

## 2. Order mutation call graph

| Operation | Runtime source path | Inventory effect | Guard / transaction evidence |
|---|---|---|---|
| Checkout | `OrderController.checkout` → `OrderServiceImpl.createOrder` | `SALE` mutation per cart line before order save | `READ_COMMITTED`; locks shift then item; checks shift OPEN; store-scoped item lookup; optional idempotency pre-check |
| Edit pending/active order | `OrderController.updateOrder` → `updateOrder` | Delta uses `SALE_UPDATE_ADD` or `SALE_UPDATE_REDUCE`; omitted lines use `SALE_UPDATE_REMOVE` | `READ_COMMITTED`; locks shift and order; only `OrderStatus.ACTIVE` may be edited; request is treated as full replacement cart |
| Finalize pending payment | `OrderController.payOrder` → `payPendingOrder` | No stock mutation; updates payment/order state and shift revenue | `READ_COMMITTED`; locks shift and order; only ACTIVE, UNPAID orders proceed; PARTIAL is explicitly rejected; shift must remain OPEN |
| Void | `OrderController.voidOrder` → `voidOrder` | Negative quantity with `VOID`; engine classifies it as IN/restoration, including BOM ingredient restoration | `READ_COMMITTED`; locks shift and order; rejects already-VOID; resolves actor; paid orders reverse shift revenue |
| Kitchen status | `updateOrderItemKitchenStatus` | None | ACTIVE order required; shift and order locked |
| Fulfillment status | `updateOrderFulfillmentStatus` | None | ACTIVE order required; shift and order locked; ordinal regression rejected |

The inventory engine's `@Transactional` method participates in the caller's existing transaction when invoked through the Spring service proxy. The source shows a common local transaction boundary for the service method and stock mutation; MySQL rollback/concurrency behavior still requires dedicated integration tests.

## 3. Confirmed source-level findings

### 3.1 Order number generation does not use the V9 counter table

`OrderServiceImpl.createOrder` obtains a count for the store and business date, then formats the next number from `count + 1`. It does not read or update `tbl_order_counters`.

V9 defines `tbl_order_counters` with primary key `(store_id, business_date)` and `last_seq`. Repository-wide code search found no production entity/repository/service consumer. The test support class contains a cleanup statement deleting from the table; that is not a runtime numbering implementation.

V9 also defines a unique key on `(store_id, order_number)`. This can reject a duplicate generated number, but it does not make the preceding count-and-increment sequence atomic. Concurrent checkouts for the same store/business date can calculate the same next sequence; one may fail at the unique constraint. This is a source-level race risk, not a claim that duplicate numbers exist in production.

### 3.2 Idempotency has both an application pre-check and a schema uniqueness constraint

Checkout checks for an existing `(idempotency_key, store_id, deleted_at=0)` before mutation. V9 defines a unique key on `(store_id, idempotency_key)`. The database constraint is important for concurrent requests; the pre-check alone is not a concurrency guarantee.

No dedicated test was found in the inspected order integration tests that submits the same idempotency key concurrently or verifies the API response when the unique constraint wins a race. The current behavior for a concurrent duplicate should be specified and tested, including rollback of any stock mutations in the losing transaction.

### 3.3 Editing, payment and void are narrower than a complete order lifecycle

- Editing is limited to ACTIVE orders. It treats the request as the complete replacement cart, returning stock for omitted lines.
- Pending payment finalization accepts ACTIVE/UNPAID and rejects PARTIAL. No partial-payment allocation flow was found in this service/controller path.
- Void is implemented and tested for paid cash, paid non-cash, and unpaid pending orders. The service rejects an already-VOID order.
- The inspected OrderController exposes checkout, edit, pending list, payment finalization, void, kitchen status and fulfillment status. No separate refund, return, or cancellation endpoint was found in this controller.
- A repository-wide production source search found no `REFUNDED` or `REFUND` implementation reference. V9's `payment_status` enum includes `REFUNDED`, and `tbl_approvals.action_type` includes `REFUND`; schema vocabulary alone is not a refund workflow.
- `OrderStatus.CANCELLED` exists in the V9 enum, but the inspected OrderServiceImpl has no distinct cancellation operation. The exact distinction among cancel, void, return and refund remains governed by OAD-010 and related payment decisions.

These findings do not authorize implementing refund, return, cancellation, partial payment, or post-fulfillment correction.

### 3.4 Fractional order quantities are not accepted by the current request contract

`OrderRequest.CartItem.qty` is an `Integer`, validated with `@Min(1)`. The service and engine accept integer quantities, and order editing converts stored `BigDecimal` quantities through `intValue()`. In contrast, V9 `tbl_order_items.quantity`, item stock and stock-ledger quantities use `DECIMAL(19,4)`; recipe quantities are also decimal.

Therefore fractional quantities cannot be submitted through this order request contract, and any fractional value already present in persisted order data would be truncated by the current `intValue()` call sites. Whether POS should support fractional sale units, and how they interact with BOM units and rounding, is a product/domain decision; do not silently widen the API or change the schema.

## 4. Four unmapped V9 tables: schema and source trace

| Table | V9 schema facts | Source search result | Unresolved contract |
|---|---|---|---|
| `tbl_account_tokens` | User, optional store, purpose enum (`PASSWORD_RESET`, `EMAIL_VERIFICATION`, `INVITATION`), SHA-256-sized token hash, issuer metadata, created/expiry/used/revoked timestamps; unique external ID and token hash | No production entity, repository, service, or consumer found | Token issuance, delivery, purpose-specific scope, one-time consumption, expiry, revocation, hashing/rotation and audit; OAD-033 |
| `tbl_store_policies` | Store-scoped unique `policy_key`, JSON `policy_value`, updater and timestamps | No production entity, repository, service, or key consumer found | Typed registry, validation, ownership, authorization, defaults and migration to typed columns; OAD-026 |
| `tbl_order_counters` | Composite primary key `(store_id, business_date)`, unsigned `last_seq`, FK to store | No production runtime consumer; test fixture only deletes rows during cleanup | Atomic increment/locking, reset/business-date semantics, format, retry behavior and migration/backfill; OAD-033 |
| `tbl_approvals` | Store-scoped requested/approver membership FKs; action enum includes paid-order void, refund, discount override and order correction; payload hash, status, reason and expiry/decision/consumption timestamps | No production entity, repository, service, endpoint or consumer found | Who may request/approve, separation of duties, payload binding, expiry, one-time consumption, replay protection and audit; OAD-033 |

No table is approved for deletion, mapping, or reuse. The candidate domain owners in the existing V9 ownership audit remain proposals only.

## 5. Existing test evidence and gaps

### Existing coverage observed

- `OrderWriteIntegrationTest`: checkout, cash/pending void stock restoration, shift cash reversal, cross-store void denial, cashier void denial, pending-order quantity delta, omitted-line release, voided pending payment rejection, duplicate cart-line rejection, non-positive quantity rejection, invalid payment method, cross-store item rejection and closed-shift checkout rejection.
- `PendingOrderFlowIntegrationTest`: pending listing, successful finalization, and second payment rejection without a second cash increment.
- `OrderVoidNonCashIntegrationTest`: non-cash shift reversal without changing cash.
- Tests use the repository's MySQL Testcontainers integration-test support.

### Not established by these tests

- Concurrent same-day order-number allocation and collision recovery.
- Concurrent same-idempotency-key requests and deterministic API response/rollback.
- Deadlock, lock-timeout, transaction rollback after a later cart-line/BOM failure, or bounded retry behavior.
- Fractional sale quantities and fractional BOM unit conversion.
- Explicit tests for refund, return, cancellation, partial payment, approval request/decision/consumption, account token lifecycle, or store policy registry.
- Complete exactly-once reversal across all order state transitions and future refund/return flows.

A test class existing is not proof of exhaustive lifecycle coverage. Add deterministic MySQL concurrency tests with barriers/latches and assert both persisted balances and ledger rows before treating these invariants as verified.

## 6. Decision and implementation boundaries

- OAD-010 remains partially resolved; detailed lifecycle and vertical/channel rules remain open.
- OAD-026 remains OPEN; no store-policy registry design is accepted.
- OAD-031 remains OPEN; the V9 payment-method baseline is not a final payment-domain decision.
- OAD-033 remains OPEN; the four table ownership/mapping dispositions are not approved.
- OAD-009 cash-session ownership and OAD-035 financial finalization details remain separate gates.
- No payment gateway, refund workflow, approval engine, token flow, counter migration, fractional quantity support, schema change or runtime implementation is authorized by this audit.
- POS outlet inventory remains separate from WMS warehouse inventory.

## 7. Recommended verification sequence (proposal only)

1. Specify checkout idempotency and order-number allocation invariants; then add deterministic MySQL concurrency tests.
2. Decide supported sale units and quantity precision before changing API/entity conversion behavior.
3. Complete OAD-010 lifecycle rules for cancellation, void, return, refund, amendments, partial payment and fulfillment.
4. Resolve OAD-026 and OAD-033 ownership/lifecycle for the four V9 tables.
5. Define approval payload binding, separation of duties, expiry and single-use consumption before implementing sensitive actions.
6. Add rollback and ledger reconciliation tests for every approved inventory mutation and reversal path.

## 8. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-02 | Initial source audit of order mutations, four unmapped V9 tables, quantity contract and verification gaps | READ-ONLY |
