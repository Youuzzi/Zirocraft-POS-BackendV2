# Backend Source File Inventory — Phase 1 (Initial Baseline)

**Document ID:** ZP-REBUILD-037  
**Version:** 1.2  
**Date:** 2026-12-10  
**Status:** PHASE 1 WORKING INVENTORY — PARTIAL / NOT EXIT-ACCEPTED  
**Backend baseline:** `main` at `5563c6fa6965b5ad15289b0c0cc052b53d942374`  
**Scope:** backend Java production source, Java tests, and runtime resources  
**Related:** ZP-ARCH-007 Phase 0–1; ZP-REBUILD-001/002/010/021/036; OAD register

## 1. Purpose and classification rules

This is the first Phase 1 file inventory snapshot. It records every Java production source path and test path present in the inspected Git tree, assigns a candidate domain owner and a safe initial disposition, and distinguishes focused source inspection from path-only classification.

It is deliberately **not** a complete migration plan or Phase 1 exit record. A directory name, class name, or absence of an obvious reference is not sufficient evidence to delete or move a file. Candidate dispositions are planning labels only:
- `KEEP`: retain as a valid new-runtime foundation or test guard.
- `REFACTOR`: preserve behavior while changing technical structure.
- `RELOCATE`: move only after dependency and ownership proof.
- `REDESIGN`: retain business knowledge but define new invariants/contracts/model.
- `REBUILD`: implement a new adapter or capability against the approved architecture.
- `DEPRECATE`: stop new use, retain until replacement/cutover gates pass.
- `REMOVE`: only after reference, behavior, data, and release evidence proves safe.
- `UNVERIFIED`: insufficient source or runtime evidence to assign a final disposition.

No file is authorized for deletion or relocation by this inventory.

## 2. Repository baseline and counts

The recursive Git tree contains 318 tracked files overall at the baseline above. The reconciled source-focused counts are:

| Surface | Count | Evidence |
|---|---:|---|
| Production Java files | 151 | Reconciled against recursive Git tree at baseline commit |
| New `com.zirocraft.pos` Java files | 28 | Reconciled path count; individual source review remains incomplete |
| Legacy `com.zirocraft.billingsoftware` Java files | 123 | Reconciled path count; individual source review remains incomplete |
| Java test files | 37 | Reconciled against recursive Git tree at baseline commit |
| New POS test files | 9 | Reconciled path count; test behavior review remains incomplete |
| Legacy runtime test files | 28 | Reconciled path count; test behavior review remains incomplete |
| Main resource files | 11 | Reconciled against recursive Git tree at baseline commit |

The new production namespace currently consists of one Spring Boot entry point, two opaque identifier value objects, and package-info markers. It does not yet contain implemented tenant/store persistence, identity, authorization, catalog, order, payment, shift/cash, inventory, audit, or vertical workflows.

## 3. Runtime and build ownership evidence

### 3.1 Two independent application entry points exist

- `com.zirocraft.billingsoftware.BillingsoftwareApplication` remains the legacy application class and the Maven Boot plugin's configured `mainClass`.
- `com.zirocraft.pos.bootstrap.PosApplication` is an isolated new entry point. Its component, entity, repository, and configuration-property scanning are restricted to `com.zirocraft.pos`.
- The new POS context test boots `PosApplication` with H2 and asserts that the legacy application bean is not scanned.
- The production artifact is not yet switched to the new entry point. The legacy entry point remains necessary for the current packaged runtime until a separately verified cutover.

### 3.2 Maven artifact metadata remains legacy-branded

The inspected POM identifies the artifact/name as `billingsoftware`, uses Spring Boot parent 3.5.9 and Java 21, and configures the Boot plugin main class as `com.zirocraft.billingsoftware.BillingsoftwareApplication`. Artifact identity and dependency cleanup are Phase 1/20 inventory items, not changes authorized by this audit.

### 3.3 Runtime profile split is material

- `application-pos.properties` uses `POS_DB_URL`, `POS_DB_USERNAME`, and `POS_DB_PASSWORD`; it sets Hibernate `validate`, disables Open Session in View, and restricts springdoc scanning to the new namespace.
- `application.properties` remains the legacy default configuration, uses `DB_URL` / `DB_USERNAME` / `DB_PASSWORD`, configures Hibernate `update`, enables Open Session in View, and scans legacy controller packages.
- Profile selection and packaged main-class selection must be audited together. The existence of a `pos` profile does not by itself make the new application the default runtime.

## 4. New POS namespace — file-level initial disposition

| File | Current responsibility | Candidate disposition | Evidence |
|---|---|---|---|
| `src/main/java/com/zirocraft/pos/bootstrap/PosApplication.java` | Isolated composition root | KEEP — isolated composition root candidate | SOURCE-INSPECTED |
| `src/main/java/com/zirocraft/pos/bootstrap/package-info.java` | Package marker / namespace boundary | KEEP — namespace/package marker; no runtime capability | PATH-ONLY |
| `src/main/java/com/zirocraft/pos/business/package-info.java` | Package marker / namespace boundary | KEEP — namespace/package marker; no runtime capability | PATH-ONLY |
| `src/main/java/com/zirocraft/pos/core/package-info.java` | Package marker / namespace boundary | KEEP — namespace/package marker; no runtime capability | PATH-ONLY |
| `src/main/java/com/zirocraft/pos/core/store/domain/StoreId.java` | Opaque store identifier | KEEP — opaque domain value object | SOURCE-INSPECTED |
| `src/main/java/com/zirocraft/pos/core/store/package-info.java` | Package marker / namespace boundary | KEEP — namespace/package marker; no runtime capability | PATH-ONLY |
| `src/main/java/com/zirocraft/pos/core/tenant/domain/TenantId.java` | Opaque tenant identifier | KEEP — opaque domain value object | SOURCE-INSPECTED |
| `src/main/java/com/zirocraft/pos/core/tenant/package-info.java` | Package marker / namespace boundary | KEEP — namespace/package marker; no runtime capability | PATH-ONLY |
| `src/main/java/com/zirocraft/pos/infrastructure/package-info.java` | Package marker / namespace boundary | KEEP — namespace/package marker; no runtime capability | PATH-ONLY |
| `src/main/java/com/zirocraft/pos/package-info.java` | Package marker / namespace boundary | KEEP — namespace/package marker; no runtime capability | PATH-ONLY |
| `src/main/java/com/zirocraft/pos/platform/package-info.java` | Package marker / namespace boundary | KEEP — namespace/package marker; no runtime capability | PATH-ONLY |

Focused review confirms the value objects reject null/blank identifiers and intentionally avoid persistence type assumptions. The ArchUnit boundary suite prohibits new POS code from depending on legacy classes and enforces several module direction rules. Some rules use empty-package allowances while the target package groups are not yet populated; this is not evidence that those future boundaries have already been exercised by production modules.

## 5. Legacy production Java inventory — candidate ownership and disposition

The following table covers all 122 legacy production Java files. Ownership is a candidate derived from source package and the existing domain audit; OAD-gated ownership is explicitly marked. "PATH-ONLY" means the file has not been individually inspected in this inventory and must not be treated as final classification.

| File | Runtime side | Candidate owner | Candidate disposition | Evidence |
|---|---|---|---|---|
| `src/main/java/com/zirocraft/billingsoftware/BillingsoftwareApplication.java` | Legacy | Cross-cutting / ownership not yet verified | DEPRECATE after verified runtime cutover | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/config/OpenAPIConfig.java` | Legacy | Cross-cutting / ownership not yet verified | REBUILD/REFACTOR — infrastructure and scope adapters | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/config/RateLimitConfig.java` | Legacy | Infrastructure / security adapter | REBUILD/REFACTOR — infrastructure and scope adapters | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/config/SecurityConfig.java` | Legacy | Infrastructure / security adapter | REBUILD/REFACTOR — infrastructure and scope adapters | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/config/StoreContext.java` | Legacy | Core Store / configuration (OAD-gated) | REBUILD/REFACTOR — infrastructure and scope adapters | SOURCE-INSPECTED (focused sample) |

| `src/main/java/com/zirocraft/billingsoftware/config/WebConfig.java` | Legacy | Cross-cutting / ownership not yet verified | REBUILD/REFACTOR — infrastructure and scope adapters | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/controller/AuditController.java` | Legacy | Core Audit | REBUILD — transport adapter against approved DTO/API | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/controller/AuthController.java` | Legacy | Core Identity / session | REBUILD — transport adapter against approved DTO/API | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/controller/CategoryController.java` | Legacy | Core Catalog / media adapter | REBUILD — transport adapter against approved DTO/API | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/controller/IngredientController.java` | Legacy | F&B vertical | REBUILD — transport adapter against approved DTO/API | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/controller/ItemController.java` | Legacy | Core Catalog / media adapter | REBUILD — transport adapter against approved DTO/API | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/controller/OrderController.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REBUILD — transport adapter against approved DTO/API | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/controller/RecipeController.java` | Legacy | F&B vertical | REBUILD — transport adapter against approved DTO/API | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/controller/SettingController.java` | Legacy | Core Store / configuration (OAD-gated) | REBUILD — transport adapter against approved DTO/API | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/controller/ShiftController.java` | Legacy | Core Shift / Cash (separate lifecycles) | REBUILD — transport adapter against approved DTO/API | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/controller/UserController.java` | Legacy | Core Identity / session | REBUILD — transport adapter against approved DTO/API | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/engine/InventoryEngine.java` | Legacy | Core Inventory | REDESIGN — domain policy with explicit invariants | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/engine/PricingEngine.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REDESIGN — domain policy with explicit invariants | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/AuditLogEntity.java` | Legacy | Core Audit | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/AuthSessionEntity.java` | Legacy | Core Identity / session | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/BaseTenantEntity.java` | Legacy | Core Tenant / membership (OAD-gated) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/CategoryEntity.java` | Legacy | Core Catalog / media adapter | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/ExpenseEntity.java` | Legacy | Core Shift / Cash (separate lifecycles) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/ItemEntity.java` | Legacy | Core Catalog / media adapter | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/MembershipEntity.java` | Legacy | Core Tenant / membership (OAD-gated) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/OrderEntity.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REDESIGN — new persistence model; do not copy mapping | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/entity/OrderItemEntity.java` | Legacy | Core Catalog / media adapter | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/PlatformAuditLogEntity.java` | Legacy | Platform operator / platform governance (separate authority; verify scope) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/PlatformMembershipEntity.java` | Legacy | Platform operator / platform governance (separate authority; verify scope) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/PlatformMembershipPermissionEntity.java` | Legacy | Platform operator / platform governance (separate authority; verify scope) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/PlatformMembershipPermissionId.java` | Legacy | Platform operator / platform governance (separate authority; verify scope) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/PlatformPermissionEntity.java` | Legacy | Platform operator / platform governance (separate authority; verify scope) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/RecipeEntity.java` | Legacy | F&B vertical | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/RefreshTokenEntity.java` | Legacy | Core Identity / session | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/SettingEntity.java` | Legacy | Core Store / configuration (OAD-gated) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/ShiftEntity.java` | Legacy | Core Shift / Cash (separate lifecycles) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/StockLedgerEntity.java` | Legacy | Core Inventory | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/StoreEntity.java` | Legacy | Core Store / configuration (OAD-gated) | REDESIGN — new persistence model; do not copy mapping | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/entity/TenantEntity.java` | Legacy | Core Tenant / membership (OAD-gated) | REDESIGN — new persistence model; do not copy mapping | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/entity/UserEntity.java` | Legacy | Core Identity / session | REDESIGN — new persistence model; do not copy mapping | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/AuditSeverity.java` | Legacy | Core Audit | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/BusinessSegment.java` | Legacy | Cross-cutting / ownership not yet verified | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/FulfillmentStatus.java` | Legacy | F&B vertical | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/KitchenStatus.java` | Legacy | F&B vertical | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/MembershipStatus.java` | Legacy | Core Tenant / membership (OAD-gated) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/OrderStatus.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/PaymentMethod.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/PaymentStatus.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/PlatformRole.java` | Legacy | Platform operator / platform governance (separate authority; verify scope) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/SessionRevokeReason.java` | Legacy | Core Identity / session | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/SessionScope.java` | Legacy | Core Identity / session | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/ShiftStatus.java` | Legacy | Core Shift / Cash (separate lifecycles) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/SizeTier.java` | Legacy | Cross-cutting / ownership not yet verified | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/StoreRole.java` | Legacy | Core Store / configuration (OAD-gated) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/TenantStatus.java` | Legacy | Core Tenant / membership (OAD-gated) | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/TransactionType.java` | Legacy | Cross-cutting / ownership not yet verified | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/entity/enums/UserStatus.java` | Legacy | Core Identity / session | REDESIGN — new persistence model; do not copy mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/event/OrderEvent.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REDESIGN — explicit domain event/outbox contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/event/OrderEventListener.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REDESIGN — explicit domain event/outbox contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/exception/BusinessException.java` | Legacy | Infrastructure / transport error mapping | REBUILD — stable error mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/exception/GlobalExceptionHandler.java` | Legacy | Infrastructure / transport error mapping | REBUILD — stable error mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/exception/InvalidStoreAccessException.java` | Legacy | Core Store / configuration (OAD-gated) | REBUILD — stable error mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/exception/MissingStoreContextException.java` | Legacy | Core Store / configuration (OAD-gated) | REBUILD — stable error mapping | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/filter/JwtRequestFilter.java` | Legacy | Core Identity / session | REBUILD/REFACTOR — infrastructure and scope adapters | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/filter/RateLimitFilter.java` | Legacy | Infrastructure / security adapter | REBUILD/REFACTOR — infrastructure and scope adapters | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/filter/TenantFilter.java` | Legacy | Core Tenant / membership (OAD-gated) | REBUILD/REFACTOR — infrastructure and scope adapters | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/ApiErrorResponse.java` | Legacy | Infrastructure / transport error mapping | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/ApiResponse.java` | Legacy | Cross-cutting / ownership not yet verified | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/AuthRequest.java` | Legacy | Core Identity / session | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/AuthResponse.java` | Legacy | Core Identity / session | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/CategoryRequest.java` | Legacy | Core Catalog / media adapter | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/CategoryResponse.java` | Legacy | Core Catalog / media adapter | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/DashboardSummaryDTO.java` | Legacy | Reporting/read model (owner to verify) | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/ItemRequest.java` | Legacy | Core Catalog / media adapter | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/ItemResponse.java` | Legacy | Core Catalog / media adapter | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/LoginStoresResponse.java` | Legacy | Core Store / configuration (OAD-gated) | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/OrderRequest.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/PaginatedResponse.java` | Legacy | Cross-cutting / ownership not yet verified | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/RecipeLineResponse.java` | Legacy | F&B vertical | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/RecipeMapRequest.java` | Legacy | F&B vertical | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/SelectStoreRequest.java` | Legacy | Core Store / configuration (OAD-gated) | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/TopProductDTO.java` | Legacy | Reporting/read model (owner to verify) | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/UserRequest.java` | Legacy | Core Identity / session | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/io/UserResponse.java` | Legacy | Core Identity / session | REBUILD — transport DTO / error contract | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/AuditLogRepository.java` | Legacy | Core Audit | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/AuthSessionRepository.java` | Legacy | Core Identity / session | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/CategoryRepository.java` | Legacy | Core Catalog / media adapter | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/ExpenseRepository.java` | Legacy | Core Shift / Cash (separate lifecycles) | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/ItemRepository.java` | Legacy | Core Catalog / media adapter | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/MembershipRepository.java` | Legacy | Core Tenant / membership (OAD-gated) | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/OrderRepository.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/PlatformAuditLogRepository.java` | Legacy | Platform operator / platform governance (separate authority; verify scope) | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/PlatformMembershipPermissionRepository.java` | Legacy | Platform operator / platform governance (separate authority; verify scope) | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/PlatformMembershipRepository.java` | Legacy | Platform operator / platform governance (separate authority; verify scope) | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/PlatformPermissionRepository.java` | Legacy | Platform operator / platform governance (separate authority; verify scope) | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/RecipeRepository.java` | Legacy | F&B vertical | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/RefreshTokenRepository.java` | Legacy | Core Identity / session | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/SettingRepository.java` | Legacy | Core Store / configuration (OAD-gated) | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/ShiftRepository.java` | Legacy | Core Shift / Cash (separate lifecycles) | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/StockLedgerRepository.java` | Legacy | Core Inventory | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/StoreRepository.java` | Legacy | Core Store / configuration (OAD-gated) | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/repository/UserRepository.java` | Legacy | Core Identity / session | REBUILD — persistence adapter behind module-owned port | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/CategoryService.java` | Legacy | Core Catalog / media adapter | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/FileUploadService.java` | Legacy | Core Catalog / media adapter | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/ItemService.java` | Legacy | Core Catalog / media adapter | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/UserService.java` | Legacy | Core Identity / session | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/AppUserDetailService.java` | Legacy | Core Identity / session | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/AuditServiceImpl.java` | Legacy | Core Audit | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/AuthServiceImpl.java` | Legacy | Core Identity / session | REDESIGN — split application use case/domain policy | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/AuthSessionService.java` | Legacy | Core Identity / session | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/CategoryServiceImpl.java` | Legacy | Core Catalog / media adapter | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/FileUploadServiceImpl.java` | Legacy | Core Catalog / media adapter | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/ItemServiceImpl.java` | Legacy | Core Catalog / media adapter | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/OrderServiceImpl.java` | Legacy | Core Order / Pricing / Payment (separate lifecycles) | REDESIGN — split application use case/domain policy | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/RecipeServiceImpl.java` | Legacy | F&B vertical | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/SettingServiceImpl.java` | Legacy | Core Store / configuration (OAD-gated) | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/ShiftServiceImpl.java` | Legacy | Core Shift / Cash (separate lifecycles) | REDESIGN — split application use case/domain policy | SOURCE-INSPECTED (focused sample) |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/UserServiceImpl.java` | Legacy | Core Identity / session | REDESIGN — split application use case/domain policy | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/util/JwtUtil.java` | Legacy | Core Identity / session | REFACTOR — classify pure utility vs infrastructure/job | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/util/SanitizerUtil.java` | Legacy | Cross-cutting / ownership not yet verified | REFACTOR — classify pure utility vs infrastructure/job | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/util/ShiftCleanupTask.java` | Legacy | Core Shift / Cash (separate lifecycles) | REFACTOR — classify pure utility vs infrastructure/job | PATH-ONLY / UNVERIFIED |

### 5.1 Package-level migration guidance

| Legacy package | Count | Candidate target | Initial direction |
|---|---:|---|---|
| `BillingsoftwareApplication.java` | 1 | Domain-specific owner review | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `config` | 6 | Infrastructure/bootstrap/security adapters | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `controller` | 10 | Module-owned api/transport adapters | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `engine` | 2 | Domain policies and calculation services | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `entity` | 39 | Module domain/persistence redesign | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `event` | 2 | Domain event/outbox contracts | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `exception` | 4 | Stable transport/domain error mapping | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `filter` | 3 | Infrastructure/bootstrap/security adapters | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `io` | 18 | Module API DTOs | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `repository` | 18 | Infrastructure persistence adapters | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `service` | 16 | Module application use cases | No bulk relocation; trace callers, persistence, side effects, and tests first |
| `util` | 3 | Pure utility or infrastructure job after classification | No bulk relocation; trace callers, persistence, side effects, and tests first |

Legacy PlatformMembership/PlatformPermission artifacts require a separate boundary review: Central Platform operator governance is not interchangeable with POS tenant-facing platform capabilities. Do not map both to one generic platform module.

## 6. Test inventory

| Test file | Current scope | Candidate treatment | Evidence |
|---|---|---|---|
| `src/test/java/com/zirocraft/billingsoftware/AuthSessionIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/BusinessErrorOwnerIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/BusinessExceptionIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/CatalogIsolationIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/CatalogWriteIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/EndpointSweepIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/ItemIsolationIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/OrderResponseIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/OrderVoidNonCashIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/OrderWriteIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/PendingOrderFlowIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/RecipeResponseIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/RoleAccessIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/SchemaContractValidationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/SessionExpiryIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/ShiftIsolationIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/ShiftResponseIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/TenantIsolationIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/UserEntitySerializationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/UtilEndpointIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/exception/GlobalExceptionHandlerTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/infrastructure/TestcontainersSmokeTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/service/impl/FileUploadServiceImplTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/billingsoftware/support/AbstractDatabaseIntegrationTest.java` | Legacy runtime | Retain as behavioral evidence; port/rewrite after new contract exists | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/pos/architecture/NewCodeBoundaryTest.java` | New POS foundation | Keep and expand as new-runtime guard/test | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/pos/bootstrap/PosApplicationContextTest.java` | New POS foundation | Keep and expand as new-runtime guard/test | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/pos/core/store/domain/StoreIdTest.java` | New POS foundation | Keep and expand as new-runtime guard/test | PATH-ONLY / test intent not individually reviewed in this inventory |
| `src/test/java/com/zirocraft/pos/core/tenant/domain/TenantIdTest.java` | New POS foundation | Keep and expand as new-runtime guard/test | PATH-ONLY / test intent not individually reviewed in this inventory |

### 6.1 Reconciled path delta since the initial inventory

The following 28 Java paths were present at baseline commit `5563c6fa` but absent from the previous path table. They are recorded as a path delta only; candidate ownership labels do not imply completed source review or authorize migration/deletion.

| File | Runtime side | Candidate owner | Candidate disposition | Evidence |
|---|---|---|---|---|
| `src/main/java/com/zirocraft/billingsoftware/config/UploadDirectoryResolver.java` | Legacy | Media filesystem path configuration | UNVERIFIED — review callers and runtime configuration | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/billingsoftware/service/impl/UploadFileTransactionLifecycle.java` | Legacy | Catalog/media file lifecycle | UNVERIFIED — review transaction callbacks and callers | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/catalog/application/package-info.java` | New POS | Core Catalog application package boundary | KEEP as package boundary; verify responsibility | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/catalog/application/port/CatalogContentSanitizer.java` | New POS | Core Catalog application port | KEEP as candidate port; verify contract and adapters | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/catalog/application/port/package-info.java` | New POS | Core Catalog application port boundary | KEEP as package boundary; verify responsibility | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/catalog/domain/CatalogItemName.java` | New POS | Core Catalog domain value object | KEEP as candidate domain primitive; verify invariants | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/catalog/domain/CategoryName.java` | New POS | Core Catalog domain value object | KEEP as candidate domain primitive; verify invariants | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/catalog/domain/package-info.java` | New POS | Core Catalog domain boundary | KEEP as package boundary; verify responsibility | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/catalog/package-info.java` | New POS | Core Catalog module boundary | KEEP as package boundary; verify responsibility | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/media/application/package-info.java` | New POS | Core Media application boundary | KEEP as package boundary; verify responsibility | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/media/application/port/ImageContentTypeDetector.java` | New POS | Core Media application port | KEEP as candidate port; verify contract and adapters | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/media/application/port/package-info.java` | New POS | Core Media application port boundary | KEEP as package boundary; verify responsibility | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/media/domain/ImageUploadPolicy.java` | New POS | Core Media domain policy primitive | KEEP as candidate domain policy; verify invariants | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/media/domain/package-info.java` | New POS | Core Media domain boundary | KEEP as package boundary; verify responsibility | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/core/media/package-info.java` | New POS | Core Media module boundary | KEEP as package boundary; verify responsibility | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/infrastructure/media/ApacheTikaImageContentTypeDetector.java` | New POS | Media infrastructure adapter | KEEP as candidate adapter; verify wiring and dependency direction | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/infrastructure/media/package-info.java` | New POS | Media infrastructure boundary | KEEP as package boundary; verify responsibility | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/infrastructure/security/OwaspCatalogContentSanitizer.java` | New POS | Catalog infrastructure/security adapter | KEEP as candidate adapter; verify wiring and dependency direction | PATH-ONLY / UNVERIFIED |
| `src/main/java/com/zirocraft/pos/infrastructure/security/package-info.java` | New POS | Security infrastructure boundary | KEEP as package boundary; verify responsibility | PATH-ONLY / UNVERIFIED |
| `src/test/java/com/zirocraft/billingsoftware/config/UploadDirectoryResolverTest.java` | Legacy test | Media filesystem path behavior | Retain as behavioral evidence; inspect assertions before migration decision | PATH-ONLY / UNVERIFIED |
| `src/test/java/com/zirocraft/billingsoftware/service/impl/LegacyMediaServiceTransactionFailureTest.java` | Legacy test | Media transaction failure behavior | Retain as behavioral evidence; inspect assertions before migration decision | PATH-ONLY / UNVERIFIED |
| `src/test/java/com/zirocraft/billingsoftware/service/impl/LegacyMediaSpringTransactionHttpIntegrationTest.java` | Legacy test | Media transaction/HTTP integration behavior | Retain as behavioral evidence; inspect assertions before migration decision | PATH-ONLY / UNVERIFIED |
| `src/test/java/com/zirocraft/billingsoftware/service/impl/UploadFileTransactionLifecycleTest.java` | Legacy test | Media transaction lifecycle behavior | Retain as behavioral evidence; inspect assertions before migration decision | PATH-ONLY / UNVERIFIED |
| `src/test/java/com/zirocraft/pos/core/catalog/domain/CatalogItemNameTest.java` | New POS test | Catalog domain invariant behavior | Keep and review assertions as new-runtime guard | PATH-ONLY / UNVERIFIED |
| `src/test/java/com/zirocraft/pos/core/catalog/domain/CategoryNameTest.java` | New POS test | Catalog domain invariant behavior | Keep and review assertions as new-runtime guard | PATH-ONLY / UNVERIFIED |
| `src/test/java/com/zirocraft/pos/core/media/domain/ImageUploadPolicyTest.java` | New POS test | Media domain policy behavior | Keep and review assertions as new-runtime guard | PATH-ONLY / UNVERIFIED |
| `src/test/java/com/zirocraft/pos/infrastructure/media/ApacheTikaImageContentTypeDetectorTest.java` | New POS test | Media adapter behavior | Keep and review assertions as new-runtime guard | PATH-ONLY / UNVERIFIED |
| `src/test/java/com/zirocraft/pos/infrastructure/security/OwaspCatalogContentSanitizerTest.java` | New POS test | Catalog sanitizer adapter behavior | Keep and review assertions as new-runtime guard | PATH-ONLY / UNVERIFIED |

The test paths are inventoried but this document does not claim every test was executed or that their current assertions are adequate for the new runtime. Legacy tests are behavioral evidence candidates; each must be mapped to a new module contract and either retained, rewritten, or retired with a reason.

## 7. Runtime resources and non-Java artifacts

| Resource | Initial classification |
|---|---|
| `src/main/resources/application-pos.properties` | Runtime configuration/resource — review per runtime profile |
| `src/main/resources/application.properties` | Runtime configuration/resource — review per runtime profile |
| `src/main/resources/banner.txt` | Runtime configuration/resource — review per runtime profile |
| `src/main/resources/static/uploads/534b8342-b38a-4c6e-8e87-96546a6e69a2_download_2.jpg` | Binary uploaded media — provenance/retention unverified |
| `src/main/resources/static/uploads/6dae430a-e5c7-4ba3-b40b-16b6279c994c_Nha_cua_Mi_coffee_photoshoot.jpg` | Binary uploaded media — provenance/retention unverified |
| `src/main/resources/static/uploads/7cad2cf7-f39b-49cb-a206-ba08010f4cfc_Nha_cua_Mi_coffee_photoshoot.jpg` | Binary uploaded media — provenance/retention unverified |
| `src/main/resources/static/uploads/7fdf418e-20aa-439d-bc58-bbd5e01b820a_c22404fd59870e99c4f3a9411a35759d.jpg` | Binary uploaded media — provenance/retention unverified |
| `src/main/resources/static/uploads/b7668476-2192-4d9e-a628-1f59a7e41c4b_c22404fd59870e99c4f3a9411a35759d.jpg` | Binary uploaded media — provenance/retention unverified |
| `src/main/resources/static/uploads/d4efe4ed-1ba3-4073-96cd-ed78a959e002_Nha_cua_Mi_coffee_photoshoot.jpg` | Binary uploaded media — provenance/retention unverified |
| `src/main/resources/static/uploads/d58d843f-8753-4d75-8db0-409f88b255ef_Nha_cua_Mi_coffee_photoshoot.jpg` | Binary uploaded media — provenance/retention unverified |
| `src/main/resources/static/uploads/eee4a3f4-b0f9-4889-ab8a-570c03720e55_Nha_cua_Mi_coffee_photoshoot.jpg` | Binary uploaded media — provenance/retention unverified |

The repository includes multiple binary files under `src/main/resources/static/uploads/`. Their ownership, provenance, intended fixture/demo status, and retention requirement are not established by this path inventory. Do not delete or move them until asset usage, licensing/provenance, runtime exposure, and data-retention requirements are checked.

## 8. Focused source review completed in this pass

The following were inspected beyond path discovery:
- New `PosApplication`, `TenantId`, and `StoreId`.
- New POS architecture boundary test and context smoke test; TenantId/StoreId unit tests.
- Legacy runtime entry point, SecurityConfig, and StoreContext. The unused `TenantConfig` duplicate was removed after repository-wide source search found no callers.
- Legacy Auth, Order, Item, Category, Shift, and User controllers.
- Legacy Order, User, Tenant, and Store entities.
- Legacy AuthServiceImpl, OrderServiceImpl, and ShiftServiceImpl.
- Maven POM, `application-pos.properties`, legacy `application.properties`, `.gitignore`, and the new module-boundary blueprint.

Focused source evidence shows that legacy services and controllers directly import legacy entities/repositories and are not ready for mechanical relocation. In particular, OrderServiceImpl imports broad legacy entity, repository, DTO, pricing, and inventory engine packages. This reinforces the redesign/rebuild disposition rather than a package rename.

## 9. Phase 1 work still outstanding

This inventory does not close Phase 1. Remaining work:
1. Inspect all path-only production classes and assign source-backed responsibility, owner, callers, side effects, and data dependencies.
2. Build class-to-class dependency edges (including reflection, Spring bean wiring, events, scheduled tasks, and resource/configuration references).
3. Map each legacy repository/entity to exact V9 tables, constraints, and data lifecycle; reconcile with the V9 SQL and actual mappings.
4. Map controllers/DTOs to frontend consumers and approved future API contracts, including authentication and store context.
5. Inventory transaction boundaries, locks, idempotency, async/event delivery, and scheduled/background execution.
6. Classify every test by behavior protected, owning module, database dependency, and migration/retirement decision.
7. Inspect non-Java resources, generated/static uploads, scripts, Docker/build workflows, and external integration configuration.
8. Record final disposition only when the file's implementation and references are inspected; retain `UNVERIFIED` where runtime evidence is missing.
9. Resolve blocking OADs before any implementation that depends on tenant/store cardinality, identity, authorization, or other owner-controlled policies.

## 10. Safety and status

- Initial inventory was read-only. Follow-up cleanup removes only the unreferenced `TenantConfig` class; no active runtime behavior, frontend, schema, test, or resource file is changed.
- Follow-up cleanup deletes `TenantConfig` only after repository-wide source search confirms no production or test references; all other legacy dispositions remain unchanged.
- No OAD is closed and no role, permission, persistence, or workflow policy is approved.
- Phase 0 and Phase 1 remain open; this is a partial evidence artifact, not a phase checkpoint.
- Version 1.2 reconciles the recursive tree counts and adds 28 previously unlisted Java paths; it does not complete the method-level source review or Phase 1 acceptance.
- The new POS application is still not the configured Maven production entry point.


## 11. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-03 | Initial Phase 1 path inventory | Prior revision |
| 1.1 | 2026-12-03 | Focused source review and initial follow-up inventory notes | Prior revision |
| 1.2 | 2026-12-10 | Reconciled tracked-file and Java counts against main `5563c6fa`; added 28 previously unlisted Java paths while retaining partial/unverified status | Current revision |
