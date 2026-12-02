# ZiroPOS --- Frontend Architecture and Backend Integration

**Document ID:** ZP-ARCH-008\
**Status:** PROPOSED --- Current frontend implementation requires
separate audit

------------------------------------------------------------------------

## 1. Purpose

This document defines how the frontend should align with the backend
modular architecture while preserving user experience and avoiding
duplicate business authority.

The frontend may have its own presentation-oriented structure. It does
not need to mirror every backend package one-to-one.

## 2. Frontend responsibilities

Frontend owns: - Pages and navigation. - Components and visual
composition. - Form state and client-side validation for usability. -
Loading, error, empty, and success states. - Presentation state and
transient interaction state. - API client integration. -
Capability-aware navigation and feature visibility. - Accessibility and
responsive behavior.

Frontend does not own: - Tenant authorization. - Effective
permissions. - Authoritative financial totals. - Inventory truth. -
Payment/refund truth. - Shift/cash truth. - Audit truth. - Protected
lifecycle transitions.

## 3. Proposed frontend organization

Adapt to the existing framework and repository conventions after audit.
Candidate structure:

``` text
src/
├── app/
│   ├── routing/
│   ├── providers/
│   └── configuration/
│
├── shared/
│   ├── ui/
│   ├── layout/
│   ├── hooks/
│   ├── utilities/
│   └── types/
│
├── core/
│   ├── auth/
│   ├── session/
│   ├── authorization/
│   ├── capability/
│   └── tenant-store/
│
├── features/
│   ├── catalog/
│   ├── order/
│   ├── payment/
│   ├── inventory/
│   ├── cash/
│   ├── shift/
│   ├── reporting/
│   ├── retail/
│   ├── fnb/
│   └── service/
│
└── infrastructure/
    ├── api/
    ├── persistence/
    ├── monitoring/
    └── integrations/
```

This is a target proposal, not a claim about current frontend files.

## 4. API integration

-   Centralize HTTP client configuration.
-   Define typed request/response contracts.
-   Normalize error handling.
-   Handle authentication/session expiry consistently.
-   Avoid duplicating backend business rules in client services.
-   Avoid hardcoded API response assumptions.
-   Keep API transport concerns out of visual components where
    practical.
-   Use generated types from OpenAPI only after the API contract is
    stable and generation is validated.

## 5. Authorization and capability-aware UX

The backend returns or exposes an effective capability/permission view
suitable for the current user and scope.

Frontend may use that view to: - Hide unavailable navigation. - Disable
unavailable actions. - Explain why a feature is unavailable. - Adapt the
UI to the active business workflow.

Every protected backend endpoint must still enforce authorization
independently. A manipulated browser state or local storage value must
not grant access.

Do not treat a role string in local storage as an authorization
authority.

## 6. State ownership

Separate: - Server state: data fetched from backend. - Client
interaction state: modal open, selected tab, unsaved form input. -
Derived presentation state: filtered/sorted display values. - Persisted
user preferences: only when explicitly designed and safe.

Do not seed production workflows with mock data and then treat it as
real transaction state.

Optimistic updates may be used only when rollback, conflict, and
reconciliation behavior are defined.

## 7. Domain feature boundaries

Candidate feature ownership: - `order`: order creation, editing, order
details. - `payment`: payment UI and payment result display. -
`inventory`: stock views and adjustment workflows. - `cash`: cash
session and reconciliation UI. - `shift`: employee shift UI. - `fnb`:
tables, kitchen display, reservations, recipes. - `retail`: barcode,
checkout-specific interactions, returns. - `service`: appointment and
service workflows.

Features may share visual components from `shared/ui`, but must not
share hidden business rules through generic UI utilities.

## 8. UX requirements

Every critical workflow must handle: - Loading. - Empty state. -
Validation failure. - Permission denied. - Capability unavailable. -
Network failure. - Session expiry. - Conflict/concurrent update. -
Success confirmation. - Retry where safe. - Keyboard and assistive
technology behavior.

Financial actions require clear confirmation and result presentation.
Destructive or irreversible actions must display the consequences and
collect required reason/approval information.

## 9. Frontend migration strategy

1.  Inventory current pages, contexts, services, mock data, and API
    calls.
2.  Map each feature to backend domain and API contract.
3.  Identify mismatched fields, enum values, and lifecycle assumptions.
4.  Preserve useful design and interaction patterns.
5.  Refactor API/state boundaries before replacing screens wholesale.
6.  Integrate one workflow at a time.
7.  Add end-to-end tests for critical user journeys.
8.  Remove mock behavior only when the real contract and workflow are
    verified.

## 10. Frontend release gate

A feature is ready when: - It consumes the approved API contract. - It
does not trust client-side authorization. - It handles capability and
permission differences. - It handles errors and session expiry. - It has
loading/empty/conflict states. - It is responsive and accessible. -
Critical actions are protected against accidental duplicate
submission. - End-to-end tests cover the real backend workflow.


## 11. Persistence baseline does not leak into frontend authority

The backend V9 schema is an internal persistence contract. Frontend
types and forms must follow approved API DTOs, not SQL table definitions.
The frontend must not infer authorization or lifecycle transitions from
the presence of a V9 column, nor submit database-controlled scope/actor
fields as trusted values.
\n\n## 12. Current frontend consumer audit evidence\n\nThe read-only cross-repository source audit is recorded in [ZP-REBUILD-036](../rebuild/34_FRONTEND_BACKEND_API_CONSUMER_SOURCE_AUDIT.md). It verified that the mounted frontend login still uses local demo authentication, the Axios client and React auth context use separate state stores, frontend auth routes/payloads drift from the backend's two-step session lifecycle, catalog/user/order service contracts contain endpoint or payload mismatches, and Product/Shift contexts retain local demo state.\n\nThis evidence does not change the target responsibilities in this document. Frontend RBAC remains presentation-only; the backend owns authorization, tenant/store scope, and authoritative business state. The audit is read-only and does not approve an API contract, owner decision, or frontend implementation.\n