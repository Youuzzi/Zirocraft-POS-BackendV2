/**
 * Shared POS catalog capabilities for products, services, categories, and
 * catalog-owned content policies.
 *
 * <p>This module does not own outlet stock movements, pricing decisions,
 * order lifecycle, or vertical-specific recipes. It must not depend on
 * infrastructure implementations; technical sanitization is exposed through
 * an application-owned port.
 */
package com.zirocraft.pos.core.catalog;
