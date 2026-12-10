# Rebuild Discovery Workspace

This folder contains the transitional audit, discovery, and verification-design records for the isolated ZiroPOS Modular Monolith rebuild. The canonical navigation home for the engineering foundation is [docs/modular-monolith/README.md](../modular-monolith/README.md).

- The new source namespace is `com.zirocraft.pos`.
- The legacy `com.zirocraft.billingsoftware` namespace remains available as reference and as the current runtime until the cutover gate is met.
- New implementation must not take a permanent dependency on legacy classes or persistence models.
- Product boundaries, approved decisions, and the Document Registry remain authoritative.
- Legacy deletion is authorized but gated on replacement readiness, dependency removal, and verification. Database migration, endpoint cutover, and runtime switching remain separately gated.

For the complete engineering foundation and authoritative document navigation, start with `../modular-monolith/README.md`.

Discovery records:
1. `../architecture/15_STRATEGIC_REBUILD_AND_NEW_CODEBASE.md`
2. `../architecture/16_NEW_MODULAR_MONOLITH_PACKAGE_BLUEPRINT.md`
3. `01_LEGACY_DOMAIN_REUSE_AND_REDESIGN_AUDIT.md` — read-only legacy behavior and risk inventory.
4. `02_DOMAIN_OWNERSHIP_CONTRACT_AND_DEPENDENCY_MAP.md` — proposed module ownership, contracts, dependency direction, and OAD impact map.
5. `03_SECURITY_AND_FINANCIAL_INTEGRITY_THREAT_MATRIX.md` — security threats, financial invariants, and adversarial verification scenarios.
6. `04_POS_VERTICAL_WORKFLOW_AND_DOMAIN_BOUNDARY_MAP.md` — proposed shared versus Retail/F&B/Service workflow boundaries.
7. `05_V9_DATABASE_TABLE_OWNERSHIP_AUDIT.md` — read-only classification of all 24 V9 tables and unresolved ownership gates.
8. `06_CI_QUALITY_AND_SECURITY_STRATEGY.md` — approved tooling direction, CI layers, enforcement policy, staged rollout, and resilient Dependency-Check database caching.
9. `07_V9_SOURCE_TO_DOMAIN_TRACEABILITY.md` — read-only mapping from V9 tables to observed legacy entities/repositories and candidate owners.
10. `08_POS_WORKFLOW_STATE_AND_FAILURE_SPECIFICATION.md` — proposed order, payment, inventory, shift, cash, and fulfillment state/failure models.
11. `09_VERIFICATION_ARCHITECTURE_AND_TEST_MATRIX.md` — unit, architecture, security, database, migration, concurrency, and financial test evidence.
12. `10_OAD_001_TENANT_STORE_DECISION_BRIEF.md` — decision-ready alternatives and security/persistence implications for OAD-001; recommendation only, not an owner decision.
13. `11_OAD_004_ROLE_ASSIGNMENT_SCOPE_DECISION_BRIEF.md` — decision-ready tenant/store role assignment alternatives, scope semantics, and security verification requirements; recommendation only, OAD-004 remains OPEN.
14. `12_OAD_024_ADMIN_ROLE_GOVERNANCE_DECISION_BRIEF.md` — decision-ready administrative role delegation, least-privilege guardrails, ownership protection, and adversarial tests; recommendation only, OAD-024 remains OPEN.
15. `13_POS_ROLE_CATALOGUE_AND_PERMISSION_VOCABULARY.md` — proposed POS role responsibilities and action/resource permission vocabulary; no role-to-permission grants or runtime authorization approved.

Both rebuild audit documents are design/discovery artifacts only. They do not approve unresolved OADs, persistence design, implementation, merge, cutover, or legacy removal.

16. `14_OFFICIAL_DOCUMENTATION_ALIGNMENT_AND_ENGINEERING_STANDARD.md` — official framework, API, ADR, SaaS isolation, authorization, and security references mapped to POS product invariants, document taxonomy, quality gates, and adoption actions.
17. `15_OFFICIAL_ENGINEERING_STANDARDS_ALIGNMENT.md` — official engineering references for architecture, tenancy, security, API, database, verification, and CI/CD; tailored to POS without blanket compliance claims.
18. `16_OAD_002_BUSINESS_TYPE_SCOPE_DECISION_BRIEF.md` — decision-ready alternatives for Tenant Business Profile and Store vertical scope; Option B recommended for owner review, OAD-002 remains OPEN, and no implementation is approved.
19. `17_OAD_003_PLAN_AND_CAPABILITY_SCOPE_DECISION_BRIEF.md` — decision-ready alternatives for Tenant subscription ownership and layered Tenant/Store entitlements; Option C recommended for owner review, OAD-003 remains OPEN, and no subscription or runtime implementation is approved.
20. `18_OAD_020_SUBSCRIPTION_BILLING_SCOPE_DECISION_BRIEF.md` — decision-ready alternatives for entitlement-only, staged/manual billing, and automated billing; staged scope recommended for owner review, OAD-020 remains OPEN, and no billing/payment/runtime implementation is approved.
21. `19_CURRENT_IMPLEMENTATION_GAP_REGISTER.md` — verified source-baseline snapshot of current POS modular-monolith implementation gaps, priorities, OAD dependencies, and recommended execution tracks; no implementation or OAD approval implied.
22. `20_REALTIME_AND_SEC11_RESPONSE_PROPERTY_AUDIT.md` — source review of legacy realtime handshake evidence and direct-entity response/property authorization risks; no realtime activation or remediation approval implied.
23. `21_INVENTORY_BALANCE_AND_LEDGER_SOURCE_AUDIT.md` — source trace of POS item balance, stock ledger, opening stock, manual adjustment, BOM consumption, and order void; no inventory source-of-truth or schema decision implied.
24. `22_ORDER_LIFECYCLE_AND_V9_TABLE_SOURCE_AUDIT.md` — read-only trace of checkout/edit/payment/void, order-number and idempotency concurrency risks, fractional quantity contract, and four unmapped V9 table lifecycles; no OAD or runtime implementation approved.
25. `23_EMPLOYEE_SHIFT_AND_CASH_ACCOUNTABILITY_SOURCE_AUDIT.md` — read-only trace of legacy shift/cash conflation, same-store action authorization, amount validation, tenant audit integrity/coverage, and Store-local Business Date gaps; no shift/cash or audit policy/runtime implementation approved.

26. `24_AUDIT_PAYMENT_AND_FINANCIAL_FINALIZATION_SOURCE_AUDIT.md` — read-only trace of tenant/platform audit guarantees, asynchronous audit delivery, order-level payment, paid void versus refund, and absence of financial-period finalization; no audit, payment, refund, accounting, or schema policy approved.

27. `25_PRICING_TAX_DISCOUNT_AND_RECEIPT_SOURCE_AUDIT.md` — read-only trace of legacy pricing/tax formula, store-setting defaults, discount and per-line snapshots, editable-order price consistency, and receipt reliability; no tax, currency, discount, commercial or schema policy approved.

28. `26_CUSTOMER_LOYALTY_PROMOTION_AND_VOUCHER_SOURCE_AUDIT.md` — read-only source audit of free-text customer attribution, internal-user versus customer identity boundary, absence of loyalty ledger, and absence of promotion/voucher redemption; no CRM, loyalty, marketing, discount, voucher or schema policy approved.

30. `27_CATALOG_PRODUCT_CATEGORY_AND_RECIPE_SOURCE_AUDIT.md` — read-only trace of Category/Item model boundaries, SKU/barcode identity, ignored category updates, multipart validation, asset/database consistency, and recipe revision/cycle gaps; no catalog, inventory, asset or vertical policy approved.

31. `28_IDENTITY_MEMBERSHIP_AND_AUTHORIZATION_SOURCE_AUDIT.md` — read-only trace of global POS identity, store membership, platform operator persistence, route/service authorization, credential recovery, MFA/PIN, and session lifecycle; GAP-047–GAP-052 added, OAD-001/004/024/025 remain decision gates, no implementation approval.

32. `29_STORE_CONFIGURATION_LIFECYCLE_AND_BUSINESS_CALENDAR_SOURCE_AUDIT.md` — read-only trace of Tenant/Store lifecycle enforcement, Store timezone/operating configuration, settings and `tbl_store_policies`, Business Calendar/Business Date attribution, and date-based reporting; GAP-053–GAP-057 added, OAD-001/002/005/006/026 remain decision gates.


33. `30_TERMINAL_POS_SESSION_AND_DEVICE_TRUST_SOURCE_AUDIT.md` — read-only trace of legacy terminal DDL versus V9/runtime mappings, STORE session/token lifecycle, client-supplied terminal attribution, device trust, idle activity and revocation gaps; GAP-058–GAP-059 added, OAD-007 remains OPEN.

34. `31_FULFILLMENT_AND_KITCHEN_WORKFLOW_AUTHORITY_SOURCE_AUDIT.md` — read-only trace of direct fulfillment/Kitchen status mutation, transition validation, actor attribution, station/vertical authority and test coverage; GAP-060–GAP-061 added, OAD-029 remains OPEN.

35. `32_HTTP_ERROR_MAPPING_AND_API_VERSIONING_SOURCE_AUDIT.md` — read-only trace of MVC and filter-chain error mapping, exception-reason exposure, validation coverage, and the existing `/api/v1.0` context path; GAP-062–GAP-063 added, OAD-018/OAD-028 remain OPEN.


36. `33_API_CONTRACT_SURFACE_SOURCE_AUDIT.md` — read-only inventory of legacy HTTP operations, request/response DTO boundaries, validation, collection pagination, OpenAPI security declarations, and verification coverage; GAP-064–GAP-067 added, OAD-018/OAD-028 remain OPEN.


37. `34_FRONTEND_BACKEND_API_CONSUMER_SOURCE_AUDIT.md` — read-only cross-repository audit of the actual POS Frontend V2 authentication/session flow, API endpoint and payload compatibility, response-envelope/pagination assumptions, client-side RBAC presentation, and demo/local feature state; GAP-068–GAP-071 added, no frontend remediation or API contract approval.


38. `35_BACKEND_SOURCE_FILE_INVENTORY_PHASE1.md` — initial Phase 1 backend file inventory covering all 133 production Java paths, 28 test paths, runtime resources, new-vs-legacy namespace, candidate domain ownership and provisional dispositions; partial working inventory only, not Phase 1 exit acceptance.

39. `36_RUNTIME_CRITICAL_LEGACY_DEPENDENCY_AND_EXECUTION_TRACE.md` — focused source-level dependency and execution trace across security, tenant/store context, authentication, order/pricing/inventory, persistence locks, asynchronous audit events, and scheduled shift cleanup; partial evidence only, no relocation or deletion authorization.

40. `37_V9_ENTITY_TO_SCHEMA_CONFORMANCE_REVIEW.md` — focused comparison of 20 legacy entity mappings against V9 DDL, including store-membership actor FK mismatches, soft-delete and idempotency metadata risks, and four schema-only tables; partial Phase 1 evidence only.


41. `38_PHASE1_REPOSITORY_TENANT_AND_BACKGROUND_EXECUTION_AUDIT.md` — read-only Phase 1 trace of repository query/call-site scope, HTTP tenant filter and Hibernate Session lifecycle, async order audit, scheduled shift cleanup, public upload exposure, and upload storage/resource path consistency; partial evidence only, no remediation or Phase 1 exit acceptance.

42. `39_PHASE1_IDENTITY_PLATFORM_AND_SYSTEM_REPOSITORY_AUDIT.md` — read-only trace of session/refresh-token repository contracts, platform membership/permission and audit persistence, system-scoped Store access, TenantRepository coverage, and targeted SQL-access search; partial evidence only, no authorization or remediation approval.

43. `40_PHASE1_RUNTIME_CONFIGURATION_RESOURCE_AND_PACKAGING_AUDIT.md` — read-only trace of Maven default runtime selection, legacy versus POS property profiles, tracked static upload resources, and packaged-artifact verification gaps; partial evidence only, no runtime cutover or resource deletion approval.


44. `41_PHASE1_TRANSACTION_CONCURRENCY_AND_LOCK_BOUNDARY_AUDIT.md` — read-only Phase 1 trace of checkout/order-number allocation, idempotency uniqueness, item/ingredient lock ordering, shift coordination, stock-ledger transaction boundaries, and missing concurrent/fault-injection tests; partial evidence only, no runtime or schema remediation approved.

45. `42_OAD_014_CATALOG_MODEL_DECISION_BRIEF.md` — decision-ready alternatives for shared Catalog identity and vertical-owned extensions; Option C recommended for owner review, OAD-014 remains OPEN, and no schema/API/runtime implementation is approved.

46. `43_POS_MEDIA_STORAGE_AND_DELIVERY_BOUNDARY_AUDIT.md` — read-only trace of legacy media consumers, public delivery, shared upload-directory resolution, best-effort transaction-aware file lifecycle, bounded Spring/MySQL/HTTP tests, item soft-delete retention, and remaining deployment durability gaps; no media policy or runtime remediation approved.


47. `44_POS_MEDIA_POLICY_AND_STORAGE_BOUNDARY_DECISION_BRIEF.md` — decision-ready alternatives for public/private/internal media, ownership, URL compatibility, staged lifecycle, audit and recovery; v1.2 adds the 8-path/3-blob tracked-asset inventory, img_url persistence and DTO surfaces, and limits of repository-only evidence; hybrid policy and owner/OAD decisions remain open.

48. `43_POS_MEDIA_STORAGE_AND_DELIVERY_BOUNDARY_AUDIT.md` — updated with Spring/MySQL integration for category lifecycle, item create rollback, item-image replacement, live HTTP delivery, and the legacy item soft-delete retention behavior; no media policy approved.
