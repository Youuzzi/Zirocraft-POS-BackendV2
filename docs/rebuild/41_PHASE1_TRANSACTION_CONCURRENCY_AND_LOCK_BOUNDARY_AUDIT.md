# Phase 1 Transaction, Concurrency, and Lock-Boundary Audit

**Document ID:** ZP-REBUILD-043  
**Version:** 1.0  
**Date:** 2026-12-03  
**Status:** READ-ONLY SOURCE AUDIT — no transaction, concurrency, order-numbering, idempotency, inventory, or schema policy approved  
**Baseline commit:** `8a4afd1198e6ffa6bd8619a03fa4c321dcad8e96`  
**Related:** ZP-REBUILD-024, ZP-REBUILD-021, ZP-REBUILD-023; OAD-009, OAD-010, OAD-026, OAD-033, OAD-035

## 1. Purpose and evidence boundary

This audit traces transaction boundaries and database lock acquisition across checkout, pending-order editing/payment, void, shift close/expense, inventory mutation, and stock-ledger persistence. It also checks order-number allocation, idempotency constraints, and the inspected integration-test coverage.

This is a source/schema/test review at the stated repository baseline. It is not a production database inspection, a concurrency benchmark, a proof that a deadlock or duplicate has occurred, or approval to change runtime code or the V9 schema. Existing V9 SQL is treated as the repository's target schema artifact; deployment parity remains separately unverified.

A repository search that finds no concurrency test establishes only that no such test was found in the inspected source paths. It is not proof that no test exists outside the inspected tree.

## 2. Transaction and lock boundary map

| Operation | Transaction evidence | Observed lock order | Notes |
|---|---|---|---|
| Checkout | `OrderServiceImpl.createOrder` uses `@Transactional(READ_COMMITTED, rollbackFor=Exception.class)`; `InventoryEngine.processStockMutation` is also transactional and joins the caller's transaction under default REQUIRED propagation | Shift row → cart item rows in request iteration order → recipe ingredient rows in repository result order → order insert | Order number and idempotency pre-check happen before shift lock; stock mutations and ledger saves precede order save |
| Edit active/pending order | `updateOrder` uses `READ_COMMITTED` | Shift row → order row → requested item rows → omitted item rows | Replacement-cart semantics; each inventory mutation joins the service transaction |
| Finalize pending payment | `payPendingOrder` uses `READ_COMMITTED` | Shift row → order row | Updates payment/order state and shift revenue; no stock mutation |
| Void | `voidOrder` uses `READ_COMMITTED` | Shift row → order row → each order item's inventory/ingredient rows | Restores stock and reverses paid shift revenue in the same service transaction |
| Add expense | `ShiftServiceImpl.addExpense` uses `READ_COMMITTED` | Shift row | Expense insert and shift totals update occur in one transaction |
| Close shift | `ShiftServiceImpl.closeShift` uses `READ_COMMITTED` | Shift row, then checks for active orders | Checkout and close serialize on the same shift row when they target the same shift |
| Open shift | `ShiftServiceImpl.openShift` uses `READ_COMMITTED` | No pessimistic lock observed around the existing-open-shift check | Check-then-insert pattern; concurrent open attempts require separate verification |

The repositories use explicit `PESSIMISTIC_WRITE` queries for shift and item rows and for the order row used by edit/payment/void. The checkout path obtains the shift lock before inventory item locks. This is a useful shared boundary for checkout versus close/expense on the same shift, but it does not globally serialize inventory across different shifts.

## 3. Confirmed source-level findings and risks

### 3.1 Order numbering uses a non-atomic count-plus-one sequence

`OrderServiceImpl.createOrder` calls `countOrdersByDate(businessDate, storeId)` and formats the next order number from `count + 1`. The inspected runtime source does not consume `tbl_order_counters`.

The V9 schema defines `tbl_order_counters` with primary key `(store_id, business_date)` and `last_seq`. It also defines a unique key on `(store_id, order_number)`. The unique order-number key prevents two identical numbers from being committed, but does not make the preceding count-and-increment allocation atomic. Two transactions on different shifts in the same store/business date can read the same count and attempt the same next number; the database may reject one transaction.

This is a confirmed source-level concurrency risk, not evidence that duplicate order numbers exist in production. The counter table is a candidate existing mechanism, not an approved implementation choice.

### 3.2 Idempotency pre-check is backed by a database uniqueness constraint

Checkout performs an application pre-check using `existsByIdempotencyKeyAndStoreIdAndDeletedAt(...)`. The V9 schema defines a unique key on `(store_id, idempotency_key)`, so concurrent duplicate submissions have a database-level uniqueness backstop even when both requests pass the pre-check.

The inspected `OrderWriteIntegrationTest` covers ordinary checkout validation and duplicate cart-line rejection, but no test was found that submits the same idempotency key concurrently and asserts the losing transaction's HTTP outcome and complete rollback of stock, ledger, shift totals, and order rows. The unique constraint is therefore a useful integrity guard, while deterministic duplicate-request behavior remains unverified.

The entity mapping annotates `idempotencyKey` with `unique = true`, whereas V9 expresses uniqueness as the composite `(store_id, idempotency_key)`. Since the runtime profile uses schema validation rather than schema generation, this annotation does not itself establish the deployed constraint. The mapping/schema declaration difference should remain visible for a future conformance review; this audit does not change it.

### 3.3 Item lock ordering is not canonical across a cart

Checkout iterates request cart items and acquires pessimistic item locks in that order. The recipe path then locks each ingredient in the order returned by `findByStoreIdAndItem`; no explicit stable ordering is visible at this call site. Edit and void likewise acquire multiple item/ingredient locks while iterating request or persisted collection order.

Because shift locks are scoped to an individual shift, two checkouts in the same store but on different shifts can overlap on shared inventory. If their cart/ingredient lock sequences are opposite, a database deadlock is possible. InnoDB deadlock detection should abort one transaction, but the inspected tests do not establish retry behavior or a deterministic user-facing response.

This is a lock-order risk inferred from the source, not an observed deadlock. A future remediation should define one canonical ordering across all inventory rows, including recipe ingredients and multi-line order edits, and verify it with adversarial concurrent integration tests before implementation is accepted.

### 3.4 Stock balance and stock-ledger writes share the service transaction

`InventoryEngine.processStockMutation` updates the locked item/ingredient balance and saves the corresponding `StockLedgerEntity`. It is called through an injected Spring service bean from transactional order service methods. Under the default REQUIRED propagation and a shared transaction manager/data source, these writes participate in the outer transaction.

The source therefore supports the intended atomicity boundary: a later failure in checkout/edit/void should roll back prior balance and ledger writes together with order and shift changes. Existing tests verify several successful stock/ledger paths and business-validation failures, but no dedicated fault-injection test was found that forces ledger persistence or order persistence to fail after an earlier stock mutation and then asserts all related rows/balances are unchanged.

The transaction design is plausible from source; database-level rollback behavior still needs an explicit integration test on the supported MySQL engine.

### 3.5 Shift lock serializes commands only when they share the same shift

Checkout, close-shift, add-expense, pending payment, edit, and void acquire the target shift row using the same pessimistic repository method before their subsequent work. This coordinates those commands against one another for a given shift.

It does not serialize two different shifts that belong to the same store. Therefore, shared inventory contention and order-number allocation remain cross-shift concurrency concerns. The open-shift method also performs an unlocked existing-shift check followed by insert; concurrent open attempts should be separately tested against the actual schema constraints.

## 4. Verification coverage observed

The inspected order integration tests exercise normal checkout, cash/non-cash/pending void, order edit quantity deltas and omitted-line restoration, duplicate cart item rejection, non-positive quantity rejection, invalid payment rejection, and cross-store rejection. Shift tests cover tenant isolation and ordinary shift behavior.

No direct test was found in the inspected files for:
- concurrent order-number allocation from different shifts in the same store/business date;
- concurrent duplicate idempotency keys and losing-transaction rollback;
- reversed multi-item lock acquisition and deadlock handling;
- concurrent checkout against shift close/expense under a controlled race;
- injected persistence failure between balance mutation, ledger insert, order insert, and transaction commit;
- concurrent open-shift check-then-insert behavior.

This list is scoped to the inspected test sources; it is not a repository-wide statement that no other test can exist.

## 5. Follow-up evidence and design questions

1. Decide and document the required order-number allocation contract, including sequence scope, gaps, retry behavior, and whether the existing counter table is the intended mechanism.
2. Specify the API contract for a duplicate idempotency key, including same-key/same-payload replay versus same-key/different-payload conflict.
3. Define canonical inventory lock ordering across cart lines, BOM ingredients, edit, and void.
4. Add MySQL-backed concurrent integration tests for numbering, idempotency, lock ordering, and shift coordination.
5. Add fault-injection rollback tests proving balance, ledger, order, and shift totals remain atomic.
6. Reconcile the entity's idempotency uniqueness annotation with the composite V9 database constraint.
7. Verify open-shift uniqueness using the actual deployed schema and supported concurrency model.

These are evidence and design follow-ups, not implementation authorization. No OAD is closed by this document.

## 6. Phase 1 status

This document adds transaction and concurrency evidence to the Phase 1 audit set. It does not establish Phase 1 completion, authorize runtime remediation, change the database baseline, or approve order/payment/inventory policy. Phase 1 remains OPEN pending completion of the broader source, documentation, and verification inventory and explicit exit review.
