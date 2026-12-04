# POS Media Policy and Storage Boundary Decision Brief

**Document ID:** ZP-REBUILD-045  
**Version:** 1.1  
**Date:** 2026-12-05  
**Status:** DECISION BRIEF — recommendation only; no owner decision or implementation approval  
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

ZP-REBUILD-044 records the current source evidence:

- Active item/category upload consumers remain in the legacy runtime.
- `/uploads/**` is public and excluded from tenant filtering.
- The upload writer honors `app.upload.dir`, while static serving independently uses `<user.dir>/uploads`.
- File writes/deletes are not atomic with database transactions; failure can orphan a new file or leave a persisted URL pointing to a deleted file.
- Only local filesystem storage was found in the inspected source. Persistent-volume, object-store, multi-instance, backup, restore, and recovery guarantees are unverified.
- New `core.media` currently has policy and content-detection primitives, not an upload use case, storage adapter, asset metadata, ownership, or delivery implementation.

These findings are source-level evidence, not proof of a production incident or production deployment configuration.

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

### 5.1 Candidate media events for OAD-019 review (not approved)

The following is a bounded event inventory proposal for the media lifecycle only. It does not authorize schema, outbox, worker, storage, or runtime implementation. Final inclusion depends on the approved media ownership, lifecycle, audit, and deployment contracts.

| Candidate event | Producer transaction boundary | Candidate consumer | Delivery / idempotency direction | Ordering and failure handling to decide |
|---|---|---|---|---|
| `MediaAssetPromotionRequested` | Persist asset metadata, business reference, audit fact, and outbox record in one local transaction after staged content exists | Media lifecycle worker promotes the staged object and marks the asset available | At-least-once; idempotency key should include asset identity and immutable asset version; promotion must be safe to repeat | Preserve per-asset version ordering where replacement can race; retry with bounded backoff, surface poison/final failure, reconcile stale staged assets |
| `MediaAssetDeletionRequested` | Commit logical detach/deletion state and outbox record together | Media lifecycle worker deletes the opaque provider object and records completion | At-least-once; deletion by immutable provider key/version must be idempotent, including already-missing objects | Do not delete a still-referenced asset; define retention/legal hold, retry ownership, terminal failure visibility, and reconciliation |
| `MediaAssetAvailable` (optional) | Emit only after durable promotion and availability state commit | Only consumers that demonstrably need asynchronous notification, cache invalidation, or downstream indexing | Prefer no event unless a concrete consumer requires it; if included, at-least-once and deduplicated by asset/version | Define consumer inventory, ordering relevance, and whether synchronous reads make notification unnecessary |

**Non-event reconciliation:** A bounded scheduled scan may detect stale staging objects, failed promotions, and deletion-pending assets. It must verify durable metadata and references before acting, use a bounded age/retention policy, and be observable and repeatable. Reconciliation is not a substitute for an outbox record when a committed state change requires reliable asynchronous work.

**Explicitly out of scope:** HTTP reads of already-public legacy files do not need an outbox event. Sensitive/private read audit requirements belong to OAD-027 and the approved access policy. Do not add a broker solely for these media operations.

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
