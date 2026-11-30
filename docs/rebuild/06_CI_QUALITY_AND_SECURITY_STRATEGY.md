# POS CI, Quality, and Security Strategy

**Version:** 1.3  
**Status:** APPROVED TOOLING DIRECTION — staged implementation; individual enforcement thresholds remain subject to baseline evidence.
**Scope:** ZiroPOS BackendV2 rebuild branch and its eventual production pipeline.
**Boundary:** This strategy does not approve OADs, alter business scope, authorize runtime cutover, or remove legacy code.

## 1. Objective

The pipeline must provide evidence for correctness, architecture boundaries, security, data integrity, dependency health, and release artifacts. A green workflow is not a substitute for meaningful tests, and adding a scanner without reviewing its findings does not constitute security assurance.

The current repository contains both the legacy `com.zirocraft.billingsoftware` application and the isolated rebuild namespace `com.zirocraft.pos`. Until the legacy application is retired through the approved lifecycle, repository-wide scanners may report legacy findings. Findings must be classified and tracked; they must not be silently suppressed or misrepresented as new-code defects.

## 2. Approved toolchain direction

| Concern | Tool | Intended evidence |
|---|---|---|
| Unit and application integration tests | JUnit 5, Spring Boot Test, Mockito | Business behavior, validation, error paths |
| Real database integration | Testcontainers (MySQL) | SQL behavior, schema constraints, transaction semantics |
| Architecture boundaries | ArchUnit | Modular dependency direction and forbidden dependencies |
| Coverage | JaCoCo | Line/branch coverage and trend; thresholds set after meaningful test baseline |
| Static bug analysis | SpotBugs | Bytecode-level defect patterns |
| Maintainability rules | PMD | Complexity, unsafe patterns, maintainability |
| Formatting/conventions | Checkstyle | Consistent, reviewable source conventions |
| Source security analysis | GitHub CodeQL | Security-relevant source-code patterns |
| Dependency vulnerability analysis | OWASP Dependency-Check | Known CVEs in resolved dependencies |
| Secret detection | Gitleaks | Accidental credential/token commits |
| API dynamic security | OWASP ZAP | Runtime HTTP/API attack-surface checks |
| Container/filesystem security | Trivy | OS packages, application dependencies, image and configuration findings |
| Supply-chain evidence | SBOM (CycloneDX) | Component inventory for build/release artifacts |

Tool versions and action references must be pinned to reviewed releases; production workflows should prefer immutable commit SHAs after initial validation.

## 3. Pipeline layers

### Pull request fast gates
- Maven compile/test and ArchUnit.
- JaCoCo report generation.
- CodeQL source analysis.
- Gitleaks secret scan.
- Trivy filesystem scan.
- Dependency vulnerability scan and static quality checks as their legacy/new-code baselines are established.

### Scheduled and release gates
- Full dependency audit and SBOM generation.
- Container image build and Trivy image scan once a supported Dockerfile/image build exists.
- OWASP ZAP baseline/full API scan only against a dedicated, disposable test deployment with seeded test data.
- Full integration and migration verification against disposable MySQL via Testcontainers.

### Domain-specific verification
- Tenant/store isolation: positive and negative cross-scope tests.
- Authorization: deny-by-default, role/permission matrix, direct service-layer authorization tests.
- Financial integrity: decimal precision, immutable ledger semantics, reversal paths, transaction rollback, idempotency.
- Concurrency: duplicate submission, numbering, stock contention, payment/finalization races.
- Persistence: Flyway migration from empty schema and supported upgrade path, schema parity and backup/restore exercises.

## 4. Enforcement policy

1. Critical security findings, leaked secrets, failed tests, broken architecture rules, and confirmed tenant/financial integrity violations must block merge.
2. High-severity dependency/source findings block once the initial legacy baseline has been triaged and an explicit exception process exists.
3. Medium/low findings are reported and prioritized; they are not ignored indefinitely.
4. Exceptions require a documented owner, rationale, affected component, compensating control, expiry/review date, and tracking reference. No blanket scanner disablement.
5. A scanner's report-only mode is temporary baseline collection, not a pass.
6. Do not set coverage thresholds against an empty or trivial new-code namespace. Establish meaningful module tests first, then enforce branch/line thresholds on changed/new code where feasible.
7. ZAP must not target production or a developer's personal environment from CI.
8. Never place production secrets or real customer data in CI.

## 5. Current baseline and constraints

At the time this strategy was added:
- Workflows now include Backend CI, CodeQL, Gitleaks, Trivy filesystem, Maven Quality Reports, and OWASP Dependency-Check; scan outcomes must be checked per commit.
- ArchUnit 1.4.1 and Testcontainers 2.0.5 are already declared in `pom.xml`.
- The source tree still contains a substantial legacy application and its tests. The new namespace currently contains only foundational value objects and architecture tests.
- The root Maven build is shared with legacy source. Quality tooling is isolated in the optional `quality` Maven profile; SpotBugs, PMD, and Checkstyle findings are report-only during baseline collection.
- JaCoCo, SpotBugs, PMD, and Checkstyle are configured in `pom.xml` and executed by `.github/workflows/maven-quality.yml`.
- OWASP Dependency-Check runs as a separate workflow to avoid coupling vulnerability database updates to the regular Maven test lifecycle. The workflow reads an optional NVD API key through the `NVD_API_KEY` environment variable, uses bounded retry attempts, and caches the local vulnerability database only after a successful scan. Failed/partial NVD updates are not cached as a trusted baseline. Without an API key, initial database population may be slow and remains subject to upstream NVD availability. The workflow uses report-only CVSS handling while the legacy baseline is triaged.
- No application container build/deployment target is yet established for a safe ZAP or image-scan stage.

## 6. Rollout sequence

1. Establish this documented baseline and add independent source/secret/filesystem scanning workflows.
2. Review first scan results; classify legacy versus rebuild findings and fix actionable issues without broad suppressions.
3. Run the optional Maven quality profile and inspect JaCoCo, SpotBugs, PMD, and Checkstyle artifacts; keep baseline findings report-only while they are triaged.
4. Review OWASP Dependency-Check findings and configure an NVD API key where available; move from report-only to explicit severity gates after baseline triage.
5. Expand Testcontainers coverage for new modules and database migrations.
6. Add disposable test deployment, API contract inventory, and OWASP ZAP.
7. Add reproducible container build, Trivy image scan, and SBOM generation.
8. Introduce required status checks and merge protection only after the checks are stable and the owner approves repository governance changes.

## 7. Verification and maintenance

Every tool must have an owner, purpose, version, execution trigger, output artifact, severity policy, and exception process. Review workflow permissions using least privilege. Pin third-party actions, use timeouts, avoid exposing secrets to untrusted pull-request code, and keep CI data synthetic.

Update this document whenever tool selection, enforcement policy, or pipeline topology changes. Update the Document Registry and rebuild index in the same documentation change set.
