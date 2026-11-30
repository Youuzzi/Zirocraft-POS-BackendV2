/**
 * Composition root for the new POS application.
 *
 * <p>This package owns application startup, module wiring, and startup
 * validation only. The new Spring Boot entry point is isolated here and scans only the
 * {@code com.zirocraft.pos} namespace. Module wiring is added here as real
 * application capabilities are introduced.
 */
package com.zirocraft.pos.bootstrap;
