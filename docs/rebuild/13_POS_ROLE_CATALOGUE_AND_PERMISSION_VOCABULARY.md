# POS Role Catalogue and Permission Vocabulary — Proposal

**Document ID:** ZP-REBUILD-015  
**Version:** 1.1  
**Status:** PROPOSED DESIGN — OWNER REVIEW REQUIRED; NO AUTHORIZATION IMPLEMENTATION  
**Applies to:** New ZiroPOS Modular Monolith  
**Related:** OAD-001, OAD-002, OAD-003, OAD-004, OAD-024, OAD-025, OAD-027, ZP-ARCH-011, ZP-REBUILD-003, ZP-REBUILD-004, ZP-REBUILD-013, ZP-REBUILD-014

## 1. Purpose and decision boundary

This proposal separates three concerns that must not be conflated:

1. **Role responsibility:** the job/accountability grouping assigned to a person.
2. **Permission vocabulary:** stable identifiers for backend actions on resources.
3. **Role assignment and scope:** who receives which role, where, and who may administer that assignment.

It provides a starting catalogue and permission naming convention for owner review. It does not approve final roles, role grants, a permission matrix, authorization behavior, persistence, endpoints, JWT claims, or implementation.

OAD-024 decides who may administer role assignments; it does not by itself settle the complete role catalogue or operational permission grants. OAD-001 and OAD-004 remain prerequisites for final membership and assignment-scope semantics. OAD-002 and OAD-003 affect which verticals and capabilities are available.

## 2. Evidence and design principles

The legacy `StoreRole` enum contains `ROLE_OWNER`, `ROLE_ADMIN`, `ROLE_SUPERVISOR`, `ROLE_KASIR`, `ROLE_WAITER`, and `ROLE_KITCHEN`. Legacy integration tests demonstrate selected behavior: Kitchen updates kitchen status but cannot open shifts or read ingredients; Waiter updates fulfillment status; Cashier can perform checkout and open shifts but cannot read all expenses; Supervisor can read ingredients and all expenses.

These are discovery evidence, not a target authorization contract. The tests do not establish complete responsibilities, least-privilege grants, tenant/store scope, or every endpoint's security. Legacy `PlatformRole` values are a separate internal taxonomy and are not POS tenant roles.

Target principles:

- Role is not permission. A role name never authorizes an action without a server-side permission decision.
- Permission is not capability. A permission cannot enable a product feature excluded by the tenant's effective entitlement.
- Assignment is not scope proof by itself. Tenant membership, store access, role assignment, and active operational context remain distinct.
- Role responsibility does not imply automatic posting authority.
- OWNER governance authority does not automatically include cashier, refund, cash reconciliation, or inventory posting permissions.
- ADMIN is not a god-mode role.
- Permissions are evaluated at application-service boundaries, fail closed, and are scoped to the target resource.
- UI visibility is never an authorization control.
- A vertical's operational role must not gain unrelated vertical authority merely because it shares a tenant.

## 3. Proposed role catalogue

The following six roles are retained as candidate role identities because they are present in the legacy role enum and/or evidenced by existing workflow tests. Their descriptions are proposed responsibility boundaries, not approved grants.

| Candidate role | Responsibility boundary | Candidate applicability | Explicit non-assumption |
|---|---|---|---|
| OWNER | Accountable tenant governance, ownership lifecycle, high-level business administration | Tenant governance; store operations only through separately granted permissions | Not automatically a cashier, refund approver, or financial poster |
| ADMIN | Delegated business administration and staff coordination within explicitly assigned scope | Tenant or store, subject to OAD-001/OAD-004 | Not permitted to grant/manage peer ADMIN or OWNER under the OAD-024 recommendation unless owner decides otherwise; not universal access |
| SUPERVISOR | Day-to-day operational oversight, exception handling, and approved supervisory actions | Store operations | No blanket role-management authority; approvals require OAD-025 policy |
| KASIR (Cashier) | Checkout and assigned register/cashier workflow | Retail and applicable counter-service flows | No automatic refund, cash reconciliation, expense, catalog, or staff-administration authority |
| WAITER | Customer-service and order fulfillment interaction | F&B/service modes that require table or floor service | No automatic payment adjustment, kitchen administration, or inventory posting authority |
| KITCHEN | Preparation workflow and kitchen-facing order status | F&B | No checkout, cash, customer payment, staff administration, or ingredient adjustment authority |

### 3.1 Role identity and localization

- Stable internal role identifiers should be language-neutral and machine-stable (for example, `OWNER`, `ADMIN`, `SUPERVISOR`, `CASHIER`, `WAITER`, `KITCHEN`).
- Display labels may be localized (for example, `KASIR` in Indonesian UI) without changing the authorization identifier.
- Do not encode store IDs, tenant IDs, verticals, or permission lists into role names.
- A role may be unavailable in a business type or workflow; capability and business policy decide feature availability separately.
- Do not create additional roles solely to mirror legacy enum names or controller groupings. Add a role only when it represents a stable responsibility boundary that cannot be expressed safely through scoped permissions and assignment.

## 4. Permission vocabulary convention

Use action/resource identifiers in lowercase dotted form:

`<resource>.<action>`

Examples are vocabulary candidates only. They are not approved permissions or grants.

| Resource family | Candidate permission identifiers |
|---|---|
| Identity and membership | `identity.invite`, `identity.read`, `membership.assign`, `membership.suspend` |
| Role governance | `role.assignment.grant`, `role.assignment.change`, `role.assignment.suspend`, `role.assignment.revoke`, `role.definition.update` |
| Store configuration | `store.profile.read`, `store.profile.update`, `store.policy.update` |
| Catalog | `catalog.item.read`, `catalog.item.create`, `catalog.item.update`, `catalog.item.archive` |
| Pricing and discounts | `pricing.quote`, `discount.apply`, `discount.override` |
| Order | `order.create`, `order.read`, `order.amend`, `order.cancel`, `order.void` |
| Payment and refund | `payment.collect`, `payment.read`, `refund.request`, `refund.approve`, `refund.execute` |
| Register and shift | `register.session.open`, `register.session.close`, `shift.open`, `shift.read`, `shift.close` |
| Cash | `cash.movement.record`, `cash.reconcile`, `cash.handover` |
| Inventory | `inventory.balance.read`, `inventory.movement.record`, `inventory.adjust`, `inventory.count` |
| F&B fulfillment | `kitchen.ticket.read`, `kitchen.ticket.prepare`, `kitchen.ticket.complete`, `fulfillment.status.update` |
| Reporting and export | `report.read`, `report.export` |
| Audit | `audit.event.read`, `audit.export` |

### 4.1 Naming rules

1. Use one resource and one business action per permission.
2. Prefer business intent (`refund.approve`) over HTTP verbs or controller names.
3. Avoid broad permissions such as `admin.all`, `store.manage`, `order.write`, or `system.full_access`.
4. Distinguish request, approval, and execution where separation of duties or external side effects matter.
5. Distinguish read, export, and mutation. Export may expose a larger data surface than ordinary read.
6. Do not use a permission as a substitute for state-transition validation, capability checks, or business policy.
7. Avoid embedding tenant/store scope in the permission identifier; scope is evaluated separately.
8. Permission identifiers should be stable API-independent contracts. Renaming or splitting one requires migration and compatibility review.
9. Unknown, missing, malformed, or unavailable permission data denies the protected action.
10. A permission should have one authoritative owner module and documented resource semantics.

## 5. Permission decision composition

The proposed authorization decision is conjunctive:

```text
Authenticated principal
AND active account / membership
AND valid tenant and store context
AND effective role assignment at that scope
AND permission granted
AND capability enabled
AND business policy and resource state allow
AND required approval / separation-of-duties satisfied
→ execute
```

The exact evaluation model, assignment cardinality, scope inheritance, role-to-permission mapping, and capability composition remain subject to OAD decisions and detailed design.

Permission evaluation must happen in application services, not only in HTTP request matchers. A caller invoking an application service directly must receive the same authorization outcome as an HTTP caller.

## 6. Role-to-permission matrix: intentionally not finalized

No role-to-permission grants are approved by this proposal. The following boundaries are safe design constraints for future matrix work:

- OWNER governance permissions and operational permissions must be separately assignable.
- ADMIN may receive bounded staff/configuration administration only within an approved scope; the OAD-024 recommendation prohibits ADMIN from managing OWNER or ADMIN assignments.
- SUPERVISOR exception/approval powers must be explicitly defined and tied to OAD-025 where PIN or step-up approval is involved.
- CASHIER permissions should be limited to assigned checkout/register workflows; refunds, voids, discounts above policy, and cash reconciliation require separate decisions.
- WAITER permissions should be limited to the permitted order and fulfillment interactions for the assigned service context.
- KITCHEN permissions should be limited to kitchen ticket/preparation operations and only the fields needed for that workflow.
- Cross-store reporting, bulk export, inventory adjustment, refund execution, and role governance are high-impact permissions and must not be inferred from a broad job title.

A future matrix must identify each permission's owning module, resource scope, risk tier, approval requirement, audit requirement, capability dependency, and negative tests.

## 7. Vertical and capability boundaries

Retail, F&B, and Service workflows may reuse stable shared permissions only where the underlying action and invariant are genuinely the same.

- Kitchen permissions are F&B-specific; they must not become a generic order-write permission.
- Waiter permissions apply only where an approved service mode requires them.
- Cashier is an operational responsibility, not a synonym for payment administrator or refund approver.
- Inventory permissions concern POS outlet inventory. They must never authorize direct mutation of a separate warehouse system.
- A tenant's enabled business type/capability controls whether a vertical workflow exists; role assignment does not enable that capability.

OAD-002 and OAD-003 remain open; this proposal does not select tenant/store vertical scope or entitlement inheritance.

## 8. Governance, scope, and lifecycle constraints

- Apply OAD-024's owner-reviewed delegation decision only after explicit acceptance; this proposal does not close or reinterpret that OAD.
- Apply OAD-004's explicit scope decision only after acceptance; do not assume tenant/store inheritance.
- Grant, change, suspend, and revoke are separate auditable operations.
- No self-escalation, equal/higher-authority grant, scope expansion, or indirect privilege escalation through identity deletion.
- Role assignment changes must preserve history and invalidate/re-evaluate stale authorization context.
- A role assignment must not be used as a shortcut to add tenant membership or store access.
- Platform operator identities and roles remain outside the POS tenant role catalogue. Platform support access, if ever introduced, requires a separately approved, time-bound support grant and must not masquerade as OWNER or ADMIN.

## 9. Required design and verification before implementation

Before approving the catalogue or permission matrix:

1. Reconcile each candidate role against real target workflows and user journeys for each approved vertical.
2. Define role eligibility, assignment scope, cardinality, lifecycle, and ownership transfer.
3. Define every permission's owner, resource, action semantics, risk tier, capability dependency, and audit contract.
4. Review separation of duties for refunds, voids, cash reconciliation, inventory adjustment, role governance, and sensitive exports.
5. Test positive and negative authorization at HTTP and application-service boundaries.
6. Test cross-tenant, cross-store, wrong-resource, stale-token, revoked-assignment, disabled-account, and unavailable-policy cases.
7. Test concurrent role changes, last-owner protection, no self-escalation, and scope-ceiling enforcement.
8. Verify no permission path leaks sensitive fields or broadens query scope.
9. Keep role/permission mapping versioned and auditable; changes must not silently rewrite historical decisions.

## 10. Open decisions and status

| Decision | Status | Effect on this proposal |
|---|---|---|
| OAD-001 Tenant/store relationship | OPEN | Membership and tenant cardinality remain unsettled |
| OAD-002 Business type scope | OPEN | Vertical applicability remains unsettled |
| OAD-003 Plan/capability scope | OPEN | Entitlement evaluation remains unsettled |
| OAD-004 Role assignment scope | OPEN | Assignment scope/inheritance remains unsettled |
| OAD-024 Role governance | OPEN | Who may administer assignments remains unsettled |
| OAD-025 Supervisor PIN lifecycle | OPEN | Step-up/approval semantics remain unsettled |
| OAD-027 Audit contract | PARTIALLY RESOLVED | Technical evidence and failure contract remain unsettled |

**Owner decision:** Pending.  
**Implementation approval:** Not granted.  
**Persistence, API, JWT, role grants, and runtime authorization changes:** Not authorized.

This proposal is a discovery/design artifact. It may be revised after owner review and must not be treated as an executable security policy.


## 11. Official authorization guidance and project fit

The proposed vocabulary is informed by OWASP's least-privilege and deny-by-default guidance, ASVS security verification requirements, and API risks involving object-, property-, and function-level authorization.

The project-specific interpretation is:
- A role is a responsibility grouping; it is not proof of permission, tenant membership, store assignment, capability, or resource ownership.
- Every permission must name the action and resource clearly, then be evaluated against the actor, tenant/store scope, target resource, capability, business state, and any required approval.
- Broad permissions such as `admin.all` or `order.write` obscure risk and make least-privilege review difficult.
- High-impact actions require explicit separation-of-duties decisions and adversarial tests.
- Permission checks must be enforced at application-service boundaries, not only in controllers or UI.
- OWASP material is security guidance and a verification input; it does not decide POS role names, job responsibilities, or business policy.

Official references:
- https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html
- https://owasp.org/www-project-application-security-verification-standard/
- https://owasp.org/www-project-api-security/

