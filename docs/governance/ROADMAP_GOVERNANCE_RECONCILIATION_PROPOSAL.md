# Roadmap Governance Reconciliation Proposal

**Document ID:** ZP-GOV-MTX-005  
**Version:** 0.1  
**Status:** PROPOSED — analytical recommendation only; Owner decision required  
**Date:** 2026-11-06  
**Branch:** `docs/package-a-governance-consolidation-2026-11-06`  
**Authority:** No change to the approved roadmap, ADR/OAD statuses, or implementation authorization is made by this proposal.

## 1. Executive recommendation

This proposal recommends **not reinstating the historical `CG-*` catalogue as a second, parallel phase-gating system**.

The active owner-approved roadmap already defines:
- a sequential 23-phase execution model (Phase 0–22);
- phase-specific objectives, scopes, restrictions, and exit criteria;
- an execution protocol and phase checkpoint template;
- explicit stop conditions.

A second gate taxonomy would duplicate the phase-exit mechanism unless a concrete cross-phase contract is demonstrably needed. The historical draft's distinction between implementation exit and design-contract readiness is conceptually useful, but its current `CG-*` IDs and dependency edges are not active authority. Preserve the historical source and use the active roadmap as the implementation sequence.

**Recommended disposition:**
1. Keep the old v1.2-draft and its `CG-*` identifiers as historical material only.
2. Do not import the old gate IDs or their edge graph into the active roadmap.
3. Express each required design contract as a prerequisite/output of the relevant active phase, linked to the canonical OAD/ADR and recorded in that phase's exit criteria.
4. Use joint integration tests after the participating phase implementations are ready; do not create circular dependencies between phase exits and design contracts.
5. If a genuinely reusable cross-phase contract is later required, define it in the owning specification and obtain explicit Owner approval before introducing a new gate ID.

This is a recommendation, not an Owner decision. No existing OAD is closed and no proposed gate is accepted by this document.

## 2. Why this is the recommended approach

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

## 3. Proposed disposition of historical contract gates

| Historical ID | Historical contract | Candidate active roadmap location | Recommendation |
|---|---|---|---|
| CG-0 | Roadmap governance and phase order | Phase 0 governance / roadmap authority | Retire CG identifier; ADR-0009 and the approved roadmap establish authority. Phase 0 retains its own exit criteria; no extra global gate is needed. |
| CG-9 | Catalog and price-reference contract | Phase 9 Shared Catalog; Phase 11 Pricing | Do not preserve as one cross-phase gate. Split catalog decisions to OAD-014 / Phase 9 and price snapshot/tax/rounding decisions to OAD-015 / Phase 11. Keep both open until their owners decide. |
| CG-18 | Audit minimum contract | Cross-cutting design dependency; implementation in Phase 18, with earlier phases consuming approved audit requirements | Retire CG label as active authority. OAD-027 remains the canonical unresolved audit-contract decision. ADR-0011 is not a substitute. Define the required audit contract through OAD-027 and phase-specific exit criteria; do not claim the draft CG-18 contract is approved. |
| CG-11 | Pricing contract: price/tax/service snapshots and rounding | Phase 11 Pricing & Commercial Rules | Retire CG label; resolve OAD-015 and define required pricing invariants in Phase 11 specification and exit criteria. |
| CG-10 | Order command/lifecycle contract | Phase 10 Order Core | Retire CG label; resolve OAD-010 and OAD-029 as applicable; capture command, concurrency, idempotency, and lifecycle requirements in Phase 10 contract and tests. |
| CG-8 | Cash adjustment and cash movement contract | Phase 8 Employee Shift & Cash Session | Retire CG label; resolve OAD-008 and OAD-009. Cash movement and adjustment rules belong to Phase 8; financial correction interactions are separately coordinated with Phase 13. |
| CG-14 | Stock movement type and direction contract | Phase 14 Inventory & Stock Ledger, coordinated with Phases 10 and 13 | Retire CG label; resolve OAD-013 and relevant procurement ownership OAD-016. Record movement types, direction, reversal, and atomicity in Phase 14 specification. Integration checks are joint cross-phase tests, not a separate CG gate. |
| CG-12 | Payment contract: method registry, allocation, retry | Phase 12 Payment Foundation | Retire CG label; resolve OAD-011 and OAD-031. Multi-payment foundation is an approved direction, but detailed allocation, retry, split/partial behavior remain scoped and phased. |
| CG-13 | Correction contract: cancel, void, refund, cash adjustment, payment reversal | Phase 13 Refund, Void & Financial Corrections | Retire CG label; resolve OAD-012 and cross-phase effects with Phases 8, 10, 12, and 14. Keep original-transaction linkage and separate refund lifecycle as approved direction; detailed rules remain open. |
| CG-19 | API conventions: DTOs, errors, correlation, idempotency, pagination | Phase 19 API Contract Stabilization | Retire CG label; resolve OAD-018 and OAD-028. Use Phase 19 specification and exit criteria for API contract requirements. |
| CG-23 | Realtime authorization contract (WebSocket/STOMP) | Phase 15 F&B and Phase 22 Frontend Integration; security dependency | Retire CG label; resolve OAD-023. Realtime access must remain backend-authorized; detailed authentication/subscription contract belongs to the affected API/vertical design and Phase 19/15/22 checkpoints. |

**Important:** This table proposes where the *subject matter* belongs. It does not transfer approval status from the historical draft. The canonical OADs remain open unless their register explicitly says otherwise.

## 4. Recommended rule for cross-phase integration

Use three separate concepts, without reviving the old CG namespace:

1. **Phase prerequisite:** a decision or design artifact required before the dependent work begins. It is recorded in the relevant phase and linked to an OAD/ADR.
2. **Phase exit evidence:** tests, reviews, migration evidence, and operational proof required before that phase can be declared complete.
3. **Joint integration evidence:** tests that span two or more domains/phases, executed after the participating implementations are available. A joint test must not create a dependency cycle by making either phase's exit depend on the other's completed implementation.

The Owner should approve any additional formal cross-phase gate only when the phase-level mechanism demonstrably cannot express the requirement.

## 5. Reconciliation baseline for the 140 historical acceptance criteria

### 5.1 Provenance and preservation

The 140 unique `AC*` identifiers in `PHASE_ACCEPTANCE_EVIDENCE_MATRIX.md` match the 140 unique identifiers in the superseded historical roadmap draft. Their old phase numbers 0–22 correspond numerically and by phase title to the active roadmap's Phase 0–22.

This creates a useful **phase-level correspondence baseline**, but it does not prove that each old criterion remains valid, complete, correctly worded, or appropriate as an active exit criterion.

The historical evidence labels and test references are preserved as historical annotations only. They must not be copied as current implementation evidence without re-running the relevant checks against the current code/schema baseline.

### 5.2 Proposed remapping method

For every historical criterion:
1. Preserve its legacy ID and original wording in the reconciliation record.
2. Map its subject to the same-numbered active phase as the initial candidate location (table below).
3. Review the active phase objective, scope, explicit restrictions, and exit criteria.
4. Assign one disposition:
   - **RETAIN-CANDIDATE:** still required and correctly owned; rewrite as a current, testable criterion before approval.
   - **REVISE:** subject remains relevant, but policy, wording, evidence, or scope must change.
   - **SPLIT:** one historical criterion mixes multiple independent behaviors or domains.
   - **MERGE:** duplicates another criterion or is covered by a clearer criterion.
   - **MOVE:** primary ownership belongs to another active phase; preserve cross-phase links.
   - **DEFER:** valid requirement, but outside current phase/release scope.
   - **RETIRE:** obsolete, contradicted by an Owner-approved direction, or no longer required; record rationale and authority.
   - **OWNER-DECISION:** depends on an unresolved OAD or unapproved policy; do not turn it into an implementation requirement by inference.
5. Write a new current criterion ID only after the Owner approves the remapped set. Keep a permanent cross-reference from the legacy AC ID.
6. Define evidence separately: source baseline, reproducible test/inspection, result, date, and reviewer. A historical status is never automatically promoted.

### 5.3 Phase-level correspondence

| Historical phase | Historical phase name | Active roadmap phase | Candidate active phase name | Historical criteria count | Mapping status |
|---|---|---:|---|---:|---|
| 0 | ARCHITECTURE FEASIBILITY & DOCUMENTATION FREEZE | 5 | 0 | Candidate phase correspondence only; review every criterion before acceptance |
| 1 | DOMAIN & DEPENDENCY INVENTORY | 4 | 1 | Candidate phase correspondence only; review every criterion before acceptance |
| 2 | TENANT / STORE FOUNDATION | 8 | 2 | Candidate phase correspondence only; review every criterion before acceptance |
| 3 | IDENTITY & ACCOUNT LIFECYCLE | 8 | 3 | Candidate phase correspondence only; review every criterion before acceptance |
| 4 | AUTHORIZATION & CAPABILITY FOUNDATION | 5 | 4 | Candidate phase correspondence only; review every criterion before acceptance |
| 5 | BUSINESS PROFILE & CONFIGURATION FOUNDATION | 6 | 5 | Candidate phase correspondence only; review every criterion before acceptance |
| 6 | STORE OPERATIONS & BUSINESS DATE | 5 | 6 | Candidate phase correspondence only; review every criterion before acceptance |
| 7 | TERMINAL & POS SESSION | 5 | 7 | Candidate phase correspondence only; review every criterion before acceptance |
| 8 | EMPLOYEE SHIFT & CASH SESSION | 7 | 8 | Candidate phase correspondence only; review every criterion before acceptance |
| 9 | SHARED CATALOG FOUNDATION | 4 | 9 | Candidate phase correspondence only; review every criterion before acceptance |
| 10 | ORDER CORE | 9 | 10 | Candidate phase correspondence only; review every criterion before acceptance |
| 11 | PRICING & COMMERCIAL RULES | 6 | 11 | Candidate phase correspondence only; review every criterion before acceptance |
| 12 | PAYMENT FOUNDATION | 6 | 12 | Candidate phase correspondence only; review every criterion before acceptance |
| 13 | REFUND, VOID & FINANCIAL CORRECTIONS | 6 | 13 | Candidate phase correspondence only; review every criterion before acceptance |
| 14 | INVENTORY & STOCK LEDGER | 7 | 14 | Candidate phase correspondence only; review every criterion before acceptance |
| 15 | BUSINESS DOMAIN: F&B | 8 | 15 | Candidate phase correspondence only; review every criterion before acceptance |
| 16 | BUSINESS DOMAIN: RETAIL | 4 | 16 | Candidate phase correspondence only; review every criterion before acceptance |
| 17 | BUSINESS DOMAIN: SERVICE | 4 | 17 | Candidate phase correspondence only; review every criterion before acceptance |
| 18 | AUDIT, EVENTS & OBSERVABILITY | 7 | 18 | Candidate phase correspondence only; review every criterion before acceptance |
| 19 | API CONTRACT STABILIZATION | 9 | 19 | Candidate phase correspondence only; review every criterion before acceptance |
| 20 | ARCHITECTURE & PACKAGE MIGRATION COMPLETION | 4 | 20 | Candidate phase correspondence only; review every criterion before acceptance |
| 21 | TEST, SECURITY & PRODUCTION HARDENING | 8 | 21 | Candidate phase correspondence only; review every criterion before acceptance |
| 22 | FRONTEND INTEGRATION & PRODUCT WORKFLOW COMPLETION | 5 | 22 | Candidate phase correspondence only; review every criterion before acceptance |

The matching phase numbers are a starting point only. The row-level crosswalk below is deliberately marked CANDIDATE — REVIEW. It is not an acceptance checklist.

### 5.4 Row-level crosswalk (140 historical criteria)

| Legacy AC ID | Original phase | Candidate active phase | Historical criterion wording | Historical evidence status | Historical evidence reference | Proposed disposition |
|---|---:|---:|---|---|---|---|
| AC0-1 | 0 | 0 | owner approval of the primary roadmap is recorded in the decision log | VERIFIED | ADR-0009; OAD-034 | CANDIDATE — REVIEW |
| AC0-2 | 0 | 0 | every legacy requirement in the preservation matrix has a status (PRESERVED, REPLACED, DEFERRED, REMOVED WITH | NO TAG | — | CANDIDATE — REVIEW |
| AC0-3 | 0 | 0 | every OPEN decision that blocks Phase 1 has an owner decision or an explicit deferral | NO TAG | — | CANDIDATE — REVIEW |
| AC0-4 | 0 | 0 | environments that may contain deployed databases are listed by the owner (OAD-022) | NO TAG | — | CANDIDATE — REVIEW |
| AC0-5 | 0 | 0 | frontend repository access is confirmed or its absence is recorded | NO TAG | — | CANDIDATE — REVIEW |
| AC1-1 | 1 | 1 | every in-scope file has an owner, a disposition, an evidence level, and a migration risk | NO TAG | — | CANDIDATE — REVIEW |
| AC1-2 | 1 | 1 | every V9 table has an owning domain and an entity-mapping status. Known unmapped tables: | NO TAG | — | CANDIDATE — REVIEW |
| AC1-3 | 1 | 1 | dependency edges are reproducible by a documented command | NO TAG | — | CANDIDATE — REVIEW |
| AC1-4 | 1 | 1 | dead-code candidates are listed; none is deleted in Phase 1 | NO TAG | — | CANDIDATE — REVIEW |
| AC2-1 | 2 | 2 | at least two tenants and at least two stores per tenant exist in test data | VERIFIED | AbstractDatabaseIntegrationTest | CANDIDATE — REVIEW |
| AC2-2 | 2 | 2 | cross-tenant read and write are rejected | PARTIALLY VERIFIED | — | CANDIDATE — REVIEW |
| AC2-3 | 2 | 2 | cross-store read and write follow the approved policy | UNRESOLVED | — | CANDIDATE — REVIEW |
| AC2-4 | 2 | 2 | missing or invalid store context is rejected | PARTIALLY VERIFIED | tokenForSoftDeletedStoreIsRejectedByTenantFilter | CANDIDATE — REVIEW |
| AC2-5 | 2 | 2 | background job runs with explicit scope | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC2-6 | 2 | 2 | database relationship integrity tests: composite FK rejects cross-store references; nullable-scope policy is e | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC2-7 | 2 | 2 | no implicit default store or tenant | INFERRED | — | CANDIDATE — REVIEW |
| AC2-8 | 2 | 2 | cross-store tests exist for audit logs, settings, users, and tokens | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC3-1 | 3 | 3 | the creator of an account never receives or sets its permanent password | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC3-2 | 3 | 3 | activation succeeds with a valid token | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC3-3 | 3 | 3 | invalid, expired, and reused tokens are rejected | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC3-4 | 3 | 3 | revoked session and inactive user are rejected | VERIFIED | revokedMembershipBlocksAccessAndRefresh, suspendedUserCannotLogin | CANDIDATE — REVIEW |
| AC3-5 | 3 | 3 | refresh rotation and reuse detection | VERIFIED | refreshRotatesTokensAndNewAccessTokenWorks, reusingRotatedRefreshTokenRevokesWholeSession | CANDIDATE — REVIEW |
| AC3-6 | 3 | 3 | PIN is a separate credential type with lockout and reset | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC3-7 | 3 | 3 | recovery actions are audited with actor and scope | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC3-8 | 3 | 3 | re-creating a previously revoked membership does not produce a database unique-key error | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC4-1 | 4 | 4 | a valid role without the required capability is denied | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC4-2 | 4 | 4 | a capability without the required permission is denied | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC4-3 | 4 | 4 | client-supplied role or claim manipulation cannot grant access | PARTIALLY VERIFIED | — | CANDIDATE — REVIEW |
| AC4-4 | 4 | 4 | an ADMIN cannot create or elevate another ADMIN, per the decision in OAD-024 | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC4-5 | 4 | 4 | every protected endpoint declares its authorization in one place, not in three places | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC5-1 | 5 | 5 | precedence is documented and tested | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC5-2 | 5 | 5 | invalid values are rejected at the API boundary | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC5-3 | 5 | 5 | store overrides do not leak to other stores | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC5-4 | 5 | 5 | profile changes are audited | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC5-5 | 5 | 5 | every key in | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC5-6 | 5 | 5 | no silent default creation on read | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC6-1 | 6 | 6 | store session lifecycle states are as approved | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC6-2 | 6 | 6 | business date is derived from the store policy, not from | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC6-3 | 6 | 6 | overnight and timezone-boundary tests pass | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC6-4 | 6 | 6 | stale sessions are marked and never closed automatically | PARTIALLY VERIFIED | — | CANDIDATE — REVIEW |
| AC6-5 | 6 | 6 | store close does not close employee or cash sessions | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC7-1 | 7 | 7 | terminal identity is server-verified; a client-supplied terminal identifier is ignored or rejected | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC7-2 | 7 | 7 | terminal and store mismatch is rejected | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC7-3 | 7 | 7 | revoked session and disabled terminal are rejected | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC7-4 | 7 | 7 | idle lock and logout are distinct; idle lock requires re-authentication | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC7-5 | 7 | 7 | protected operations require PIN re-authentication where OAD-025 requires it | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC8-1 | 8 | 8 | opening while another OPEN shift exists returns an explicit conflict and changes nothing | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC8-2 | 8 | 8 | close and expense are restricted to the authorized actor per OAD-008 | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC8-3 | 8 | 8 | expected, actual, and variance are computed and asserted | PARTIALLY VERIFIED | addExpenseAndCloseShiftReturnOk | CANDIDATE — REVIEW |
| AC8-4 | 8 | 8 | stale sessions move to review and are never closed automatically | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC8-5 | 8 | 8 | cash movements are represented; no silent cash mutation | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC8-6 | 8 | 8 | open, close, and expense are audited with actor and scope | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC8-7 | 8 | 8 | historical transactions are not modified by any shift operation | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC9-1 | 9 | 9 | ownership, store scope, variant behavior, and extension points are documented | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC9-2 | 9 | 9 | no business-specific attribute is forced into the shared entity without evidence | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC9-3 | 9 | 9 | soft-deleted items are excluded from reads and cannot be written | PARTIALLY VERIFIED | softDeletedItemIsNotListed | CANDIDATE — REVIEW |
| AC9-4 | 9 | 9 | cross-store item and category writes are rejected | VERIFIED | ownerCannotDeleteItemOfAnotherStore, itemCannotBeCreatedInAnotherStoresCategory | CANDIDATE — REVIEW |
| AC10-1 | 10 | 10 | every valid transition succeeds and every invalid transition returns a conflict | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC10-2 | 10 | 10 | duplicate checkout with the same key returns the original order; same key with different payload returns 409 | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC10-3 | 10 | 10 | a concurrent update with a stale | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC10-4 | 10 | 10 | line operations ADD_LINE, SET_QUANTITY, VOID_LINE work and update totals and stock once | PARTIALLY VERIFIED | updateOrderAdjustsStockByQuantityDelta | CANDIDATE — REVIEW |
| AC10-5 | 10 | 10 | omitted items are never silently removed or retained | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC10-6 | 10 | 10 | paying a VOID order is rejected | CONTRADICTED | voidOfNonCashOrderReversesNonCashNotCash | CANDIDATE — REVIEW |
| AC10-7 | 10 | 10 | tenant and store scope on every command | PARTIALLY VERIFIED | ownerOfAnotherStoreCannotVoidOrder, checkoutRejectsItemFromAnotherStore | CANDIDATE — REVIEW |
| AC10-8 | 10 | 10 | order, payment, fulfillment, and kitchen dimensions are stored separately | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC10-9 | 10 | 10 | a client cannot set fulfillment to a state the server has not derived | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC11-1 | 11 | 11 | a line's unit price is immutable after creation, except by an approved and audited command | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC11-2 | 11 | 11 | rounding is documented and tested at boundary values | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC11-3 | 11 | 11 | tax rate and service rate are stored per order | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC11-4 | 11 | 11 | mixed adjustments (discount, tax, service, rounding) produce the documented grand total | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC11-5 | 11 | 11 | discount requires approval per policy and is audited | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC11-6 | 11 | 11 | a settings change does not alter an existing order's total | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC12-1 | 12 | 12 | an unregistered payment method is rejected | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC12-2 | 12 | 12 | partial and split payments allocate correctly; remaining balance is correct | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC12-3 | 12 | 12 | duplicate and retried payments are idempotent | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC12-4 | 12 | 12 | a failed payment does not change the balance | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC12-5 | 12 | 12 | concurrent payments on one order produce a correct balance | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC12-6 | 12 | 12 | a payment never changes the order lifecycle except through the approved transition | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC13-1 | 13 | 13 | each correction type is distinct in data and in API | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC13-2 | 13 | 13 | every correction references its original transaction | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC13-3 | 13 | 13 | partial refund cannot exceed the refundable amount | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC13-4 | 13 | 13 | void after shift close creates an adjustment in the current shift and does not change the closed shift | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC13-5 | 13 | 13 | every correction records actor, reason, and approver | PARTIALLY VERIFIED | — | CANDIDATE — REVIEW |
| AC13-6 | 13 | 13 | inventory effect of each correction follows the rule in OAD-013 | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC14-1 | 14 | 14 | ledger reconciles to balance for every item after any sequence of operations | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC14-2 | 14 | 14 | every movement has a non-null actor | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC14-3 | 14 | 14 | concurrent sales do not oversell beyond the negative-stock policy | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC14-4 | 14 | 14 | a duplicate command does not create a second movement | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC14-5 | 14 | 14 | a failed operation leaves no partial movement | PARTIALLY VERIFIED | checkoutRejectsItemFromAnotherStore | CANDIDATE — REVIEW |
| AC14-6 | 14 | 14 | REFUND, RESTOCK, TRANSFER, WASTE are supported | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC14-7 | 14 | 14 | movement direction does not depend on the sign of the quantity argument | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC15-1 | 15 | 15 | pay-first and pay-later behave per capability | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC15-2 | 15 | 15 | item lifecycle moves OPEN, PREPARING, READY, SERVED in order; no backward move | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC15-3 | 15 | 15 | a kitchen station sees only its own queue | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC15-4 | 15 | 15 | item changes after dispatch follow the OAD-010 rule | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC15-5 | 15 | 15 | fulfillment is derived from item states and cannot be set directly by the client | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC15-6 | 15 | 15 | recipe consumption follows the OAD-013 timing and is recorded with a recipe revision | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC15-7 | 15 | 15 | a realtime subscription requires authentication and authorization for tenant, store, and station | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC15-8 | 15 | 15 | a KITCHEN user cannot read payment or total fields | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC16-1 | 16 | 16 | barcode is unique within a store and never across stores | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC16-2 | 16 | 16 | retail checkout completes and reconciles to payment | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC16-3 | 16 | 16 | a return reverses stock per OAD-013 and records the original sale | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC16-4 | 16 | 16 | exchange is recorded as return plus sale with a single reference | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC17-1 | 17 | 17 | booking conflicts are rejected | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC17-2 | 17 | 17 | availability changes do not orphan existing bookings | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC17-3 | 17 | 17 | cancellation and reschedule follow the policy and are audited | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC17-4 | 17 | 17 | service completion updates fulfillment state only | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC18-1 | 18 | 18 | identity, permission, money, stock, shift, and configuration changes each produce an audit record with actor a | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC18-2 | 18 | 18 | audit is written in the same transaction as the business change, or is guaranteed by outbox, per OAD-019 and O | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC18-3 | 18 | 18 | audit records never store a null actor for an authenticated action. `CONTRADICTED` (VERIFIED: | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC18-4 | 18 | 18 | event retry and duplicate delivery are tested | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC18-5 | 18 | 18 | correlation ID appears in logs and error responses | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC18-6 | 18 | 18 | health and metrics endpoints exist and are protected | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC18-7 | 18 | 18 | sensitive data is filtered from logs | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC19-1 | 19 | 19 | no endpoint accepts or returns a persistence entity | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC19-2 | 19 | 19 | every request body is validated at the boundary | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC19-3 | 19 | 19 | HTTP status follows the approved table and is tested for each mapping | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC19-4 | 19 | 19 | every error has a stable code and a correlation ID | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC19-5 | 19 | 19 | idempotency contract is tested for same-key same-payload and same-key different-payload | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC19-6 | 19 | 19 | list endpoints enforce a maximum page size | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC19-7 | 19 | 19 | OpenAPI matches runtime behavior | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC19-8 | 19 | 19 | frontend consumers are mapped for every changed endpoint | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC19-9 | 19 | 19 | no error response contains exception text, SQL, stack traces, or secrets | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC20-1 | 20 | 20 | no forbidden core-to-business dependency | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC20-2 | 20 | 20 | no unexplained package cycle | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC20-3 | 20 | 20 | each moved module passes its characterization tests, build, and runtime checks | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC20-4 | 20 | 20 | legacy packages are deprecated with a removal date tied to a passing migration | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC21-1 | 21 | 21 | every release-critical risk is closed or accepted by the owner in writing | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC21-2 | 21 | 21 | production configuration uses | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC21-3 | 21 | 21 | no literal secret exists in source or test resources | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC21-4 | 21 | 21 | concurrency tests for order, shift, stock, and idempotency pass repeatedly | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC21-5 | 21 | 21 | fresh-install and upgrade migrations are tested on representative data (OAD-017) | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC21-6 | 21 | 21 | backup and restore are rehearsed and documented | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC21-7 | 21 | 21 | health, metrics, and logs are available and protected | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC21-8 | 21 | 21 | smoke test and integration tests use the baseline engine version | CONTRADICTED | — | CANDIDATE — REVIEW |
| AC22-1 | 22 | 22 | frontend inventory exists and is reviewed | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC22-2 | 22 | 22 | every protected action is rejected by the backend when unauthorized, regardless of UI state | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC22-3 | 22 | 22 | critical end-to-end workflows pass against real backend data | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC22-4 | 22 | 22 | no mock data is used in a production workflow | UNVERIFIED | — | CANDIDATE — REVIEW |
| AC22-5 | 22 | 22 | error, loading, and empty states are handled for each workflow | UNVERIFIED | — | CANDIDATE — REVIEW |

## 6. Cross-cutting review priorities

These topics must be reviewed across their owning phases rather than blindly retained under one legacy phase:

- **Tenant/store scope and authorization:** Phases 2–4, 7, 9–10, 15–17, 19. Reconcile with OAD-001–004 and OAD-024.
- **Identity, PIN, approvals, and account lifecycle:** Phases 3–4 and 7; reconcile with OAD-004 and OAD-025.
- **Cash, shift, and financial correction:** Phases 8, 12–14, 18; reconcile with OAD-008, OAD-009, OAD-012, OAD-027, and OAD-035.
- **Order, pricing, payment, refund, and stock integrity:** Phases 10–14; reconcile with OAD-010–013, OAD-015, and OAD-031. Preserve the Owner-approved multi-payment foundation and original-payment-linked refund direction, while keeping detailed allocation and correction policies open.
- **F&B workflow, recipes, kitchen and realtime authorization:** Phases 14–15 and 22; reconcile with OAD-013, OAD-023, OAD-029, and OAD-030.
- **API contracts, error semantics, and compatibility:** Phase 19; reconcile with OAD-018 and OAD-028.
- **Deployment, schema, backup, and production security:** Phases 0, 20–21; reconcile with OAD-017, OAD-022, and OAD-032.
- **Financial finalization:** OAD-035 remains open. ADR-0011 records only limited high-level coordination direction; it does not approve a detailed financial-finalization contract or assign a roadmap phase.

The cross-cutting links are review prompts, not a change to the OAD register's `Blocks:` fields.

## 7. Owner decisions requested

Please decide explicitly on these items before the proposal is treated as current governance:

| Decision | Recommendation | Owner response required |
|---|---|---|
| R-01: Historical CG catalogue | Retire as active gate namespace; preserve draft as historical. Express required contracts in phase specifications/exit criteria. | ACCEPT / MODIFY / REJECT |
| R-02: 140 historical ACs | Preserve as historical baseline; approve row-by-row remapping and rewriting before any become active acceptance criteria. | ACCEPT / MODIFY / REJECT |
| R-03: Phase correspondence | Use same-numbered Phase 0–22 as candidate mapping baseline, subject to row-level disposition. | ACCEPT / MODIFY / REJECT |
| R-04: Evidence statuses | Keep historical statuses and test references as annotations; require fresh evidence before current verification. | ACCEPT / MODIFY / REJECT |
| R-05: Future cross-phase gates | Introduce a new formal gate only for a demonstrable cross-phase contract, with explicit source, owner approval, and cycle-safe dependencies. | ACCEPT / MODIFY / REJECT |

Until these decisions are made, the current historical matrices remain provisional and the active roadmap remains unchanged.

## 8. Scope and non-effects

This proposal:
- does not edit the approved roadmap;
- does not accept, reject, or close any ADR/OAD;
- does not promote any historical evidence status;
- does not declare any phase complete;
- does not authorize implementation, schema, API, or frontend changes;
- does not rename or delete historical files.

It is a decision-support artifact only.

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
| 0.1 | 2026-11-06 | Initial recommendation and candidate 140-criterion phase correspondence; no Owner decision recorded | PROPOSED |
