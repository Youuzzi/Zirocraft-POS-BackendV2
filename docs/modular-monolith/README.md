# POS Modular Monolith — Engineering Documentation

**Status:** ACTIVE WORKSPACE — documentation consolidation in progress  
**Purpose:** Single navigation point for the engineering foundation used to build the new ZiroCraft POS backend under `com.zirocraft.pos`.

This directory is the canonical home for documentation that directly governs the new Modular Monolith. It is being populated by reviewing and consolidating the existing architecture, governance, and rebuild documents. The existence of a document here does not promote a proposal to an approved decision or claim that a feature is implemented.

## Start here

- [Module Structure and Package Boundaries](01_MODULE_STRUCTURE_AND_BOUNDARIES.md) — current implementation-facing blueprint for the new `com.zirocraft.pos` Modular Monolith.
- [Legacy-to-Modular-Monolith Migration Decisions](02_LEGACY_MIGRATION_DECISIONS.md) — evidence-based migration ledger and completed migration slices.
- [Internal Module Contract Foundation](02_INTERNAL_MODULE_CONTRACT_FOUNDATION.md) — proposed rules for module APIs, commands, queries, events, dependency direction, and contract tests.
- [Official Engineering Standards Alignment](../rebuild/15_OFFICIAL_ENGINEERING_STANDARDS_ALIGNMENT.md) — official engineering references tailored to POS; no blanket adoption or compliance certification.
- [Target Backend Package Structure](../architecture/02_TARGET_PACKAGE_STRUCTURE.md) — reconciled architecture proposal and historical package-name decision record.
- [New Modular Monolith Package Blueprint](../architecture/16_NEW_MODULAR_MONOLITH_PACKAGE_BLUEPRINT.md) — initial new-namespace blueprint.

## Current implemented Core slices

- `core.catalog`: catalog content-sanitization port/OWASP adapter plus CategoryName and CatalogItemName domain primitives.
- `core.media`: evidence-backed image upload size/content-type policy plus an application-owned content-detection port and Apache Tika infrastructure adapter. No media use case, storage adapter, transport integration, tenant/store ownership, or secured delivery is implemented.

## Product and architecture invariants

1. ZiroCraft POS is an independent product with its own backend, database, tenant identity, authorization, inventory ownership, and business workflows.
2. ZiroCraft WMS is a separate, independent product. Neither product depends on the other. Any future integration must be optional, contract-driven, and separately approved.
3. POS owns outlet/store inventory. POS sales must never directly mutate WMS warehouse inventory.
4. The initial backend architecture is a Modular Monolith, not microservices.
5. New production code belongs under `com.zirocraft.pos`. It must not depend on `com.zirocraft.billingsoftware`.
6. The Central Platform operator control plane is separate from POS tenant-facing platform capabilities.
7. Open Architecture Decisions remain open until explicitly resolved by the product owner.
8. Documentation status and implementation status must be explicit: PROPOSED, APPROVED, IMPLEMENTED, and VERIFIED are not interchangeable.

## Authoritative document sources during consolidation

The following existing documents remain authoritative for their stated scope until their content is consolidated here and the Document Registry is updated:

### Product and architecture
- [Master Architecture & Product Direction](../architecture/00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md)
- [Architecture Constitution](../architecture/01_ARCHITECTURE_CONSTITUTION.md)
- [Target Package Structure](../architecture/02_TARGET_PACKAGE_STRUCTURE.md)
- [Domain Catalog and Boundaries](../architecture/03_DOMAIN_CATALOG_AND_BOUNDARIES.md)
- [Dependency and Integration Rules](../architecture/04_DEPENDENCY_AND_INTEGRATION_RULES.md)
- [Database and Migration Strategy](../architecture/05_DATABASE_AND_MIGRATION_STRATEGY.md)
- [API Contract Strategy](../architecture/06_API_CONTRACT_STRATEGY.md)
- [Frontend Architecture and Integration](../architecture/08_FRONTEND_ARCHITECTURE_AND_INTEGRATION.md)
- [Operational Lifecycle](../architecture/10_OPERATIONAL_LIFECYCLE_SPECIFICATION.md)
- [Security Architecture](../architecture/11_SECURITY_ARCHITECTURE_AND_IMPLEMENTATION_BASELINE.md)
- [POS/WMS Product Independence](../architecture/12_ZIROCRAFT_PRODUCT_ECOSYSTEM_AND_POS_INDEPENDENCE.md)
- [POS/WMS Integration Readiness](../architecture/13_POS_WMS_INTEGRATION_READINESS_AND_ARCHITECTURE_PLAN.md)
- [Strategic Rebuild Charter](../architecture/15_STRATEGIC_REBUILD_AND_NEW_CODEBASE.md)
- [Modular Monolith Package Blueprint](../architecture/16_NEW_MODULAR_MONOLITH_PACKAGE_BLUEPRINT.md)

### Governance
- [Document Registry](../governance/DOCUMENT_REGISTRY.md)
- [Architecture Decision Log](../governance/ARCHITECTURE_DECISION_LOG.md)
- [Open Architecture Decisions](../governance/OPEN_ARCHITECTURE_DECISIONS.md)
- [AI Implementation Authority](../governance/AI_IMPLEMENTATION_AUTHORITY.md)

### Rebuild discovery and verification
- [Rebuild audit index](../rebuild/README.md)
- [Legacy Domain Reuse and Redesign Audit](../rebuild/01_LEGACY_DOMAIN_REUSE_AND_REDESIGN_AUDIT.md)
- [Domain Ownership and Dependency Map](../rebuild/02_DOMAIN_OWNERSHIP_CONTRACT_AND_DEPENDENCY_MAP.md)
- [Security and Financial Integrity Threat Matrix](../rebuild/03_SECURITY_AND_FINANCIAL_INTEGRITY_THREAT_MATRIX.md)
- [Vertical Workflow and Domain Boundary Map](../rebuild/04_POS_VERTICAL_WORKFLOW_AND_DOMAIN_BOUNDARY_MAP.md)
- [V9 Database Ownership Audit](../rebuild/05_V9_DATABASE_TABLE_OWNERSHIP_AUDIT.md)
- [CI Quality and Security Strategy](../rebuild/06_CI_QUALITY_AND_SECURITY_STRATEGY.md)
- [V9 Source-to-Domain Traceability](../rebuild/07_V9_SOURCE_TO_DOMAIN_TRACEABILITY.md)
- [Workflow State and Failure Specification](../rebuild/08_POS_WORKFLOW_STATE_AND_FAILURE_SPECIFICATION.md)
- [Verification Architecture and Test Matrix](../rebuild/09_VERIFICATION_ARCHITECTURE_AND_TEST_MATRIX.md)

## Required engineering specifications to complete

The foundation is not considered complete until the following are documented, reviewed, and linked to implementation evidence:

| Area | Required specification | Current state |
|---|---|---|
| Product | Vision, release scope, personas, feature catalogue, non-functional requirements | Partially covered; needs consolidation |
| Architecture | System context, module ownership, dependency rules, ADRs, runtime composition | Blueprint exists; detailed contracts remain |
| API | REST conventions, resource model, OpenAPI, error contract, pagination, idempotency, versioning | Strategy exists; endpoint contracts incomplete |
| Identity | Account lifecycle, authentication, sessions, credentials, recovery, MFA/risk policy | Audit/design inputs only |
| Authorization | Role/permission model, policy evaluation, tenant/store scope, support access boundaries | OAD-gated; not final |
| Data | ERD, data dictionary, ownership, constraints, indexes, migration and rollback policy | V9 audit exists; new schema not finalized |
| Business workflows | Order, payment, pricing, inventory, cash, shift, fulfillment, kitchen | Proposed state/failure models; OAD-gated |
| Security | Threat model, control catalogue, secure defaults, abuse cases, audit events | Threat matrix exists; implementation controls incomplete |
| Integration | WebSocket/STOMP, events, outbox, external providers, POS/WMS boundary | Design inputs only |
| Quality | Unit, integration, contract, E2E, security, performance and resilience tests | Strategy and matrix exist; execution evidence incomplete |
| CI/CD | Build, static analysis, dependency, secret, code, container and API scanning; release gates | Workflows configured; runtime-dependent scans remain staged |
| Operations | Configuration, deployment, secrets, observability, backup/restore, DR, incident response | Incomplete |
| Delivery plan | Module sequencing, dependencies, parallel workstreams, milestones and exit criteria | High-level roadmap exists; detailed plan required |

## Legacy cleanup policy — owner authorized, execution staged

The product owner has authorized removal of irrelevant legacy source and documentation, and consolidation of still-relevant material into this Modular Monolith documentation home.

This authorization is executed safely in stages:

1. Inventory legacy source, tests, configuration, database assets, docs, and runtime references.
2. Classify each item as **replace**, **retain as verified business reference**, **migrate/adapt**, or **delete as obsolete**.
3. Move useful business knowledge and verified requirements into new-domain specifications. Do not copy unsafe legacy implementation merely to preserve behavior.
4. Replace the legacy runtime entry point, component scanning, configuration, build metadata, and required capabilities with the new application.
5. Verify new-module behavior, migration strategy, security boundaries, and rollback/cutover readiness.
6. Delete obsolete legacy source, tests, resources, and documentation in bounded commits, with CI evidence.
7. Remove temporary compatibility or archive material only after confirming no remaining references.

**Important current constraint:** the Maven artifact and packaged default entry point remain legacy, but a separate `com.zirocraft.pos.bootstrap.PosApplication` now exists and explicitly scans only the new namespace. It has a context smoke test using H2 and a dedicated `pos` runtime profile configured with separate `POS_DB_*` variables and Hibernate `validate` mode. This does not yet constitute production readiness: persistence modules, API contracts, authentication/authorization, migrations, and business workflows remain to be built. Deleting legacy before replacing the packaged default runtime would still break the existing artifact. Therefore, source deletion is authorized but gated on replacement readiness; this is sequencing, not a reversal of the owner's cleanup decision.

No change to `main`, PR merge, production cutover, or irreversible external data operation is implied by this branch-level work.

## Verified legacy cleanup already applied

- Removed `src/main/java/com/zirocraft/billingsoftware/config/TenantConfig.java` after repository-wide code search confirmed there were no production or test callers. The legacy `StoreContext` remains untouched; this deletion removes only an unused duplicate ThreadLocal holder.

## Current Phase 1 inventory evidence

- [Backend Source File Inventory — Phase 1 Initial Baseline](../rebuild/35_BACKEND_SOURCE_FILE_INVENTORY_PHASE1.md) — inventories all production Java source paths, legacy/new namespace split, test paths, runtime resources, and provisional file dispositions. This is a partial working inventory; source-level dependency tracing and Phase 1 exit criteria remain open.
- [Runtime-Critical Legacy Dependency and Execution Trace](../rebuild/36_RUNTIME_CRITICAL_LEGACY_DEPENDENCY_AND_EXECUTION_TRACE.md) — records focused dependency edges and execution concerns for authentication, tenant/store context, order, pricing, inventory, persistence locking, asynchronous audit, and scheduled shift processing; partial Phase 1 evidence only.
- [V9 Entity-to-Schema Conformance Review](../rebuild/37_V9_ENTITY_TO_SCHEMA_CONFORMANCE_REVIEW.md) — compares 20 legacy entity mappings with V9 DDL and records actor-membership FK mismatches, soft-delete/idempotency risks, and schema-only tables; partial Phase 1 evidence only.
- [Phase 1 Repository, Tenant Scope, and Background Execution Audit](../rebuild/38_PHASE1_REPOSITORY_TENANT_AND_BACKGROUND_EXECUTION_AUDIT.md) — maps selected repository query call sites, HTTP tenant-filter/session scope, async and scheduled execution, public upload exposure, and upload storage/resource path consistency; partial Phase 1 evidence only.
- [Phase 1 Identity, Session, Platform, and System-Scoped Repository Audit](../rebuild/39_PHASE1_IDENTITY_PLATFORM_AND_SYSTEM_REPOSITORY_AUDIT.md) — traces session and refresh-token persistence, platform membership/permission/audit repository usage, system-scoped Store and Tenant repository coverage, and targeted direct-SQL access search; partial evidence only.
- [Phase 1 Runtime Configuration, Resource, and Packaging Audit](../rebuild/40_PHASE1_RUNTIME_CONFIGURATION_RESOURCE_AND_PACKAGING_AUDIT.md) — records legacy versus POS profile behavior, packaged default entry point, tracked static media, and missing packaged-runtime verification; partial evidence only.
- [Phase 1 Transaction, Concurrency, and Lock-Boundary Audit](../rebuild/41_PHASE1_TRANSACTION_CONCURRENCY_AND_LOCK_BOUNDARY_AUDIT.md) — traces order numbering/idempotency races, multi-item lock ordering, shift serialization, stock-ledger transaction boundaries, and missing concurrent/fault-injection tests; partial evidence only, no runtime or schema remediation approved.

- [POS Media Storage and Delivery Boundary Audit](../rebuild/43_POS_MEDIA_STORAGE_AND_DELIVERY_BOUNDARY_AUDIT.md) — traces legacy upload consumers, public delivery, writer/reader path mismatch, non-atomic lifecycle, and unverified deployment persistence; read-only audit, no policy or runtime change approved.

## Documentation governance

- Update this index whenever canonical documents are added, moved, superseded, or retired.
- Update `docs/governance/DOCUMENT_REGISTRY.md` in the same documentation change set.
- Keep old paths as explicit migration notices only when needed to prevent broken references; remove duplicate content after canonical content is verified.
- Every module specification must define ownership, dependencies, API, authorization, tenant/store scope, data, transaction boundaries, failure handling, audit, tests, and acceptance criteria.
- Never mark a design VERIFIED without source and test evidence.
