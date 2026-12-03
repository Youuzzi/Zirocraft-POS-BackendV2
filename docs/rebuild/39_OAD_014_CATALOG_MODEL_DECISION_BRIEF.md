# OAD-014 Decision Brief — Shared Catalog and Vertical Product Extensions

**Document ID:** ZP-REBUILD-039  
**Version:** 1.0  
**Status:** PROPOSED DECISION BRIEF — OWNER REVIEW REQUIRED; NO IMPLEMENTATION APPROVAL  
**Decision:** OAD-014 — Catalog and Product Model  
**Related:** OAD-001 Tenant/Store Relationship, OAD-002 Business Type Scope, OAD-004 Role Assignment Scope, OAD-013 Inventory Consumption Timing, OAD-015 Pricing and Tax Jurisdiction, OAD-030 Recipe Revision History

## 1. Decision required

Decide which concepts belong in a shared POS Core Catalog and which must be owned by vertical-specific modules.

The legacy V9 schema is evidence of the current implementation, not proof of the target model. It has a single `tbl_items` table combining name, category, SKU/barcode, price, cost, stock, description and image; recipe rows refer back to those items. It has no dedicated variant, modifier, bundle, unit-conversion, serial/lot/expiry, or service-duration model.

**Recommendation for owner review:** Option C — a small, vertical-neutral Catalog identity and presentation core, with typed vertical-owned extensions and explicit contracts to Pricing, Inventory, and Order. Do not use a universal entity with dozens of nullable columns or an untyped JSON attribute bag.

This recommendation does not close OAD-014 or authorize schema, API, migration, or runtime changes.

## 2. Design principles

1. Shared Core owns only concepts with the same meaning and invariants across Retail, F&B, and Service.
2. A shared name or identifier does not make two workflows the same domain concept.
3. Vertical modules own their operational behavior and attributes.
4. Pricing owns prices and commercial calculation policy; Catalog may expose a reference to a price offer, but must not own price calculation (OAD-015).
5. Inventory owns stock balances, reservations, units used for stock movements, lots and serial tracking where approved; Catalog must not embed stock as a universal field.
6. Order owns accepted commercial snapshots; it must not depend on mutable Catalog presentation data to reconstruct historical orders.
7. Cross-module interaction uses application contracts, not direct repository/entity access.
8. Persistence and uniqueness rules must respect the approved Tenant/Store model (OAD-001) and assignment authorization (OAD-004).

## 3. Alternatives

### Option A — One universal Product aggregate

A single Product entity contains all possible fields: variants, modifiers, recipes, serials, expiry, service duration, stock, price, and other attributes.

**Advantages:** one apparent model and simple generic CRUD.

**Risks:** unrelated attributes become nullable or conditional; vertical workflows leak into Core; invariants become unclear; changes for one vertical can break another; Catalog becomes a god module.

**Assessment:** reject. This repeats the structural coupling found in the legacy Item model.

### Option B — Fully separate catalogs per vertical

Retail Product, F&B Menu Item, and Service Offering are entirely independent with no shared catalog identity or contracts.

**Advantages:** strong local ownership and freedom to model each vertical.

**Risks:** duplicates genuinely shared concerns such as display identity, descriptions, media references, category/classification references, and lifecycle visibility; cross-vertical reporting and shared product selection become unnecessarily inconsistent.

**Assessment:** viable if future evidence shows no stable shared concept, but too fragmented as the initial direction.

### Option C — Shared identity core with typed vertical extensions

Core Catalog owns a minimal identity and presentation record. Each vertical owns its own extension and lifecycle. Modules interact through explicit contracts.

**Advantages:** preserves a small shared vocabulary without forcing vertical-specific behavior into Core; supports separate evolution and clear ownership.

**Costs:** requires deliberate module contracts and a clear distinction between catalog identity, sellable offering, price, and inventory item.

**Assessment:** recommended.

### Option D — Universal core with JSON/custom attributes

A generic Product entity stores vertical fields in a JSON map or configurable key-value attributes.

**Advantages:** flexible schema and fewer migrations for new attributes.

**Risks:** weak type safety, unclear validation and ownership, hard-to-enforce constraints/indexes, opaque API contracts, and unbounded configuration drift.

**Assessment:** reject as the default. A bounded, versioned extension payload may be justified for a specific integration, but must not replace typed domain models.

## 4. Recommended ownership boundaries

| Concern | Proposed owner | Core Catalog responsibility |
|---|---|---|
| Stable catalog identity | Core Catalog | Own stable ID and lifecycle identity |
| Display name and description | Core Catalog | Own shared presentation fields with validation |
| Media association | Core Catalog contract / media adapter | Store references; no filesystem or object-store behavior in domain |
| Classification/category | Core Catalog initially, subject to owner scope | Provide typed classification reference; avoid assuming one universal taxonomy hierarchy |
| SKU, barcode and external identifiers | Catalog identifier capability after policy decision | Represent identifier types; uniqueness/cardinality/normalization remain explicit decisions |
| Retail variants/options | Retail | Own option/variant structure and retail-specific sellable units |
| F&B modifiers/add-ons | F&B | Own modifier groups, choices, constraints and kitchen implications |
| Recipes/BOM | F&B owns recipe intent; Inventory owns stock movement | Catalog must not store recipe rows as generic product attributes |
| Service duration, staff/resource requirements | Service | Own service offering and scheduling/fulfillment attributes |
| Price, tax, discount, rounding | Core Pricing | Catalog exposes references only; no price calculation in Catalog |
| Stock, reservation, lot, serial, expiry | Core Inventory | Catalog may reference inventory-tracked identity; does not own balances or movement |
| Order-time name/price/option snapshots | Order | Preserve accepted historical facts independently from mutable Catalog |

The owner should explicitly confirm whether Category is a shared Core classification or whether each vertical owns its taxonomy. The recommendation is to keep a minimal shared classification reference only if the same lifecycle and query semantics apply across verticals.

## 5. Candidate shared Catalog model

A possible minimal shared concept is:

- **CatalogItem identity:** stable ID, owning tenant/store scope as approved, lifecycle state, created/updated metadata.
- **Presentation:** required display name, optional description, media references, optional display ordering.
- **Classification reference:** optional typed category/classification ID, with ownership and reassignment rules defined.
- **External identifiers:** zero or more typed identifiers only after SKU/barcode cardinality and normalization are approved.
- **Vertical extension reference:** an explicit relationship to a Retail Product, F&B Menu Item, or Service Offering model where required.

This is a conceptual model only. It does not approve fields, aggregate boundaries, table names, cardinality, or APIs.

A CatalogItem must not automatically mean “stocked item”, “sellable offer”, “menu recipe”, “service appointment”, or “price”. Those are separate concepts with different owners.

## 6. Attribute disposition for owner review

| Attribute / behavior | Proposed classification | Rationale / open detail |
|---|---|---|
| Stable identity | Shared Core | Needed to reference an item consistently |
| Display name | Shared Core | Common presentation concept; max length and normalization policy still need definition |
| Description | Shared Core candidate | Same meaning if only descriptive; sanitization and rendering context remain separate |
| Media references | Shared contract | Storage lifecycle, upload staging, ownership and cleanup are separate concerns |
| Category | Shared candidate / owner confirmation | Taxonomy may differ by vertical; avoid assuming one global tree |
| SKU | Shared identifier capability candidate | Not necessarily universal; uniqueness scope and lifecycle are open |
| Barcode | Shared identifier capability candidate | Symbology, multiple codes, normalization and uniqueness are open |
| Retail variants | Retail | Size/color/packaging and variant-level sellability are retail concerns |
| F&B modifiers/add-ons | F&B | Choice groups, required/optional selections, pricing and kitchen routing are F&B concerns |
| Bundles/composite offers | Vertical-owned initially | Composition and fulfillment differ by vertical |
| Recipe/BOM | F&B + Inventory contract | Recipe revision and consumption trigger remain open under OAD-013/OAD-030 |
| Unit of measure | Shared measurement vocabulary candidate; Inventory owns movement semantics | Conversion, precision, fractional quantity and stock posting require explicit policy |
| Serial/lot/expiry | Inventory | Tracking and disposition are stock lifecycle concerns, not generic presentation |
| Service duration | Service | A scheduling/fulfillment attribute, not universal product identity |
| Price/cost/tax/discount | Pricing / Inventory valuation as separately approved | Not Catalog fields; OAD-015 and inventory decisions govern |
| Stock quantity | Inventory | Must not be duplicated in a Catalog aggregate |

## 7. Required invariants if Option C is accepted

1. A Catalog identity is stable and is not reused after archival/deletion.
2. A vertical extension has one explicit owner and cannot be written through another vertical's repository.
3. A vertical-specific attribute is not added to Core merely because more than one current screen displays it.
4. Pricing and Inventory facts are retrieved through explicit contracts; Catalog does not mutate their persistence.
5. Order snapshots preserve the accepted name, options, price and other required facts according to the Order contract.
6. Cross-store references are rejected unless an explicit sharing/assortment policy is approved.
7. Identifier uniqueness is enforced only after the owner approves its scope and normalization rules.
8. Unknown or invalid extension types fail closed; no arbitrary JSON fields silently become business truth.

## 8. Dependencies and decisions not made here

- **OAD-001:** Tenant/Store ownership and cross-store scope are required before Catalog persistence.
- **OAD-002:** Tenant/Store vertical selection affects which extension is active.
- **OAD-004:** Authorization scope is required before Catalog commands and queries are exposed.
- **OAD-013:** Inventory consumption timing and stock movement semantics remain separate.
- **OAD-015:** Pricing owns price/tax/discount calculations; detailed policy remains open.
- **OAD-018:** API compatibility and contract policy remains open.
- **OAD-027:** Audit atomicity and event contract remains partially resolved.
- **OAD-030:** Recipe revision and consumption snapshot remain open.

This brief does not decide identifier uniqueness, category deletion/reassignment, multi-store catalog sharing, media provider, import/export, product lifecycle states, variants, modifier pricing, bundle behavior, or exact unit-conversion rules.

## 9. Implementation sequence after owner decision

1. Close OAD-001 and OAD-004 dependencies that govern scope and authorization.
2. Record the accepted OAD-014 model and update the architecture decision log.
3. Define Catalog identity, lifecycle, category/classification and identifier contracts without persistence coupling.
4. Add typed vertical extension contracts only for an approved initial vertical.
5. Define Pricing and Inventory ports without allowing Catalog to own their facts.
6. Design schema and migrations with tenant/store constraints and MySQL integration tests.
7. Add API DTOs and contract tests only after OAD-018 decisions.
8. Migrate legacy consumers incrementally; retain the legacy runtime until cutover evidence is complete.

## 10. Owner decision record

- **Current status:** OPEN.
- **Recommendation:** Option C — shared identity/presentation core with typed vertical-owned extensions.
- **Owner decision:** Pending.
- **Implementation approval:** Not granted.
- **Schema/API/runtime changes:** Not authorized by this brief.

OAD-014 should be closed only after the owner confirms the selected alternative, category/taxonomy ownership, identifier strategy, and the boundary between Catalog, Pricing, Inventory, and vertical modules.
