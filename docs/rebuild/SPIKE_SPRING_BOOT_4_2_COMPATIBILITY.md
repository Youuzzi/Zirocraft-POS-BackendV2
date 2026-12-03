# Spring Boot 4.2 Compatibility Spike

**Status:** EXPERIMENTAL — NOT APPROVED FOR MERGE OR DEPLOYMENT  
**Baseline:** `497de4fd91e22815d322393ee16e08a45b5dba9e`  
**Spike branch:** `spike/spring-boot-4-2-compatibility`

## Objective

Evaluate the first-order compatibility impact of moving the shared Maven application from Spring Boot 3.5.9 to 4.2.0. The only production-build change in this spike is the Spring Boot parent version. The existing main branch and legacy runtime remain unchanged.

## Guardrails

- This branch is disposable compatibility evidence, not a release candidate.
- Do not merge this branch or deploy its artifact.
- Do not change the default `Start-Class`, opt-in POS profile contract, production database/schema, API behavior, or business rules.
- Do not suppress or skip failing tests to obtain a green build.
- Record each incompatibility with the exact failing source/API/dependency and the smallest compatible migration.
- Keep the legacy and POS packaging assertions intact.

## Known migration surfaces to inspect

1. Spring Boot 4.2 / Framework 7.1 / Security 7.2 API and configuration changes.
2. Spring MVC servlet/filter registration and error handling.
3. Spring Data JPA and Hibernate 7 alignment, entity mappings, repositories, and transaction behavior.
4. springdoc-openapi 2.2.0 compatibility with Boot 4 and the correct upgrade line.
5. Jackson module and auto-configuration changes.
6. Testcontainers, H2, MySQL driver, Maven plugins, Lombok, and Java 21 compatibility.
7. Packaged default and POS executable JAR manifests and disposable-MySQL launch smoke test.
8. Legacy JWT/JAXB and other old dependencies that may block the new framework line.

## Acceptance

The spike is complete only when:
- the exact CI result is recorded;
- every compile/test failure is classified as source, dependency, configuration, or environment incompatibility;
- a full dependency tree and OWASP report are reviewed;
- legacy and POS packaged-runtime tests are evaluated;
- a go/no-go recommendation and staged migration plan are documented.

A green compile alone is not compatibility acceptance. No production upgrade is approved by this spike.


## CI findings — 2026-12-03

### First compile pass after the EntityScan package correction

- Tested head: `bd7a8a063031c1863da09a4aedff2931ca82a4ef`.
- Backend CI run: [47145889303](https://github.com/Youuzzi/Zirocraft-POS-BackendV2/actions/runs/47145889303).
- Maven Quality run: [47145889309](https://github.com/Youuzzi/Zirocraft-POS-BackendV2/actions/runs/47145889309).
- CodeQL run: [47145889304](https://github.com/Youuzzi/Zirocraft-POS-BackendV2/actions/runs/47145889304).
- All three build paths stopped at compilation of the shared legacy application source, specifically `SecurityConfig.java`.
- Spring Security 7.2's `DaoAuthenticationProvider` requires the `UserDetailsService` constructor argument; the former no-argument constructor and `setUserDetailsService` setter are no longer available.
- This is a source/API incompatibility exposed by the Boot 4.2 dependency-managed Spring Security upgrade, not a MySQL/Testcontainers or CI infrastructure failure.
- The spike branch adapts provider construction to `new DaoAuthenticationProvider(appUserDetailService)`, retaining the existing password encoder configuration. This is isolated to the spike branch and does not alter `main`.

### Next compatibility gate

The POM still pins springdoc 2.2.0, whose compatibility line predates Spring Boot 4. The Boot 4 migration requires a springdoc 3.x evaluation; do not treat a successful compile after the Security API adjustment as full compatibility. Verify springdoc/Jackson 3 integration, servlet filters, JPA/Hibernate, and packaged runtime tests independently.


### MVC test module split — second compile pass

- The next CI head failed test compilation in 18 integration-test classes because Boot 4 no longer provides the Boot 3 package `org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc`.
- The Boot 4 MVC test annotation package is `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`.
- Boot 4 also separates MVC test support from the core test starter. The spike now adds `spring-boot-starter-webmvc-test` in test scope and migrates all 18 affected imports.
- This preserves the existing MockMvc integration-test approach; no tests were disabled, skipped, or weakened.
- Official Boot testing documentation identifies the Boot 4 MVC test module and the new annotation package: https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html
- Maven Central confirms `spring-boot-starter-webmvc-test:4.2.0`: https://central.sonatype.com/artifact/org.springframework.boot/spring-boot-starter-webmvc-test

The next CI run must now progress beyond test compilation. Further failures, especially springdoc/Jackson, JPA/Hibernate, and packaged-runtime compatibility, remain open until independently verified.

### Jackson 2 auto-configuration gap — third CI pass

- Tested head before this correction: `1490926c8af374973b92cdeea26c10029b9883dc`.
- Backend CI run: [47152091803](https://github.com/Youuzzi/Zirocraft-POS-BackendV2/actions/runs/47152091803); Maven Quality run: [47152091599](https://github.com/Youuzzi/Zirocraft-POS-BackendV2/actions/runs/47152091599).
- Both jobs compiled successfully but failed while loading the legacy application test context. The first root cause was `OrderServiceImpl` requiring `com.fasterxml.jackson.databind.ObjectMapper`, with no Jackson 2 mapper bean available. The repeated 73 test errors were downstream context-cache failures, not 73 independent defects.
- Boot 4 defaults to Jackson 3 and moves Jackson 2 auto-configuration into the deprecated `spring-boot-jackson2` compatibility module. The spike adds that module as a temporary bridge; no production source imports or business behavior are changed.
- Official reference: https://docs.spring.io/spring-boot/reference/features/json.html (Jackson 2 support and auto-configured `ObjectMapper` when `spring-boot-jackson2` is present).
- This bridge is explicitly temporary and must not be treated as the final long-term migration. A later phase should migrate application code and integrations to Jackson 3 and remove the deprecated compatibility module.

The next CI pass must verify whether the compatibility module restores the required bean and then expose any subsequent Boot 4 incompatibilities. The spike remains unmerged and non-production.

### springdoc-openapi alignment — fourth compatibility gate

- The POM previously pinned both springdoc UI and API starters to `2.2.0`, a release line built for Spring Boot 3.1, not Boot 4.2.
- Official springdoc compatibility matrix maps Spring Boot `4.2.x` to springdoc `3.2.1`; springdoc 3.2.1 is built on Boot 4.2 and moves its Swagger integration to swagger-core 3.0 and Jackson 3 (`tools.jackson`). Reference: https://springdoc.org/index.html#13.81.
- The spike now aligns both explicitly declared springdoc starters to `3.2.1`. The Jackson 2 compatibility bridge remains temporarily because application services still require Jackson 2 `ObjectMapper`; springdoc's Jackson 3 integration is a separate mapper path.
- This is an experimental dependency alignment only. CI must verify compilation, complete tests, and application-context behavior. Swagger endpoints and generated OpenAPI output still require dedicated runtime verification before any go/no-go decision.


### springdoc 3 runtime verification — fifth compatibility gate

- Added `OpenApiCompatibilityIntegrationTest` on the spike branch to exercise the real legacy application context with the existing MySQL 8.4 Testcontainers fixture and a real tenant-scoped authenticated session.
- The test requests `/v3/api-docs`, validates the generated OpenAPI document and configured API title, then requests `/swagger-ui/index.html` and validates the HTML response.
- This deliberately tests both the Jackson 3-backed springdoc document generation path and the packaged Swagger UI web resources, rather than treating dependency resolution or compilation as proof of runtime compatibility.
- Scope limitation: the new POS bootstrap scans only `com.zirocraft.pos`, which currently contains bootstrap/core package skeletons and no REST controllers. Its existing context test explicitly disables springdoc. Therefore this new test verifies springdoc on the legacy application context only; it does not claim that the isolated POS runtime currently exposes a REST API or Swagger endpoints.
- CI on the new head must pass before these checks are considered verified. The spike remains unmerged and non-production.


### Springdoc endpoint test failure — route mismatch, not dependency startup failure

- First runtime-test head: `40c26adc37999209f9f79057863eb0a2263683b1`.
- Backend CI run [47187759625](https://github.com/Youuzzi/Zirocraft-POS-BackendV2/actions/runs/47187759625) and Maven Quality run [47187759640](https://github.com/Youuzzi/Zirocraft-POS-BackendV2/actions/runs/47187759640) both failed only on the two newly added OpenAPI endpoint assertions; the other 102 tests passed.
- Root cause: the test incorrectly requested springdoc defaults `/v3/api-docs` and `/swagger-ui/index.html`, but the existing application explicitly configures `springdoc.api-docs.path=/api/v1.0/api-docs` and `springdoc.swagger-ui.path=/api/v1.0/swagger-ui.html`. Springdoc's startup log confirmed the configured docs endpoint. The resulting 404s were a test URL mismatch, not evidence that the springdoc 3.2.1 auto-configuration failed to start.
- Corrected the integration test to exercise the repository's configured paths. No production application configuration or API behavior was changed.
- Corrected head: `587fccbb52857f607115e6146bfc3942b7d61cb3`.
- Exact-head verification: all 8 reported check runs completed successfully — CodeQL, Trivy, Audit Maven dependencies, Static analysis and coverage reports, Maven test (Java 21), Scan source and dependency manifests, Analyze Java, and Scan repository for leaked secrets.
- Backend CI and Maven Quality both completed successfully; the OpenAPI integration tests are included in both test executions.
- The route-level test now verifies the configured legacy application endpoints. It does not prove the isolated POS runtime exposes Swagger because that runtime currently has no REST controllers and the POS context test disables springdoc.
- Packaged-runtime verification on the same tested head was also successful in CodeQL workflow run [47189705043](https://github.com/Youuzzi/Zirocraft-POS-BackendV2/actions/runs/47189705043):
  - Default executable JAR manifest retained `Start-Class: com.zirocraft.billingsoftware.BillingsoftwareApplication`.
  - The `-Ppos-runtime` executable JAR manifest selected `com.zirocraft.pos.bootstrap.PosApplication`.
  - The packaged POS JAR launched against ephemeral MySQL 8.4 using only `POS_DB_URL`, `POS_DB_USERNAME`, and `POS_DB_PASSWORD`; startup confirmed the `pos` profile and Tomcat listener, and the HTTP probe returned 401 (reachable endpoint protected by security).
- Remaining runtime limitation: the default legacy executable JAR manifest is verified but the workflow does not launch the legacy packaged JAR. The POS HTTP probe confirms listener reachability only; it does not establish an authenticated POS API contract or Swagger endpoints, because no POS REST controllers exist yet.
- The compatibility spike still needs focused review of dependency-tree/OWASP output, Hibernate/JPA 7 mapping and transaction behavior, servlet/filter/error handling, and the temporary Jackson 2 bridge before a final go/no-go recommendation.

### Boot 4.2 dependency graph and OWASP triage — sixth compatibility gate

- Tested head: `cbe71105b0aaf62725780afad94b3bff1c91ac15`.
- OWASP Dependency-Check 12.1.0 run [47190638289](https://github.com/Youuzzi/Zirocraft-POS-BackendV2/actions/runs/47190638289) completed successfully. Artifact: `owasp-dependency-check-report` (artifact ID `15768835143`).
- Scan inventory: 131 dependency instances, 82 unique dependencies, 4 CVE associations, 0 suppressions. These are scanner matches, not four confirmed exploitable vulnerabilities. The workflow currently sets `failBuildOnCVSS=11`, above the maximum CVSS score, so a green scan is evidence/reporting only and is not a severity gate.
- Resolved framework line in the generated dependency tree: Spring Boot 4.2.0, Spring Framework 7.1.0, Spring Security 7.2.0, Spring Data JPA 4.2.0, Hibernate ORM 7.4.15.Final, Hibernate Validator 9.1.6.Final, Tomcat 11.0.27, Jackson 2.21.8 (temporary legacy bridge) and Jackson 3.1.8 (Boot/springdoc path).
- Triage of all four scanner associations:
  - `CVE-2022-31691` was matched to `spring-boot-devtools-4.2.0.jar` because its embedded `livereload.js` triggered a Spring Tools CPE. The advisory describes Spring Tools IDE/editor extensions, not the Spring Boot DevTools artifact; treat as a CPE false positive.
  - `CVE-2025-15104` was matched to Hibernate Validator 9.1.6.Final, but the advisory concerns Nu Html Checker (`validator.nu`), not Hibernate Validator; false positive.
  - `CVE-2025-7962` was matched to `angus-activation-2.0.3` with low CPE confidence. The advisory concerns Jakarta Mail SMTP handling; the resolved graph contains Angus Activation and Jakarta Activation API, not Jakarta Mail. Non-applicable CPE match.
  - `CVE-2026-66755` applies to Apache Tika's ISA-Tab parser. The resolved graph contains only `tika-core:3.2.2`; no ISA-Tab parser module is present, so the affected parser code is not packaged.
- No suppressions were added. Keep the raw report and dependency tree as audit evidence; do not hide these matches with broad suppressions. Reassess if Jakarta Mail or the Tika ISA-Tab parser is added, or if scanner evidence changes.

### Base-branch synchronization — PR #78 and PR #79

- Compared `main` with this spike branch. The spike was two commits behind `main` (PR #78 dependency-audit documentation and PR #79 sanitizer security update).
- Synchronized the applicable PR #79 dependency remediation into this isolated Boot 4.2 branch: OWASP Java HTML Sanitizer `20220608.1` → `20260101.1`, matching current `main`.
- The earlier Boot 4.2 OWASP report was generated before this synchronization and therefore does not include the patched sanitizer version. A fresh dependency audit and full required CI run on the synchronized head are required before relying on the previous four-match triage.
- PR #78's main-branch dependency-audit evidence remains on `main`; this spike's own audit record is maintained here with the exact Boot 4.2 dependency graph and findings.

### Post-synchronization dependency audit — seventh compatibility gate

- Tested head: `8bf8414ced1e01586c9881f5adc38f6974e2b54b` (after aligning OWASP Java HTML Sanitizer to `20260101.1`).
- OWASP Dependency-Check 12.1.0 run [47193148364](https://github.com/Youuzzi/Zirocraft-POS-BackendV2/actions/runs/47193148364) completed successfully. Artifact: `owasp-dependency-check-report` (artifact ID `15767554720`). The artifact includes the HTML report and Maven dependency tree.
- The refreshed scan still reports the same four CPE/CVE associations: `CVE-2022-31691` (Spring Boot DevTools CPE), `CVE-2025-15104` (Hibernate Validator CPE), `CVE-2025-7962` (Angus Activation / Jakarta Mail CPE), and `CVE-2026-66755` (Tika core / ISA-Tab parser CPE). Review of the refreshed report descriptions and dependency tree confirms the same non-applicability rationale recorded above; no new association was introduced by the sanitizer update.
- The resolved tree explicitly contains `owasp-java-html-sanitizer:20260101.1` (including its Java 8/10 shim modules). Jackson 2.21.8 remains through the temporary `spring-boot-jackson2` bridge alongside Jackson 3.1.8.
- No vulnerability suppressions were added. The successful workflow is not a clean-vulnerability assertion: the configured `failBuildOnCVSS=11` remains above the maximum CVSS score, so findings must continue to be reviewed manually.
- Exact-head CI verification: all 8 required checks completed successfully on this head — Backend CI / Maven test, Maven Quality reports, CodeQL, Trivy, OWASP Dependency-Check, and Gitleaks (with the eight individual check runs all green).
- The branch remains an isolated spike and is still two commits behind `main` by ancestry. The sanitizer fix is present in the spike, but the PR #78 audit-documentation commit and PR #79 merge commits are not ancestors of this branch. This is not a request to merge the spike or to change `main`.

### Hibernate 7.4 / JPA source review — eighth compatibility gate (partial)

- Reviewed the legacy entity mappings across the `entity` package. The inspected relationships predominantly declare `FetchType.LAZY`; no `@Any` mapping or explicit `FetchType.EAGER` declaration was found in the reviewed entity sources. Several entities use Hibernate filters (`tenantFilter`, `deletedFilter`) and custom `@SQLDelete`; `ItemEntity` also uses `@OnDelete(RESTRICT)`.
- The migration-guide risk around changed `@Any` eager fetching is not directly exercised by the current mappings because no `@Any` mapping was found. The changed MySQL `hibernate.max_fetch_depth` default remains a query/performance regression risk to validate with representative production-like query plans; no explicit `hibernate.max_fetch_depth` setting was found in `application.properties`.
- Existing integration tests pass on Hibernate ORM 7.4.15.Final, including tenant isolation coverage, but this does not by itself prove every filter/load-by-key path or query-plan behavior. Add focused regression coverage for tenant/deleted filters on identifier-based loads and lazy association access before any production migration decision.
- Existing configuration review found `spring.jpa.hibernate.ddl-auto=update` and `spring.jpa.open-in-view=true` in `application.properties`. The comment above open-in-view says to turn it off, so the comment and effective value contradict each other. These are pre-existing application configuration risks, not Boot 4.2 fixes; do not silently change them as part of this isolated compatibility spike. Production schema management and Open Session in View policy require a separate explicit decision.
- This is source review plus existing CI evidence, not a complete Hibernate migration certification. The spike remains no-go for production cutover until targeted filter/load-by-key, SQL behavior, and packaged-runtime coverage are complete.

### Hibernate filter identifier-load semantics — ninth compatibility gate (security review)

- Hibernate 7.4 `@FilterDef.applyToLoadByKey` defaults to `false`. When false, an enabled entity-level filter does not constrain primary-key loads such as `EntityManager.find()` or target resolution for `@ManyToOne`. This behavior is explicitly documented by Hibernate; it is not a Boot 4 regression. Reference: https://docs.hibernate.org/orm/7.4/javadocs/org/hibernate/annotations/FilterDef.html.
- The shared `BaseTenantEntity` currently defines `tenantFilter` and `deletedFilter` without `applyToLoadByKey=true`. Therefore these filters alone must not be treated as a complete guard for direct identifier loads.
- Focused repository review found tenant-scoped query methods in the Item, Order, and Shift paths include explicit `storeId` predicates (including update/locking lookups); the Item API uses opaque external IDs and its service queries by both current store ID and external ID. Existing list-isolation integration tests exercise query-based filtering. No direct generic `findById` path was identified in the reviewed tenant-scoped repository interfaces.
- This reduces evidence of an immediately reachable cross-store read through the reviewed Item/Order/Shift repository paths, but it does not prove every service, association traversal, or future repository path is safe. Existing tests do not directly assert behavior of `EntityManager.find()` or lazy to-one resolution while tenant filters are active.
- Do not simply flip `applyToLoadByKey=true` for both filters without dedicated tests: Hibernate documents that filtering a to-one target can result in a null association, and may affect mappings marked `optional=false`. Required follow-up is to add identifier-load and lazy-association tests with cross-store and soft-deleted targets, then choose between explicit store-scoped repository queries, filter load-by-key behavior, or a combination with well-defined association semantics.
- Current assessment: no confirmed exploit was established in the reviewed API path, but the filter configuration is not a standalone security boundary. Keep the compatibility spike no-go for production approval until this gap is covered by tests and reviewed across all tenant-scoped services.
