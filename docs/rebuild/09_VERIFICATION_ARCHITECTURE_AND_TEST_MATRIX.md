# POS Verification Architecture and Test Matrix

**Document ID:** ZP-REBUILD-009  
**Version:** 1.2

**Status:** PROPOSED VERIFICATION DESIGN — test scope and gates are refined as modules are implemented.
**Related artifacts:** ZP-REBUILD-003, ZP-REBUILD-006, ZP-REBUILD-007, ZP-REBUILD-008.

## 1. Verification pyramid

| Layer | Test/tool | Purpose | Execution |
|---|---|---|---|
| Unit | JUnit 5, Mockito | Domain rules, value objects, calculations, transition guards | Every PR |
| Architecture | ArchUnit | Package/module dependency rules, legacy boundary | Every PR |
| Persistence integration | Spring Boot Test + Testcontainers MySQL | Real SQL, constraints, locking, transaction behavior | Every PR for changed modules |
| Contract/API | MockMvc and contract tests | Validation, response/error contract, authentication/authorization | Every PR |
| Security negative tests | Spring Security test support + integration tests | Deny-by-default, scope escalation, token/session misuse | Every PR for security changes |
| Concurrency | Multi-threaded integration tests against MySQL | Idempotency, uniqueness, lock contention, race safety | Every PR for affected aggregates; full scheduled suite |
| Migration | Flyway + Testcontainers | Empty install, migration sequence, schema parity | Every PR changing migrations; full release gate |
| Dynamic API security | OWASP ZAP | Runtime endpoint exposure and common web vulnerabilities | Scheduled/release against disposable test deployment |
| Supply chain | CodeQL, Gitleaks, Dependency-Check, Trivy, SBOM | Source, secret, dependency and artifact risk | PR + scheduled/release as defined in ZP-REBUILD-006 |

## 2. Architecture tests

The executable ArchUnit baseline in `src/test/java/com/zirocraft/pos/architecture/NewCodeBoundaryTest.java` currently enforces:
- New `com.zirocraft.pos` source must not depend on legacy `com.zirocraft.billingsoftware`.
- Core must not depend on Business, Platform, or Infrastructure.
- Business must not depend on Infrastructure.
- Infrastructure and feature modules must not depend on Bootstrap.
- Domain packages must not depend on Spring, JPA, Hibernate, Infrastructure, or Bootstrap.
- Application packages must not depend on web, Spring Data, persistence APIs, Hibernate, or persistence adapters.
- API adapter packages must not access repositories, JPA, Hibernate, or persistence adapters.
- Retail, F&B, and Service verticals must not depend directly on one another.

Rules for not-yet-created application/API/vertical packages temporarily allow empty matches. These allowances must be removed or narrowed as real modules are introduced. The domain rule is active for the current value-object packages.

Next rules to introduce with actual modules:
- Domain model must not depend on Spring, JPA, web, or vendor SDKs.
- Module internals are not imported directly by other modules; use published contracts.
- Business verticals cannot access another vertical's persistence internals.
- POS modules cannot import WMS packages, schema, entities, or runtime dependencies.
- Platform-facing POS tenant features remain distinct from Central Platform operator authority.
- Architecture tests must prove both allowed and forbidden dependency examples.

## 3. Security test matrix

| Area | Positive tests | Negative/adversarial tests |
|---|---|---|
| Authentication | Valid credentials, valid session, refresh rotation | Invalid credentials, expired/revoked token, refresh replay, disabled identity |
| Tenant/store scope | Explicit active membership and store assignment grants intended access | Cross-tenant IDOR, cross-store query, missing scope, forged store header/claim |
| Authorization | Explicit permission permits the intended action | Owner/admin privilege assumption, role escalation, direct service invocation bypass |
| Approval | Valid approval for exact action/resource/scope succeeds | Reuse, expiry, actor mismatch, resource mismatch, cross-store replay |
| WebSocket (if retained) | Authenticated connection and authorized subscription | Anonymous connect, forged principal, unauthorized destination, cross-store subscription |
| Input/file | Validated DTO and generated storage key | Invalid enum/size/MIME, path traversal, malformed JSON, oversized payload |
| Rate limiting | Limits enforced per intended identity/scope | Header spoofing, distributed bypass, lockout abuse |
| Audit | Security/financial event recorded | Sensitive secrets in logs, missing actor/scope, mutation/deletion of audit record |

## 4. Financial and concurrency test matrix

- Decimal precision, currency rounding, tax/discount/service calculations.
- Immutable order and payment snapshots.
- Idempotency key uniqueness and replay behavior under simultaneous requests.
- Concurrent order numbering with unique constraint and retry behavior.
- Inventory locking, reservation/release, no oversell, compensating movement.
- Payment settlement, partial/split payment, callback replay and refund boundaries once policy is approved.
- Shift/cash close racing with payment or cash movement.
- Transaction rollback when any downstream persistence operation fails.
- Outbox atomicity and retry after commit.
- Migration constraints, foreign-key scope integrity, indexes and precision.

Every concurrency test must use a real database engine matching the supported production major version; an in-memory substitute alone is insufficient for lock and isolation claims.

## 5. Coverage policy

- Generate JaCoCo line and branch reports.
- Track coverage trends by module and changed code.
- Do not use high global coverage as a proxy for security or financial correctness.
- Do not impose numeric gates on empty packages or inherited legacy code before a reviewed baseline exists.
- After each module has meaningful tests, establish changed-code and module-specific minimums; critical authorization, money and state-transition paths require explicit scenario coverage regardless of aggregate percentage.

## 6. Test data and environment safety

- Use synthetic tenant/store/users and deterministic fixtures.
- Each test owns and cleans its database/container.
- Never use production credentials, customer records, payment credentials, or personal data.
- ZAP uses a disposable deployment with known test accounts and no production network routes.
- Concurrency tests use bounded timeouts and deterministic synchronization; avoid flaky sleeps.
- Preserve failure reports and test artifacts without leaking secrets.

## 7. Test evidence required for a module

A module is not considered verified merely because unit tests pass. Its evidence package should include:
1. Unit tests for domain rules and boundary conditions.
2. Architecture tests for dependency direction.
3. MySQL integration tests for persistence and transaction behavior.
4. Positive and negative authorization tests.
5. Failure/rollback and idempotency tests.
6. Concurrency tests for shared mutable resources.
7. Migration and schema-parity evidence where persistence changes.
8. CI run links and triaged scanner findings.

## 8. Rollout

Start with the foundation tests and scanner workflows in ZP-REBUILD-006. Add the deeper suites alongside each domain implementation so tests describe approved behavior rather than prematurely locking unresolved OAD proposals.


## 9. Official verification references and adoption

Use these sources as test-design inputs:
- ArchUnit User Guide: https://www.archunit.org/userguide/html/000_Index.html
- Spring Modulith verification: https://docs.spring.io/spring-modulith/reference/verification.html
- Spring Modulith module testing: https://docs.spring.io/spring-modulith/reference/testing.html
- Spring Boot testing: https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html
- OWASP ASVS 5.0.0: https://owasp.org/www-project-application-security-verification-standard/
- OWASP API Security Top 10: https://owasp.org/www-project-api-security/
- OWASP Multi-Tenant Security: https://cheatsheetseries.owasp.org/cheatsheets/Multi_Tenant_Security_Cheat_Sheet.html

Adoption rules:
1. Continue enforcing current package boundaries with ArchUnit. Evaluate Spring Modulith module verification/testing only after compatibility review and once real application modules exist.
2. Select `@SpringBootTest` for actual application bootstrap tests; use focused slices or module tests for narrower behavior. Context startup alone does not prove API security, tenant isolation, migration correctness, or business workflow correctness.
3. Map applicable ASVS requirements to concrete controls and evidence before using them as release gates. Do not claim ASVS compliance or certification merely because a checklist is present.
4. Translate OWASP API risks into positive and negative tests for object-, property-, and function-level authorization.
5. Add tenant-isolation tests beyond controllers: database queries, caches, storage, asynchronous workers/events, WebSocket subscriptions, exports, and support workflows.
6. CI status must be reported against an exact commit and workflow run. A green configured pipeline is evidence for those checks only, not a blanket security or product certification.



## 10. Official standards traceability and evidence gates

The verification strategy uses [OWASP ASVS 5.0.0](https://asvs.owasp.org/) for testable application-security requirements; [OWASP API Security Top 10 (2023)](https://owasp.org/API-Security/editions/2023/en/0x11-t10/) for API abuse cases; [Spring Modulith verification](https://docs.spring.io/spring-modulith/reference/verification.html) as an optional reference for module-boundary checks; [MySQL 8.4 InnoDB transaction model](https://dev.mysql.com/doc/refman/8.4/en/innodb-locking-transaction-model.html) for concurrency evidence; and [OpenAPI 3.2.1](https://spec.openapis.org/oas/v3.2.1.html) plus [RFC 9457](https://datatracker.ietf.org/doc/html/rfc9457) for API contract/error validation.

### 10.1 Requirement-to-evidence rule

For each applicable requirement, maintain a trace with reference identifier/version; risk and affected module/endpoint/aggregate; implementation control and enforcement boundary; positive/negative test identifiers; test environment and database/runtime version; CI run or reproducible evidence location; result; exception rationale; owner; and review/expiry date. A requirement without implementation and test evidence is not verified. A non-applicable requirement needs a rationale and reviewer.

### 10.2 Mandatory critical-flow test families

| Critical flow | Minimum scenario set |
|---|---|
| Authentication/session | Valid, expired, revoked, rotated, replayed, wrong-tenant, and malformed credentials |
| Tenant/store isolation | Cross-scope reads/mutations; forged IDs; revoked membership; cache/file/export/job leakage |
| Authorization | Allowed/denied function, property, and object access; direct service invocation; failed policy data |
| Orders and checkout | Duplicate submit, concurrent line updates, price snapshot integrity, timeout/unknown outcome, rollback |
| Payments/refunds/voids | Duplicate provider events, replay, partial failure, reversal, concurrent transition, audit evidence |
| Cash/shift | Double open/close, duplicate movement, concurrent close, variance calculation, unauthorized adjustment |
| Inventory | Concurrent decrement/adjustment, insufficient stock, duplicate posting, reversal, ledger conservation |
| Realtime/events | Unauthorized handshake/subscription/message, revoked session, duplicate/out-of-order event, broker unavailable, after-commit semantics |
| Files/exports | Traversal, encoded path, MIME spoofing, oversize, cross-tenant retrieval, unauthorized export |
| Migrations/recovery | Clean install, supported upgrade, checksum drift, constraint parity, backup/restore, forward recovery |

### 10.3 CI and release evidence policy

1. Every PR runs fast unit and architecture tests; changed modules run relevant module integration and contract tests.
2. Persistence changes run migrations and MySQL integration tests. Changes to shared mutable aggregates run deterministic MySQL concurrency tests.
3. Security changes run applicable positive/negative authorization tests, including cross-tenant/store cases and direct service invocation.
4. OpenAPI changes run specification validation and relevant contract tests. Error-envelope changes run client compatibility tests.
5. Critical money/inventory changes run invariant tests for commit, rollback, retry, duplicate command, concurrency, and reversal.
6. Scanner findings are triaged with severity, reachability/context, remediation or documented exception. Green scanner status does not prove absence of vulnerabilities.
7. Coverage is supplementary. Critical risk scenarios remain required regardless of aggregate coverage.
8. Production acceptance requires a reproducible evidence bundle and explicit review; CI green is necessary where configured but not sufficient for product/owner acceptance.

### 10.4 Scope and compliance disclaimer

This is a verification plan, not a certification. ASVS version, target verification level, applicable requirement set, exceptions, and evidence completeness must be reviewed against the actual implementation. No ASVS compliance claim is authorized by this document alone.

## 11. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.1 | 2026-11-30 | Initial verification architecture and matrix; ArchUnit boundaries expanded | Prior revision |
| 1.2 | 2026-12-01 | Added standards traceability, critical-flow scenarios, and evidence-based CI/release gates | PROPOSED |
