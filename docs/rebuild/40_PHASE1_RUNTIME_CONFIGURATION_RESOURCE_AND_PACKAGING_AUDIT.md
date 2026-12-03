# Phase 1 Runtime Configuration, Resource, and Packaging Audit

**Document ID:** ZP-REBUILD-042  
**Version:** 2.2  
**Status:** PHASE 1 WORKING AUDIT — PARTIAL / NOT EXIT-ACCEPTED  
**Baseline:** `66d1202c9a1918eb993b0e62e4ed999cfe4eb808` (PR #61 merge)  
**Scope:** Read-only inspection of Maven packaging, runtime property profiles, static resources, security configuration touchpoints, and existing verification boundaries.

## 1. Purpose and evidence boundary

This audit records source-observed runtime and resource behavior that is relevant to the isolated `com.zirocraft.pos` rebuild. It does not remediate legacy behavior, authorize a runtime cutover, approve deployment policy, or accept Phase 1 exit criteria.

Evidence was taken from the exact baseline commit above, including `pom.xml`, `application.properties`, `application-pos.properties`, `SecurityConfig`, `TenantFilter`, `FileUploadServiceImpl`, selected CI workflows, test resources, and the recursive repository tree.

No Java, SQL, schema, application configuration, test, frontend, runtime, or deployment file was changed by this audit.

## 2. Runtime and packaging observations

### RT-01 — Packaged default application remains legacy

The Spring Boot Maven plugin explicitly sets `com.zirocraft.billingsoftware.BillingsoftwareApplication` as `mainClass`. The Maven artifact identity remains `com.zirocraft:billingsoftware:0.0.1-SNAPSHOT`, with project name and description still billing-software branded.

The separate `application-pos.properties` profile and `com.zirocraft.pos.bootstrap.PosApplication` do not change the packaged default entry point. A successful POS context smoke test therefore does not prove that the default executable JAR launches the POS application.

**Disposition:** Phase 1 runtime inventory / Phase 20 cutover prerequisite. Do not change the entry point until replacement runtime readiness, packaging verification, and rollback plan are accepted.

### RT-02 — Legacy default profile retains schema mutation and Open Session in View

The default `application.properties` declares `spring.jpa.hibernate.ddl-auto=update` and `spring.jpa.open-in-view=true`. The dedicated POS profile overrides these with `ddl-auto=validate` and `open-in-view=false`.

This is a material profile distinction: running without the POS profile uses legacy defaults and can allow Hibernate schema updates. The source comment says to change this before production, but the executable property remains `update`.

**Disposition:** Record as a high-priority runtime guardrail candidate. No environment-specific deployment behavior was executed in this read-only audit.

### RT-03 — POS profile is a partial override, not a complete deployment contract

The POS profile defines `POS_DB_URL`, `POS_DB_USERNAME`, and `POS_DB_PASSWORD`, and narrows springdoc package scanning to `com.zirocraft.pos`. It does not itself declare a server context path, JWT/identity secrets, CORS origins, management/health exposure, logging/observability, upload/storage policy, or deployment resource limits.

Some of these may be supplied by framework defaults or other configuration sources; absence from this single profile is not proof of absence from all deployment environments. A complete property-source and environment contract remains to be inventoried.

**Disposition:** Build a profile/property matrix and explicit deployment contract before POS runtime promotion.

## 3. Resource and repository observations

### RS-01 — User-uploaded image assets exist inside the source resource tree

The recursive repository tree contains multiple UUID-prefixed image files under `src/main/resources/static/uploads/`. These are packaged as classpath static resources by the conventional Spring Boot resource layout unless excluded by build configuration.

This couples user-generated media to the application source/artifact lifecycle: repository history, JAR contents, deployment image size, and application release cadence can all be affected by media assets. The tree alone does not establish whether every asset is still referenced or whether production stores additional files outside Git.

**Disposition:** Inventory asset references and classify assets as seed/demo fixtures, retained public catalog media, or obsolete. Define an external/object-storage or mounted-volume strategy only after product requirements and operational constraints are approved. Do not delete files based only on this tree scan.

### RS-02 — Existing upload URL and tenant bypass are already recorded elsewhere

The legacy upload service returns public `/uploads/{uuid}` URLs. The legacy security chain permits `/uploads/**`, and `TenantFilter` skips that path. The upload service uses `app.upload.dir`, while the static resource handler path discrepancy is documented as UP-01 in ZP-REBUILD-040.

This audit intentionally does not duplicate or close UP-01, and does not classify current catalog images as private data. Private tenant media authorization remains a separate product/security requirement to resolve.

**Disposition:** Cross-reference ZP-REBUILD-040 UP-01 and its public-media evidence boundary.

## 4. Verification and CI observations

### VF-01 — CI validates source build/test paths, not packaged POS runtime selection

The Backend CI workflow runs Maven tests on Java 21. CodeQL builds the Maven project with tests skipped. The repository contains a POS bootstrap context test, but the Maven plugin's configured default main class remains the legacy application.

No inspected workflow previously established a packaged-JAR verification step. The CodeQL workflow now packages the executable artifact and asserts its manifest `Start-Class` is the explicitly configured legacy `BillingsoftwareApplication`. This proves the class selected by the built artifact; it does not launch the JAR, prove deployment profile selection, or establish production runtime behavior. No container/runtime deployment manifest was present in the filtered repository tree paths examined for this audit; the full repository tree should be checked before making any repository-wide absence claim.

**Disposition:** The CI manifest guard now verifies the packaged default entry point and intentionally fails if it changes unexpectedly. Keep legacy runtime behavior explicit until the new runtime is selected by an approved cutover. A separate executable-JAR launch/profile test remains a cutover gate.

### VF-02 — Test property defaults differ from production profile declarations

The test resource file sets `spring.jpa.hibernate.ddl-auto=create-only` and the MySQL dialect. It does not, by itself, prove that every integration test runs against the same property set or database topology as production. Testcontainers and H2 tests have different purposes and must remain separately identified.

**Disposition:** Maintain a test-profile matrix; add deployment parity tests only when the target POS runtime and database contract are settled.

## 5. Consolidated findings

| ID | Finding | Risk / consequence | Required follow-up |
|---|---|---|---|
| RT-01 | Packaged default entry point and artifact identity remain legacy | POS context test can be mistaken for packaged POS runtime proof | Verify executable JAR main class and cutover/rollback readiness |
| RT-02 | Legacy default profile uses Hibernate `update` and Open Session in View | Accidental legacy-profile launch can mutate schema and retain persistence context across web rendering | Explicit runtime profile guard and deployment validation |
| RT-03 | POS profile is only a partial property override | Environment behavior may depend on undocumented external properties/defaults | Complete property-source and deployment contract inventory |
| RS-01 | UUID media files are tracked under classpath static resources | User media becomes coupled to source/artifact releases | Reference audit and approved media lifecycle/storage design |
| RS-02 | Public upload behavior and path mismatch are already in ZP-REBUILD-040 | Duplicate remediation risks inconsistent findings | Preserve UP-01 as canonical prior finding; clarify asset classification |
| VF-01 | CI does not prove packaged default artifact launches POS | Build green is not runtime cutover evidence | Add executable-JAR smoke test at cutover gate |
| VF-02 | Test properties are not a deployment parity proof | Test success may not cover production configuration | Maintain distinct test/runtime profile matrix |

## 6. Required follow-up before Phase 1 exit

1. Enumerate every Spring property source: default, profile-specific, environment variables, command-line overrides, test resources, and any external configuration.
2. Inspect Docker/container/deployment manifests, Maven wrapper/build metadata, packaging exclusions, and final JAR contents.
3. Verify exact ownership and references for all tracked static upload assets; do not assume they are safe to delete or all are production assets.
4. Trace CORS, management endpoints, health probes, logging, error handling, secret injection, and runtime resource limits across all profiles.
5. CI asserts both executable-JAR manifest `Start-Class` values. The POS context test now exercises the actual `pos` profile property resolution, dedicated `POS_DB_*` datasource, and `validate` schema mode; the CodeQL workflow launches the packaged POS executable JAR against an ephemeral MySQL 8.4 service with the real `pos` profile, verifies successful Spring Boot startup, and confirms HTTP connectivity. This is a disposable runtime smoke test, not deployment-readiness or cutover approval.
6. Reconcile RT-01/RT-02 and RS-01 with the canonical gap register only after checking for existing entries; no GAP/OAD is closed by this audit.
7. Keep Phase 1 open until source, tests, database/schema, dependencies, runtime resources, and exit criteria are fully reconciled.

## 7. Explicit non-claims

- No proof that production contains only the tracked static uploads.
- No proof that every POS profile property is absent from external deployment configuration.
- CI verifies both executable-JAR manifest entry points and launches the POS artifact with its dedicated profile against disposable MySQL; it does not prove production secrets, deployment topology, or cutover readiness.
- No authorization to switch the packaged main class, change Hibernate defaults, relocate media, delete legacy assets, or alter tenant/public media policy.
- No GAP/OAD closure and no Phase 1 exit acceptance.

## 8. PR #68 runtime profile packaging investigation (2026-12-03)

The latest CI run proves the default executable JAR correctly declares `com.zirocraft.billingsoftware.BillingsoftwareApplication`. The POS profile build also reports Maven BUILD SUCCESS, but its manifest still declared the legacy class. The matching-ID execution override did not replace the effective main class in the inherited Spring Boot parent execution. Therefore, the previous assumption that a same-ID execution configuration would be sufficient was disproved by the packaged artifact and is not accepted.

The POS profile now explicitly skips the inherited `repackage` execution and contributes a distinct `pos-repackage` execution with the `repackage` goal and `mainClass=com.zirocraft.pos.bootstrap.PosApplication`. This avoids depending on inherited execution-configuration merge semantics. The CodeQL profile build now runs `clean package` to ensure the manifest assertion inspects a fresh artifact. Acceptance still requires CI to prove the default manifest remains legacy and the POS profile manifest names the POS bootstrap.

The OWASP Dependency Check failure was independent: Maven Central returned HTTP 429 while Maven was resolving Spring Boot Parent 3.5.9, before the dependency audit goal could execute. A project-scoped Maven settings file now mirrors Central through Google's documented Maven Central mirror. Backend CI, CodeQL, Maven Quality Reports, and Dependency Check all pass this settings file; Dependency Check also adds HTTP transfer retries. This is repository transport resilience, not a suppression of dependency findings. The dependency audit must complete and publish its report before the workflow is accepted.

No runtime cutover, database/schema change, data migration, API behavior change, or legacy removal is authorized by these packaging and repository-resolution fixes.

## 9. PR #68 post-merge verification and POS profile test hardening (2026-12-03)

PR #68 was squash-merged as `217cb92e32ecd2e9fc1973e33aa8c9fd453c909a`. All six required push workflows completed successfully on that merge commit: Backend CI, CodeQL, Gitleaks, Maven Quality Reports, Trivy Filesystem Scan, and OWASP Dependency Check. The manifest checks therefore now have post-merge evidence for both the retained legacy default and the opt-in POS runtime artifact.

A follow-up test hardening increment replaces direct `spring.datasource.*` test overrides with the actual `POS_DB_URL`, `POS_DB_USERNAME`, and `POS_DB_PASSWORD` properties consumed by `application-pos.properties`. It also asserts that the profile retains Hibernate `validate` and can execute a simple query against isolated H2. This closes a test blind spot where direct datasource overrides could let the context start without proving that the POS profile's own datasource placeholders resolve. The test-only H2 database remains isolated; no legacy datasource, production database, schema, or runtime default is changed.

This is still not a packaged executable-JAR process launch test and does not establish production readiness or authorize cutover.

## 10. PR #70 packaged executable-JAR launch verification (2026-12-03)

The CodeQL workflow now starts the freshly packaged POS executable JAR as a separate operating-system process with `--spring.profiles.active=pos`. The job supplies the dedicated `POS_DB_*` variables and connects only to an ephemeral MySQL 8.4 service created for that CI job. The POS profile's `ddl-auto=validate` remains active; the test does not create, migrate, or mutate a production database. CI waits for the `PosApplication` startup marker, confirms the `pos` profile is active, and probes the HTTP listener before stopping the process. Legacy database variables are set to inert CI-only values because the shared base properties also declare legacy placeholders; the POS profile overrides the datasource properties.

The launch test proves that the packaged artifact can start as a process with the intended entry point, profile, JDBC driver, disposable database, and HTTP server. It does not prove production secret injection, real deployment topology, tenant isolation, operational readiness, or authorize runtime cutover. The default packaged JAR remains the legacy application.

## 11. PR #70 packaged runtime verification evidence (2026-12-03)

PR #70 was merged as `913a2afac686f83577779b5e408d8014d960b238` after all six required pull-request workflows passed. Its CodeQL job launched the packaged POS executable JAR with the `pos` profile against an ephemeral MySQL 8.4 service. The log confirms `PosApplication` startup, the active `pos` profile, and an HTTP response from the running server. The tested root endpoint returned HTTP 401, which confirms the listener accepted the request but does not establish an authenticated application endpoint contract. Post-merge push workflows are tracked separately; their completion is not inferred from the pull-request run.

The OWASP Dependency-Check report for the same build scanned 115 dependency instances (79 unique), reported 17 dependencies with vulnerability matches and 197 CVE associations, and suppressed none. This is scanner output, not a count of confirmed exploitable application flaws: CPE matching can produce false positives and applicability requires per-advisory review. Notable matched components include Spring Boot 3.5.9, Spring Framework 6.2.15, Spring Security 6.5.7, Jackson 2.19.4, Guava 30.1-jre, Tomcat 10.1.50, Log4j API 2.24.3, and Tika 3.2.2. Dependency remediation is a separate security workstream; the successful workflow status does not mean the findings are resolved.

## 12. PR #71 POS runtime environment isolation test (2026-12-03)

PR #71 was squash-merged as `dca7c2d8af08be88c8f21dfd7ef4e6d76df86017`. The packaged POS launch smoke test removes legacy `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` variables from its process environment and supplies only `POS_DB_URL`, `POS_DB_USERNAME`, and `POS_DB_PASSWORD`. All six required pull-request workflows passed on the exact PR head, and all six post-merge workflows passed on the merge commit. This confirms the test-only environment-isolation change is integrated and validated; it does not change the legacy default application, runtime properties, database, schema, API, or business behavior.

## 13. PR #71 post-merge Dependency-Check report (2026-12-03)

The OWASP Dependency-Check workflow on merge commit `dca7c2d8af08be88c8f21dfd7ef4e6d76df86017` completed successfully and generated report artifact `15725938877` at `2026-12-03T13:37:21Z`. It scanned 115 dependency instances (79 unique), reported 17 dependencies with vulnerability matches and 197 CVE associations, and suppressed none. The workflow log confirms that the report was freshly generated on this merge commit; its NVD database was last checked at `12:37:55Z` and the scan reused the database cache because the update interval had not elapsed. These are scanner matches, not 197 confirmed exploitable application flaws. CPE associations must be mapped to the actual Maven coordinates, affected artifact, vulnerable code path, configuration, and vendor-fixed versions before remediation. The workflow currently sets `failBuildOnCVSS=11`, above the maximum CVSS score, so a successful job means the scan/report completed—not that a severity threshold was enforced or that vulnerabilities were resolved.

The source review confirms `jjwt:0.9.1` is directly declared and used by the legacy `com.zirocraft.billingsoftware.util.JwtUtil`; it is not part of the `com.zirocraft.pos` package boundary. However, because the Maven artifact is shared, the dependency may still be packaged in the POS executable JAR. Removing or upgrading it must be treated as a legacy compatibility task and a POS artifact minimization task, not as proof of a POS-native JWT implementation. No dependency version, runtime, schema, API, or business behavior was changed by this audit update.

## 14. PR #75 dependency evidence workflow and PR #77 transitive dependency remediation (2026-12-03)

PR #75 was squash-merged into `main` as `c0f2b33a4a029f95c3faf90ec84574f04da673c0`. It extends the OWASP Dependency-Check workflow to publish the verbose Maven dependency tree alongside the HTML report. The artifact makes selected Maven versions and their dependency paths reviewable from the same exact scan run rather than relying on a separately executed local tree.

PR #77 was squash-merged as `497de4fd91e22815d322393ee16e08a45b5dba9e` after all six required pull-request workflows passed on exact PR head `28517cac8b51ee527c5fdb6c5b4757063b21e3ea`: Backend CI, OWASP Dependency Check, CodeQL, Trivy Filesystem Scan, Maven Quality Reports, and Gitleaks. The change only adds Maven dependency-management overrides; it does not modify application source, runtime profile selection, database/schema, API, or business behavior.

The PR #77 OWASP run `47140426333` published artifact `15743537028`, generated at `2026-12-03T15:36:41Z`. The paired dependency tree confirms:
- `com.google.guava:guava:33.7.2-jre` is selected for the `owasp-java-html-sanitizer:20220608.1` transitive path, managed from `30.1-jre`.
- `org.apache.commons:commons-lang3:3.18.0` is selected for the Springdoc `2.2.0` / Swagger Core `2.2.15` transitive path, managed from `3.12.0`.

The matching Dependency-Check HTML report scanned 115 dependency instances (79 unique), reported 15 dependencies with vulnerability matches and 194 CVE associations, and suppressed none. The exact Guava 33.7.2-jre and Commons Lang 3.18.0 report sections are marked `notvulnerable`; the earlier Guava findings (CVE-2023-2976, CVE-2020-8908, and CVE-2026-102554) and Commons Lang finding (CVE-2025-48924) do not appear against these selected versions in this report. This is evidence for these two selected artifacts only, not a statement that the entire dependency graph is vulnerability-free. The NVD database timestamp in the report is `2026-12-03T12:37:55Z`, so the scan's database freshness remains a separate consideration.

### Remaining applicability and framework work

A targeted source search found ordinary Jackson `ObjectMapper` use in legacy controllers/services, but no matches for `activateDefaultTyping`, `@JsonTypeInfo`, or `ACCEPT_CASE_INSENSITIVE_PROPERTIES` in the searched repository source. This lowers evidence for the specific configuration preconditions previously identified for the Jackson findings; it does not prove that every deserialization path or runtime-supplied mapper configuration is safe. Review request-controlled deserialization and mapper construction before classifying those findings as not applicable.

The legacy `SecurityConfig` uses a custom Spring Security header writer. The Dependency-Check baseline includes Spring Security 6.5.7; its reported advisory must remain a remediation priority until the dependency is moved to a vendor-fixed compatible release or a supported framework line and verified with security regression tests. Do not close this finding solely because the custom header writer was found; the advisory's precise affected component and conditions still require mapping.

The current dependency graph remains on Spring Boot 3.5.9 / Spring Framework 6.2.15. Spring Boot 4.2.0 was released on 2026-11-19 and upgrades to Spring Framework 7.1.0 and Spring Security 7.2.0, among other major dependency changes. The upgrade path is therefore a major compatibility exercise, not a safe property-only override. A separate, non-production compatibility spike should inventory Spring APIs, starters, tests, persistence, security configuration, OpenAPI, and third-party integrations; it must not change the legacy default entry point or authorize runtime cutover. See the [Spring Boot 4.2.0 release announcement](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now/) and [official 4.2 release notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes).

The Dependency-Check workflow still uses `failBuildOnCVSS=11`, which is above the maximum CVSS score. A green scan means report generation completed; it is not a severity gate. Keep report review and explicit remediation acceptance as required controls until a separate policy change introduces a tested, non-disruptive threshold.

No production runtime, default Start-Class, database/schema, API, business behavior, or legacy compatibility boundary was changed by PR #75, PR #77, or this documentation update.

## 15. Revision history

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-03 | Initial read-only runtime configuration, resource, packaging, and verification audit |
| 1.1 | 2026-12-03 | Added CodeQL CI executable-JAR manifest guard for the explicitly retained legacy default Start-Class; deployment profile and launch verification remain open | Prior revision |
| 1.2 | 2026-12-03 | Added opt-in POS profile-level plugin mainClass configuration and dual-manifest CI assertion; verification pending | Prior revision |
| 1.3 | 2026-12-03 | Fixed over-escaped carriage-return stripping in the POS manifest assertion after logs proved the JAR was correct but the comparison input was corrupted | Prior revision |
| 1.4 | 2026-12-03 | Attempted root/profile `start-class` override; CI proved the inherited repackage execution still selected the legacy class | Prior revision |
| 1.5 | 2026-12-03 | Attempted a same-ID inherited execution override; CI still produced the legacy POS-profile manifest | Prior revision |
| 1.6 | 2026-12-03 | POS profile now skips inherited repackage and adds an independent POS repackage execution; Dependency Check uses Central mirror and retry policy | Prior revision |
| 1.7 | 2026-12-03 | Applied project-scoped Central mirror to all Maven-based CI workflows; fresh CI verification of packaging and dependency audit remains required | Prior revision |
| 1.8 | 2026-12-03 | Recorded successful six-workflow post-merge evidence and strengthened POS profile smoke test to verify dedicated POS_DB_* resolution and Hibernate validate mode | Prior revision |
| 1.9 | 2026-12-03 | Added packaged POS executable-JAR process launch verification against disposable MySQL and corrected the prior revision's escaped-newline documentation formatting | Prior revision |
| 2.0 | 2026-12-03 | Recorded PR #70 runtime smoke evidence and OWASP dependency findings; documented PR #71's test of POS runtime independence from legacy environment variables | Prior revision |
| 2.1 | 2026-12-03 | Recorded PR #71 six-workflow PR and post-merge success, exact merge commit, fresh post-merge Dependency-Check report, non-gating threshold, and legacy-only JJWT usage boundary | Prior revision |\n| 2.2 | 2026-12-03 | Recorded dependency-tree workflow, exact PR #77 six-workflow success and merge, verified Guava/Commons Lang fixed versions, updated OWASP counts, applicability boundaries, and Spring Boot 4.2 compatibility-spike scope | Current revision |
