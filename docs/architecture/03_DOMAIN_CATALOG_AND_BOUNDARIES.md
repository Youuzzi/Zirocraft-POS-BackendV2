# ZiroPOS --- Domain Catalog and Boundaries

**Document ID:** ZP-ARCH-003\
**Status:** PROPOSED --- Domain ownership requires feasibility
validation

------------------------------------------------------------------------

## 1. Purpose

This catalog defines candidate domains, their responsibilities,
important concepts, and boundaries. It is intended to prevent the shared
core from becoming a collection of every feature and to prevent
specialized workflows from leaking into unrelated modules.

The catalog is conceptual. Existing implementation, missing concepts,
and proposed models must be separately classified during audit.

## 2. Platform context

``` text
ZiroPOS Platform
  └── Tenant
       ├── Business Profile
       ├── Plan / Entitlements
       └── Stores
            ├── Store Configuration
            ├── Capabilities
            ├── User Assignments
            └── Operations
```

The exact data relationships, scope inheritance, and ownership
cardinalities remain design questions until confirmed against
requirements and current schema.

## 3. Core domains

### 3.1 Tenant

**Owns:** tenant identity, lifecycle, tenant-level status and tenant
scope.

**Must not own:** individual store operations, employee shifts, orders,
or vertical-specific workflows.

**Boundary:** tenant context is the upper security and data ownership
boundary. Store scope may further restrict access.

### 3.2 Store

**Owns:** store/branch identity, store lifecycle metadata, and
store-scoped operational context.

**Must not own:** user authentication credentials, payment settlement
rules for all verticals, or business-specific kitchen workflow.

**Questions to resolve:** tenant-to-store cardinality, user membership
scope, cross-store roles, and store transfer behavior.

### 3.3 Identity

**Owns:** user identity, account lifecycle, invitation, activation,
credential setup/recovery contracts, and identity status.

**Separate from:** authentication session, authorization policy,
employee shift, and terminal/POS session.

**Security requirement:** creator must not learn the permanent
credential of an invited user. Setup/recovery tokens must be
purpose-bound, hashed at rest where appropriate, expiring, single-use,
and auditable.

### 3.4 Authorization

**Owns:** roles, permissions, scoped assignments, and effective
authorization evaluation.

**Does not own:** plan entitlements or business capability enablement.

**Decision rule:** a user may act only when identity, scope, capability,
permission, and business policy all permit the operation.

### 3.5 Catalog

**Owns:** shared catalog primitives such as items/products, categories,
units, and availability contracts where they are genuinely common.

**Does not own:** every vertical-specific product behavior. Recipe
composition, service duration, serial-number handling, and retail
barcode policy may belong to specialized modules.

### 3.6 Order

**Owns:** shared order identity, order lines where shared semantics
exist, order commands/queries, and order lifecycle invariants.

**Does not own:** payment settlement, kitchen preparation, or inventory
policy as if they were one lifecycle.

**Required separation:** order status, payment status, fulfillment
status, kitchen/preparation status, and synchronization status are
independent dimensions when their semantics differ.

### 3.7 Payment

**Owns:** payment attempts/records, allocations, payment lifecycle,
payment method reference, and refund relationship contracts.

**Does not own:** order lifecycle or cash drawer reconciliation.

**Required concerns:** split payments, partial payment, retries,
idempotency, gateway references, settlement, refund allocation,
rounding, and payment method configuration.

### 3.8 Inventory

**Owns:** stock balances, stock movements, ledger, reservation
primitives, and inventory integrity.

**Does not own:** the business-specific trigger for consumption in every
vertical.

**Required concerns:** movement reason, source reference, actor, scope,
quantity precision, concurrency, correction, waste, transfer, and
reconciliation.

### 3.9 Cash

**Owns:** cash movements, cash session reconciliation, expected/actual
balances, variance, and adjustments.

**Separate from:** employee responsibility shift and payment processor
settlement.

### 3.10 Audit

**Owns:** durable audit records and actor/action/scope attribution.

**Does not own:** the business operation itself. Domain modules emit
meaningful audit facts or events through approved contracts.

## 4. Business domains

### 4.1 Retail

Candidate subdomains: - Retail checkout policy. - Barcode and scanning
workflow. - Returns and exchanges. - Serial/lot/expiry handling where
required. - Retail-specific inventory policy. - Retail promotions or
price rules where not shared.

Retail must reuse shared core only where semantics truly match.

### 4.2 F&B

Candidate subdomains: - Zones and tables. - Reservations. - Kitchen
stations. - Kitchen display and ticket routing. - Preparation
lifecycle. - Recipe/BOM. - Food-specific fulfillment. - Dining,
takeaway, and delivery workflow policies.

KDS is not a universal POS requirement. A retail order should not need a
kitchen state.

### 4.3 Service

Candidate subdomains: - Appointment. - Availability and scheduling. -
Service/staff assignment. - Service delivery and completion. -
Service-specific cancellation and rescheduling policy.

Service scheduling should not be forced into kitchen or retail inventory
models.

## 5. Platform domains

### 5.1 Business Profile

Owns the declared business type/profile and associated product setup
metadata. Business type selection does not itself grant permissions.

### 5.2 Capability

Owns the catalog of product capabilities and the evaluation of whether a
tenant/store has a capability enabled.

Capability examples are illustrative: TABLE_MANAGEMENT, KDS,
MULTI_STATION, ADVANCED_REPORTING.

### 5.3 Subscription

Owns plan/package definitions, subscription lifecycle, and entitlement
sources. Billing integration may be deferred.

### 5.4 Configuration

Owns validated tenant/store configuration and precedence rules.
Configuration must not become an untyped key/value dumping ground for
critical business policy.

## 6. Lifecycle ownership matrix

  -----------------------------------------------------------------------
  Lifecycle / concept     Candidate owner         Must remain distinct
                                                  from
  ----------------------- ----------------------- -----------------------
  Tenant lifecycle        Tenant                  Store lifecycle

  Store lifecycle         Store                   Store Session

  Operating schedule      Store/platform          Actual Store Session
                          configuration           

  Store Session           Operational domain;     Employee Shift
                          ownership to decide     

  Business Date           Store operational       Calendar Date
                          policy                  

  Identity lifecycle      Identity                Authentication session

  POS Session             Terminal/POS domain;    Login session and Idle
                          placement to decide     Lock

  Employee Shift          Workforce/operations    Cash Session
                          domain; placement to    
                          decide                  

  Cash Session            Cash                    Employee Shift

  Order                   Order                   Payment and fulfillment

  Payment                 Payment                 Order status

  Refund                  Payment/refund domain   Void and expense

  Kitchen preparation     F&B                     Order and customer
                                                  fulfillment

  Fulfillment             Shared contract plus    Kitchen status
                          vertical policy         

  Stock movement          Inventory               Order lifecycle

  Audit record            Audit                   Domain state itself
  -----------------------------------------------------------------------

The ownership of Store Session, Terminal/POS Session, Employee Shift,
Business Date, and Procurement must be resolved before their
implementation phase.

## 7. Domain interaction examples

### F&B order

``` text
F&B Order Intake
  → Core Order
  → Pricing
  → Payment (according to store/channel policy)
  → F&B Kitchen Ticket
  → Preparation
  → Fulfillment
  → Inventory movement according to approved consumption policy
  → Audit
```

The actual sequence is configurable only where explicit policy and state
invariants support it. It must not be assumed that payment always
precedes kitchen preparation or vice versa.

### Retail sale

``` text
Retail Checkout
  → Core Order
  → Pricing
  → Payment
  → Retail Inventory Policy
  → Stock Ledger
  → Receipt / Fulfillment
  → Audit
```

### Service booking

``` text
Service Booking
  → Availability / Appointment
  → Core Order or service-specific commercial contract (decision required)
  → Payment policy
  → Service fulfillment
  → Audit
```

## 8. Domain design acceptance criteria

A domain is ready for implementation when: - Its purpose and owner are
explicit. - Its state and invariants are documented. - Its data
ownership is explicit. - Its inbound/outbound contracts are known. - It
has no forbidden dependency. - Its transaction boundaries are known. -
Tenant/store scope is defined. - Failure, retry, and idempotency
behavior are defined where applicable. - Its verification strategy is
agreed.


## 8. Current V9 physical-schema mapping (baseline, not target boundary)

The owner-confirmed `db/v9/ziropos_v9_schema.sql` currently groups
physical tables as follows. This is an inventory of the existing V9
artifact, not a claim that the target domain boundaries are already
implemented in code.

| Domain / concern | V9 tables |
|---|---|
| Tenant and store | `tbl_tenants`, `tbl_stores` |
| Global identity and store access | `tbl_users`, `tbl_store_memberships`, `tbl_account_tokens` |
| Store policy/configuration | `tbl_store_policies`, `tbl_settings` |
| Catalog | `tbl_category`, `tbl_items` |
| Shift and numbering | `tbl_shifts`, `tbl_order_counters` |
| Order and item production/fulfillment fields | `tbl_orders`, `tbl_order_items` |
| Expense/cash-related records | `tbl_expenses` |
| Inventory and recipe | `tbl_stock_ledger`, `tbl_recipes` |
| Sensitive-action approval | `tbl_approvals` |
| Store audit | `tbl_audit_logs` |
| Platform authorization/audit | `tbl_platform_memberships`, `tbl_platform_permissions`, `tbl_platform_membership_permissions`, `tbl_platform_audit_logs` |
| Authentication sessions | `tbl_auth_sessions`, `tbl_auth_refresh_tokens` |

Important modeling observations to carry into feasibility review:

- V9 has no dedicated `Payment` table. `tbl_orders` currently contains
  `payment_status` and `payment_method`; a distinct payment domain/table
  remains a proposed redesign and requires an explicit migration plan.
- `tbl_order_items` stores item name, price, cost, discount, service, tax,
  modifier, and kitchen snapshots; it also contains `kitchen_status`
  and void fields. This does not by itself settle the target lifecycle
  ownership between order, production, and fulfillment.
- Recipe ingredients reference `tbl_items` through
  `ingredient_item_id`; the V9 artifact does not define a separate
  ingredient master table or `ingredient_id` relationship.
- `tbl_users` is global; store-scoped roles live on
  `tbl_store_memberships`. Platform roles/permissions are modeled
  separately from store roles.
- V9 contains platform permissions and platform audit, but no dedicated
  plan, subscription, invoice, or capability-entitlement tables in this
  script. Do not infer those domains are implemented from the product
  vision alone.

The complete column, key, enum, and constraint inventory must be
maintained against the SQL artifact and verified against live databases
before schema-changing work.
