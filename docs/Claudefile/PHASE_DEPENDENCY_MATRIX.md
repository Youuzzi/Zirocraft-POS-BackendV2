# Phase Dependency Matrix (v1.2-draft)

**Classification:** EXPLICIT (written in a document: roadmap, register `Blocks:`, or constitution); VERIFIED (supported by a real schema constraint, code path, or test); INFERRED (technical analysis, not written); UNRESOLVED (cannot be determined from current evidence).

Each row lists what the phase depends on. A dependency marked EXPLICIT is a stated requirement. A dependency marked INFERRED must be confirmed before the phase is started; if it is wrong, the phase order may be revised by decision (roadmap v1.2 §0).

| Phase | Depends on (EXPLICIT) | Depends on (VERIFIED) | Depends on (INFERRED) | UNRESOLVED |
|---|---|---|---|---|
| 0 | — | — | — | — |
| 1 | 0 | — | — | — |
| 2 | 1 (roadmap v1.1 required verification); OAD-001 | `AbstractDatabaseIntegrationTest` uses two tenants (VERIFIED) | — | Cross-store policy |
| 3 | V9 constraint: keep global users and membership unless identity migration approved; OAD-004 | Membership role read in `JwtRequestFilter` (VERIFIED) | 2 | Activation token design |
| 4 | OAD-002, OAD-003, OAD-004, OAD-024 | `@PreAuthorize` and `SecurityConfig` rules (VERIFIED) | 3 | Capability persistence |
| 5 | OAD-002, OAD-026; "not an untyped store" | `tbl_settings` typed (VERIFIED) | 4 | Migration of `tbl_store_policies` |
| 6 | OAD-005, OAD-006; constitution §10 | `LocalDate.now()` present (VERIFIED) | 5 | Store session states |
| 7 | OAD-007; "Idle Lock ≠ Logout" | `terminalId` from request (VERIFIED) | 4, 6, OAD-025 | Terminal persistence |
| 8 | OAD-008, OAD-009; prohibited behaviors | `UNIQUE (store_id, open_user_id)` (VERIFIED) | 6, 7 | Cash movement model |
| 9 | OAD-014; overlap with Phase 10 price reference | Item and category store scope tests (VERIFIED) | 2 | Variant behavior |
| 10 | OAD-010; Phase 9 price reference; Phase 12 allocation (downstream) | `tbl_orders.shift_id` NOT NULL composite FK (VERIFIED); `PricingEngine` used in `updateOrder` (VERIFIED) | 8, 11, 4, 18 | Ordering of Phase 18 relative to Phase 10 (OAD-027) |
| 11 | OAD-015; Phase 9 price reference | `PricingEngine` reads settings each call (VERIFIED) | 5, 3, 4, 18 (discount approval) | Rounding policy |
| 12 | Phase 10, 11 (allocation to order balance); OAD-011 | `payment_method` column present (VERIFIED); no payment table (VERIFIED) | 11; cash link | Whether payment creates cash movement (8 vs 12) |
| 13 | Phase 12, 8, 14, 10, 18; OAD-012 | Void restores stock and reverses cash (VERIFIED) | 8 (void after close as adjustment) | Refund ownership |
| 14 | Phase 9, 10, 13; OAD-013, OAD-016 | Ledger and engine (VERIFIED) | 18 | BOM owner (14 or 15) |
| 15 | OAD-010, OAD-011, OAD-013, OAD-021, OAD-023 | Kitchen status fields and endpoints (VERIFIED) | 4, 14 | Recipe history (OAD-030) |
| 16 | OAD-021 | — | 9, 10, 13, 14 | Barcode uniqueness in V9 unverified |
| 17 | OAD-021 | — | 9, 10 | Appointment model |
| 18 | OAD-019; exit covers Phase 3, 4, 8, 10, 13, 14 | Audit only in item and recipe services; async order events (VERIFIED) | 3, 4, 8, 10, 13, 14 | Whether audit contract is designed before Phase 10 (OAD-027) |
| 19 | OAD-018; OAD-028 (proposed) | Entities returned; no `@Valid` (VERIFIED) | 10 to 17 | None |
| 20 | ADR-0007 (PROPOSED); ADR-0002 (PROPOSED); Phase 1 map | Legacy packages (VERIFIED) | 2 to 19 stable | None |
| 21 | OAD-017, OAD-022; OAD-032 (proposed) | `ddl-auto=update` (VERIFIED) | All | Deployment parity |
| 22 | Phase 19; AC0-5 (frontend access); OAD-021 | Frontend absent (VERIFIED) | 4, 7, 15 | Frontend inventory |

## Ordering findings

1. **Phase 18 after Phase 10 and 13 (CONFLICT, UNRESOLVED).** Phase 10 and 13 change money and stock; audit contract must exist for those transitions to be auditable. Options: accept audit contract design early (OAD-027, option a), or accept the risk (option b). Not decided here.
2. **Phase 8 before Phase 10 (EXPLICIT in ordering, VERIFIED by FK).** Confirmed: orders need shift.
3. **Phase 11 before Phase 10 completion (INFERRED).** Order totals and snapshots need the pricing contract.
4. **Phase 14 and 15 BOM ownership (UNRESOLVED).** Current code places recipe consumption in the shared engine (VERIFIED).
5. **Work performed before Phase 8 and 10 exit (VERIFIED by commit history).** See Preservation Matrix section C.

## Phase-level blocking summary

| Phase | Blocked by OPEN decision | Action when blocked |
|---|---|---|
| 0 | OAD-034 | Remain in review |
| 2 | OAD-001 | Only isolation tests that do not depend on policy |
| 3 | OAD-004, OAD-025 | Do not implement recovery flow |
| 4 | OAD-002, OAD-003, OAD-004, OAD-024 | Do not implement capability persistence |
| 5 | OAD-002, OAD-026 | Do not add new keys to `tbl_store_policies` |
| 6 | OAD-005, OAD-006 | Do not change business-date logic |
| 7 | OAD-007 | Do not add terminal-based authority |
| 8 | OAD-008, OAD-009 | Do not change shift close or open behavior |
| 10 | OAD-010, OAD-027 | Do not change order transitions |
| 11 | OAD-015 | Do not change tax or rounding |
| 12 | OAD-011, OAD-031 | Do not add payment tables |
| 13 | OAD-012 | Do not implement refund |
| 14 | OAD-013, OAD-016, OAD-030 | Do not change movement types |
| 15 | OAD-010, OAD-011, OAD-013, OAD-023 | Do not expose kitchen queue |
| 18 | OAD-019, OAD-027 | Do not claim audit coverage |
| 19 | OAD-018, OAD-028 | Do not claim stable contract |
| 21 | OAD-017, OAD-022, OAD-032 | Do not claim production readiness |
