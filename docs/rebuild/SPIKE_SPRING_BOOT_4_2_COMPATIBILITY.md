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
