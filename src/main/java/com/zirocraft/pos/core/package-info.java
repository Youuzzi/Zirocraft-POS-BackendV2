/**
 * Shared POS business capabilities with genuinely common semantics.
 *
 * <p>Core modules must not depend on vertical-specific business modules or
 * infrastructure implementations. Cross-module collaboration uses explicit
 * published contracts; domain ownership and unresolved product decisions are
 * documented in the Modular Monolith engineering documentation.
 */
package com.zirocraft.pos.core;
