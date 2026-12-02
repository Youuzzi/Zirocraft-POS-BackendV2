# OAD-020 — Subscription Billing Scope Decision Brief

**Document ID:** ZP-REBUILD-020  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** PROPOSED DECISION BRIEF — OWNER DECISION REQUIRED  
**Related decisions:** OAD-003 (Tenant subscription and entitlement scope), OAD-001 (Tenant/Store relationship), OAD-024 (Central Platform administrative role governance)  
**Authority:** Recommendation only. OAD-020 remains OPEN.

## 1. Executive summary

OAD-020 determines how much of the commercial subscription lifecycle belongs in the initial ZiroCraft SaaS platform. It is separate from OAD-003: OAD-003 addresses subscription ownership and entitlement inheritance; this decision addresses billing operations, invoice/payment handling, grace periods, suspension, and recovery.

**Recommendation: Option B — staged subscription management with controlled manual billing.**

The initial scope should support Tenant-anchored subscription records, plan and entitlement assignment, contract periods, invoice records, and auditable manual reconciliation of payment status where required. It should not include an automated payment gateway, stored payment credentials, automated collection, or automated dunning. Grace and suspension policy should be explicit and configurable, but suspension should require an authorized, auditable platform action until automated lifecycle behavior is separately approved.

This recommendation is not an owner decision and does not authorize implementation.

## 2. Decision question

What commercial subscription and billing capabilities are required for the first production release, and which should be deferred?

Distinguish subscription/entitlement administration, invoice issuance, payment reconciliation, payment collection/provider integration, grace periods, suspension/reinstatement/cancellation, and Central Platform governance versus POS enforcement.

## 3. Product and architecture constraints

1. POS and WMS remain independent products with separate backends, databases, tenant identities, authorization, and business workflows.
2. A POS Tenant is the proposed commercial subscription anchor under OAD-003 Option C, but OAD-003 remains OPEN until owner approval.
3. Central Platform billing governance is separate from POS tenant-facing roles and POS operational authorization.
4. `PLATFORM_BILLING_ADMIN` is a Central Platform role vocabulary, not evidence that billing features or permissions exist.
5. Central Platform must not connect directly to or mutate POS persistence. POS remains authoritative for local entitlement enforcement and business operations.
6. No payment gateway is currently approved or assumed.
7. Subscription status, invoice status, payment status, entitlement state, Tenant lifecycle, and Store lifecycle are distinct concepts; none should be inferred solely from another label.

## 4. Options

### Option A — Entitlement administration only

Manage plans, subscription assignment, entitlement grants, effective dates, and administrative status. Defer invoices, payment records, grace periods, and suspension workflows.

**Advantages:** smallest initial scope; avoids provider, invoice, tax, and reconciliation complexity.

**Costs and risks:** commercial receivables and customer billing remain external/manual; platform operators lack a first-class invoice history; workarounds may be difficult to audit.

### Option B — Staged subscription management with controlled manual billing (recommended)

Manage Tenant-anchored subscriptions, plan/entitlement assignment, contract periods, invoice records, and auditable manual payment-status reconciliation. No automated payment gateway or credential storage. Grace periods and suspension rules are explicit, while suspension and reinstatement require authorized platform action and audit evidence.

Defer automated collection, provider webhooks, dunning, automated suspension/recovery, proration, complex tax calculation, and accounting integrations to separately approved stages.

**Advantages:** usable commercial operating record without payment-provider risk; traceable invoices and manual reconciliation; billing and entitlement responsibilities remain separable.

**Costs and risks:** manual reconciliation requires evidence, separation of duties, correction workflows, and operational controls; invoice numbering, tax/legal requirements, and accounting exports need detailed design before production invoicing is claimed.

### Option C — Full automated subscription billing

Include invoice generation, gateway integration, automated collection, provider callbacks, retries/dunning, grace periods, automatic suspension/reinstatement, proration, refunds/credits, and reconciliation.

**Advantages:** greater automation after provider integration.

**Costs and risks:** expands scope and security/compliance obligations; requires provider selection, idempotent callbacks, reconciliation, disputes/refunds, tax/invoice rules, failure recovery, and support operations.

## 5. Recommended initial capability boundary

| Capability | Recommendation | Boundary |
|---|---|---|
| Plan/catalog administration | Include | Versioned plan and capability definitions; do not silently rewrite existing contracts |
| Tenant subscription record | Include | Tenant anchor, contract term, status, effective dates; Store subscriptions are not implied |
| Entitlement assignment | Include subject to OAD-003 approval | POS remains local enforcement authority |
| Invoice record | Include after invoice/legal requirements are confirmed | Issued invoice facts are immutable; corrections use linked credit/correction records |
| Manual payment reconciliation | Include as controlled evidence/status recording | Record external reference, amount/currency/date, actor, and evidence metadata; never store card/bank credentials |
| Automated payment gateway | Defer | Requires provider, security, webhook, idempotency, refund and reconciliation design |
| Grace period | Define policy; configure only after approval | Explicit trigger, start/end, eligible states and exceptions |
| Suspension/reinstatement | Manual authorized action initially | Reason, actor, approval where required, effective time, audit |
| Automated dunning/retries | Defer | Requires collection provider and retry/communication policy |
| Proration, complex tax, accounting integration | Defer | Separate commercial/legal and technical design |

This is a recommendation, not an approved capability list.

## 6. Lifecycle semantics

The detailed design must not collapse these state dimensions:

- **Subscription lifecycle:** draft, pending activation, active, non-renewing, expired, suspended, cancelled (final vocabulary to be reviewed).
- **Invoice lifecycle:** draft, issued, due, partially paid, paid, overdue, voided/credited (legal behavior and final vocabulary to be reviewed).
- **Payment record:** externally reported/manual payment evidence and reconciliation outcome; not equivalent to provider settlement unless evidence supports it.
- **Entitlement lifecycle:** effective grants/restrictions and their effective interval, resolved under OAD-003.
- **Tenant/Store lifecycle:** access restrictions coordinate through explicit contracts; billing status must not silently rewrite business data.

A paid invoice does not automatically prove every capability is available; an unpaid invoice does not automatically imply immediate suspension. Effective access follows approved policy, explicit state transitions, and POS-side enforcement.

## 7. Security, governance, and audit requirements

1. Least-privilege permissions for plan/subscription changes, invoice issuance/correction, payment reconciliation, suspension, and reinstatement.
2. Separation of duties for high-impact adjustments and suspension; no self-approval where independent approval is required.
3. Step-up authentication for sensitive billing and lifecycle actions.
4. Append-only audit evidence for issued invoices, reconciliation, corrections, plan/entitlement changes, suspension, and reinstatement.
5. Idempotency and duplicate detection for any future provider callback or payment event.
6. Minimize payment data; do not store raw card data, bank credentials, secrets, or provider tokens in ordinary billing records or audit payloads.
7. Strict tenant/operator scope; Central Platform billing operators do not receive POS business permissions.
8. Fail-closed behavior for invalid/unavailable entitlement state without silently deleting historical business data.
9. Effective dating, concurrency control, and reproducible entitlement resolution.
10. Recovery procedures for partial failures between billing records and product-side entitlement enforcement.

## 8. Dependencies and non-goals

- **OAD-003:** subscription ownership, Tenant baseline, Store entitlement grants, and quota scope. Not decided here.
- **OAD-001:** Tenant/Store cardinality and identity scope. No final schema is assumed.
- **OAD-024:** Central Platform role delegation and least privilege. The role name `PLATFORM_BILLING_ADMIN` does not approve its permission matrix.
- **OAD-027:** audit contract and atomicity.
- **OAD-022:** deployment, operations, backup, monitoring, and recovery.

Non-goals: selecting a payment gateway; enabling online payment collection; defining jurisdiction-specific tax/invoice compliance; approving POS/WMS shared subscriptions; sharing tenant IDs, databases, or runtime between POS and WMS; implementing billing, subscription, entitlement, invoice, or payment schema/API/runtime behavior.

## 9. Questions before production implementation

1. Which jurisdictions/legal entities issue invoices, and what mandatory fields, numbering, and retention apply?
2. Is manual payment reconciliation required at launch, and what evidence is acceptable?
3. Who may issue, void, credit, reconcile, suspend, and reinstate; which actions require dual approval?
4. What are grace-period triggers, duration, notifications, and exceptions?
5. Which POS capabilities remain available during overdue, suspended, cancelled, or expired states?
6. How are business records and data access handled during suspension and termination?
7. Are renewals monthly, annual, fixed-term, or contract-specific?
8. Are discounts, trials, coupons, add-ons, refunds, credits, proration, or negotiated contracts in initial scope?
9. What reconciliation evidence and reporting are required?
10. How is divergence between Central Platform billing state and POS entitlement state recovered?

## 10. Decision record

**Recommendation:** Option B — staged subscription management with controlled manual billing.  
**Owner decision:** NOT RECORDED.  
**OAD-020 status:** OPEN.  
**Implementation authorization:** NOT GRANTED. No schema, API, provider, payment collection, automated suspension, or runtime change is authorized by this brief.

## Revision history

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-02 | Initial decision brief; Option B recommended for owner review; OAD-020 remains OPEN |
