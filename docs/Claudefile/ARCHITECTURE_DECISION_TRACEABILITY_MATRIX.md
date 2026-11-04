# Architecture Decision Traceability Matrix (v1.2-draft)

Every link is bidirectional. Forward links are listed by constitution section, domain, and phase. Reverse links are summarized at the end. IDs are stable. Any ID not present in the register would be an error and is checked in the validation report.

## 1. Constitution section to ADR and OAD

| Constitution section | Related ADR | Related OAD | Status of linked decisions |
|---|---|---|---|
| §1 Purpose | — | — | Not applicable |
| §2 System architecture (Modular Monolith) | ADR-0001, ADR-0002, ADR-0007 | — | ADR-0001, 0002, 0007 PROPOSED |
| §3 Backend authority | ADR-0004 | — | PROPOSED |
| §4 Tenant and store isolation | ADR-0004 | OAD-001 | PROPOSED; OAD OPEN |
| §5 Role, permission, capability | ADR-0003 | OAD-002, OAD-003, OAD-004, OAD-024 | PROPOSED; OAD OPEN |
| §6 Lifecycle separation | ADR-0005 | OAD-005, OAD-006, OAD-008, OAD-009, OAD-010 | PROPOSED; OAD OPEN |
| §7 Financial integrity | — (no ADR) | OAD-012, OAD-015, OAD-027, OAD-031 | OAD OPEN; gap: no ADR |
| §8 Inventory integrity | — | OAD-013, OAD-016, OAD-030 | OAD OPEN; gap: no ADR |
| §9 Transaction boundaries and concurrency | — | OAD-010, OAD-019, OAD-027 | OAD OPEN; gap: no ADR |
| §10 Time and business date | — | OAD-005, OAD-006 | OAD OPEN |
| §11 Background and scheduled processing | — | OAD-006, OAD-008 | OAD OPEN |
| §12 API and frontend rules | — | OAD-018, OAD-028, OAD-029 | OAD OPEN |
| §13 Persistence and schema rules | ADR-0008 (ACCEPTED), ADR-0010 (PROPOSED) | OAD-017, OAD-032, OAD-033 | Mixed |
| §14 Decomposition rules | ADR-0002, ADR-0007 | — | PROPOSED |
| §15 Auditability and observability | — | OAD-019, OAD-027 | OAD OPEN; gap: no ADR |
| §16 Testing and evidence | ADR-0006 | — | PROPOSED |
| §17 AI and contributor governance | ADR-0006 | — | PROPOSED |
| §18 Amendment process | ADR-0009 (PROPOSED) | OAD-034 | PROPOSED; OAD OPEN |

**Finding (DOC-07 carried forward):** constitution sections §7, §8, §9, §12, and §15 have no ADR. Their rules depend on OPEN OAD items. Those rules are stated as requirements but their owner decisions are pending.

## 2. Domain to decision

| Domain (doc 03) | Decision IDs | Status |
|---|---|---|
| Tenant and store | OAD-001 | OPEN |
| Identity and authentication | OAD-025 (PIN), OAD-004 (role scope) | OPEN |
| Membership and authorization | OAD-004, OAD-024 | OPEN |
| Role, permission, capability | ADR-0003, OAD-002, OAD-003 | PROPOSED; OPEN |
| Store session | OAD-005 | OPEN |
| Business date and timezone | OAD-006 | OPEN |
| Terminal and POS session | OAD-007, OAD-025 | OPEN |
| Employee shift | OAD-008 | OPEN |
| Cash session | OAD-009 | OPEN |
| Catalog and product | OAD-014 | OPEN |
| Order | OAD-010, OAD-029 | OPEN |
| Payment | OAD-011, OAD-031 | OPEN |
| Refund and void | OAD-012 | OPEN |
| Inventory and recipe | OAD-013, OAD-016, OAD-030 | OPEN |
| Pricing and tax | OAD-015 | OPEN |
| Audit | OAD-027 | OPEN |
| Events | OAD-019 | OPEN |
| API | OAD-018, OAD-028 | OPEN |
| Configuration | OAD-026 | OPEN |
| Subscription and plan | OAD-003, OAD-020 | OPEN |
| Vertical strategy | OAD-021 | OPEN |
| WebSocket and realtime | OAD-023 | OPEN |
| Deployment and operations | OAD-017, OAD-022, OAD-032 | OPEN; OAD-017 PARTIALLY RESOLVED |
| Schema ownership of unmapped tables | OAD-033 | OPEN |
| Roadmap governance | OAD-034, ADR-0009 | OPEN; PROPOSED |

## 3. Roadmap phase to OAD (extracted from roadmap v1.2-draft)

## Phase to OAD map (extracted from roadmap)

| Phase | OAD references |
|---|---|
| 0 | OAD-017, OAD-022 |
| 1 | — |
| 2 | OAD-001 |
| 3 | OAD-004, OAD-025 |
| 4 | OAD-002, OAD-003, OAD-004, OAD-020, OAD-024 |
| 5 | OAD-002, OAD-003, OAD-020, OAD-026 |
| 6 | OAD-005, OAD-006 |
| 7 | OAD-007, OAD-025 |
| 8 | OAD-008, OAD-009 |
| 9 | OAD-014 |
| 10 | OAD-010, OAD-013 |
| 11 | OAD-015 |
| 12 | OAD-011, OAD-031 |
| 13 | OAD-012, OAD-013 |
| 14 | OAD-013, OAD-016 |
| 15 | OAD-010, OAD-011, OAD-013, OAD-021, OAD-023, OAD-030 |
| 16 | OAD-013, OAD-021 |
| 17 | OAD-021 |
| 18 | OAD-019, OAD-027 |
| 19 | OAD-018, OAD-028 |
| 20 | — |
| 21 | OAD-017, OAD-022, OAD-032 |
| 22 | OAD-021 |

## 4. Reverse links: OAD to phase

Each OAD is listed with the phase or phases whose exit it blocks, as stated in the register `Blocks:` field or in the roadmap. A phase referencing an OAD that is not in the register is a validation error.

| OAD | Blocks phases | Source |
|---|---|---|
| OAD-001 | 2, 4 | Register |
| OAD-002 | 4, 5 | Register and roadmap |
| OAD-003 | 4, 5 | Register and roadmap |
| OAD-004 | 3, 4 | Register and roadmap |
| OAD-005 | 6 | Register |
| OAD-006 | 6 | Register |
| OAD-007 | 7 | Register |
| OAD-008 | 8 | Register |
| OAD-009 | 8 | Register |
| OAD-010 | 10, 15 | Register |
| OAD-011 | 12, 15 | Register |
| OAD-012 | 13 | Register |
| OAD-013 | 14, 15 | Register |
| OAD-014 | 9 | Register |
| OAD-015 | 11 | Register |
| OAD-016 | 14 to 16 | Register |
| OAD-017 | 0, 21 | Register |
| OAD-018 | 19 | Register |
| OAD-019 | 18 | Register |
| OAD-020 | 4, 20 | Register |
| OAD-021 | 15 to 17, 22 | Register |
| OAD-022 | 21 | Register |
| OAD-023 | 15, 22 | Proposed (this draft) |
| OAD-024 | 4 | Proposed |
| OAD-025 | 3, 4, 7 | Proposed |
| OAD-026 | 5 | Proposed |
| OAD-027 | 10, 13, 18 | Proposed |
| OAD-028 | 19 | Proposed |
| OAD-029 | 10, 15 | Proposed |
| OAD-030 | 14, 15 | Proposed |
| OAD-031 | 12 | Proposed |
| OAD-032 | 21 | Proposed |
| OAD-033 | 1, 3, 10 | Proposed |
| OAD-034 | 0 (AC0-1) and all execution | Proposed |

## 5. Known traceability gaps

- Document 00 through 09 do not cite any ADR or OAD identifier in running text (VERIFIED). Traceability is provided here, not in those documents, until they are revised.
- ADR-0001 to ADR-0007 are PROPOSED; several constitution rules depend on them.
- OAD-027 (audit contract) and OAD-029 (fulfillment authority) are proposed in this draft; their owners must confirm the wording.
