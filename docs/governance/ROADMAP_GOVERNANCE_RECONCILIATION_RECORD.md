# Roadmap Governance Reconciliation Record

**Document ID:** ZP-GOV-MTX-005  
**Version:** 0.5  
**Status:** CLOSED / HISTORICAL — Owner disposition recorded 2026-11-06; not an active proposal or implementation authority  
**Date:** 2026-11-06  
**Branch:** `docs/package-a-governance-consolidation-2026-11-06`  
**Authority:** Records the Owner's disposition of historical CG/AC governance recommendations only. It does not change the approved roadmap, ADR/OAD statuses, or implementation authorization.

## 1. Recorded governance rationale

This record confirms that the historical `CG-*` catalogue is **not reinstated as a second, parallel phase-gating system**.

The active owner-approved roadmap already defines:
- a sequential 23-phase execution model (Phase 0–22);
- phase-specific objectives, scopes, restrictions, and exit criteria;
- an execution protocol and phase checkpoint template;
- explicit stop conditions.

A second gate taxonomy would duplicate the phase-exit mechanism unless a concrete cross-phase contract is demonstrably needed. The historical draft's distinction between implementation exit and design-contract readiness is conceptually useful, but its current `CG-*` IDs and dependency edges are not active authority. Preserve the historical source and use the active roadmap as the implementation sequence.

**Recorded disposition:**
1. Keep the old v1.2-draft and its `CG-*` identifiers as historical material only.
2. Do not import the old gate IDs or their edge graph into the active roadmap.
3. Express each required design contract as a prerequisite/output of the relevant active phase, linked to the canonical OAD/ADR and recorded in that phase's exit criteria.
4. Use joint integration tests after the participating phase implementations are ready; do not create circular dependencies between phase exits and design contracts.
5. If a genuinely reusable cross-phase contract is later required, define it in the owning specification and obtain explicit Owner approval before introducing a new gate ID.

The Owner accepted the archival-only disposition recorded in this document on 2026-11-06. This closes the reconciliation recommendations; it does not close any canonical OAD or create/accept a new gate.

## 2. Rationale for the recorded disposition

### 2.1 Active roadmap already has a phase gate mechanism

The approved roadmap at `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` is the primary execution authority. It provides per-phase exit criteria and a common checkpoint protocol. This is sufficient to prevent a phase from being declared complete without its required evidence.

### 2.2 Historical contract-gate concept has value, but the catalogue is not ready to reinstate

The historical draft separated:
- implementation completion (`EXIT(n)`); and
- accepted design/interface contracts (`CG-x`).

That conceptual distinction can prevent premature coupling between phases. However, the actual gate list contains unresolved policies, depends on open OADs, and is not present in the approved roadmap. Reinstating it unchanged would silently elevate historical proposals into current authority.

### 2.3 Prefer traceable phase prerequisites over a second gate register

A phase should state:
- the upstream decisions/contracts it consumes;
- the canonical ADR/OAD reference;
- the artifact that must exist (specification, API contract, decision, schema plan);
- the evidence required at its own exit;
- any joint integration evidence required with another phase.

The Phase Dependency Matrix should remain a supporting analysis aid, not an independent approval authority. Its historical CG edges must not be used to authorize or block implementation.

## 3. Historical disposition of contract-gate records

| Historical ID | Historical contract subject | Related current decision/source (not a phase assignment) | Archival recommendation |
|---|---|---|---|
| CG-0 | Roadmap governance and phase order | ADR-0009 and the active approved roadmap establish roadmap authority; no active CG node is defined | Retain only as historical provenance; no additional active gate is needed. |
| CG-9 | Catalog and price-reference contract | OAD-014 (catalog) and OAD-015 (pricing); consult their current register entries | Do not preserve as one cross-phase gate. Any current requirement must be established in the owning current specifications; do not infer phase ownership from the old gate. |
| CG-18 | Audit minimum contract | OAD-027 is the canonical unresolved audit-contract decision; ADR-0011 is limited high-level coordination direction | Retire CG label as active authority. Do not infer phase ownership or an approved audit contract from the historical CG-18 text. |
| CG-11 | Pricing contract: price/tax/service snapshots and rounding | OAD-015; current pricing specification when authored | Retire CG label; detailed pricing rules remain subject to OAD-015 and current Owner decisions. Do not infer a phase assignment from this historical row. |
| CG-10 | Order command/lifecycle contract | OAD-010 and OAD-029; consult current register entries | Retire CG label; command, concurrency, idempotency, and lifecycle requirements must be established in current authoritative specifications, not inferred from the historical gate. |
| CG-8 | Cash adjustment and cash movement contract | OAD-008 and OAD-009; consult current register entries | Retire CG label; cash movement and adjustment requirements must be established in current authoritative specifications. No active phase assignment is asserted here. |
| CG-14 | Stock movement type and direction contract | OAD-013 and OAD-016; consult current register entries | Retire CG label; movement types, direction, reversal, and atomicity require current authoritative specification. No phase assignment or joint dependency is inferred from the historical gate. |
| CG-12 | Payment contract: method registry, allocation, retry | OAD-011 and OAD-031; current payment direction includes a multi-payment foundation | Retire CG label; detailed allocation, retry, and split/partial behavior remain subject to current scope and decisions. No active phase assignment is asserted. |
| CG-13 | Correction contract: cancel, void, refund, cash adjustment, payment reversal | OAD-012; current approved direction includes original-payment-linked refunds and a separate refund lifecycle | Retire CG label; detailed correction rules and cross-domain effects must be established in current authoritative specifications. No phase dependency is inferred. |
| CG-19 | API conventions: DTOs, errors, correlation, idempotency, pagination | OAD-018 and OAD-028; consult current API decisions/specification | Retire CG label; current API requirements must be established from current authoritative specifications. No phase assignment is inferred. |
| CG-23 | Realtime authorization contract (WebSocket/STOMP) | OAD-023; backend authorization remains the governing direction | Retire CG label; detailed authentication/subscription requirements must be established in current authoritative API/vertical specifications. No phase assignment is inferred. |

**Important:** This table does not assign any subject to an active roadmap phase. It only points to related current decision records where identifiable. It does not transfer approval status from the historical draft; canonical OADs retain the status in their register.

## 4. Governing rule for future cross-phase integration

Use three separate concepts, without reviving the old CG namespace:

1. **Phase prerequisite:** a decision or design artifact required before the dependent work begins. It is recorded in the relevant phase and linked to an OAD/ADR.
2. **Phase exit evidence:** tests, reviews, migration evidence, and operational proof required before that phase can be declared complete.
3. **Joint integration evidence:** tests that span two or more domains/phases, executed after the participating implementations are available. A joint test must not create a dependency cycle by making either phase's exit depend on the other's completed implementation.

The Owner should approve any additional formal cross-phase gate only when the phase-level mechanism demonstrably cannot express the requirement.

## 5. Archival traceability of the 140 legacy acceptance criteria — not an active baseline

### 5.1 Provenance and preservation

The 140 unique `AC*` identifiers in `PHASE_ACCEPTANCE_EVIDENCE_MATRIX.md` match the 140 unique identifiers in the superseded historical roadmap draft. This is a provenance check only: it confirms which historical records belong together. It does **not** make the old roadmap, old phase mapping, old criterion wording, or old evidence references a baseline for current ZiroPOS documentation or implementation.

The current approved architecture documents and active roadmap remain the sole sources of requirements according to their respective authority/status. The historical 140-row matrix is retained only as an archival traceability record. It must not create an obligation to re-adopt, remap, implement, or retest every legacy criterion. A legacy item may be considered only when a current active document independently identifies the same requirement or an actual documentation gap. Any resulting current criterion must be newly authored from the active document and its approved decisions; the old AC ID remains a historical reference, not the new criterion's authority.

Historical evidence labels and test references are archival annotations. They are not current implementation evidence and do not need automatic re-execution. Reverification is required only for requirements independently retained in current authoritative documentation and in scope for an implementation or acceptance checkpoint.

### 5.2 Rule for considering a legacy item

Do not perform a blanket remapping exercise and do not treat the 140 legacy items as a backlog. Use this controlled, gap-driven rule:

1. Start from the current authoritative document and its current requirement, scope, restrictions, and exit criteria.
2. Only consult a legacy AC when it may provide historical context for a requirement already present in current documentation, or when a reviewer has independently identified a specific current-documentation gap.
3. Record the active document and exact section that establishes the current requirement. If no such active source exists, the legacy AC remains ARCHIVED — NOT AN ACTIVE REQUIREMENT.
4. If the active source does establish a requirement, write a new current criterion in the owning active specification/phase acceptance section. Give it a current identifier under the convention adopted for that active document and optionally cross-reference the old AC ID as historical provenance.
5. Do not carry over old evidence status, test names, wording, phase ownership, or policy without independent validation against current authority.
6. If active documents leave a policy unresolved, link the relevant OAD and wait for the required Owner decision; do not fill the gap from the legacy AC.

### 5.3 Historical phase provenance

| Historical source phase number | Historical phase name | Historical criteria count | Active phase mapping |
|---:|---|---:|---|
| 0 | ARCHITECTURE FEASIBILITY & DOCUMENTATION FREEZE | 5 | NOT ESTABLISHED — derive only from current authoritative documents |
| 1 | DOMAIN & DEPENDENCY INVENTORY | 4 | NOT ESTABLISHED — derive only from current authoritative documents |
| 2 | TENANT / STORE FOUNDATION | 8 | NOT ESTABLISHED — derive only from current authoritative documents |
| 3 | IDENTITY & ACCOUNT LIFECYCLE | 8 | NOT ESTABLISHED — derive only from current authoritative documents |
| 4 | AUTHORIZATION & CAPABILITY FOUNDATION | 5 | NOT ESTABLISHED — derive only from current authoritative documents |
| 5 | BUSINESS PROFILE & CONFIGURATION FOUNDATION | 6 | NOT ESTABLISHED — derive only from current authoritative documents |
| 6 | STORE OPERATIONS & BUSINESS DATE | 5 | NOT ESTABLISHED — derive only from current authoritative documents |
| 7 | TERMINAL & POS SESSION | 5 | NOT ESTABLISHED — derive only from current authoritative documents |
| 8 | EMPLOYEE SHIFT & CASH SESSION | 7 | NOT ESTABLISHED — derive only from current authoritative documents |
| 9 | SHARED CATALOG FOUNDATION | 4 | NOT ESTABLISHED — derive only from current authoritative documents |
| 10 | ORDER CORE | 9 | NOT ESTABLISHED — derive only from current authoritative documents |
| 11 | PRICING & COMMERCIAL RULES | 6 | NOT ESTABLISHED — derive only from current authoritative documents |
| 12 | PAYMENT FOUNDATION | 6 | NOT ESTABLISHED — derive only from current authoritative documents |
| 13 | REFUND, VOID & FINANCIAL CORRECTIONS | 6 | NOT ESTABLISHED — derive only from current authoritative documents |
| 14 | INVENTORY & STOCK LEDGER | 7 | NOT ESTABLISHED — derive only from current authoritative documents |
| 15 | BUSINESS DOMAIN: F&B | 8 | NOT ESTABLISHED — derive only from current authoritative documents |
| 16 | BUSINESS DOMAIN: RETAIL | 4 | NOT ESTABLISHED — derive only from current authoritative documents |
| 17 | BUSINESS DOMAIN: SERVICE | 4 | NOT ESTABLISHED — derive only from current authoritative documents |
| 18 | AUDIT, EVENTS & OBSERVABILITY | 7 | NOT ESTABLISHED — derive only from current authoritative documents |
| 19 | API CONTRACT STABILIZATION | 9 | NOT ESTABLISHED — derive only from current authoritative documents |
| 20 | ARCHITECTURE & PACKAGE MIGRATION COMPLETION | 4 | NOT ESTABLISHED — derive only from current authoritative documents |
| 21 | TEST, SECURITY & PRODUCTION HARDENING | 8 | NOT ESTABLISHED — derive only from current authoritative documents |
| 22 | FRONTEND INTEGRATION & PRODUCT WORKFLOW COMPLETION | 5 | NOT ESTABLISHED — derive only from current authoritative documents |

Historical phase numbers identify only where a record originated in the superseded draft. No active phase correspondence is asserted. Active phase ownership must be derived from current documentation, not from the old phase number.

### 5.4 Archival index (140 historical criteria)

The following rows are retained for historical lookup only. `NOT ESTABLISHED` means this record does not identify an authoritative current-document requirement for that legacy row. `ARCHIVED — NOT ACTIVE REQUIREMENT` is the default disposition unless a current authoritative source independently establishes the requirement.

| Legacy AC ID | Historical source phase | Historical criterion wording | Historical evidence status (archival) | Historical evidence reference (archival) | Current authoritative document reference | Current disposition |
|---|---:|---|---|---|---|---|
| AC0-1 | 0 | owner approval of the primary roadmap is recorded in the decision log | VERIFIED | ADR-0009; OAD-034 | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC0-2 | 0 | every legacy requirement in the preservation matrix has a status (PRESERVED, REPLACED, DEFERRED, REMOVED WITH | NO TAG | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC0-3 | 0 | every OPEN decision that blocks Phase 1 has an owner decision or an explicit deferral | NO TAG | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC0-4 | 0 | environments that may contain deployed databases are listed by the owner (OAD-022) | NO TAG | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC0-5 | 0 | frontend repository access is confirmed or its absence is recorded | NO TAG | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC1-1 | 1 | every in-scope file has an owner, a disposition, an evidence level, and a migration risk | NO TAG | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC1-2 | 1 | every V9 table has an owning domain and an entity-mapping status. Known unmapped tables: | NO TAG | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC1-3 | 1 | dependency edges are reproducible by a documented command | NO TAG | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC1-4 | 1 | dead-code candidates are listed; none is deleted in Phase 1 | NO TAG | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC2-1 | 2 | at least two tenants and at least two stores per tenant exist in test data | VERIFIED | AbstractDatabaseIntegrationTest | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC2-2 | 2 | cross-tenant read and write are rejected | PARTIALLY VERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC2-3 | 2 | cross-store read and write follow the approved policy | UNRESOLVED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC2-4 | 2 | missing or invalid store context is rejected | PARTIALLY VERIFIED | tokenForSoftDeletedStoreIsRejectedByTenantFilter | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC2-5 | 2 | background job runs with explicit scope | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC2-6 | 2 | database relationship integrity tests: composite FK rejects cross-store references; nullable-scope policy is e | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC2-7 | 2 | no implicit default store or tenant | INFERRED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC2-8 | 2 | cross-store tests exist for audit logs, settings, users, and tokens | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC3-1 | 3 | the creator of an account never receives or sets its permanent password | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC3-2 | 3 | activation succeeds with a valid token | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC3-3 | 3 | invalid, expired, and reused tokens are rejected | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC3-4 | 3 | revoked session and inactive user are rejected | VERIFIED | revokedMembershipBlocksAccessAndRefresh, suspendedUserCannotLogin | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC3-5 | 3 | refresh rotation and reuse detection | VERIFIED | refreshRotatesTokensAndNewAccessTokenWorks, reusingRotatedRefreshTokenRevokesWholeSession | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC3-6 | 3 | PIN is a separate credential type with lockout and reset | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC3-7 | 3 | recovery actions are audited with actor and scope | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC3-8 | 3 | re-creating a previously revoked membership does not produce a database unique-key error | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC4-1 | 4 | a valid role without the required capability is denied | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC4-2 | 4 | a capability without the required permission is denied | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC4-3 | 4 | client-supplied role or claim manipulation cannot grant access | PARTIALLY VERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC4-4 | 4 | an ADMIN cannot create or elevate another ADMIN, per the decision in OAD-024 | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC4-5 | 4 | every protected endpoint declares its authorization in one place, not in three places | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC5-1 | 5 | precedence is documented and tested | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC5-2 | 5 | invalid values are rejected at the API boundary | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC5-3 | 5 | store overrides do not leak to other stores | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC5-4 | 5 | profile changes are audited | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC5-5 | 5 | every key in | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC5-6 | 5 | no silent default creation on read | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC6-1 | 6 | store session lifecycle states are as approved | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC6-2 | 6 | business date is derived from the store policy, not from | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC6-3 | 6 | overnight and timezone-boundary tests pass | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC6-4 | 6 | stale sessions are marked and never closed automatically | PARTIALLY VERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC6-5 | 6 | store close does not close employee or cash sessions | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC7-1 | 7 | terminal identity is server-verified; a client-supplied terminal identifier is ignored or rejected | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC7-2 | 7 | terminal and store mismatch is rejected | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC7-3 | 7 | revoked session and disabled terminal are rejected | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC7-4 | 7 | idle lock and logout are distinct; idle lock requires re-authentication | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC7-5 | 7 | protected operations require PIN re-authentication where OAD-025 requires it | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC8-1 | 8 | opening while another OPEN shift exists returns an explicit conflict and changes nothing | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC8-2 | 8 | close and expense are restricted to the authorized actor per OAD-008 | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC8-3 | 8 | expected, actual, and variance are computed and asserted | PARTIALLY VERIFIED | addExpenseAndCloseShiftReturnOk | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC8-4 | 8 | stale sessions move to review and are never closed automatically | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC8-5 | 8 | cash movements are represented; no silent cash mutation | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC8-6 | 8 | open, close, and expense are audited with actor and scope | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC8-7 | 8 | historical transactions are not modified by any shift operation | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC9-1 | 9 | ownership, store scope, variant behavior, and extension points are documented | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC9-2 | 9 | no business-specific attribute is forced into the shared entity without evidence | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC9-3 | 9 | soft-deleted items are excluded from reads and cannot be written | PARTIALLY VERIFIED | softDeletedItemIsNotListed | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC9-4 | 9 | cross-store item and category writes are rejected | VERIFIED | ownerCannotDeleteItemOfAnotherStore, itemCannotBeCreatedInAnotherStoresCategory | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC10-1 | 10 | every valid transition succeeds and every invalid transition returns a conflict | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC10-2 | 10 | duplicate checkout with the same key returns the original order; same key with different payload returns 409 | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC10-3 | 10 | a concurrent update with a stale | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC10-4 | 10 | line operations ADD_LINE, SET_QUANTITY, VOID_LINE work and update totals and stock once | PARTIALLY VERIFIED | updateOrderAdjustsStockByQuantityDelta | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC10-5 | 10 | omitted items are never silently removed or retained | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC10-6 | 10 | paying a VOID order is rejected | CONTRADICTED | voidOfNonCashOrderReversesNonCashNotCash | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC10-7 | 10 | tenant and store scope on every command | PARTIALLY VERIFIED | ownerOfAnotherStoreCannotVoidOrder, checkoutRejectsItemFromAnotherStore | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC10-8 | 10 | order, payment, fulfillment, and kitchen dimensions are stored separately | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC10-9 | 10 | a client cannot set fulfillment to a state the server has not derived | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC11-1 | 11 | a line's unit price is immutable after creation, except by an approved and audited command | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC11-2 | 11 | rounding is documented and tested at boundary values | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC11-3 | 11 | tax rate and service rate are stored per order | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC11-4 | 11 | mixed adjustments (discount, tax, service, rounding) produce the documented grand total | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC11-5 | 11 | discount requires approval per policy and is audited | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC11-6 | 11 | a settings change does not alter an existing order's total | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC12-1 | 12 | an unregistered payment method is rejected | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC12-2 | 12 | partial and split payments allocate correctly; remaining balance is correct | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC12-3 | 12 | duplicate and retried payments are idempotent | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC12-4 | 12 | a failed payment does not change the balance | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC12-5 | 12 | concurrent payments on one order produce a correct balance | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC12-6 | 12 | a payment never changes the order lifecycle except through the approved transition | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC13-1 | 13 | each correction type is distinct in data and in API | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC13-2 | 13 | every correction references its original transaction | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC13-3 | 13 | partial refund cannot exceed the refundable amount | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC13-4 | 13 | void after shift close creates an adjustment in the current shift and does not change the closed shift | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC13-5 | 13 | every correction records actor, reason, and approver | PARTIALLY VERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC13-6 | 13 | inventory effect of each correction follows the rule in OAD-013 | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC14-1 | 14 | ledger reconciles to balance for every item after any sequence of operations | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC14-2 | 14 | every movement has a non-null actor | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC14-3 | 14 | concurrent sales do not oversell beyond the negative-stock policy | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC14-4 | 14 | a duplicate command does not create a second movement | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC14-5 | 14 | a failed operation leaves no partial movement | PARTIALLY VERIFIED | checkoutRejectsItemFromAnotherStore | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC14-6 | 14 | REFUND, RESTOCK, TRANSFER, WASTE are supported | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC14-7 | 14 | movement direction does not depend on the sign of the quantity argument | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC15-1 | 15 | pay-first and pay-later behave per capability | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC15-2 | 15 | item lifecycle moves OPEN, PREPARING, READY, SERVED in order; no backward move | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC15-3 | 15 | a kitchen station sees only its own queue | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC15-4 | 15 | item changes after dispatch follow the OAD-010 rule | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC15-5 | 15 | fulfillment is derived from item states and cannot be set directly by the client | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC15-6 | 15 | recipe consumption follows the OAD-013 timing and is recorded with a recipe revision | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC15-7 | 15 | a realtime subscription requires authentication and authorization for tenant, store, and station | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC15-8 | 15 | a KITCHEN user cannot read payment or total fields | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC16-1 | 16 | barcode is unique within a store and never across stores | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC16-2 | 16 | retail checkout completes and reconciles to payment | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC16-3 | 16 | a return reverses stock per OAD-013 and records the original sale | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC16-4 | 16 | exchange is recorded as return plus sale with a single reference | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC17-1 | 17 | booking conflicts are rejected | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC17-2 | 17 | availability changes do not orphan existing bookings | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC17-3 | 17 | cancellation and reschedule follow the policy and are audited | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC17-4 | 17 | service completion updates fulfillment state only | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC18-1 | 18 | identity, permission, money, stock, shift, and configuration changes each produce an audit record with actor a | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC18-2 | 18 | audit is written in the same transaction as the business change, or is guaranteed by outbox, per OAD-019 and O | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC18-3 | 18 | audit records never store a null actor for an authenticated action. `CONTRADICTED` (VERIFIED: | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC18-4 | 18 | event retry and duplicate delivery are tested | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC18-5 | 18 | correlation ID appears in logs and error responses | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC18-6 | 18 | health and metrics endpoints exist and are protected | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC18-7 | 18 | sensitive data is filtered from logs | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC19-1 | 19 | no endpoint accepts or returns a persistence entity | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC19-2 | 19 | every request body is validated at the boundary | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC19-3 | 19 | HTTP status follows the approved table and is tested for each mapping | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC19-4 | 19 | every error has a stable code and a correlation ID | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC19-5 | 19 | idempotency contract is tested for same-key same-payload and same-key different-payload | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC19-6 | 19 | list endpoints enforce a maximum page size | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC19-7 | 19 | OpenAPI matches runtime behavior | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC19-8 | 19 | frontend consumers are mapped for every changed endpoint | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC19-9 | 19 | no error response contains exception text, SQL, stack traces, or secrets | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC20-1 | 20 | no forbidden core-to-business dependency | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC20-2 | 20 | no unexplained package cycle | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC20-3 | 20 | each moved module passes its characterization tests, build, and runtime checks | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC20-4 | 20 | legacy packages are deprecated with a removal date tied to a passing migration | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC21-1 | 21 | every release-critical risk is closed or accepted by the owner in writing | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC21-2 | 21 | production configuration uses | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC21-3 | 21 | no literal secret exists in source or test resources | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC21-4 | 21 | concurrency tests for order, shift, stock, and idempotency pass repeatedly | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC21-5 | 21 | fresh-install and upgrade migrations are tested on representative data (OAD-017) | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC21-6 | 21 | backup and restore are rehearsed and documented | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC21-7 | 21 | health, metrics, and logs are available and protected | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC21-8 | 21 | smoke test and integration tests use the baseline engine version | CONTRADICTED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC22-1 | 22 | frontend inventory exists and is reviewed | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC22-2 | 22 | every protected action is rejected by the backend when unauthorized, regardless of UI state | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC22-3 | 22 | critical end-to-end workflows pass against real backend data | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC22-4 | 22 | no mock data is used in a production workflow | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |
| AC22-5 | 22 | error, loading, and empty states are handled for each workflow | UNVERIFIED | — | NOT ESTABLISHED — requires independent active-source reference | ARCHIVED — NOT ACTIVE REQUIREMENT |

## 6. Cross-cutting decision references — no phase mapping

The following are topic-level review prompts only. They do not establish phase ownership, dependencies, acceptance criteria, or changes to the canonical OAD register:

- **Tenant/store scope and authorization:** OAD-001–004 and OAD-024.
- **Identity, PIN, approvals, and account lifecycle:** OAD-004 and OAD-025.
- **Cash, shift, and financial correction:** OAD-008, OAD-009, OAD-012, OAD-027, and OAD-035.
- **Order, pricing, payment, refund, and stock integrity:** OAD-010–013, OAD-015, and OAD-031. The approved multi-payment foundation and original-payment-linked refund direction remain high-level product directions; detailed allocation and correction rules remain open.
- **F&B workflow, recipes, kitchen, and realtime authorization:** OAD-013, OAD-023, OAD-029, and OAD-030.
- **API contracts, error semantics, and compatibility:** OAD-018 and OAD-028.
- **Deployment, schema, backup, and production security:** OAD-017, OAD-022, and OAD-032.
- **Financial finalization:** OAD-035 remains open. ADR-0011 records only limited high-level coordination direction; it does not approve a detailed financial-finalization contract or assign a roadmap phase.

Any future phase ownership must be derived directly from current authoritative documents when those specifications are ready. The references above do not modify any OAD `Blocks:` fields.

## 7. Owner disposition — CLOSED (2026-11-06)

The Owner accepted the recommendations and closed all five reconciliation items. These are dispositions of historical governance artifacts only; they do not approve new architecture policies, close canonical OADs, or modify the active roadmap.

| Decision | Owner disposition | Resulting document treatment |
|---|---|---|
| R-01: Historical CG catalogue | ACCEPT — retire as active gate namespace | Preserve the historical catalogue and graph as archival material; no active CG gate is created. |
| R-02: 140 historical ACs | ACCEPT — retire as a current baseline or backlog | Preserve all 140 rows solely as historical traceability; none is an active requirement or acceptance criterion. |
| R-03: Phase correspondence | ACCEPT — retire same-number phase mapping | Historical phase numbers remain source metadata only; no active phase ownership is inferred. |
| R-04: Evidence statuses | ACCEPT — retire automatic retest/remapping expectations | Historical statuses and test references remain annotations only; they are not current implementation evidence and are not automatically retested. |
| R-05: Future cross-phase gates | ACCEPT — retire the proposed standing gate system | Use current specifications and the approved roadmap's phase prerequisites/exit criteria; a future formal mechanism requires a concrete need and a separate explicit Owner decision. |

**Closure effect:** R-01 through R-05 are CLOSED. No further Owner response is requested for this historical reconciliation. The archival matrices remain preserved and clearly non-authoritative. Any current requirement, acceptance criterion, phase dependency, or evidence obligation must be established independently in current authoritative documentation.

## 8. Scope and non-effects

This closed historical record:
- does not edit the approved roadmap;
- does not accept, reject, or close any canonical ADR/OAD;
- does not promote any historical evidence status;
- does not declare any phase complete;
- does not authorize implementation, schema, API, or frontend changes;
- does not rename or delete historical files.

Its only active effect is to record the Owner's disposition that legacy CG/AC material remains archival and non-authoritative.

## 9. Source references

- `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` — active owner-approved phase sequence and exit criteria.
- `docs/governance/07_FINAL_BACKEND_REFACTOR_ROADMAP_v1.2-draft.md` — historical source of the CG catalogue and 140 AC identifiers.
- `docs/governance/PHASE_ACCEPTANCE_EVIDENCE_MATRIX.md` — preserved historical criterion/evidence crosswalk.
- `docs/governance/PHASE_DEPENDENCY_MATRIX.md` — provisional historical dependency analysis.
- `docs/governance/ARCHITECTURE_DECISION_LOG.md` and `OPEN_ARCHITECTURE_DECISIONS.md` — canonical decision registers.
- `docs/governance/ARCHITECTURE_DECISION_TRACEABILITY_MATRIX.md` — supporting cross-reference aid.

## Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 0.1 | 2026-11-06 | Initial recommendation and candidate 140-criterion phase correspondence; no Owner decision recorded | Superseded draft |
| 0.2 | 2026-11-06 | Clarified legacy AC archival status and current-source authority for R-02 through R-05 | Superseded draft |
| 0.3 | 2026-11-06 | Removed implied active phase placement from historical CG rows and cross-cutting topic references; proposal now makes no phase mapping claims | Superseded draft |
| 0.4 | 2026-11-06 | Recorded Owner acceptance and closure of R-01 through R-05; converted the proposal into a closed historical reconciliation record | Prior revision |
| 0.5 | 2026-11-06 | Editorially clarified the closed record's rationale and removed residual proposal wording | CLOSED / HISTORICAL |
