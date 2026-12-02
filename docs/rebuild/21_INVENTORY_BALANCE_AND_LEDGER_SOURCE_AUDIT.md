# POS Inventory Balance and Stock Ledger Source-of-Truth Audit

**Document ID:** ZP-REBUILD-023  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** VERIFIED LEGACY SOURCE TRACE — no inventory policy or persistence approval  
**Baseline commit:** `dc19361e7c70fc4698daa8a387d1638bdcde32b0`

## 1. Scope and evidence boundary

This is a read-only trace of the legacy POS implementation for `tbl_items.stock`, `tbl_stock_ledger`, stock mutations, recipe/BOM consumption, order void, and V9 table mapping. It does not establish production data parity, run MySQL reconciliation, or select the future inventory architecture.

POS outlet inventory is independent from ZiroLogistics WMS warehouse inventory. Nothing in this review authorizes POS to mutate WMS stock.

## 2. Observed persistence model

- `ItemEntity` maps to `tbl_items`; `stock` is a `BigDecimal(19,4)` field and the entity has optimistic `@Version`.
- `StockLedgerEntity` maps to `tbl_stock_ledger`; it stores `store_id`, item, transaction type, quantity change, balance before/after, reference, notes, actor and timestamp.
- `StockLedgerEntity` requires `storeId` to be set explicitly in `@PrePersist`; it does not derive scope from a thread-local fallback.
- `StockLedgerRepository` is currently a bare `JpaRepository`; the inspected repository has no dedicated balance reconstruction, reconciliation, or ledger query contract.
- The V9 ownership audit classifies `tbl_stock_ledger` as a POS outlet inventory candidate and explicitly says it must not be conflated with WMS warehouse inventory.

## 3. Mutation path trace

### 3.1 Item creation — opening balance has no ledger row

`ItemServiceImpl.add` builds a new item with `stock = request.stock` and persists it. It writes a general audit event containing “Stok Awal”, but the inspected method does not create a `StockLedgerEntity` opening-balance record.

**Consequence:** the ledger cannot independently reconstruct the item balance from its first recorded transaction unless an opening-balance event is introduced or a separate trusted opening snapshot is retained. This is a confirmed source-level gap.

### 3.2 Item update — manual adjustment ledger exists

`ItemServiceImpl.update` compares old and requested stock. When different, it creates an `ADJUSTMENT` ledger row with delta, before/after balances and `MANUAL_UPDATE` reference, then updates the item balance in the same `@Transactional` method.

This is a better mutation pattern than silently overwriting stock, but authorization of stock adjustment, reason requirements, idempotency, actor integrity and concurrent-update behavior still require explicit verification.

### 3.3 Order/BOM mutation — balance and ledger are written together

`InventoryEngine.processStockMutation`:
- obtains active `storeId` from `StoreContext`;
- checks the incoming item is associated with the active store;
- uses `ItemRepository.findByStoreIdAndExternalIdForUpdate` to lock the stock row;
- calculates before/after balance;
- rejects a deduction that would make stock negative;
- persists the updated `ItemEntity` and a corresponding `StockLedgerEntity`.

When a recipe exists for the sold product, the engine locks and mutates each ingredient item and records a ledger row per ingredient. In this branch it does not mutate the finished product's own stock. When no recipe exists, it mutates the product's own stock.

The method is transactional. The source trace therefore shows an intended atomic balance-plus-ledger write for this path, but does not prove database lock behavior, rollback correctness, duplicate-event protection, or all caller transaction boundaries.

### 3.4 Order void — stock is restored through the IN path

`OrderServiceImpl.voidOrder` loops over order lines and calls `processStockMutation` with type `VOID`. In `InventoryEngine`, only `SALE` and `SALE_UPDATE_ADD` are classified as deductions; `VOID` therefore follows the IN/restoration path. This restores either product stock or recipe ingredient stock according to the same BOM branching.

The review does not yet prove that every order state, repeated void attempt, sale edit, and partial failure has complete exactly-once stock reversal coverage. Existing order status guards prevent an already-VOID order from being voided again in this method, but full adversarial verification remains required.

## 4. Confirmed gaps and risks

| Priority | Finding | Evidence | Required follow-up |
|---|---|---|---|
| P1 | Opening stock has no ledger event | `ItemServiceImpl.add` sets item stock and logs a general audit event; no stock ledger save in that method | Define an immutable opening-balance event or trusted opening snapshot before ledger-based reconstruction |
| P1 | Two representations of balance exist | `tbl_items.stock` and `tbl_stock_ledger.balance_after` both represent balance state | Decide authoritative write/read model and define deterministic reconciliation invariant |
| P1 | No explicit reconciliation contract | Bare `StockLedgerRepository`; no observed ledger-to-item reconciliation service/job in inspected source | Add read-only reconciliation report and mismatch handling after policy approval |
| P1 | BOM changes affect inventory semantics | Recipe branch consumes/restores ingredients instead of finished product stock | Specify product-vs-ingredient stock policy, recipe version/effective date, and historical reversal behavior |
| P1 | Concurrency and idempotency evidence incomplete | Pessimistic item-row lock and transaction exist, but no complete concurrency/idempotency contract is established by this source review | MySQL 8.4 tests for concurrent sales/adjustments/voids, retries, duplicate references, rollback and deadlocks |
| P2 | Quantity type differs across paths | Item and ledger use decimal(19,4), while engine input quantity is `int`; BOM quantity is decimal | Decide supported fractional quantities and ensure no truncation in order/void call sites |
| P2 | Ledger semantics rely on string command types | Engine receives string `type`; every non-sale type is treated as IN | Replace with explicit typed command/direction semantics under approved implementation work |

These are source-level findings. No claim is made that the production database currently contains inconsistent balances.

## 5. Candidate invariant for future owner review

A possible invariant to evaluate (not approved) is:

`current item balance = opening balance + sum(all committed stock ledger quantity_change)`

This requires:
- every stock-affecting event, including initial stock, to be recorded exactly once;
- corrections to be compensating ledger entries, not destructive edits;
- balance and ledger writes to share a transaction;
- stable references/idempotency keys for retries and reversals;
- store/item scoping enforced in both queries and database constraints;
- defined behavior for recipe revisions, voids, returns, waste, transfers, and physical counts.

Do not adopt this as the final source-of-truth policy until the owner approves the inventory accounting model and OAD dependencies are resolved.

## 6. V9 table mapping status

The existing V9 table audit records 24 tables and identifies four unmapped tables: `tbl_account_tokens`, `tbl_store_policies`, `tbl_order_counters`, and `tbl_approvals`. It also flags platform membership/permission/audit tables as unresolved in terms of POS tenant-facing control plane versus Central Platform authority.

This audit adds inventory source evidence but does not change candidate ownership or disposition for any V9 table. The four unmapped tables remain unresolved; no table is approved for deletion or reuse.

## 7. Next verification work

1. Inspect all order creation, update, cancellation, refund/return and adjustment call sites for quantity conversion and transaction ownership.
2. Add MySQL Testcontainers scenarios for concurrent sale/adjustment/void and rollback after a ledger write failure.
3. Define a testable opening-balance and ledger reconciliation contract.
4. Trace every stock mutation permission and ensure actor, reason, store scope and idempotency are explicit.
5. Trace recipe version changes and historical order reversal semantics.
6. Compare V9 inventory-related columns, constraints and indexes with entity mappings and deployed schema snapshots before any migration proposal.

## 8. Non-goals

- No inventory source-of-truth decision is approved.
- No schema, entity, repository, endpoint, permission or stock calculation is changed.
- No POS/WMS inventory integration is introduced.
- OADs remain open and authoritative.

## 9. Revision history

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-02 | Initial source trace of item balance, stock ledger, opening stock, adjustment, BOM and order void paths |
