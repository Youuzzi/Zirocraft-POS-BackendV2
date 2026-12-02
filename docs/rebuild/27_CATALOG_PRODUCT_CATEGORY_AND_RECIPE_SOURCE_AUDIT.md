# Catalog, Product, Category, and Recipe Source Audit

**Document ID:** ZP-REBUILD-029  
**Version:** 1.0  
**Date:** 2026-12-02  
**Status:** READ-ONLY LEGACY SOURCE AUDIT — no catalog, product, variant, modifier, unit, or recipe policy approved  
**Baseline commit:** `6b86d5e9c5ac199191c9e3f71bec95c877015726`  
**Related:** ZP-REBUILD-019, ZP-REBUILD-021, ZP-REBUILD-024; OAD-013, OAD-014, OAD-030

## 1. Purpose and evidence boundary

This audit traces legacy Category, Item, and Recipe entities, APIs, services, repositories, V9 DDL, and focused integration tests. It assesses whether the current model is sufficient as a target catalog foundation and records source-level lifecycle/consistency gaps. It does not approve a universal product model or any vertical-specific catalog policy.

Evidence is limited to the merged source tree at the baseline commit, inspected catalog/recipe source and tests, V9 DDL, and the canonical OAD register. Absence means no corresponding implementation artifact was found in the inspected tree.

## 2. Current catalog model

### 2.1 Category and item shape

- V9 contains `tbl_category` and `tbl_items`. Category has name, description, background color and image URL. Item has one required category, name, optional SKU/barcode, price, cost, stock, description and image URL.
- No product variant, option/modifier group, add-on, bundle/composite product, unit-of-measure master/conversion, price list, serial/lot/expiry attribute, service-duration attribute, or vertical-specific catalog extension was found in the inspected source tree/V9 schema.
- The current `ItemEntity` combines catalog attributes (name/SKU/barcode/price/cost/image/category) and operational inventory balance (`stock`). This is a legacy implementation observation, not approval to preserve that coupling in the new modular model.
- OAD-014 explicitly leaves universal versus vertical-specific product attributes open, including variants, modifiers, recipes, serials, expiry and service duration. OAD-013 separately governs inventory consumption timing. Do not use the current ItemEntity as the approved target model.

### 2.2 SKU and barcode

- Item creation normalizes an explicit SKU to uppercase or generates a random `ITM-` identifier. It stores the supplied barcode without normalization.
- V9 has no unique key or check constraint for `(store_id, sku)` or `(store_id, barcode)`; the inspected ItemRepository/service has no explicit duplicate check.
- Duplicate SKU/barcode behavior, case sensitivity, barcode symbologies, aliases, and whether one item may have multiple identifiers are not defined by the inspected implementation or an accepted OAD. Do not silently add uniqueness constraints without deciding the intended catalog identity rule.

## 3. API and lifecycle findings

### 3.1 Item update and validation

- `ItemRequest` requires a `categoryId`, but `ItemServiceImpl.update` does not resolve or assign that category. It updates name, price, description, SKU and barcode, and optionally stock/image; a requested category change is silently ignored.
- `ItemController` manually deserializes multipart JSON using a new `ObjectMapper` and does not invoke Jakarta Bean Validation with `@Valid`. The annotations on `ItemRequest` therefore do not establish request validation on these controller paths. The service also does not repeat equivalent validation before dereferencing fields such as stock.
- `CategoryRequest` has no validation annotations; CategoryController manually deserializes JSON and does not validate it. CategoryController exposes create, read and delete, but no category update endpoint was found.
- The item API request/response uses integer stock even though entity/V9 stock is DECIMAL(19,4). This overlaps GAP-024; the catalog API does not currently express fractional stock or unit conversion.
- Item update does not expose or update the stored `cost` field. The current response omits cost, which avoids exposing a sensitive internal value by default, but cost ownership/edit permissions are not defined in the catalog contract.

### 3.2 Category deletion and linked items

- Category deletion soft-deletes the category via the entity's `@SQLDelete` behavior and does not check for active items referencing it.
- The service deletes the category image file before the database soft-delete call. If active items remain, they can remain associated with a category no longer returned by the active category listing. No explicit reassign/archive/reject policy is enforced.
- The current test only deletes an empty category; it does not verify deletion behavior with active items, image references, or database/storage failure.

### 3.3 Image storage side effects

- Item/category creation uploads an image before the database row is committed. A later validation/database failure can leave an unreferenced uploaded file.
- Item image replacement deletes the old file before uploading the replacement. If upload fails, the database transaction may roll back while the external file deletion cannot be rolled back, leaving the persisted image URL pointing to a missing object.
- Category deletion also deletes the external file before the database mutation. Database and external object storage are not one atomic transaction in the inspected implementation.
- No durable asset-cleanup/retry/outbox or reconciliation contract was found in the inspected source tree.

## 4. Recipe/BOM model

- V9 `tbl_recipes` models one finished item to one ingredient item with required quantity and optional free-text unit. It has a positive-quantity check, unique store/item/ingredient pair, and composite store-scoped foreign keys.
- `RecipeServiceImpl.saveRecipeMap` loads the parent item within the active store, deletes all existing recipe rows for that item, and inserts the submitted mapping. Each ingredient is independently looked up within the active store; this protects against cross-store ingredient references.
- Successful replacement destroys the previous recipe mapping as a current-state operation; no revision, effective date, approval, author snapshot, or consumption-time recipe version is retained. Audit records only the number of submitted ingredients.
- The service/DDL do not explicitly reject using the finished item as its own ingredient or a multi-item circular BOM. The schema unique key prevents duplicate parent/ingredient pairs, but does not prevent cycles.
- OAD-030 remains OPEN: whether recipe revisions must be retained and each sale must record the recipe revision consumed is unresolved. OAD-013 separately leaves the F&B consumption trigger point open.
- Existing recipe tests cover successful save/read and rejection of a cross-store ingredient. They do not cover replacement history, self-reference/cycles, concurrent updates, audit failure, or historical consumption reproducibility.

## 5. Test evidence and missing verification

### Existing evidence observed

- Catalog write tests cover category/item creation, rejection of a cross-store category, stock adjustment ledger creation, order stock ledger creation, and deletion of an empty category.
- Catalog isolation tests cover store boundaries.
- Recipe response tests cover save/read and rejection of an ingredient from another store.

### Missing or unverified test families

1. Requested category reassignment during item update and category update API behavior.
2. Duplicate SKU/barcode within one store, case normalization, identifier aliases and cross-store duplicate behavior.
3. Validation of malformed/missing category/item fields at the actual multipart HTTP boundary.
4. Category deletion with active items and policy for reassign, archive, or rejection.
5. Asset upload/delete failure before/after DB commit, orphan cleanup, old-image preservation, and retry/reconciliation.
6. Fractional quantity/unit conversion and product-vs-inventory field boundary.
7. Recipe replacement history, effective dating, self-reference/cycle detection, concurrent updates and audit evidence.
8. Variant/modifier/add-on, bundle, serial/lot/expiry and service catalog behavior if required by the selected verticals.

## 6. Gap register additions

- **GAP-042 — Catalog/product model and vertical extensions:** current Category/Item model covers a simple single-category item with price/cost/stock and no explicit variant/modifier/unit/vertical extension. OAD-014 remains OPEN.
- **GAP-043 — Catalog lifecycle and request validation:** item update ignores requested categoryId; category update endpoint is absent; multipart controllers bypass Bean Validation annotations; category soft-delete has no active-item policy.
- **GAP-044 — SKU/barcode identity constraints:** no per-store uniqueness/normalization contract or repository duplicate check was found; duplicate identifier behavior is undefined.
- **GAP-045 — Catalog asset/database consistency:** image upload/delete side effects occur outside database transaction semantics and can leave orphaned or missing files after failures.
- **GAP-046 — Recipe revision and cycle integrity:** recipe updates delete and replace current rows with count-only audit; no revision/consumption snapshot exists, and self-reference/cyclic BOM prevention was not found. OAD-030 remains OPEN.

These findings complement GAP-019/GAP-020 (inventory opening balance and source-of-truth), GAP-024 (fractional quantity API), GAP-036/GAP-037 (discount and price snapshots), and GAP-017 (response property authorization). They do not replace those entries.

## 7. Decision and implementation guardrails

1. Keep OAD-014 open until the owner/domain team decides universal catalog fields versus vertical extensions and product identity/variant/modifier/unit semantics.
2. Keep OAD-030 open; do not invent recipe revision, effective-date, or order-consumption snapshot semantics.
3. Keep OAD-013 open for inventory consumption timing; recipe mapping does not itself authorize when stock is consumed.
4. Do not silently add SKU/barcode uniqueness or a universal product type hierarchy without defining identity and vertical rules.
5. Do not treat the current coupling of Item catalog and stock balance as an approved target architecture.
6. Do not implement category reassignment, category deletion policy, asset lifecycle, or cost visibility changes without aligning API/authorization and audit contracts.
7. No runtime, API, schema, catalog, inventory, recipe, asset-storage, or vertical policy changes are included in this audit.

## 8. Revision history

| Version | Date | Description | Status |
|---|---|---|---|
| 1.0 | 2026-12-02 | Initial read-only source audit of Category/Item catalog, product identity, API lifecycle, asset consistency and recipe/BOM revision | READ-ONLY SOURCE AUDIT |
