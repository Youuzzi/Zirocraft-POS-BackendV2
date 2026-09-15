CREATE DATABASE  IF NOT EXISTS `billing_app` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `billing_app`;
-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: billing_app
-- ------------------------------------------------------
-- Server version	8.0.44

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `tbl_audit_logs`
--

DROP TABLE IF EXISTS `tbl_audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_audit_logs` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned DEFAULT NULL,
  `user_id` bigint unsigned DEFAULT NULL,
  `external_id` varchar(255) NOT NULL,
  `action_type` varchar(255) DEFAULT NULL,
  `severity` enum('LOW','MEDIUM','HIGH','CRITICAL') DEFAULT 'LOW',
  `target_name` varchar(255) DEFAULT NULL,
  `details` text,
  `before_data` json DEFAULT NULL,
  `after_data` json DEFAULT NULL,
  `terminal_id` varchar(255) DEFAULT NULL,
  `ip_address` varchar(255) DEFAULT NULL,
  `device_info` text,
  `created_at` bigint DEFAULT NULL,
  `actor_email` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  KEY `idx_audit_lookup` (`store_id`,`action_type`,`created_at`),
  KEY `fk_audit_logs_user` (`user_id`),
  CONSTRAINT `fk_audit_logs_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`),
  CONSTRAINT `fk_audit_logs_user` FOREIGN KEY (`user_id`) REFERENCES `tbl_users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_authorizations`
--

DROP TABLE IF EXISTS `tbl_authorizations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_authorizations` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `requester_id` bigint unsigned NOT NULL,
  `approver_id` bigint unsigned NOT NULL,
  `action_type` varchar(50) NOT NULL,
  `status` varchar(30) DEFAULT 'APPROVED',
  `target_external_id` varchar(100) NOT NULL,
  `reason` text,
  `created_at` bigint NOT NULL,
  `approved_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_auth_store` (`store_id`),
  CONSTRAINT `fk_auth_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_category`
--

DROP TABLE IF EXISTS `tbl_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_category` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `external_id` varchar(255) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `bg_color` varchar(255) DEFAULT NULL,
  `img_url` varchar(255) DEFAULT NULL,
  `created_at` bigint DEFAULT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  `category_id` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  UNIQUE KEY `UK6tqm19rficylm9e18oxdvr350` (`category_id`),
  KEY `fk_category_store` (`store_id`),
  CONSTRAINT `fk_category_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_counters`
--

DROP TABLE IF EXISTS `tbl_counters`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_counters` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `counter_type` varchar(50) NOT NULL,
  `business_date` date NOT NULL,
  `prefix` varchar(20) DEFAULT 'INV',
  `last_value` bigint DEFAULT '0',
  `updated_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_counter` (`store_id`,`counter_type`,`business_date`),
  CONSTRAINT `fk_counter_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_customers`
--

DROP TABLE IF EXISTS `tbl_customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_customers` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `external_id` varchar(100) NOT NULL,
  `name` varchar(150) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `membership_tier` varchar(50) DEFAULT 'BRONZE',
  `points_balance` int DEFAULT '0',
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  UNIQUE KEY `uk_customer_phone` (`store_id`,`phone`),
  CONSTRAINT `fk_customer_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_domain_events`
--

DROP TABLE IF EXISTS `tbl_domain_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_domain_events` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `event_type` varchar(100) NOT NULL,
  `aggregate_id` varchar(100) NOT NULL,
  `aggregate_type` varchar(50) DEFAULT NULL,
  `payload` json DEFAULT NULL,
  `status` enum('PENDING','PROCESSED','FAILED') DEFAULT 'PENDING',
  `retry_count` int DEFAULT '0',
  `error_message` text,
  `created_at` bigint NOT NULL,
  `processed_at` bigint DEFAULT NULL,
  `updated_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_event_processing` (`status`,`retry_count`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_expenses`
--

DROP TABLE IF EXISTS `tbl_expenses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_expenses` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `shift_id` bigint unsigned NOT NULL,
  `user_id` bigint unsigned NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `amount` decimal(19,4) NOT NULL,
  `created_at` bigint DEFAULT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_expense_store` (`store_id`),
  KEY `fk_expense_shift` (`shift_id`),
  KEY `fk_expense_user` (`user_id`),
  CONSTRAINT `fk_expense_shift` FOREIGN KEY (`shift_id`) REFERENCES `tbl_shifts` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_expense_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_expense_user` FOREIGN KEY (`user_id`) REFERENCES `tbl_users` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_feature_flags`
--

DROP TABLE IF EXISTS `tbl_feature_flags`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_feature_flags` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `feature_group` varchar(50) NOT NULL,
  `feature_key` varchar(100) NOT NULL,
  `is_enabled` tinyint(1) DEFAULT '1',
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_feature` (`store_id`,`feature_key`),
  KEY `idx_feature_flags` (`store_id`,`feature_key`,`is_enabled`),
  CONSTRAINT `fk_feature_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_ingredients`
--

DROP TABLE IF EXISTS `tbl_ingredients`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_ingredients` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `min_stock_level` decimal(19,4) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `stock_quantity` decimal(19,4) DEFAULT NULL,
  `unit` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_items`
--

DROP TABLE IF EXISTS `tbl_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_items` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `category_id` bigint unsigned NOT NULL,
  `external_id` varchar(255) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `sku` varchar(255) DEFAULT NULL,
  `barcode` varchar(255) DEFAULT NULL,
  `price` decimal(19,4) NOT NULL,
  `cost` decimal(19,4) DEFAULT '0.0000',
  `stock` decimal(19,4) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `img_url` varchar(255) DEFAULT NULL,
  `version` bigint DEFAULT '0',
  `created_at` bigint DEFAULT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  `item_id` varchar(255) NOT NULL,
  `update_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  UNIQUE KEY `UKbbx9gl7bt5u3ktguqkw59ehhf` (`item_id`),
  UNIQUE KEY `uk_item_sku_store` (`store_id`,`sku`),
  UNIQUE KEY `uk_item_barcode_store` (`store_id`,`barcode`),
  KEY `idx_item_lookup` (`store_id`,`category_id`,`deleted_at`),
  KEY `fk_item_category` (`category_id`),
  CONSTRAINT `fk_item_category` FOREIGN KEY (`category_id`) REFERENCES `tbl_category` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_item_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_order_items`
--

DROP TABLE IF EXISTS `tbl_order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_order_items` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `order_id` bigint unsigned NOT NULL,
  `item_id` bigint unsigned NOT NULL,
  `item_name_snapshot` varchar(255) NOT NULL,
  `base_price` decimal(19,4) NOT NULL DEFAULT '0.0000',
  `final_price` decimal(19,4) NOT NULL DEFAULT '0.0000',
  `cost_snapshot` decimal(19,4) NOT NULL DEFAULT '0.0000',
  `tax_snapshot` decimal(19,4) DEFAULT '0.0000',
  `discount_snapshot` decimal(19,4) DEFAULT '0.0000',
  `service_snapshot` decimal(19,4) DEFAULT '0.0000',
  `modifier_snapshot` json DEFAULT NULL,
  `quantity` decimal(19,4) NOT NULL,
  `sub_total` decimal(19,4) NOT NULL,
  `kitchen_status` enum('OPEN','PREPARING','READY','SERVED','VOID') DEFAULT 'OPEN',
  `station_name` varchar(255) DEFAULT NULL,
  `is_void` tinyint(1) DEFAULT '0',
  `void_reason` text,
  `notes` text,
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  `item_name` varchar(255) DEFAULT NULL,
  `price` decimal(19,4) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_item_kitchen` (`order_id`,`kitchen_status`),
  KEY `fk_order_item_master` (`item_id`),
  CONSTRAINT `fk_order_item_master` FOREIGN KEY (`item_id`) REFERENCES `tbl_items` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_order_item_order` FOREIGN KEY (`order_id`) REFERENCES `tbl_orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_order_payments`
--

DROP TABLE IF EXISTS `tbl_order_payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_order_payments` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `external_id` varchar(100) NOT NULL,
  `order_id` bigint unsigned NOT NULL,
  `method` enum('CASH','QRIS','CARD','TRANSFER','EWALLET') NOT NULL,
  `amount` decimal(19,4) NOT NULL,
  `reference_no` varchar(100) DEFAULT NULL,
  `payment_gateway_response` json DEFAULT NULL,
  `status` enum('PENDING','PAID','FAILED','REFUNDED') DEFAULT 'PAID',
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  KEY `idx_payment_status` (`status`,`created_at`),
  KEY `fk_payment_order` (`order_id`),
  CONSTRAINT `fk_payment_order` FOREIGN KEY (`order_id`) REFERENCES `tbl_orders` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_orders`
--

DROP TABLE IF EXISTS `tbl_orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_orders` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `shift_id` bigint unsigned NOT NULL,
  `customer_id` bigint unsigned DEFAULT NULL,
  `external_id` varchar(255) DEFAULT NULL,
  `order_number` varchar(255) NOT NULL,
  `business_date` date NOT NULL,
  `timezone` varchar(100) DEFAULT 'Asia/Jakarta',
  `customer_name` varchar(255) DEFAULT NULL,
  `table_number` varchar(255) DEFAULT NULL,
  `sub_total` decimal(19,4) DEFAULT '0.0000',
  `discount_amount` decimal(19,4) DEFAULT '0.0000',
  `tax_amount` decimal(19,4) DEFAULT '0.0000',
  `service_amount` decimal(19,4) DEFAULT '0.0000',
  `rounding_amount` decimal(19,4) DEFAULT '0.0000',
  `total_amount` decimal(19,4) NOT NULL,
  `order_status` enum('ACTIVE','COMPLETED','VOID','CANCELLED') DEFAULT 'ACTIVE',
  `payment_status` enum('UNPAID','PARTIAL','PAID','REFUNDED') DEFAULT 'UNPAID',
  `fulfillment_status` enum('OPEN','PREPARING','READY','SERVED','COMPLETED') DEFAULT 'OPEN',
  `sync_status` enum('PENDING','SYNCED','FAILED') DEFAULT 'SYNCED',
  `source_channel` varchar(50) DEFAULT 'POS',
  `idempotency_key` varchar(255) DEFAULT NULL,
  `special_instructions` text,
  `receipt_snapshot_json` json DEFAULT NULL,
  `created_by` bigint unsigned DEFAULT NULL,
  `updated_by` bigint unsigned DEFAULT NULL,
  `deleted_by` bigint unsigned DEFAULT NULL,
  `void_by` bigint unsigned DEFAULT NULL,
  `void_reason` varchar(255) DEFAULT NULL,
  `delete_reason` varchar(255) DEFAULT NULL,
  `offline_created_at` bigint DEFAULT NULL,
  `created_at` bigint DEFAULT NULL,
  `updated_at` bigint DEFAULT NULL,
  `void_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  `version` bigint DEFAULT '0',
  `finalized_by` varchar(255) DEFAULT NULL,
  `payment_type` varchar(255) DEFAULT NULL,
  `queue_number` int DEFAULT NULL,
  `rounding` decimal(19,4) DEFAULT NULL,
  `service_charge` decimal(19,4) DEFAULT NULL,
  `status` varchar(255) NOT NULL,
  `terminal_id` varchar(255) DEFAULT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  UNIQUE KEY `uk_idempotency_key_store` (`idempotency_key`,`store_id`),
  KEY `idx_orders_status` (`store_id`,`order_status`,`payment_status`),
  KEY `idx_orders_business` (`store_id`,`business_date`),
  KEY `idx_orders_created` (`created_at`),
  KEY `fk_order_shift` (`shift_id`),
  KEY `fk_order_customer` (`customer_id`),
  KEY `fk_orders_created_by` (`created_by`),
  KEY `fk_orders_void_by` (`void_by`),
  CONSTRAINT `fk_order_customer` FOREIGN KEY (`customer_id`) REFERENCES `tbl_customers` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_order_shift` FOREIGN KEY (`shift_id`) REFERENCES `tbl_shifts` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_order_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_orders_created_by` FOREIGN KEY (`created_by`) REFERENCES `tbl_users` (`id`),
  CONSTRAINT `fk_orders_void_by` FOREIGN KEY (`void_by`) REFERENCES `tbl_users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_recipes`
--

DROP TABLE IF EXISTS `tbl_recipes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_recipes` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `item_id` bigint unsigned NOT NULL,
  `ingredient_item_id` bigint unsigned NOT NULL,
  `quantity_required` decimal(19,4) NOT NULL,
  `unit` varchar(20) DEFAULT NULL,
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  `ingredient_id` bigint unsigned NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_recipe_store` (`store_id`),
  KEY `fk_recipe_item` (`item_id`),
  KEY `fk_recipe_ingredient` (`ingredient_item_id`),
  KEY `FKafdeft5ff3iif2h52e0yfyxci` (`ingredient_id`),
  CONSTRAINT `fk_recipe_ingredient` FOREIGN KEY (`ingredient_item_id`) REFERENCES `tbl_items` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_recipe_item` FOREIGN KEY (`item_id`) REFERENCES `tbl_items` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_recipe_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `FKafdeft5ff3iif2h52e0yfyxci` FOREIGN KEY (`ingredient_id`) REFERENCES `tbl_ingredients` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_refunds`
--

DROP TABLE IF EXISTS `tbl_refunds`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_refunds` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `external_id` varchar(100) NOT NULL,
  `store_id` bigint unsigned NOT NULL,
  `order_id` bigint unsigned NOT NULL,
  `payment_id` bigint unsigned DEFAULT NULL,
  `refund_type` enum('FULL','PARTIAL') NOT NULL,
  `amount` decimal(19,4) NOT NULL,
  `reason` text,
  `approved_by` bigint unsigned DEFAULT NULL,
  `created_by` bigint unsigned NOT NULL,
  `created_at` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  KEY `fk_refund_store` (`store_id`),
  KEY `fk_refund_order` (`order_id`),
  KEY `fk_refund_payment` (`payment_id`),
  CONSTRAINT `fk_refund_order` FOREIGN KEY (`order_id`) REFERENCES `tbl_orders` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_refund_payment` FOREIGN KEY (`payment_id`) REFERENCES `tbl_order_payments` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_refund_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_restaurant_tables`
--

DROP TABLE IF EXISTS `tbl_restaurant_tables`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_restaurant_tables` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `zone_id` bigint unsigned DEFAULT NULL,
  `external_id` varchar(100) NOT NULL,
  `table_number` varchar(50) NOT NULL,
  `capacity` int NOT NULL DEFAULT '1',
  `table_shape` enum('SQUARE','ROUND','RECTANGLE') DEFAULT 'SQUARE',
  `pos_x` int NOT NULL DEFAULT '0',
  `pos_y` int NOT NULL DEFAULT '0',
  `width` int NOT NULL DEFAULT '120',
  `height` int NOT NULL DEFAULT '120',
  `rotation` int NOT NULL DEFAULT '0',
  `status` enum('AVAILABLE','OCCUPIED','RESERVED','DIRTY','DISABLED') DEFAULT 'AVAILABLE',
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_table_external_id` (`external_id`),
  UNIQUE KEY `uq_table_per_store` (`store_id`,`table_number`),
  KEY `idx_tables_store` (`store_id`),
  KEY `idx_tables_zone` (`zone_id`),
  KEY `idx_tables_status` (`status`),
  KEY `idx_tables_store_status` (`store_id`,`status`),
  KEY `idx_tables_store_zone` (`store_id`,`zone_id`),
  CONSTRAINT `fk_restaurant_tables_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_restaurant_tables_zone` FOREIGN KEY (`zone_id`) REFERENCES `tbl_table_zones` (`id`) ON DELETE SET NULL,
  CONSTRAINT `chk_table_capacity` CHECK ((`capacity` > 0)),
  CONSTRAINT `chk_table_height` CHECK ((`height` > 0)),
  CONSTRAINT `chk_table_width` CHECK ((`width` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_settings`
--

DROP TABLE IF EXISTS `tbl_settings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_settings` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `store_name` varchar(255) DEFAULT NULL,
  `currency_symbol` varchar(10) DEFAULT NULL,
  `tax_rate` decimal(5,2) DEFAULT '11.00',
  `service_rate` decimal(5,2) DEFAULT '5.00',
  `default_float_amount` decimal(19,4) DEFAULT NULL,
  `day_close_hour` time DEFAULT '03:00:00',
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_setting_store` (`store_id`),
  CONSTRAINT `fk_setting_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_shift_cash_movements`
--

DROP TABLE IF EXISTS `tbl_shift_cash_movements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_shift_cash_movements` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `external_id` varchar(100) NOT NULL,
  `shift_id` bigint unsigned NOT NULL,
  `type` enum('OPENING','SALE','EXPENSE','DROP','REFUND','CLOSING') NOT NULL,
  `amount` decimal(19,4) NOT NULL,
  `notes` text,
  `created_by` bigint unsigned NOT NULL,
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  KEY `fk_cash_shift` (`shift_id`),
  CONSTRAINT `fk_cash_shift` FOREIGN KEY (`shift_id`) REFERENCES `tbl_shifts` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_shift_sessions`
--

DROP TABLE IF EXISTS `tbl_shift_sessions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_shift_sessions` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id` bigint unsigned DEFAULT NULL,
  `terminal_id` bigint unsigned NOT NULL,
  `session_token` varchar(255) DEFAULT NULL,
  `refresh_token` varchar(255) DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `device_fingerprint` varchar(255) DEFAULT NULL,
  `login_at` bigint NOT NULL,
  `logout_at` bigint DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `idx_session_token` (`session_token`),
  KEY `fk_session_terminal` (`terminal_id`),
  KEY `fk_shift_sessions_user` (`user_id`),
  CONSTRAINT `fk_session_terminal` FOREIGN KEY (`terminal_id`) REFERENCES `tbl_terminals` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_shift_sessions_user` FOREIGN KEY (`user_id`) REFERENCES `tbl_users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_shifts`
--

DROP TABLE IF EXISTS `tbl_shifts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_shifts` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `user_id` bigint unsigned NOT NULL,
  `terminal_id` bigint unsigned DEFAULT NULL,
  `business_date` date NOT NULL,
  `opening_balance` decimal(19,4) DEFAULT '0.0000',
  `total_sales` decimal(19,4) DEFAULT '0.0000',
  `total_sales_cash` decimal(19,4) DEFAULT '0.0000',
  `total_sales_non_cash` decimal(19,4) DEFAULT '0.0000',
  `total_expenses` decimal(19,4) DEFAULT '0.0000',
  `expected_balance` decimal(19,4) DEFAULT '0.0000',
  `actual_balance` decimal(19,4) DEFAULT NULL,
  `variance` decimal(19,4) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `start_time` bigint DEFAULT NULL,
  `end_time` bigint DEFAULT NULL,
  `opened_by` bigint unsigned NOT NULL,
  `closed_by` bigint unsigned DEFAULT NULL,
  `created_at` bigint DEFAULT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_shift_business` (`store_id`,`business_date`),
  KEY `fk_shift_user` (`user_id`),
  KEY `fk_shift_terminal` (`terminal_id`),
  KEY `fk_shift_opened_by` (`opened_by`),
  KEY `fk_shift_closed_by` (`closed_by`),
  CONSTRAINT `fk_shift_closed_by` FOREIGN KEY (`closed_by`) REFERENCES `tbl_users` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_shift_opened_by` FOREIGN KEY (`opened_by`) REFERENCES `tbl_users` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_shift_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_shift_terminal` FOREIGN KEY (`terminal_id`) REFERENCES `tbl_terminals` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_shift_user` FOREIGN KEY (`user_id`) REFERENCES `tbl_users` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=1003 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_stock_ledger`
--

DROP TABLE IF EXISTS `tbl_stock_ledger`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_stock_ledger` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `item_id` bigint unsigned NOT NULL,
  `transaction_type` varchar(255) DEFAULT NULL,
  `quantity_change` decimal(19,4) NOT NULL,
  `balance_before` decimal(19,4) NOT NULL,
  `balance_after` decimal(19,4) NOT NULL,
  `reference_no` varchar(255) DEFAULT NULL,
  `notes` text,
  `created_by` bigint unsigned DEFAULT NULL,
  `created_at` bigint DEFAULT NULL,
  `item_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_stock_item` (`store_id`,`item_id`,`created_at`),
  KEY `fk_stock_item` (`item_id`),
  KEY `fk_stock_ledger_created_by` (`created_by`),
  CONSTRAINT `fk_stock_item` FOREIGN KEY (`item_id`) REFERENCES `tbl_items` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_stock_ledger_created_by` FOREIGN KEY (`created_by`) REFERENCES `tbl_users` (`id`),
  CONSTRAINT `fk_stock_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_stores`
--

DROP TABLE IF EXISTS `tbl_stores`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_stores` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `tenant_id` varchar(50) NOT NULL,
  `external_id` varchar(100) NOT NULL,
  `name` varchar(150) NOT NULL,
  `address` text,
  `phone` varchar(30) DEFAULT NULL,
  `created_at` bigint DEFAULT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  KEY `idx_store_tenant` (`tenant_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_suppliers`
--

DROP TABLE IF EXISTS `tbl_suppliers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_suppliers` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `external_id` varchar(100) NOT NULL,
  `name` varchar(150) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `address` text,
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  KEY `fk_supplier_store` (`store_id`),
  CONSTRAINT `fk_supplier_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_table_reservations`
--

DROP TABLE IF EXISTS `tbl_table_reservations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_table_reservations` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `table_id` bigint unsigned NOT NULL,
  `customer_name` varchar(150) NOT NULL,
  `customer_phone` varchar(50) DEFAULT NULL,
  `pax` int NOT NULL DEFAULT '1',
  `reservation_time` bigint NOT NULL,
  `notes` text,
  `status` enum('PENDING','CONFIRMED','SEATED','CANCELLED','COMPLETED') DEFAULT 'PENDING',
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_reservation_store` (`store_id`),
  KEY `idx_reservation_table` (`table_id`),
  KEY `idx_reservation_status` (`status`),
  KEY `idx_reservation_time` (`reservation_time`),
  KEY `idx_reservation_store_status` (`store_id`,`status`),
  KEY `idx_reservation_store_time` (`store_id`,`reservation_time`),
  CONSTRAINT `fk_reservation_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_reservation_table` FOREIGN KEY (`table_id`) REFERENCES `tbl_restaurant_tables` (`id`) ON DELETE CASCADE,
  CONSTRAINT `chk_reservation_pax` CHECK ((`pax` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_table_zones`
--

DROP TABLE IF EXISTS `tbl_table_zones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_table_zones` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `zone_name` varchar(100) NOT NULL,
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_zone_per_store` (`store_id`,`zone_name`),
  KEY `idx_zone_store` (`store_id`),
  CONSTRAINT `fk_table_zones_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_terminals`
--

DROP TABLE IF EXISTS `tbl_terminals`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_terminals` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `external_id` varchar(100) NOT NULL,
  `name` varchar(100) NOT NULL,
  `device_type` enum('CASHIER_DESKTOP','WAITER_TABLET','KITCHEN_DISPLAY') NOT NULL,
  `is_active` tinyint(1) DEFAULT '1',
  `last_active_at` bigint DEFAULT NULL,
  `created_at` bigint NOT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  KEY `fk_terminal_store` (`store_id`),
  CONSTRAINT `fk_terminal_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tbl_users`
--

DROP TABLE IF EXISTS `tbl_users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tbl_users` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `store_id` bigint unsigned NOT NULL,
  `external_id` varchar(255) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `pin` varchar(255) NOT NULL,
  `pin_attempts` int DEFAULT '0',
  `pin_locked_until` bigint DEFAULT NULL,
  `role` varchar(255) DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE','SUSPENDED') DEFAULT 'ACTIVE',
  `last_login` bigint DEFAULT NULL,
  `created_at` bigint DEFAULT NULL,
  `updated_at` bigint DEFAULT NULL,
  `deleted_at` bigint DEFAULT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `external_id` (`external_id`),
  UNIQUE KEY `uk_user_email` (`store_id`,`email`),
  UNIQUE KEY `UKmjbs9x9gfunub398pfm26lmnd` (`user_id`),
  CONSTRAINT `fk_user_store` FOREIGN KEY (`store_id`) REFERENCES `tbl_stores` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-09-15 17:41:18
