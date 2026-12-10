# POS Media Storage and Delivery Boundary Audit

**Document ID:** ZP-REBUILD-044  
**Version:** 1.9  
**Date:** 2026-12-10  
**Status:** READ-ONLY LEGACY SOURCE AND FRONTEND CONTRACT AUDIT — no storage, visibility, retention, or delivery policy approved  
**Baseline commit:** `7e73dc50cfce8e25cbdd3adb28fbe4fcc8bfbccc`  
**Related:** GAP-072, OAD-001, OAD-004, OAD-018, OAD-019, OAD-027

## 1. Purpose and evidence boundary

This audit traces the existing POS image upload, replacement, deletion, persistence-reference, and HTTP delivery paths to define the safe migration boundary for `core.media`.

It is a source inspection, not a penetration test, production storage inspection, backup/retention review, or approval of public/private asset policy. The source baseline includes the merged media policy, content-detection, storage-path, and transaction-safety slices through PR #102. Spring/MySQL/HTTP integration coverage for category lifecycle, item create rollback, item-image replacement, and HTTP delivery is recorded. This revision adds a read-only cross-repository contract trace against `Youuzzi/Zirocraft-POS-FrontendV2` main; it does not change either repository.

## 2. Executive findings

1. The new `com.zirocraft.pos.core.media` area currently contains an image upload policy, an application-owned content-detection port, and an Apache Tika adapter. It has no upload use case, storage port/adapter, asset metadata persistence, ownership model, or delivery controller.
2. The active upload path remains legacy. `ItemServiceImpl` and `CategoryServiceImpl` call legacy `FileUploadService`; its implementation detects content, writes to local disk, creates UUID filenames, returns public `/uploads/{filename}` URLs, and deletes files.
3. Both legacy security and tenant filters explicitly exempt `/uploads/**`; `WebConfig` serves the path as static resources. The route is therefore public and has no tenant/store authorization at delivery time. This may be acceptable for deliberately public catalog imagery, but it is not a safe delivery mechanism for private media.
4. The original storage/serving configuration mismatch (UP-01) is addressed in the follow-up change: both `FileUploadServiceImpl` and `WebConfig` use `UploadDirectoryResolver`, which resolves relative values against `user.dir` and preserves normalized absolute values. Focused tests cover both resolution modes. This verifies path-resolution parity, not an end-to-end HTTP GET or production filesystem deployment.
5. File operations remain external side effects, but legacy service ordering now registers transaction callbacks: item/category create schedules the new upload for deletion on rollback; item replacement schedules old-file deletion only after commit and new-file cleanup on rollback; category deletion schedules file deletion only after commit. Item creation validates its category before uploading, and category creation is now transactional. These callbacks reduce orphan/dangling-reference risk during ordinary transaction outcomes, but are not durable across process crashes. A failed after-commit deletion can still leave an orphan; no durable cleanup/reconciliation workflow was found. The upload writer now also attempts to remove a destination if the stream copy fails after creating a partial file. Callback cleanup checks false results and catches/logs runtime failures so they do not mask the completed database outcome; deletion of an already-absent file is treated as idempotent success. These are best-effort safeguards, not durable retry or reconciliation.
6. The repository contains tracked image files under `src/main/resources/static/uploads/`. Their provenance, business ownership, intended visibility, deployment packaging need, and retention are not established by source inspection.

## 3. Consumer and write-path trace

### 3.1 Consumers

Repository source inspection confirms legacy production consumers:
- `ItemServiceImpl.add` and `ItemServiceImpl.update` own item image upload/replacement through `FileUploadService`.
- `CategoryServiceImpl.add` and `CategoryServiceImpl.delete` own category image upload/deletion through `FileUploadService`.
- Item/category response DTOs expose stored URL strings (`ItemResponse.imageUrl` and `CategoryResponse.imgUrl`).

No new-runtime media consumer under `com.zirocraft.pos` was found in the inspected tree.

### 3.1.1 Frontend contract trace — POS Frontend V2

The private repository `Youuzzi/Zirocraft-POS-FrontendV2` was located and inspected on its `main` branch. This is a source-level comparison, not a deployed-build or browser-runtime test.

- `src/services/entities/CategoryService.ts` defines optional `imgUrl` on request/response types, but `createCategory` and `updateCategory` send ordinary JSON through the shared Axios client.
- The active `CategoriesPage.tsx` calls `CategoryService`. Its create/edit form has no file input, does not populate `imgUrl` while editing, and renders a color block rather than the returned category image.
- Backend `CategoryController.addCategory` requires multipart parts named `category` (JSON string) and `file` (required image). The inspected controller has GET, POST, and DELETE mappings but no `PUT /admin/categories/{categoryId}` mapping, while the frontend service calls that PUT route. Therefore category create/update request contracts are not compatible in the inspected source baseline.
- `src/services/entities/ProductService.ts` defines `imageUrl` only on its response type; product create/update send JSON and do not expose a file parameter. Backend `ItemController` requires multipart `item` plus required `file` for create, and multipart `item` plus optional `file` for update.
- `ProductsPage.tsx` currently uses local mock products and simulated save/delete behavior; it does not call `ProductService`. `ProductContext.tsx` also initializes dummy product/category data. The ProductService mismatch is therefore a declared service-contract discrepancy, not proof that the current Products page invokes those endpoints.
- The shared frontend `apiClient.ts` sets `Content-Type: application/json` globally. No explicit multipart upload helper or direct `/uploads/` URL construction was found in the inspected category/product services and pages.

These observations identify frontend/backend integration gaps, not a decision about whether category/item images should remain required, optional, or be removed. Do not silently change the API or frontend behavior as part of storage extraction. Resolve the request/response and image requirement contract under OAD-018, then add cross-repository contract tests before cutover.

### 3.2 Legacy service behavior

`FileUploadServiceImpl`:
- Rejects null/empty files and content larger than 2 MiB.
- Uses Apache Tika to detect bytes; does not select the extension from the client filename or claimed MIME.
- Allows detected JPEG, PNG, WebP, and GIF; generated extension follows detected type.
- Uses a UUID filename and writes to a normalized local filesystem directory.
- Returns a root-relative public URL beginning `/uploads/`.
- Deletes only a single filename under the configured upload root and rejects path separators, traversal, and symbolic-link targets.

The extracted `ImageUploadPolicy` and `ImageContentTypeDetector` do not yet participate in this legacy runtime path. The old service still owns its own Tika instance and validation flow.

### 3.3 Item soft-delete and media retention

The legacy `DELETE /admin/items/{itemId}` route calls `ItemServiceImpl.deleteItem`. That service marks the item row with a non-zero `deleted_at`, saves the row, and records an audit entry. It does not clear `imgUrl`, call `FileUploadService.deleteFile`, or register a media cleanup callback. The soft-deleted row therefore retains its image URL and the corresponding local file is not removed by this operation.

This is an observed legacy behavior, not an approved retention policy. The image may be needed for restore, audit, or historical references; conversely, indefinite retention may be undesirable. Do not add automatic file deletion to item soft-delete until restore/retention, reference-sharing, and audit requirements are decided. The current integration tests deliberately do not assert deletion or retention semantics for this path.

### 3.4 Transaction and consistency behavior

- Item create validates the referenced category before uploading. The new upload is registered for best-effort deletion if the surrounding database transaction rolls back.
- Item update uploads the replacement first, registers the new upload for rollback cleanup, persists the replacement URL, and schedules deletion of the previous image only after database commit.
- Category create is transactional and registers the uploaded image for rollback cleanup.
- Category delete soft-deletes the database row first and schedules image deletion only after commit.
- The upload writer attempts to remove a partial destination if stream copying fails. Deletion of an already-absent managed file is idempotent success. Cleanup callback failures are logged and do not mask the database outcome.
- These callbacks and immediate cleanup attempts are best-effort only. They are not durable across process crashes; failed deletion can leave orphan files, and there is no transactional outbox, durable deletion queue, compensation, orphan sweeper, or storage/database reconciliation process.

These safeguards reduce ordinary transaction failure damage but do not make filesystem effects atomic with the database. This audit does not claim that a particular production orphan or missing file exists.
## 4. Delivery and access-control trace

- `SecurityConfig` includes `/uploads/**` in `permitAll()`.
- `TenantFilter.shouldNotFilter` skips `/uploads/**`.
- `WebConfig` maps `/uploads/**` to a filesystem resource location.
- The returned URL contains no tenant/store scope, asset classification, expiry, signature, or authorization token.
- No media metadata record or per-object ownership check is present in the inspected serving path.

A UUID filename is not an authorization policy. Do not store private documents, identity data, payment evidence, or other tenant-confidential media on this public route. Existing catalog image content was not classified as sensitive by this audit; intended visibility still requires an explicit product decision.

## 5. Storage configuration and deployment evidence

### 5.1 Writer/reader path parity (UP-01 addressed)

Both the upload writer and static resource handler now call `UploadDirectoryResolver.resolve(app.upload.dir)`. Relative values resolve against `user.dir`; absolute values are normalized and preserved. `UploadDirectoryResolverTest` covers both modes.

This removes the source-level configuration divergence. It does not prove an end-to-end HTTP GET for an uploaded file, production mount durability, or multi-instance visibility; those remain separate verification requirements.

### 5.2 Durability and packaging

- Local filesystem storage is the only implementation observed in the legacy service.
- No object-storage provider, persistent-volume declaration, deployment mount, backup policy, restore test, replication, or cross-instance shared-storage guarantee was verified in this source pass.
- The source tree contains UUID-named images beneath `src/main/resources/static/uploads/`; packaged-resource behavior and the runtime upload directory are separate paths. These tracked assets must not be deleted or migrated without provenance and consumer verification.
- Container replacement, ephemeral filesystems, multi-replica deployment, and disaster recovery behavior remain unverified.

## 6. Migration boundary and required decisions

Do not migrate the legacy service wholesale or introduce a storage adapter that silently assumes every asset is public, tenant-owned, store-owned, local-disk-backed, or permanent.

Before production storage and delivery behavior is selected, define:
1. Asset classes and visibility: public catalog media versus private tenant/store media, including whether any current or future media is confidential.
2. Ownership and authorization: tenant/store cardinality and user assignment semantics (OAD-001/OAD-004), including which actors may upload, replace, read, and delete each asset class.
3. API and URL compatibility: whether existing root-relative URLs remain supported, and how new upload/download/delete contracts evolve without breaking deployed clients (OAD-018).
4. Lifecycle and consistency: staging/finalization, reference ownership, replacement semantics, deletion timing, orphan cleanup, retry/reconciliation, retention, and backup/restore requirements. Durable asynchronous cleanup should be assessed against the event-delivery baseline (OAD-019); audit-worthy media mutations must fit the eventual audit contract (OAD-027).
5. Deployment storage guarantee: local persistent volume versus object storage, path configuration, multi-instance access, limits, observability, and recovery objectives.

A framework-neutral storage port may be designed once its required semantics are explicit, but its contract must not bake in an unapproved public URL or ownership model. A filesystem adapter alone does not solve access control, durability, or database/file consistency.

## 7. Recommended bounded implementation sequence

1. Preserve the current legacy consumer as the runtime source of truth; keep writer/reader directory resolution unified through `UploadDirectoryResolver` and add end-to-end delivery tests before cutover.
2. Decide public/private media classification and tenant/store ownership before implementing new delivery or authorization.
3. Define an application-owned storage contract around opaque object identity and explicit metadata/visibility; keep filesystem/object-store details in infrastructure.
4. Define staged upload and reference-commit semantics, then reliable deletion/cleanup and reconciliation behavior.
5. Implement authenticated/private delivery separately from intentionally public catalog-media delivery.
6. Migrate one catalog consumer at a time behind compatibility tests; verify URL/reference behavior before removing legacy code.
7. Verify deployment persistence, backup/restore, multi-instance behavior, and security controls before declaring media migration complete.

## 8. Verification still required

- Spring integration coverage runs the legacy `CategoryService` and `ItemService` through their real Spring transaction proxies against MySQL 8.4 Testcontainers and a real temporary filesystem directory. It verifies category-create rollback removes the uploaded file, category-delete cleanup waits for commit, item-create rollback removes the new upload after a database constraint failure, item-replacement rollback removes only the replacement while preserving the old image and database URL, item-replacement cleanup waits for an outer transaction commit, and the configured upload is retrievable through the running HTTP server at `/api/v1.0/uploads/**`. These tests cover category create/delete and item replacement only; they do not establish private-media authorization, production-volume durability, or multi-instance behavior.
- Unit tests cover transaction callback behavior (rollback cleanup, commit retention, after-commit deletion, and non-propagation of cleanup failures), partial stream-copy cleanup, and idempotent deletion of absent files. Focused legacy service tests also exercise item/category create rollback, item replacement rollback preserving the old image, item replacement commit deleting the previous image only after commit, category deletion commit/rollback ordering, and category validation before upload. Durable compensation/reconciliation remains required.
- Authorization tests proving public and private asset classes cannot cross access boundaries.
- Tests for object-key traversal, symlinks, MIME/content mismatch, oversized streams, and storage failures at each stage.
- Deployment evidence for persistent storage, multi-replica access, backup/restore, retention, and orphan cleanup.
- Consumer compatibility tests for item/category create, read, replace, and delete paths.

## 9. Conclusion

The existing image upload policy and content detector are useful extracted capabilities, not a completed media module. Integration tests provide bounded evidence for legacy category lifecycle, item create rollback, item-image replacement, and the current HTTP delivery route. Item soft-delete retains its image reference and file; this remains an unresolved retention/restore policy. The cross-repository source trace also establishes category request-shape and update-route incompatibilities, plus an item ProductService multipart mismatch that is not currently exercised by ProductsPage because that page uses mock data. These are API/frontend integration gaps, not permission to silently alter image requirements. Resolve OAD-018 and the media ownership/visibility/lifecycle decisions before a coordinated contract migration. The current public local-filesystem implementation remains legacy and must not be described as private, durable, or tenant-isolated.
