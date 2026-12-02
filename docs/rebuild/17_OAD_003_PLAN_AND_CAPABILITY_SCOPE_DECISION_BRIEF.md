# OAD-003 Decision Brief — Plan and Capability Scope

**Document ID:** ZP-REBUILD-019  
**Version:** 1.0  
**Status:** PROPOSED DECISION BRIEF — NOT AN OWNER DECISION  
**Decision:** OAD-003 — Plan and Capability Scope  
**Related decisions:** OAD-001 Tenant and Store Relationship; OAD-002 Business Type and Vertical Scope; OAD-020 Subscription Billing Scope

## 1. Executive summary

OAD-003 determines where product entitlements are owned and evaluated: at Tenant scope, Store scope, or both; and whether a Store may override the Tenant's entitlement defaults. This decision affects subscription assignment, effective capability resolution, vertical activation, multi-Store packaging, limits/quotas, persistence, API behavior, and authorization enforcement.

**Recommended option for owner review: Option C — Tenant-owned subscription with layered Tenant and Store entitlement scopes.**

Under this recommendation:

1. The commercial subscription is anchored to the Tenant as the customer/account boundary. OAD-020 separately determines how much billing functionality is included in the initial release.
2. Tenant-level entitlements establish the default product availability and the maximum entitlement envelope available to the Tenant's Stores.
3. Stores inherit applicable Tenant entitlements by default.
4. Explicit Store-level grants or restrictions are permitted only for capabilities whose product/plan rules declare Store-level applicability. A Store cannot exceed the Tenant's contracted entitlement ceiling or bypass capability dependencies, vertical compatibility, platform restrictions, or security controls.
5. Capability-specific limits must declare their aggregation scope (Tenant-wide pool, per Store, or another explicitly approved scope); the system must not assume every limit inherits the same way.
6. Capability availability remains separate from user authorization: an enabled capability never grants a user permission.

This is a recommendation only. OAD-003 remains OPEN. No subscription, entitlement, schema, API, billing, or runtime behavior is approved by this brief.

## 2. Decision questions for the owner

The owner decision should explicitly answer:

1. Is the subscription/customer contract owned by the Tenant, by each Store independently, or by a Tenant with Store-level entitlement components?
2. Which capabilities are Tenant-wide and inherited by all eligible Stores?
3. Which capabilities may be purchased, enabled, restricted, or limited per Store?
4. Can a Store override a Tenant default? If yes, is the override limited to opting out/restricting an inherited capability, or can it also activate an additional Store-scoped entitlement?
5. What is the Tenant's entitlement ceiling, and which purchased add-ons or plan allowances may increase it?
6. Are quotas measured across the Tenant, independently per Store, or both? How are pooled quotas allocated and reconciled?
7. What happens to Store entitlements when a Store is created, suspended, transferred (if supported), reactivated, or closed?
8. How do vertical eligibility (OAD-002), plan entitlement, capability dependencies, and platform-wide restrictions combine?
9. Which entitlement changes take effect immediately, at a defined effective time, or at the next subscription period?
10. What should happen to existing data and active workflows when an entitlement is reduced or removed?

The decision must not silently settle payment collection, invoices, grace periods, dunning, or billing-provider integration (OAD-020), Tenant/Store cardinality (OAD-001), or role/permission assignment (OAD-004).

## 3. Terminology and boundaries

| Term | Meaning | Must not be confused with |
|---|---|---|
| Plan / Package | Commercial product bundle and its entitlement rules | A user role or a technical feature flag |
| Subscription | Tenant's commercial agreement/assignment to a plan and its lifecycle | The effective capability result at a specific Store |
| Entitlement | A contractual right/allowance for a capability or limit | User authorization |
| Capability | A product function that may be available when entitlement and other conditions permit | A permission, role, or vertical identifier |
| Tenant entitlement | Product availability/allowance granted at the Tenant boundary | A Store-specific user assignment |
| Store entitlement | A scoped grant, restriction, or allocation for a particular Store where explicitly supported | An independent subscription by default |
| Capability limit / quota | A measurable allowance with a declared aggregation scope | A boolean enabled flag |
| Effective capability | The result of resolving all applicable entitlement, scope, compatibility, lifecycle, and platform constraints | A frontend visibility setting |

The model must distinguish **commercial ownership** from **operational application scope**. A Tenant-owned subscription can provide Store-level entitlement outcomes without creating separate subscriptions for every Store.

## 4. Alternatives

### Option A — Tenant-level entitlements only

- The Tenant receives a plan and entitlement set.
- All eligible Stores inherit the same capability set.
- Store-specific activation, restriction, and add-on behavior are not supported in the initial model, apart from operational configuration unrelated to entitlement.

**Advantages:** simplest subscription and entitlement model; consistent capability availability across Stores; straightforward Tenant-level administration.

**Costs and risks:** cannot naturally support a customer that wants advanced capabilities only in selected Stores; per-Store packaging and rollout controls become difficult; Tenant-wide quota and per-Store quota semantics may be conflated.

**Assessment:** viable for a deliberately uniform product, but too restrictive for a multi-Store SaaS product expected to support differentiated Store operations.

### Option B — Store-level entitlements only

- Each Store receives its own plan or entitlement set.
- The Tenant has no shared entitlement baseline, or each Store is treated as a separate commercial unit for product availability.

**Advantages:** clear Store-level product differentiation; each Store can have independent capability packages and limits.

**Costs and risks:** fragments the customer contract and administration; duplicates plan state across Stores; makes Tenant-wide capabilities, pooled quotas, consolidated administration, and mixed vertical eligibility harder; Store creation and closure can create subscription lifecycle edge cases.

**Assessment:** not recommended as the default. It may be useful for a future product that intentionally sells each Store as a separate customer account, but that is a different commercial model.

### Option C — Tenant-owned subscription with layered Tenant and Store entitlements

- The subscription is anchored to the Tenant.
- Tenant-level entitlements establish inherited defaults and a maximum contracted entitlement envelope.
- Stores inherit eligible Tenant entitlements by default.
- Store-level add-ons, grants, opt-outs, or restrictions are supported only when the relevant capability and plan rules explicitly permit them.
- A Store-level grant cannot exceed the Tenant's contracted entitlement ceiling.
- Each capability and limit declares its scope and resolution semantics.

**Advantages:** preserves one customer/account relationship while allowing controlled Store differentiation; supports Tenant-wide features, Store add-ons, and pooled/per-Store limits; scales to mixed verticals without treating every Store as a separate customer.

**Costs and risks:** requires explicit precedence and lifecycle rules; effective capability resolution is more complex; auditability, concurrency, caching, and tests must cover inherited and Store-specific changes.

**Assessment:** recommended. It provides flexibility without abandoning Tenant-level commercial ownership or allowing arbitrary Store overrides.

## 5. Recommended conceptual model (Option C)

```text
Platform Product Catalog
  ├── Plans / Packages
  ├── Capability Definitions
  ├── Dependencies / Compatibility Rules
  └── Limit Definitions and Scope Semantics

Tenant
  ├── Subscription (commercial account anchor)
  ├── Tenant Entitlements (base grants / contracted ceiling)
  └── Stores
       ├── Store A
       │    ├── inherited Tenant entitlements
       │    └── permitted Store-specific grants / restrictions
       └── Store B
            ├── inherited Tenant entitlements
            └── permitted Store-specific grants / restrictions

Effective Capability Evaluation
  = platform availability and restrictions
  + subscription / Tenant entitlement state
  + capability scope and compatibility
  + permitted Store-specific entitlement state
  + Store / Tenant lifecycle state

User may perform an operation only when:
  effective capability is available
  AND actor is authenticated and in valid Tenant / Store scope
  AND required permission is granted
  AND business policy allows the action
```

Proposed invariants for owner review:

1. The Tenant is the default commercial subscription owner; Store-level entitlement does not automatically mean a separate subscription.
2. Tenant-level entitlement is the inherited baseline for eligible Stores.
3. A Store receives no capability merely because its UI displays it or because a client submits a capability identifier.
4. Store-level grants are allowed only where the capability catalog and plan explicitly support Store scope.
5. A Store-level grant cannot exceed the Tenant's contracted entitlement ceiling or platform restrictions.
6. A Store may opt out of an inherited optional capability only where the capability's rules allow it; mandatory or dependency capabilities cannot be disabled if doing so would violate invariants.
7. Each capability declares its applicable scope, vertical compatibility, dependencies, and any limits.
8. Each limit declares whether it is Tenant-wide, pooled across Stores, per Store, or another explicitly defined scope.
9. Tenant-wide pooled quotas must be enforced atomically across concurrent Store activity; per-Store limits must not be accidentally treated as Tenant-wide limits.
10. Entitlement state is distinct from role, permission, business policy, and Store configuration.
11. Entitlement changes are effective-dated, auditable, and deterministic under concurrency.
12. Unknown, expired, suspended, contradictory, or unavailable entitlement state fails closed for protected capability use.
13. Removing an entitlement must not silently delete historical business data.
14. Tenant suspension or closure and Store suspension or closure must have explicit entitlement consequences; lifecycle state must not be inferred from plan labels.
15. A capability is not enabled by a vertical selection alone. Vertical compatibility and entitlement must both pass.
16. POS inventory remains owned by POS; entitlement scope does not establish any WMS inventory authority or direct POS-to-WMS mutation.

These are proposed invariants, not accepted product policy or implemented constraints.

## 6. Effective capability resolution — proposed rules

The following is a conceptual resolution order for owner review, not an approved algorithm:

1. **Platform guardrails:** global availability, security restrictions, emergency disablement, and platform lifecycle controls can prevent use regardless of subscription.
2. **Tenant/account state:** the Tenant must be eligible and the commercial entitlement source must be valid for the effective time.
3. **Tenant entitlement baseline:** evaluate the Tenant's plan grants, add-ons, and contracted limits.
4. **Capability applicability:** verify that the capability supports the selected Store vertical, product edition, dependencies, and scope.
5. **Store-specific entitlement:** apply only explicit Store grants, opt-outs, restrictions, or allocations permitted by the capability and plan. A Store grant cannot manufacture entitlement outside the Tenant ceiling.
6. **Store lifecycle:** suspended or closed Stores cannot use operational capabilities except for explicitly approved recovery, export, or read-only flows.
7. **Fail closed:** if authoritative entitlement data is unavailable, contradictory, expired, or cannot be evaluated safely, deny protected capability use and emit operational evidence.

A later implementation must define whether evaluation is synchronous from authoritative persistence, safely cached with bounded staleness, or materialized. Cache invalidation, subscription changes, and concurrent entitlement updates require explicit correctness guarantees.

## 7. Capability scope and quota semantics

A single global inheritance rule is insufficient for all capability types. The product catalog should eventually declare scope metadata for each capability, for example:

| Scope class | Conceptual meaning | Illustrative example |
|---|---|---|
| Tenant-wide | Available to all eligible Stores in the Tenant | Consolidated multi-Store reporting |
| Per Store | Independently enabled or limited for each Store | Store-specific advanced terminal workflow |
| Tenant pool | One allowance consumed across all Stores | A shared maximum number of active registers or locations |
| Per Store with Tenant ceiling | Each Store has a local limit, but the sum is bounded by the Tenant contract | Store-specific station allocation under a Tenant-wide maximum |

Examples are illustrative only; they do not approve a commercial package or initial capability list.

For each capability/limit, the later design should specify:

- Stable capability identifier and lifecycle state.
- Applicable verticals and product editions.
- Required and incompatible capabilities.
- Allowed entitlement scopes and whether Store-level add-ons are sellable.
- Limit unit, aggregation scope, reset period, and concurrency enforcement.
- Whether the capability is optional, mandatory as a dependency, or platform-controlled.
- Behavior on expiry, suspension, downgrade, and reactivation.
- Whether existing records remain readable/exportable after entitlement removal.
- Audit event and actor requirements for manual changes.

Do not encode entitlement as arbitrary, unvalidated key/value configuration. A capability flag alone is insufficient for count-based limits, pooled quotas, or dependency graphs.

## 8. Lifecycle, downgrade, and operational safeguards

The eventual design should evaluate:

- New Store provisioning: inherit eligible Tenant entitlements; do not silently duplicate or multiply Tenant-wide quota.
- Store-specific add-on: verify the plan permits the add-on, the Tenant has allowance, and the Store is eligible.
- Tenant plan upgrade: apply grants and limits according to explicit effective-time and allocation rules.
- Tenant plan downgrade: prevent new usage beyond the future entitlement; define treatment of existing usage above the new limit before cutover.
- Store suspension: stop operational capability use while preserving explicitly approved read/export/recovery access.
- Store closure: preserve historical facts and define whether Store-scoped add-ons terminate, are transferable, or remain reserved.
- Tenant suspension: define Store-wide consequences and any limited access needed for billing, data export, support, or recovery.
- Entitlement revocation: do not silently cancel orders, close shifts, reverse payments, or delete data.
- In-flight operations: define whether an operation started before the effective time may complete, must be rejected, or requires a safe recovery path.
- Manual support/platform override: require an authorized platform role, explicit scope, reason, duration, approval where required, and immutable audit evidence. A support grant is not a customer entitlement.
- Effective dating and time: use authoritative server-side instants and deterministic rules; do not trust client clocks or retroactively rewrite historical entitlement decisions.

These are design questions and safeguards for later approval, not an approved billing or suspension policy.

## 9. Security and verification scenarios required

If Option C is approved, verification should include:

- Tenant A cannot read or use Tenant B's entitlement or subscription state.
- A Store cannot access another Store's Store-scoped grant, limit, or usage.
- A Store-level grant outside the Tenant's contracted ceiling is rejected.
- A capability unavailable for the Store's vertical cannot be activated by an entitlement record alone.
- An enabled capability does not grant a user permission; permission denial remains effective.
- A user without valid Tenant/Store scope cannot use an enabled capability.
- Expired, suspended, unknown, contradictory, or unavailable entitlement state fails closed.
- Concurrent Store operations cannot exceed Tenant-wide pooled quotas.
- Per-Store quotas remain isolated and are not incorrectly shared.
- Downgrade and revocation preserve historical data and do not silently mutate financial or operational records.
- Cache staleness and entitlement-change propagation stay within an explicitly approved bound.
- Manual platform/support overrides are scoped, time-limited, reasoned, authorized, and audited.
- Service-layer operations enforce entitlement and authorization; controller or frontend checks alone are insufficient.
- Effective capability results are deterministic for the same authoritative state and effective time.

## 10. Dependencies and out of scope

This brief does not decide:

- Tenant/Store cardinality, membership, or ownership (OAD-001).
- Whether one Tenant may operate different verticals across Stores (OAD-002).
- Role assignment scope or permission grants (OAD-004).
- Subscription billing scope, invoicing, payment collection, grace periods, dunning, or gateway integration (OAD-020).
- Initial vertical roadmap or commercial package pricing.
- Final capability catalog, exact feature list, quota values, prices, or add-on SKUs.
- Data retention, legal/accounting obligations, or jurisdiction-specific subscription rules.
- A technical persistence schema, API contract, caching strategy, migration, or runtime implementation.
- POS/WMS integration. POS and WMS remain independent products with separate tenants, databases, authorization, and inventory ownership.

## 11. Proposed owner decision record

OAD-003 should not be closed until the owner records:

- Selected alternative and deviations.
- Whether Tenant is the subscription/customer account anchor.
- Which capabilities are Tenant-wide, Store-scoped, or pooled.
- Whether Store opt-out and Store add-ons are supported, and the exact ceiling/eligibility rules.
- How limits are aggregated, allocated, reset, and enforced under concurrency.
- How vertical compatibility and capability dependencies are evaluated.
- Effective-time, downgrade, suspension, closure, and in-flight operation behavior.
- Whether initial delivery includes entitlement configuration only or broader billing lifecycle (cross-reference OAD-020).
- Audit, security, privacy, and verification requirements.
- Rationale, affected domains, migration implications, owner, decision date, and linked ADR.

**Current state:** OAD-003 remains OPEN. Option C is recommended for review only. No subscription, entitlement, schema, API, billing, or runtime behavior has been implemented or approved from this brief.

## 12. Official engineering and SaaS security alignment

The decision should be evaluated against the repository's engineering baseline:

- Tenant isolation is mandatory for subscription, entitlement, usage, and quota data. Tenant identity must come from trusted authenticated context, not an untrusted request field.
- Capability evaluation and authorization are separate mandatory checks at the application-service boundary.
- Store-scoped entitlements require both Tenant and Store scope validation.
- Count-based and pooled quotas require transactional/concurrency-safe enforcement; a read-then-write check without atomic protection is insufficient.
- Platform support access and temporary overrides must use separate, least-privilege, time-bounded governance rather than silently modifying customer plan state.
- API responses should reveal only the effective capability state necessary for the caller; they must not disclose other Stores' usage or commercial details.
- Database constraints, migrations, caching, and event propagation must implement the owner-approved semantics after OAD closure; this brief is not schema authority.
- Verification evidence should cover tenant isolation, Store isolation, entitlement ceilings, vertical compatibility, quota concurrency, lifecycle transitions, downgrade safety, and fail-closed behavior.

Relevant repository standards and references:
- `docs/architecture/00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md`
- `docs/architecture/03_DOMAIN_CATALOG_AND_BOUNDARIES.md`
- `docs/rebuild/14_OFFICIAL_DOCUMENTATION_ALIGNMENT_AND_ENGINEERING_STANDARD.md`
- `docs/rebuild/15_OFFICIAL_ENGINEERING_STANDARDS_ALIGNMENT.md`
- OWASP Multi-Tenant Security Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Multi_Tenant_Security_Cheat_Sheet.html
- OWASP Authorization Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html

## Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-02 | Initial OAD-003 decision brief; compares Tenant-only, Store-only, and layered Tenant/Store entitlement models; recommends Tenant-owned subscription with controlled Store scope while keeping OAD-003 OPEN | PROPOSED — owner review required |
