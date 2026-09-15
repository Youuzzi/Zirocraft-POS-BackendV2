🔒 FINAL BACKEND REFACTOR ROADMAP — ZiroPOS

## A. ATURAN BESAR YANG TIDAK BOLEH DILANGGAR

### 1. Backend lama bukan tujuan akhir

Kita **tidak sekadar memperbaiki bug satu per satu**.

Target:

> Mengubah legacy POS backend menjadi fondasi ZiroPOS SaaS yang configurable, multi-tenant, auditable, extensible, dan tidak terkunci pada satu jenis bisnis.

---

### 2. Audit → Design → Execute → Verify

Setiap phase wajib:

```
```

```
AUDIT
 ↓
DEPENDENCY MAP
 ↓
DESIGN
 ↓
IMPLEMENT
 ↓
TYPE CHECK / TEST
 ↓
BUILD
 ↓
VERIFY
 ↓
CHECKPOINT
```

Tidak boleh:

```
```

```
lihat file → langsung edit → build hijau → dianggap selesai
```

---

### 3. Jangan melakukan big-bang refactor

Setiap phase harus menghasilkan checkpoint yang dapat diverifikasi.

Jika menemukan dependency conflict:

> **STOP → laporkan → jangan menebak workaround.**

---

### 4. Decompose by responsibility

Ini sekarang menjadi **aturan arsitektur utama**.

```
```

```
File besar
↓
audit responsibility
↓
dependency analysis
↓
pecah berdasarkan domain/responsibility
```

Bukan sekadar:

> "File >500 baris = wajib pecah."

Hindari:

-  God Service 
-  God Controller 
-  God Component 
-  God Context 
-  God Utility 

---

### 5. Jangan merusak transaction boundary

Ketika service dipecah, transaction semantics harus tetap benar.

```
```

```
Orchestrator
   ↓
Domain services
   ↓
Repository
```

Bukan setiap sub-service otomatis memiliki transaksi sendiri.

---

# PHASE 0 — DOMAIN & CONTRACT FREEZE

### Tujuan

Menghentikan penambahan logic baru sebelum struktur domain jelas.

### Audit

Petakan:

-  entity 
-  repository 
-  service 
-  controller 
-  DTO 
-  enum 
-  utility 
-  scheduled task 
-  event 
-  security 
-  database contract 

### Output

```
```

```
FINAL DOMAIN MAP
FINAL DEPENDENCY MAP
FINAL DELETION MAP
```

Setiap component diberi status:

```
```

```
ACTIVE
MIGRATE
DEPRECATED
DEAD
MISSING
CONFLICT
```

### Tidak boleh

-  coding business logic 
-  menghapus legacy 
-  mengubah API 

sampai map selesai.

---

# PHASE 1 — TENANT / STORE FOUNDATION

## Target

```
```

```
Tenant
Store
Store Scope
Tenant Isolation
```

### Audit

- `TenantConfig` 
- `TenantFilter` 
-  Hibernate filters 
- `storeId` 
-  background jobs 
-  scheduled tasks 
-  repositories 
-  cross-store queries 

### Perbaikan kritis

Hilangkan konsep security fallback seperti:

```
```

```
storeId = 1
```

Tenant context harus explicit.

Background job harus punya strategi tenant yang jelas.

### Verification

Test:

```
```

```
Store A
Store B
Store C
...
Store 10
```

dan pastikan:

> tidak ada data cross-tenant.

---

# PHASE 2 — AUTHENTICATION / ACCOUNT PROVISIONING

### Target

```
```

```
Identity
Authentication
Authorization Context
Account Lifecycle
```

### Implement

-  login 
-  password hashing 
-  access token 
-  refresh session 
-  refresh rotation 
-  revocation 
-  logout 
-  session revoke 

### Account provisioning

```
```

```
Creator
 ↓
Create account
 ↓
Invitation
 ↓
Setup link
 ↓
Password/PIN setup
 ↓
Activation
```

Creator **tidak pernah mengetahui credential user**.

### Recovery

-  password reset 
-  PIN reset 
-  account recovery 
-  invitation resend 
-  activation expiry 

---

# PHASE 3 — RBAC + CAPABILITY ENGINE

Kita finalkan:

```
```

```
ROLE
CAPABILITY
PERMISSION
USER ASSIGNMENT
```

### Formula

```
```

```
CanUserPerformAction
=
Authenticated
AND
StoreScopeValid
AND
CapabilityEnabled
AND
PermissionGranted
AND
BusinessPolicyAllows
```

### Contoh

```
```

```
ROLE_CASHIER
+
TABLE_MANAGEMENT capability
+
VIEW_TABLE permission
```

Tidak boleh lagi frontend menjadi security boundary.

---

# PHASE 4 — STORE SESSION + BUSINESS DATE

Ini adalah **refactor besar terhadap legacy shift/store flow**.

Pisahkan:

```
```

```
Operating Hours
≠
Store Session
≠
Employee Shift
≠
Business Date
```

### Store Session

```
```

```
SCHEDULED
→ PREPARING
→ OPEN
→ CLOSING
→ CLOSED
```

Dengan kemungkinan:

```
```

```
OPEN
→ EXTENDED
→ CLOSING
→ CLOSED
```

### Business Date

Tidak boleh bergantung secara naif pada:

```
```

```
LocalDate.now()
```

untuk semua business.

Harus mengikuti business-date policy store.

---

# PHASE 5 — TERMINAL / POS SESSION / IDLE LOCK

Tambahkan domain:

```
```

```
Terminal
POS Session
```

Flow:

```
```

```
Store
 ↓
Terminal
 ↓
POS Session
 ↓
User
```

### Idle Lock

Frontend:

```
```

```
no activity
→ lock UI
```

Backend:

```
```

```
PIN re-auth
session validation
terminal binding
authorization
```

Idle lock ≠ logout.

---

# PHASE 6 — EMPLOYEE SHIFT + CASH SESSION

Ini salah satu phase paling penting.

## Employee Shift

Shift adalah:

> actual responsibility period.

Bukan fixed 12-hour timer.

Contoh:

```
```

```
A: 10:07 → 16:14
B: 15:30 → 23:20
```

Overlap diperbolehkan jika policy mengizinkan.

### Stale shift

Jangan:

```
```

```
12 jam → force close
```

melainkan:

```
```

```
OPEN
 ↓
STALE
 ↓
REVIEW
 ↓
CLOSE / EXTEND / TRANSFER
```

### Critical legacy removal

**Jangan lagi otomatis membayar ACTIVE orders menggunakan** **`admin@gmail.com`** **hanya karena shift dianggap expired.**

Itu harus dihapus dari business architecture setelah replacement design siap.

---

## Cash Session

Pisahkan:

```
```

```
Employee Shift
≠
Cash Drawer Session
```

Domain:

-  opening cash 
-  cash in 
-  cash out 
-  expense 
-  expected balance 
-  actual balance 
-  variance 
-  reconciliation 

---

# PHASE 7 — ORDER ENGINE

Refactor order menjadi modular.

Struktur konseptual:

```
```

```
OrderOrchestrator
├── Validation
├── Pricing
├── Inventory
├── Payment
├── Fulfillment
├── Kitchen
└── Audit
```

### Status dipisah

```
```

```
OrderStatus
PaymentStatus
FulfillmentStatus
KitchenStatus
SyncStatus
```

---

# PHASE 8 — ORDER UPDATE + INVENTORY ATOMICITY

Fix legacy bug:

### Existing item

Delta quantity.

### New item

Consume inventory.

### Quantity decrease

Restore delta.

### Removed item

Restore inventory + remove order item.

### Replacement

Restore old → consume new.

Semua atomic.

### Idempotency

Database + application harus konsisten.

---

# PHASE 9 — PAYMENT + PRICING + DISCOUNT

Backend menjadi **single source of truth** untuk:

```
```

```
Subtotal
Discount
Tax
Service Charge
Rounding
Grand Total
Payment
```

Frontend tidak boleh menentukan final financial truth.

### Payment

```
```

```
REQUESTED
→ PROCESSING
→ COMPLETED
```

atau:

```
```

```
FAILED
CANCELLED
```

---

# PHASE 10 — REFUND / VOID / EXPENSE

Pisahkan:

```
```

```
Void
Refund
Expense
Cash Adjustment
```

Jangan satu logic menangani semuanya.

### Refund

```
```

```
REQUESTED
→ APPROVED
→ PROCESSING
→ COMPLETED
```

dengan:

-  actor 
-  reason 
-  amount 
-  original payment 
-  audit 

---

# PHASE 11 — TABLE / RESERVATION

Capability-driven.

```
```

```
TABLE_MANAGEMENT
RESERVATION
```

Domain:

```
```

```
Zone
Table
Reservation
```

Table status:

```
```

```
AVAILABLE
OCCUPIED
RESERVED
CLEANING
OUT_OF_SERVICE
```

Reservation terintegrasi dengan availability.

---

# PHASE 12 — KITCHEN / KDS / FULFILLMENT

Backend mendukung:

```
```

```
Order
 ↓
Kitchen
 ↓
Station
 ↓
Preparation
 ↓
Quality Check
 ↓
Ready
 ↓
Fulfilled
```

Optional capabilities:

```
```

```
KITCHEN
KDS
MULTI_STATION
CHEF_ASSIGNMENT
QUALITY_CHECK
```

---

# PHASE 13 — INVENTORY / RECIPE / PROCUREMENT

Inventory bukan hanya quantity.

### Stock Ledger

Event:

```
```

```
SALE
VOID
REFUND
RESTOCK
ADJUSTMENT
TRANSFER
```

### Recipe/BOM

```
```

```
Finished Item
 ↓
Recipe
 ↓
Ingredients
 ↓
Consumption
```

### Procurement

```
```

```
Supplier
 ↓
Purchase Order
 ↓
Receiving
 ↓
Stock IN
```

---

# PHASE 14 — AUDIT / DOMAIN EVENTS

Audit harus immutable.

Minimal:

```
```

```
WHO
WHAT
WHEN
STORE
TERMINAL
WHY
```

Events:

```
```

```
USER_CREATED
USER_ROLE_CHANGED

STORE_OPENED
STORE_EXTENDED
STORE_CLOSED

SHIFT_OPENED
SHIFT_CLOSED
SHIFT_EXTENDED
SHIFT_TRANSFERRED

ORDER_CREATED
ORDER_UPDATED
ORDER_VOIDED

PAYMENT_COMPLETED
REFUND_COMPLETED

INVENTORY_ADJUSTED
```

Jangan mengubah historical record untuk "merapikan" audit.

---

# PHASE 15 — API CONTRACT FREEZE

Setelah domain stabil:

```
```

```
Controller
↓
DTO
↓
Application Service
↓
Domain
↓
Repository
```

Freeze:

-  endpoint 
-  request 
-  response 
-  error 
-  auth 
-  role 
-  capability 
-  tenant context 

Swagger/OpenAPI menjadi contract.

---

# PHASE 16 — ARCHITECTURE DECOMPOSITION

Phase ini sebenarnya berjalan **lintas semua phase**, tetapi checkpoint final dilakukan di sini.

Audit:

### Backend

-  Controller 
-  Service 
-  Repository 
-  DTO 
-  Entity 
-  Policy 
-  Event 
-  Utility 

### Pecah jika responsibility bercampur.

Contoh:

```
```

```
OrderService
```

menjadi:

```
```

```
OrderCommandService
OrderQueryService
OrderPricingService
OrderInventoryService
OrderPaymentService
OrderFulfillmentService
OrderAuditService
```

jika dependency analysis memang membenarkan.

### Frontend

Prinsip yang sama nantinya:

```
```

```
Page
Components
Hooks
State
API
Domain services
Policies
```

Tidak ada God Component / God Context.

---

# PHASE 17 — TEST & HARDENING

Test:

```
```

```
Tenant isolation
Authentication
Authorization
Capability
Account provisioning
PIN
POS session
Idle lock
Store session
Business date
Shift
Cash session
Order
Payment
Discount
Refund
Inventory
Reservation
KDS
Concurrency
Idempotency
Audit
```

Termasuk:

```
```

```
2 stores
5 stores
10 stores
```

untuk tenant isolation/background processing.

---

# PHASE 18 — FRONTEND INTEGRATION

**Baru setelah backend contract stabil.**

Frontend mock tetap boleh dipakai sebagai reference UI, tetapi data/business truth diganti:

```
```

```
Mock
 ↓
API
 ↓
Backend
 ↓
Database
```

Frontend tidak lagi menjadi tempat business truth.

---

# FINAL ARCHITECTURE RULES

Kita kunci 15 aturan:

1. **Backend adalah source of truth untuk business state.** 
2. **Frontend adalah UX/client, bukan security boundary.** 
3. **Tenant isolation wajib server-side.** 
4. **Role ≠ Capability ≠ Permission.** 
5. **Store session ≠ Employee shift.** 
6. **Employee shift ≠ Cash session.** 
7. **Operating hours ≠ actual store session.** 
8. **Business date ≠ calendar date.** 
9. **Idle lock ≠ logout.** 
10. **No hardcoded security fallback.** 
11. **No silent financial mutation.** 
12. **No automatic destructive cleanup tanpa policy.** 
13. **Decompose by responsibility, bukan line count.** 
14. **Transaction boundary harus dipertahankan saat decomposition.** 
15. **Setiap phase harus verified sebelum lanjut.**