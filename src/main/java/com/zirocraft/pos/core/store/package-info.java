/**
 * Store bounded context for the ZiroCraft POS product.
 *
 * <p>This package owns store identity and approved store-level business
 * invariants. Store lifecycle, membership assignment, operating policy, and
 * tenant relationship details must follow the corresponding approved
 * architecture decisions rather than assumptions from the legacy schema.
 *
 * <p>Domain types in this context must remain independent of Spring,
 * persistence frameworks, HTTP transport, and the legacy application.
 */
package com.zirocraft.pos.core.store;
