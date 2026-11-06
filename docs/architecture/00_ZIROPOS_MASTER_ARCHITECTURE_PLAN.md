# ZiroPOS — Master Architecture & Product Direction

**Document ID:** ZP-ARCH-000
**Status:** APPROVED — Product Direction and Initial Architecture
**Version:** 1.4
**Approved by:** Project Owner
**Approval date:** 2026-11-05
**Last updated:** 2026-11-06
**Scope:** Product direction, backend architecture, shared platform foundation, business domains, frontend integration, database evolution, and architecture governance.

---

## 1. Purpose

This document establishes the overall product direction and target architecture for ZiroPOS.

Its purpose is to guide the evolution of ZiroPOS from its legacy POS implementation into a professional, configurable, multi-tenant, multi-business SaaS platform.

This document is the main entry point for the architecture documentation set. It explains:

- What ZiroPOS is intended to become.
- Which types of businesses the platform intends to support.
- Which system capabilities should be shared.
- Which business workflows require specialized modules.
- How the backend should be organized.
- How architecture decisions and documentation are governed.

This document describes the target direction. It does not claim that every target module, domain, entity, API, or capability already exists in the current implementation.

Detailed technical rules are maintained in the relevant architecture and governance documents.

## 2. Product Vision

ZiroPOS aims to become a professional POS SaaS platform that supports different business types through one configurable system.

Initial target business categories include:

- Food and Beverage (F&B), including cafés and restaurants.
- Retail businesses and stores.
- Service businesses.
- Small and medium businesses (UMKM).
- Larger businesses operating multiple stores or branches.

The platform must support different business workflows without forcing every business into one identical operating process.

At the same time, each business type should not require a completely separate application.

The product direction is:

**One shared platform, supported by common foundations and specialized business functionality.**

## 3. Product and Platform Concept

The following diagram describes the intended conceptual relationship:

```text
ZIROPOS PLATFORM
└── TENANT
    ├── Business Profile / Business Type
    ├── Plan / Entitlements
    └── STORES / BRANCHES
        ├── Store Configuration
        ├── Enabled Capabilities
        ├── User Assignments
        └── Business Operations
            ├── Shared Core Operations
            ├── Restaurant Operations
            ├── Retail Operations
            └── Service Operations
```

This is a conceptual product model, not a verified database relationship diagram.

The exact ownership, cardinality, inheritance, and assignment rules must be established through domain analysis and the relevant architecture decisions.

The concepts must remain distinct:

- **Tenant:** the business/customer organization.
- **Store:** an operational location or branch.
- **Business Type:** describes the nature of the business.
- **Plan:** determines the product entitlements available to the customer.
- **Capability:** represents an enabled product feature or business function.
- **Role:** describes a user's responsibility.
- **Permission:** determines whether a user may perform a particular action.

These concepts must not be treated as interchangeable. In particular, Role, Permission, and Capability are separate concepts.

## 4. Shared Foundation and Specialized Business Modules

ZiroPOS will use one backend application with shared foundations and specialized business modules.

### 4.1 Shared Foundation

The shared foundation contains functionality genuinely needed by multiple business types.

Examples include:

- Authentication and account management.
- Tenant and store management.
- User assignments.
- Role and permission management.
- Product and category foundations.
- Customer and supplier foundations.
- Order and transaction foundations.
- Payment foundations.
- Inventory foundations.
- Audit logging.
- Reporting foundations.

A shared feature must represent a genuinely common business concept. Similar-looking workflows must not automatically be merged into one universal implementation.

### 4.2 Specialized Business Modules

Specialized modules handle business workflows unique to particular business categories.

Examples:

**Restaurant and F&B**
- Table management.
- Kitchen orders.
- Recipe and ingredient management.
- Ingredient consumption.
- Kitchen workflow and fulfillment.

**Retail**
- Barcode operations.
- Product variants.
- Retail-specific inventory workflows.
- Purchasing and receiving workflows.

**Service**
- Service catalog.
- Appointment scheduling.
- Service duration.
- Service-specific fulfillment.

These are examples of intended capabilities, not a declaration that all of them are already implemented or approved for the first release.

### 4.3 Module Independence

Specialized modules must not arbitrarily modify the internal data or business rules of other modules.

Modules should communicate through clearly defined contracts and controlled interactions.

The shared foundation must not become dependent on specialized business modules.

Detailed rules belong in the documents covering target package structure, domain boundaries, and dependency/integration rules.

## 5. Approved Initial Backend Direction

**Initial architecture direction: Modular Monolith.**

The project owner explicitly approved this direction on 2026-11-05.

In practical terms:

- ZiroPOS starts with one main backend application.
- The application is divided into modules with clearly defined responsibilities.
- Shared foundations are reused by different business types.
- Specialized business modules handle their respective workflows.
- Modules follow explicit dependency and interaction rules.
- The backend remains responsible for security, authorization, financial calculations, inventory state, and business integrity.

The detailed implementation structure remains subject to architecture review, feasibility analysis, and the relevant owner checkpoints.

### 5.1 Future Microservices Consideration

Microservices are not the initial architecture target and are not a mandatory future destination.

A future transition or partial extraction may be considered if actual requirements justify it, such as:

- Independent scaling requirements.
- Operational isolation requirements.
- Independent deployment requirements.
- Team ownership and delivery requirements.
- Measured performance or reliability constraints.

Any future transition requires:

1. Evidence of the actual requirement.
2. Analysis of the affected module boundaries.
3. Data ownership and transaction analysis.
4. Security and communication analysis.
5. Migration and rollback planning.
6. A separate owner-approved architecture decision.

ZiroPOS is not required to become a Microservices system.

## 6. Configurable Platform Capabilities

The platform should allow business customers to use features appropriate to their business type and subscription plan.

The intended conceptual relationship is:

```text
Business Type
      +
Subscription Plan
      +
Enabled Capabilities
      +
User Authorization
      =
Available Business Functionality
```

Important distinctions:

- A plan determines which product capabilities a customer is entitled to use.
- A capability determines whether a product function is available.
- A role describes a user's responsibility.
- A permission determines whether that user may perform a particular action.

A user must not gain authorization simply because a feature is enabled for their subscription.

The backend must enforce capability and authorization rules. The frontend may hide unavailable features or present appropriate user experiences, but frontend visibility is never a security boundary.

Detailed assignment, inheritance, and persistence rules remain subject to domain design and open architecture decisions.

## 7. Confirmed Database Baseline

The owner-confirmed database baseline is:

`db/v9/ziropos_v9_schema.sql`

The inspected repository artifact identifies MySQL 8.4 and targets a new, empty database named `ziropos_v9`. The script explicitly states that it contains no `DROP` statements.

The recorded structural inventory contains:

- 24 tables.
- Store-scoped operational data.
- Global user identity with store membership.
- Composite foreign keys for important same-store relationships.
- `DECIMAL(19,4)` monetary and quantity fields.
- BIGINT epoch-millisecond timestamps.
- Separate `business_date`.
- `deleted_at` soft-delete columns where defined.

The detailed inventory and exceptions are documented in the database strategy document.

**Evidence limitations:** Owner confirmation and repository inspection establish the V9 artifact as the current project baseline. They do not independently prove that every deployed database matches the script, that an existing populated database can safely upgrade using it, or that production schema drift has been eliminated. Deployment parity and upgrade/recovery procedures remain separate verification obligations.

## 8. Architecture Documentation Hierarchy

The architecture documentation set is organized by responsibility:

| Current document | Responsibility |
|---|---|
| `00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md` | Overall product direction and document authority |
| `01_ARCHITECTURE_CONSTITUTION.md` | Fundamental architecture and security principles |
| `02_TARGET_PACKAGE_STRUCTURE.md` | Intended backend package organization |
| `03_DOMAIN_CATALOG_AND_BOUNDARIES.md` | Domain ownership and business concepts |
| `04_DEPENDENCY_AND_INTEGRATION_RULES.md` | Module dependencies and interactions |
| `05_DATABASE_AND_MIGRATION_STRATEGY.md` | Database authority, integrity, and migrations |
| `06_API_CONTRACT_STRATEGY.md` | API contracts and compatibility |
| `07_FINAL_BACKEND_REFACTOR_ROADMAP.md` | Approved implementation sequence |
| `08_FRONTEND_ARCHITECTURE_AND_INTEGRATION.md` | Frontend responsibilities and backend integration |
| `09_VERIFICATION_AND_QUALITY_MATRIX.md` | Testing and evidence requirements |
| `10_OPERATIONAL_LIFECYCLE_SPECIFICATION.md` | Store operating modes, Business Date, register, shift, cash, order/payment, and financial-finalization lifecycle boundaries |

Official decision and governance records are maintained separately under `docs/governance/`. The [Document Registry](../governance/DOCUMENT_REGISTRY.md) is the authoritative inventory and identity source for controlled documents; this master plan remains the architectural overview and hierarchy, not the document-ID registry.

- `docs/governance/AI_IMPLEMENTATION_AUTHORITY.md`
- `docs/governance/ARCHITECTURE_DECISION_LOG.md`
- `docs/governance/OPEN_ARCHITECTURE_DECISIONS.md`
- `docs/governance/ARCHITECTURE_DECISION_TRACEABILITY_MATRIX.md`
- `docs/governance/PHASE_DEPENDENCY_MATRIX.md` (HISTORICAL / ARCHIVAL analysis only; not an active roadmap dependency, prerequisite, or gate authority)
- `docs/governance/PHASE_ACCEPTANCE_EVIDENCE_MATRIX.md` (HISTORICAL / ARCHIVAL record of 140 legacy ACs and evidence annotations; not a current baseline, backlog, or acceptance authority)
- `docs/governance/LEGACY_TO_NEW_ROADMAP_PRESERVATION_MATRIX.md` (historical requirement-transition traceability; its phase/evidence references do not create active gates or acceptance criteria)
- `docs/governance/ROADMAP_GOVERNANCE_RECONCILIATION_RECORD.md` (CLOSED / HISTORICAL record of Owner disposition R-01 through R-05; not an active proposal)
- `docs/governance/FINAL_DOCUMENTATION_VALIDATION_REPORT.md` (historical snapshot; retained for traceability)
- `docs/governance/DOCUMENTATION_CONSOLIDATION_VALIDATION_REPORT.md` (current Package A consolidation validation report)

The governance directory is the canonical location for decision registers. The legacy decision-register location under `docs/architecture/decisions/` contains migration notices only and must not be treated as a parallel source of authority. Document IDs are assigned and tracked in the Document Registry; filenames remain human-readable paths and are not themselves document IDs.

## 9. Document Authority and Conflict Resolution

The following rules apply:

1. Explicit owner-approved decisions recorded in the canonical governance register are authoritative for their respective scope.
2. The active primary implementation roadmap is `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md`, version 1.2, approved on 2026-11-04.
3. The historical Phase 0–18 roadmap remains preserved as a historical reference and is not the active implementation sequence.
4. Accepted governance controls and canonical decision registers under `docs/governance/` govern their respective subjects.
5. Architecture documents 01–10 have their own approval status. Approval of this master document does not automatically approve every detailed rule in those documents.
6. Repository source code, tests, schema files, migrations, and runtime observations establish what is currently implemented and observed.
7. AI analysis, generated recommendations, and external advice do not constitute owner approval.

If two documents conflict:

- Stop the affected work.
- Identify the conflicting statements.
- Determine which authority applies.
- Record the conflict and its impact.
- Request owner approval when a new decision is required.
- Update affected documents and traceability records after the decision.

No contributor or AI agent may silently choose one conflicting instruction.

## 10. Architecture Principles

The following principles guide future design.

### 10.1 Backend Authority

The backend is the source of truth for authentication, authorization, tenant/store access, business rules, financial calculations, inventory changes, transaction state, and audit records.

### 10.2 Separation of Responsibilities

Shared foundations and specialized business workflows must have clear responsibilities.

### 10.3 Tenant and Store Isolation

A tenant or store must not access another tenant's or store's protected data without explicit authorization.

### 10.4 Role, Permission, and Capability Separation

Product entitlement and user authorization are separate checks.

### 10.5 Financial and Inventory Integrity

Money- and stock-impacting operations must be validated, transactional where required, and traceable.

### 10.6 Evidence-Based Engineering

Architecture claims must be supported by appropriate source inspection, tests, or runtime evidence.

### 10.7 Controlled Evolution

Architecture and database changes must preserve business requirements, compatibility, and historical data.

## 11. Development Strategy

The intended development process is:

```text
Repository Feasibility Audit
          ↓
Current Architecture Inventory
          ↓
Domain Classification
          ↓
Target Architecture Design
          ↓
Open Decision Resolution
          ↓
Active Roadmap & Requirement Alignment
          ↓
Migration Design
          ↓
Controlled Package and Domain Migration
          ↓
Domain-by-Domain Implementation
          ↓
Verification and Hardening
          ↓
Frontend Integration
          ↓
Release Readiness
```

No package relocation, schema rewrite, or broad implementation should begin merely because a target diagram has been approved.

Execution must follow the active primary roadmap and its phase-specific requirements.

## 12. Component and Evidence Classification

Every important implementation claim must use the appropriate classification.

### 12.1 Component Disposition

- **KEEP:** Retain current implementation.
- **REFACTOR:** Improve internal implementation while preserving responsibility or contract.
- **RELOCATE:** Move after dependency and migration analysis.
- **REDESIGN:** Change domain model or behavior while preserving relevant requirements.
- **REBUILD:** Replace an implementation that cannot safely meet the target.
- **DEPRECATE:** Retain temporarily while preventing new dependencies.
- **REMOVE:** Delete only after usage, data, and compatibility checks.
- **MISSING:** Required concept or capability was not found.
- **UNVERIFIED:** Evidence is insufficient for a confident classification.

### 12.2 Evidence Status

- **VERIFIED:** Directly supported by reproducible test/runtime evidence or precise source evidence appropriate to the claim.
- **PARTIALLY VERIFIED:** Evidence supports only part of the claim or a limited execution path.
- **UNVERIFIED:** Evidence is insufficient.
- **INFERRED:** Reasoned from structure or indirect evidence, not demonstrated behavior.
- **PROPOSED:** A future design recommendation, not an existing implementation fact.

These labels must not be used interchangeably.

## 13. Engineering Execution Protocol

Every implementation phase follows:

```text
AUDIT
  → DEPENDENCY MAP
  → CURRENT BEHAVIOR / CONTRACT
  → CONFLICT ANALYSIS
  → DESIGN
  → OWNER APPROVAL
  → IMPLEMENT
  → TEST
  → BUILD
  → VERIFY
  → CHECKPOINT
```

A successful build proves only that the build succeeded under the tested conditions. It does not independently prove tenant isolation, authorization correctness, financial integrity, inventory correctness, or business workflow correctness.

## 14. Change Governance

Changes to an approved architecture rule, phase order, database authority, domain boundary, or public API contract require:

1. The current approved decision.
2. Evidence or requirements motivating the change.
3. Alternatives considered.
4. Security, data, transaction, API, and frontend impact.
5. Migration and rollback impact.
6. Required verification.
7. Explicit owner approval.
8. A corresponding entry in the Architecture Decision Log.

An AI agent may recommend a change but cannot approve it on behalf of the owner.

Changes to this document must also update its version and revision history.

## 15. Definition of Architecture Readiness

The architecture is ready for implementation only when:

- Current repository inventory has documented coverage and limitations.
- Target modules and domain responsibilities are defined.
- Allowed and forbidden dependencies are explicit.
- Critical transaction boundaries are mapped.
- Tenant and store security boundaries are mapped.
- Database authority and migration strategy are verified.
- API compatibility strategy is defined.
- Open decisions blocking the next phase are resolved.
- The active roadmap's phase-specific exit criteria are satisfied.
- Required owner checkpoints have been approved.

## 16. Definition of Project Success

ZiroPOS is not architecturally successful merely because its packages and folders match a target diagram.

Success requires demonstrable properties:

- Cross-tenant and cross-store access is rejected.
- Authorization is enforced server-side.
- Capabilities and permissions are evaluated independently.
- Financial and inventory changes are traceable.
- Payment, refund, order, fulfillment, shift, and cash lifecycles are not incorrectly conflated.
- Business-specific workflows do not contaminate shared foundations.
- Database changes preserve integrity and historical data.
- API contracts are explicit and compatible with the frontend.
- Critical workflows pass repeatable tests, including failure and concurrency scenarios.
- New business verticals can be introduced without destabilizing existing verticals.

## 17. Immediate Next Actions

The current documentation governance consolidation is tracked in the Document Registry and its validation report. The following items describe ongoing architecture work after that consolidation, not a claim that the architecture pack is fully approved.

1. Maintain the Document Registry as the authoritative inventory and identity source for controlled documents.
2. Continue reviewing proposed architecture documents against current backend and frontend evidence.
3. Resolve open architecture decisions before the affected implementation phases.
4. Keep governance matrices and traceability records synchronized with the canonical ADR/OAD registers and approved roadmap.
5. Resume backend implementation according to the approved roadmap and phase checkpoints.

No source code, database schema, application configuration, or production environment is modified merely by approving this document.

---

## Revision History

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0-draft | Previous version | Initial master architecture and refactoring direction | Superseded |
| 1.1 | 2026-11-05 | Clarified product vision, owner-approved Modular Monolith direction, specialized business modules, authority hierarchy, and governance | Approved |
| 1.2 | 2026-11-06 | Added Document 10 to the architecture hierarchy and clarified the Document Registry as the source of document identity without changing this document's master-architecture purpose or approved product direction | Prior revision |
| 1.3 | 2026-11-06 | Clarified the archival-only authority of legacy phase matrices and linked the closed reconciliation record in the governance index | Prior revision |
| 1.4 | 2026-11-06 | Clarified active-roadmap alignment terminology to avoid implying renewed reconciliation of retired legacy material | Editorial governance alignment |

## Owner Approval

**Status:** APPROVED — Product Direction and Initial Architecture.

**Approved by:** Project Owner  
**Approval date:** 2026-11-05

Approval confirms the overall product direction and architectural principles described here. It does not automatically approve every detailed package, domain, database, API, or implementation design. Those remain subject to their respective reviews and decisions.
