# Architecture Decision Traceability Matrix

**Document ID:** ZP-GOV-MTX-001
**Version:** 1.8
**Status:** MAINTAINED SUPPORTING MATRIX — traceability aid only; canonical ADR/OAD registers and active specifications remain authoritative.

**Scope:** traceability among the constitution, canonical ADR/OAD registers, domain catalog, active roadmap, historical audit findings, and supporting records. Historical phase/AC/CG references are retained only as provenance and must not be treated as active phase mappings, acceptance criteria, or gates.

**Location:** active governance documents are maintained in `docs/governance/`. The canonical decision registers are [Architecture Decision Log](ARCHITECTURE_DECISION_LOG.md) and [Open Architecture Decisions](OPEN_ARCHITECTURE_DECISIONS.md). The owner-approved implementation sequence is in the [v1.2 primary roadmap](../architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md); archival [Phase Dependency Matrix](PHASE_DEPENDENCY_MATRIX.md) and [Phase Acceptance Evidence Matrix](PHASE_ACCEPTANCE_EVIDENCE_MATRIX.md), plus this traceability matrix, are also maintained here. The two phase matrices are historical supporting records only: neither is an active phase dependency or acceptance authority. The [Legacy-to-New Roadmap Preservation Matrix](LEGACY_TO_NEW_ROADMAP_PRESERVATION_MATRIX.md), [Changelog](CHANGELOG_v1.2.md), [Documentation Consolidation Validation Report](DOCUMENTATION_CONSOLIDATION_VALIDATION_REPORT.md), and [Roadmap Governance Reconciliation Record](ROADMAP_GOVERNANCE_RECONCILIATION_RECORD.md) provide supporting governance records. The reconciliation record v0.5 is CLOSED / HISTORICAL following Owner disposition of R-01 through R-05. Legacy ACs and historical CG edges remain archival records, not current requirements, active phase mappings, or gate authority. Documents 00–10 remain under `docs/architecture/`.

**Direct-reference status (rechecked 2026-11-06):** the earlier blanket statement that documents 00–09 contain no ADR/OAD identifiers is obsolete. Document 03 contains direct references to ADR-0011. Direct references are not yet demonstrated as complete or consistent across every document 00–10. This matrix provides cross-document traceability; it does not claim that every architecture document already contains all relevant backlinks. DOC-R07 is retained as a historical review finding, not as a current blanket fact.

## 1. Constitution section to decision

| Constitution section | ADR | OAD | Linked decision status |
|---|---|---|---|
| §2 System architecture | ADR-0001 ACCEPTED (high-level only); ADR-0002 and ADR-0007 PROPOSED | — | MIXED — one limited accepted decision; two proposals |
| §3 Backend authority | ADR-0004 | — | PROPOSED |
| §4 Tenant and store isolation | ADR-0004 | OAD-001 | PROPOSED; OAD OPEN |
| §5 Role, permission, capability | ADR-0003 | OAD-002, 003, 004, 024 | PROPOSED; OAD OPEN |
| §6 Lifecycle separation | ADR-0005 PROPOSED; ADR-0011 ACCEPTED (limited coordination scope) | OAD-005, 006, 008, 009, 010 OPEN | MIXED — ADR-0011 does not approve the full lifecycle rule set |
| §7 Financial integrity | ADR-0011 (financial-finalization coordination only) | OAD-012, 015, 027, 031, 035 | **partial coverage:** ADR-0011 accepts an orchestration boundary, not the complete financial integrity, accounting, period, snapshot, or adjustment policy; OAD-035 remains OPEN |
| §8 Inventory integrity | none | OAD-013, 016, 030 | **gap: no ADR; OAD OPEN** |
| §9 Transactions and concurrency | none | OAD-010, 019, 027 | **gap: no ADR; OAD OPEN** |
| §10 Time and business date | none | OAD-005, 006 | OAD OPEN |
| §11 Background processing | ADR-0011 ACCEPTED (post-commit delivery and coordination direction) | OAD-006, 008 | high-level direction recorded; durable delivery, retries, monitoring, and consumer contracts remain subject to detailed design |
| §12 API and frontend | none | OAD-018, 028, 029 | OAD OPEN |
| §13 Persistence and schema | ADR-0008 ACCEPTED (V9 baseline artifact only); ADR-0010 PROPOSED | OAD-017, 032, 033 OPEN | MIXED — deployment parity, schema mode, and ownership remain unresolved |
| §14 Decomposition | ADR-0002, ADR-0007 | — | PROPOSED |
| §15 Audit and observability | none | OAD-019, 027 | **gap: no ADR; OAD OPEN** |
| §16 Testing and evidence | ADR-0006 | — | PROPOSED |
| §17 AI and contributor governance | ADR-0006 | — | PROPOSED |
| §18 Amendment | ADR-0009 ACCEPTED | OAD-034 CLOSED | Roadmap authority decision accepted 2026-11-04 |

## 2. Historical phase and decision-reference crosswalk (archival provenance only)

**Source limitation:** the active roadmap v1.2 does not contain the cited Section 1A or define `CG-*` gates; those definitions exist only in the superseded historical draft `docs/governance/07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md`. OAD-to-phase associations below are a crosswalk assembled from the OAD register's `Blocks:` fields and supporting phase analysis; they are not direct roadmap citations. Every `CG-*` entry is historical/proposed material from that superseded draft, not an approved active-roadmap gate. Do not use this table as authority to pass a phase gate.

| Phase | OAD / candidate CG crosswalk |
|---|---|
| 0 | OAD-017, OAD-022 |
| 2 | OAD-001 |
| 3 | CG-18, OAD-004, OAD-025 |
| 4 | OAD-002, OAD-003, OAD-004, OAD-020, OAD-024 |
| 5 | OAD-002, OAD-003, OAD-020, OAD-026 |
| 6 | OAD-005, OAD-006 |
| 7 | OAD-007, OAD-025 |
| 8 | CG-18, OAD-008, OAD-009 |
| 9 | OAD-014 |
| 10 | CG-11, CG-18, OAD-010, OAD-013 |
| 11 | OAD-015 |
| 12 | OAD-011, OAD-031 |
| 13 | CG-13, CG-18, OAD-012, OAD-013 |
| 14 | CG-13, CG-18, OAD-013, OAD-016 |
| 15 | CG-19, OAD-010, OAD-011, OAD-013, OAD-021, OAD-023, OAD-030 |
| 16 | OAD-013, OAD-021 |
| 17 | OAD-021 |
| 18 | CG-18, OAD-019, OAD-027 |
| 19 | CG-19, OAD-018, OAD-028 |
| 21 | OAD-017, OAD-022, OAD-032 |
| 22 | OAD-021 |

## 3. Historical audit-finding crosswalk (provenance only)

Each finding keeps its identifier from the audit. The `AC*` criterion IDs in this table are from the superseded historical v1.2-draft, not the active approved roadmap. Any AC link shown is historical provenance only; it is not a current acceptance criterion and is not to be remapped as part of this governance reconciliation. Current finding closure requires current, reproducible evidence under the relevant active specification or implementation checkpoint.

| Finding | Historical audit description | Historical phase reference | Historical AC / deliverable reference | Decision/source references (canonical OAD status controls; CG is historical only) |
|---|---|---|---|---|
| F-02 | ddl-auto=update in production configuration | 21 | AC21-2 | OAD-032, ADR-0010 |
| F-04 | openShift silently closes previous OPEN shift | 8 | AC8-1, AC8-7 | OAD-008, OAD-009 |
| F-05 | shift status enum has no STALE/REVIEW | 8 | D8-1 (deliverable) | OAD-008 |
| F-06 | no cash movement model | 8 | AC8-5 | OAD-009 |
| F-07 | paying a VOID order is not rejected | 10 | AC10-6 | OAD-010 |
| F-08 | KDS and fulfillment blocked for COMPLETED orders; no queue | 15 | AC15-1, AC15-3 | OAD-010, OAD-011, OAD-023 |
| F-09 | updateOrder keeps omitted lines; stock not restored | 10 | AC10-5 | OAD-010, OAD-029 |
| F-10 | no client version and no order lock on update | 10 | AC10-3 | OAD-010, CG-10 |
| F-11 | line price and tax/service rates not snapshotted | 11 | AC11-1, AC11-3, AC11-6 | OAD-015 |
| F-12 | request bodies not validated; NPE to 500 | 10, 19 | AC10-9 (contract), AC19-2 | OAD-028 |
| F-13 | shift and order lost update under concurrency (INFERRED) | 8, 10, 21 | AC21-4 (evidence required) | OAD-027 |
| F-14 | idempotency is check-then-act | 10, 19 | AC10-2, AC19-5 | OAD-028 |
| F-15 | order number is count + 1 | 10 | CG-10 deliverable D10-4 | OAD-033 |
| F-16 | audit async, non-atomic, actor loss, terminal from client | 7, 18 | AC7-1, AC18-2, AC18-3 | OAD-019, OAD-027, CG-18 |
| F-17 | ledger direction from type string; actor null; types missing | 14 | AC14-2, AC14-6, AC14-7 | OAD-013 |
| F-18 | payment method free string; unknown treated as non-cash | 12 | AC12-1 | OAD-011, OAD-031 |
| F-19 | rounding and tax base are a business decision and hardcoded | 11 | AC11-2, AC11-4 | OAD-015 |
| F-20 | settings default created silently on read | 5 | AC5-6 | OAD-026 |
| F-21 | authorization in three places, string role checks | 4 | AC4-5 | OAD-024 |
| F-22 | WebSocket: no inbound authentication, no subscription authorization | 15, 22 | AC15-7 | OAD-023, CG-23 |
| F-23 | literal JWT secret in test source | 21 | AC21-3 | — |
| F-24 | no actuator, health, metrics | 18, 21 | AC18-6, AC21-7 | — |
| F-25 | LocalDate.now() for business date; zone hardcoded | 6 | AC6-2 | OAD-006 |
| F-26 | roadmap authority conflict (historical LOCKED vs approved v1.2) | 0 | AC0-1 | OAD-034 CLOSED, ADR-0009 ACCEPTED |
| F-27 | frontend repository absent | 22 | AC0-5, AC22-1 | — |
| F-28 | WAITER cannot create orders; KITCHEN cannot read orders | 4, 15 | AC15-8 | OAD-024 (role matrix) |
| F-29 | membership revoked cannot be re-created (unique key) | 3 | AC3-8 | — |
| F-30 | creator sets permanent password for another user | 3 | AC3-1 | OAD-004 |
| F-31 | supervisor PIN: no lockout, no caller, no reset | 3, 4, 7 | AC3-6, AC7-5 | OAD-025 |
| F-32 | approval returns boolean; approver not recorded | 4, 18 | AC18-1 (approver field in CG-18) | OAD-025, OAD-027 |
| F-33 | controllers return persistence entities | 19 | AC19-1 | OAD-018 |
| F-34 | addExpense has no shift-ownership check | 8 | AC8-2 | OAD-008 |
| F-35 | closeShift lets any cashier close another's shift | 8 | AC8-2 | OAD-008, OAD-009 |
| F-36 | recipe save deletes history; audit records count only | 15 | AC15-6 | OAD-030 |
| F-37 | list endpoints accept unbounded size | 19 | AC19-6 | OAD-018 |
| F-38 | stale path /util/encode in filter | 20, 21 | AC21-1 (risk register) | — |
| F-39 | ADMIN may create and delete ADMIN | 4 | AC4-4 | OAD-024 |
| F-40 | tbl_account_tokens nullable scope without CHECK | 2, 3 | AC2-6 | OAD-001 |
| F-41 | audit missing in shift, user, settings, auth, category services | 18, 3, 8 | AC18-1, AC3-7, AC8-6 | OAD-027, CG-18 |
| F-42 | exception masking; internal text exposed in 400 | 19 | AC19-9 | OAD-028 |
| F-43 | StoreContext.getStoreIdIfPresent has no caller | 1, 21 | D1-4 (dead-code candidate) | — |
| F-44 | openShift and closeShift race on same shift (INFERRED) | 8, 21 | AC8-1, AC21-4 | — |
| F-45 | user id (email) in URL path | 19 | AC19-2 (contract) | OAD-028 |
| F-DOC-01 | roadmap v1.1 lacked preconditions, DoD, acceptance, evidence per phase | 0 (documentation) | Roadmap v1.2 phase structure; no Section 1A or CG gate definitions are present | — |

## 4. Reverse links: OAD to blocking scope

This table summarizes the current canonical `Blocks` field for each OAD. It deliberately does not assign phase numbers where the OAD itself does not specify them. Phase references that appear in a `Blocks` description are current register content, not a reconstruction from the retired legacy AC catalogue. The canonical OAD register remains authoritative.

| OAD | Blocking scope recorded in canonical register |
|---|---|
| OAD-001 | Tenant/store foundation and authorization finalization |
| OAD-002 | Business profile and capability design |
| OAD-003 | Capability and subscription persistence design |
| OAD-004 | Authorization implementation |
| OAD-005 | Any implementation that introduces a Store Session domain, table, API, or mandatory workflow; it does not block the already distinct Store, Business Date, Register, Employee Shift, or Cash lifecycles |
| OAD-006 | Business Calendar implementation, Business Date attribution in consuming domains, and production financial reporting based on Business Date; it does not block independent Store, Register, Employee Shift, Cash Session, Order, or Payment lifecycle design |
| OAD-007 | POS session implementation |
| OAD-008 | Employee shift implementation |
| OAD-009 | Cash session implementation |
| OAD-010 | Order core and vertical integration |
| OAD-011 | Payment and F&B workflow finalization |
| OAD-012 | Refund/void implementation |
| OAD-013 | Inventory and F&B implementation |
| OAD-014 | Catalog foundation |
| OAD-015 | Pricing implementation |
| OAD-016 | Procurement implementation |
| OAD-017 | Destructive database changes and production rollout of schema |
| OAD-018 | Breaking API changes |
| OAD-019 | Final event catalog and production-grade durable event infrastructure, but not ordinary synchronous module contracts |
| OAD-020 | Subscription implementation |
| OAD-021 | Vertical delivery planning |
| OAD-022 | Production hardening and release |
| OAD-023 | Realtime KDS (Phase 15) and frontend realtime integration (Phase 22) |
| OAD-024 | Phase 4 authorization model |
| OAD-025 | Phase 3 PIN credential, Phase 4 approval permission, and Phase 7 PIN re-authentication |
| OAD-026 | Phase 5 configuration model |
| OAD-027 | Phase 10, 13, and 18 design; no separate standing cross-phase gate |
| OAD-028 | Phase 19 contract and client error handling |
| OAD-029 | Phase 10 order-core/fulfillment contract decisions and Phase 15 F&B fulfillment/KDS decisions |
| OAD-030 | Phase 15 recipe-history behavior and Phase 14 inventory audit |
| OAD-031 | Phase 12 and any change to payment fields on `tbl_orders` |
| OAD-032 | Production-readiness claims for schema changes and applicable Phase 21 schema-management/production-hardening work |
| OAD-033 | Phase 1 ownership map, Phase 3 token flow, and Phase 10 order-number generation |
| OAD-034 | Roadmap authority is resolved under ADR-0009 (ACCEPTED); other phase-specific OPEN decisions continue to block only the affected implementation choices |
| OAD-035 | Financial finalization implementation and claims of authoritative financial close; it does not block the owner-approved operational Business Date and independent session lifecycles |

## 5. Known gaps and validation limits

- OAD-035 is present in the reverse-link inventory. Its precise roadmap phase mapping remains intentionally open pending reconciliation with the active roadmap and an owner decision; this matrix does not assign a phase by inference.
- The active roadmap v1.2 contains no Section 1A and defines no `CG-*` contract gates; those definitions were present only in the superseded historical v1.2-draft. The Phase-to-OAD/CG table is therefore a historical/provisional crosswalk, not an explicit roadmap mapping or active phase dependency. The Phase Dependency Matrix is an archival analysis of the superseded draft. Its CG relationships do not require adoption or approval and do not function as current prerequisites. The Phase Acceptance Evidence Matrix is also archival only; new active acceptance criteria must originate in current authoritative documents.
- Some register entries describe blocking work more broadly than the exact phase mapping stated in their `Blocks:` text. The phase mapping is a traceability aid and must not be mistaken for an owner-approved change to the register.
- ADR-0011 provides only a high-level financial-finalization coordination decision. It does not close OAD-035 or supply all policy needed for implementation.
- Constitution sections §8, §9, §12, and §15 still lack a dedicated accepted ADR for their complete rule sets. ADR-0011 has only a limited financial-finalization coordination scope under §7; it does not fill the broader gaps.

## 6. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.2 | 2026-11-05 | Added ADR-0011 and OAD-035 traceability after owner approval | Prior revision |
| 1.3 | 2026-11-06 | Corrected obsolete blanket DOC-R07 statement; clarified ADR-0011's limited financial-finalization scope and explicit ADR identifiers | Prior revision |
| 1.4 | 2026-11-06 | Linked the roadmap governance reconciliation artifact and clarified its non-authoritative status | Prior revision |

| 1.5 | 2026-11-06 | Recorded closed Owner disposition R-01 through R-05; clarified historical AC links are archival and do not require remapping | Prior revision |
| 1.6 | 2026-11-06 | Clarified archival provenance labels and corrected mixed ADR status reporting in constitution crosswalk | Prior revision |
| 1.7 | 2026-11-06 | Replaced inferred OAD-to-phase table with canonical blocking-scope summary; removed legacy phase inference | Prior revision |
| 1.8 | 2026-11-06 | Synchronized closed reconciliation record version 0.5 | Active draft |
