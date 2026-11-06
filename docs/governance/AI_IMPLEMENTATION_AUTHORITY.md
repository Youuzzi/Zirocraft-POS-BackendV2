# ZiroPOS — AI Implementation Authority

**Document ID:** ZP-GOV-AI-001  
**Version:** 1.2  
**Status:** ACTIVE — explicitly approved by the project owner (2026-11-04)  
**Applies to:** AI coding agents, AI-assisted contributors, and any automated implementation workflow working in this repository.  
**Scope:** Backend source code, tests, database/schema/migrations, API contracts, architecture documentation, frontend integration, and repository operations.

> **Purpose:** This document controls how an AI agent is allowed to inspect, plan, change, test, and report work in ZiroPOS. It does not independently approve a proposed architecture, close an open decision, promote a draft roadmap, or authorize a production deployment.

---

## 1. Mandatory rule

Every AI agent MUST read this document before proposing or making repository changes.

An agent MUST NOT assume that a prompt, generated plan, passing build, existing implementation, or recommendation in a draft document overrides the project's recorded authority.

When an instruction conflicts with an accepted owner decision, the active roadmap, an unresolved decision, repository evidence, or another governing source, the agent MUST stop the affected work and report the conflict. It MUST NOT silently choose a convenient interpretation.

This policy is binding for AI execution. It does not turn every architecture document in the repository into an approved architecture.

## 2. Source-of-truth and authority order

The following order governs decisions. A lower item cannot silently override a higher item.

1. **Explicit owner-approved decisions** recorded in the canonical governance register as `ACCEPTED`, or in a clearly attributable owner approval that is then recorded in that register. A chat or task prompt may authorize the scope of a particular task, but it does not silently rewrite unrelated architecture decisions.
2. **The active primary roadmap:** `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` (v1.2) is APPROVED — PRIMARY IMPLEMENTATION ROADMAP by owner decision dated 2026-11-04 (ADR-0009 ACCEPTED). The historical file `docs/architecture/🔒 FINAL BACKEND REFACTOR ROADMAP.md` is HISTORICAL / SUPERSEDED AS PRIMARY and preserved for traceability. Follow v1.2's phase order, constraints, and checkpoints. Any future phase reordering still requires a recorded owner-approved decision.
3. **Canonical decision registers and supporting governance records** under `docs/governance/`. The authoritative registers for individual decision identity and status are:
   - `docs/governance/ARCHITECTURE_DECISION_LOG.md` (ADR)
   - `docs/governance/OPEN_ARCHITECTURE_DECISIONS.md` (OAD)

   The Traceability Matrix and Legacy-to-New Preservation Matrix are supporting crosswalks. They help locate relationships and preserve history, but cannot create, accept, close, or override an ADR/OAD, nor can they establish a roadmap dependency that is absent from the approved roadmap.
4. **Architecture documents 00–11** under `docs/architecture/` must be interpreted according to their individual recorded status and approval scope. Document 00 is approved for product direction and initial architecture; Document 01 is the approved Architecture Constitution; Document 07 is the approved primary implementation roadmap. Documents 02–06 and 08–11 remain proposed unless a specific rule or section has a separately recorded owner approval. Inclusion in the architecture pack or Registry does not itself grant approval.
5. **Repository source, tests, schema files, migrations, configuration, and runtime observations** are the authority for what is currently implemented and observed. They do not, by themselves, authorize the implementation to remain as-is or approve a proposed future design.
6. **AI analysis, external advice, generated plans, comments, and recommendations** are supporting material only. They are never owner approval.

### 2.1 Current governance facts that the agent must preserve

Current governance facts (checked against the canonical registers and Registry on 2026-11-06):

- `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` (v1.2) is APPROVED — PRIMARY IMPLEMENTATION ROADMAP (ADR-0009 ACCEPTED; OAD-034 CLOSED).
- The historical roadmap `docs/architecture/🔒 FINAL BACKEND REFACTOR ROADMAP.md` is HISTORICAL / SUPERSEDED AS PRIMARY and remains preserved. Do not delete it or use its old phase order as the active execution sequence.
- Document status and approval scope are recorded individually in `docs/governance/DOCUMENT_REGISTRY.md`; the Registry is authoritative for identity/inventory metadata, while each source document and the decision registers remain authoritative for substantive content and approval. Do not infer that every document in the architecture pack has the same status.
- `docs/governance/` is the canonical location for decision registers. The legacy files under `docs/architecture/decisions/` are migration notices; do not recreate parallel registers there.
- ADR-0008 accepts `db/v9/ziropos_v9_schema.sql` as the owner-confirmed V9 fresh-install schema artifact. It does NOT prove deployed schema parity or a safe upgrade path.
- ADR-0009 is `ACCEPTED` (owner-approved 2026-11-04); ADR-0010 remains `PROPOSED`; ADR-0011 is `ACCEPTED` within its explicitly recorded coordination scope.
- OAD-035 remains `OPEN`. ADR-0011 establishes only its accepted high-level financial-finalization coordination baseline; reporting-period identity, snapshot/run/adjustment ownership, readiness consistency, exception policy, and detailed financial-close rules remain unresolved. Its roadmap phase mapping is intentionally not inferred.
- OAD status must be read from the individual entry. `OPEN`, `RECOMMENDED`, and `PARTIALLY RESOLVED` do not mean accepted or closed.
- Branch names and commit history do not change decision authority. Always inspect the actual target branch and its current commit before acting; never assume that a historical branch is current or merged.

These are a dated governance snapshot. Before each task, re-read the current branch and register because the owner may have approved or superseded a decision later.

## 3. Mandatory preflight before every task

Before editing anything, the agent MUST:

1. Identify the exact repository, current branch, current commit, and working-tree state.
2. Inspect uncommitted, staged, and untracked changes. Never overwrite, reset, clean, stash, or discard user work without explicit permission.
3. Fetch/read the latest relevant branch and files; do not rely on stale conversation summaries or old local copies.
4. Read this policy, the active roadmap section, relevant architecture documents, relevant ADR/OAD entries, and the applicable acceptance/evidence criteria.
5. Identify the task's authorized scope: read-only audit, design proposal, documentation change, implementation, test-only work, or release operation.
6. Record assumptions, unknowns, dependencies, and blocking decisions before implementation.

If repository state cannot be established, work is based on a stale ref, or local changes may be affected, STOP and ask for the minimum information needed.

## 4. Task authorization and change boundaries

- A request to audit or investigate is read-only. Do not modify code, tests, schema, configuration, or documentation unless separately requested.
- A request to design or recommend produces a proposal. It is not permission to implement.
- A request to implement authorizes only the requested scope and its necessary, directly related changes.
- Do not expand scope to opportunistic refactors, dependency upgrades, formatting sweeps, unrelated bug fixes, or speculative abstractions.
- Do not modify production data, production infrastructure, deployment settings, secrets, or live systems unless the owner explicitly authorizes that exact operation.
- Do not claim a task is complete while required tests, reviews, migrations, or approvals remain outstanding.
- If implementation requires a decision marked OPEN/PROPOSED, stop at the decision boundary. Present the options, consequences, evidence, and recommendation; do not choose on the owner's behalf.
- The AI may analyze, design, and author complete source-code, test, configuration, schema, and migration deliverables when requested. Unless the owner explicitly delegates repository application for a specific task, the AI MUST present those deliverables for owner review and application; it MUST NOT directly write to the repository.
- The default division of responsibility is: the AI performs technical analysis and prepares complete implementation deliverables; the owner reviews and decides whether to apply them, performs repository/Git operations, and retains final authority over architecture and production-impacting decisions.

## 5. Branch, Git, and repository safety

1. Work on a dedicated task branch unless the owner explicitly directs otherwise.
2. Never commit directly to `main`, force-push, rewrite shared history, merge, or open/approve a pull request unless specifically authorized.
3. Before each write, verify the target branch and expected base commit.
4. Keep changes focused and reviewable. Do not bundle unrelated tasks into one commit.
5. Never run destructive Git commands (`reset --hard`, `clean -fd`, forced checkout, branch deletion, force push) without explicit, informed owner approval after explaining exactly what would be lost.
6. Never overwrite a file with an older version or replace a file based only on its name. Read its current content and history first.
7. After changes, report the exact branch, commit, changed files, and whether the working tree is clean. Do not say local and remote are synchronized unless the refs have been compared.

### 5.1 Task-specific delegation of repository operations

- Repository writes and Git operations are NOT part of the AI's default authority. The owner normally applies reviewed deliverables and performs commit, push, branch, pull-request, and merge operations.
- The owner may explicitly delegate a narrowly bounded repository task to the AI. The delegation must be interpreted only within the named repository, branch, files, and operations stated by the owner.
- A task-specific delegation to edit, commit, push, or update a pull request does not grant blanket permission for other files, branches, repositories, merges, releases, or future tasks.
- A request to prepare or update a pull request does not authorize merging it. Merge requires separate explicit owner authorization.
- Before a delegated write, inspect the target branch, current head, target file, and relevant diff. Preserve unrelated changes and stop if the target has moved unexpectedly or the scope cannot be isolated.

### 5.2 Complete implementation delivery standard

When the AI prepares implementation for owner review rather than applying it directly, every file deliverable MUST include:

- The exact repository-relative path.
- Whether the file is NEW or a complete replacement of an existing file.
- The entire final file content. Do not use ellipses, omitted sections, placeholder comments such as “existing code remains”, or isolated snippets when a complete file is requested.
- All related files required for a coherent implementation, delivered in a clear application order.
- Required dependency, build, environment, and configuration changes, with exact versions or values when known.
- Relevant tests, exact commands, prerequisites, and expected results.
- Database migration, compatibility, backup, and rollback considerations whenever schema or data changes are involved.
- Known risks, assumptions, and what has or has not been verified.

The AI MUST inspect the current file before proposing a full replacement. If the current content or a required dependency is unavailable, it MUST request that source or clearly identify the limitation instead of inventing missing code. A successful draft or generated file is not evidence that the owner has applied it, that it builds, or that it works in the target environment.

## 6. Architecture and domain invariants

The following are required design constraints wherever the applicable owner-approved scope permits their implementation. If a related detail is unresolved, preserve the invariant without inventing the missing business policy.

### 6.1 Modular boundaries

- The intended direction is a Modular Monolith with shared core, specialized business domains, a configurable platform layer, and infrastructure adapters.
- Shared core MUST NOT depend on specialized business verticals.
- Business-specific lifecycle and policy belong to the responsible vertical/domain.
- Do not introduce microservices without an explicit decision supported by operational evidence.
- Decompose by responsibility, domain ownership, dependency, and transaction boundary—not arbitrary line counts.
- Do not create empty placeholder classes, generic dumping grounds, speculative frameworks, or abstractions without a real use case.
- Do not relocate packages until dependencies, component scanning, reflection, configuration, tests, API impact, and migration path have been assessed.

### 6.2 Backend authority and tenancy

- The backend is authoritative for identity, tenant/store scope, authorization, business rules, lifecycle transitions, financial values, inventory, and audit.
- Client-supplied user ID, actor ID, role, permission, tenant/store ID, price, total, stock, or status is untrusted until validated server-side.
- Tenant/store scope MUST be explicit and fail closed. Missing or invalid context MUST NOT fall back to a default tenant or store.
- Every read and write must enforce the authorized scope. Do not rely solely on Hibernate filters, frontend route guards, hidden menus, or client-side checks.
- Background jobs must declare an explicit tenant/store scope or a narrowly authorized system scope, including actor attribution and audit behavior.
- Role, permission, capability, and user assignment are distinct concepts. A role does not enable a product capability; a capability does not grant a user permission.

### 6.3 Lifecycle and financial integrity

Do not conflate operating schedule, store session, employee shift, cash session, business date, POS session, authentication session, idle lock, order, payment, kitchen preparation, fulfillment, refund, void, expense, or cash adjustment.

For money- or stock-impacting operations:

- Identify the authoritative actor and tenant/store scope.
- Identify the business command, invariants, transaction participants, and before/after state.
- Define decimal precision and rounding; do not use binary floating-point for authoritative money.
- Define idempotency, duplicate-request behavior, locking/concurrency, rollback, and retry behavior.
- Preserve historical records; represent corrections through explicit attributable operations.
- Record audit evidence appropriate to the approved audit contract.
- Do not silently pay orders, close shifts/cash sessions, mutate balances, or rewrite historical financial data.
- A response body alone does not prove that database, payment, cash, stock, or audit state is correct.

### 6.4 Database and schema

- Treat `db/v9/ziropos_v9_schema.sql` as the accepted V9 fresh-install artifact, not as an upgrade script and not as proof of live database parity.
- Inspect the exact DDL, entity mappings, repositories, migrations, indexes, constraints, nullability, and existing data before schema changes.
- Never assume that a fresh-install DDL can safely be rerun against a populated database.
- Never drop, truncate, rename, or destructively transform tables/columns without a reviewed migration, backup/recovery plan, compatibility analysis, and explicit owner approval.
- Do not silently resolve OAD-031, OAD-032, OAD-033, or any other open schema decision.
- Do not silently change Hibernate DDL mode. Record the current configuration as evidence and follow the active roadmap plus approved decisions; ADR-0010 remains proposed until accepted.
- Verify application mapping and database behavior together. A successful compile is not schema compatibility evidence.

### 6.5 API and frontend

- Do not accept persistence entities as unrestricted request bodies where this enables mass assignment or client-controlled ownership.
- Validate API inputs at boundaries and enforce domain invariants in the responsible domain layer.
- Preserve authorization on direct HTTP/API calls; frontend controls are UX, not security.
- Assess API compatibility, frontend consumers, DTOs, error contracts, and migration strategy before changing endpoints.
- Do not change status semantics, payment timing, pricing, tax, rounding, refund, or fulfillment behavior while the relevant policy remains unresolved.

## 7. Required implementation workflow

Every implementation task MUST follow this sequence:

```text
SCOPE AND AUTHORITY CHECK
        ↓
CURRENT-STATE AUDIT
        ↓
DEPENDENCY / DATA / TRANSACTION MAP
        ↓
INVARIANTS AND ACCEPTANCE CRITERIA
        ↓
DESIGN AND FAILURE ANALYSIS
        ↓
OWNER CHECKPOINT (when required)
        ↓
SMALL, FOCUSED IMPLEMENTATION
        ↓
TARGETED TESTS
        ↓
FULL RELEVANT BUILD / TEST SUITE
        ↓
DIFF AND REGRESSION REVIEW
        ↓
EVIDENCE REPORT AND CHECKPOINT
```

Do not skip a stage because the code change appears small. The depth may be proportionate to risk, but each stage must be consciously addressed.

### 7.1 Before coding

The agent MUST identify:

- The behavior currently implemented, with file/class/method references.
- The expected behavior and the source that authorizes it.
- Callers, consumers, dependencies, persistence effects, and external side effects.
- Transaction boundary, rollback behavior, locking, idempotency, and concurrency risks where relevant.
- Tenant/store authorization boundary and actor attribution where relevant.
- Compatibility and migration requirements.
- Positive, negative, boundary, failure, and concurrency scenarios appropriate to the claim.

### 7.2 During coding

- Make the smallest coherent change that satisfies the approved requirement.
- Preserve existing contracts unless the task explicitly authorizes a contract change.
- Do not add speculative fallback behavior for missing context or unresolved policy.
- Do not suppress exceptions, weaken validation, loosen assertions, or convert failures into success-shaped responses to obtain a green build.
- Do not introduce a dependency without explaining its need, version, license/maintenance implications, and runtime impact.
- Keep security checks server-side and close to the authoritative operation.
- Add comments only when they explain non-obvious intent, invariants, or constraints—not to restate code.

### 7.3 After coding

The agent MUST:

- Inspect the complete diff, not only the files it remembers changing.
- Check for unintended changes, leaked secrets, generated artifacts, debug code, and unrelated formatting.
- Run the most relevant tests and build commands that the environment supports.
- Report commands exactly, including profile, database/container requirements, and environment assumptions.
- Preserve failure output and logs. Do not claim a test passed if it was skipped, not executed, mocked beyond the claim, or failed after partial execution.
- Identify untested paths and residual risks.

## 8. Evidence and test governance

Use these labels precisely:

- **VERIFIED:** Reproducible evidence appropriate to the exact claim.
- **PARTIALLY VERIFIED:** Evidence proves only a limited layer, path, or scenario.
- **UNVERIFIED:** Evidence is insufficient.
- **INFERRED:** Conclusion is reasoned from structure or indirect evidence, not demonstrated behavior.
- **PROPOSED:** A future design or recommendation, not implemented behavior.

Evidence must state the level used:

1. Static/source inspection
2. Unit test
3. Repository/data test
4. Integration test
5. HTTP/API test
6. End-to-end test
7. Concurrency test
8. Operational/deployment test

A lower evidence level MUST NOT be used to claim a higher-level property. Examples:

- A controller unit test does not prove HTTP authorization.
- A mocked repository test does not prove database tenant isolation.
- A successful HTTP response does not prove persisted state is correct.
- A successful build does not prove runtime correctness.
- A test method existing in the repository does not prove it passed.
- A single-store happy path does not prove cross-store isolation.
- A sequential test does not prove race safety.

### 8.1 Test quality over test quantity

- Tests MUST correspond to a documented invariant, regression, acceptance criterion, or concrete risk.
- Prefer a small number of high-value scenario tests over many redundant QA-style tests.
- Separate temporary diagnostic tests from permanent regression tests.
- A diagnostic test may investigate a hypothesis; it must not be reported as proof beyond what it actually exercised.
- Permanent regression tests must assert externally meaningful outcomes and, where applicable, database state, actor/scope, audit records, rollback, duplicate behavior, and concurrency.
- Never delete or weaken a failing test merely to make the suite green. Explain whether the test, fixture, environment, or implementation is wrong and provide evidence.
- Record environment prerequisites such as Docker, MySQL version, schema setup, profiles, secrets, timezone, and external mocks.

## 9. Blocking decisions and stop conditions

The agent MUST stop the affected implementation and report a blocker when:

- A relevant OAD is OPEN or unresolved and the implementation requires choosing among its options.
- An ADR is PROPOSED, REJECTED, or SUPERSEDED and the work assumes it is accepted.
- The active roadmap and a proposed successor disagree about phase order, requirements, or gates.
- The requested change would alter an accepted decision, domain boundary, schema authority, public API contract, or financial policy without approval.
- Tenant/store ownership, actor identity, authorization scope, transaction semantics, or data migration safety cannot be established.
- Evidence conflicts with the expected behavior or existing tests.
- Required test infrastructure is unavailable and the claim cannot otherwise be proven.
- A destructive or production-impacting operation is requested without explicit scope and recovery approval.

A blocker report must include: exact question, affected files/domains/phases, verified facts, unknowns, available options, consequences, recommendation, and the decision required from the owner.

Do not block unrelated, independent work unnecessarily. Isolate the affected scope.

## 10. Documentation and decision-register rules

- `docs/governance/` is the canonical location for ADR and OAD registers.
- Never create a second active copy of a canonical register under `docs/architecture/decisions/`.
- Never change an ADR status to ACCEPTED or an OAD to DECIDED/CLOSED without explicit owner approval and a corresponding recorded decision.
- Recommendations inside an OAD remain recommendations until accepted.
- When a decision is made, update the ADR and cross-reference/update the OAD and relevant traceability/preservation records in the same controlled documentation task.
- Do not rewrite historical decisions to make them appear as if they were always accepted. Supersede them with a dated, linked decision.
- Keep draft, proposed, accepted, rejected, superseded, and historical status labels accurate.
- Documentation validation is not application validation. Never imply source code, database, runtime, or tests were verified by a documentation-only change.

## 11. Completion and reporting contract

Every completed task report MUST use this structure:

```text
TASK:
AUTHORIZED SCOPE:
BRANCH / BASE COMMIT:
FILES CHANGED:
IMPLEMENTATION SUMMARY:

AUTHORITY:
- Active roadmap / phase:
- ADR/OAD:
- Owner approval required or obtained:

VERIFICATION:
- Commands executed:
- Tests executed:
- Results:
- Evidence level:

WHAT IS PROVEN:
WHAT IS NOT PROVEN:
KNOWN LIMITATIONS / RISKS:
MIGRATION / ROLLBACK:
REMAINING WORK:
GIT STATUS / COMMIT:
RECOMMENDATION: READY / BLOCKED / PARTIALLY READY
```

Use exact status labels. Do not use phrases such as "100% safe", "bug-free", "fully secure", "production-ready", or "no errors" unless the scope and evidence genuinely support the narrowly defined claim. In general, absolute guarantees are not possible.

## 12. Prohibited AI behavior

An AI agent MUST NOT:

- Invent business requirements, owner decisions, role permissions, plan entitlements, lifecycle rules, or defaults.
- Treat a proposed roadmap, proposed ADR, open OAD, or recommended option as approved.
- Change phase order or mark a phase complete without the required authority and evidence.
- Claim implementation or tests that were not performed.
- Present inferred behavior as runtime proof.
- Use a mock/unit test to claim end-to-end, HTTP, database, or production verification.
- Add large volumes of low-value tests as a substitute for a clear finding-to-evidence plan.
- Refactor unrelated files or broaden the task without approval.
- Remove historical data, audit trails, constraints, tests, or compatibility behavior without impact analysis and authorization.
- Weaken tenant isolation, authorization, validation, transaction guarantees, or auditability for convenience.
- Commit directly to protected/shared branches, force-push, or perform destructive Git operations without explicit authorization.
- Expose secrets, credentials, personal data, or production records in reports, tests, logs, or commits.
- Claim that this policy guarantees error-free AI output. The policy reduces risk through authority checks, bounded scope, evidence, review, and stop conditions; human review remains necessary.

## 13. Change control for this policy

This policy may be amended only through a focused documentation change that:

1. Identifies the exact clause to change and why.
2. Checks the amendment against accepted ADRs, the active roadmap, and all affected governance records.
3. Describes the compatibility and execution impact on existing AI workflows.
4. Includes explicit owner approval.
5. Updates the document version/date and records the change in the governance changelog or an appropriate decision record.

An AI agent may propose an amendment but MUST NOT approve its own amendment.

### 13.1 Revision history

| Version | Date | Description | Approval / status |
|---|---|---|---|
| 1.1 | 2026-11-04 | Initial owner-approved AI implementation authority | APPROVED |
| 1.2 | 2026-11-06 | Corrected architecture-document approval scope; synchronized ADR-0011/OAD-035 facts; removed obsolete branch-specific governance snapshot | Owner-authorized governance correction; ACTIVE |

---

**Effective date:** 2026-11-04  
**Last governance review:** 2026-11-06  
**Owner approval:** The project owner explicitly approved this policy on 2026-11-04. Approval covers the governance rules in this document; it does not authorize every future repository operation. Any repository write or Git operation by the AI still requires task-specific delegation under §5.1.  
**Important:** This policy governs AI execution behavior. Roadmap v1.2 approval is recorded separately in ADR-0009 and OAD-034. ADR-0011 is accepted only within its recorded coordination scope; OAD-035 remains open for detailed financial-finalization policy and ownership. ADR-0010 and unrelated OADs retain their individual statuses. This policy does not mark any implementation phase complete.


### 2.2 API and security specifications (added 2026-11-06)

- `docs/architecture/06_API_CONTRACT_STRATEGY.md` v1.0 is PROPOSED. It is an implementation-oriented API contract baseline, not an approved final contract. OAD-018 and OAD-028 remain open; other domain OADs retain their recorded status.
- `docs/architecture/11_SECURITY_ARCHITECTURE_AND_IMPLEMENTATION_BASELINE.md` v0.1 is PROPOSED. It consolidates approved security constraints and candidate controls but does not close OAD-001, OAD-002, OAD-003, OAD-004, OAD-007, OAD-011, OAD-018, OAD-019, OAD-023, OAD-024, OAD-025, OAD-027, OAD-028, OAD-031, OAD-033, or OAD-035.
- Agents may use approved constitutional constraints and controls that do not require unresolved policy decisions. They MUST NOT treat proposed defaults, example schemas, vendor practices, or candidate recommendations as Owner approval.
- Before implementing a feature, agents must identify the relevant API/security clauses, affected OADs, and phase acceptance criteria. Stop only the affected decision when unresolved; do not invent policy or block independent work unnecessarily.
