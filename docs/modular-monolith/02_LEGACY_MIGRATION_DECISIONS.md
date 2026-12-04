# Legacy-to-Modular-Monolith Migration Decisions

**Status:** Active migration ledger  
**Target namespace:** `com.zirocraft.pos`  
**Rule:** legacy source is evidence, not a dependency or a template to copy mechanically.

## First migration slice — catalog content sanitization

### Legacy source reviewed

- `src/main/java/com/zirocraft/billingsoftware/util/SanitizerUtil.java`
- Consumers verified: `ItemServiceImpl` and `CategoryServiceImpl` call `cleanTextOnly` for catalog names/descriptions.
- The legacy class is a Spring component and combines two sanitizer entry points. Its `policy` field is unused; the `sanitize` method and comments do not accurately describe the selected OWASP policy.
- The behavior actually used by the catalog write paths is `Sanitizers.BLOCKS.sanitize(...)`. This preserves allowed safe block formatting; it is not a plain-text extraction function.

### New implementation

- `core.catalog.application.port.CatalogContentSanitizer` owns the outbound contract.
- `infrastructure.security.OwaspCatalogContentSanitizer` implements that contract with the OWASP Java HTML Sanitizer `BLOCKS` policy.
- The adapter preserves null input to retain the legacy null-handling behavior.
- Unit tests cover null handling, allowed formatting, executable markup, event-handler attributes, and unsafe JavaScript links.
- The contract explicitly states that its output is sanitized HTML, not guaranteed plain text. Rendering still requires context-appropriate output encoding.

### Migration boundary

This is a reusable technical capability extracted from legacy behavior, not a relocation of the legacy Spring component. New catalog use cases may depend on the port; core/application code must not import the infrastructure adapter. Existing legacy consumers remain untouched until the new catalog use cases and their API contracts are implemented and verified.

## Reviewed but not migrated in this slice

| Legacy source | Decision | Reason / next gate |
|---|---|---|
| `entity/TenantEntity.java` | Do not copy | JPA mapping and legacy Long/internal + String/external identity are coupled to existing schema. OAD-001 still governs tenant/store cardinality and lifecycle. Keep the new opaque `TenantId` independent until identity mapping is approved. |
| `entity/StoreEntity.java` | Do not copy | Persistence mapping encodes a scalar tenant relationship and legacy lifecycle fields. OAD-001 and store lifecycle decisions must precede a new aggregate or adapter. |
| `service/impl/ItemServiceImpl.java` | Redesign, do not relocate | Mixes catalog use cases, media upload, store context, repositories, audit, stock initialization, and response mapping. Split catalog commands, media port, inventory opening-balance contract, and DTO mapping under their actual owners. |
| `engine/InventoryEngine.java` | Redesign, do not relocate | Mixes tenant/store lookup, recipe/BOM behavior, locking, actor lookup, stock mutation, and ledger persistence. It also accepts an untyped transaction string and integer quantity despite decimal stock persistence. Rebuild behind an Inventory domain policy and module-owned ports after stock source-of-truth and recipe/quantity decisions are approved. |
| `service/impl/OrderServiceImpl.java` | Redesign, do not relocate | Orchestrates order lifecycle, shift/cash revenue, payment state, inventory, numbering, idempotency, and receipt snapshots. These are separate ownership boundaries and have open lifecycle/concurrency decisions. |

## Migration acceptance checklist

A migration slice is accepted only when:

1. New source is under `com.zirocraft.pos` and has no imports or runtime dependency on `com.zirocraft.billingsoftware`.
2. Domain/application responsibilities are separated from framework and persistence adapters.
3. The class has a single cohesive responsibility and module ownership is documented.
4. Existing behavior is supported by source evidence; unsafe or ambiguous legacy behavior is not silently preserved.
5. Unit tests cover the migrated rule; integration and security tests are added when persistence, authorization, tenant scope, or API behavior is introduced.
6. Architecture rules and CI pass on the exact PR head.
7. The source inventory, gap register, and canonical docs are updated when the migration changes their claims.

No legacy class is deleted merely because a replacement utility or port exists. Removal requires a consumer migration audit and runtime cutover evidence.


## Second migration slice — category name invariant

### Legacy evidence reviewed
- `CategoryRequest.name` has no Bean Validation annotations.
- `CategoryEntity.name` is non-null in the JPA mapping; the V9 schema audit confirms the category table mapping, but does not establish an approved maximum length or whitespace-normalization rule.
- The category write service sanitizes the supplied name with the legacy `cleanTextOnly` behavior; that sanitizer was extracted in the first slice.

### New implementation
- `core.catalog.domain.CategoryName` enforces only the evidence-backed invariant: a name must be present and not blank.
- The value object does not trim, rewrite, or impose an arbitrary length limit. Unicode and caller-supplied nonblank values are preserved.
- HTML sanitization remains an application concern through `CatalogContentSanitizer`; the domain does not depend on OWASP or Spring.
- Unit tests cover null, empty/whitespace-only, Unicode, and preservation of the supplied value.

### Deliberately deferred
- Category tenant/store ownership, aggregate identity, persistence mapping, category update, category deletion with active item references, and asset lifecycle remain blocked by OADs or unresolved catalog lifecycle policy.
- No new API, database schema, repository, or legacy runtime behavior is introduced in this slice.


### Catalog item name primitive (same slice)

- Legacy `ItemRequest.name` is annotated `@NotBlank`; the new domain therefore enforces non-null and non-blank input for `CatalogItemName`.
- The primitive is not a universal product aggregate and does not decide variants, modifiers, SKU/barcode identity, unit-of-measure, pricing, cost visibility, or inventory ownership.
- No maximum length or trimming/canonicalization behavior is inferred. Supplied nonblank values, including Unicode, are preserved.
- Focused unit tests cover null, blank, Unicode, and preservation behavior.


## Third migration slice — image upload validation policy

### Legacy evidence reviewed

- `src/main/java/com/zirocraft/billingsoftware/service/impl/FileUploadServiceImpl.java` rejects empty files, limits uploads to 2 MiB, detects media type from file content with Apache Tika, and allows JPEG, PNG, WebP, and GIF.
- The client-supplied filename and extension are not used to select the stored extension; the detected media type controls the generated extension.
- The upload service also owns local filesystem storage, generated filenames, public URL construction, and deletion. Those responsibilities are not moved as part of this policy-only slice.

### New implementation

- `core.media.domain.ImageUploadPolicy` owns the framework-independent byte-size and detected-content-type validation rule.
- The policy preserves the legacy 2 MiB maximum and the four observed media types. It rejects zero/negative sizes, oversize content, missing types, and unsupported types.
- The policy accepts case-insensitive MIME spelling using locale-independent normalization.
- Unit tests cover every allowed type, the exact size boundary, empty/negative/oversize content, missing/unsupported types, and case-insensitive matching.

### Deliberately deferred

- No multipart controller, Tika detector, storage adapter, URL generation, deletion, persistence, or tenant/store media ownership is introduced.
- The legacy upload service remains the active consumer; no endpoint or runtime behavior changes.
- The legacy public `/uploads/**` exposure and deployment storage lifecycle remain separate security gaps. Extracting a policy does not close them.


## Fourth migration slice — image content detection port and adapter

### Legacy evidence reviewed

- The legacy `FileUploadServiceImpl` calls Apache Tika against the uploaded byte stream and uses the detected media type, rather than the multipart content-type claim or original filename, to select the accepted image format and stored extension.
- Apache Tika 3.2.2 is already a project dependency; this slice does not add or upgrade a dependency.
- The detector is a technical capability. It does not decide which media types POS accepts; that remains the responsibility of `ImageUploadPolicy`.

### New implementation

- `core.media.application.port.ImageContentTypeDetector` defines an application-owned outbound contract that accepts an `InputStream` and returns a detected media type.
- `infrastructure.media.ApacheTikaImageContentTypeDetector` implements the port using Apache Tika and is registered as a Spring component for later use-case wiring.
- Tests verify that detection uses byte content for a PNG payload and identifies an HTML payload as `text/html`; a null stream is rejected.
- The adapter does not depend on legacy packages, and the application port does not depend on Tika or Spring.

### Deliberately deferred

- The detector is not yet wired into a new media application service or a legacy consumer. The legacy upload service remains the active runtime path.
- No storage port/adapter, generated-name policy, URL mapping, deletion workflow, multipart endpoint, tenant/store ownership, or secured media delivery is introduced.
- `/uploads/**` authorization and deployment persistence/retention remain open security and operations gaps. A detector adapter does not close them.


## Media storage and delivery audit follow-up

- ZP-REBUILD-044 traces the active legacy upload consumers, public `/uploads/**` route, configured writer/static-reader path mismatch, non-atomic filesystem/database side effects, and unverified deployment durability.
- The audit is read-only. It does not authorize a storage adapter, public/private visibility assumption, tenant/store ownership model, URL contract, or deletion workflow.
- Keep the legacy service as the active runtime consumer until approved media contracts and compatibility tests support a staged cutover.
