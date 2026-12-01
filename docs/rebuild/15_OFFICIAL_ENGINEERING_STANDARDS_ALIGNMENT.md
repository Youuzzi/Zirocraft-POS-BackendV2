# Official Engineering Standards Alignment — ZiroCraft POS

**Document ID:** ZP-REBUILD-017  
**Version:** 1.0  
**Status:** PROPOSED — reference and tailoring baseline; not blanket adoption of every cited standard  
**Applies to:** Product, architecture, Modular Monolith, SaaS tenancy, security, API, data, verification, CI/CD, and operational documentation  
**Product boundary:** Independent ZiroCraft POS backend under `com.zirocraft.pos`; one deployable Modular Monolith

## 1. Purpose

This document records authoritative external references and explains how each reference should influence ZiroCraft POS engineering documents. It exists to prevent two failure modes:

1. writing internal rules from intuition when a relevant, maintained standard already exists; and
2. copying a generic standard without tailoring it to the POS product, owner-approved decisions, operational realities, or the selected Modular Monolith architecture.

The cited sources are reference authorities for their stated subject, not product owners. They do not approve POS scope, business policy, role grants, schema, runtime behavior, or unresolved Open Architecture Decisions (OADs).

## 2. Product-specific tailoring principles

The following constraints take precedence when tailoring a generic engineering reference:

- POS is an independent product with its own backend, database, tenant identity, authorization, outlet inventory, and workflows.
- POS and WMS are independent peers. POS sales never directly mutate WMS warehouse inventory. Any future integration is optional, contract-driven, and separately approved.
- The backend is a Modular Monolith, not a collection of microservices. Internal module contracts are in-process contracts unless a separately approved external boundary exists.
- Tenant isolation is a security boundary in addition to authentication and authorization. A valid login does not prove access to a tenant's resource.
- Financial and inventory correctness require explicit lifecycle, concurrency, idempotency, audit, and failure semantics; aggregate code coverage alone is insufficient.
- Platform operator authority is distinct from tenant-facing POS administration and operational posting authority.
- OADs remain open until the owner explicitly accepts a decision. A standard may inform alternatives and controls but cannot silently close an OAD.
- Documentation status, implementation status, and verification evidence are separate facts.

## 3. Reference catalogue

### 3.1 Architecture description and documentation quality

**Primary references**
- [ISO/IEC/IEEE 42010:2022 — Architecture description](https://www.iso.org/standard/74393.html)
- [arc42 documentation structure](https://docs.arc42.org/)
- [arc42 architecture decisions](https://docs.arc42.org/section-9/)

**Use for:** architecture constitution, system context, package/module maps, runtime/deployment views, quality goals, risks, glossary, and architecture decision documentation.

**Tailoring for POS**
- Document stakeholder concerns and quality attributes, not just package trees.
- Keep views purposeful: product context, module ownership/dependencies, runtime collaboration, deployment/security boundaries, and data ownership.
- For consequential decisions, record context, alternatives, decision criteria, status, rationale, and consequences (including negative consequences).
- Keep documents small, navigable, version-controlled, reviewed with code, and traceable to decisions and implementation evidence.
- Do not turn arc42 into a mandatory 12-file document set. Use its structure as a completeness checklist and keep related content together when that improves maintainability.

**Affected internal documents:** Architecture 00–16; ADR and OAD registers; Document Registry; Modular Monolith documents 01–02; rebuild maps 01–09.

### 3.2 Architecture Decision Records and owner governance

**Primary references**
- [arc42 — documenting architecture decisions](https://docs.arc42.org/tips/9-5/)
- [arc42 FAQ — what belongs in an ADR](https://faq.arc42.org/questions/C-9-3/)
- [arc42 FAQ — which decisions should be documented](https://faq.arc42.org/questions/C-9-1/)

**Use for:** Architecture Decision Log, Open Architecture Decisions, decision briefs, and traceability matrix.

**Tailoring for POS**
- Record decisions that materially affect structure, quality attributes, dependencies, interfaces, security, financial integrity, or long-lived construction choices.
- Each decision brief should expose alternatives and criteria, not present a recommendation as an accepted decision.
- Keep status explicit: PROPOSED, ACCEPTED, DEPRECATED, or SUPERSEDED. Only owner-confirmed decisions may be marked accepted where owner approval is required.
- Link accepted decisions to affected documents, code, tests, migrations, and rollout consequences.
- Preserve rejected alternatives and why they were rejected; this prevents the same debate and risk from recurring.

### 3.3 Modular Monolith boundaries and internal contracts

**Primary references**
- [Spring Modulith — project overview](https://spring.io/projects/spring-modulith/)
- [Spring Modulith — fundamentals](https://docs.spring.io/spring-modulith/reference/fundamentals.html)
- [Spring Modulith — module verification](https://docs.spring.io/spring-modulith/reference/verification.html)
- [Spring Modulith — documenting application modules](https://docs.spring.io/spring-modulith/reference/documentation.html)

**Use for:** package blueprint, module contract foundation, dependency map, architecture tests, and module documentation.

**Tailoring for POS**
- Treat business capabilities as modules within one application and deployment.
- Expose deliberately small module APIs; keep repositories, persistence entities, and implementation packages internal.
- Prohibit cyclic module dependencies and enforce acyclic dependency direction in automated tests.
- Keep Core independent of Retail/F&B/Service vertical implementations; verticals consume approved Core contracts.
- Use events as facts, not hidden commands. In-memory events are not durable delivery guarantees.
- Require explicit outbox/inbox design only when durable delivery is actually required and approved.
- Spring Modulith is a strong candidate for module verification/documentation tooling, not an automatic mandate to add its runtime dependency. Evaluate compatibility with the existing Spring Boot baseline and current ArchUnit rules before adoption.

### 3.4 SaaS multi-tenancy and tenant isolation

**Primary references**
- [OWASP Multi-Tenant Application Security Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Multi_Tenant_Security_Cheat_Sheet.html)
- [AWS SaaS Architecture Fundamentals — Tenant Isolation](https://docs.aws.amazon.com/whitepapers/latest/saas-architecture-fundamentals/tenant-isolation.html)

**Use for:** tenant/store architecture, identity and authorization, query/persistence scope, file storage, cache keys, queues, audit, tenant lifecycle, and threat model.

**Tailoring for POS**
- Resolve tenant context from authenticated, server-verified identity and authorized membership; never trust a client-supplied tenant/store identifier as proof.
- Enforce resource ownership and authorization at every path that can access tenant-owned data, including jobs, event consumers, file operations, exports, and support tooling.
- Scope repository queries, cache keys, object storage, rate limits, quotas, and asynchronous work according to the data/resource ownership model.
- Test cross-tenant read, write, update, delete, enumeration, cache, file, and background-job isolation adversarially.
- Separate tenant administrators/auditors from platform operators/auditors. Cross-tenant support must be explicit, least-privileged, time-bounded, justified, and audited.
- Authentication, authorization, and tenant isolation are related but distinct controls. Passing one does not imply the others.
- Do not prescribe row-level security or database-per-tenant as a universal answer; choose an enforceable boundary appropriate to the approved POS tenancy model and threat analysis.

### 3.5 Application and API security

**Primary references**
- [OWASP ASVS 5.0.0](https://asvs.owasp.org/)
- [OWASP API Security Top 10](https://owasp.org/www-project-api-security/)
- [OWASP API Security Top 10 — project documentation](https://api-security.owasp.org/)

**Use for:** security architecture, threat matrix, authentication, authorization, input validation, file upload, API inventory, and security verification.

**Tailoring for POS**
- Use ASVS as a testable control catalogue and record the chosen verification scope/version. Do not claim ASVS compliance without mapped evidence.
- Use API Security Top 10 risks to structure abuse cases, especially object-level, property-level, and function-level authorization; authentication; resource consumption; sensitive business flows; and API inventory.
- Prioritize tenant/store isolation, role/permission enforcement, refunds/voids/discounts, inventory adjustments, cash reconciliation, privileged approvals, and replay/concurrency abuse.
- Authorization must be enforced in the application/service layer, not only by hiding UI controls or matching HTTP routes.
- Fail closed when required authorization or scope data cannot be established.
- Security tests must include negative cases and direct service invocation, not only successful controller requests.

### 3.6 HTTP API contracts and error semantics

**Primary references**
- [OpenAPI Specification 3.2.1](https://spec.openapis.org/oas/latest.html)
- [RFC 9457 — Problem Details for HTTP APIs](https://datatracker.ietf.org/doc/html/rfc9457)

**Use for:** API Contract Strategy, endpoint specifications, generated API descriptions, error envelope, and client integration.

**Tailoring for POS**
- OpenAPI describes the externally observable HTTP interface; it does not replace authorization rules, domain lifecycle, idempotency semantics, or operational policy.
- Keep API DTOs independent from persistence entities and database columns.
- Define request validation, response shape, status codes, pagination, sorting, idempotency, retry behavior, compatibility, and authorization scope per operation.
- Use RFC 9457 as the baseline for machine-readable HTTP errors, with stable application error codes and safe extension members where appropriate.
- Do not leak stack traces, SQL, secrets, internal class names, or sensitive tenant data in errors.
- OpenAPI 3.2.1 is the current published specification at the time of this review; choose the toolchain version deliberately and verify generator/client compatibility before upgrading.

### 3.7 Database integrity, transactions, and migrations

**Primary references**
- [MySQL 8.4 Reference Manual — InnoDB and ACID](https://dev.mysql.com/doc/refman/8.4/en/mysql-acid.html)
- [MySQL 8.4 — InnoDB locking and transaction model](https://dev.mysql.com/doc/refman/8.4/en/innodb-locking-transaction-model.html)
- [MySQL 8.4 — transaction isolation levels](https://dev.mysql.com/doc/refman/8.4/en/innodb-transaction-isolation-levels.html)
- [Flyway — versioned migrations](https://documentation.red-gate.com/flyway/flyway-concepts/migrations/versioned-migrations)
- [Flyway — validate](https://documentation.red-gate.com/flyway/reference/commands/validate)

**Use for:** database strategy, V9 baseline audit, schema ownership, migration policy, transaction/concurrency tests, and financial/inventory integrity.

**Tailoring for POS**
- Treat the production database engine/version as part of the correctness contract for locking, isolation, constraints, and concurrency.
- Use database constraints as defense in depth for uniqueness, referential integrity, and valid persisted states.
- Design idempotency and race prevention with unique constraints and transactional semantics; an application-level exists-then-insert check alone is not concurrency-safe.
- Test locking, deadlocks, transaction rollback, and race conditions on the supported MySQL major version; H2 smoke tests cannot establish MySQL concurrency behavior.
- Use immutable, ordered versioned migrations for deployed environments. Correct mistakes with forward migrations rather than rewriting applied history.
- Validate migration checksums and test both clean installation and supported upgrade paths.
- Never infer the new POS schema solely from the legacy V9 snapshot; maintain explicit ownership and migration evidence.

### 3.8 Verification and quality engineering

**Primary references**
- [Spring Modulith — module verification and integration testing](https://docs.spring.io/spring-modulith/reference/)
- [OWASP ASVS 5.0.0](https://asvs.owasp.org/)
- [MySQL 8.4 transaction model](https://dev.mysql.com/doc/refman/8.4/en/innodb-locking-transaction-model.html)

**Use for:** verification architecture, test matrix, CI quality strategy, and module acceptance evidence.

**Tailoring for POS**
- Separate unit, architecture, module integration, database integration, API/contract, authorization, migration, concurrency, end-to-end, performance, and security evidence.
- Test business invariants and failure paths, not only happy paths.
- For critical flows, verify money conservation, inventory ledger consistency, idempotent retry, rollback, scope isolation, and audit evidence.
- Track coverage as a diagnostic signal, never as proof of authorization, financial correctness, or tenant isolation.
- Every verified module needs reproducible evidence and links to the CI run; a green build alone is not a product acceptance decision.

### 3.9 CI/CD, pull requests, and repository governance

**Primary references**
- [GitHub — standardizing pull requests](https://docs.github.com/en/pull-requests/reference/managing-and-standardizing-pull-requests)
- [GitHub — protected branches](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches)
- [GitHub — status checks](https://docs.github.com/en/pull-requests/reference/status-checks)

**Use for:** CI quality strategy, branch governance, PR templates, review requirements, merge readiness, and release evidence.

**Tailoring for POS**
- Use PRs to make change intent, affected OADs, tests, security impact, migration impact, and documentation updates reviewable.
- Require successful relevant checks and review before protected-branch integration.
- Distinguish a mergeable PR from a validated PR: mergeability alone does not prove CI, review, security, or product acceptance.
- For stacked PRs, validate the actual commit/base relationship and ensure each resulting mainline commit receives the intended checks.
- Keep merge and production cutover approvals separate from routine branch-level development authority.

## 4. Mapping to the current ZiroCraft POS document set

| Internal document family | External reference baseline | Required tailoring / review focus |
|---|---|---|
| Master architecture, constitution, package blueprint (00–04, 15–16) | ISO/IEC/IEEE 42010; arc42; Spring Modulith | Stakeholders, quality attributes, module ownership, views, acyclic dependencies, one-deployable constraint |
| Database and V9 audit (05, rebuild 05, 07) | MySQL 8.4; Flyway | POS-owned schema, constraints, immutable migrations, clean install/upgrade parity |
| API strategy (06) | OpenAPI 3.2.1; RFC 9457; OWASP API Security | Stable client contracts, service authorization, safe errors, idempotency and compatibility |
| Verification and CI (09, rebuild 06, 09) | OWASP ASVS; Spring Modulith; GitHub checks | Evidence by risk and module, negative tests, production-engine concurrency, merge gates |
| Security and threat matrix (11, rebuild 03) | OWASP ASVS; OWASP API Top 10; OWASP Multi-Tenant Cheat Sheet | Tenant isolation, BOLA/BFLA, privileged financial flows, audit and fail-closed behavior |
| Tenant/store and identity OAD briefs (10, 11, 12) | OWASP Multi-Tenant Cheat Sheet; AWS Tenant Isolation; ASVS | Explicit membership/scope, no client-trusted tenant context, cross-tenant adversarial tests |
| Module structure/contracts (ZP-REBUILD-010/011) | Spring Modulith; arc42 | Published APIs, internal visibility, acyclic dependencies, event durability boundaries |
| Role catalogue and governance briefs (ZP-REBUILD-013/014/015) | OWASP ASVS; OWASP API Security Top 10; OWASP Multi-Tenant Cheat Sheet | Least privilege, scope-aware authorization, service-layer enforcement; no role grants inferred from examples |
| Operational lifecycle and future integrations (10, 13) | arc42; AWS SaaS isolation; MySQL transaction model | Operational recovery, audit, tenant lifecycle, optional POS/WMS integration contracts |

## 5. Adoption and change control

1. Treat this catalogue as a maintained reference baseline, not a compliance certificate.
2. When a canonical internal document is materially revised, cite the relevant source and record the POS-specific tailoring in that document.
3. Pin standards by version when a test or control claim depends on a specific release (for example ASVS 5.0.0 or OpenAPI 3.2.1).
4. Recheck source versions before a major security, API, database, or framework upgrade.
5. Record deviations and reasons when a generic recommendation is unsuitable for the selected product architecture.
6. Do not add a framework/library solely because its documentation is cited; evaluate runtime compatibility, maintenance cost, and measurable value first.
7. Update the Document Registry and canonical navigation in the same change.
8. Do not change OAD status, implementation status, merge state, or production state through this document.

## 6. Review limitations

This is a desk-based standards alignment of the documented architecture and known rebuild scope. It is not a formal ISO conformance assessment, OWASP certification, penetration test, threat-model sign-off, legal/compliance opinion, or independent architecture review. Each control must be translated into implementation-specific acceptance criteria and verified against actual code and deployment.

## 7. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-01 | Initial official-reference catalogue and POS-specific tailoring matrix across architecture, governance, tenancy, security, APIs, data, verification, and CI/CD | Proposed baseline |
