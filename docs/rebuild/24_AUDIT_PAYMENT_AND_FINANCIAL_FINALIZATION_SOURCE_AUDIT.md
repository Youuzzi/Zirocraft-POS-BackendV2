# Audit Trail, Payment Lifecycle, and Financial Finalization Source Audit

**Document ID:** ZP-REBUILD-026  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — no audit, payment, refund, cash, or financial-period policy approved  
**Baseline commit:** `a2c926089aa56c6a32855d0a95ed30865e43c5c8`  
**Related:** ZP-REBUILD-021, ZP-REBUILD-024, ZP-REBUILD-025; OAD-010, OAD-027, OAD-031, OAD-035

## 1. Purpose and evidence boundary

This audit traces the legacy source and V9 fresh-install DDL for audit evidence, payment state, void/refund behavior, and financial finalization. It is not a production database parity check, penetration test, accounting-policy decision, or approval to change runtime/schema.

Evidence is limited to the current Git tree at the baseline commit, inspected service/controller/entity/repository/event/test files, V9 SQL, and the canonical OAD register. Absence claims mean no corresponding implementation artifact was found in that inspected repository tree.

## 2. Audit trail

### 2.1 Tenant audit implementation

- `AuditServiceImpl.log` requires an explicit active `StoreContext` store ID, optionally resolves a user by store and email (with the literal `SYSTEM` treated as non-user), and inserts an `AuditLogEntity`.
- `AuditLogEntity` contains store, actor user, action, target, details, before/after JSON, terminal, IP, device, and created-at fields. It is mutable (`@Data`); no append-only enforcement is declared by the entity.
- `AuditLogRepository` is a standard `JpaRepository`. The V9 `tbl_audit_logs` DDL has indexes and foreign keys but no UPDATE/DELETE rejection triggers.
- The platform audit is materially different: `PlatformAuditLogEntity` is `@Immutable`, fields are marked non-updatable, and V9 defines triggers rejecting UPDATE and DELETE on `tbl_platform_audit_logs`. This does not establish equivalent guarantees for tenant audit.
- Observed tenant audit service call sites in the inspected tree include item create/delete, recipe update, asynchronous order-event handling, and stale-shift detection. There is no dedicated audit integration-test class in the inspected test tree. Shift open, expense creation, and shift close have no explicit audit call (also tracked in GAP-029).
- `AuditController.getLogs` is restricted to `ROLE_OWNER`, returns persistence entities directly, and catches every exception by returning an empty list. A storage/query failure is therefore indistinguishable to the caller from a genuinely empty audit history. Direct entity response risk remains under GAP-017.

### 2.2 Event atomicity and reliability

- `OrderServiceImpl` publishes `OrderEvent` for create, pay, void, kitchen-status and fulfillment changes.
- `OrderEventListener` handles events using `@Async @EventListener`, then establishes the event's store context and calls `AuditServiceImpl.log`; it clears the ThreadLocal in `finally`.
- This source path is asynchronous and is not a transactional event listener or durable outbox. The inspected implementation does not establish that the audit row commits atomically with the originating business mutation, nor that the event survives process failure between publication and handling.
- Do not infer that audit rows are necessarily lost in production; the verified finding is that durable delivery and atomicity guarantees are not established by this implementation.
- Audit taxonomy, actor/delegation attribution, outcomes for denied/failed attempts, correlation/causation references, privacy minimization, retention, tamper evidence, export permissions, and operational alerting remain governed by OAD-027.

## 3. Payment and order lifecycle

### 3.1 Current legacy behavior

- Payment state and method are stored directly on `OrderEntity` as `paymentStatus` and string `paymentMethod`. V9 `tbl_orders` contains the same columns; V9 has no dedicated payment, payment-attempt, settlement, refund, or cash-movement table.
- `OrderServiceImpl.createOrder` normalizes the submitted payment type. `PENDING` creates an `ACTIVE/UNPAID` order with no payment method; any accepted `PaymentMethod` creates a `COMPLETED/PAID` order, updates the linked shift's cash or non-cash sales totals, and generates a receipt snapshot.
- `payPendingOrder` locks the linked shift and order, accepts an active unpaid order only, rejects already-paid and PARTIAL orders, requires the shift to remain OPEN, then sets the order to COMPLETED/PAID, records one method, updates shift revenue, and generates a receipt snapshot.
- There is no separate payment attempt or settlement record in this source path. A single order-level method/status cannot evidence multiple tenders, split/partial settlement, provider references, fees, settlement timing, chargebacks, or independently traceable payment reversals.
- `OrderRequest` carries `paymentType` and an optional idempotency key. The checkout pre-check plus database unique constraint are already tracked in GAP-022; no payment-provider callback or settlement reconciliation implementation was found in the inspected tree.

### 3.2 Void, refund, and reversal

- `voidOrder` rejects an order already marked VOID, restores inventory through the inventory engine, and, for PAID orders, subtracts the order total from the shift's cash or non-cash sales aggregate. It then sets order status VOID and stores reason, actor and timestamp.
- Existing tests cover cash and non-cash void reversal, pending-order void, prevention of paying a voided pending order, and cross-store denial. They do not establish an external cash/card refund, provider reversal, refund ledger, partial refund, refund idempotency, or refund settlement.
- V9 includes `PaymentStatus.REFUNDED` and an approval action enum value `REFUND`; the presence of enum/DDL vocabulary is not an implemented refund workflow. `tbl_approvals` is unmapped in production source as documented by GAP-025.
- A paid-order void currently changes local shift aggregates and inventory; it is not evidence that funds were returned to a customer or that an external payment was reversed. Whether paid void is permitted, requires approval, or must be represented as a refund/correction is a domain decision, not inferred here.
- `PaymentStatus.PARTIAL` exists in the enum and V9 schema, but the pending-payment service explicitly rejects PARTIAL settlement. No partial-payment allocation model was found.

### 3.3 Schema decision boundary

OAD-031 remains OPEN: whether `payment_method` on `tbl_orders` is an interim V9 baseline or should be reverted in favor of a payment table is not decided. The audit recommends no schema alteration. OAD-010 remains partially resolved, with detailed lifecycle rules open.

## 4. Financial finalization and reporting

- The only inspected legacy close/finalization-like workflow is shift close: it locks the shift, rejects close while ACTIVE orders remain, recomputes expected cash as opening balance plus cash sales minus expenses, records physical cash, variance, close actor/time, and marks the shift CLOSED.
- This is a shift-level cash count, not a financial-period finalization. It does not establish a store-wide reporting-period boundary, readiness snapshot across Order/Payment/Cash/Inventory, immutable report snapshot, finalization run, source watermark, or post-finalization adjustment workflow.
- The V9 schema has `tbl_shifts`, `tbl_orders`, `tbl_expenses`, `tbl_stock_ledger`, and audit tables, but no dedicated payment, settlement, financial-period, finalization-run, or immutable financial-report snapshot table.
- The inspected legacy reporting paths include dashboard aggregates and top-selling-product queries over orders. They are not evidence of immutable, reconciled period reports or a close/reopen/adjustment contract.
- OAD-035 is OPEN. ADR-0011 accepts an application-level Period Finalization Coordinator as a coordination pattern only; source-domain ownership, period identity, readiness contracts/version, watermarks, immutable snapshot ownership, exception approval, idempotency, crash recovery, late events and adjustments remain unresolved.
- Business Date (OAD-006) must not be assumed identical to a financial reporting period. The finalization design must coordinate with the approved Store Business Calendar without inventing a period/cutoff policy.

## 5. Test evidence and missing verification

### Existing tests observed

- Order write integration tests cover cash/non-cash/pending void, inventory restoration, shift aggregate reversal, cross-store void denial, cashier void denial, order edits, duplicate cart lines, non-positive quantity, invalid payment method, and payment of voided-order rejection.
- Pending-order tests cover unpaid visibility, successful single payment, and rejection of a second payment without adding shift cash twice.
- Shift tests cover shift lifecycle happy path and cross-store isolation. They do not establish financial-period finalization.

### Missing or unverified test families

1. Audit row committed atomically with critical business mutation; injected audit persistence failure and rollback policy.
2. Process crash between event publication and asynchronous audit handling; duplicate delivery, retry, replay, and durable recovery.
3. Append-only tenant audit enforcement, tamper-evidence, actor/delegation attribution, denied-action/security-event recording, and read failure visibility.
4. Payment attempt lifecycle, multiple tenders, partial allocations, duplicate provider callbacks, out-of-order callbacks, settlement mismatch, fees, chargebacks and reconciliation.
5. Paid-order refund/partial refund, provider reversal, refund idempotency, post-void behavior and inventory/cash impact.
6. Shift close racing with payment, expense, void/refund and delayed events; consistent expected cash and recovery after failure.
7. Financial-period readiness, stale/unknown source state, concurrent source mutation during finalization, immutable snapshot, retry/crash recovery, late events and approved adjustments.
8. MySQL 8.4 transaction/locking/constraint tests for the above. Existing happy-path integration tests do not establish these guarantees.

## 6. Gap register additions

- **GAP-031 — Tenant audit integrity and delivery:** mutable tenant audit storage, no V9 append-only triggers, asynchronous non-outbox order audit path, sparse business-action coverage and hidden read failures. OAD-027.
- **GAP-032 — Payment records and settlement lifecycle:** order-level method/status only; no payment-attempt/settlement/refund records or reconciliation. OAD-010, OAD-031.
- **GAP-033 — Paid void versus refund semantics:** paid void reverses local inventory and shift aggregates but does not implement or prove external refund/settlement reversal; PARTIAL is rejected despite schema vocabulary. OAD-010, OAD-027, OAD-031.
- **GAP-034 — Financial-period finalization:** shift close exists, but no period coordinator implementation, readiness snapshot, immutable financial snapshot or adjustment workflow was found. OAD-006, OAD-027, OAD-035.

These additions overlap existing GAP-010 (audit durability), GAP-012 (order/payment/financial model), GAP-023 (order lifecycle completeness), and GAP-029 (shift/expense audit evidence); the new IDs provide the deeper evidence trail and do not replace those entries.

## 7. Decision and implementation guardrails

1. Keep OAD-027 technical audit contract open; do not choose event taxonomy, atomicity policy by event class, retention, or tamper-evidence mechanism by inference.
2. Keep OAD-031 open; do not add/remove payment schema or choose a gateway.
3. Preserve OAD-010's separation of Order commitment, Payment state and Fulfillment; do not infer detailed transitions from the legacy combined model.
4. Keep OAD-035 open; do not introduce period policy, finalization tables, immutable snapshots or a dedicated Finance domain without owner/domain design.
5. Do not equate a paid-order void with a refund or settlement reversal.
6. Do not conflate tenant business audit, platform audit, security events, operational logs, inventory ledger and cash/financial records.
7. No runtime, schema, API, authorization, financial, accounting, or product-policy changes are included in this audit.

## 8. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-02 | Initial read-only source audit of tenant/platform audit, payment/void/refund, and financial finalization evidence | READ-ONLY SOURCE AUDIT |
