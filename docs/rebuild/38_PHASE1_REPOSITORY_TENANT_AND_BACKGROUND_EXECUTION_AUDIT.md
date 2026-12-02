# Phase 1 Repository, Tenant Scope, and Background Execution Audit

**Document ID:** ZP-REBUILD-040  
**Version:** 1.0  
**Status:** PHASE 1 WORKING AUDIT — PARTIAL / NOT EXIT-ACCEPTED  
**Audit type:** Read-only source and test inspection  
**Baseline commit:** `3f8610b7f43661c29d5930cd190e53c9d84be188` (merge of PR #59)  
**Scope:** Legacy POS runtime repository query declarations/call sites, tenant/store context lifecycle, Hibernate filters, async/scheduled execution, upload/static resource exposure, and focused isolation tests.

## 1. Purpose and evidence boundary

This audit extends the Phase 1 source inventory, runtime dependency trace, and V9 entity-to-schema review. It maps selected repository declarations to their observed callers and follows the store scope through HTTP requests, async order events, and the scheduled stale-shift detector.

This is a focused source inspection, not a complete call graph or proof of runtime isolation. No Java, SQL, schema, frontend, configuration, test, or runtime behavior was changed. No legacy source was moved or deleted. No OAD was closed and no business or persistence policy was approved.

## 2. Repository query and call-site findings

### 2.1 OrderRepository

The repository retains five legacy query declarations without an explicit `storeId` predicate:

- `findSuccessfulOrdersFrom(start)`
- `findByCreatedAtBetweenAndDeletedAt(...)`
- `findByOrderStatusAndDeletedAtOrderByCreatedAtDesc(...)`
- `findByOrderNumberContainingIgnoreCaseAndDeletedAt(...)`
- `findByOrderStatusAndFulfillmentStatusAndDeletedAtOrderByCreatedAtDesc(...)`

The inspected code-search results found the active dashboard caller of successful-order aggregation using the scoped overload `findSuccessfulOrdersFrom(start, storeId)`. No call site was found for the other four legacy declarations in the indexed source search. This is a candidate for a complete build-time/reference audit and later cleanup, not proof that the methods are unreachable in every reflection, external, or unindexed path. Do not remove them until the full repository and API surface audit confirms no consumers.

The scoped order methods include explicit store predicates. The checkout/update/payment/void paths inspected in `OrderServiceImpl` obtain `StoreContext.getStoreId()`, select shifts/orders/items using store-scoped methods, and pass the same store ID to inventory mutation.

### 2.2 Shift, Expense, Item, and Membership repositories

- `ShiftRepository` exposes store-scoped reads and pessimistic-lock queries; the scheduled cleanup uses `findByStoreIdAndStatusAndDeletedAt`.
- `ExpenseRepository` exposes `findByStoreIdAndDeletedAt` in the inspected interface.
- `ItemRepository` exposes explicit store-scoped lookup, count, page, and row-lock methods; no unscoped item finder is declared in the inspected interface.
- `MembershipRepository` has store-scoped membership queries. `findByUser_IdAndDeletedAt` is intentionally global across a user's memberships and is used during login/store selection, before one store scope is selected. This is an identity-to-store discovery path, not an operational store-data query.
- `UserRepository.findByStoreIdAndEmailAndDeletedAt` resolves a user through an active membership for the supplied store, with active membership and user status predicates.

### 2.3 Stock ledger and inventory mutation

`StockLedgerRepository` currently exposes only inherited `JpaRepository` operations; the inspected production call sites use `save`, not tenant-unscoped ledger reads.

`InventoryEngine.processStockMutation` requires a current StoreContext, rejects an incoming item whose `storeId` differs from the active store, reloads item/ingredient rows through explicit store-scoped pessimistic-lock methods, and writes each ledger row with the active `storeId`. BOM reads use `findByStoreIdAndItem`. These are positive source-level controls; a full adversarial test matrix for direct service invocation, malformed associations, and concurrent cross-store access was not found in this audit.

### 2.4 Recipe repository delete method

`RecipeServiceImpl.saveRecipeMap` first resolves the parent item by active `storeId` and external ID, then calls `RecipeRepository.deleteByItem(item)`. New ingredient items are resolved with the same explicit store ID, and saved recipe rows carry that store ID. Read paths use `findByStoreIdAndItem(storeId, item)`.

The delete method itself has no explicit store predicate. Its current caller supplies a parent item already resolved in the active store, so the entity identity scopes the deletion under the observed implementation. The repository contract is nevertheless weaker than the read contract and does not independently express the tenant boundary. Preserve this as a hardening candidate; do not classify it as a demonstrated cross-store exploit without evidence of invalid/corrupt parent-child associations or another caller.

## 3. HTTP tenant filter and Hibernate filter lifecycle

### 3.1 Request flow

`TenantFilter` is registered in the Spring Security chain before `JwtRequestFilter`, and its servlet-container registration is explicitly disabled to prevent duplicate execution. It parses the signed bearer JWT itself to extract a positive numeric store ID, rejects missing/invalid scope, checks that the store exists and is not soft-deleted, sets `StoreContext`, enables Hibernate `tenantFilter` and `deletedFilter`, invokes the rest of the chain, and clears the ThreadLocal in `finally`.

The tenant filter runs before JWT authentication, so it independently parses the token rather than relying on an already-populated SecurityContext. The filter's store lookup is by global store primary key. It logs the associated tenant ID but the Hibernate filter is parameterized with the store ID.

### 3.2 Filter parameter naming and session boundary

The Hibernate filter parameter is named `tenantId`, but `TenantFilter` supplies `storeId`. The actual filter condition observed in the entity mapping is store-based. This is a naming mismatch that can mislead future maintainers and should be reconciled in a dedicated implementation change.

The filter is enabled on the Hibernate Session obtained from the request EntityManager. The source comment correctly notes that enabling a filter on one Session does not prove every repository operation uses that same Session. Existing integration tests provide some HTTP-level evidence, but this audit did not execute a full MySQL/Hibernate session-lifecycle validation across all repository and transaction paths. Explicit store predicates remain the stronger local contract for operational queries.

### 3.3 Public upload bypass

Both `TenantFilter.shouldNotFilter` and `SecurityConfig` exempt `/uploads/**`; the route is publicly permitted and static resources are served by `WebConfig`. This is consistent with public catalog-image delivery if uploaded assets are intentionally public. It is not appropriate for private tenant documents or sensitive media. The inspected upload service accepts image MIME types only (Tika detection), limits size to 2 MiB, generates UUID filenames, and returns a public `/uploads/<uuid>.<ext>` URL. No tenant-private asset authorization or ownership check is present in this serving path.

Treat asset classification as an explicit product/security requirement: public catalog media may use this route; private media requires a separate protected delivery model. No evidence here establishes that the current catalog images contain private data.

## 4. StoreContext across asynchronous and scheduled execution

### 4.1 Async order audit listener

`OrderEventListener` is an `@Async @EventListener`. It rejects events without a store ID, sets StoreContext from the event, invokes `AuditServiceImpl.log`, and clears the context in `finally`. This prevents inheriting the originating request's ThreadLocal and provides explicit store attribution on the async thread.

The listener remains an in-process asynchronous event handler, not a durable outbox or transactional event listener. The audit write therefore does not establish atomic delivery with the originating order transaction. A dedicated async failure/retry/worker-context test was not found in the inspected test set. The finally cleanup is positive source evidence, not delivery-guarantee evidence.

### 4.2 Scheduled stale-shift detector

`ShiftCleanupTask` enumerates all non-deleted stores through a global `StoreRepository.findByDeletedAt(0)` query. For each store it sets StoreContext, loads open shifts using explicit `storeId`, records stale-shift audit events, and clears StoreContext in a per-store `finally` block. It detects shifts open for at least 12 hours and does not auto-close them.

The whole scheduled method is annotated `@Transactional`, so one transaction spans the global store enumeration and all per-store processing. Per-store exception handling logs an error and attempts a further audit write, but catching an exception does not necessarily restore a transaction that the persistence provider has marked rollback-only. A failure in one store may therefore affect later work or the final commit. This is a transaction-isolation/resilience concern requiring an explicit design and tests; the audit does not change the job's transaction policy because doing so could alter operational semantics.

No dedicated scheduler test was found that proves continuation after a per-store database failure, rollback behavior, StoreContext cleanup on every path, or isolation between successive stores.

## 5. Upload storage and static resource path mismatch

`FileUploadServiceImpl` resolves its storage directory from `app.upload.dir` (default `uploads`) and writes beneath that normalized directory. `WebConfig`, however, always serves `<user.dir>/uploads` and does not consume the same property.

With the default relative setting these paths align. When `app.upload.dir` is overridden to another relative or absolute path, the upload can succeed while the returned public URL is mapped to a different directory and the asset becomes unavailable. This is a concrete configuration-consistency defect. It is not evidence of path traversal: the inspected service normalizes destinations, checks that they remain beneath the configured root, restricts extensions by detected MIME type, and validates deletion filenames.

The storage and resource handler should eventually share one canonical configured path and receive tests for default, relative override, absolute override, and deletion/serving parity. No fix is included in this read-only audit.

## 6. Existing test evidence and gaps

Inspected tests include:

- `TenantIsolationIntegrationTest`: verifies access tokens are bound to the selected store, session rows record the selected store, tokens for soft-deleted stores are rejected, and unauthenticated WebSocket handshakes are rejected.
- `CatalogWriteIntegrationTest`: verifies same-store catalog writes, rejection of an item referencing another store's category, and stock-ledger writes for item adjustment and checkout.

These tests are useful but do not establish full tenant isolation for every repository method, direct service entry point, async event worker, scheduled job, public upload classification, or Hibernate Session reuse. This document did not run tests; it records inspected source/test evidence at the stated baseline commit.

## 7. Findings and follow-up evidence required

| ID | Finding | Evidence level | Follow-up |
|---|---|---|---|
| RQ-01 | Legacy unscoped OrderRepository methods remain declared; only the scoped successful-order overload had an observed active caller | Source search; incomplete global reachability proof | Complete caller/build reference audit before any removal |
| RQ-02 | Recipe deletion query omits explicit store predicate, while current caller resolves parent item in active store | Source-inspected call path | Add explicit store-aware delete contract and cross-store association test only after confirming intended data semantics |
| TS-01 | Hibernate filter parameter is named tenantId but receives storeId | Direct source/mapping comparison | Rename/reconcile parameter consistently in a bounded change |
| TS-02 | Hibernate filter activation is Session-bound; universal repository coverage is not proven | Source comment and partial integration evidence | Verify OpenEntityManagerInView/transaction/session lifecycle and adversarial repository paths |
| TS-03 | Public `/uploads/**` bypasses tenant authentication and filtering | Direct security/filter configuration | Confirm public-vs-private asset classification; do not place private media on this route |
| BG-01 | Async listener clears StoreContext but event delivery is in-process and not durable/transaction-bound | Direct source inspection | Define failure/retry/outbox requirements and add worker-context tests |
| BG-02 | One transaction spans all stores in scheduled cleanup; caught failures may leave transaction rollback-only | Direct annotations/control flow; runtime behavior untested | Test failure on one store and define per-store transaction/continuation semantics |
| UP-01 | Upload writer honors app.upload.dir while static handler hardcodes user.dir/uploads | Direct source comparison | Use one shared path configuration and test serving/storage parity |

These IDs are local finding identifiers, not entries in the canonical GAP register. They do not create or close a GAP or OAD.

## 8. Phase 1 completion boundary

This document closes only the focused inspection described above. Phase 1 remains open. Remaining evidence includes complete repository-to-caller mapping, all entity associations and native SQL/JDBC access, full Hibernate filter/session lifecycle, all async/scheduled/background execution paths, transaction and lock boundaries, test coverage across tenant adversarial cases, configuration/resource inventories, and reconciliation of every finding with the authoritative gap and decision registers.

No implementation, deletion, cutover, or Phase 1 exit acceptance is authorized by this audit.
