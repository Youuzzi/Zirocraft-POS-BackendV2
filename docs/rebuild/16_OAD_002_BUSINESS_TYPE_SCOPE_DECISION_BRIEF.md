# OAD-002 Decision Brief — Business Type and Vertical Scope

**Document ID:** ZP-REBUILD-018  
**Version:** 1.0  
**Status:** PROPOSED DECISION BRIEF — NOT AN OWNER DECISION  
**Decision:** OAD-002 — Business Type Scope  
**Related decisions:** OAD-001 Tenant and Store Relationship; OAD-003 Plan and Capability Scope; OAD-014 Catalog and Product Model

## 1. Executive summary

OAD-002 asks whether business type is selected once per Tenant, configured independently per Store, or whether a Tenant may operate multiple business types. The answer affects Business Profile, vertical workflow selection, catalog semantics, reporting, capability evaluation, and later subscription rules.

**Recommended option for owner review: Option B — a Tenant may operate multiple business verticals across its Stores; each Store selects one primary operational vertical for the initial product model.**

This recommendation deliberately separates three concepts:

1. **Business Profile:** the Tenant's organization and commercial identity (for example, legal/display name, industry description, contact and registration details). It is not itself a workflow selector.
2. **Business Vertical:** the POS operating model that determines which vertical-specific workflows and policies are available (initial candidates: Retail, Food & Beverage, and Service).
3. **Store Operating Configuration:** Store-specific settings such as Scheduled/Continuous operation, timezone, Business Date policy, registers, and other operational policies. These are not Business Verticals.

Under the recommended option, one Tenant can own Stores operating different verticals. A Store has one primary vertical at a time in the initial release; multiple vertical workflows inside one Store are deferred until a concrete use case and cross-workflow invariants are approved.

This is a recommendation only. OAD-002 remains OPEN. No schema, API, entitlement, catalog, or runtime behavior is approved by this brief.

## 2. Decision questions for the owner

The owner decision should explicitly answer:

1. Is the business vertical fixed for the whole Tenant, or may Stores under one Tenant use different verticals?
2. Is a Store assigned exactly one primary vertical, or may one Store operate multiple verticals concurrently?
3. Can the primary vertical of an existing Store change after transactions exist? If yes, what migration, history, and effective-date rules apply?
4. Is Business Profile an organization-level identity independent of vertical selection?
5. Which verticals are in the initial product scope, and which are future candidates only?
6. Can vertical-specific configuration coexist with shared Core capabilities without creating separate identity, tenant, payment, or inventory authorities?
7. Which reports are shared across Stores and which must preserve vertical-specific meaning?

The selected option must not silently decide plan/capability inheritance (OAD-003), tenant/store cardinality (OAD-001), or catalog ownership details (OAD-014).

## 3. Terminology and boundary

| Term | Meaning | Must not be confused with |
|---|---|---|
| Business Profile | Tenant's organization/business identity and descriptive/commercial metadata | Runtime workflow selection or entitlement |
| Business Vertical | A defined operating model with its own domain policies and workflows | Legal entity type, industry label, or Store operating mode |
| Store | Operational POS location belonging to a Tenant | Business vertical itself |
| Store Operating Configuration | Timezone, Scheduled/Continuous mode, Business Date policy, and local operating settings | Business Vertical |
| Capability | A product function that may be available under a plan and applicable scope | A role, permission, or vertical label |
| Vertical Workflow | Business-specific behavior such as Retail merchandising, F&B preparation, or Service booking/fulfillment | Shared Core lifecycle or generic feature flag |

A vertical is a meaningful business workflow boundary, not merely a label. A new vertical should be introduced only when it has identifiable policies, lifecycle rules, data semantics, and verification needs that cannot safely be represented as configuration of an existing vertical.

## 4. Alternatives

### Option A — One Business Vertical per Tenant

- The Tenant selects one business vertical.
- All Stores under that Tenant use the same vertical.
- A Tenant that operates different kinds of business must create separate Tenants or accept one shared vertical model.

**Advantages:** simplest tenant-level routing and reporting assumptions; fewer combinations to test.

**Costs and risks:** does not naturally support a group operating a cafe and retail outlet under one organization; encourages artificial tenant fragmentation; complicates consolidated reporting and shared identity/membership.

**Assessment:** not recommended for a SaaS POS expected to support multi-outlet and mixed-business operators.

### Option B — Tenant may have multiple verticals; one primary vertical per Store

- A Tenant may own Stores with different primary verticals.
- Each Store has exactly one primary vertical for the initial release.
- Shared Core domains remain shared; vertical modules own their specific workflows and policies.
- Business Profile remains Tenant-scoped and independent from vertical selection.
- Changing a Store's primary vertical is a controlled, effective-dated operation; it must not reinterpret historical transactions.

**Advantages:** supports mixed business groups without splitting organizational identity; preserves a clear workflow selector per Store; keeps the initial Store runtime and reporting context bounded.

**Costs and risks:** requires vertical-aware Store context, capability checks, and cross-vertical reporting contracts; Store vertical changes need strict lifecycle and data compatibility rules.

**Assessment:** recommended. It balances real-world flexibility with an implementable initial boundary.

### Option C — Multiple concurrent verticals within one Store

- A Tenant may operate multiple verticals.
- A single Store may enable multiple vertical workflows concurrently (for example, cafe service and retail sales at the same location).
- Orders, catalog, pricing, inventory, reporting, and operational sessions must identify the applicable vertical/workflow context where semantics differ.

**Advantages:** supports hybrid locations without creating separate Store records; can reflect a single physical site with multiple commercial activities.

**Costs and risks:** significantly increases complexity in catalog identity, pricing, order routing, inventory consumption, reporting attribution, permissions, and lifecycle coordination; ambiguous events may require additional context and reconciliation.

**Assessment:** defer. Do not implement as a generic multi-vertical Store until a concrete business scenario proves the need and the owner approves the additional invariants.

## 5. Recommended conceptual model (Option B)

```text
Tenant
  ├── Business Profile (organization identity)
  └── Stores
       ├── Store A — primary vertical: F&B
       ├── Store B — primary vertical: Retail
       └── Store C — primary vertical: Service

Shared POS Core
  ├── Identity / Tenant / Store context
  ├── Catalog contracts (shared invariants only)
  ├── Order / Payment / Pricing / Inventory contracts
  └── Audit / Reporting contracts

Vertical modules
  ├── Retail workflows and policies
  ├── F&B workflows and policies
  └── Service workflows and policies
```

Proposed invariants for owner review:

1. Business Profile is Tenant-scoped and does not determine a Store's operational vertical.
2. A Tenant may have zero or many Stores during its lifecycle, subject to OAD-001.
3. Each Store has one primary vertical in the initial release.
4. Different Stores under one Tenant may use different verticals.
5. Store operating mode (Scheduled/Continuous), timezone, and Business Date policy remain Store-level configuration, not vertical identity.
6. Shared Core owns only stable cross-vertical invariants; vertical modules own vertical-specific workflow state and policy.
7. A vertical cannot create an independent identity, tenant, payment, or POS inventory authority.
8. A Store's vertical selection is not a grant of plan entitlement or user permission.
9. Vertical changes must be explicit, authorized, audited, effective-dated, and non-retroactive.
10. Historical transactions retain their original vertical/workflow attribution; changing current Store configuration must not rewrite past facts.
11. A vertical unavailable to the Tenant under the eventual entitlement policy cannot be activated merely by changing a Store field.
12. Unsupported or unknown vertical context must fail closed for vertical-specific operations.

These are proposed invariants, not implemented constraints or accepted product policy.

## 6. Domain and architecture implications

If Option B is approved:

- **Business Profile:** model the Tenant's identity separately from operational vertical selection. Avoid a single `business_type` field on Business Profile that is treated as the authoritative workflow router.
- **Store context:** vertical selection belongs to the Store's effective operational configuration or a dedicated Store-to-vertical assignment model, subject to schema design.
- **Vertical modules:** Retail, F&B, and Service own their specific workflow rules. Shared Core must not become a universal workflow state machine.
- **Catalog:** shared item/service identity may be reused only where semantics are genuinely common. Menu/recipe, retail merchandising, and service offering behavior remain vertical-owned where their invariants differ.
- **Orders and payments:** shared contracts may coordinate common facts, but vertical-specific order and fulfillment semantics must remain explicit. A vertical label alone must not change payment truth or financial event history.
- **Inventory:** POS continues to own outlet inventory. Vertical policy determines when and why a POS inventory movement occurs; no direct WMS inventory mutation is implied.
- **Reporting:** cross-Store reports must preserve Store and vertical attribution. Aggregation must not assume similarly named metrics have identical meaning across verticals.
- **Audit:** activation, deactivation, and vertical-change operations require actor, reason, effective time, and correlation evidence.

The existing package blueprint's Core / Business / POS SaaS Platform separation is compatible with this recommendation, but this brief does not authorize implementation or package changes.

## 7. Vertical activation, change, and lifecycle safeguards

The later design should evaluate these safeguards:

- A Store cannot activate a vertical unless the Tenant is eligible under the eventual capability/entitlement policy (OAD-003).
- A vertical change is a privileged configuration operation, not an ordinary profile edit.
- A vertical change must define a cutover instant and preserve historical attribution.
- Open Orders, active Register Sessions, Employee Shifts, Cash Sessions, pending fulfillment, and unsettled business events must be evaluated before a change. The operation must not silently close or rewrite them.
- If incompatible active work exists, the change should be rejected or deferred until an approved safe transition is reached.
- Deactivation must not delete historical vertical-owned records or make them unreadable.
- Unknown vertical identifiers and stale vertical configuration must fail closed.
- Vertical selection must be validated server-side; a client-supplied vertical ID is not proof of eligibility or access.

These are design requirements for later review, not a finalized change workflow.

## 8. Security and verification scenarios required

If Option B is approved, verification should include:

- Tenant A's Store can never be loaded under Tenant B's context, even when the same vertical is enabled.
- A user assigned to Store A cannot access Store B merely because both Stores use the same vertical.
- A Store configured for Retail cannot invoke F&B-only workflows without an explicitly supported configuration and authorization path.
- Changing a Store's vertical does not rewrite prior orders, payments, inventory movements, or reports.
- A vertical activation attempt without the required capability is rejected.
- A vertical change with incompatible open operational work is rejected or safely deferred.
- Unknown, disabled, stale, or malformed vertical context fails closed.
- Cross-Store reports preserve source Store and vertical attribution and do not combine semantically incompatible metrics.
- Service-layer calls enforce vertical eligibility and tenant/store scope without relying on HTTP controller checks.
- Concurrent vertical-change requests have deterministic, auditable outcomes.

## 9. Dependencies and out of scope

This brief does not decide:

- Tenant-to-Store cardinality and membership/assignment semantics (OAD-001).
- Plan, subscription, capability, or entitlement scope and inheritance (OAD-003).
- Role assignment scope or permission grants (OAD-004).
- Final catalog/product model (OAD-014).
- Tax jurisdiction, legal entity structure, accounting consolidation, or multi-company statutory reporting.
- Whether a single physical Store may run multiple concurrent verticals after the initial release; Option C is explicitly deferred pending evidence.
- Which verticals are committed to the first commercial release; that is a product roadmap decision.
- POS/WMS integration. POS and WMS remain independent products with separate tenants, databases, authorization, and inventory ownership.

## 10. Proposed owner decision record

OAD-002 should not be closed until the owner records:

- Selected alternative and any deviations.
- Whether Business Profile is accepted as Tenant-scoped organizational identity independent of vertical.
- Whether one primary vertical per Store is accepted for the initial release.
- Which verticals are in the initial release versus future candidates.
- Whether and how a Store's vertical may change after operational history exists.
- Required safeguards for open work, historical attribution, reporting, and entitlement validation.
- Rationale, affected modules, migration implications, and security consequences.
- Decision date, owner, and linked ADR.

**Current state:** OAD-002 remains OPEN. Option B is recommended for review only. No schema, API, entitlement, catalog, or runtime behavior has been implemented or approved from this brief.

## 11. Official engineering and SaaS security alignment

The decision should be evaluated using the repository's approved engineering baseline:

- Tenant isolation is independent from vertical selection. A valid vertical context never substitutes for tenant membership, Store assignment, or resource authorization.
- Authorization must validate the actor, action, resource, Tenant, Store, and current vertical eligibility at the application-service boundary.
- Capability/entitlement checks must remain distinct from RBAC permissions. OAD-003 owns the former; OAD-004 and authorization design own the latter.
- API contracts should expose stable vertical identifiers and explicit errors for unsupported or unavailable workflows, without leaking cross-tenant configuration.
- Database constraints and migrations must enforce the approved ownership model after the owner decision; this brief is not schema authority.
- Verification evidence should cover tenant isolation, Store isolation, vertical workflow isolation, historical attribution, concurrency, and fail-closed behavior.

Relevant repository standards and references:
- `docs/rebuild/14_OFFICIAL_DOCUMENTATION_ALIGNMENT_AND_ENGINEERING_STANDARD.md`
- `docs/rebuild/15_OFFICIAL_ENGINEERING_STANDARDS_ALIGNMENT.md`
- `docs/rebuild/09_VERIFICATION_ARCHITECTURE_AND_TEST_MATRIX.md`
- OWASP Multi-Tenant Security Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Multi_Tenant_Security_Cheat_Sheet.html
- OWASP Authorization Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html

## Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-02 | Initial OAD-002 decision brief; separates Business Profile from Store vertical, compares tenant/store/multi-vertical alternatives, and recommends one primary vertical per Store while keeping the decision OPEN | PROPOSED — owner review required |
