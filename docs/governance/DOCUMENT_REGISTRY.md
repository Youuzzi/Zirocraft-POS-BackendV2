# ZiroPOS Document Registry

**Document ID:** ZP-GOV-DOC-REG-001
**Version:** 9.29
**Status:** ACTIVE — authoritative document identity and inventory register
**Last updated:** 2026-12-23
**POS runtime packaging and launch verification:** PR #68–#71 merged; PR #70 launches the packaged POS JAR against disposable MySQL and PR #71 verifies startup without legacy environment variables. PR #75/#77 dependency work is recorded separately. PR #84 merged at `592b1340f7c6c436d95eb1a7aa9ad39cc131f0c7`; PR #85 reconciled runtime/boundary evidence. PR #86 extracts the legacy image upload validation policy into `core.media.domain`; PR #96 adds focused service-level transaction failure tests; the subsequent Spring/MySQL/HTTP integration slice adds end-to-end category lifecycle and public-route evidence while storage policy and consumer cutover remain deferred.
**Authority:** Repository-wide document identity, canonical path, category, version, and recorded status.

---

## 1. Purpose and authority

This registry is the authoritative inventory for controlled ZiroPOS documentation and supporting documentation artifacts in this repository.

It establishes:
- the stable identity assigned to each controlled document;
- the canonical repository path;
- the document category and recorded version;
- the status explicitly stated by the source document, or the absence of an explicit status;
- the distinction between active, historical, migration-notice, navigation, and supporting artifacts.

The registry does not approve a document, change an owner decision, promote a proposal, or establish implementation evidence. The source document remains authoritative for its substantive content and approval status. This registry is authoritative only for document identity and inventory metadata.

A filename or path is not a document ID. Renaming a file does not change its ID. IDs are permanent and must not be reused.

## 2. Document ID grammar

### 2.1 Architecture documents

`ZP-ARCH-NNN`

Examples: `ZP-ARCH-000`, `ZP-ARCH-010`.

### 2.2 Governance documents

`ZP-GOV-CATEGORY[-SUBTYPE]-NNN`

- `CATEGORY` is a required uppercase category token.
- `SUBTYPE` is one optional uppercase token used to distinguish a register or specialized subtype.
- `NNN` is a three-digit sequence.

Examples:
- `ZP-GOV-AI-001`
- `ZP-GOV-ADR-REG-001`
- `ZP-GOV-OAD-REG-001`
- `ZP-GOV-MTX-001`
- `ZP-GOV-VAL-001`
- `ZP-GOV-DOC-REG-001`

This grammar intentionally allows at most one optional subtype token. New categories or subtypes must be recorded here before use.

### 2.3 Rebuild discovery documents

`ZP-REBUILD-NNN`

Used for controlled discovery, audit, and design artifacts that support the isolated rebuild but are not architecture or governance policy documents. These artifacts must state their proposal/discovery status and must not imply implementation approval.

### 2.4 ID lifecycle

- IDs are unique across all active controlled documents.
- An assigned ID is never reassigned, including after retirement or deletion.
- A historical document retains its original ID; do not normalize historical IDs silently.
- Version changes do not create a new document ID.
- A path change does not create a new document ID.
- Supporting artifacts that are not controlled documents may be registered without an ID; this is explicit and does not imply an omitted ID assignment.

## 3. Active architecture documents

| Document ID | Title | Canonical path | Version | Recorded status |
|---|---|---|---|---|
| ZP-ARCH-000 | Master Architecture & Product Direction | `docs/architecture/00_ZIROPOS_MASTER_ARCHITECTURE_PLAN.md` | 1.4 | APPROVED — Product Direction and Initial Architecture |
| ZP-ARCH-001 | Architecture Principles and Constitution | `docs/architecture/01_ARCHITECTURE_CONSTITUTION.md` | 1.1 | APPROVED — Owner-approved architecture constitution |
| ZP-ARCH-002 | Target Backend Package Structure | `docs/architecture/02_TARGET_PACKAGE_STRUCTURE.md` | 1.3 | PROPOSED — Package blueprint pending full owner approval |
| ZP-ARCH-003 | Domain Catalog and Boundaries | `docs/architecture/03_DOMAIN_CATALOG_AND_BOUNDARIES.md` | 1.8 | PROPOSED — Partial owner decisions recorded; full domain catalog pending owner review |
| ZP-ARCH-004 | Dependency and Integration Rules | `docs/architecture/04_DEPENDENCY_AND_INTEGRATION_RULES.md` | Not declared in source | PROPOSED — Enforce after module boundaries are approved |
| ZP-ARCH-005 | Database and Migration Strategy | `docs/architecture/05_DATABASE_AND_MIGRATION_STRATEGY.md` | Not declared in source | PROPOSED — V9 baseline owner-confirmed; deployment parity and upgrade path remain unverified |
| ZP-ARCH-006 | API Contract Strategy & Implementation Specification | `docs/architecture/06_API_CONTRACT_STRATEGY.md` | 1.6 | PROPOSED — standards-based API baseline with legacy source audit evidence; target contracts and OADs remain open |
| ZP-ARCH-007 | Final Backend Refactor Roadmap | `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` | 1.2 | APPROVED — PRIMARY IMPLEMENTATION ROADMAP |
| ZP-ARCH-008 | Frontend Architecture and Backend Integration | `docs/architecture/08_FRONTEND_ARCHITECTURE_AND_INTEGRATION.md` | Not declared in source | PROPOSED — Current frontend implementation requires review |
| ZP-ARCH-009 | Verification and Quality Matrix | `docs/architecture/09_VERIFICATION_AND_QUALITY_MATRIX.md` | Not declared in source | PROPOSED — Tailor test execution to repository and implementation |
| ZP-ARCH-010 | Operational Lifecycle Specification | `docs/architecture/10_OPERATIONAL_LIFECYCLE_SPECIFICATION.md` | 0.7 | PROPOSED — Owner-approved design direction recorded; detailed lifecycle rules pending review and approval |
| ZP-ARCH-011 | Security Architecture & Implementation Baseline | `docs/architecture/11_SECURITY_ARCHITECTURE_AND_IMPLEMENTATION_BASELINE.md` | 0.2 | PROPOSED — Owner review required; implementation baseline candidate |
| ZP-ARCH-012 | ZiroCraft Product Ecosystem & ZiroPOS Independence | `docs/architecture/12_ZIROCRAFT_PRODUCT_ECOSYSTEM_AND_POS_INDEPENDENCE.md` | 1.0 | APPROVED — Product Ecosystem Principles and POS Independence |
| ZP-ARCH-013 | POS–WMS Integration Readiness & Architecture Plan | `docs/architecture/13_POS_WMS_INTEGRATION_READINESS_AND_ARCHITECTURE_PLAN.md` | 0.1 | PROPOSED — Future architecture plan; implementation not authorized |
| ZP-ARCH-014 | Central Platform Internal Operator Roles and Authority Boundaries | `docs/architecture/14_CENTRAL_PLATFORM_INTERNAL_ROLES.md` | 1.0 | DOCUMENTED — TARGET ARCHITECTURE; implementation not authorized |
| ZP-ARCH-015 | ZiroPOS Strategic Rebuild Charter | `docs/architecture/15_STRATEGIC_REBUILD_AND_NEW_CODEBASE.md` | 1.1 | APPROVED — Owner-approved rebuild execution direction |
| ZP-ARCH-016 | ZiroPOS New Modular Monolith Package Blueprint | `docs/architecture/16_NEW_MODULAR_MONOLITH_PACKAGE_BLUEPRINT.md` | 0.4 | PROPOSED — Initial implementation blueprint, updated with isolated POS runtime entry point |

## 4. Active governance documents

| Document ID | Title | Canonical path | Version | Recorded status |
|---|---|---|---|---|
| ZP-GOV-AI-001 | AI Implementation Authority | `docs/governance/AI_IMPLEMENTATION_AUTHORITY.md` | 1.2 | ACTIVE — owner-approved policy; governance facts synchronized 2026-11-06 |
| ZP-GOV-ADR-REG-001 | Architecture Decision Log | `docs/governance/ARCHITECTURE_DECISION_LOG.md` | Not declared in source | ACTIVE DRAFT REGISTER — individual ADR statuses remain authoritative within the register |
| ZP-GOV-OAD-REG-001 | Open Architecture Decisions | `docs/governance/OPEN_ARCHITECTURE_DECISIONS.md` | Not declared in source | OPEN REGISTER — individual OAD statuses remain authoritative within the register |
| ZP-GOV-MTX-001 | Architecture Decision Traceability Matrix | `docs/governance/ARCHITECTURE_DECISION_TRACEABILITY_MATRIX.md` | 1.8 | Maintained governance matrix; semantic links and known gaps documented; no separate owner-approval status declared |
| ZP-GOV-MTX-002 | Phase Dependency Matrix | `docs/governance/PHASE_DEPENDENCY_MATRIX.md` | 1.2-draft | HISTORICAL / ARCHIVAL dependency analysis of superseded draft; not an active roadmap prerequisite or gate authority |
| ZP-GOV-MTX-003 | Phase Acceptance Evidence Matrix | `docs/governance/PHASE_ACCEPTANCE_EVIDENCE_MATRIX.md` | Historical v1.2-draft | HISTORICAL / ARCHIVAL record of 140 legacy criteria and evidence annotations; not a current baseline, backlog, or acceptance authority |
| ZP-GOV-MTX-004 | Legacy-to-New Roadmap Preservation Matrix | `docs/governance/LEGACY_TO_NEW_ROADMAP_PRESERVATION_MATRIX.md` | 1.6 | Historical requirement-transition traceability record; phase/evidence references are archival annotations, not active gates or acceptance authority |
| ZP-GOV-MTX-005 | Roadmap Governance Reconciliation Record | `docs/governance/ROADMAP_GOVERNANCE_RECONCILIATION_RECORD.md` | 0.5 | CLOSED / HISTORICAL — Owner disposition R-01 through R-05 recorded; legacy CG/AC records remain archival only |
| ZP-GOV-DOC-REG-001 | Document Registry | `docs/governance/DOCUMENT_REGISTRY.md` | 3.1 | ACTIVE — authoritative document identity and inventory register |
| ZP-GOV-VAL-001 | Documentation Consolidation Validation Report | `docs/governance/DOCUMENTATION_CONSOLIDATION_VALIDATION_REPORT.md` | 2.9 | FINAL — PACKAGE A ACCEPTED (Governance & Document Consistency scope) |

## 5. Historical and migration artifacts

| Title | Path | ID treatment | Recorded status / treatment |
|---|---|---|---|
| Historical roadmap v1.2 draft | `docs/governance/07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md` | Preserve historical ID `ZP-ARCH-007-v1.2-draft` as a documented historical exception; do not normalize or reuse | HISTORICAL DRAFT — SUPERSEDED AS IMPLEMENTATION AUTHORITY |
| Historical roadmap | `docs/architecture/🔒 FINAL BACKEND REFACTOR ROADMAP.md` | No formal document ID declared | HISTORICAL / SUPERSEDED AS PRIMARY; retained for traceability |
| Historical documentation validation report | `docs/governance/FINAL_DOCUMENTATION_VALIDATION_REPORT.md` | No formal document ID declared | Historical v1.2 snapshot; retained unchanged for traceability |
| ADR migration notice | `docs/architecture/decisions/ARCHITECTURE_DECISION_LOG.md` | No formal document ID; migration notice only | Legacy path; not an active decision register |
| OAD migration notice | `docs/architecture/decisions/OPEN_ARCHITECTURE_DECISIONS.md` | No formal document ID; migration notice only | Legacy path; not an active decision register |

## 6. Rebuild discovery and design artifacts

| Document ID | Title | Canonical path | Version | Recorded status |
|---|---|---|---|---|
| ZP-REBUILD-001 | Legacy POS Domain Reuse and Redesign Audit | `docs/rebuild/01_LEGACY_DOMAIN_REUSE_AND_REDESIGN_AUDIT.md` | 1.0 | READ-ONLY DISCOVERY — not implementation approval |
| ZP-REBUILD-002 | Domain Ownership, Contract, and Dependency Map | `docs/rebuild/02_DOMAIN_OWNERSHIP_CONTRACT_AND_DEPENDENCY_MAP.md` | 1.1 | PROPOSED DESIGN MAP — cross-linked to internal module contract standard; not implementation approval |
| ZP-REBUILD-003 | Security and Financial Integrity Threat Matrix | `docs/rebuild/03_SECURITY_AND_FINANCIAL_INTEGRITY_THREAT_MATRIX.md` | 1.2 | PROPOSED DESIGN / TEST INPUT — OWASP mapping and evidence gates added; not implementation approval |
| ZP-REBUILD-004 | POS Vertical Workflow and Domain Boundary Map | `docs/rebuild/04_POS_VERTICAL_WORKFLOW_AND_DOMAIN_BOUNDARY_MAP.md` | 1.0 | PROPOSED DISCOVERY MAP — not product scope or implementation approval |
| ZP-REBUILD-005 | V9 Database Table Ownership and Mapping Audit | `docs/rebuild/05_V9_DATABASE_TABLE_OWNERSHIP_AUDIT.md` | 1.1 | READ-ONLY BASELINE MAPPING — MySQL/Flyway acceptance criteria added; ownership proposals not accepted |
| ZP-REBUILD-006 | CI, Quality, and Security Strategy | `docs/rebuild/06_CI_QUALITY_AND_SECURITY_STRATEGY.md` | 1.3 | APPROVED TOOLING DIRECTION — scanner workflows, optional Maven quality profile, and successful-scan-only Dependency-Check cache established; enforcement thresholds require evidence |
| ZP-REBUILD-007 | V9 Source-to-Domain Traceability | `docs/rebuild/07_V9_SOURCE_TO_DOMAIN_TRACEABILITY.md` | 1.0 | READ-ONLY SOURCE TRACE — not implementation or ownership approval |
| ZP-REBUILD-008 | POS Workflow State and Failure Specification | `docs/rebuild/08_POS_WORKFLOW_STATE_AND_FAILURE_SPECIFICATION.md` | 1.0 | PROPOSED DISCOVERY / TEST INPUT — OADs remain open |
| ZP-REBUILD-009 | Verification Architecture and Test Matrix | `docs/rebuild/09_VERIFICATION_ARCHITECTURE_AND_TEST_MATRIX.md` | 1.2 | PROPOSED VERIFICATION DESIGN — standards traceability and evidence gates added; not a certification |
| ZP-REBUILD-010 | Modular Monolith Module Structure and Package Boundaries | `docs/modular-monolith/01_MODULE_STRUCTURE_AND_BOUNDARIES.md` | 1.0 | PROPOSED ENGINEERING BLUEPRINT — implementation-facing package boundaries; OADs remain authoritative |
| ZP-REBUILD-011 | Modular Monolith Internal Module Contract Foundation | `docs/modular-monolith/02_INTERNAL_MODULE_CONTRACT_FOUNDATION.md` | 1.0 | PROPOSED INTERNAL CONTRACT STANDARD — implementation and architecture tests pending |
| ZP-REBUILD-012 | OAD-001 Tenant/Store Decision Brief | `docs/rebuild/10_OAD_001_TENANT_STORE_DECISION_BRIEF.md` | 1.0 | PROPOSED DECISION BRIEF — Option B recommended for owner review; OAD-001 remains OPEN |
| ZP-REBUILD-013 | OAD-004 Role Assignment Scope Decision Brief | `docs/rebuild/11_OAD_004_ROLE_ASSIGNMENT_SCOPE_DECISION_BRIEF.md` | 1.0 | PROPOSED DECISION BRIEF — Option C recommended for owner review; OAD-004 remains OPEN |
| ZP-REBUILD-014 | OAD-024 Administrative Role Assignment and Least Privilege Decision Brief | `docs/rebuild/12_OAD_024_ADMIN_ROLE_GOVERNANCE_DECISION_BRIEF.md` | 1.0 | PROPOSED DECISION BRIEF — Option A with lifecycle and scope guardrails recommended; OAD-024 remains OPEN |
| ZP-REBUILD-015 | POS Role Catalogue and Permission Vocabulary Proposal | `docs/rebuild/13_POS_ROLE_CATALOGUE_AND_PERMISSION_VOCABULARY.md` | 1.1 | PROPOSED DESIGN — candidate role responsibilities and permission vocabulary; no role grants or implementation approval |
| ZP-REBUILD-016 | Official Documentation Alignment and Engineering Documentation Standard | `docs/rebuild/14_OFFICIAL_DOCUMENTATION_ALIGNMENT_AND_ENGINEERING_STANDARD.md` | 1.0 | PROPOSED ENGINEERING GOVERNANCE STANDARD — maps official references to POS-specific documentation and verification practices |
| ZP-REBUILD-017 | Official Engineering Standards Alignment | `docs/rebuild/15_OFFICIAL_ENGINEERING_STANDARDS_ALIGNMENT.md` | 1.0 | PROPOSED REFERENCE BASELINE — official engineering standards tailored to POS; no blanket compliance or OAD closure |
| ZP-REBUILD-018 | OAD-002 Business Type and Vertical Scope Decision Brief | `docs/rebuild/16_OAD_002_BUSINESS_TYPE_SCOPE_DECISION_BRIEF.md` | 1.0 | PROPOSED DECISION BRIEF — Option B recommended for owner review; OAD-002 remains OPEN |
| ZP-REBUILD-019 | OAD-003 Plan and Capability Scope Decision Brief | `docs/rebuild/17_OAD_003_PLAN_AND_CAPABILITY_SCOPE_DECISION_BRIEF.md` | 1.0 | PROPOSED DECISION BRIEF — Option C recommended for owner review; OAD-003 remains OPEN |
| ZP-REBUILD-020 | OAD-020 Subscription Billing Scope Decision Brief | `docs/rebuild/18_OAD_020_SUBSCRIPTION_BILLING_SCOPE_DECISION_BRIEF.md` | 1.0 | PROPOSED DECISION BRIEF — staged billing scope recommended for owner review; OAD-020 remains OPEN |
| ZP-REBUILD-021 | Current POS Implementation Gap Register | `docs/rebuild/19_CURRENT_IMPLEMENTATION_GAP_REGISTER.md` | 3.8 | VERIFIED SOURCE-BASELINE / GAP REGISTER — no implementation or OAD approval implied |
| ZP-REBUILD-022 | Realtime Exposure and Legacy API Property Audit | `docs/rebuild/20_REALTIME_AND_SEC11_RESPONSE_PROPERTY_AUDIT.md` | 1.0 | VERIFIED SOURCE REVIEW / SECURITY GAP INVENTORY — no remediation or OAD approval implied |
| ZP-REBUILD-023 | POS Inventory Balance and Stock Ledger Source Audit | `docs/rebuild/21_INVENTORY_BALANCE_AND_LEDGER_SOURCE_AUDIT.md` | 1.0 | VERIFIED LEGACY SOURCE TRACE — no inventory policy or persistence approval implied |

## 7. Navigation and supporting documentation artifacts

The following repository artifacts are inventoried for completeness but are not assigned controlled-document IDs.

| Artifact | Path | Classification / treatment |
|---|---|---|
| Repository README | `README.md` | Project navigation and overview; no controlled-document ID |
| Architecture README | `docs/architecture/README.md` | Architecture-pack navigation; no controlled-document ID |
| Architecture changelog | `docs/architecture/CHANGELOG_v1.1.md` | Historical change record; no controlled-document ID |
| Modular Monolith documentation index | `docs/modular-monolith/README.md` | Canonical navigation home for the new Modular Monolith engineering foundation; supporting artifact, no controlled-document ID |
| Modular Monolith module structure and package boundaries | `docs/modular-monolith/01_MODULE_STRUCTURE_AND_BOUNDARIES.md` | ZP-REBUILD-010; proposed implementation-facing package blueprint for `com.zirocraft.pos` |
| GitHub Actions workflows | `.github/workflows/` | Executable CI configuration; workflow policy is documented in ZP-REBUILD-006 |
| Governance changelog | `docs/governance/CHANGELOG_v1.2.md` | Governance change record; no controlled-document ID |
| Database preflight note | `docs/database/01_DATABASE_PREFLIGHT.md` | Supporting database artifact; no controlled-document ID |
| Database freeze record | `docs/database/02_DATABASE_FREEZE.md` | Supporting database artifact; no controlled-document ID |
| Database constraint audit | `docs/database/03_DATABASE_CONSTRAINT_AUDIT.md` | Supporting database artifact; no controlled-document ID |
| Database index audit | `docs/database/04_DATABASE_INDEX_AUDIT.md` | Supporting database artifact; no controlled-document ID |

The root-level `auditdebug.md` is a large diagnostic/debug artifact, not a controlled architecture or governance document; it is excluded from the controlled-document inventory. This exclusion is a classification decision only and does not delete or alter the file.

## 8. Authority and maintenance rules

1. Use this registry to resolve document identity, canonical path, category, and inventory membership.
2. Use each source document and the canonical governance registers to determine substantive authority and approval.
3. Do not infer approval from inclusion in this registry.
4. Do not change an ADR or OAD status while correcting document identity or references.
5. Preserve historical artifacts and their historical identifiers unless the project owner explicitly authorizes a separate historical migration.
6. When adding, retiring, renaming, or reclassifying a controlled document, update this registry in the same documentation change set.
7. Keep navigation documents synchronized with this registry, but do not treat navigation documents as identity authorities.

## 9. Inventory boundary

This registry is based on a recursive repository-tree inventory of Markdown artifacts at the recorded consolidation baseline. The inventory included root documentation, architecture documents 00–10, architecture navigation/changelog files, legacy migration notices, historical roadmaps, database notes, governance registers/matrices/reports/changelog, and the repository README.

Non-Markdown assets and application source files are outside this documentation registry unless separately designated as controlled documentation. Generated/debug artifacts are classified explicitly where relevant.

---

## Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-11-06 | Initial repository-wide document identity and inventory register; establishes consistent ID grammar and preserves historical exceptions | Initial release |
| 1.1 | 2026-11-06 | Added ZP-GOV-MTX-005 reconciliation record to the controlled-document inventory | Prior revision |
| 1.2 | 2026-11-06 | Synchronized the final Package A controlled-document inventory and proposal metadata | Prior revision |
| 1.3 | 2026-11-06 | Synchronized validation report v1.6 and the final 21-ID inventory | Prior revision |
| 1.4 | 2026-11-06 | Synchronized validation report v1.7 and final validation snapshot | Superseded draft |
| 1.5 | 2026-11-06 | Clarified archival status of phase matrices and proposal version 0.2; synchronized validation report v1.8 | Superseded draft |
| 1.6 | 2026-11-06 | Synchronized proposal v0.3 and validation report v1.9; clarified archival-only phase matrix authority | Superseded draft |
| 1.7 | 2026-11-06 | Recorded closed Owner disposition R-01 through R-05; synchronized reconciliation record v0.4 and validation report v2.0 metadata | Superseded draft |
| 1.8 | 2026-11-06 | Renamed the closed reconciliation artifact and synchronized its canonical path and validation report v2.1 metadata | Active draft |
| 1.9 | 2026-11-06 | Synchronized Registry self-version and finalized archival authority descriptions for the preservation record | Superseded draft |
| 2.0 | 2026-11-06 | Synchronized Document 00 archival authority notes and Registry self-version | Superseded draft |
| 2.1 | 2026-11-06 | Synchronized the validation report v2.2 and Registry self-version | Superseded draft |
| 2.2 | 2026-11-06 | Synchronized Traceability Matrix v1.7, Preservation Matrix v1.5, and Registry self-version | Superseded draft |
| 2.3 | 2026-11-06 | Synchronized validation report v2.3 and Registry self-version | Superseded draft |
| 2.4 | 2026-11-06 | Synchronized validation report v2.4 and Registry self-version after inventory count reconciliation | Superseded draft |
| 2.5 | 2026-11-06 | Synchronized Preservation Matrix v1.6 and Registry self-version | Superseded draft |
| 2.6 | 2026-11-06 | Synchronized validation report v2.5 and Registry self-version | Superseded draft |
| 2.7 | 2026-11-06 | Synchronized Traceability Matrix v1.8, reconciliation record v0.5, validation report v2.6, and Registry self-version | Superseded draft |
| 2.8 | 2026-11-06 | Synchronized Document 00 v1.4 and Registry self-version | Superseded draft |
| 2.9 | 2026-11-06 | Synchronized Validation Report v2.7 and Registry self-version | Superseded draft |
| 3.0 | 2026-11-06 | Recorded final Package A acceptance and synchronized Registry self-version | Superseded draft |
| 3.1 | 2026-11-06 | Synchronized final Validation Report v2.9 and Registry self-version | Prior release |
| 3.2 | 2026-11-06 | Registered proposed API Contract Specification v1.0 and Security Baseline v0.1 | Superseded |
| 3.3 | 2026-11-06 | Synchronized API v1.1 and Security Baseline v0.2 after OAD traceability review | Prior release |
| 3.4 | 2026-11-30 | Registered Central Platform internal operator role architecture as ZP-ARCH-014 | Prior release |
| 3.5 | 2026-11-30 | Registered POS ecosystem and integration architecture, rebuild charter, and initial Modular Monolith blueprint | Prior release |
| 3.6 | 2026-11-30 | Renamed the new implementation namespace to `com.zirocraft.pos` and synchronized package references | Prior release |
| 3.7 | 2026-11-30 | Registered the read-only legacy domain audit and proposed domain ownership/contract map | Prior release |
| 3.8 | 2026-11-30 | Registered the security and financial integrity threat/test matrix | Prior release |
| 3.9 | 2026-11-30 | Defined the ZP-REBUILD document ID namespace for controlled rebuild discovery artifacts | Prior release |
| 4.0 | 2026-11-30 | Registered vertical workflow/domain boundary and V9 table ownership audit artifacts | Prior release |
| 4.1 | 2026-11-30 | Registered CI quality and security strategy and synchronized rebuild navigation with initial CodeQL, Gitleaks, and Trivy workflows | Prior release |
| 4.2 | 2026-11-30 | Registered source-to-domain traceability, POS workflow state/failure specification, and verification architecture; synchronized rebuild index | Prior release |
| 4.3 | 2026-11-30 | Updated CI strategy with Maven quality profile and registered the report-only quality workflow baseline | Prior release |
| 4.4 | 2026-11-30 | Registered OWASP Dependency-Check workflow and recorded corrected Maven packaging and explicit CodeQL build configuration | Prior release |
| 4.5 | 2026-11-30 | Recorded successful-scan-only Dependency-Check database caching, retry configuration, and updated rebuild navigation | Prior release |
| 4.6 | 2026-11-30 | Added the Modular Monolith engineering documentation home and recorded the staged legacy cleanup policy | Prior release |
| 4.7 | 2026-11-30 | Registered ZP-REBUILD-010, reconciled the target Java namespace to `com.zirocraft.pos`, and synchronized the implementation-facing package blueprint | Prior release |
| 4.8 | 2026-11-30 | Updated ZP-ARCH-016 and ZP-REBUILD-010 with the isolated POS bootstrap, POS-specific database profile, and H2 context smoke-test baseline | Prior release |
| 4.9 | 2026-11-30 | Registered ZP-REBUILD-011, the proposed internal module contract foundation | Prior release |
| 5.0 | 2026-11-30 | Added implementation-facing API engineering standards and synchronized ZP-ARCH-006 revision metadata | Prior release |
| 5.1 | 2026-11-30 | Expanded executable ArchUnit boundaries for domain, application, API adapters, and vertical isolation; synchronized verification matrix | Prior release |
| 5.2 | 2026-11-30 | Linked the domain ownership map to the internal module contract foundation and synchronized document metadata | Prior release |
| 5.3 | 2026-11-30 | Added a decision-ready OAD-001 tenant/store alternatives brief; no OAD closure or implementation approval | Prior release |
| 5.4 | 2026-11-30 | Registered OAD-004 role assignment scope alternatives and recommended explicit tenant/store grants; OAD remains OPEN | Prior release |
| 5.5 | 2026-11-30 | Registered OAD-024 administrative role delegation and least-privilege decision brief; OAD remains OPEN | Prior release |
| 5.6 | 2026-11-30 | Registered POS role catalogue and permission vocabulary proposal; no grants or authorization implementation approved | Prior release |
| 5.7 | 2026-12-01 | Added official documentation alignment standard and aligned module, API, security, OAD, role, and verification documents with official references | Prior release |
| 5.8 | 2026-12-01 | Registered separate official engineering standards catalogue as ZP-REBUILD-017 and corrected parallel-branch document identity collision | Prior release |
| 5.9 | 2026-12-01 | Added standards-based API, security, database/migration, and verification acceptance criteria; no blanket compliance claim or OAD closure | Active release |
| 6.0 | 2026-12-02 | Registered OAD-002 Business Type and Vertical Scope decision brief; recommendation only, no OAD closure or runtime/schema approval | Active release |
| 6.1 | 2026-12-02 | Registered OAD-003 Plan and Capability Scope decision brief; recommendation only, no OAD closure or subscription/entitlement/runtime approval | Prior release |
| 6.2 | 2026-12-02 | Registered OAD-020 Subscription Billing Scope decision brief; recommendation only, no OAD closure or billing/payment/runtime approval | Prior release |
| 6.3 | 2026-12-02 | Registered current implementation gap register based on verified main source baseline; no implementation or OAD approval implied | Prior release |
| 6.4 | 2026-12-02 | Registered runtime entry-point and store-context verification revision; packaged-JAR proof remains open | Prior release |
| 6.5 | 2026-12-02 | Registered realtime exposure and SEC-11 response-property source audit; no endpoint activation or remediation approval | Prior release |
| 6.6 | 2026-12-02 | Registered POS inventory balance and stock-ledger source audit; no source-of-truth or schema decision implied | Prior release |
| 7.0 | 2026-12-02 | Registered Employee Shift and Cash Accountability source audit and synchronized GAP-026–GAP-030 | Prior release |
| 7.1 | 2026-12-02 | Registered tenant audit, payment/settlement, refund, and financial-period finalization source audit; no OAD closure or implementation approval | Prior release |
| 7.2 | 2026-12-02 | Registered pricing/tax/discount/receipt source audit and GAP-035–GAP-038; OAD-015 remains partially resolved | Prior release |
| 7.3 | 2026-12-02 | Registered customer/loyalty/promotion/voucher source audit and GAP-039–GAP-041; new owner decisions required before implementation | Prior release |
| 7.4 | 2026-12-02 | Registered catalog/product/category/recipe source audit and GAP-042–GAP-046; OAD-013/014/030 remain open | Prior release |
| 7.5 | 2026-12-02 | Registered identity/membership/authorization source audit and GAP-047–GAP-052; OAD-001/004/024/025 remain open | Prior release |
| 7.6 | 2026-12-02 | Registered Store configuration/lifecycle/Business Calendar audit and GAP-053–GAP-057; OAD-001/002/005/006/026 remain decision gates | Prior release |
| 7.7 | 2026-12-02 | Registered terminal/POS session/device trust source audit and GAP-058–GAP-059; OAD-007 remains OPEN and GAP-052 session evidence refined | Prior release |
| 7.8 | 2026-12-02 | Registered fulfillment/Kitchen workflow authority audit and GAP-060–GAP-061; OAD-029 remains OPEN, no workflow or role policy approved | Prior release |
| 7.9 | 2026-12-02 | Registered HTTP error mapping and API versioning audit, GAP-062–GAP-063; OAD-018/OAD-028 remain OPEN | Prior release |
| 8.0 | 2026-12-03 | Registered API contract surface source audit ZP-REBUILD-035 and GAP-064–GAP-067; reconciled API strategy version and registry metadata | Active release |
| 8.1 | 2026-12-03 | Registered cross-repository frontend consumer audit ZP-REBUILD-036 and GAP-068–GAP-071; synchronized rebuild navigation | Active release |
| 8.2 | 2026-12-03 | Registered initial Phase 1 backend source-file inventory ZP-REBUILD-037; recorded all production Java/test paths and provisional dispositions without authorizing moves or deletion | Prior release |
| 8.3 | 2026-12-03 | Registered focused runtime-critical dependency and execution trace ZP-REBUILD-038; documented auth/tenant/order/inventory/async/scheduled edges as partial evidence | Prior release |
| 8.4 | 2026-12-03 | Registered V9 entity-to-schema conformance review ZP-REBUILD-039; recorded actor-membership FK mismatches and schema-only tables as partial Phase 1 evidence | Prior release |
| 8.5 | 2026-12-03 | Registered Phase 1 repository, tenant-scope, async/scheduled execution and upload-path audit ZP-REBUILD-040; synchronized the previously omitted ZP-REBUILD-039 registry row; partial evidence only | Prior release |
| 8.6 | 2026-12-03 | Registered Phase 1 identity/session/platform/system-scoped repository audit ZP-REBUILD-041; partial evidence only, no authorization or remediation approval | Prior release |
| 8.7 | 2026-12-03 | Registered Phase 1 runtime configuration, resource, and packaging audit ZP-REBUILD-042; recorded legacy profile and packaged-runtime gaps without cutover or deletion approval | Prior release |
| 8.8 | 2026-12-03 | Registered Phase 1 transaction, concurrency, and lock-boundary audit ZP-REBUILD-043; recorded order-number/idempotency races, lock-order risks, and missing concurrent/fault-injection verification without runtime or schema remediation approval | Prior release |
| 8.9 | 2026-12-03 | Updated ZP-REBUILD-042 with executable-JAR manifest guard evidence and refined GAP-001 artifact verification status; deployment profile/launch and Phase 1 exit remain open | Prior release |
| 9.0 | 2026-12-03 | Recorded profile-level plugin mainClass configuration and dual-manifest CI gate; superseded after CI proved the parent repackage execution retained legacy Start-Class | Prior revision |
| 9.1 | 2026-12-03 | Attempted Spring Boot parent-supported root/profile `start-class` properties; CI proved the POS profile still retained the legacy entry point | Prior revision |
| 9.2 | 2026-12-03 | Attempted same-ID inherited `repackage` configuration override; CI proved the POS manifest still retained the legacy entry point | Prior revision |
| 9.3 | 2026-12-03 | Isolated POS packaging with a skipped inherited execution plus a separate `pos-repackage` goal; added Central mirror for Dependency Check | Prior revision |
| 9.4 | 2026-12-03 | Applied the project-scoped Central mirror consistently to Backend CI, CodeQL, Maven Quality Reports, and Dependency Check; retained audit retries | Active release |
| 8.6 | 2026-12-03 | Registered Phase 1 identity/session, platform persistence, system-scoped repository and targeted SQL-access audit ZP-REBUILD-041; partial evidence only, no implementation or authorization approval | Active release |

| ZP-REBUILD-024 | Order Lifecycle and V9 Unmapped Table Source Audit | `docs/rebuild/22_ORDER_LIFECYCLE_AND_V9_TABLE_SOURCE_AUDIT.md` | 1.0 | READ-ONLY SOURCE AUDIT — no order, payment, approval, or schema policy approved |

| ZP-REBUILD-025 | Employee Shift and Cash Accountability Source Audit | `docs/rebuild/23_EMPLOYEE_SHIFT_AND_CASH_ACCOUNTABILITY_SOURCE_AUDIT.md` | 1.2 | READ-ONLY LEGACY SOURCE AUDIT — no shift, cash, role, or financial policy approved |
| ZP-REBUILD-026 | Audit Trail, Payment Lifecycle, and Financial Finalization Source Audit | `docs/rebuild/24_AUDIT_PAYMENT_AND_FINANCIAL_FINALIZATION_SOURCE_AUDIT.md` | 1.0 | READ-ONLY LEGACY SOURCE AUDIT — no audit, payment, refund, accounting, or schema policy approved |
| ZP-REBUILD-027 | Pricing, Tax, Discount, and Receipt Source Audit | `docs/rebuild/25_PRICING_TAX_DISCOUNT_AND_RECEIPT_SOURCE_AUDIT.md` | 1.0 | READ-ONLY LEGACY SOURCE AUDIT — no tax, currency, discount, commercial, or schema policy approved |
| ZP-REBUILD-028 | Customer, Loyalty, Promotion, and Voucher Source Audit | `docs/rebuild/26_CUSTOMER_LOYALTY_PROMOTION_AND_VOUCHER_SOURCE_AUDIT.md` | 1.0 | READ-ONLY SOURCE AUDIT — no CRM, customer identity, loyalty, promotion, voucher, or marketing policy approved |
| ZP-REBUILD-029 | Catalog, Product, Category, and Recipe Source Audit | `docs/rebuild/27_CATALOG_PRODUCT_CATEGORY_AND_RECIPE_SOURCE_AUDIT.md` | 1.0 | READ-ONLY SOURCE AUDIT — no catalog, inventory, asset, or vertical policy approved |
| ZP-REBUILD-030 | Identity, Membership, Role, and Permission Enforcement Source Audit | `docs/rebuild/28_IDENTITY_MEMBERSHIP_AND_AUTHORIZATION_SOURCE_AUDIT.md` | 1.0 | READ-ONLY LEGACY SOURCE AUDIT — no identity, membership, role, permission, MFA, or platform-access policy approved |
| ZP-REBUILD-031 | Store Configuration, Lifecycle, and Business Calendar Source Audit | `docs/rebuild/29_STORE_CONFIGURATION_LIFECYCLE_AND_BUSINESS_CALENDAR_SOURCE_AUDIT.md` | 1.0 | READ-ONLY LEGACY SOURCE AUDIT — no Store lifecycle, timezone, Business Calendar, policy registry, or reporting-date policy approved |
| ZP-REBUILD-032 | Terminal, POS Session, and Device Trust Source Audit | `docs/rebuild/30_TERMINAL_POS_SESSION_AND_DEVICE_TRUST_SOURCE_AUDIT.md` | 1.0 | READ-ONLY LEGACY SOURCE AUDIT — no terminal, device identity, session binding, or idle-lock policy approved |

| ZP-REBUILD-033 | Fulfillment and Kitchen Workflow Authority Source Audit | `docs/rebuild/31_FULFILLMENT_AND_KITCHEN_WORKFLOW_AUTHORITY_SOURCE_AUDIT.md` | 1.0 | READ-ONLY LEGACY SOURCE AUDIT — no fulfillment, Kitchen, station, override, vertical workflow, or role policy approved |

| ZP-REBUILD-034 | HTTP Error Mapping and API Versioning Source Audit | `docs/rebuild/32_HTTP_ERROR_MAPPING_AND_API_VERSIONING_SOURCE_AUDIT.md` | 1.0 | READ-ONLY LEGACY SOURCE AUDIT — no error mapping, stable code registry, RFC 9457 envelope, correlation, or version compatibility policy approved |

| ZP-REBUILD-035 | API Contract Surface Source Audit | `docs/rebuild/33_API_CONTRACT_SURFACE_SOURCE_AUDIT.md` | 1.0 | READ-ONLY LEGACY SOURCE AUDIT — no endpoint DTO, validation, pagination, OpenAPI security, or compatibility policy approved |
| ZP-REBUILD-036 | Frontend–Backend API Consumer Source Audit | `docs/rebuild/34_FRONTEND_BACKEND_API_CONSUMER_SOURCE_AUDIT.md` | 1.1 | READ-ONLY CROSS-REPOSITORY SOURCE AUDIT — no frontend/runtime remediation or API contract approval |
| ZP-REBUILD-037 | Backend Source File Inventory — Phase 1 Initial Baseline | `docs/rebuild/35_BACKEND_SOURCE_FILE_INVENTORY_PHASE1.md` | 1.0 | PHASE 1 WORKING INVENTORY — PARTIAL / NOT EXIT-ACCEPTED |
| ZP-REBUILD-038 | Runtime-Critical Legacy Dependency and Execution Trace | `docs/rebuild/36_RUNTIME_CRITICAL_LEGACY_DEPENDENCY_AND_EXECUTION_TRACE.md` | 1.1 | PHASE 1 WORKING TRACE — PARTIAL / NOT EXIT-ACCEPTED |
| ZP-REBUILD-039 | V9 Entity-to-Schema Conformance Review | `docs/rebuild/37_V9_ENTITY_TO_SCHEMA_CONFORMANCE_REVIEW.md` | 1.0 | PHASE 1 WORKING REVIEW — PARTIAL / NOT EXIT-ACCEPTED |
| ZP-REBUILD-040 | Phase 1 Repository, Tenant Scope, and Background Execution Audit | `docs/rebuild/38_PHASE1_REPOSITORY_TENANT_AND_BACKGROUND_EXECUTION_AUDIT.md` | 1.0 | PHASE 1 WORKING AUDIT — PARTIAL / NOT EXIT-ACCEPTED |
| ZP-REBUILD-041 | Phase 1 Identity, Session, Platform, and System-Scoped Repository Audit | `docs/rebuild/39_PHASE1_IDENTITY_PLATFORM_AND_SYSTEM_REPOSITORY_AUDIT.md` | 1.0 | PHASE 1 WORKING AUDIT — PARTIAL / NOT EXIT-ACCEPTED |
| ZP-REBUILD-042 | Phase 1 Runtime Configuration, Resource, and Packaging Audit | `docs/rebuild/40_PHASE1_RUNTIME_CONFIGURATION_RESOURCE_AND_PACKAGING_AUDIT.md` | 2.2 | PHASE 1 WORKING AUDIT — PARTIAL / NOT EXIT-ACCEPTED |
| ZP-REBUILD-043 | Phase 1 Transaction, Concurrency, and Lock-Boundary Audit | `docs/rebuild/41_PHASE1_TRANSACTION_CONCURRENCY_AND_LOCK_BOUNDARY_AUDIT.md` | 1.0 | PHASE 1 WORKING AUDIT — PARTIAL / NOT EXIT-ACCEPTED |
| ZP-REBUILD-044 | POS Media Storage and Delivery Boundary Audit | `docs/rebuild/43_POS_MEDIA_STORAGE_AND_DELIVERY_BOUNDARY_AUDIT.md` | 1.9 | READ-ONLY LEGACY SOURCE AND FRONTEND CONTRACT AUDIT — no storage, visibility, retention, or delivery policy approved |
| ZP-REBUILD-045 | POS Media Policy and Storage Boundary Decision Brief | `docs/rebuild/44_POS_MEDIA_POLICY_AND_STORAGE_BOUNDARY_DECISION_BRIEF.md` | 1.2 | DECISION BRIEF — recommendation only; tracked asset inventory and persistence-reference boundaries added, no owner decision or implementation approval |


| 9.5 | 2026-12-03 | Recorded PR #68 post-merge six-workflow success and POS profile datasource/validate-mode smoke-test hardening | Prior revision |
| 9.6 | 2026-12-03 | Recorded PR #69 six-workflow success and the PR #70 packaged POS executable-JAR launch verification; synchronized ZP-REBUILD-042 v1.9 | Prior revision |
| 9.7 | 2026-12-03 | Recorded PR #70 runtime launch and dependency-scan evidence; synchronized ZP-REBUILD-042 v2.0 and PR #71 runtime environment isolation test | Prior revision |
| 9.8 | 2026-12-03 | Recorded PR #71 merge and six-workflow post-merge success; synchronized ZP-REBUILD-042 v2.1 with the exact merge-commit Dependency-Check report and applicability boundary | Prior revision |
| 9.9 | 2026-12-03 | Recorded PR #75 dependency-tree evidence and PR #77 verified Guava/Commons Lang remediation; synchronized ZP-REBUILD-042 v2.2 and the Spring Boot 4.2 compatibility-spike follow-up | Prior revision |
| 9.10 | 2026-12-04 | Expanded ArchUnit dependency enforcement for domain/application separation and infrastructure/bootstrap isolation; documented the executable boundary baseline | Prior revision |
| 9.11 | 2026-12-04 | Recorded PR #84 merge and eight passing exact-head checks; reconciled the gap register with verified packaged POS JAR launch evidence and retained production cutover as OPEN | Prior revision |
| 9.12 | 2026-12-04 | Recorded the image upload validation policy extraction and its explicit boundary; synchronized the migration ledger and GAP-072 | Prior revision |
| 9.13 | 2026-12-04 | Recorded the media content-detection port and Apache Tika adapter; synchronized the migration ledger and post-PR-87 gap baseline | Prior revision |
| 9.14 | 2026-12-04 | Recorded PR #88 merge and exact-head six-workflow success; reconciled the implementation gap register baseline to the merge commit | Prior revision |
| 9.15 | 2026-12-04 | Registered ZP-REBUILD-044 media storage/delivery audit and synchronized GAP-072 with consumer, access, path-consistency, and lifecycle evidence | Prior revision |
| 9.16 | 2026-12-04 | Registered ZP-REBUILD-045 decision brief recommending explicit hybrid media classes and ownership/delivery/lifecycle gates; recommendation remains unapproved | Prior revision |
| 9.17 | 2026-12-04 | Recorded shared upload-directory resolution for writer/static delivery, focused relative/absolute path tests, and UP-01 remediation; media visibility, authorization, lifecycle, and durability gaps remain open | Prior revision |
| 9.18 | 2026-12-04 | Recorded transaction-aware rollback cleanup and after-commit deletion callbacks for legacy item/category media, with focused callback tests; durable reconciliation and crash recovery remain open | Prior revision |
| 9.19 | 2026-12-04 | Recorded partial-upload cleanup, idempotent missing-file deletion, and observable best-effort callback cleanup failures; durable retry/reconciliation remains open | Prior revision |
| 9.20 | 2026-12-04 | Recorded focused service-level media transaction failure-ordering tests; HTTP/database integration and durable reconciliation remain open | Prior revision |
| 9.21 | 2026-12-05 | Recorded Spring/MySQL 8.4 transaction integration and live HTTP media delivery tests; scope remains legacy category lifecycle and public route, with durable reconciliation and policy decisions still open | Prior revision |
| 9.22 | 2026-12-05 | Added real MySQL transaction integration for item-image replacement rollback and after-commit cleanup; category lifecycle and HTTP delivery coverage retained, while media policy and durable reconciliation remain open | Prior revision |
| 9.23 | 2026-12-05 | Added real MySQL integration proving failed item creation rolls back the database insert and removes the new upload; item replacement and category lifecycle evidence retained | Prior revision |
| 9.24 | 2026-12-05 | Recorded source evidence that legacy item soft-delete retains its image reference and does not delete the file; retention/restore policy remains unresolved | Prior revision |
| 9.25 | 2026-12-10 | Reconciled ZP-REBUILD-045 with the merged shared path resolver, transaction-aware best-effort cleanup, Spring/MySQL/HTTP integration coverage, and item soft-delete retention evidence; all media policy and ownership decisions remain OPEN | Prior revision |
| 9.26 | 2026-12-10 | Added tracked-media inventory (8 paths / 3 distinct blobs), legacy img_url persistence and DTO exposure, duplicate-content cautions, and explicit limits on live DB/client/deployment evidence; no assets or runtime behavior changed | Prior revision |
| 9.27 | 2026-12-10 | Added source-level POS Frontend V2 media/API contract trace: category multipart/update-route mismatch, item ProductService multipart mismatch, and mock-only ProductsPage boundary; no runtime/API behavior changed | Prior revision |
| 9.28 | 2026-12-10 | Refreshed ZP-REBUILD-036 against current backend/frontend main baselines, added active DashboardPage and mock-only page evidence, reconciled GAP-069–GAP-071, and corrected the ZP-REBUILD-044 registry version to 1.9 | Prior revision |
| 9.29 | 2026-12-23 | Rebased ZP-REBUILD-038 on main `ca3bd1b`; reconciled explicit async worker StoreContext setup, scheduled cross-store transaction behavior, and legacy media execution boundary | Current revision |
