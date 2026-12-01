# Official Documentation Alignment and Engineering Documentation Standard

**Document ID:** ZP-REBUILD-016  
**Version:** 1.0  
**Status:** PROPOSED ENGINEERING GOVERNANCE STANDARD — OWNER REVIEW REQUIRED  
**Applies to:** ZiroCraft POS BackendV2, new `com.zirocraft.pos` Modular Monolith  
**Supersedes:** None  
**Related:** ZP-REBUILD-010 through ZP-REBUILD-015, ZP-ARCH-006, ZP-ARCH-011, Open Architecture Decision Register

## 1. Purpose

This document records the official technical references used to mature the POS architecture documentation and defines how those references are applied to the product. It is not a mandate to adopt every framework feature, cloud architecture, security control, or vendor pattern verbatim.

The governing hierarchy is:

1. **Product invariants and owner-approved decisions** define what the POS must be and what the product is allowed to do.
2. **Standards and official specifications** define interoperable technical semantics where applicable.
3. **Framework and tool documentation** explains how to implement or verify those semantics in the chosen stack.
4. **Vendor guidance and security practices** provide threat models and design options, not automatic product decisions.
5. **Repository documentation** translates the above into explicit POS-specific boundaries, implementation gates, and evidence requirements.

If a framework recommendation conflicts with a product invariant or an accepted OAD, the product decision wins unless the owner explicitly changes it. If a source is guidance rather than a normative standard, documents must label it as guidance.

## 2. Product context that governs documentation choices

All architecture and technical documentation must preserve these invariants:

- ZiroCraft POS and ZiroCraft WMS are independent, equal standalone products. They have separate backends, databases, tenant and identity domains, authorization, customers, and workflows.
- POS owns outlet/store inventory. WMS owns warehouse inventory. POS sales do not directly mutate WMS inventory.
- The POS backend is a Modular Monolith, not a microservices system.
- The new Java namespace is exactly `com.zirocraft.pos`. The legacy `com.zirocraft.billingsoftware` namespace is temporary reference/runtime during migration and must not become a dependency of new code.
- POS `platform` means the tenant-facing POS SaaS product area (profile, capability, subscription experience); it is not the central platform operator control plane.
- Tenant membership, store assignment, role assignment, permissions, capabilities, and active operational context are distinct concepts.
- Platform operator roles remain separate from POS tenant roles.
- Security, financial integrity, auditability, localization, multi-device operation, and future offline/online resilience must be designed into the product rather than added as UI-only concerns.
- An open OAD is not an accepted decision. A recommendation, proposal, draft, test placeholder, or documentation statement cannot silently close it.

These invariants are the relevance filter for all external references.

## 3. Official reference map by documentation type

### 3.1 Modular Monolith and module boundaries

**Primary references**
- Spring Modulith Fundamentals: https://docs.spring.io/spring-modulith/reference/fundamentals.html
- Spring Modulith Module Verification: https://docs.spring.io/spring-modulith/reference/verification.html
- Spring Modulith Module Testing: https://docs.spring.io/spring-modulith/reference/testing.html
- ArchUnit User Guide: https://www.archunit.org/userguide/html/000_Index.html

**What the sources establish**
- A logical application module exposes a deliberate API and keeps implementation internals hidden.
- Module relationships should be explicit and acyclic; verification can reject cycles and access to internal packages.
- Module-level integration tests can bootstrap one module or its selected dependencies.
- ArchUnit checks package/class dependencies, layers, slices, and cycles from compiled bytecode.

**POS application**
- Keep one deployable application and module-first ownership. Do not turn in-process module contracts into HTTP/microservice contracts.
- Each module must define its owner, public API, internal implementation, allowed dependencies, data ownership, transaction responsibility, and event semantics.
- Keep ArchUnit as the existing architecture-test foundation. Evaluate Spring Modulith as a complementary verification/documentation/module-test tool once module packages exist and dependency compatibility with the repository's Spring Boot version is verified.
- Do not add Spring Modulith solely to satisfy a document. First demonstrate a concrete benefit and check the supported version matrix.
- A package name or `package-info.java` comment alone does not enforce a boundary. CI architecture tests must enforce the rules.
- Avoid prematurely making every conceptual folder a module. Create a module only when it has a cohesive responsibility and useful ownership/verification boundary.

### 3.2 Internal module contracts and events

**Primary references**
- Spring Modulith Fundamentals: https://docs.spring.io/spring-modulith/reference/fundamentals.html
- Spring Modulith Events: https://docs.spring.io/spring-modulith/reference/events.html
- Spring Modulith Module Testing: https://docs.spring.io/spring-modulith/reference/testing.html

**POS application**
- Cross-module calls use an intentionally published application API, not another module's repositories, entities, or internal services.
- Commands represent state-changing intent; queries return data without hidden mutation.
- Events represent facts that have already occurred. They must not be used as a disguised synchronous command or as an excuse to bypass transaction ownership.
- Define transaction boundaries, event timing, failure/retry behavior, idempotency, and delivery guarantees per workflow.
- For durable business events or external side effects, explicitly decide whether transactional outbox/reliable publication is required. In-process event publication alone is not a durable-delivery guarantee.
- Use module integration tests for real collaboration and failure paths; mock excessive cross-module dependencies when they reveal accidental coupling.

### 3.3 HTTP API contracts

**Primary references**
- OpenAPI Specification: https://spec.openapis.org/oas/latest.html
- RFC 9457 — Problem Details for HTTP APIs: https://www.rfc-editor.org/rfc/rfc9457.html
- OWASP API Security Top 10 (2023): https://owasp.org/www-project-api-security/

**What the sources establish**
- OpenAPI is a language-agnostic interface description for humans and tools.
- RFC 9457 standardizes machine-readable HTTP problem details and supersedes RFC 7807.
- OWASP API risks explicitly include object-level, property-level, and function-level authorization failures, broken authentication, and unrestricted sensitive business flows.

**POS application**
- Keep `docs/architecture/06_API_CONTRACT_STRATEGY.md` as the single canonical API strategy; do not create competing endpoint standards.
- Use OpenAPI as the machine-readable contract for implemented public/client APIs when endpoints are introduced. Generated documentation must agree with actual behavior and examples.
- Use RFC 9457 as the proposed baseline for HTTP error representation, preserving correct HTTP status semantics and avoiding internal stack traces, SQL, secrets, or tenant data leakage.
- Test object-level authorization for every operation that accepts resource identifiers; property-level authorization for sensitive fields; function-level authorization for privileged actions.
- Keep API contracts distinct from internal Java module APIs, WebSocket/STOMP contracts, and third-party webhook contracts. Each surface needs its own authentication, authorization, versioning, retry, and compatibility rules.
- Never let a valid OpenAPI description substitute for authorization, validation, business invariants, or integration tests.

### 3.4 Architecture decisions and decision briefs

**Primary references**
- AWS Prescriptive Guidance — ADR process: https://docs.aws.amazon.com/prescriptive-guidance/latest/architectural-decision-records/
- AWS ADR best practices: https://docs.aws.amazon.com/prescriptive-guidance/latest/architectural-decision-records/best-practices.html
- Google Cloud ADR overview: https://docs.cloud.google.com/architecture/architecture-decision-records

**What the sources establish**
- An ADR records a significant choice, context, alternatives, and consequences.
- ADRs should have an owner, status, review, and history. Accepted decisions should be preserved; later changes should supersede rather than silently erase them.
- ADRs are appropriate for architecture structure, security/NFRs, dependencies, interfaces, and construction techniques.

**POS application**
- OAD is the authoritative decision register; a decision brief is supporting analysis, not the decision itself.
- Every brief must state the question, context, constraints, alternatives, trade-offs, recommendation, dependencies, security/operational consequences, owner decision field, and implementation gate.
- Use explicit statuses: OPEN, PROPOSED, ACCEPTED, REJECTED, SUPERSEDED, DEFERRED. Do not use “resolved” unless the decision record says who accepted it and when.
- Keep accepted decisions immutable in meaning and preserve history. A new decision supersedes an earlier one with rationale and impact.
- Recommendations must not be phrased as accepted policy. The owner approves product and business trade-offs.

### 3.5 Tenant isolation and SaaS security

**Primary references**
- OWASP Multi-Tenant Security Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Multi_Tenant_Security_Cheat_Sheet.html
- AWS SaaS Architecture Fundamentals — Tenant Isolation: https://docs.aws.amazon.com/whitepapers/latest/saas-architecture-fundamentals/tenant-isolation.html
- OWASP Authorization Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html

**What the sources establish**
- Authentication and role authorization do not by themselves prove tenant isolation.
- Tenant context must be server-verified and bound to an authenticated principal and authorized membership.
- Resource queries, caches, storage, background jobs, and shared infrastructure all need tenant-aware controls.
- Authorization should be least-privilege and deny-by-default; access decisions must be explicit.

**POS application**
- Treat client-provided tenant/store identifiers as selectors, never proof of authority.
- Every tenant-owned resource operation must verify actor, membership, effective assignment, tenant/store scope, permission, resource ownership, and business state.
- Tenant isolation is an independent invariant from role permission checks. A user may have a permission and still be forbidden from another tenant's or store's resource.
- Scope must propagate to database queries, caches, file/object storage, WebSocket subscriptions, scheduled jobs, messages, exports, and audit evidence.
- Cross-tenant platform operations, if ever implemented, require a separate operator identity, explicit grant, purpose, expiry, audit trail, and independently tested boundary.
- No shared resource is safe merely because its key or path contains a tenant identifier.

### 3.6 Role, permission, and authorization design

**Primary references**
- OWASP Authorization Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html
- OWASP ASVS: https://owasp.org/www-project-application-security-verification-standard/
- OWASP API Security Top 10: https://owasp.org/www-project-api-security/

**POS application**
- Keep role responsibility separate from permission grants, assignment scope, capability entitlement, and resource-level checks.
- Apply deny-by-default and least privilege. Unknown permissions, unavailable policy data, inactive membership, or invalid scope fail closed for protected actions.
- High-risk actions (refund, void, cash reconciliation, inventory adjustment, role governance, sensitive export) require explicit policy and adversarial tests; a role title must not imply them.
- The permission evaluator must protect application-service operations, not just controller routes or UI buttons.
- Use ASVS as a security verification requirement catalogue and OWASP API Top 10 as an API risk taxonomy; neither is a substitute for a POS-specific threat model or accepted business policy.
- Test both positive and negative cases, including cross-tenant, cross-store, object-level, property-level, function-level, stale/revoked assignment, and direct service invocation.

### 3.7 Security verification and assurance

**Primary references**
- OWASP ASVS 5.0.0: https://owasp.org/www-project-application-security-verification-standard/
- OWASP API Security Top 10: https://owasp.org/www-project-api-security/
- OWASP Authorization Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html

**POS application**
- Map applicable ASVS requirements to testable controls and record exclusions with rationale; do not claim ASVS certification or compliance merely because a checklist exists.
- Security evidence must include automated tests, code review, configuration review, dependency scanning, and operational controls appropriate to the risk.
- CI success is evidence that configured checks passed on a specific commit; it is not proof of complete security or product correctness.
- Separate scanner findings, test failures, accepted risks, and unverified areas in status reporting.

### 3.8 Spring Boot runtime and context tests

**Primary reference**
- Spring Boot Testing: https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html

**POS application**
- Use `@SpringBootTest` when the real application bootstrap and Spring Boot integration are the subject of the test.
- Use narrower slice or module tests for focused behavior; do not make every test a full context test.
- A context-start test proves only the configured context starts under that test configuration. It does not prove endpoint security, tenant isolation, database migration correctness, or business workflow correctness.
- Test the POS bootstrap independently from the legacy application and verify the intended profile/configuration.

## 4. Document taxonomy and required content

| Document type | Purpose | Minimum content | Must not claim |
|---|---|---|---|
| Product/architecture principle | Stable product invariants and constraints | Scope, rationale, non-goals, ownership, change authority | That a proposal is approved |
| Architecture blueprint | Target structure and boundaries | Context, modules, ownership, dependencies, runtime shape, migration path, verification | That package structure alone enforces architecture |
| Module contract | Rules between in-process modules | Published API, internal boundary, commands/queries/events, transaction/failure semantics, tests | That an event is automatically durable |
| API strategy/specification | Client-facing HTTP behavior | Resource semantics, DTOs, validation, auth, errors, pagination, idempotency, compatibility, OpenAPI | That docs alone prove endpoint implementation |
| ADR/OAD decision brief | Support an explicit decision | Context, question, alternatives, trade-offs, recommendation, consequences, owner/status, dependencies | That recommendation equals acceptance |
| Threat model/security baseline | Identify threats and required controls | Assets, actors, trust boundaries, threats, mitigations, residual risk, verification | That framework defaults guarantee security |
| Role/permission catalogue | Define responsibility and permission vocabulary | Role purpose, permission semantics, scope, risk, owner module, audit, negative tests | That role names automatically grant permissions |
| Verification/test strategy | Define evidence needed to trust changes | Test levels, threat scenarios, coverage, CI gates, artifacts, release criteria | That one green CI run certifies the product |
| Operations/runbook | Guide production operation | Preconditions, steps, rollback, observability, ownership, escalation | That an untested procedure is production-ready |

## 5. Required quality gates for every architecture document

Before a document is treated as implementation-ready, verify:

1. **Purpose:** Is the question or responsibility explicit?
2. **Authority:** Is it a principle, proposal, recommendation, accepted decision, implementation spec, or evidence report?
3. **Product fit:** Does it preserve POS/WMS independence, Modular Monolith, POS tenant boundaries, and operational ownership?
4. **Terminology:** Are tenant, store, identity, membership, assignment, role, permission, capability, session, and platform operator used consistently?
5. **Alternatives:** For a decision document, are viable options and trade-offs represented fairly?
6. **Security:** Are actor, resource, action, scope, data exposure, failure mode, and negative tests considered?
7. **Financial integrity:** Are monetary precision, lifecycle, idempotency, concurrency, audit, and reversal implications considered where relevant?
8. **Implementation mapping:** Does the document identify owning modules, interfaces, persistence/API impacts, and test evidence where appropriate?
9. **Traceability:** Are dependencies to OADs, canonical docs, code, tests, and external sources linked?
10. **Freshness:** Are source versions/dates checked and stale links avoided?
11. **Verification honesty:** Does it distinguish proposed rules, implemented controls, and verified evidence?
12. **Maintainability:** Is there one canonical source of truth, with indexes and registry synchronized?

## 6. Repository-specific maturity findings and actions

### 6.1 Keep

- Keep `docs/modular-monolith/01_MODULE_STRUCTURE_AND_BOUNDARIES.md` as the target structural blueprint.
- Keep `docs/modular-monolith/02_INTERNAL_MODULE_CONTRACT_FOUNDATION.md` as the in-process module collaboration standard.
- Keep `docs/architecture/06_API_CONTRACT_STRATEGY.md` as the only canonical API strategy.
- Keep the OAD register authoritative and the decision briefs as supporting alternatives analysis.
- Keep `docs/rebuild/09_VERIFICATION_ARCHITECTURE_AND_TEST_MATRIX.md` as the verification strategy.
- Keep `package-info.java` files where they explain actual package responsibilities and boundaries. Do not create empty boilerplate solely for uniformity.

### 6.2 Mature before implementation

- Add Spring Modulith verification and module tests only after checking the compatibility matrix against the repository's exact Spring Boot and Java versions. ArchUnit remains the current enforceable baseline.
- Turn module contracts into real Java API packages only when a provider/consumer use case exists; do not invent interfaces for empty modules.
- Publish OpenAPI documents alongside implemented endpoint contracts and verify them against runtime behavior.
- Map selected ASVS requirements to concrete tests and controls before security-sensitive release gates are declared.
- Complete tenant isolation tests across repository queries, cache keys, object storage, workers, events, WebSocket/STOMP, exports, and support operations.
- Complete the permission catalogue with owner-approved role responsibilities, resource semantics, risk tiers, scope rules, and separation-of-duties decisions before grants or enforcement are implemented.
- Define financial workflow invariants and failure/reversal behavior before payment, refund, void, cash, or inventory posting implementations.

### 6.3 Do not do

- Do not adopt microservices, distributed transactions, or network-based module communication as a default.
- Do not adopt a vendor's tenant database topology, identity model, or support model without POS-specific cost, isolation, and operational analysis.
- Do not treat OWASP Top 10 as a complete security specification.
- Do not claim compliance/certification based on documentation or CI alone.
- Do not infer owner decisions from recommendations in PRs.
- Do not make POS dependent on WMS or Central Platform operator services.

## 7. External source review register

| Source | Type | Use in POS | Review note |
|---|---|---|---|
| Spring Modulith Fundamentals / Verification / Testing | Framework documentation | Module API/internal boundaries, verification, module tests | Verify compatibility before dependency adoption |
| ArchUnit User Guide | Tool documentation | Existing package/layer/slice dependency tests | Current baseline; keep rules aligned with real packages |
| Spring Boot Testing | Framework documentation | Context and slice test selection | Context startup is limited evidence |
| OpenAPI Specification | Interface standard | HTTP API description and tooling | Pin a released spec version in generated artifacts |
| RFC 9457 | IETF standard | HTTP problem details | Do not expose implementation internals |
| AWS ADR guidance; Google Cloud ADR guidance | Architecture practice guidance | OAD/ADR lifecycle and decision records | Guidance, not product authority |
| OWASP Authorization Cheat Sheet | Security guidance | Least privilege, deny-by-default | Convert into POS-specific tests |
| OWASP Multi-Tenant Security Cheat Sheet | Security guidance | Tenant context and isolation across resources | Apply to pooled SaaS design without assuming AWS topology |
| AWS SaaS Tenant Isolation | Vendor architecture guidance | Isolation threat model | Vendor-neutralize the concept; do not copy infrastructure topology |
| OWASP API Security Top 10 2023 | Risk taxonomy | API object/property/function authorization threats | Risk list, not complete control catalogue |
| OWASP ASVS 5.0.0 | Security verification standard | Requirements-to-evidence mapping | No compliance claim without formal scope and assessment |

## 8. Change control

- Every material change to this standard requires an update to the Document Registry and relevant canonical document indexes.
- External source changes must be reviewed when a framework major version, standard revision, or security guidance version changes.
- Accepted OADs and owner-approved product invariants take precedence over proposals in this document.
- A change to an accepted architecture decision requires a new/superseding decision record and impact analysis.
- This document itself remains PROPOSED until owner review.

**Owner decision:** Pending.  
**Implementation approval:** Not granted by this document.  
**Compliance/certification claim:** None.
