# FINAL BACKEND REFACTOR ROADMAP — ZiroPOS

> **STATUS: HISTORICAL / SUPERSEDED AS PRIMARY (2026-11-04) — PRESERVED, NOT DELETED**
>
> Dokumen ini pernah menjadi sumber otoritatif untuk urutan phase, prinsip arsitektur, scope, dan checkpoint refactor backend ZiroPOS. Setelah persetujuan pemilik proyek pada 2026-11-04, roadmap v1.2 di `docs/architecture/07_FINAL_BACKEND_REFACTOR_ROADMAP.md` menjadi acuan utama implementasi. Dokumen historis ini dipertahankan untuk audit trail, pelacakan requirement, dan referensi keputusan lama; jangan gunakan urutan phase lamanya sebagai urutan eksekusi aktif.
>
> **Execution protocol:**
>
> `AUDIT → DEPENDENCY MAP → DESIGN → CHECKPOINT APPROVAL → IMPLEMENT → TYPE CHECK / TEST → BUILD → VERIFY → CHECKPOINT`
>
> Prompt eksekusi/AI agent tidak boleh membuat roadmap baru, mengubah urutan phase, atau memperluas prinsip roadmap ini tanpa persetujuan eksplisit.

---

# A. ATURAN BESAR YANG TIDAK BOLEH DILANGGAR

## 1. Backend lama bukan tujuan akhir

Kita **tidak sekadar memperbaiki bug satu per satu**.

Target:

> Mengubah legacy POS backend menjadi fondasi ZiroPOS SaaS yang configurable, multi-tenant, auditable, extensible, dan tidak terkunci pada satu jenis bisnis.

Arsitektur harus mampu berkembang dari UMKM, retail, cafe, restaurant, sampai bisnis yang lebih besar tanpa mengunci domain pada satu model operasional.

---

## 2. Audit → Dependency Map → Design → Execute → Verify

Setiap phase wajib mengikuti:

```text
AUDIT
  ↓
DEPENDENCY MAP
  ↓
CURRENT BEHAVIOR / CONTRACT
  ↓
CONFLICT ANALYSIS
  ↓
DESIGN
  ↓
CHECKPOINT APPROVAL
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

```text
lihat file → langsung edit → build hijau → dianggap selesai
```

Build hijau hanya membuktikan compile/build pada kondisi tersebut.

Build bukan bukti bahwa domain, security, tenant isolation, accounting, lifecycle, atau business behavior sudah benar.

---

## 3. Jangan melakukan big-bang refactor

Setiap phase harus menghasilkan checkpoint yang dapat diverifikasi.

Jika menemukan dependency conflict, contradiction, missing contract, atau behavior yang belum dapat dibuktikan:

> **STOP → laporkan → jangan menebak workaround.**

Jangan melompati phase hanya karena implementasi terlihat sederhana.

---

## 4. Decompose by responsibility

Ini adalah **aturan arsitektur utama**.

```text
File besar
↓
audit responsibility
↓
dependency analysis
↓
domain ownership
↓
transaction analysis
↓
pecah berdasarkan responsibility
```

Bukan:

> "File >500 baris = wajib pecah."

Hindari:

* God Service
* God Controller
* God Component
* God Context
* God Utility

Class kecil juga tidak otomatis lebih baik.

Decomposition hanya dilakukan jika responsibility, dependency, domain ownership, atau transaction boundary memang membenarkannya.

---

## 5. Jangan merusak transaction boundary

Ketika service dipecah, transaction semantics harus tetap benar.

Model konseptual:

```text
Orchestrator
   ↓
Domain/Application Services
   ↓
Repository
```

Bukan berarti setiap sub-service otomatis memiliki transaksi sendiri.

Sebelum decomposition wajib diketahui:

* transaction boundary saat ini
* operasi yang harus atomic
* repository yang terlibat
* rollback semantics
* locking/concurrency semantics
* side effect yang boleh terjadi setelah commit

---

## 6. Backend adalah source of truth

Business state tidak boleh ditentukan oleh frontend.

Frontend boleh:

* menampilkan state
* mengelola UX
* melakukan optimistic/UI behavior jika sesuai
* menyimpan state presentasi

Frontend tidak boleh menjadi authority untuk:

* financial truth
* inventory truth
* permission/security truth
* tenant scope
* shift truth
* store session truth
* payment/refund truth
* audit truth

---

## 7. Frontend bukan security boundary

Security harus ditegakkan backend.

Backend harus memvalidasi:

```text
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

Client-controlled:

* role
* user identity
* storeId
* permission
* financial total
* actor identity

tidak boleh menjadi authority tanpa validasi server-side.

---

## 8. Tenant isolation wajib server-side

Semua operasi tenant-aware harus memiliki tenant/store scope yang eksplisit.

Tidak boleh ada security fallback seperti:

```text
storeId = 1
```

Tenant context tidak boleh diam-diam berubah menjadi tenant default ketika token/context invalid atau tidak tersedia.

Background job dan scheduled task juga wajib memiliki strategi tenant yang eksplisit.

Global operation harus benar-benar didefinisikan sebagai system-level operation dan tidak boleh dianggap aman hanya karena memproses semua store.

---

## 9. Role ≠ Capability ≠ Permission

Pisahkan:

```text
ROLE
CAPABILITY
PERMISSION
USER ASSIGNMENT
```

Makna:

* **Role** = siapa user.
* **Capability** = fitur/domain yang tersedia untuk tenant.
* **Permission** = aksi yang boleh dilakukan.
* **User Assignment** = role/akses yang benar-benar dimiliki user pada scope yang berlaku.

Model:

```text
Platform Roles
      ↓
Tenant Enabled Roles / Capabilities
      ↓
User Assignment
      ↓
Effective Permissions
```

Contoh:

```text
ROLE_CASHIER
+
TABLE_MANAGEMENT capability
+
VIEW_TABLE permission
```

Ketiadaan capability harus dapat membatasi fitur walaupun permission secara konseptual ada.

---

## 10. Lifecycle harus dipisahkan

Jangan menyamakan:

```text
Operating Hours
Store Session
Employee Shift
Cash Session
Business Date
POS Session
```

Masing-masing memiliki lifecycle dan ownership berbeda.

---

## 11. Tidak boleh ada silent financial mutation

Backend tidak boleh melakukan perubahan finansial penting secara diam-diam hanya untuk "membersihkan" state.

Contoh yang dilarang:

```text
shift expired
→ otomatis bayar ACTIVE order
→ actor = admin@gmail.com
→ shift ditutup
```

Perubahan finansial harus memiliki command, actor/system identity yang benar, reason/policy, audit, dan state transition yang dapat dijelaskan.

---

## 12. Tidak boleh automatic destructive cleanup tanpa policy

Scheduled task tidak boleh diam-diam:

* menghapus data
* mengubah historical state
* membayar transaksi
* memindahkan ownership
* menutup sesi
* mengubah financial truth

hanya karena timer habis.

Jika diperlukan, gunakan:

```text
DETECT
→ MARK STALE / ANOMALY
→ REVIEW
→ EXPLICIT ACTION
```

---

## 13. Business date ≠ calendar date

```text
Calendar Date
≠
Business Date
```

Business date harus mengikuti policy store/business.

Contoh bisnis overnight:

```text
Store opens: 10:00
Store closes: 02:00 next calendar day
Business date: mengikuti policy bisnis
```

Jangan menggunakan `LocalDate.now()` sebagai universal business-date authority.

---

## 14. Store session ≠ Employee shift

Store dapat:

* mulai preparing sebelum customer service
* dibuka pada jam berbeda
* diperpanjang karena event
* ditutup sebelum seluruh staff selesai reconciliation

Employee shift adalah actual responsibility period dan dapat overlap jika policy mengizinkan.

---

## 15. Employee shift ≠ Cash session

Employee responsibility dan cash drawer responsibility adalah domain yang dapat berbeda.

Cash session menangani:

* opening cash
* cash in
* cash out
* expense
* expected balance
* actual balance
* variance
* reconciliation

---

# B. MODEL BISNIS TARGET ZiroPOS

ZiroPOS diarahkan menjadi SaaS multi-tenant yang dapat beradaptasi:

```text
Tenant
  ↓
Store / Branch
  ↓
Business Type
  ↓
Plan / Package
  ↓
Enabled Capabilities
  ↓
Roles
  ↓
Permissions
  ↓
UI / UX
```

Penting:

```text
Available Role
≠
Tenant Enabled Role
≠
Assigned User Role
```

Contoh:

### Cafe Basic

```text
OWNER
CASHIER
KITCHEN
```

Capability aktif dapat mencakup POS dasar dan kitchen.

### Cafe Pro

Dapat mengaktifkan:

```text
TABLE_MANAGEMENT
ADVANCED_REPORTING
MULTI_STATION
```

Role/fitur yang tidak digunakan dapat tetap tersedia di platform tetapi berada dalam keadaan tidak aktif/sleeping untuk tenant tersebut.

> **Catatan:** Dev Control Center, subscription/billing, business-type engine, dynamic UI/UX engine, dan package upgrade bukan target implementasi awal. Foundation harus stabil terlebih dahulu.

---

# C. ACCOUNT PROVISIONING & SECURITY TARGET

Provisioning harus menjaga prinsip:

> Creator membuat account tanpa pernah mengetahui credential user yang dibuat.

Flow:

```text
Creator
  ↓
Create Account
  ↓
Invitation
  ↓
Secure One-Time Setup Link
  ↓
Password / PIN Setup
  ↓
Activation
```

Credential tidak dikirim sebagai password/PIN permanen melalui creator.

## Credential separation

```text
Password
≠
PIN
```

Password dan PIN adalah credential type yang berbeda.

## One-time token

Token setup/recovery harus memiliki konsep:

```text
user_id
purpose
token_hash
expires_at
used_at
created_at
```

Secret asli hanya berada pada link/setup flow dan tidak disimpan plaintext sebagai token authority.

Purpose minimal:

```text
ACCOUNT_INVITATION
ACCOUNT_ACTIVATION
PASSWORD_RESET
PIN_SETUP
PIN_RESET
ACCOUNT_RECOVERY
```

## Recovery

### Password

```text
Forgot Password
→ Official ZiroPOS Email
→ One-Time Secure Link
→ Set New Password
→ Token Invalidated
```

### PIN

```text
Forgot PIN
→ Official ZiroPOS Email
→ One-Time Secure Link
→ Set New PIN
→ Token Invalidated
```

Owner/admin-assisted recovery tetap tidak boleh mengekspos raw password/PIN.

Semua recovery sensitif harus dapat diaudit.

---

# D. PHASE ROADMAP

# PHASE 0 — DOMAIN & CONTRACT FREEZE

## Tujuan

Menghentikan penambahan logic baru sebelum struktur domain dan contract jelas.

## Audit

Petakan:

* entity
* repository
* service
* controller
* DTO
* enum
* utility
* scheduled task
* event
* security
* database contract
* configuration
* transaction boundary
* external integration bila ada

## Output wajib

```text
FINAL DOMAIN MAP
FINAL DEPENDENCY MAP
FINAL DELETION MAP
```

Setiap component diberi status:

```text
ACTIVE
MIGRATE
DEPRECATED
DEAD
MISSING
CONFLICT
```

Tambahkan distinction:

```text
MISSING DOMAIN CONCEPT
≠
PROPOSED IMPLEMENTATION
```

Nama class/entity/repository yang muncul pada design adalah **proposal** sampai checkpoint design menguncinya.

## Tidak boleh

* coding business logic
* menghapus legacy
* mengubah API
* mengubah database contract

sebelum map dan checkpoint selesai.

---

# PHASE 1 — TENANT / STORE FOUNDATION

## Target

```text
Tenant
Store
Store Scope
Tenant Isolation
```

## Audit

* `TenantConfig`
* `TenantFilter`
* Hibernate filters
* `storeId`
* repository query scope
* cross-store queries
* background jobs
* scheduled tasks
* store enumeration/system scope
* composite relationship integrity bila relevan

## Perbaikan kritis

Hilangkan:

```text
storeId = 1
```

Fallback security yang menyamarkan invalid/missing tenant context harus dihapus.

Tenant context harus explicit.

Background job harus mempunyai strategi yang dapat dibuktikan:

```text
Per-tenant
atau
Explicit global/system operation
```

## Verification

Minimal:

```text
Store A
Store B
Store C
...
Store 10
```

Verifikasi:

* data isolation
* query scope
* write scope
* scheduled/background scope
* cross-tenant access rejection
* tenant context pada request
* tenant context pada background processing

---

# PHASE 2 — AUTHENTICATION / ACCOUNT PROVISIONING

## Target

```text
Identity
Authentication
Authorization Context
Account Lifecycle
```

## Implement

* login
* password hashing
* access token
* refresh session
* refresh rotation
* refresh token type enforcement
* revocation
* logout
* session revoke

Refresh session harus memiliki server-side lifecycle yang dapat direvoke/dirotasi.

## Account provisioning

```text
Creator
 ↓
Create Account
 ↓
Invitation
 ↓
Setup Link
 ↓
Password/PIN Setup
 ↓
Activation
```

Creator tidak mengetahui credential user.

## Recovery

* password reset
* PIN reset
* account recovery
* invitation resend
* activation expiry
* session revocation

---

# PHASE 3 — RBAC + CAPABILITY ENGINE

Finalize domain:

```text
ROLE
CAPABILITY
PERMISSION
USER ASSIGNMENT
```

## Formula

```text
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

## Contoh

```text
ROLE_CASHIER
+
TABLE_MANAGEMENT capability
+
VIEW_TABLE permission
```

Tidak boleh frontend menjadi security boundary.

> Implementasi persistence seperti `RoleEntity`, `CapabilityEntity`, `PermissionEntity`, atau bentuk lain belum dianggap final hanya karena muncul pada audit/design.

---

# PHASE 4 — STORE SESSION + BUSINESS DATE

Ini adalah refactor besar terhadap legacy store/shift flow.

Pisahkan:

```text
Operating Hours
≠
Store Session
≠
Employee Shift
≠
Business Date
```

## Operating Hours

Planned schedule.

Contoh:

```text
08:00
09:00
10:00
```

setiap store dapat memiliki konfigurasi berbeda.

## Store Session

Actual store operational state.

Lifecycle:

```text
SCHEDULED
→ PREPARING
→ OPEN
→ CLOSING
→ CLOSED
```

Dengan kemungkinan:

```text
OPEN
→ EXTENDED
→ CLOSING
→ CLOSED
```

Store dapat dibuka untuk preparation sebelum customer service.

Store close juga tidak berarti seluruh employee shift harus langsung closed.

## Business Date

Tidak boleh bergantung naif pada:

```text
LocalDate.now()
```

Business date mengikuti policy store/business.

## Event extension

Jika store seharusnya close 23:00 tetapi diperpanjang karena event:

```text
STORE_CLOSING_EXTENDED
```

harus memiliki actor/reason/audit yang sesuai.

---

# PHASE 5 — TERMINAL / POS SESSION / IDLE LOCK

Tambahkan domain:

```text
Terminal
POS Session
```

Flow:

```text
Store
 ↓
Terminal
 ↓
POS Session
 ↓
User
```

## Idle Lock

Frontend:

```text
No Activity
→ Lock UI
```

Backend:

```text
PIN Re-auth
Session Validation
Terminal Binding
Authorization
```

```text
Idle Lock ≠ Logout
```

---

# PHASE 6 — EMPLOYEE SHIFT + CASH SESSION

Ini salah satu phase paling penting.

## Employee Shift

Shift adalah:

> actual responsibility period.

Bukan fixed 12-hour timer.

Contoh:

```text
A: 10:07 → 16:14
B: 15:30 → 23:20
```

Overlap diperbolehkan jika policy mengizinkan.

## Stale shift

Jangan:

```text
12 jam → force close
```

Gunakan:

```text
OPEN
 ↓
STALE
 ↓
REVIEW
 ↓
CLOSE / EXTEND / TRANSFER
```

Stale berarti anomaly/review state, bukan izin untuk melakukan financial mutation otomatis.

## Critical legacy removal

Jangan lagi:

```text
Shift expired
→ pay ACTIVE orders
→ CASH
→ admin@gmail.com
→ close shift
```

Perilaku tersebut harus dihapus/replaced setelah replacement design siap.

Tidak boleh ada silent payment atau fake actor.

## Cash Session

Pisahkan:

```text
Employee Shift
≠
Cash Drawer Session
```

Cash session menangani:

* opening cash
* cash in
* cash out
* expense
* expected balance
* actual balance
* variance
* reconciliation

---

# PHASE 7 — ORDER ENGINE

Refactor order menjadi modular.

Struktur konseptual:

```text
OrderOrchestrator
├── Validation
├── Pricing
├── Inventory
├── Payment
├── Fulfillment
├── Kitchen
└── Audit
```

Domain service decomposition harus mengikuti dependency analysis dan transaction ownership.

## Status dipisah

```text
OrderStatus
PaymentStatus
FulfillmentStatus
KitchenStatus
SyncStatus
```

Jangan menggunakan satu enum status untuk semua lifecycle.

---

# PHASE 8 — ORDER UPDATE + INVENTORY ATOMICITY

## Existing item

Hitung delta quantity.

## New item

Consume inventory.

## Quantity decrease

Restore delta.

## Removed item

Restore inventory + remove order item.

## Replacement

```text
Restore old
→
Consume new
```

Semua perubahan yang harus atomic berada dalam transaction boundary yang benar.

## Idempotency

Database + application harus konsisten.

Unique database constraint bukan satu-satunya design concern; application flow harus menangani race, duplicate request, rollback, dan response semantics.

---

# PHASE 9 — PAYMENT + PRICING + DISCOUNT

Backend menjadi **single source of truth** untuk:

```text
Subtotal
Discount
Tax
Service Charge
Rounding
Grand Total
Payment
```

Frontend hanya reference/presentation.

## Payment lifecycle

```text
REQUESTED
→ PROCESSING
→ COMPLETED
```

atau:

```text
FAILED
CANCELLED
```

Payment domain harus authoritative dan auditable.

> Implementasi persistence bernama `PaymentEntity` atau nama lain belum dianggap final sebelum design checkpoint.

---

# PHASE 10 — REFUND / VOID / EXPENSE

Pisahkan:

```text
Void
Refund
Expense
Cash Adjustment
```

Jangan satu logic menangani semuanya.

## Refund

```text
REQUESTED
→ APPROVED
→ PROCESSING
→ COMPLETED
```

dengan:

* actor
* reason
* amount
* original payment
* audit

Financial reversal harus menjaga inventory/cash/audit semantics sesuai domain.

---

# PHASE 11 — TABLE / RESERVATION

Capability-driven:

```text
TABLE_MANAGEMENT
RESERVATION
```

Domain:

```text
Zone
Table
Reservation
```

Table status:

```text
AVAILABLE
OCCUPIED
RESERVED
CLEANING
OUT_OF_SERVICE
```

Reservation terintegrasi dengan availability dan store scope.

---

# PHASE 12 — KITCHEN / KDS / FULFILLMENT

Backend mendukung:

```text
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

```text
KITCHEN
KDS
MULTI_STATION
CHEF_ASSIGNMENT
QUALITY_CHECK
```

Kitchen tidak boleh dipaksa menjadi universal requirement untuk semua business type.

---

# PHASE 13 — INVENTORY / RECIPE / PROCUREMENT

Inventory bukan hanya quantity.

## Stock Ledger

Event:

```text
SALE
VOID
REFUND
RESTOCK
ADJUSTMENT
TRANSFER
```

Setiap stock movement harus dapat ditelusuri.

## Recipe/BOM

```text
Finished Item
 ↓
Recipe
 ↓
Ingredients
 ↓
Consumption
```

## Procurement

```text
Supplier
 ↓
Purchase Order
 ↓
Receiving
 ↓
Stock IN
```

Database relationship integrity dan canonical ingredient model harus mengikuti DB contract yang sudah dibekukan.

---

# PHASE 14 — AUDIT / DOMAIN EVENTS

Audit harus immutable.

Minimal:

```text
WHO
WHAT
WHEN
STORE
TERMINAL
WHY
```

Context tambahan bila domain membutuhkan:

```text
business_date
entity_id
event_id
correlation/request id
```

## Events minimal

```text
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

```text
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

* endpoint
* request
* response
* error
* authentication
* authorization
* role
* capability
* permission
* tenant context
* lifecycle semantics

Swagger/OpenAPI menjadi contract.

Frontend integration menunggu contract ini stabil.

---

# PHASE 16 — ARCHITECTURE DECOMPOSITION

Phase ini berjalan **lintas semua phase**, tetapi checkpoint final dilakukan di sini.

## Backend audit

* Controller
* Service
* Repository
* DTO
* Entity
* Policy
* Event
* Utility
* Scheduled task
* Configuration

Pecah jika responsibility bercampur.

Contoh candidate:

```text
OrderService
```

dapat menjadi:

```text
OrderCommandService
OrderQueryService
OrderPricingService
OrderInventoryService
OrderPaymentService
OrderFulfillmentService
OrderAuditService
```

**hanya jika dependency analysis, domain ownership, dan transaction boundary membenarkan.**

Tidak ada kewajiban bahwa daftar tersebut harus menjadi bentuk final.

## Frontend

Prinsip sama:

```text
Page
Components
Hooks
State
API
Domain Services
Policies
```

Tidak ada God Component / God Context.

Frontend decomposition dilakukan setelah backend contract stabil dan tidak boleh mendahului foundation backend.

---

# PHASE 17 — TEST & HARDENING

Test:

```text
Tenant isolation
Authentication
Authorization
Capability
Account provisioning
Password setup
PIN setup
Recovery
POS session
Idle lock
Store session
Business date
Employee shift
Cash session
Order
Payment
Pricing
Discount
Refund
Inventory
Reservation
KDS
Concurrency
Idempotency
Audit
```

Tenant/background verification mencakup:

```text
2 stores
5 stores
10 stores
```

Test harus membuktikan bukan hanya happy path, tetapi juga:

* cross-tenant rejection
* stale/anomaly behavior
* concurrent requests
* duplicate requests
* rollback
* invalid authentication
* invalid tenant context
* unauthorized capability
* unauthorized permission
* audit completeness

---

# PHASE 18 — FRONTEND INTEGRATION

**Baru setelah backend contract stabil.**

Frontend mock tetap boleh dipakai sebagai reference UI/scaffolding.

Data/business truth diganti:

```text
Mock
 ↓
API
 ↓
Backend
 ↓
Database
```

Frontend tidak lagi menjadi tempat business truth.

Integration harus dilakukan domain-by-domain, bukan big-bang.

---

# E. FINAL DOMAIN PRINCIPLES

Target domain separation:

```text
Identity
Authentication
Authorization Context

Tenant
Store
Store Scope

Business Type
Plan
Capability

Role
Permission
User Assignment

Store Operating Hours
Store Session
Business Date

Terminal
POS Session
Idle Lock

Employee Shift
Cash Session

Order
Pricing
Payment
Refund
Void
Expense
Cash Adjustment

Table
Zone
Reservation

Kitchen
Station
Preparation
Quality Check
Fulfillment

Inventory
Stock Ledger
Recipe/BOM
Supplier
Purchase Order
Receiving

Audit
Domain Events
```

Nama class/entity yang tepat tetap ditentukan melalui dependency/design checkpoint, bukan dipaksakan dari daftar konseptual ini.

---

# F. DATABASE CONTRACT

Database adalah contract penting dan backend harus mengikuti schema authority yang telah dibekukan.

Current schema authority:

```text
db/schema.sql
```

Prinsip:

* `spring.jpa.hibernate.ddl-auto=validate`
* PK `BIGINT UNSIGNED AUTO_INCREMENT` sesuai schema
* FK ID harus memiliki type/sign yang kompatibel
* `store_id` tenant-aware menggunakan `BIGINT UNSIGNED`
* soft delete menggunakan `deleted_at`
* application timestamps menggunakan BIGINT sesuai contract
* money/quantity menggunakan `DECIMAL(19,4)` sesuai contract
* idempotency uniqueness menggunakan `(store_id, idempotency_key)`
* user email uniqueness menggunakan `(store_id, email)`
* tenant-aware/business indexes wajib tersedia sesuai kebutuhan
* FK indexes wajib
* duplicate/redundant indexes dilarang
* constraint naming harus predictable
* recipe ingredient canonical relationship menggunakan `ingredient_id`
* `ingredient_item_id` diperlakukan sebagai legacy/deprecated sampai migration decision resmi
* cross-tenant integrity harus dijaga melalui database constraints/relationships bila memungkinkan dan application tenant scope

Jangan mengubah DB schema hanya untuk membuat kode compile tanpa audit/design checkpoint.

---

# G. CHECKPOINT GOVERNANCE

Setiap phase wajib melaporkan:

## 1. Current Architecture Findings

Apa yang benar-benar ditemukan.

## 2. Roadmap Alignment

Bagian roadmap mana yang sedang dikerjakan.

## 3. Dependency Map

Dependency aktual dan dampaknya.

## 4. Current Behavior / Contract

Behavior atau contract yang benar-benar terbukti dari repository/runtime.

## 5. Conflicts

Semua contradiction, missing dependency, security concern, atau behavior yang tidak sesuai.

## 6. Design

Design yang diusulkan untuk menyelesaikan conflict.

Proposal harus dibedakan dari keputusan final.

## 7. Files Affected

File yang benar-benar terdampak.

## 8. Migration / Deletion Map

Apa yang akan dimigrasikan, deprecated, atau dihapus.

## 9. Implementation

Hanya jika checkpoint design sudah disetujui.

## 10. Verification Results

Pisahkan:

```text
VERIFIED
PARTIALLY VERIFIED
UNVERIFIED
INFERRED
```

Jangan pernah mengklaim runtime evidence tanpa runtime evidence.

## 11. Remaining Risks

Risiko yang belum ditutup.

## 12. Final Checkpoint

Nyatakan:

```text
READY
atau
BLOCKED
```

berdasarkan evidence.

---

# H. STOP CONDITIONS

Refactor wajib berhenti jika:

1. Dependency conflict belum terselesaikan.
2. Contract tidak konsisten.
3. Tenant isolation belum dapat dibuktikan.
4. Transaction semantics belum jelas.
5. Database contract bertentangan dengan implementation.
6. Security boundary masih bergantung pada client.
7. Lifecycle domain belum jelas.
8. Design membutuhkan perubahan roadmap.
9. Ada kebutuhan membuat workaround yang tidak didukung dependency map.
10. Verification tidak dapat dilakukan untuk claim yang menjadi syarat checkpoint.

Jika salah satu terjadi:

```text
STOP
→ REPORT
→ WAIT FOR DECISION
```

Jangan membuat workaround diam-diam.

---

# I. ARCHITECTURE DECISION RULE

Roadmap ini adalah authority untuk:

* phase order
* architectural principles
* domain direction
* scope boundaries
* checkpoint discipline

Repository adalah authority untuk:

* current implementation
* current dependencies
* current behavior
* current contracts

Database schema authority adalah:

```text
db/schema.sql
```

Jika repository dan roadmap terlihat bertentangan:

```text
STOP
→ IDENTIFY CONFLICT
→ REPORT
→ DO NOT SILENTLY CHANGE ROADMAP
```

Jika audit menemukan implementasi yang lebih spesifik daripada roadmap:

```text
Classify as:
CURRENT IMPLEMENTATION
atau
PROPOSED DESIGN
```

Jangan menganggap proposal sebagai keputusan final.

---

# J. FINAL ARCHITECTURE RULES — LOCKED

15 aturan final:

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

---

# K. LOCK STATUS

```text
ROADMAP STATUS: LOCKED

PHASE ORDER: LOCKED
ARCHITECTURE PRINCIPLES: LOCKED
DOMAIN DIRECTION: LOCKED
CHECKPOINT GOVERNANCE: LOCKED
```

Perubahan terhadap roadmap hanya boleh dilakukan melalui persetujuan eksplisit.

Execution agents harus membaca dokumen ini terlebih dahulu dan memperlakukannya sebagai:

> **PRIMARY ARCHITECTURE AUTHORITY**
