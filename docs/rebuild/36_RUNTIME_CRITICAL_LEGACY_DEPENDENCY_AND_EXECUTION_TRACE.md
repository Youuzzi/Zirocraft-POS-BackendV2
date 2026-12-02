# Runtime-Critical Legacy Dependency and Execution Trace

**Document ID:** ZP-REBUILD-038  
**Version:** 1.0  
**Date:** 2026-12-03  
**Status:** PHASE 1 WORKING TRACE — PARTIAL / NOT EXIT-ACCEPTED  
**Baseline:** `main` after merge `997a4dd1afc56c07c0aa121990c42bb8de3006a1`  
**Scope:** Focused source-level trace of authentication, tenant/store context, order, pricing, inventory, audit events, and shift background execution.

## 1. Purpose and evidence boundary

This record turns a focused set of legacy source files into explicit runtime dependency edges and execution-path risks. It complements ZP-REBUILD-037; it does not replace the complete file-by-file inventory or the earlier domain-specific audits.

The review directly inspected the imports, Spring stereotypes, transaction annotations, event/scheduling annotations, and class declarations of the files listed below. This is not yet a complete method-by-method call graph, database query audit, or proof of production runtime behavior. Where method-level semantics, transaction propagation, executor configuration, filter order, or query predicates have not been inspected, they are explicitly left open.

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
| `OrderEventListener` | `OrderEvent`, `StoreContext`, `AuditServiceImpl` | Order event handling includes asynchronous audit behavior and depends on request-scoped context that may not naturally exist on a worker thread. |
| `ShiftCleanupTask` | `StoreContext`, `ShiftEntity`, `StoreEntity`, shift/store repositories, `AuditServiceImpl` | Scheduled shift processing is coupled to store context, persistence, and audit. Background execution needs explicit per-store scope and actor/system attribution. |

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
- The listener depends on `StoreContext` and `AuditServiceImpl`.
- The current evidence does not establish whether tenant/store context is captured in the event payload, propagated by a task decorator, or re-resolved safely. It also does not establish durable delivery, retry, deduplication, or behavior after process failure.
- The target architecture must not assume an in-process asynchronous listener is equivalent to a durable outbox or guaranteed audit delivery.

### 3.4 Scheduled execution

- `ShiftCleanupTask` is a Spring component with cron expression `0 0 * * * *` (hourly at minute zero).
- It accesses shift/store repositories and the audit service, and uses `StoreContext`.
- The exact store iteration strategy, context setup/cleanup, stale-shift state transition, idempotency, concurrent scheduler behavior, and audit failure behavior remain to be verified from method bodies and tests.
- Scheduled processing must not be moved into a new module until scope, actor attribution, concurrency, and financial/shift policy are explicit.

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
- `config/TenantConfig.java`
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

- Complete method-level call/dependency tracing for all 133 production Java files.
- Map every repository and entity to exact V9 table(s), including unmapped, many-to-many, and legacy-only persistence.
- Inspect all controller methods and request/response DTO validation against the frontend consumer audit.
- Trace every transaction participant, lock, idempotency mechanism, event, scheduler, upload, and external integration.
- Map tests to the behaviors and classes they actually verify; identify untested and misleading coverage.
- Inspect runtime resources, SQL assets, uploads, configuration, scripts, and build/runtime entry-point coupling.
- Produce the complete evidence-backed disposition and migration-risk matrix before Phase 1 exit review.

**Phase 1 status remains OPEN.** This partial trace is discovery evidence only and does not authorize source relocation, deletion, schema changes, or runtime cutover.
