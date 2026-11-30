/**
 * New ZiroCraft POS Modular Monolith namespace.
 *
 * <p>All new POS implementation belongs below {@code com.zirocraft.pos}.
 * The legacy {@code com.zirocraft.billingsoftware} package remains temporarily
 * present for the existing application runtime and read-only discovery while
 * replacement capabilities are built. It is not a dependency or extension
 * point for this namespace.
 *
 * <p>Introduce child packages only for documented responsibilities with clear
 * ownership, dependency contracts, and verification plans. New code must not
 * import or scan legacy controllers, services, repositories, entities,
 * configuration, or security components.
 *
 * <p>See {@code docs/modular-monolith/01_MODULE_STRUCTURE_AND_BOUNDARIES.md}
 * for the current proposed package and module boundaries.
 */
package com.zirocraft.pos;
