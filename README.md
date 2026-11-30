# ZiroCraft POS Backend

ZiroCraft POS is being rebuilt as an independent, multi-tenant POS SaaS product using a **Java 21 / Spring Boot Modular Monolith** architecture.

The new implementation namespace is:

`com.zirocraft.pos`

## Current rebuild status

- The isolated Modular Monolith foundation is under active development on `rebuild/modular-monolith-foundation`.
- The rebuild is not yet a production-ready replacement for the legacy runtime.
- New code must not depend on the legacy `com.zirocraft.billingsoftware` namespace.
- Legacy cleanup is owner-authorized and will be performed in staged, verified changes after replacement capabilities and runtime wiring are ready.
- Do not interpret a documented proposal as an implemented or verified feature.

## Product boundaries

- ZiroCraft POS is a standalone product with its own backend, database, tenant identity, authorization, outlet inventory, and workflows.
- ZiroCraft WMS is a separate standalone product. Neither product depends on the other.
- POS sales must never directly mutate WMS warehouse inventory.
- Any future POS/WMS integration is optional, contract-driven, and requires separate approval.
- The POS tenant-facing platform is distinct from the Central Platform operator control plane.

## Engineering documentation

Start here:

- [Modular Monolith Engineering Documentation](docs/modular-monolith/README.md) — canonical navigation for product, architecture, API, security, data, workflows, quality, operations, and delivery planning.
- [Architecture decisions](docs/governance/OPEN_ARCHITECTURE_DECISIONS.md) — unresolved decisions that must not be silently assumed.
- [Document Registry](docs/governance/DOCUMENT_REGISTRY.md) — controlled document inventory and canonical paths.
- [Rebuild discovery workspace](docs/rebuild/README.md) — legacy audit, V9 traceability, threat matrix, workflow analysis, and verification design.

## Development

The repository now contains a separately selectable `com.zirocraft.pos.bootstrap.PosApplication` with namespace-restricted scanning, a dedicated `pos` profile (`POS_DB_URL`, `POS_DB_USERNAME`, `POS_DB_PASSWORD`), and an H2 context smoke test. The packaged default entry point and Maven artifact remain legacy during the transition. Follow the canonical Modular Monolith documentation and current CI checks; the new runtime is a foundation, not yet a feature-complete or production-ready POS backend.

Do not deploy this rebuild branch as a production replacement until the new runtime, persistence, security, API contracts, migration strategy, operational controls, and rollback/cutover gates have been implemented and verified.
