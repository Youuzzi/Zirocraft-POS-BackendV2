# OAD-004 Role Assignment Scope — Decision Brief

**Document ID:** ZP-REBUILD-013  
**Version:** 1.0  
**Status:** DECISION BRIEF — OWNER REVIEW REQUIRED; NO IMPLEMENTATION APPROVAL  
**Related:** OAD-001, OAD-003, OAD-024, ZP-REBUILD-002, ZP-REBUILD-003, ZP-REBUILD-011, ZP-ARCH-006

## 1. Decision required

Determine the scopes at which a POS role may be assigned to an identity and how those assignments contribute to effective authorization.

**OAD-004 remains OPEN.** This brief presents alternatives and a recommendation for owner review. It does not define a final role catalogue, permission set, database schema, JWT claim contract, or runtime authorization behavior.

## 2. Why this decision matters

Role assignment scope determines:
- whether a user can administer a tenant without operating its stores;
- whether operational access is limited to one or more explicitly assigned stores;
- whether a role can be reused across stores without granting unintended access;
- how conflicting, revoked, expired, or overlapping grants are evaluated;
- how terminal/device context affects authorization without turning devices into users;
- how cross-tenant and cross-store isolation is enforced.

A role name alone is never sufficient authorization evidence. Every protected operation must be evaluated against an authenticated actor, action, resource, and validated scope.

## 3. Terms that must remain distinct

| Concept | Meaning | Does not imply |
|---|---|---|
| Identity | Authenticated human or service principal | Tenant membership or operational access |
| Tenant membership | Relationship between identity and tenant | Any store assignment or business permission |
| Store assignment | Explicit association with a store scope | Permission to perform every action in that store |
| Role definition | Named, versioned grouping of permissions | An assignment to any identity |
| Role assignment | Grant of a role to an identity at a defined scope | Permission outside that scope |
| Permission | Action capability over a resource | Access to a particular tenant/store unless scope is also valid |
| Terminal/device context | Trusted execution/session context for a register or device | A human identity or independent role grant |

Tenant membership and store assignment cardinality depend on OAD-001. Role catalogue and exact permissions depend on OAD-024. Entitlement-derived restrictions may depend on OAD-003. These decisions must not be silently collapsed into OAD-004.

## 4. Scope alternatives

### Option A — Tenant-wide role assignments only

A role is assigned at tenant scope. All users with operational roles would then need a separate store-access mechanism.

**Advantages**
- Simple tenant administration model.
- Avoids duplicating the same role assignment for every store.

**Risks**
- Easy to accidentally interpret tenant membership or tenant role as access to every store.
- Requires a separate, consistently enforced store assignment/authorization layer.
- Does not directly express different responsibilities at different stores.

**Assessment:** Viable only if store access is always independently evaluated and tenant-wide roles cannot bypass it. Not sufficient as the sole grant model for multi-store operations.

### Option B — Store-scoped role assignments only

A role is assigned separately for each store.

**Advantages**
- Operational access is explicit and naturally bounded.
- Different responsibilities can be assigned at different stores.
- Straightforward to reason about for store-level actions.

**Risks**
- Tenant administration has no natural scope unless a separate tenant-scoped capability is introduced.
- Repeating governance roles across every store creates assignment drift.
- Store-specific grants can become cumbersome for identities managing many stores.

**Assessment:** Strong isolation for operational roles, but incomplete for tenant-level administration and governance.

### Option C — Explicit multi-scope role assignments

A role assignment declares exactly one supported scope, initially tenant or store. An identity may hold multiple independent assignments, including different roles at different scopes. The authorization evaluator must validate the requested resource scope and apply only assignments whose scope is valid for that resource and action.

**Advantages**
- Models tenant governance and store operations without conflating them.
- Supports different responsibilities at different stores.
- Allows explicit, auditable grants and revocation.
- Does not require broad implicit inheritance.

**Risks**
- Requires precise scope compatibility rules and conflict semantics.
- More demanding policy evaluation and adversarial testing.
- Requires a clear separation between role definitions, assignments, and store access.

**Assessment:** Best fit for a multi-tenant, multi-store POS, provided that scope compatibility is explicit and deny-by-default.

### Option D — Terminal/device-scoped role assignments

Roles are assigned directly to terminals or devices.

**Advantages**
- Could model tightly controlled device capabilities in specialized deployments.

**Risks**
- Confuses human authorization with device trust.
- Shared terminals can obscure the actual actor.
- Device compromise or reassignment can create privilege persistence.
- Makes revocation and audit attribution more complex.

**Assessment:** Do not use as the default role-assignment model. Terminal/device trust and session binding should be separate context controls. Any exceptional device principal must be explicitly designed and audited.

## 5. Recommended direction

**Recommend Option C: explicit multi-scope role assignments, initially supporting tenant and store scopes.**

Proposed guardrails:
1. Each assignment has one explicit scope type and one scope identifier; no ambiguous “all scopes” assignment.
2. Tenant-scoped permissions apply only to tenant-owned administrative resources. They do not automatically grant operational actions against stores.
3. Store-scoped permissions apply only to the explicitly assigned store and compatible resources.
4. Tenant membership is a prerequisite relationship, not a permission grant.
5. Store assignment is a scope relationship, not a blanket permission grant.
6. No implicit tenant-to-store or store-to-tenant permission inheritance.
7. A permission is allowed only when the actor, action, resource, tenant, store, assignment status, and applicable policy all validate.
8. Missing, stale, contradictory, or unavailable authorization data results in DENY.
9. Revocation, expiry, suspension, and membership termination must take effect according to a defined consistency policy; stale tokens must not preserve revoked privileges.
10. Platform operator roles are a separate Central Platform security domain and must never be treated as POS tenant roles.

This recommendation intentionally does not decide whether a tenant administrator may manage membership, store configuration, role assignments, or billing capabilities. Those are distinct permissions to be defined under the relevant governance and entitlement decisions.

## 6. Illustrative authorization outcomes

These examples are policy tests, not a final role catalogue.

| Situation | Expected result |
|---|---|
| Tenant-scoped administrator edits tenant profile in the same tenant | Allow only if the required tenant permission is granted |
| Tenant-scoped administrator creates a sale in a store | Deny unless a separate valid store-scoped permission exists |
| Store A cashier creates a sale in Store A | Allow only with the matching permission and active assignment |
| Store A cashier reads Store B orders | Deny |
| Identity is a tenant member but has no Store A assignment | Deny store operations |
| Identity has Store A assignment but no inventory adjustment permission | Deny inventory adjustment |
| Assignment is revoked but an old access token still contains the former role | Deny after authoritative revocation/consistency check |
| Terminal is trusted but no authenticated employee is present | Deny human-attributed operations |
| Authorization store or policy lookup fails | Deny; do not fall back to role-name checks |

## 7. Effective permission evaluation

The conceptual evaluation input is:

`(actor, action, resource, tenantScope, storeScope, context)`

The evaluator should:
1. Authenticate the principal and validate credential/session status.
2. Resolve active tenant membership where the resource belongs to a tenant.
3. Resolve explicit store assignment when the resource is store-scoped.
4. Load active role assignments applicable to the exact scope.
5. Resolve permissions from the role definition and applicable policy.
6. Apply explicit denies and separation-of-duty constraints where defined.
7. Return an auditable ALLOW or DENY decision.

A role assignment must not be treated as an authorization decision by itself. The evaluator must not infer a store from a client-supplied identifier without validating ownership and assignment.

## 8. Security and operational questions to settle

Owner and technical review should explicitly settle:
- Are tenant-scoped and store-scoped assignments both accepted in the first release?
- Can one identity hold multiple roles at the same scope?
- If multiple grants conflict, is explicit deny dominant, or are conflicting grants rejected at write time?
- Who may grant, change, suspend, and revoke assignments?
- Are role assignments time-bounded, and what clock/timezone governs expiry?
- What is the maximum acceptable revocation propagation delay?
- Can a role definition be changed after assignments exist, and how are changes versioned/audited?
- Are custom tenant roles in scope for the first release, or only system-defined roles?
- Are terminal/device identities required at all, or is device trust sufficient?
- Which operations require step-up authentication, approval, or separation of duties?

## 9. Required verification before implementation

At minimum, the design and eventual implementation must test:
- cross-tenant and cross-store resource identifier substitution;
- membership without store assignment;
- store assignment without the required permission;
- tenant role used against store-operational actions;
- multiple assignments at different scopes;
- duplicate and conflicting assignments;
- expired, suspended, and revoked assignments;
- stale JWT/session claims after revocation;
- authorization data unavailable or inconsistent;
- direct application-service invocation bypassing HTTP controller checks;
- resource ownership changing between authorization and mutation;
- terminal trust without an authenticated human actor;
- audit attribution for grant, change, revoke, and denied operation.

Authorization must be enforced at the application/service boundary, not only in HTTP route configuration.

## 10. Dependencies and decision boundaries

| Decision | Relationship to OAD-004 |
|---|---|
| OAD-001 Tenant/Store relationship | Must define membership cardinality and explicit store assignment semantics first or in coordination |
| OAD-003 Plan/capability scope | Entitlements may constrain feature availability but must not manufacture user permissions |
| OAD-024 POS role catalogue | Defines role names and permission contents; separate from assignment scope |
| OAD-023 WebSocket/STOMP | Must apply the same actor and scope authorization to subscriptions and messages |
| OAD-027 Audit contract | Must record assignment lifecycle and security-relevant authorization outcomes |

## 11. Decision record

- **Current status:** OPEN.
- **Recommendation:** Option C, explicit tenant/store multi-scope assignments; no implicit inheritance.
- **Owner decision:** Pending.
- **Implementation approval:** Not granted.
- **Schema/JWT/runtime changes:** Not authorized by this brief.

OAD-004 may be closed only after the product owner accepts a scope model and the related OAD dependencies are reconciled. Until then, identity, membership, assignment, role, and permission persistence and enforcement remain gated.


## 12. Official authorization guidance

OWASP recommends least privilege and deny-by-default authorization. Its API Security Top 10 also highlights broken object-level, property-level, and function-level authorization. These risks are directly relevant to POS role assignment because a valid role or permission must never bypass the scope and ownership checks on a target resource.

The final OAD-004 decision must therefore define:
- How an assignment's tenant/store scope is bound to the authenticated actor and active context.
- Whether and how a resource's actual tenant/store ownership is checked at the application-service boundary.
- How direct service invocation, stale or revoked assignments, and unavailable authorization data fail.
- How object-level, property-level, and function-level negative tests prove the boundary.

Official references:
- https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html
- https://owasp.org/www-project-api-security/
- https://owasp.org/www-project-application-security-verification-standard/

