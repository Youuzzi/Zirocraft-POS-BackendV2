# ZiroPOS — Architecture Principles and Constitution

**Document ID:** ZP-ARCH-001  
**Version:** 1.1 (approved)  
**Status:** APPROVED — Owner-approved architecture constitution  
**Applies to:** Backend, frontend integration, database, automated jobs, and engineering contributors  
**Related documents:**  
- `00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md` — product direction and high-level architecture authority.
- `02_TARGET_PACKAGE_STRUCTURE.md` — concrete backend package hierarchy and module placement.
- `04_DEPENDENCY_AND_INTEGRATION_RULES.md` — detailed module dependency and integration rules.
- `05_DATABASE_AND_MIGRATION_STRATEGY.md` — database ownership, schema baseline, and migration lifecycle.
- `06_API_CONTRACT_STRATEGY.md` — API contracts and versioning.
- `09_VERIFICATION_AND_QUALITY_MATRIX.md` — evidence labels, verification levels, and quality criteria.
- `docs/governance/ARCHITECTURE_DECISION_LOG.md` — canonical architecture decision register.
- `docs/governance/AI_IMPLEMENTATION_AUTHORITY.md` — authority and operating constraints for AI-assisted repository work.

---

## 1. Purpose and authority

This constitution defines the cross-cutting architectural principles and engineering constraints that ZiroPOS modules and contributors are expected to follow. Its purpose is to prevent security shortcuts, domain leakage, hidden financial mutations, inconsistent lifecycle behavior, and undocumented architecture changes.

This document defines **what properties and boundaries the system must preserve**. It does not define the complete physical package hierarchy, every domain model, database table, API endpoint, or implementation class. Those details belong in their respective architecture documents and approved decisions.

The project owner approved this constitution on 2026-11-05. Its constitutional principles are therefore the approved cross-cutting architecture baseline. Approval does not automatically approve every detailed package, domain, database, API, or implementation design; those remain governed by their respective documents and decision records.

### 1.1 Decision-status distinction

The documentation must distinguish:

- **Owner-approved direction:** a product or architecture direction explicitly approved by the project owner.
- **Approved constitutional rule:** a principle or constraint established by this owner-approved constitution. Detailed implementation choices remain subject to their respective design and approval processes.
- **Implementation design:** detailed choices that must be specified in the relevant domain, package, database, API, or integration document.
- **Verified implementation:** behavior demonstrated by appropriate source, test, or runtime evidence. A proposed rule is not proof that the current code already complies.

The initial Modular Monolith direction is owner-approved and recorded in the Master Architecture. The principles in this constitution are also owner-approved; implementation compliance must still be demonstrated with evidence appropriate to each claim.

## 2. System architecture principles

ZiroPOS starts as a **Modular Monolith**: one primary backend application composed of modules with explicit responsibilities and enforceable dependency boundaries.

The following principles are recommended:

1. Modules must have clear domain responsibilities and ownership.
2. Shared core capabilities must not depend on specialized business verticals.
3. Business-specific workflows belong to their respective vertical modules.
4. Platform capabilities must not take ownership of domain rules belonging to Core or Business modules.
5. Infrastructure provides technical implementations and adapters; it must not become the owner of business policy.
6. Module communication must use explicit contracts or documented integration mechanisms.
7. Cross-module access to internal repositories, persistence entities, or implementation details is prohibited unless a documented exception is approved.
8. Microservices are not a required destination. Service extraction may be considered only when demonstrated business, scaling, deployment, team, or operational needs justify its additional complexity.
9. A target package diagram does not justify unnecessary abstractions, empty packages, or placeholder classes.

The concrete package hierarchy is defined in **Document 02**. This constitution establishes the principles that the hierarchy and its implementation must respect; it does not duplicate that hierarchy.

## 3. Backend authority

The backend is the authoritative enforcement point for:

- Authentication and effective authorization.
- Tenant and store access scope.
- Business rules and lifecycle transitions.
- Pricing, tax, discounts, rounding, and financial totals.
- Payment, refund, and settlement state.
- Inventory quantity and stock movements.
- Shift, cash-session, and reconciliation state.
- Audit history and authoritative timestamps.

The frontend may calculate provisional display values for user experience, but the backend must validate and calculate authoritative values before committing business state.

Client-supplied identity, role, store ID, actor ID, permission, total, price, or status is untrusted until validated server-side. Hiding a control or menu in the frontend is not an authorization mechanism.

## 4. Tenant and store isolation

Tenant isolation must be enforced server-side. Data belonging to one tenant must not be readable or mutable by another tenant through ordinary user or business operations.

Recommended rules:

1. Tenant scope must be derived from authenticated identity and verified membership/context, not trusted solely because a client supplied a tenant ID.
2. Store-scoped operations must resolve an explicit store scope and verify that the actor is authorized for that store.
3. Missing, ambiguous, or invalid tenant/store context must fail closed.
4. No default tenant or store fallback may silently grant access.
5. Cross-tenant and unauthorized cross-store reads and writes must be rejected.
6. Background jobs must declare whether they operate within a tenant/store scope or as an explicitly authorized system operation.
7. Global/system operations must be explicit, narrowly scoped, attributable, logged, and tested.
8. Database constraints should reinforce tenant integrity where technically possible; application-level authorization and scope checks remain necessary.

The exact membership model—including whether one user may belong to multiple stores or tenants, and how active store context is selected—must be defined by the approved identity/store domain model and product policy. This constitution does not silently decide those detailed membership rules.

## 5. Role, permission, capability, and business policy

These concepts are distinct and must not be collapsed:

- **Role:** a named responsibility or access bundle assigned to a user within a defined scope.
- **Permission:** authorization to perform a specific action on a resource.
- **Capability:** a product feature or domain capability made available to a tenant/store through product configuration or entitlement.
- **Business policy:** a domain rule that determines whether an otherwise authorized action is valid in the current business context.
- **User assignment:** the actual role or scoped access granted to a particular user.

An action is allowed only when all applicable conditions are satisfied:

```text
Authenticated Actor
AND Valid Tenant / Store Scope
AND Required Capability Enabled
AND Required Permission Granted
AND Business Policy Allows
→ Execute Action
```

A role does not automatically enable a product capability. A capability does not automatically grant a user permission. A frontend-hidden menu is not authorization. The backend must evaluate all applicable conditions at the operation boundary.

The exact role catalogue, permission taxonomy, assignment scopes, and policy configuration remain detailed design topics for the authorization and product-platform documents.

## 6. Lifecycle separation

Do not conflate concepts that have different owners, state transitions, invariants, or accountability:

- Operating Hours and actual Store Session.
- Store Session and Employee Shift.
- Employee Shift and Cash Session.
- Business Date and Calendar Date.
- POS Session and authentication session.
- Idle Lock and Logout.
- Order Status and Payment Status.
- Payment and Refund.
- Kitchen Preparation and Customer Fulfillment.
- Void, Refund, Expense, and Cash Adjustment.

Each lifecycle must have an explicit owner, allowed state transitions, invariants, actor attribution, and appropriate tests. The detailed state machines belong in the relevant domain documents.

## 7. Financial integrity

Financial integrity is a critical system property. Recommended constitutional rules:

1. No silent financial mutation.
2. No fabricated or misleading actor identity.
3. No implicit payment merely to close a shift or session.
4. Historical financial records must not be rewritten merely to make current balances appear correct.
5. Corrections must be explicit, attributable operations—such as refund, reversal, adjustment, or reconciliation—under an approved policy.
6. Every money-impacting operation must record actor, scope, time, source reference, and resulting state; a reason or approval must be recorded where policy requires it.
7. Authoritative monetary calculations must use decimal arithmetic with an explicit precision and rounding policy. Binary floating-point types must not be used for authoritative money calculations.
8. Idempotency and concurrency behavior must be defined for money-impacting commands.
9. Financial state must be reconcilable against its underlying transactions or ledger records.

The exact rules for when an order becomes final, who may void/refund/adjust it, approval thresholds, and retention periods are product and operational policies that must be specified separately.

## 8. Inventory integrity

1. Stock changes must be represented by traceable movements or an equivalent auditable ledger model.
2. Current stock must not be the only historical record of inventory activity.
3. Consumption timing must be explicitly defined by business policy and workflow.
4. Voids, refunds, waste, returns, transfers, reservations, production, and adjustments must have explicit inventory semantics.
5. Inventory and order changes that must be atomic must share a correct transaction boundary or use a documented consistency mechanism.
6. Recipe/BOM behavior is business-specific where appropriate and must not be imposed on every business vertical.
7. Inventory operations must preserve store/location scope and traceability.

The point at which stock is reserved, consumed, released, or restored may differ between Retail, F&B, and Service. These workflows must be defined in their domain documents rather than forced into one universal rule.

## 9. Transaction boundaries and concurrency

Before decomposing a service or changing persistence behavior, identify:

- The command's transaction boundary.
- Participating aggregates and repositories.
- Atomicity requirements.
- Rollback and retry semantics.
- Locking or optimistic concurrency strategy.
- Idempotency key scope and uniqueness.
- External side effects.
- Post-commit actions and failure recovery.

Transaction ownership must be intentional. A sub-service does not automatically need its own transaction. Operations that must commit or fail together must have a consistency strategy that is explicit and tested.

External side effects such as email, notifications, and remote service calls must not be assumed to participate in a local database transaction. Where reliable publication is required, an outbox or another documented delivery/recovery mechanism may be appropriate.

## 10. Time, business date, and operational sessions

The system must distinguish:

- **Calendar Date:** date on the calendar.
- **Business Date:** date assigned to an operational business period.
- **Operating Hours:** planned schedule/configuration.
- **Store Session:** actual store operating period.
- **Employee Shift:** period of staff responsibility.
- **Cash Session:** period of cash-drawer accountability.
- **Authentication/POS Session:** user or terminal interaction lifecycle.

Recommended rules:

1. Store operating schedules are planned configuration, not proof that a store session is open.
2. Business date follows an explicit store/business policy.
3. A server's local calendar date must not be treated as a universal business-date authority.
4. Overnight operations and timezone boundaries must be explicitly tested.
5. Store timezone must be represented using a well-defined timezone identifier.
6. Employee shifts and cash sessions must remain separate lifecycles.
7. Extensions, stale sessions, and closures must have explicit actor, reason, and policy semantics.

The precise business-date cutoff, timezone configuration policy, and session-closing rules must be defined in the relevant product/domain design.

## 11. Background and scheduled processing

Scheduled or background work must not silently:

- Pay orders.
- Close shifts or cash sessions.
- Delete business records.
- Reassign ownership or access.
- Rewrite historical state.
- Change financial truth.

For detection and operational follow-up, prefer:

```text
DETECT
  → MARK STALE / ANOMALY
  → NOTIFY / REVIEW
  → EXPLICIT AUTHORIZED ACTION
```

An automated mutation may be introduced only under an explicit business policy and documented design. It must have a system actor identity, defined scope, authorization, audit trail, idempotency, failure handling, and recovery strategy.

## 12. API and frontend integration

Recommended rules:

1. API contracts must be explicit and documented.
2. Request/response DTOs must be used at transport boundaries; persistence entities must not be exposed as unrestricted mass-assignment inputs.
3. Validation must occur at the API boundary and within domain invariants where necessary.
4. Errors must use predictable status codes and response formats.
5. Frontend behavior must not bypass backend authorization or domain validation.
6. Frontend business state must be derived from authoritative backend responses and explicit client-side presentation state.
7. API changes must include frontend impact analysis and compatibility planning.
8. Client-supplied totals, permissions, actor identity, and lifecycle status must not be accepted as authoritative without server-side validation.

API versioning, compatibility windows, and endpoint-specific contracts are defined in the API strategy document.

## 13. Persistence and schema governance

1. Schema changes require reviewed and versioned migrations.
2. ORM auto-DDL must not be used as an uncontrolled production schema authority.
3. Existing data must be preserved unless a reviewed migration explicitly transforms it.
4. Foreign-key types, indexes, nullability, uniqueness, and tenant relationships must be verified.
5. Database schema and entity mapping must be tested together.
6. Destructive or compatibility-sensitive changes require a recovery/rollback plan and explicit review.
7. Database constraints should enforce invariants where appropriate, without replacing application-level authorization.

The current database schema baseline, its engine/version, and the evidence boundary between fresh-install, deployment parity, and upgrade verification are defined in **Document 05** and the verification criteria in **Document 09**. This constitution establishes the principle that schema authority and migration safety must be explicit; it does not duplicate the database baseline inventory.

## 14. Module decomposition and dependency discipline

Modules must be decomposed by domain responsibility, ownership, dependency, and transaction boundary—not arbitrary line count or folder symmetry.

Avoid:

- God services, controllers, components, or contexts.
- Generic `common` or `utils` dumping grounds.
- Duplicate domain models with unclear ownership.
- Circular module dependencies.
- Unrestricted cross-domain repository or persistence-entity access.
- Shared abstractions created without a real use case.
- Business-specific policy leaking into shared Core.
- Technical infrastructure becoming the owner of business rules.

Small classes are not automatically good; large classes are not automatically bad. Responsibility, cohesion, coupling, and testability are the relevant criteria.

The physical package hierarchy and package-level placement rules are defined in **Document 02**. Detailed allowed/forbidden dependency rules and integration patterns are defined in **Document 04**.

## 15. Auditability and operational observability

Critical events must be attributable and traceable. At minimum, evaluate recording:

- Who performed the action (human or system actor).
- What action occurred.
- When it occurred.
- Tenant/store scope.
- Target entity or source reference.
- Reason or approval where required.
- Correlation/request identifier.
- Before/after values or a safe change representation where appropriate.

Audit coverage should prioritize authentication/security changes, role and permission changes, store assignments, discounts, price overrides, voids, refunds, payment changes, cash adjustments, inventory adjustments, shift/cash-session closure, and sensitive configuration changes.

Audit records must not be casually rewritten or deleted. Passwords, tokens, secrets, and other sensitive credentials must never be stored in audit payloads. Retention, access, export, and tamper-resistance requirements must be defined in the relevant governance and operational policies.

Operational observability must provide enough structured logs, metrics, health signals, and correlation context to diagnose failures without exposing credentials or sensitive business data. Detailed telemetry standards and alerting belong in the relevant operational and verification documentation.

## 16. Testing and evidence

Architecture claims must be verified using evidence appropriate to the claim:

- Build success is not domain verification.
- Security claims require security tests.
- Tenant/store isolation claims require cross-scope tests.
- Financial claims require transaction, payment, and ledger assertions.
- Concurrency claims require concurrent execution tests.
- API claims require HTTP-level contract tests where appropriate.
- Migration claims require schema/migration verification against the stated baseline and supported deployment path.

Use the project's evidence labels and verification levels exactly as defined in **Document 09**. Every architecture or implementation claim must identify the evidence appropriate to that claim, its scope, and its limitations. A proposed design must never be presented as verified implementation behavior.

## 17. Amendment and architecture decision process

A material change to an approved constitutional rule must be recorded through the canonical Architecture Decision Register. The decision record should include:

- Context and problem.
- Proposed decision and rationale.
- Alternatives considered.
- Security, domain, data, transaction, API, and frontend impact as applicable.
- Migration, compatibility, and rollback implications.
- Required verification evidence.
- Explicit owner approval and date.
- Superseded decision reference, where applicable.

An AI agent or contributor may analyze and recommend a change but cannot approve it on behalf of the project owner.

---

## Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | Previous version | Initial architecture constitution | Superseded by review draft |
| 1.1 | 2026-11-05 | Clarified authority/status distinctions, separated constitutional principles from package hierarchy, aligned Modular Monolith direction, and expanded cross-cutting engineering principles | APPROVED — owner-approved |

## Owner approval

**Current status:** APPROVED — explicitly approved by the project owner.

The project owner approved this Architecture Principles and Constitution document on 2026-11-05. This approval makes the constitutional principles and constraints in this document the approved architecture baseline.

This approval does not automatically approve every detailed package, domain, database, API, or implementation design. Those remain governed by their respective documents and decision records.

**Owner approval date:** 2026-11-05.
