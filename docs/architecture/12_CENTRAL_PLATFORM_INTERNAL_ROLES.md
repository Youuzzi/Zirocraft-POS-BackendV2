# ZiroCraft Central Platform — Internal Operator Roles and Authority Boundaries

**Document ID:** ZP-PLATFORM-ROLES-001  
**Version:** 1.0  
**Status:** DOCUMENTED — TARGET ARCHITECTURE  
**Implementation status:** PLANNED — NOT YET AUTHORIZED FOR IMPLEMENTATION  
**Applies to:** ZiroCraft internal platform governance across POS and other ZiroCraft products  
**Owner:** ZiroCraft Platform governance  
**Related POS architecture:** `01_ARCHITECTURE_CONSTITUTION.md`, `00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md`, `11_SECURITY_ARCHITECTURE_AND_IMPLEMENTATION_BASELINE.md`

---

## 1. Purpose and scope

This document defines the six internal operator roles intended for the future ZiroCraft Central Platform. These roles exist for people authorized to operate and govern ZiroCraft's platform business and product ecosystem.

They are **not POS tenant roles**, store roles, employee job titles, or customer-facing permissions. They must not be mixed with POS roles such as tenant owner/administrator, store manager, supervisor, cashier, kitchen staff, waiter, or other product-defined users.

This document records role vocabulary, responsibility boundaries, and security invariants only. It does not authorize implementation of operator identity, login, MFA, role persistence, permission grants, APIs, UI, support tooling, or migrations.

## 2. Architectural separation

ZiroCraft products remain independently deployable and independently responsible for their customer-facing operations.

The intended separation is:

- **Central Platform control plane:** internal operator identity, platform governance, product/tenant lifecycle coordination, support-grant governance, billing governance, security oversight, and global platform audit.
- **POS product data plane:** POS customer identities, tenant/store memberships, POS roles and permissions, POS business data, and POS operational workflows.

The Central Platform must not become the owner of POS orders, payments, cash sessions, inventory, employee shifts, or other POS business records. POS remains authoritative for its own business rules, data, and local authorization.

Central Platform must not connect directly to the POS database or execute arbitrary database operations. Future cross-boundary operations must use an explicitly designed, authenticated, narrowly scoped POS-owned management adapter. POS must validate the request and enforce its own local invariants.

## 3. Canonical internal role catalogue

The following six role codes are the shared vocabulary for internal ZiroCraft platform operators. Role names describe responsibility domains; they do not, by themselves, define a complete permission matrix.

| Role code | Responsibility | Authority boundary |
|---|---|---|
| `PLATFORM_OWNER` | Trust root and highest global platform governance authority. Owns exceptional platform-level decisions, governance oversight, and approval of critical policy changes. | Not a POS tenant owner, not a store owner, and not an unrestricted operator of customer business data. Routine operational work should be delegated. |
| `PLATFORM_ADMIN` | Day-to-day platform administration and coordination of product/tenant lifecycle operations across the ecosystem. | Does not inherit tenant administration, POS business permissions, unrestricted customer-data access, or security/billing authority merely by holding this role. |
| `PLATFORM_SUPPORT` | Customer support coordination and approved support workflows for a specific product/tenant context. | No standing tenant access, generic impersonation, direct database access, or unrestricted business-data browsing. Any permitted access requires a separate support grant. |
| `PLATFORM_BILLING_ADMIN` | Governance and administration of platform plans, subscriptions, invoices, and future payment-related platform operations. | Does not gain POS transaction, cash-management, tenant identity, or security-administration authority. Its existence does not mean billing functionality is implemented. |
| `PLATFORM_SECURITY_ADMIN` | Platform security governance, operator access security, security policy, incident response coordination, and credential/session revocation oversight. | Does not gain billing mutation authority, routine tenant business operations, or unlogged support access. |
| `PLATFORM_AUDITOR` | Independent, read-only review of platform governance records, audit evidence, and compliance information within an approved scope. | Cannot mutate operational state, grant access, alter audit records, or retrieve secrets and credentials. |

### 3.1 Role assignment principles

1. These roles are reserved for authorized internal ZiroCraft personnel and platform operators.
2. They must never be inserted into the POS tenant role catalogue or interpreted as POS permissions.
3. A role assignment must be explicit, attributable, scoped to the Central Platform, and governed by an approved delegation policy.
4. Role names are not wildcard grants. Effective permissions must be explicit, action-oriented, risk-classified, and evaluated server-side.
5. The final role-to-permission matrix, delegation ceilings, dual-control requirements, and custom-role policy require a separate reviewed design and explicit owner approval.
6. No operator may approve their own privileged elevation. Critical assignments and actions should use independent approval where the future policy requires it.
7. `PLATFORM_OWNER` is a protected trust-root role; it must not be granted through routine self-service or ordinary role administration.

## 4. Identity separation

A Central Platform operator identity and a POS customer identity are separate security principals, even if they belong to the same human or use the same email address.

- Matching email addresses must never automatically link identities, merge credentials, or transfer authority.
- A POS tenant owner or administrator does not become a Central Platform operator.
- A Central Platform operator does not become a POS tenant member or receive POS business permissions.
- If a future business need requires an explicit relationship between the identities, it must be separately designed, approved, and auditable. The relationship must not merge authentication credentials or authorization domains.
- POS must continue to authenticate and authorize POS users using POS-owned identity and membership rules.

## 5. Support access boundary

`PLATFORM_SUPPORT` is a support responsibility, not a standing data-access grant.

When a support workflow requires access to POS tenant information, the future architecture must require a separate support grant containing, at minimum:

- one explicit product and tenant scope;
- a support case/reference and documented purpose;
- requesting and independently approving internal operators;
- an explicit allowlist of permitted resources and actions;
- start time, expiry, and immediate revocation capability;
- read-only access by default;
- fresh authentication/step-up assurance where required;
- auditable grant lifecycle and per-access evidence.

A support grant must not change POS tenant memberships, POS roles, or POS permission assignments. It must not create a generic tenant impersonation path. POS must enforce the granted scope locally through its own management adapter or other explicitly approved integration boundary.

## 6. Security and governance invariants

The future implementation must preserve these invariants:

1. **Least privilege:** each operator receives only the minimum approved permissions for their assigned responsibility.
2. **Deny by default:** missing, invalid, stale, or unavailable authorization data must not grant access.
3. **Audience separation:** a Central Platform credential must not be accepted as a POS customer/business credential. Any future product-management credential must be explicitly audience- and scope-bound.
4. **Local enforcement:** POS remains responsible for authorization at every POS business and management operation boundary.
5. **No platform god-mode:** no platform role grants unrestricted access to all POS tenant records or operational workflows.
6. **Step-up protection:** sensitive platform actions require fresh authentication/MFA assurance; critical actions may require independent approval.
7. **Auditability:** privileged role changes, approvals, support grants, lifecycle actions, and security events must be attributable and auditable.
8. **Secret minimization:** passwords, bearer tokens, private keys, MFA seeds, recovery codes, and payment credentials must not be exposed through audit or support views.
9. **Product independence:** ordinary POS business operations must not synchronously depend on Central Platform availability.
10. **No direct database coupling:** Central Platform must not query or mutate POS persistence directly.

## 7. Relationship to POS roles and permissions

POS owns its product-specific authorization model. POS roles describe authority within a customer's POS tenant/store context and remain independent from the six Central Platform roles.

The following distinctions are mandatory:

| Central Platform concept | POS concept | Relationship |
|---|---|---|
| `PLATFORM_OWNER` | POS tenant/business owner | Different principals and authority domains |
| `PLATFORM_ADMIN` | POS tenant administrator | Different principals and authority domains |
| `PLATFORM_SUPPORT` | POS support/customer service user, if any | No automatic equivalence; support grant is separate |
| `PLATFORM_BILLING_ADMIN` | POS cashier/accounting/business role | No automatic equivalence |
| `PLATFORM_SECURITY_ADMIN` | POS tenant security administrator, if defined | Separate security domains |
| `PLATFORM_AUDITOR` | POS tenant auditor, if defined | Separate scope and audit ownership |

No Central Platform role should be added to POS tenant authorization simply to reuse an existing POS role, user table, or permission evaluator.

## 8. Implementation status and authorization gate

**Current status: PLANNED — NOT YET AUTHORIZED FOR IMPLEMENTATION.**

This document is an architecture vocabulary and boundary definition only. It is not evidence that any Central Platform capability exists in this repository.

The following work remains outside this document's authorization:

- Central Identity or internal operator authentication;
- operator account lifecycle, MFA, recovery, and session management;
- platform role/permission database schema or migrations;
- role-to-permission seeding or grants;
- platform authorization filters, evaluators, controllers, or APIs;
- support-grant persistence or support-session tooling;
- Central Platform console or frontend;
- POS management adapter or cross-product integration;
- billing, subscription, or payment implementation.

Each implementation stage requires a separate scope, current-state audit, security and data design, acceptance criteria, and explicit owner authorization under the repository's AI implementation authority and architecture decision process.

Documentation of these roles does not authorize changing existing POS roles, memberships, users, schema, source code, or runtime behavior.

## 9. Change control

Changes to the canonical six role names or their responsibility boundaries must be coordinated across the ZiroCraft product repositories and reviewed as a Central Platform architecture decision. Product-specific role catalogues must not silently redefine these global role codes.

A future Central Platform repository or governance source may become the canonical owner of the shared vocabulary. Until then, each product repository may carry an adapted copy, with semantic consistency maintained across copies.

---

**Document status:** DOCUMENTED — TARGET ARCHITECTURE  
**Implementation authorization:** NOT GRANTED  
**Last updated:** 2026-11-30
