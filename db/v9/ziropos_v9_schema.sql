-- =====================================================================
-- ZiroPOS v9 — Skema target (MySQL 8.4)
-- Database baru. Jalankan pada database KOSONG. Tidak ada DROP.
--
-- Prinsip:
--  * Identitas pengguna global (tbl_users), akses per toko lewat membership.
--  * Setiap tabel tenant-scoped memakai store_id NOT NULL.
--  * Relasi lintas tabel tenant memakai composite FK (store_id, ref_id)
--    sehingga database menolak referensi ke toko lain.
--  * external_id = UUID v4 (VARCHAR(36)), unik per tabel, dibuat aplikasi.
--  * Waktu = epoch milidetik UTC (BIGINT). business_date = DATE terpisah.
--  * Soft delete: deleted_at BIGINT, 0 = aktif.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS ziropos_v9
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE ziropos_v9;

-- 1. Tenant dan Toko
CREATE TABLE tbl_tenants (
                             id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                             external_id      VARCHAR(36)     NOT NULL,
                             name             VARCHAR(255)    NOT NULL,
                             business_segment ENUM('CAFE','RESTAURANT','RETAIL','OTHER') NOT NULL,
                             size_tier        ENUM('UMKM','MENENGAH','ELIT')            NOT NULL,
                             plan_code        VARCHAR(32)     NOT NULL DEFAULT 'BASIC',
                             status           ENUM('ACTIVE','SUSPENDED','CLOSED')       NOT NULL DEFAULT 'ACTIVE',
                             created_at       BIGINT          NULL,
                             updated_at       BIGINT          NULL,
                             deleted_at       BIGINT          NOT NULL DEFAULT 0,
                             PRIMARY KEY (id),
                             UNIQUE KEY uk_tenants_external_id (external_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_stores (
                            id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                            external_id  VARCHAR(36)     NOT NULL,
                            tenant_id    BIGINT UNSIGNED NOT NULL,
                            name         VARCHAR(255)    NOT NULL,
                            phone        VARCHAR(32)     NULL,
                            address      TEXT            NULL,
                            created_at   BIGINT          NULL,
                            updated_at   BIGINT          NULL,
                            deleted_at   BIGINT          NOT NULL DEFAULT 0,
                            PRIMARY KEY (id),
                            UNIQUE KEY uk_stores_external_id (external_id),
                            KEY idx_stores_tenant (tenant_id),
                            CONSTRAINT fk_stores_tenant FOREIGN KEY (tenant_id) REFERENCES tbl_tenants (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2. Identitas global dan membership
CREATE TABLE tbl_users (
                           id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                           external_id         VARCHAR(36)     NOT NULL,
                           email               VARCHAR(320)    NOT NULL,
                           password_hash       VARCHAR(255)    NOT NULL,
                           full_name           VARCHAR(255)    NOT NULL,
                           phone               VARCHAR(32)     NULL,
                           status              ENUM('ACTIVE','SUSPENDED','DISABLED') NOT NULL DEFAULT 'ACTIVE',
                           email_verified_at   BIGINT          NULL,
                           password_changed_at BIGINT          NULL,
                           last_login_at       BIGINT          NULL,
                           failed_login_count  INT             NOT NULL DEFAULT 0,
                           locked_until        BIGINT          NULL,
                           created_at          BIGINT          NULL,
                           updated_at          BIGINT          NULL,
                           deleted_at          BIGINT          NOT NULL DEFAULT 0,
                           PRIMARY KEY (id),
                           UNIQUE KEY uk_users_external_id (external_id),
                           UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_store_memberships (
                                       id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                       external_id         VARCHAR(36)     NOT NULL,
                                       store_id            BIGINT UNSIGNED NOT NULL,
                                       user_id             BIGINT UNSIGNED NOT NULL,
                                       role                VARCHAR(32)     NOT NULL,
                                       status              ENUM('ACTIVE','SUSPENDED','REVOKED') NOT NULL DEFAULT 'ACTIVE',
                                       pin_hash            VARCHAR(255)    NULL,
                                       pin_attempts        INT             NOT NULL DEFAULT 0,
                                       pin_locked_until    BIGINT          NULL,
                                       granted_by_user_id  BIGINT UNSIGNED NULL,
                                       created_at          BIGINT          NULL,
                                       updated_at          BIGINT          NULL,
                                       deleted_at          BIGINT          NOT NULL DEFAULT 0,
                                       PRIMARY KEY (id),
                                       UNIQUE KEY uk_memberships_external_id (external_id),
                                       UNIQUE KEY uk_memberships_store_user (store_id, user_id),
                                       UNIQUE KEY uk_memberships_store_id (store_id, id),
                                       KEY idx_memberships_user (user_id),
                                       CONSTRAINT ck_memberships_role CHECK (role IN ('ROLE_OWNER','ROLE_ADMIN','ROLE_SUPERVISOR','ROLE_KASIR','ROLE_WAITER','ROLE_KITCHEN')),
                                       CONSTRAINT fk_memberships_store FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                                       CONSTRAINT fk_memberships_user  FOREIGN KEY (user_id)  REFERENCES tbl_users (id),
                                       CONSTRAINT fk_memberships_granted_by FOREIGN KEY (granted_by_user_id) REFERENCES tbl_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_account_tokens (
                                    id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                    external_id        VARCHAR(36)     NOT NULL,
                                    user_id            BIGINT UNSIGNED NOT NULL,
                                    store_id           BIGINT UNSIGNED NULL,
                                    purpose            ENUM('PASSWORD_RESET','EMAIL_VERIFICATION','INVITATION') NOT NULL,
                                    token_hash         CHAR(64)        NOT NULL,
                                    issued_by_user_id  BIGINT UNSIGNED NULL,
                                    issued_by_role     VARCHAR(32)     NULL,
                                    created_at         BIGINT          NOT NULL,
                                    expires_at         BIGINT          NOT NULL,
                                    used_at            BIGINT          NULL,
                                    revoked_at         BIGINT          NULL,
                                    PRIMARY KEY (id),
                                    UNIQUE KEY uk_account_tokens_external_id (external_id),
                                    UNIQUE KEY uk_account_tokens_hash (token_hash),
                                    KEY idx_account_tokens_user_purpose (user_id, purpose),
                                    CONSTRAINT fk_account_tokens_user   FOREIGN KEY (user_id)           REFERENCES tbl_users (id),
                                    CONSTRAINT fk_account_tokens_store  FOREIGN KEY (store_id)          REFERENCES tbl_stores (id),
                                    CONSTRAINT fk_account_tokens_issuer FOREIGN KEY (issued_by_user_id) REFERENCES tbl_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 3. Kebijakan per toko
CREATE TABLE tbl_store_policies (
                                    id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                    store_id           BIGINT UNSIGNED NOT NULL,
                                    policy_key         VARCHAR(64)     NOT NULL,
                                    policy_value       JSON            NOT NULL,
                                    updated_by_user_id BIGINT UNSIGNED NULL,
                                    created_at         BIGINT          NULL,
                                    updated_at         BIGINT          NULL,
                                    PRIMARY KEY (id),
                                    UNIQUE KEY uk_store_policies_store_key (store_id, policy_key),
                                    CONSTRAINT fk_store_policies_store FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                                    CONSTRAINT fk_store_policies_user  FOREIGN KEY (updated_by_user_id) REFERENCES tbl_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 4. Pengaturan per toko
CREATE TABLE tbl_settings (
                              id                      BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                              store_id                BIGINT UNSIGNED NOT NULL,
                              store_name              VARCHAR(255)    NULL,
                              currency_symbol         VARCHAR(10)     NULL,
                              tax_rate                DECIMAL(5,2)    NULL,
                              service_rate            DECIMAL(5,2)    NULL,
                              default_float_amount    DECIMAL(19,4)   NULL,
                              day_close_hour          TIME(6)         NULL,
                              created_at              BIGINT          NULL,
                              updated_at              BIGINT          NULL,
                              PRIMARY KEY (id),
                              UNIQUE KEY uk_settings_store (store_id),
                              CONSTRAINT fk_settings_store FOREIGN KEY (store_id) REFERENCES tbl_stores (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 5. Katalog
CREATE TABLE tbl_category (
                              id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                              external_id  VARCHAR(36)     NOT NULL,
                              store_id     BIGINT UNSIGNED NOT NULL,
                              name         VARCHAR(255)    NOT NULL,
                              description  TEXT            NULL,
                              bg_color     VARCHAR(255)    NULL,
                              img_url      VARCHAR(255)    NULL,
                              created_at   BIGINT          NULL,
                              updated_at   BIGINT          NULL,
                              deleted_at   BIGINT          NOT NULL DEFAULT 0,
                              PRIMARY KEY (id),
                              UNIQUE KEY uk_category_external_id (external_id),
                              UNIQUE KEY uk_category_store_id (store_id, id),
                              CONSTRAINT fk_category_store FOREIGN KEY (store_id) REFERENCES tbl_stores (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_items (
                           id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                           external_id  VARCHAR(36)     NOT NULL,
                           store_id     BIGINT UNSIGNED NOT NULL,
                           category_id  BIGINT UNSIGNED NOT NULL,
                           sku          VARCHAR(255)    NULL,
                           barcode      VARCHAR(255)    NULL,
                           name         VARCHAR(255)    NOT NULL,
                           description  TEXT            NULL,
                           price        DECIMAL(19,4)   NOT NULL,
                           cost         DECIMAL(19,4)   NULL,
                           stock        DECIMAL(19,4)   NULL,
                           img_url      VARCHAR(255)    NULL,
                           version      BIGINT          NULL,
                           created_at   BIGINT          NULL,
                           updated_at   BIGINT          NULL,
                           deleted_at   BIGINT          NULL,
                           PRIMARY KEY (id),
                           UNIQUE KEY uk_items_external_id (external_id),
                           UNIQUE KEY uk_items_store_id (store_id, id),
                           KEY idx_items_store_category (store_id, category_id),
                           CONSTRAINT ck_items_price_nonneg CHECK (price >= 0),
                           CONSTRAINT fk_items_store    FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                           CONSTRAINT fk_items_category FOREIGN KEY (store_id, category_id) REFERENCES tbl_category (store_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 6. Shift kasir (satu shift OPEN per membership per toko)
CREATE TABLE tbl_shifts (
                            id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                            external_id           VARCHAR(36)     NOT NULL,
                            store_id              BIGINT UNSIGNED NOT NULL,
                            user_id               BIGINT UNSIGNED NOT NULL,
                            opened_by             BIGINT UNSIGNED NOT NULL,
                            closed_by             BIGINT UNSIGNED NULL,
                            business_date         DATE            NOT NULL,
                            status                ENUM('OPEN','CLOSED') NOT NULL,
                            opening_balance       DECIMAL(19,4)   NULL DEFAULT 0,
                            total_sales           DECIMAL(19,4)   NULL DEFAULT 0,
                            total_sales_cash      DECIMAL(19,4)   NULL DEFAULT 0,
                            total_sales_non_cash  DECIMAL(19,4)   NULL DEFAULT 0,
                            total_expenses        DECIMAL(19,4)   NULL DEFAULT 0,
                            expected_balance      DECIMAL(19,4)   NULL DEFAULT 0,
                            actual_balance        DECIMAL(19,4)   NULL,
                            variance              DECIMAL(19,4)   NULL,
                            start_time            BIGINT          NULL,
                            end_time              BIGINT          NULL,
                            open_user_id          BIGINT UNSIGNED GENERATED ALWAYS AS
                          (CASE WHEN status = 'OPEN' AND deleted_at = 0 THEN user_id ELSE NULL END) STORED,
                            created_at            BIGINT          NULL,
                            updated_at            BIGINT          NULL,
                            deleted_at            BIGINT          NOT NULL DEFAULT 0,
                            PRIMARY KEY (id),
                            UNIQUE KEY uk_shifts_external_id (external_id),
                            UNIQUE KEY uk_shifts_store_id (store_id, id),
                            UNIQUE KEY uk_shifts_one_open_per_member (store_id, open_user_id),
                            KEY idx_shifts_store_date (store_id, business_date),
                            CONSTRAINT fk_shifts_store     FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                            CONSTRAINT fk_shifts_user      FOREIGN KEY (store_id, user_id)   REFERENCES tbl_store_memberships (store_id, user_id),
                            CONSTRAINT fk_shifts_opened_by FOREIGN KEY (store_id, opened_by) REFERENCES tbl_store_memberships (store_id, user_id),
                            CONSTRAINT fk_shifts_closed_by FOREIGN KEY (store_id, closed_by) REFERENCES tbl_store_memberships (store_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 7. Penomoran nota per toko per hari
CREATE TABLE tbl_order_counters (
                                    store_id       BIGINT UNSIGNED NOT NULL,
                                    business_date  DATE            NOT NULL,
                                    last_seq       INT UNSIGNED    NOT NULL DEFAULT 0,
                                    PRIMARY KEY (store_id, business_date),
                                    CONSTRAINT fk_order_counters_store FOREIGN KEY (store_id) REFERENCES tbl_stores (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 8. Transaksi
CREATE TABLE tbl_orders (
                            id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                            external_id           VARCHAR(36)     NOT NULL,
                            store_id              BIGINT UNSIGNED NOT NULL,
                            shift_id              BIGINT UNSIGNED NOT NULL,
                            business_date         DATE            NOT NULL,
                            order_number          VARCHAR(64)     NOT NULL,
                            idempotency_key       VARCHAR(255)    NULL,
                            customer_name         VARCHAR(255)    NULL,
                            table_number          VARCHAR(255)    NULL,
                            sub_total             DECIMAL(19,4)   NULL,
                            discount_amount       DECIMAL(19,4)   NULL,
                            service_amount        DECIMAL(19,4)   NULL,
                            tax_amount            DECIMAL(19,4)   NULL,
                            rounding_amount       DECIMAL(19,4)   NULL,
                            total_amount          DECIMAL(19,4)   NOT NULL,
                            order_status          ENUM('ACTIVE','CANCELLED','COMPLETED','VOID') NOT NULL,
                            payment_status        ENUM('PAID','PARTIAL','REFUNDED','UNPAID')    NULL,
                            payment_method        VARCHAR(32)     NULL,
                            fulfillment_status    ENUM('OPEN','PREPARING','READY','SERVED','COMPLETED') NULL,
                            created_by            BIGINT UNSIGNED NULL,
                            void_by               BIGINT UNSIGNED NULL,
                            void_at               BIGINT          NULL,
                            void_reason           VARCHAR(255)    NULL,
                            receipt_snapshot_json JSON            NULL,
                            version               BIGINT          NULL,
                            created_at            BIGINT          NULL,
                            updated_at            BIGINT          NULL,
                            deleted_at            BIGINT          NOT NULL DEFAULT 0,
                            PRIMARY KEY (id),
                            UNIQUE KEY uk_orders_external_id (external_id),
                            UNIQUE KEY uk_orders_store_id (store_id, id),
                            UNIQUE KEY uk_orders_store_number (store_id, order_number),
                            UNIQUE KEY uk_orders_store_idempotency (store_id, idempotency_key),
                            KEY idx_orders_shift (store_id, shift_id),
                            KEY idx_orders_store_date (store_id, business_date),
                            CONSTRAINT ck_orders_total_nonneg CHECK (total_amount >= 0),
                            CONSTRAINT fk_orders_store   FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                            CONSTRAINT fk_orders_shift   FOREIGN KEY (store_id, shift_id)   REFERENCES tbl_shifts (store_id, id),
                            CONSTRAINT fk_orders_created FOREIGN KEY (store_id, created_by) REFERENCES tbl_store_memberships (store_id, user_id),
                            CONSTRAINT fk_orders_void_by FOREIGN KEY (store_id, void_by)    REFERENCES tbl_store_memberships (store_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_order_items (
                                 id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                 store_id              BIGINT UNSIGNED NOT NULL,
                                 order_id              BIGINT UNSIGNED NOT NULL,
                                 item_id               BIGINT UNSIGNED NOT NULL,
                                 item_name_snapshot    VARCHAR(255)    NOT NULL,
                                 station_name          VARCHAR(255)    NULL,
                                 quantity              DECIMAL(19,4)   NOT NULL,
                                 base_price            DECIMAL(19,4)   NOT NULL,
                                 final_price           DECIMAL(19,4)   NOT NULL,
                                 cost_snapshot         DECIMAL(19,4)   NOT NULL,
                                 discount_snapshot     DECIMAL(19,4)   NULL,
                                 service_snapshot      DECIMAL(19,4)   NULL,
                                 tax_snapshot          DECIMAL(19,4)   NULL,
                                 sub_total             DECIMAL(19,4)   NOT NULL,
                                 modifier_snapshot     JSON            NULL,
                                 notes                 TEXT            NULL,
                                 kitchen_status        ENUM('OPEN','PREPARING','READY','SERVED','VOID') NULL,
                                 is_void               BIT(1)          NULL,
                                 void_reason           TEXT            NULL,
                                 created_at            BIGINT          NULL,
                                 updated_at            BIGINT          NULL,
                                 PRIMARY KEY (id),
                                 KEY idx_order_items_order (store_id, order_id),
                                 CONSTRAINT ck_order_items_qty_positive CHECK (quantity > 0),
                                 CONSTRAINT fk_order_items_store FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                                 CONSTRAINT fk_order_items_order FOREIGN KEY (store_id, order_id) REFERENCES tbl_orders (store_id, id),
                                 CONSTRAINT fk_order_items_item  FOREIGN KEY (store_id, item_id)  REFERENCES tbl_items (store_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_expenses (
                              id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                              store_id     BIGINT UNSIGNED NOT NULL,
                              shift_id     BIGINT UNSIGNED NOT NULL,
                              user_id      BIGINT UNSIGNED NOT NULL,
                              description  VARCHAR(255)    NULL,
                              amount       DECIMAL(19,4)   NOT NULL,
                              created_at   BIGINT          NULL,
                              updated_at   BIGINT          NULL,
                              deleted_at   BIGINT          NOT NULL DEFAULT 0,
                              PRIMARY KEY (id),
                              UNIQUE KEY uk_expenses_store_id (store_id, id),
                              KEY idx_expenses_shift (store_id, shift_id),
                              CONSTRAINT ck_expenses_amount_positive CHECK (amount > 0),
                              CONSTRAINT fk_expenses_store FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                              CONSTRAINT fk_expenses_shift FOREIGN KEY (store_id, shift_id) REFERENCES tbl_shifts (store_id, id),
                              CONSTRAINT fk_expenses_user  FOREIGN KEY (store_id, user_id)  REFERENCES tbl_store_memberships (store_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_stock_ledger (
                                  id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                  store_id          BIGINT UNSIGNED NOT NULL,
                                  item_id           BIGINT UNSIGNED NOT NULL,
                                  transaction_type  ENUM('ADJUSTMENT','IN','OUT','WASTE') NOT NULL,
                                  quantity_change   DECIMAL(19,4)   NOT NULL,
                                  balance_before    DECIMAL(19,4)   NOT NULL,
                                  balance_after     DECIMAL(19,4)   NOT NULL,
                                  reference_no      VARCHAR(255)    NULL,
                                  notes             TEXT            NULL,
                                  created_by        BIGINT UNSIGNED NULL,
                                  created_at        BIGINT          NULL,
                                  PRIMARY KEY (id),
                                  KEY idx_stock_ledger_item (store_id, item_id),
                                  CONSTRAINT fk_stock_ledger_store   FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                                  CONSTRAINT fk_stock_ledger_item    FOREIGN KEY (store_id, item_id) REFERENCES tbl_items (store_id, id),
                                  CONSTRAINT fk_stock_ledger_created FOREIGN KEY (store_id, created_by) REFERENCES tbl_store_memberships (store_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_recipes (
                             id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                             store_id            BIGINT UNSIGNED NOT NULL,
                             item_id             BIGINT UNSIGNED NOT NULL,
                             ingredient_item_id  BIGINT UNSIGNED NOT NULL,
                             quantity_required   DECIMAL(19,4)   NOT NULL,
                             unit                VARCHAR(20)     NULL,
                             created_at          BIGINT          NULL,
                             updated_at          BIGINT          NULL,
                             PRIMARY KEY (id),
                             UNIQUE KEY uk_recipes_store_pair (store_id, item_id, ingredient_item_id),
                             CONSTRAINT ck_recipes_qty_positive CHECK (quantity_required > 0),
                             CONSTRAINT fk_recipes_store      FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                             CONSTRAINT fk_recipes_item       FOREIGN KEY (store_id, item_id)            REFERENCES tbl_items (store_id, id),
                             CONSTRAINT fk_recipes_ingredient FOREIGN KEY (store_id, ingredient_item_id) REFERENCES tbl_items (store_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 9. Approval untuk tindakan sensitif
CREATE TABLE tbl_approvals (
                               id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                               external_id       VARCHAR(36)     NOT NULL,
                               store_id          BIGINT UNSIGNED NOT NULL,
                               action_type       ENUM('VOID_PAID_ORDER','REFUND','DISCOUNT_OVERRIDE','ORDER_CORRECTION') NOT NULL,
                               target_type       VARCHAR(32)     NOT NULL,
                               target_id         BIGINT UNSIGNED NOT NULL,
                               payload_hash      CHAR(64)        NOT NULL,
                               requested_by      BIGINT UNSIGNED NOT NULL,
                               approver_user_id  BIGINT UNSIGNED NULL,
                               status            ENUM('PENDING','APPROVED','REJECTED','CONSUMED','EXPIRED') NOT NULL,
                               reason            VARCHAR(500)    NULL,
                               created_at        BIGINT          NOT NULL,
                               decided_at        BIGINT          NULL,
                               expires_at        BIGINT          NOT NULL,
                               consumed_at       BIGINT          NULL,
                               PRIMARY KEY (id),
                               UNIQUE KEY uk_approvals_external_id (external_id),
                               KEY idx_approvals_store_status (store_id, status),
                               CONSTRAINT fk_approvals_store     FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                               CONSTRAINT fk_approvals_requested FOREIGN KEY (store_id, requested_by)     REFERENCES tbl_store_memberships (store_id, user_id),
                               CONSTRAINT fk_approvals_approver  FOREIGN KEY (store_id, approver_user_id) REFERENCES tbl_store_memberships (store_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 10. Audit log
CREATE TABLE tbl_audit_logs (
                                id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                external_id   VARCHAR(36)     NOT NULL,
                                store_id      BIGINT UNSIGNED NOT NULL,
                                user_id       BIGINT UNSIGNED NULL,
                                action_type   VARCHAR(64)     NOT NULL,
                                severity      ENUM('LOW','MEDIUM','HIGH','CRITICAL') NULL,
                                target_name   VARCHAR(255)    NULL,
                                details       TEXT            NULL,
                                before_data   JSON            NULL,
                                after_data    JSON            NULL,
                                ip_address    VARCHAR(64)     NULL,
                                device_info   TEXT            NULL,
                                terminal_id   VARCHAR(255)    NULL,
                                created_at    BIGINT          NULL,
                                PRIMARY KEY (id),
                                UNIQUE KEY uk_audit_logs_external_id (external_id),
                                KEY idx_audit_logs_store_time (store_id, created_at),
                                CONSTRAINT fk_audit_logs_store FOREIGN KEY (store_id) REFERENCES tbl_stores (id),
                                CONSTRAINT fk_audit_logs_user  FOREIGN KEY (user_id)  REFERENCES tbl_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
-- 11. Role internal platform, permission, audit platform, sesi

CREATE TABLE tbl_platform_memberships (
                                          id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                          external_id         VARCHAR(36)     NOT NULL,
                                          user_id             BIGINT UNSIGNED NOT NULL,
                                          platform_role       VARCHAR(32)     NOT NULL,
                                          granted_by_user_id  BIGINT UNSIGNED NULL,
                                          granted_at          BIGINT          NOT NULL,
                                          revoked_by_user_id  BIGINT UNSIGNED NULL,
                                          revoked_at          BIGINT          NULL,
                                          active_flag         TINYINT GENERATED ALWAYS AS
                                              (CASE WHEN revoked_at IS NULL THEN 1 ELSE NULL END) STORED,
                                          PRIMARY KEY (id),
                                          UNIQUE KEY uk_platform_memberships_external_id (external_id),
                                          UNIQUE KEY uk_platform_memberships_active (user_id, platform_role, active_flag),
                                          KEY idx_platform_memberships_user (user_id),
                                          CONSTRAINT ck_platform_memberships_role
                                              CHECK (platform_role IN ('MANAGEMENT','CUSTOMER_SUCCESS','BILLING','ENGINEERING')),
                                          CONSTRAINT ck_platform_memberships_no_self_grant
                                              CHECK (granted_by_user_id IS NULL OR granted_by_user_id <> user_id),
                                          CONSTRAINT ck_platform_memberships_no_self_revoke
                                              CHECK (revoked_by_user_id IS NULL OR revoked_by_user_id <> user_id),
                                          CONSTRAINT ck_platform_memberships_revoke_pair
                                              CHECK ((revoked_at IS NULL AND revoked_by_user_id IS NULL)
                                                  OR (revoked_at IS NOT NULL AND revoked_by_user_id IS NOT NULL)),
                                          CONSTRAINT fk_platform_memberships_user
                                              FOREIGN KEY (user_id) REFERENCES tbl_users (id),
                                          CONSTRAINT fk_platform_memberships_granted_by
                                              FOREIGN KEY (granted_by_user_id) REFERENCES tbl_users (id),
                                          CONSTRAINT fk_platform_memberships_revoked_by
                                              FOREIGN KEY (revoked_by_user_id) REFERENCES tbl_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_platform_permissions (
                                          code         VARCHAR(64)  NOT NULL,
                                          description  VARCHAR(255) NOT NULL,
                                          PRIMARY KEY (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_platform_membership_permissions (
                                                     platform_membership_id  BIGINT UNSIGNED NOT NULL,
                                                     permission_code         VARCHAR(64)     NOT NULL,
                                                     granted_by_user_id      BIGINT UNSIGNED NULL,
                                                     granted_at              BIGINT          NOT NULL,
                                                     PRIMARY KEY (platform_membership_id, permission_code),
                                                     CONSTRAINT fk_pmp_membership
                                                         FOREIGN KEY (platform_membership_id) REFERENCES tbl_platform_memberships (id),
                                                     CONSTRAINT fk_pmp_permission
                                                         FOREIGN KEY (permission_code) REFERENCES tbl_platform_permissions (code),
                                                     CONSTRAINT fk_pmp_granted_by
                                                         FOREIGN KEY (granted_by_user_id) REFERENCES tbl_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO tbl_platform_permissions (code, description) VALUES
                                                             ('tenants.read',               'Melihat daftar dan detail tenant'),
                                                             ('tenants.manage_status',      'Mengubah status tenant (aktif, ditangguhkan, ditutup)'),
                                                             ('plans.manage',               'Mengelola paket layanan'),
                                                             ('subscriptions.read',         'Melihat status langganan'),
                                                             ('subscriptions.manage',       'Mengubah langganan tenant'),
                                                             ('invoices.read',              'Melihat invoice dan riwayat pembayaran layanan'),
                                                             ('billing.reconcile',          'Menjalankan rekonsiliasi pembayaran layanan'),
                                                             ('support.tickets.manage',     'Menangani tiket bantuan pelanggan'),
                                                             ('support.account_reset.issue','Menerbitkan tautan reset akun untuk pemilik akun'),
                                                             ('diagnostics.read',           'Melihat diagnostik dan monitoring platform'),
                                                             ('platform_members.manage',    'Memberi dan mencabut role internal platform'),
                                                             ('platform_audit.read',        'Melihat audit log platform');

CREATE TABLE tbl_platform_audit_logs (
                                         id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                         external_id     VARCHAR(36)     NOT NULL,
                                         actor_user_id   BIGINT UNSIGNED NULL,
                                         action_type     VARCHAR(64)     NOT NULL,
                                         target_user_id  BIGINT UNSIGNED NULL,
                                         target_ref      VARCHAR(64)     NULL,
                                         details         JSON            NULL,
                                         ip_address      VARCHAR(64)     NULL,
                                         user_agent      VARCHAR(255)    NULL,
                                         created_at      BIGINT          NOT NULL,
                                         PRIMARY KEY (id),
                                         UNIQUE KEY uk_platform_audit_external_id (external_id),
                                         KEY idx_platform_audit_actor (actor_user_id, created_at),
                                         KEY idx_platform_audit_target (target_user_id, created_at),
                                         CONSTRAINT fk_platform_audit_actor  FOREIGN KEY (actor_user_id)  REFERENCES tbl_users (id),
                                         CONSTRAINT fk_platform_audit_target FOREIGN KEY (target_user_id) REFERENCES tbl_users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TRIGGER trg_platform_audit_no_update
    BEFORE UPDATE ON tbl_platform_audit_logs FOR EACH ROW
    SIGNAL SQLSTATE '45000'
  SET MESSAGE_TEXT = 'tbl_platform_audit_logs is append-only (UPDATE not allowed)';

CREATE TRIGGER trg_platform_audit_no_delete
    BEFORE DELETE ON tbl_platform_audit_logs FOR EACH ROW
    SIGNAL SQLSTATE '45000'
  SET MESSAGE_TEXT = 'tbl_platform_audit_logs is append-only (DELETE not allowed)';

CREATE TABLE tbl_auth_sessions (
                                   id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                   external_id           VARCHAR(36)     NOT NULL,
                                   user_id               BIGINT UNSIGNED NOT NULL,
                                   scope                 ENUM('STORE','PLATFORM') NOT NULL,
                                   store_id              BIGINT UNSIGNED NULL,
                                   created_at            BIGINT          NOT NULL,
                                   last_seen_at          BIGINT          NOT NULL,
                                   idle_expires_at       BIGINT          NOT NULL,
                                   absolute_expires_at   BIGINT          NOT NULL,
                                   revoked_at            BIGINT          NULL,
                                   revoked_reason        ENUM('LOGOUT','REUSE_DETECTED','ADMIN_REVOKED','PASSWORD_CHANGED',
                             'MEMBERSHIP_REVOKED','EXPIRED') NULL,
                                   device_info           VARCHAR(255)    NULL,
                                   ip_address            VARCHAR(64)     NULL,
                                   PRIMARY KEY (id),
                                   UNIQUE KEY uk_auth_sessions_external_id (external_id),
                                   KEY idx_auth_sessions_user (user_id),
                                   CONSTRAINT ck_auth_sessions_scope
                                       CHECK ((scope = 'STORE'    AND store_id IS NOT NULL)
                                           OR (scope = 'PLATFORM' AND store_id IS NULL)),
                                   CONSTRAINT ck_auth_sessions_expiry
                                       CHECK (idle_expires_at <= absolute_expires_at),
                                   CONSTRAINT fk_auth_sessions_user  FOREIGN KEY (user_id)  REFERENCES tbl_users (id),
                                   CONSTRAINT fk_auth_sessions_store FOREIGN KEY (store_id) REFERENCES tbl_stores (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE tbl_auth_refresh_tokens (
                                         id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                                         external_id      VARCHAR(36)     NOT NULL,
                                         session_id       BIGINT UNSIGNED NOT NULL,
                                         token_hash       CHAR(64)        NOT NULL,
                                         issued_at        BIGINT          NOT NULL,
                                         expires_at       BIGINT          NOT NULL,
                                         used_at          BIGINT          NULL,
                                         replaced_by_id   BIGINT UNSIGNED NULL,
                                         revoked_at       BIGINT          NULL,
                                         PRIMARY KEY (id),
                                         UNIQUE KEY uk_auth_refresh_external_id (external_id),
                                         UNIQUE KEY uk_auth_refresh_token_hash (token_hash),
                                         KEY idx_auth_refresh_session (session_id),
                                         CONSTRAINT ck_auth_refresh_used_pair
                                             CHECK (used_at IS NULL OR replaced_by_id IS NOT NULL OR revoked_at IS NOT NULL),
                                         CONSTRAINT fk_auth_refresh_session
                                             FOREIGN KEY (session_id) REFERENCES tbl_auth_sessions (id),
                                         CONSTRAINT fk_auth_refresh_replaced_by
                                             FOREIGN KEY (replaced_by_id) REFERENCES tbl_auth_refresh_tokens (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;