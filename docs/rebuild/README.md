# New Backend Rebuild Workspace

This folder contains the current design and execution records for the isolated ZiroPOS rebuild.

- The new source namespace is `com.zirocraft.ziropos`.
- The legacy `com.zirocraft.billingsoftware` namespace remains available as reference and as the current runtime until the cutover gate is met.
- New implementation must not take a permanent dependency on legacy classes or persistence models.
- Product boundaries, approved decisions, and the Document Registry remain authoritative.
- No legacy deletion, database migration, endpoint cutover, or runtime switch is implied by creating this workspace.

Start with:
1. `../architecture/15_STRATEGIC_REBUILD_AND_NEW_CODEBASE.md`
2. `../architecture/16_NEW_MODULAR_MONOLITH_PACKAGE_BLUEPRINT.md`
