# OAD-024 Administrative Role Assignment and Least Privilege — Decision Brief

**Document ID:** ZP-REBUILD-014  
**Version:** 1.0  
**Status:** DECISION BRIEF — OWNER REVIEW REQUIRED; NO IMPLEMENTATION APPROVAL  
**Related:** OAD-001, OAD-004, OAD-024, ZP-ARCH-003, ZP-ARCH-011, ZP-REBUILD-002, ZP-REBUILD-013

## 1. Decision required

Decide which POS tenant/store roles may create, modify, suspend, or revoke assignments of other roles, with particular focus on the elevated OWNER and ADMIN roles.

OAD-024 remains OPEN. This brief clarifies the existing alternatives and recommends a least-privilege delegation model. It does not approve a complete POS role catalogue, permission matrix, persistence schema, or runtime implementation.

## 2. Verified legacy behavior and risk

The legacy audit records these verified facts:
- /admin/** is accessible to ADMIN and OWNER.
- An ADMIN can create and delete other ADMIN users.
- Only OWNER is protected from deletion.

This creates a privilege-governance concern: an administrator can create another administrator with comparable authority, and can remove peer administrators. The current behavior must not be assumed to be the target policy. Legacy role names and endpoint matchers are evidence for discovery, not an authorization contract for the rebuild.

The existing OAD-024 records two alternatives:
- **Option A:** ADMIN may assign roles up to SUPERVISOR; only OWNER may assign ADMIN.
- **Option B:** ADMIN cannot create or delete ADMIN.

The registered recommendation is Option A, but it has not been accepted by the owner.

## 3. Distinguish the operations

Role governance must not be implemented as one broad user-management permission. At minimum, distinguish:

| Operation | Meaning |
|---|---|
| Invite/create identity | Establish a user identity or invitation; does not automatically grant privileged roles |
| Add tenant membership | Associate an identity with a tenant |
| Assign store access | Establish explicit store scope |
| Grant role | Assign a role at a permitted scope |
| Change role | Replace or amend an existing assignment |
| Suspend/revoke assignment | Remove current authority without deleting historical evidence |
| Transfer ownership | Change the tenant's accountable owner; exceptional and auditable |
| Edit role definition | Change a role's permission contents; separate from assigning the role |

These operations may be held by different actors. Permission to create an identity must not imply permission to grant ADMIN or OWNER.

## 4. Delegation alternatives

### Option A — Bounded administrator delegation (existing OAD recommendation)

- OWNER may grant, change, suspend, or revoke ADMIN assignments.
- ADMIN may manage lower-level operational roles, no higher than SUPERVISOR.
- ADMIN cannot create, promote, modify, suspend, or revoke OWNER or ADMIN assignments.
- Lower-level delegation is limited to the actor's authorized tenant/store scope.

**Advantages**
- Preserves practical day-to-day delegation.
- Prevents an administrator from creating a peer administrator or taking over ownership.
- Gives a clear authority ceiling.

**Risks / conditions**
- The exact lower-role catalogue and scope compatibility must be settled.
- Ownership transfer and emergency recovery require separate rules.
- “Up to SUPERVISOR” must be a role-governance ceiling, not a permanent assumption that all lower roles share identical privileges.

### Option B — No administrator management of peer ADMIN

This wording is narrower than Option A: ADMIN cannot create or delete ADMIN. Unless expanded, it does not clearly state whether ADMIN can modify, suspend, or revoke an existing ADMIN assignment, nor who may perform those operations.

**Advantages**
- Explicitly blocks peer ADMIN creation and deletion.
- Minimal change to the existing OAD wording.

**Risks**
- Leaves modification, suspension, revocation, and scope escalation ambiguous.
- Can preserve dangerous authority through an alternate endpoint or update path.
- Does not provide a complete delegation ceiling.

**Assessment:** Option B is not sufficiently precise as a standalone policy. If selected, it must be expanded to cover every role-assignment lifecycle operation.

### Option C — Owner-only role governance

Only OWNER may grant, change, suspend, or revoke any role assignment.

**Advantages**
- Simple authority model.
- Strong central control over privilege changes.

**Risks**
- Creates an operational bottleneck for businesses with many stores.
- OWNER absence can block routine onboarding and role maintenance.
- Encourages informal credential sharing or workarounds if no safe delegation exists.

**Assessment:** Strong but unnecessarily restrictive for routine store staffing unless a controlled delegation mechanism is added.

## 5. Recommended direction

**Recommend Option A with explicit lifecycle and scope guardrails.**

1. OWNER is the only ordinary authority permitted to grant, change, suspend, or revoke ADMIN assignments.
2. ADMIN may manage only the explicitly approved lower-level role set, up to SUPERVISOR, within the actor's authorized scope.
3. ADMIN cannot create, promote, modify, suspend, or revoke OWNER or ADMIN assignments, including through identity deletion or alternate APIs.
4. No actor may grant a role equal to or higher than their own authority ceiling.
5. Tenant membership, store assignment, and role assignment are separate operations; granting one does not silently grant the others.
6. Role grants are explicit, attributable, scope-bound, and auditable.
7. Role changes must not erase assignment history. Prefer suspend/revoke and a new assignment over destructive mutation.
8. An actor cannot grant themselves a higher role or expand their own scope.
9. A tenant's owner cannot be removed through ordinary user deletion. Ownership transfer must be a dedicated, verified, audited workflow with explicit acceptance by the new owner and recovery controls.
10. Emergency recovery must be a separate, tightly controlled process; it must not become a routine ADMIN bypass.
11. Central Platform operator roles are not POS roles and cannot be used as a substitute authority inside a tenant.
12. Missing, ambiguous, stale, or unavailable governance data results in denial.

This is a proposed governance policy, not an accepted owner decision.

## 6. Illustrative authority matrix

The matrix expresses the recommendation for discussion. “Lower roles” means the eventual owner-approved role set below SUPERVISOR; it is not a declaration of the final role catalogue.

| Acting role | Grant lower roles | Change/revoke lower roles | Grant/change/revoke ADMIN | Grant/change/revoke OWNER |
|---|---:|---:|---:|---:|
| OWNER | Yes, within tenant governance | Yes | Yes | No ordinary self-service; ownership transfer only |
| ADMIN | Yes, within own authorized scope | Yes, within own authorized scope | No | No |
| SUPERVISOR | No, unless a narrow delegated permission is later approved | No, unless explicitly delegated | No | No |
| Cashier / Waiter / Kitchen | No | No | No | No |

The table does not imply that OWNER has all operational permissions. Tenant governance authority and operational permissions remain distinct. OWNER does not automatically receive cashier, refund, cash reconciliation, inventory adjustment, or other posting privileges merely by being the owner.

## 7. Scope and concurrency rules

OAD-004 proposes explicit tenant/store-scoped assignments. OAD-024 must be applied on top of that scope model:
- A tenant-scoped ADMIN may manage tenant-level membership and permitted role assignments only if those actions are explicitly granted.
- A store-scoped supervisor cannot grant roles at tenant scope or another store.
- A store-scoped administrator, if such a role is ever approved, cannot grant authority outside the exact delegated store.
- A role assignment must be revalidated at the point of mutation; a stale client token is not sufficient evidence.
- Concurrent changes must not allow two administrators to bypass the owner-only ceiling or remove the last valid owner.
- The last active OWNER must not be removable through ordinary role-management or identity-deletion operations.

OAD-001 must settle membership/store relationships; OAD-004 must settle assignment scopes. OAD-024 determines who may administer those assignments. These are related but distinct decisions.

## 8. Audit and assurance requirements

Every role-governance mutation should record:
- initiating actor and authenticated principal;
- effective actor and delegating actor, if applicable;
- target identity;
- previous and new role assignment;
- tenant and store scope;
- operation and reason;
- timestamp, correlation/trace identifier, and outcome;
- approval or step-up evidence where required.

Denied privilege-escalation attempts should be observable and attributable. Audit failure behavior for high-risk governance mutations must follow the approved audit contract; it must not silently continue without required evidence.

## 9. Required adversarial verification

Before implementation is considered ready, verify:
- ADMIN cannot create another ADMIN through any API or application service.
- ADMIN cannot promote an existing lower-role identity to ADMIN.
- ADMIN cannot modify, suspend, revoke, or delete an ADMIN assignment.
- ADMIN cannot change OWNER membership or assignment.
- ADMIN cannot delete an identity to indirectly remove an ADMIN or OWNER assignment.
- SUPERVISOR cannot grant roles without an explicit approved delegation.
- Store-scoped actors cannot manage tenant-wide or other-store assignments.
- An actor cannot grant themselves a role or scope escalation.
- A revoked administrator cannot continue using stale access tokens.
- Concurrent role changes cannot remove the last active OWNER.
- Failed or unavailable authorization/audit dependencies do not grant privilege.
- Direct application-service calls enforce the same governance policy as HTTP requests.
- Role governance changes preserve immutable audit history.

## 10. Dependencies and decision boundaries

| Decision | Relationship |
|---|---|
| OAD-001 Tenant/Store relationship | Defines tenant membership and store relationships |
| OAD-004 Role assignment scope | Defines where role assignments may exist |
| OAD-024 Administrative role governance | Defines who may administer which role assignments |
| Role catalogue | Defines role identities and responsibility domains; separate from assignment authority |
| Permission vocabulary | Defines actions/resources; a role name alone is not sufficient |
| OAD-027 Audit contract | Defines durable audit evidence and failure behavior |
| OAD-025 Supervisor PIN | Separate approval credential lifecycle; a PIN must not be a substitute for role assignment governance |

## 11. Decision record

- **Current status:** OAD-024 OPEN.
- **Existing registered recommendation:** Option A.
- **This brief's recommendation:** Option A with explicit lifecycle, scope, anti-self-escalation, last-owner, and audit guardrails.
- **Owner decision:** Pending.
- **Implementation approval:** Not granted.
- **Schema, endpoint, role catalogue, and runtime changes:** Not authorized by this brief.

OAD-024 may be closed only after the owner accepts a precise delegation policy covering grant, change, suspension, revocation, deletion, ownership transfer, scope, and recovery. Until then, implementation remains gated.


## 12. Official least-privilege and verification alignment

OWASP Authorization guidance recommends least privilege and deny-by-default decisions. OWASP ASVS provides a structured catalogue of security requirements, while OWASP API Security Top 10 highlights function-level authorization, object-level authorization, and sensitive business-flow risks.

For the final OAD-024 policy:
- Define the maximum authority ceiling of each actor; never infer authority from a UI role label.
- Enforce grant/change/suspend/revoke rules in application services and validate the target role, target scope, and target identity.
- Deny self-escalation, equal/higher-authority grants, cross-scope administration, and indirect privilege escalation.
- Preserve audit evidence and test concurrent changes, last-owner protection, stale authorization context, and revoked assignments.
- Map applicable ASVS requirements to evidence; do not claim certification or compliance from this brief.

Official references:
- https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html
- https://owasp.org/www-project-application-security-verification-standard/
- https://owasp.org/www-project-api-security/

