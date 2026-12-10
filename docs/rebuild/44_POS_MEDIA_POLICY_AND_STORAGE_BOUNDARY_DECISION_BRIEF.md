# POS Media Policy and Storage Boundary Decision Brief

**Document ID:** ZP-REBUILD-045  
**Version:** 1.2  
**Date:** 2026-12-10  
**Status:** DECISION BRIEF — recommendation only; no owner decision or implementation approval  
**Verified source baseline:** `0f60b309c88192a41425b7787ace991eeae90375`  
**Related:** ZP-REBUILD-044, GAP-072, OAD-001, OAD-004, OAD-018, OAD-019, OAD-027

## 1. Decision requested

Approve the product-level media policy that must constrain the future `core.media` application contract:

1. Which media classes exist and which are public or private?
2. Who owns each asset (tenant, store, or explicitly platform-scoped), and how is that ownership authorized?
3. What compatibility promise applies to existing `/uploads/{filename}` URLs?
4. What consistency, deletion, retention, backup, and recovery guarantees apply?
5. Which media mutations require durable audit evidence and asynchronous cleanup?

This brief is not permission to implement a storage provider, change routes, migrate files, or alter existing consumers.

## 2. Verified baseline

ZP-REBUILD-044 v1.8 and the merged media implementation/test changes through PR #102 establish the following current source evidence:

- Active item/category upload consumers remain in the legacy runtime. The extracted `core.media` policy and content-detection primitives are not yet an upload use case, storage adapter, asset metadata model, ownership model, or delivery implementation.
- The writer and static resource handler now share `UploadDirectoryResolver`. Both honor the configured `app.upload.dir`; relative paths resolve against `user.dir` and absolute paths are normalized. Focused tests cover both resolution modes. This fixes the source-level writer/reader path divergence, but does not prove production-volume durability or multi-instance access.
- The legacy `/uploads/**` route remains public: `SecurityConfig` permits it, `TenantFilter` skips it, and `WebConfig` serves the local filesystem resource. It has no tenant/store authorization or asset visibility metadata. It remains unsuitable for PRIVATE or INTERNAL media.
- Legacy file lifecycle now has best-effort transaction-aware safeguards: item/category create schedules newly uploaded files for rollback cleanup; item replacement keeps the old file until commit and removes the replacement on rollback; category deletion schedules file cleanup after commit. Partial writes are cleaned up where possible, missing-file deletion is idempotent, and callback failures are logged/contained. These callbacks are not durable across process crashes and do not provide retry or reconciliation.
- Spring/MySQL 8.4 integration tests exercise category-create rollback, category-delete after-commit cleanup, item-create rollback after a database constraint failure, item-image replacement rollback and after-commit cleanup, and HTTP retrieval through the configured public route. These tests establish bounded legacy behavior only; they do not establish private-media authorization, production storage durability, or multi-instance behavior.
- Legacy item soft-delete retains the stored `imgUrl` and does not delete the corresponding local file. This is observed behavior, not an approved retention/restore policy. Do not change it until retention, restore, reference-sharing, and audit requirements are decided.
- Local filesystem storage remains the only implementation observed in the legacy service. Persistent-volume, object-store, backup/restore, replication, multi-instance visibility, and disaster-recovery guarantees remain unverified. Tracked files under `src/main/resources/static/uploads/` must not be moved or deleted without provenance and consumer verification.

These findings are source and test evidence, not proof of a production incident or production deployment configuration.

### 2.1 Tracked asset and persistence-reference inventory

A recursive Git tree inspection of the verified `main` baseline found **8 tracked image paths** under `src/main/resources/static/uploads/`. They represent only **3 distinct Git blob contents**; multiple UUID-prefixed paths are byte-identical duplicates:

| Tracked path | Git blob SHA | Size |
|---|---|---:|
| `534b8342-b38a-4c6e-8e87-96546a6e69a2_download_2.jpg` | `2c1218162ae8e97b9ee4fa499d9d8b76c506b040` | 125,837 B |
| `6dae430a-e5c7-4ba3-b40b-16b6279c994c_Nha_cua_Mi_coffee_photoshoot.jpg` | `6a5d4620c3c053392d4cb1f0d2d0710650fa089f` | 83,048 B |
| `7cad2cf7-f39b-49cb-a206-ba08010f4cfc_Nha_cua_Mi_coffee_photoshoot.jpg` | `6a5d4620c3c053392d4cb1f0d2d0710650fa089f` | 83,048 B |
| `7fdf418e-20aa-439d-bc58-bbd5e01b820a_c22404fd59870e99c4f3a9411a35759d.jpg` | `602027104e7dabbc3ac61c9e1c1526bd4e5461a4` | 107,849 B |
| `b7668476-2192-4d9e-a628-1f59a7e41c4b_c22404fd59870e99c4f3a9411a35759d.jpg` | `602027104e7dabbc3ac61c9e1c1526bd4e5461a4` | 107,849 B |
| `d4efe4ed-1ba3-4073-96cd-ed78a959e002_Nha_cua_Mi_coffee_photoshoot.jpg` | `6a5d4620c3c053392d4cb1f0d2d0710650fa089f` | 83,048 B |
| `d58d843f-8753-4d75-8db0-409f88b255ef_Nha_cua_Mi_coffee_photoshoot.jpg` | `6a5d4620c3c053392d4cb1f0d2d0710650fa089f` | 83,048 B |
| `eee4a3f4-b0f9-4889-ab8a-570c03720e55_Nha_cua_Mi_coffee_photoshoot.jpg` | `6a5d4620c3c053392d4cb1f0d2d0710650fa089f` | 83,048 B |

The repeated blobs establish duplicate repository content, not duplicate database references or safe deletion candidates. No asset has been classified by business owner, tenant/store, intended visibility, licence/provenance, or current usage.

The legacy persistence contract stores URL strings directly:
- `tbl_items.img_url` and `tbl_category.img_url` are nullable `varchar(255)` in the frozen schema.
- `ItemEntity.imgUrl` and `CategoryEntity.imgUrl` map those columns. No media asset ID, media metadata relation, ownership reference, visibility classification, or storage-provider key was found in these entity mappings.
- Item API response maps the stored value to `imageUrl`; category response maps it to `imgUrl`. These are raw URL-string compatibility surfaces.
- Repository inspection does not expose live production database values or all deployed frontend/client consumers. Therefore the number of persisted references, external hard-coded URLs, production-only files, and orphan status cannot be established from this source pass.

Operational boundary:
- Tracked classpath assets and runtime upload files configured through `app.upload.dir` are distinct storage populations. A successful lookup in one does not prove presence in the other.
- The public static handler exposes the configured upload directory at `/uploads/**`; tracked classpath files under `static/uploads/` may also be packaged as application resources. Their effective deployment precedence/packaging must be verified against the actual built artifact and runtime profile before migration.
- Do not deduplicate, rename, remove, rewrite database URLs, or move these files based only on matching Git blob hashes. First establish DB references, frontend/client consumers, provenance/licensing, deployed filesystem contents, and a rollback-capable mapping plan.

## 3. Policy alternatives

### Option A — Public-only media

Every accepted asset is intentionally public and served without tenant authorization.

**Advantages:** simplest delivery and easiest compatibility with current catalog image URLs.

**Risks:** unsafe for future invoices, identity documents, payment evidence, private attachments, or any tenant-confidential content. UUID filenames do not provide access control. It also constrains future products to public media or forces a second media subsystem.

**Assessment:** reject as the universal Core policy. It may remain a narrowly scoped compatibility behavior for explicitly public catalog assets.

### Option B — Private-by-default media

Every asset requires an authenticated, ownership-checked delivery path. Public access is an explicit exception.

**Advantages:** safer default; makes tenant/store authorization a first-class contract.

**Risks:** may break existing public image consumers, caching/CDN behavior, crawlers, and clients that persist root-relative URLs. It requires a deliberate public delivery mechanism rather than treating every request as a private download.

**Assessment:** safer than Option A, but incomplete unless public catalog media and stable public URLs are explicitly supported.

### Option C — Explicit hybrid asset classes (recommended)

Every asset is assigned an immutable visibility class at creation. At minimum distinguish:
- **PUBLIC:** intentionally published content such as catalog/category imagery; readable without user authentication after publication.
- **PRIVATE:** tenant/store-confidential content; requires authenticated authorization on every read or a narrowly scoped, expiring delivery capability.
- **INTERNAL:** platform-operated assets that are not customer-readable by default; access is limited to explicitly authorized platform workflows.

Ownership is recorded independently from visibility. A public asset can still belong to a tenant/store; public visibility does not grant write/delete rights. Private and internal assets must never be served by the current public `/uploads/**` route.

**Advantages:** supports current public catalog use cases without making all future media public; separates authorization from storage provider; supports multi-tenant products and future object storage.

**Costs:** requires asset metadata, authorization, URL/delivery contracts, lifecycle rules, and explicit migration of existing references.

**Recommendation:** choose Option C as the target policy, subject to owner confirmation of asset classes, ownership scope, and compatibility behavior.

## 4. Recommended logical contract (not an approved API or schema)

The future media capability should model these concepts without exposing provider-specific paths:

- **Asset identity:** opaque stable identifier, independent of filename and storage key.
- **Classification:** explicit PUBLIC / PRIVATE / INTERNAL visibility, fixed at creation unless a separately authorized publication transition is defined.
- **Ownership:** explicit owner scope and owner identifier, resolved under OAD-001 and OAD-004; never infer ownership from a filename or URL.
- **Content facts:** detected media type, byte length, checksum, and safe display metadata; client filename and claimed MIME are untrusted input.
- **Lifecycle:** pending/staged, available, deletion-pending, deleted, and failed/reconciliation states as needed by the final design. Do not expose an asset as available before content is durably stored and its metadata/reference is committed.
- **Storage abstraction:** opaque provider key and operations for stage/write, finalize or promote, read, and delete. Do not return a filesystem path as a domain contract.
- **Delivery:** public stable URL for published PUBLIC assets; authenticated or short-lived capability delivery for PRIVATE assets; INTERNAL delivery restricted to platform workflows.
- **Audit:** upload, publication/visibility change, replacement, ownership transfer (if allowed), read of sensitive assets where required, and deletion must emit defined audit facts.

This is a conceptual boundary only. Exact states, methods, identifiers, API routes, schema, and URL format remain subject to the decisions below.

## 5. Consistency and failure-handling direction

The current direct filesystem side effects inside database transactions are not a reliable lifecycle contract. Evaluate a staged workflow:

1. Validate request size and detected content type before accepting storage.
2. Write to a non-public staging location/key.
3. In the owning module's transaction, persist asset metadata and the business reference, with the required audit fact.
4. After commit, promote/publish the staged object using an idempotent operation; expose it only when the asset is available.
5. On failed promotion, retain a retryable state and reconcile; do not silently report an available asset.
6. For replacement, keep the previous asset readable until the replacement is available and the reference switch commits.
7. For deletion, commit the logical detach/deletion request first, then perform idempotent physical cleanup; retain enough metadata to retry and audit.
8. Run bounded orphan/staging reconciliation with observability and retention controls.

Where committed state must reliably trigger asynchronous work, follow the accepted OAD-019 outbox baseline: persist the outbox record in the same local transaction, assume at-least-once delivery, and make handlers idempotent. Do not introduce a broker solely for media cleanup. The final design must define what happens when staging succeeds but the database transaction fails, when promotion repeatedly fails, and when physical deletion is unavailable.

## 6. Compatibility and migration

Do not silently change the meaning of existing `/uploads/{filename}` URLs.

Recommended compatibility direction:
- Preserve existing URLs during a measured migration window for already-public catalog assets only.
- Do not allow new PRIVATE or INTERNAL assets to use the legacy public route.
- Introduce a versioned or otherwise compatibility-governed API/delivery contract under OAD-018.
- Inventory persisted URL consumers and tracked `src/main/resources/static/uploads/` assets before moving or deleting anything.
- Provide an explicit mapping/redirect or controlled copy strategy if old public URLs must continue to work; define cache headers and URL lifetime.
- Do not bulk-rewrite database URL strings until ownership, provenance, consumer compatibility, and rollback strategy are verified.

The legacy route should be treated as a compatibility surface, not the permanent storage abstraction.

## 7. Decisions still required

| Decision | Proposed direction | Owner decision needed |
|---|---|---|
| Asset visibility | Explicit hybrid PUBLIC / PRIVATE / INTERNAL | Confirm classes and whether additional classes are needed |
| Default visibility | No implicit public default; caller must choose an allowed class | Confirm fail-closed default |
| Ownership | Explicit tenant/store/platform owner, separate from visibility | Resolve OAD-001 and OAD-004 |
| Public catalog images | PUBLIC only after an explicit publish action or equivalent owner rule | Confirm whether existing catalog imagery is intended to be public |
| Private delivery | Authenticated ownership check or short-lived scoped capability | Confirm client and caching requirements |
| Legacy URL compatibility | Temporary support for existing public assets only | Set compatibility window and deprecation criteria under OAD-018 |
| Storage provider | Provider-neutral port; deployment choice based on durability and operations | Select persistent filesystem/object storage after deployment requirements are known |
| Lifecycle consistency | Staging, commit-aware publication, retryable cleanup and reconciliation | Approve exact state machine and failure ownership |
| Audit | Business audit for material asset changes; security logs for denied/sensitive access | Finalize under OAD-027 |
| Retention/recovery | Explicit retention, backup, restore, and deletion guarantees per class | Set recovery objectives and legal/privacy constraints |

## 8. Dependencies and implementation gates

- **OAD-001 / OAD-004:** must define tenant/store ownership and actor authorization before tenant/store-owned asset metadata or access checks are implemented.
- **OAD-018:** must define URL/API compatibility and client coexistence before changing public URLs or introducing breaking delivery behavior.
- **OAD-019:** accepted outbox principles apply where committed media state requires reliable asynchronous promotion or deletion; event inventory and retry ownership remain to be designed.
- **OAD-027:** the audit contract must define atomicity and content for material media mutations and sensitive access.
- **Deployment evidence:** persistent storage, multi-instance access, backup/restore, observability, and recovery requirements must be verified before selecting a production adapter.

Safe work may continue on isolated, provider-neutral validation primitives and tests. Do not add asset persistence, public/private delivery, URL rewriting, storage-provider integration, or legacy consumer cutover until the relevant decisions are accepted.

## 9. Recommendation

Adopt Option C as the decision-ready target: explicit visibility classes, ownership independent from visibility, no implicit public default, a temporary compatibility boundary for existing public catalog URLs, and a staged/reconcilable lifecycle. Keep the recommendation OPEN until the product owner confirms the policy and resolves its OAD dependencies. No schema, API, storage, deployment, or runtime implementation is authorized by this brief.
