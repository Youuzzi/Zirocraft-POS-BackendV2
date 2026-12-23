# Runtime-Critical Legacy Dependency and Execution Trace

**Document ID:** ZP-REBUILD-038  
**Version:** 1.1  
**Date:** 2026-12-23  
**Status:** PHASE 1 WORKING TRACE — PARTIAL / NOT EXIT-ACCEPTED  
**Baseline:** `main` at `ca3bd1b98e45aeb263d698d1555e9f9a5afea242`  
**Scope:** Focused source-level trace of authentication, tenant/store context, order, pricing, inventory, audit events, shift background execution, and legacy media lifecycle.

## 1. Purpose and evidence boundary

This record turns a focused set of legacy source files into explicit runtime dependency edges and execution-path risks. It complements ZP-REBUILD-037; it does not replace the complete file-by-file inventory or the earlier domain-specific audits.

The review inspected imports, Spring stereotypes, transaction annotations, event/scheduling annotations, class declarations, and selected method bodies of the files listed below. The current revision directly traces the async listener, scheduled stale-shift detector, and media transaction callback integration. This is not a complete method-by-method call graph, database query audit, or proof of production runtime behavior. Where method-level semantics, transaction propagation, executor configuration, filter order, or query predicates have not been inspected, they are explicitly left open.

No source, runtime, schema, endpoint, or frontend changes are included. No file move, deletion, OAD closure, or cutover is authorized by this document.

## 2. Confirmed dependency edges

| Source component | Observed dependency | Architectural implication |
|---|---|---|
| `SecurityConfig` | `JwtRequestFilter`, `TenantFilter`, `AppUserDetailService` | Authentication and tenant context are coupled in the legacy web-security composition. Replacement must define filter ordering and fail-closed behavior explicitly. |
| `TenantFilter` | `StoreContext`, `StoreRepository`, `JwtUtil`, JPA `EntityManager`, Hibernate `Session` | Request scope resolution is not merely a controller concern; it mutates/uses persistence-session filtering and depends on legacy identity/token parsing. |
| `JwtRequestFilter` | `AuthSessionEntity`, `MembershipEntity`, `UserEntity`; corresponding repositories; `JwtUtil` | JWT authentication is coupled to persisted account, membership, and session state. A replacement cannot safely copy token parsing alone. |
| `AuthServiceImpl` | `StoreContext`, `MembershipRepository`, membership status and store role enums | Login/store selection semantics depend on current store scope and membership state; identity and authorization ownership need separation in the new design. |
| `OrderController` | `OrderEntity`, `OrderItemEntity`, legacy IO DTOs, `OrderServiceImpl` | The HTTP adapter exposes persistence types in its source-level boundary; target API DTOs should be independent of persistence entities. |
| `OrderServiceImpl` | `StoreContext`, `InventoryEngine`, `PricingEngine`, broad entity/enum/IO/repository packages, `OrderEvent`, `ApplicationEventPublisher` | The order application service is a high-coupling orchestration point spanning order, pricing, inventory, persistence, transport DTOs, and events. It is not a safe mechanical relocation unit. |
| `PricingEngine` | `SettingServiceImpl`, `SettingEntity` | Pricing calculation is coupled to a concrete settings service and persistence model; target pricing needs an explicit typed policy/configuration contract. |
| `InventoryEngine` | `StoreContext`, legacy entities, enums, and repositories | Stock mutation depends on legacy store context and persistence models; preserve business behavior only after stock ownership and ledger invariants are re-established. |
| `OrderEventListener` | `OrderEvent.storeId`, `StoreContext`, `AuditServiceImpl` | The async listener explicitly rejects missing store IDs, sets scope from the event, and clears it in `finally`; this prevents accidental dependence on the request thread but does not provide durable delivery or retry. |
| `ShiftCleanupTask` | system-scoped `StoreRepository`, `StoreContext`, `ShiftEntity`, `ShiftRepository`, `AuditServiceImpl` | The hourly job enumerates active stores globally, establishes and clears scope per store, detects (but does not close) shifts open for at least 12 hours, and runs all stores in one transaction. Per-store exception handling does not prove transaction recovery/continuation. |

## 3. Execution and transaction evidence

### 3.1 Transactional application services

- `OrderServiceImpl` declares multiple methods with `@Transactional`; the observed annotations include `READ_COMMITTED`, with some methods also specifying rollback for `Exception`.
- `InventoryEngine` declares `@Transactional(isolation = Isolation.READ_COMMITTED)`.
- `AuthServiceImpl` includes a read-only transactional method.
- `ShiftCleanupTask` declares `@Transactional` on its scheduled operation.

These annotations establish transaction participation points, not the full transaction graph. Propagation, nested calls, flush timing, lock acquisition order, rollback side effects, and database isolation behavior still require method-level and integration-test review.

### 3.2 Persistence locking

- `OrderRepository`, `ItemRepository`, and `ShiftRepository` import Spring Data JPA lock/query facilities.
- This is evidence that at least some critical persistence paths use explicit locking mechanisms; the exact locked methods, lock modes, predicates, and caller coverage must be mapped before redesign.
- `StockLedgerRepository` is a JPA repository over the legacy `StockLedgerEntity`; its existence alone does not establish ledger immutability, append-only enforcement, or balance reconciliation guarantees.

### 3.3 Asynchronous event execution

- `OrderEventListener` is a Spring component with `@Async` and `@EventListener`.
- The event carries `storeId`; the listener rejects a null value, calls `StoreContext.setScope(event.getStoreId())`, invokes `AuditServiceImpl.log`, and clears the ThreadLocal in `finally`.
- This is explicit worker-scope setup, not request-thread context propagation. It prevents the async worker from relying on a possibly absent request ThreadLocal.
- The handler remains `@Async @EventListener`, not a transactional event listener or durable outbox. Atomicity with the originating order transaction, durable delivery, retry, deduplication, and recovery after process failure are not established.
- No dedicated async worker-context/failure/retry test was found in the inspected test set. The source behavior is documented in greater detail in ZP-REBUILD-040 §4.1; the audit durability boundary is also covered by ZP-REBUILD-026.

### 3.4 Scheduled execution

- `ShiftCleanupTask.detectStaleShiftStatus()` runs hourly (`0 0 * * * *`) and is annotated `@Transactional`.
- It enumerates all non-deleted stores with the system-scoped `StoreRepository.findByDeletedAt(0L)`. For each store it sets `StoreContext`, queries that store's OPEN shifts using an explicit `storeId`, detects shifts open for at least 12 hours, writes a SYSTEM audit event, and clears context in `finally`.
- It is detection-only: it does not auto-close shifts, auto-pay, or change the shift status.
- One transaction spans the global enumeration and all per-store work. The catch block logs a store failure and attempts a second audit write, but a persistence exception may already have marked the transaction rollback-only; catching it does not prove that later stores can commit independently or that the overall transaction can succeed.
- No dedicated scheduler test proves continuation after a per-store database failure, transaction recovery, ThreadLocal cleanup on every exceptional path, or isolation across successive stores. See ZP-REBUILD-040 §4.2 for the detailed control-flow and transaction-risk trace.
- Do not change transaction scope, stale-shift threshold, or auto-close behavior without an explicit operational decision and tests; scheduled processing must not be moved into a new module until scope, actor attribution, concurrency, and shift policy are explicit.

### 3.5 Media execution boundary

- Legacy production upload consumers remain `ItemServiceImpl` (item create/image replacement) and `CategoryServiceImpl` (category create/delete). They use `FileUploadServiceImpl` and `UploadFileTransactionLifecycle` for filesystem work coordinated with Spring transaction callbacks.
- The writer and `WebConfig` now share `UploadDirectoryResolver.resolve(app.upload.dir)`; the earlier source-level writer/reader path mismatch (UP-01) is addressed. This is path-resolution parity, not proof of persistent-volume durability, multi-instance visibility, or backup/restore.
- Legacy `/uploads/**` delivery remains public and bypasses tenant/store authorization. The extracted `ImageUploadPolicy`, `ImageContentTypeDetector`, and OWASP catalog sanitizer are not yet wired into a complete new POS upload/catalog use case. The legacy upload service retains its own detection and validation path.
- Transaction callbacks provide best-effort rollback cleanup and after-commit deletion; they are not durable across process crashes and no retry/reconciliation worker was identified. Item soft-delete retains its image reference and file. See ZP-REBUILD-044 for the detailed storage, consumer, and lifecycle audit.

## 4. Migration consequences

1. **Do not relocate the legacy package wholesale.** The observed graph crosses transport, identity, tenant scope, domain orchestration, persistence, and infrastructure.
2. **Build new boundaries before adapters.** New application services should depend on domain-owned ports/contracts, not legacy repositories, entities, IO DTOs, or implementation classes.
3. **Treat order as orchestration, not one aggregate of all business concerns.** Pricing, payment, inventory, fulfillment, kitchen, and audit lifecycles require separately governed contracts.
4. **Rebuild request and worker context independently.** HTTP request scope and scheduled/async execution scope are different execution environments.
5. **Preserve concurrency evidence.** Existing lock usage must be traced to the actual write invariants and covered by production-database integration tests before replacing it.
6. **Keep audit durability unresolved.** Async event observation is not proof of durable audit persistence; the relevant audit and financial-finalization decisions remain separate gates.
7. **Keep the legacy runtime intact until replacement is packaged and verified.** Maven still selects the legacy application entry point according to ZP-REBUILD-037.

## 5. Focused source set inspected

- `config/SecurityConfig.java`
- `config/StoreContext.java`
- `config/UploadDirectoryResolver.java`
- `service/impl/UploadFileTransactionLifecycle.java`
- `filter/TenantFilter.java`
- `filter/JwtRequestFilter.java`
- `service/impl/AuthServiceImpl.java`
- `service/impl/OrderServiceImpl.java`
- `engine/PricingEngine.java`
- `engine/InventoryEngine.java`
- `util/ShiftCleanupTask.java`
- `event/OrderEvent.java`
- `event/OrderEventListener.java`
- `controller/OrderController.java`
- `controller/AuthController.java`
- `controller/ShiftController.java`
- `repository/OrderRepository.java`
- `repository/ItemRepository.java`
- `repository/StockLedgerRepository.java`
- `repository/MembershipRepository.java`
- `repository/ShiftRepository.java`

## 6. Remaining Phase 1 work

- Complete method-level call/dependency tracing for all 151 production Java files (123 legacy and 28 new POS at the current baseline).
- Map every repository and entity to exact V9 table(s), including unmapped, many-to-many, and legacy-only persistence.
- Inspect all controller methods and request/response DTO validation against the frontend consumer audit.
- Trace every transaction participant, lock, idempotency mechanism, event, scheduler, upload, and external integration.
- Map tests to the behaviors and classes they actually verify; identify untested and misleading coverage.
- Inspect runtime resources, SQL assets, uploads, configuration, scripts, and build/runtime entry-point coupling.
- Produce the complete evidence-backed disposition and migration-risk matrix before Phase 1 exit review.

**Phase 1 status remains OPEN.** The former `TenantConfig` duplicate is no longer present in the current source tree; its removal was separately justified by a repository-wide no-caller search and does not replace active `StoreContext`. This partial trace is discovery evidence only and does not authorize source relocation, deletion, schema changes, or runtime cutover.

## 7. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-03 | Initial focused runtime dependency and execution trace | Prior revision |
| 1.1 | 2026-12-23 | Rebased to main `ca3bd1b`; corrected async worker scope and scheduled per-store execution evidence; recorded media runtime boundary and updated inventory count | Current revision |
