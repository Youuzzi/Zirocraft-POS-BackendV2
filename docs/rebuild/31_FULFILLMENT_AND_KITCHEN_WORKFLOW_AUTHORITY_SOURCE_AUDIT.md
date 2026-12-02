# Fulfillment and Kitchen Workflow Authority Source Audit

**Document ID:** ZP-REBUILD-033  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — no fulfillment, kitchen, override, or vertical workflow policy approved  
**Baseline commit:** `504c1ab6a7fa2e1979be9182b404c43879101d15`  
**Related:** OAD-010, OAD-023, OAD-027, OAD-029, OAD-035; GAP-060–GAP-061

## 1. Purpose and evidence boundary

This audit traces the legacy Order fulfillment and per-item Kitchen status model through `OrderController`, `OrderServiceImpl`, `OrderEntity`, `OrderItemEntity`, status enums, `SecurityConfig`, event publication, V9 persistence and the inspected integration-test inventory.

It is a source/DDL/test inventory, not approval of a target workflow, vertical-specific state machine, KDS/realtime architecture, or role policy. OAD-029 remains authoritative and OPEN. No runtime, schema, API, authorization, or workflow behavior is changed by this document.

## 2. Current persisted status model

| Concern | Current representation | Source behavior |
|---|---|---|
| Order commitment/lifecycle | `OrderEntity.orderStatus` | ACTIVE / COMPLETED / VOID are used independently from payment and fulfillment |
| Payment | `OrderEntity.paymentStatus` | Separate field; payment state is not the fulfillment state |
| Order fulfillment | `OrderEntity.fulfillmentStatus` | OPEN, PREPARING, READY, SERVED, COMPLETED |
| Item kitchen progress | `OrderItemEntity.kitchenStatus` | OPEN, PREPARING, READY, SERVED, VOID |
| Station attribution | `OrderItemEntity.stationName` | Plain string snapshot; no station registry/assignment consumer established in this audit |

The separate fields are a useful existing distinction, but they do not establish a complete target state machine or authoritative derivation rules.

## 3. Direct client authority and transition validation

### 3.1 Order fulfillment

`OrderServiceImpl.updateOrderFulfillmentStatus`:
- Loads the order and related shift under store-scoped queries and pessimistic locks.
- Requires the parent Order to be ACTIVE.
- Parses the caller-supplied string using `FulfillmentStatus.valueOf`.
- Rejects only a status whose enum ordinal is lower than the current status.
- Persists the requested status directly on the Order.

The ordinal comparison prevents a simple backward move, but it does not validate an explicit allowed-transition graph, prerequisites, actor capability, vertical/channel applicability, item completion, or whether a transition is terminal. Since the caller can submit any later enum value, OPEN can be moved directly to COMPLETED without observed intermediate evidence. Enum ordering is also being used as business policy.

### 3.2 Per-item Kitchen status

`OrderServiceImpl.updateOrderItemKitchenStatus`:
- Requires the parent Order to be ACTIVE and obtains store-scoped order/shift locks.
- Confirms that the item belongs to the loaded Order.
- Parses the caller-supplied string using `KitchenStatus.valueOf`.
- Assigns the requested Kitchen status without checking an allowed transition graph or prerequisites.

The inspected method permits any enum value, including VOID, without requiring an item-void reason or demonstrating inventory/cash/order-line reversal semantics. No evidence was found here that item kitchen states derive the parent fulfillment status, or that parent fulfillment is reconciled against all non-void order lines.

### 3.3 Actor and authorization boundary

The controller allows OWNER, ADMIN, SUPERVISOR, WAITER and KITCHEN to update item kitchen status. Fulfillment updates additionally allow KASIR. HTTP route matchers and method-level `@PreAuthorize` repeat the same broad role sets.

The service methods accept no authenticated actor parameter and perform no service-layer permission evaluation. The source therefore establishes route-level role gating, but not action-level permission checks, station assignment, actor attribution, delegated override, or separation of duties. The role list is legacy behavior, not an owner-approved target policy.

## 4. Event and audit evidence

Both methods publish `OrderEvent` records after changing status. The event carries the Order creator's email, not an explicitly supplied actor who performed the transition. The kitchen event uses source `KDS`; fulfillment uses `DASHBOARD`.

The existing `OrderEventListener` is asynchronous. This is not proof of an atomic business audit record: event delivery/audit persistence can be decoupled from the status mutation, and the event's actor field may identify the order creator rather than the acting operator. The event payload records a textual old/new status description, but no stable transition command ID, reason, approval reference, station identity, or explicit outcome contract was established in the inspected path.

This finding is consistent with the wider OAD-027 audit durability concerns; it does not define a replacement audit contract.

## 5. Tests and verification coverage

The inspected test tree includes order creation/update/payment/void, pending-order flow, response, inventory and cross-store isolation tests. No dedicated integration test was found for:
- Fulfillment allowed-transition matrix or direct OPEN-to-COMPLETED movement.
- Kitchen allowed-transition matrix, item VOID semantics, or invalid transition handling.
- Deriving/reconciling Order fulfillment from item states.
- Actor/role/station authorization for each transition.
- Same-store cross-operator actions and delegated override.
- Concurrent status transitions and lost-update behavior.
- Audit/event delivery failure and actor attribution.
- Vertical/channel-specific differences in preparation, service, pickup, delivery or partial fulfillment.

The order entity has an optimistic `@Version` field, while these service methods also lock the associated Shift and Order. The presence of locks/versioning is not a substitute for tests proving transition invariants and conflict handling.

## 6. OAD-029 and related decision boundaries

OAD-029 asks whether fulfillment is derived from item states or may be set directly by an authorized actor. Its recorded options include derived fulfillment by default with a reasoned supervisor override, but the recommendation is not accepted.

Before implementation, the owner/domain design still needs to determine:
- Which fulfillment states and transitions are shared Core semantics versus vertical/channel-specific.
- Whether fulfillment is derived, explicitly commanded, or a hybrid with controlled overrides.
- Whether partial fulfillment is represented at order-line/quantity level and how it affects parent status.
- How item VOID differs from Order VOID, cancellation, unavailability, remake and post-preparation waste.
- Which roles/permissions may advance, reverse, override or correct each state, and what approval/reason is required.
- Whether station/work-center assignment is a real domain resource and how it scopes KDS visibility and actions.
- How Order acceptance, payment, preparation and fulfillment remain separate under OAD-010/OAD-011.
- How every critical transition is audited reliably under OAD-027 and correlated with finalization evidence under OAD-035.

No recommendation in this audit closes OAD-029 or authorizes a role grant, state transition, station model, realtime transport, schema change or runtime remediation.

## 7. Findings

- **GAP-060 (P1): Fulfillment authority and transition contract.** Client-supplied fulfillment state is persisted with only ordinal monotonicity; no explicit transition graph, prerequisites, derivation contract or vertical/channel applicability is enforced.
- **GAP-061 (P1): Kitchen item transition and actor evidence.** Client-supplied item state is persisted without transition validation; service does not receive the acting principal, and async events attribute the Order creator rather than a verified transition actor. Item VOID semantics and station authority are not established.

These gaps are discovery findings, not implementation tasks authorized by themselves.

## 8. Safety and implementation boundary

- OAD-029 remains OPEN. OAD-010 and OAD-027 remain separate lifecycle and audit decision gates.
- OAD-023 remains OPEN; this audit does not activate WebSocket/STOMP or KDS realtime delivery.
- Do not derive parent fulfillment from item statuses, or allow direct overrides, until the owner-approved contract defines the invariant.
- Do not interpret legacy role matchers as final permission grants.
- Do not silently equate item VOID with Order VOID, inventory restoration, payment reversal or cash movement.
- No source, test, API, schema, role, realtime, financial or runtime behavior is modified.

## 9. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-02 | Initial read-only source audit of Order fulfillment and per-item Kitchen status authority, transition validation, actor attribution and tests | READ-ONLY |
