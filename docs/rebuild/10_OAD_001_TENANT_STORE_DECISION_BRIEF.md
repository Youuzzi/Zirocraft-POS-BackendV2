# OAD-001 Decision Brief — Tenant, Store, Membership, and Operational Assignment

**Document ID:** ZP-REBUILD-012  
**Version:** 1.0  
**Status:** PROPOSED DECISION BRIEF — NOT AN OWNER DECISION  
**Decision:** OAD-001 — Tenant and Store Relationship  
**Related decisions:** OAD-004 Role Assignment Scope, OAD-005 Store Session, OAD-023 Realtime Security

## 1. Executive summary

OAD-001 blocks the Tenant/Store foundation and authorization finalization. This brief turns the current question into explicit alternatives and consequences so the product owner can make a bounded decision.

**Recommended option for owner review: Option B — one Tenant may own multiple Stores; one POS identity may hold explicit memberships in multiple Tenants; operational Store access is granted through explicit Store assignments.**

This is a recommendation only. It does not close OAD-001, approve schema, or authorize implementation. OAD-004 remains separately responsible for deciding where roles are assigned.

## 2. Decision questions

The owner decision should answer each question explicitly:

1. Can one Tenant own more than one Store?
2. Can one POS identity belong to more than one Tenant?
3. Must every Store belong to exactly one Tenant?
4. Does Tenant membership automatically grant operational access to every Store?
5. Is operational Store access represented by an explicit assignment?
6. Can a Tenant-scoped administrator perform tenant administration without being assigned to a Store?
7. Which lifecycle operations are allowed when a Tenant, membership, Store, or assignment is suspended or revoked?

Questions 6–7 may require separate OADs if the owner does not want to expand OAD-001. Role scope and permission inheritance must not be silently decided here.

## 3. Alternatives

### Option A — Single-store tenant and single-tenant identity

- One Tenant owns exactly one Store.
- One identity belongs to at most one Tenant.
- Store access is implicit through Tenant membership.

**Advantages:** simplest initial persistence and authorization model.

**Costs and risks:** poor fit for multi-outlet businesses; identity reuse across separate customer organizations becomes awkward; future expansion requires cardinality and access-model migration.

**Assessment:** not recommended for a SaaS POS expected to support multi-outlet operators.

### Option B — Multi-store Tenant, multi-tenant identity membership, explicit Store assignment

- One Tenant may own multiple Stores.
- One identity may have explicit memberships in multiple Tenants.
- Every Store belongs to exactly one Tenant.
- A Tenant membership does not automatically grant operational access to all Stores.
- Store-scoped operational access requires an explicit assignment.
- Membership, assignment, role, and permission are separate concepts.

**Advantages:** supports multi-outlet customers and consultants/operators who legitimately work across organizations; makes tenant and store scope explicit; reduces accidental cross-store access.

**Costs and risks:** more complex authorization evaluation; requires careful composite constraints, revocation semantics, and tests for tenant/store mismatch.

**Assessment:** recommended. It provides a scalable model without conflating organizational membership with operational privilege.

### Option C — Multi-store Tenant with tenant-wide implicit Store access

- One Tenant may own multiple Stores.
- An identity belongs to one or more Tenants.
- Tenant membership grants visibility or access across every Store in that Tenant by default.

**Advantages:** simpler user onboarding and fewer assignment records.

**Costs and risks:** broad access is easy to over-grant; tenant administrators and operational employees become difficult to distinguish; a compromised or misconfigured membership exposes all stores.

**Assessment:** not recommended as the default. Any tenant-wide access should be an explicit, action-specific authorization policy, not an implicit consequence of membership.

## 4. Recommended conceptual model (Option B)

```text
POS Identity
  └── Tenant Membership (identity + tenant)
        └── Store Assignment (membership + store)

Tenant
  └── Store (one owning tenant)
```

Conceptual invariants for owner approval:

1. A Tenant may own zero or many Stores during its lifecycle.
2. A Store has exactly one owning Tenant.
3. An Identity may have zero or many Tenant Memberships.
4. A Tenant Membership belongs to exactly one Identity and one Tenant.
5. A Tenant Membership may have zero or many Store Assignments.
6. A Store Assignment must reference a Store owned by the same Tenant as its Membership.
7. Tenant Membership does not itself grant Store transaction/posting permissions.
8. Store Assignment identifies operational scope; it does not itself grant every permission within that scope.
9. Role assignment and permission evaluation remain governed by OAD-004 and the authorization design.
10. Revoked/suspended membership or assignment must fail closed for new protected operations; historical records remain attributable.

These are proposed invariants, not implemented constraints.

## 5. Authorization implications

The following distinctions should be preserved:

| Concept | Answers | Does not imply |
|---|---|---|
| Identity | Who authenticated? | Tenant or Store access |
| Tenant Membership | Which organization relationship exists? | Every Store or every business action |
| Store Assignment | Which operational Store scope is assigned? | Permission to perform all actions |
| Role Assignment | Which role is assigned at an approved scope? | Unrestricted access outside that scope |
| Permission Decision | May this actor perform this action on this resource in this scope now? | A permanent grant or bypass of domain invariants |

A Tenant Owner or Tenant Administrator may need tenant-scoped administration without receiving operational posting rights. Any such separation must be expressed through action-specific authorization, not through a blanket assumption that an owner role can post transactions.

A service-layer use case must enforce authorization and scope even when invoked without an HTTP controller. Resource queries and mutations must be scoped to the validated tenant/store context.

## 6. Persistence and integrity implications (not schema approval)

If Option B is approved, the later persistence design should evaluate:

- A unique Tenant Membership key on (tenant_id, identity_id), with explicit lifecycle/status semantics.
- Store ownership represented by tenant_id and a constraint that prevents a Store Assignment from linking a membership to a Store under another Tenant.
- Composite foreign keys or an equivalent database-enforced integrity strategy for tenant-consistent references.
- Indexes supporting identity-to-membership, tenant-to-store, and membership-to-store-assignment lookups.
- Unique and concurrency-safe assignment creation/revocation.
- Auditable actor, reason, timestamp, and correlation metadata for privileged membership/assignment changes.
- Fail-closed behavior when membership or assignment state cannot be loaded.
- No cross-tenant foreign-key relationship unless a separately approved integration contract requires it.

Do not create entities, migrations, repositories, or APIs from this brief before OAD-001 and the relevant schema strategy are approved.

## 7. Security and adversarial scenarios required

If Option B is approved, verification should include:

- Identity A belongs to Tenant X but not Tenant Y; all Tenant Y access is denied.
- Identity A belongs to Tenant X and Y; context switching never reuses the previous Tenant's Store scope.
- Membership in Tenant X without a Store Assignment cannot perform Store-scoped operational actions.
- Assignment to Store X1 cannot access Store X2, even when both belong to Tenant X.
- A Store Assignment referencing a Store from another Tenant is rejected at the persistence boundary.
- Suspended/revoked membership denies new operations and cannot be bypassed by a stale session.
- Suspended/revoked assignment denies new Store-scoped operations.
- Tenant administration does not implicitly grant transaction posting.
- Direct application-service invocation enforces the same scope as HTTP invocation.
- Concurrent assignment creation/revocation has deterministic, auditable outcomes.

## 8. Out of scope and dependent decisions

This brief does not decide:

- Role assignment scope, role inheritance, or permission vocabulary (OAD-004).
- Store session existence or lifecycle (OAD-005).
- Business type per Tenant or Store (OAD-002).
- Plan and capability inheritance (OAD-003).
- Authentication credentials, MFA, refresh-token, and session lifecycle details.
- Tenant ownership transfer, tenant deletion, data retention, or cross-tenant data export.
- Platform operator authority or support grants.
- WMS identity, tenant, store, or inventory ownership. POS and WMS remain independent products.

## 9. Proposed owner decision record

OAD-001 should not be closed until the owner records:

- Selected alternative and any deviations.
- Answers to the seven decision questions in Section 2.
- Whether the conceptual invariants in Section 4 are accepted, modified, or rejected.
- Tenant administration versus Store operational access expectations.
- Rationale, affected modules, migration implications, and security consequences.
- Decision date, owner, and linked ADR.

**Current state:** OAD-001 remains OPEN. Option B is recommended for review only. No persistence or runtime behavior has been implemented from this brief.


## 10. Official SaaS security alignment

This decision must be evaluated against the distinction between authentication/role authorization and tenant isolation. OWASP and AWS guidance both describe tenant isolation as an independent control: an authenticated, role-authorized user can still be exposed to another tenant's resources if resource access is not tenant-scoped.

Implications for OAD-001:
- A tenant or store identifier supplied by a client is a selector, not proof of access.
- The server must bind the selected tenant to authenticated identity and active membership, then enforce tenant/store scope on the actual resource operation.
- Isolation must extend beyond relational queries to caches, object storage, async work, WebSocket subscriptions, exports, and audit evidence.
- Option B's explicit membership and Store assignment model is a candidate for review, not a security guarantee by itself.
- The final decision must state how membership, store assignment, active context, and resource ownership are verified independently.

Official references:
- https://cheatsheetseries.owasp.org/cheatsheets/Multi_Tenant_Security_Cheat_Sheet.html
- https://docs.aws.amazon.com/whitepapers/latest/saas-architecture-fundamentals/tenant-isolation.html
- https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html

