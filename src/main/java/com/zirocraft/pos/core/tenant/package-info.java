/**
 * Tenant bounded context for the ZiroCraft POS product.
 *
 * <p>This package owns tenant identity and, once the relevant product
 * decisions are approved, tenant lifecycle and tenant-scoped contracts.
 * Tenant-to-store cardinality, membership scope, and authorization inheritance
 * remain governed by OAD-001 and related decisions; this package must not
 * encode assumptions about those unresolved policies.
 *
 * <p>Domain types in this context must remain independent of Spring,
 * persistence frameworks, HTTP transport, and the legacy application.
 */
package com.zirocraft.pos.core.tenant;
