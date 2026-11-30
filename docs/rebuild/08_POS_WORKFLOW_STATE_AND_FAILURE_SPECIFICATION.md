# POS Workflow State and Failure Specification

**Status:** PROPOSED DISCOVERY / TEST INPUT — business transitions and unresolved OADs require owner review.
**Scope:** Shared POS workflow candidates, with vertical-specific behavior kept outside shared Core unless explicitly contracted.

## 1. Modeling rules

- Separate order lifecycle, payment lifecycle, fulfillment lifecycle, kitchen work, inventory movements, shift lifecycle and cash movements. A single status must not stand in for several independent facts.
- State transitions must be explicit commands with actor, scope, preconditions, postconditions and audit evidence.
- Reject illegal transitions; do not silently repair state or auto-close operational sessions.
- Persist financial effects atomically with the state transition or use a documented outbox/reconciliation protocol.
- Retried commands must be idempotent; concurrent commands must have deterministic outcomes.
- This document records candidate models, not final policy. OAD-008, OAD-009, OAD-010, OAD-029, OAD-031 and OAD-035 remain open where applicable.

## 2. Order lifecycle candidate

Candidate conceptual states:
- `OPEN`: editable order/work in progress.
- `SUBMITTED`: accepted for downstream preparation/fulfillment; exact trigger depends on vertical.
- `COMPLETED`: operational work completed; must not imply payment settled unless policy explicitly couples them.
- `CANCELLED`: stopped before financial finalization, with any inventory reservation/movement reconciled.
- `VOIDED`: authorized reversal of a previously recognized transaction; never delete financial history.

Candidate transition constraints:
- Create -> OPEN.
- OPEN -> SUBMITTED only after validation and required inventory/price snapshot checks.
- OPEN -> CANCELLED with release/reversal of any reservation.
- SUBMITTED -> COMPLETED only when required fulfillment conditions are met.
- Finalized orders are not edited in place; use explicit adjustment/reversal workflows.
- VOIDED requires permission, reason, actor, target order, scope, and compensating ledger/cash/payment effects.

Unresolved: whether the POS verticals share a common order lifecycle, how table service and retail checkout differ, and whether the V9 ACTIVE/COMPLETED/VOID values are retained or migrated (OAD-010).

## 3. Payment lifecycle candidate

Payment method and payment status are separate dimensions.

Candidate payment states:
- `PENDING`: payment intent recorded, no settlement asserted.
- `PARTIALLY_PAID`: amount received is less than amount due.
- `SETTLED`: confirmed amount received satisfies the due amount.
- `FAILED`: attempt failed without financial recognition.
- `CANCELLED`: intent cancelled before settlement.
- `REFUNDED` / `PARTIALLY_REFUNDED`: explicit compensating refund records, not deletion of original payment.

Candidate invariants:
- Amounts use `BigDecimal` and explicit currency/scale rules.
- Total captured/settled amount cannot exceed due unless an explicit overpayment policy exists.
- A payment retry cannot create duplicate settlement.
- Provider callbacks (if any) are authenticated, replay-safe and correlated to an internal payment attempt.
- Refunds reference original settlement and require actor, reason, amount and audit trail.
- A payment method such as CASH/CARD/TRANSFER is not itself evidence that payment succeeded.

Unresolved: cash-only versus external methods, partial payment policy, split tender, provider integration, refund ownership and finalization rules (OAD-031, OAD-035).

## 4. Inventory lifecycle candidate

Inventory movement is a ledger fact, not an incidental side effect of editing an order.

Candidate movement classes:
- reservation / allocation;
- sale consumption;
- release of reservation;
- return / reversal;
- adjustment with reason and authority;
- recipe/production consumption where the vertical requires it.

Invariants:
- Every movement is scoped to the POS store and item.
- Every movement has immutable quantity, unit, reason, source reference, actor/system identity and recorded time.
- On-hand/reserved/available quantities are derived or reconciled from a clearly designated source of truth.
- Negative stock policy is explicit and enforced atomically.
- Retried commands do not duplicate movements.
- Reversal creates a compensating movement; it does not rewrite history.
- Inventory mutation and the business transition are atomic or coordinated through a durable outbox/saga with reconciliation.

Unresolved: whether inventory is reserved at submission or consumed at payment/fulfillment, negative stock policy, stock count adjustments and F&B recipe consumption timing.

## 5. Shift and cash lifecycle candidates

Shift candidate:
- `OPEN` -> `CLOSING` -> `CLOSED`.
- `CLOSING` freezes or explicitly reconciles concurrent cash/order activity.
- `CLOSED` is immutable; corrections are separate audited adjustments.
- Opening a second shift must not silently close the first. Reject or require an explicit reconciliation flow.

Cash-session candidate (separate from staff shift):
- `OPEN` -> `RECONCILING` -> `CLOSED`.
- Track opening float, cash-in, cash-out, paid cash sales, refunds, expected cash, counted cash and variance.
- Every movement has a category, amount, actor, source reference and reason.
- Expected cash is calculated from immutable movement records, not overwritten totals.
- Variance requires acknowledgement and potentially approval based on policy.

Unresolved: whether cash session is a separate aggregate or part of shift, who may open/close/reconcile, whether multiple drawers/terminals exist, and variance policy (OAD-008/OAD-009).

## 6. Fulfillment and kitchen candidate

- Fulfillment state is independent of payment state.
- F&B kitchen work may use item-level states such as QUEUED, PREPARING, READY, SERVED/CANCELLED; exact values and transitions require OAD-029.
- Retail fulfillment may instead use PICKING, PACKED, HANDED_OVER; it must not inherit kitchen states.
- A shared Order contract should expose stable lifecycle facts without importing vertical-specific entities.
- Notifications are emitted after durable commit, scoped to the authorized tenant/store audience, and should be recoverable if delivery fails.

## 7. Failure and adversarial scenarios

| Scenario | Required outcome |
|---|---|
| Same create command submitted twice | One business result; duplicate safely returns or rejects with stable idempotency semantics |
| Two requests reserve final unit simultaneously | No oversell unless explicit policy allows it; deterministic conflict |
| Payment callback replay | No duplicate settlement or cash movement |
| Order void races with payment | One valid winner; losing command observes final state and cannot double-reverse |
| Shift close races with payment | Payment either commits before close or is rejected; no orphaned cash total |
| Client disconnects after commit | Retry discovers prior result; no duplicate order/payment |
| Database failure midway through order + inventory update | Full rollback or durable recoverable workflow; no partial ledger corruption |
| Notification delivery fails | Business transaction remains committed; durable retry/outbox records delivery work |
| Cross-store identifier supplied | No data disclosure or mutation; indistinguishable not-found/forbidden policy as designed |
| Unauthorized approval replay | Rejected; approval is bound to exact actor/action/resource/scope and one-time expiry |
| Invalid transition requested | Rejected without side effects |
| Decimal rounding boundary | Stable currency-aware result; no binary floating-point arithmetic |

## 8. Acceptance evidence before implementation

For each adopted workflow, produce:
1. Approved state diagram and transition table.
2. Command/API contract and authorization matrix.
3. Aggregate ownership and persistence constraints.
4. Transaction, idempotency and concurrency strategy.
5. Audit and event/outbox contract.
6. Positive, negative, rollback, replay and race-condition tests.
7. OAD disposition for any decision currently marked open.

No state name or candidate transition in this document closes an OAD.


## 9. Legacy payment guardrail remediation trace

The legacy runtime currently uses a smaller state model than the candidate model above. The following containment guardrails are being added without claiming that the broader order/payment lifecycle has been approved:

- Checkout accepts only the existing `PaymentMethod` values (`CASH`, `QRIS`, `CARD`, `TRANSFER`, `EWALLET`) or the explicit `PENDING` unpaid sentinel. Unknown values are rejected before stock mutation.
- Pending payment finalization requires the legacy order to remain `ACTIVE`; a `VOID`, `CANCELLED`, or otherwise non-active order cannot be paid.
- Regression tests verify that invalid methods do not mutate stock and a voided pending order cannot change payment or shift totals.

These are defensive legacy runtime constraints, not approval of the future POS payment model. OAD-010 and OAD-031 remain open; partial settlement, refunds, split tender, external payment evidence, and the final lifecycle remain undecided.


The legacy checkout/update request path also validates the cart in the service layer before any inventory mutation: the cart must be non-empty, each line must have a non-blank item ID and positive quantity, and duplicate item IDs are rejected. HTTP checkout/update endpoints additionally activate Jakarta Bean Validation. These controls do not replace domain-level pricing, stock, or authorization invariants.


## 10. Legacy pending-order replacement reconciliation

The legacy pending-order update endpoint treats the submitted cart as the complete replacement cart. Retained lines adjust reserved stock by quantity delta; new lines reserve stock; omitted lines release their previously reserved quantity and are removed from the order-item collection. The service validates the full cart before inventory changes and locks store-scoped item rows for stock mutations. Integration coverage verifies stock restoration, new reservation, and deletion of the omitted order-item row. This containment fix does not decide the future POS inventory lifecycle; related OADs remain open.
