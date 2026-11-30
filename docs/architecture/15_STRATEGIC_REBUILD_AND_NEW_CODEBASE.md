# ZiroPOS Strategic Rebuild Charter

**Document ID:** ZP-ARCH-015  
**Version:** 1.0  
**Status:** APPROVED — Owner-approved rebuild execution direction  
**Approved:** 2026-11-30  
**Scope:** New ZiroPOS backend implementation and documentation within the existing repository

---

## 1. Purpose

This charter records the owner-approved execution direction to build a new ZiroPOS backend foundation in a clean package namespace inside the existing repository, rather than making the legacy package the permanent foundation of the product.

The rebuild is evolutionary at repository and delivery level, but clean-slate at implementation-boundary level: the new implementation is designed independently, while legacy behavior and code are treated as reference material that may be selectively reused, adapted, or replaced.

## 2. Approved direction

The target is one independently deployable **Modular Monolith** rooted at:

`com.zirocraft.ziropos`

The new implementation must have explicit module ownership, stable contracts, controlled dependency direction, domain-owned transactions, tenant isolation, and testable security boundaries.

The existing legacy package `com.zirocraft.billingsoftware` is not the target architecture and must not become a permanent dependency of the new implementation.

## 3. Legacy handling

Legacy source and documentation are classified as reference material until replaced.

- Reuse only behavior and concepts whose correctness and ownership have been verified.
- Reimplement behavior when the legacy design violates approved product, security, data, or domain boundaries.
- Do not copy legacy entities, repositories, services, controllers, or security configuration wholesale into the new namespace.
- Do not introduce permanent dependencies from new modules to legacy packages.
- Do not delete legacy code, assets, configuration, database artifacts, or documentation merely because a new equivalent has been drafted.
- Record the reason and evidence for each adopted, rewritten, deprecated, or removed capability.

The legacy runtime remains intact until the replacement has passed the cutover gate.

## 4. Controlled build-and-replace lifecycle

The rebuild follows these stages:

1. **Isolate:** create the new package namespace and its architecture documentation without disturbing the legacy runtime.
2. **Design:** establish module ownership, contracts, dependency rules, data ownership, transaction boundaries, and security invariants.
3. **Build:** implement new modules incrementally. Adopt legacy business behavior only after review.
4. **Verify:** prove behavior with unit, integration, architecture, security, tenant-isolation, database-contract, and API-contract tests.
5. **Cut over:** make the new application the official runtime only after release-readiness evidence, deployment and data-migration plans, rollback strategy, and owner checkpoint.
6. **Retire:** remove legacy source and obsolete documentation only after reference scans, migration verification, rollback-window completion, and explicit cleanup approval.

No stage implies that the next stage is complete.

## 5. Execution clarification to the existing roadmap

The owner-approved roadmap remains the primary governance and acceptance framework. This charter clarifies the execution mode for the rebuild:

- The existing legacy implementation remains read-only except for separately approved urgent fixes.
- Work may begin in the isolated `com.zirocraft.ziropos` namespace and its new documentation while legacy inventory and contract discovery continue.
- This scoped new implementation work does not authorize legacy package moves, legacy deletions, schema changes, endpoint changes to the legacy runtime, or runtime cutover.
- Existing roadmap gates, evidence requirements, open-decision controls, and owner checkpoints remain applicable.
- Any conflict between an old implementation assumption and the owner-approved product direction must be recorded and resolved before the affected capability is implemented.

## 6. Documentation strategy

Documentation is rebuilt alongside the new implementation.

- New architecture and implementation specifications describe the new target, not the legacy package layout.
- Existing approved product principles and governance decisions remain authoritative unless explicitly superseded by an owner decision.
- Historical records and decision history are retained for traceability.
- Legacy implementation guides are marked historical, superseded, or archived only after their replacement is complete and their governance role is understood.
- The Document Registry and architecture index must be updated whenever controlled documents are added, renamed, superseded, or retired.
- Every merged implementation change must include corresponding documentation updates.

## 7. Mandatory product and governance boundaries

The new implementation must preserve:

1. POS and WMS as independent products, each with its own backend, database, tenant identity, authorization authority, workflows, and inventory ownership.
2. POS ownership of outlet/store inventory; WMS ownership of warehouse inventory.
3. Optional future POS–WMS collaboration only through explicit product-owned contracts. This charter does not authorize integration implementation.
4. Separation between POS customer identities/roles and Central Platform internal operator identities/roles.
5. The six Central Platform role definitions in ZP-ARCH-014 as target governance vocabulary only; implementation remains unauthorized by that document.
6. Backend-enforced tenant scope, authorization, business invariants, financial integrity, and auditability.
7. Modular Monolith as the initial deployment architecture. Microservices are not a required destination.

## 8. Evidence and change control

The rebuild must not claim a module is complete because its package exists or its code compiles. Completion requires the acceptance evidence defined for that module and its dependent boundaries.

Any change to product ownership, domain boundaries, security authority, persistence ownership, public API compatibility, or cutover strategy requires a documented decision and the applicable owner approval.

This charter authorizes the isolated rebuild direction. It does not approve every detailed module model, role matrix, schema, API, or business policy.
