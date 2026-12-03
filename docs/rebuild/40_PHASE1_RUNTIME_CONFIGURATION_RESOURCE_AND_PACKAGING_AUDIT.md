# Phase 1 Runtime Configuration, Resource, and Packaging Audit

**Document ID:** ZP-REBUILD-042  
**Version:** 1.8  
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

### RT-01A — Opt-in POS packaging profile requires explicit plugin binding

The first CI attempt verified that the default JAR retained the legacy entry point, but the -Ppos-runtime build still packaged BillingsoftwareApplication. The failure was not a Java compilation error: Maven completed successfully, while the manifest assertion correctly rejected the wrong Start-Class.

The profile's conventional start-class property alone did not reliably override the inherited Spring Boot Maven Plugin configuration in the effective packaging path. The POM now binds the plugin mainClass directly to a dedicated runtime.main-class property; the base property retains the legacy class and the opt-in profile overrides it with PosApplication.

**Verification gate:** the CodeQL workflow must prove both manifests independently on the same commit, including the explicit POS main-class user property in the opt-in build. This packaging assertion is not a POS startup, database, migration, or production-readiness test.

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

### VF-01 — CI verifies both default and opt-in packaged runtime entry points

The Backend CI workflow runs Maven tests on Java 21. CodeQL builds the Maven project with tests skipped. The repository contains a POS bootstrap context test, but the Maven plugin's configured default main class remains the legacy application.

The CodeQL workflow packages the default executable artifact and asserts its manifest `Start-Class` is the explicitly configured legacy `BillingsoftwareApplication`. It then packages with the opt-in Maven `pos-runtime` profile and asserts `Start-Class=com.zirocraft.pos.bootstrap.PosApplication`. The intended selection uses Spring Boot's conventional `start-class` Maven property: a legacy default and a profile-scoped POS override. CI exposed that a custom `runtime.main-class` property was not reflected in the repackage manifest; the profile now uses the conventional property and removes the competing explicit plugin `mainClass` configuration. Verification is pending. This proves both artifact-selection paths at manifest level; it does not launch either JAR, prove deployment profile selection, or establish production runtime behavior. No container/runtime deployment manifest was present in the filtered repository tree paths examined for this audit; the full repository tree should be checked before making any repository-wide absence claim.

**Disposition:** CI verifies the packaged default legacy entry point and the opt-in POS entry point separately. Use `./mvnw -Ppos-runtime package` to build the POS-selected artifact; the profile is opt-in and does not change default packaging. Keep legacy runtime behavior explicit until an approved cutover. An executable-JAR launch/profile test remains a cutover gate.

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
5. The CodeQL workflow asserts both the default legacy and opt-in POS executable-JAR manifest `Start-Class` values. The latest CI run confirmed the custom property approach still emitted the legacy Start-Class; the build now uses Spring Boot's conventional `start-class` property and must pass CI before the assertion is treated as verified. Add a reproducible packaged-artifact launch/profile test at the cutover gate to assert the selected application class and active profile.
6. Reconcile RT-01/RT-02 and RS-01 with the canonical gap register only after checking for existing entries; no GAP/OAD is closed by this audit.
7. Keep Phase 1 open until source, tests, database/schema, dependencies, runtime resources, and exit criteria are fully reconciled.

## 7. Explicit non-claims

- No proof that production contains only the tracked static uploads.
- No proof that every POS profile property is absent from external deployment configuration.
- CI verifies the built executable JAR manifest for both the default legacy build and opt-in `pos-runtime` build; it does not launch either JAR or prove the deployment's selected profile.
- No authorization to switch the packaged main class, change Hibernate defaults, relocate media, delete legacy assets, or alter tenant/public media policy.
- No GAP/OAD closure and no Phase 1 exit acceptance.

## 8. Revision history

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-03 | Initial read-only runtime configuration, resource, packaging, and verification audit |
| 1.1 | 2026-12-03 | Added CodeQL CI executable-JAR manifest guard for the explicitly retained legacy default Start-Class; deployment profile and launch verification remain open |
| 1.2 | 2026-12-03 | Added opt-in pos-runtime Maven packaging and CodeQL manifest verification for both legacy default and POS profile artifacts; no runtime cutover or launch proof |
| 1.3 | 2026-12-03 | Replaced profile-level plugin configuration with a custom runtime.main-class property after the initial manifest assertion failed; CI showed the custom property still did not control the repackage manifest |\n| 1.4 | 2026-12-03 | Switched to Spring Boot's conventional start-class property and removed the explicit plugin mainClass override; dual-manifest CI verification pending |

## 8. PR #66 packaging correction (2026-12-03)

The previous attempt bound `mainClass` directly to a custom `runtime.main-class` property. The Maven user-property override did not change the packaged `Start-Class`, showing that the direct plugin configuration remained authoritative over the attempted property override. The profile-property-only correction also failed: the packaged manifest still used the legacy class. The profile now customizes the parent's existing Spring Boot `repackage` execution by matching execution ID `repackage` and setting that execution's `mainClass` to `com.zirocraft.pos.bootstrap.PosApplication` directly. This follows Spring Boot's documented same-execution-ID customization rule and avoids relying on profile property interpolation. CI builds with `-Ppos-runtime` and verifies the actual JAR manifest; this remains unverified until the workflow passes.

## 9. Repackage execution binding correction (2026-12-03)

The previous profile-level `start-class` override did not affect the inherited `repackage` execution in the produced artifact. The current profile contributes configuration to the inherited execution using the exact ID `repackage`, with a literal POS `mainClass`. Using the same execution ID is important: it customizes the parent execution rather than adding a second repackage execution. The default build remains on the legacy entry point. See Spring Boot's plugin guidance on [customizing the repackage execution](https://docs.spring.io/spring-boot/maven-plugin/using.html#using.repackage.customizing).
