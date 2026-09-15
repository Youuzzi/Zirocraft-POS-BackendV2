# Database Freeze

> **Current Database Authority**
>
> `db/schema.sql` is the current database snapshot exported after
> Database Governance Step 3.1–3.5.
>
> This file is the authoritative database snapshot for the current
> repository state.
>
> Historical schema versions must not be treated as current authority.

tbl_audit_logs	InnoDB	utf8mb4_0900_ai_ci	0
tbl_authorizations	InnoDB	utf8mb4_0900_ai_ci	0
tbl_category	InnoDB	utf8mb4_0900_ai_ci	0
tbl_counters	InnoDB	utf8mb4_0900_ai_ci	0
tbl_customers	InnoDB	utf8mb4_0900_ai_ci	0
tbl_domain_events	InnoDB	utf8mb4_0900_ai_ci	0
tbl_expenses	InnoDB	utf8mb4_0900_ai_ci	0
tbl_feature_flags	InnoDB	utf8mb4_0900_ai_ci	0
tbl_ingredients	InnoDB	utf8mb4_0900_ai_ci	0
tbl_items	InnoDB	utf8mb4_0900_ai_ci	0
tbl_order_items	InnoDB	utf8mb4_0900_ai_ci	0
tbl_order_payments	InnoDB	utf8mb4_0900_ai_ci	0
tbl_orders	InnoDB	utf8mb4_0900_ai_ci	0
tbl_recipes	InnoDB	utf8mb4_0900_ai_ci	0
tbl_refunds	InnoDB	utf8mb4_0900_ai_ci	0
tbl_restaurant_tables	InnoDB	utf8mb4_0900_ai_ci	0
tbl_settings	InnoDB	utf8mb4_0900_ai_ci	0
tbl_shift_cash_movements	InnoDB	utf8mb4_0900_ai_ci	0
tbl_shift_sessions	InnoDB	utf8mb4_0900_ai_ci	0
tbl_shifts	InnoDB	utf8mb4_0900_ai_ci	2
tbl_stock_ledger	InnoDB	utf8mb4_0900_ai_ci	0
tbl_stores	InnoDB	utf8mb4_0900_ai_ci	2
tbl_suppliers	InnoDB	utf8mb4_0900_ai_ci	0
tbl_table_reservations	InnoDB	utf8mb4_0900_ai_ci	0
tbl_table_zones	InnoDB	utf8mb4_0900_ai_ci	0
tbl_terminals	InnoDB	utf8mb4_0900_ai_ci	0
tbl_users	InnoDB	utf8mb4_0900_ai_ci	1
tbl_audit_logs	1	id	bigint unsigned	NO		auto_increment
tbl_audit_logs	2	store_id	bigint	YES		
tbl_audit_logs	3	user_id	bigint	YES		
tbl_audit_logs	4	external_id	varchar(255)	NO		
tbl_audit_logs	5	action_type	varchar(255)	YES		
tbl_audit_logs	6	severity	enum('LOW','MEDIUM','HIGH','CRITICAL')	YES	LOW	
tbl_audit_logs	7	target_name	varchar(255)	YES		
tbl_audit_logs	8	details	text	YES		
tbl_audit_logs	9	before_data	json	YES		
tbl_audit_logs	10	after_data	json	YES		
tbl_audit_logs	11	terminal_id	varchar(255)	YES		
tbl_audit_logs	12	ip_address	varchar(255)	YES		
tbl_audit_logs	13	device_info	text	YES		
tbl_audit_logs	14	created_at	bigint	YES		
tbl_audit_logs	15	actor_email	varchar(255)	YES		
tbl_authorizations	1	id	bigint unsigned	NO		auto_increment
tbl_authorizations	2	store_id	bigint unsigned	NO		
tbl_authorizations	3	requester_id	bigint unsigned	NO		
tbl_authorizations	4	approver_id	bigint unsigned	NO		
tbl_authorizations	5	action_type	varchar(50)	NO		
tbl_authorizations	6	status	varchar(30)	YES	APPROVED	
tbl_authorizations	7	target_external_id	varchar(100)	NO		
tbl_authorizations	8	reason	text	YES		
tbl_authorizations	9	created_at	bigint	NO		
tbl_authorizations	10	approved_at	bigint	YES		
tbl_category	1	id	bigint unsigned	NO		auto_increment
tbl_category	2	store_id	bigint unsigned	NO		
tbl_category	3	external_id	varchar(255)	NO		
tbl_category	4	name	varchar(255)	YES		
tbl_category	5	description	varchar(255)	YES		
tbl_category	6	bg_color	varchar(255)	YES		
tbl_category	7	img_url	varchar(255)	YES		
tbl_category	8	created_at	bigint	YES		
tbl_category	9	updated_at	bigint	YES		
tbl_category	10	deleted_at	bigint	YES		
tbl_category	11	category_id	varchar(255)	YES		
tbl_counters	1	id	bigint unsigned	NO		auto_increment
tbl_counters	2	store_id	bigint unsigned	NO		
tbl_counters	3	counter_type	varchar(50)	NO		
tbl_counters	4	business_date	date	NO		
tbl_counters	5	prefix	varchar(20)	YES	INV	
tbl_counters	6	last_value	bigint	YES	0	
tbl_counters	7	updated_at	bigint	YES		
tbl_customers	1	id	bigint unsigned	NO		auto_increment
tbl_customers	2	store_id	bigint unsigned	NO		
tbl_customers	3	external_id	varchar(100)	NO		
tbl_customers	4	name	varchar(150)	NO		
tbl_customers	5	phone	varchar(30)	YES		
tbl_customers	6	email	varchar(150)	YES		
tbl_customers	7	membership_tier	varchar(50)	YES	BRONZE	
tbl_customers	8	points_balance	int	YES	0	
tbl_customers	9	created_at	bigint	NO		
tbl_customers	10	updated_at	bigint	YES		
tbl_customers	11	deleted_at	bigint	YES		
tbl_domain_events	1	id	bigint unsigned	NO		auto_increment
tbl_domain_events	2	store_id	bigint unsigned	NO		
tbl_domain_events	3	event_type	varchar(100)	NO		
tbl_domain_events	4	aggregate_id	varchar(100)	NO		
tbl_domain_events	5	aggregate_type	varchar(50)	YES		
tbl_domain_events	6	payload	json	YES		
tbl_domain_events	7	status	enum('PENDING','PROCESSED','FAILED')	YES	PENDING	
tbl_domain_events	8	retry_count	int	YES	0	
tbl_domain_events	9	error_message	text	YES		
tbl_domain_events	10	created_at	bigint	NO		
tbl_domain_events	11	processed_at	bigint	YES		
tbl_domain_events	12	updated_at	bigint	YES		
tbl_expenses	1	id	bigint unsigned	NO		auto_increment
tbl_expenses	2	store_id	bigint unsigned	NO		
tbl_expenses	3	shift_id	bigint unsigned	NO		
tbl_expenses	4	user_id	bigint unsigned	NO		
tbl_expenses	5	description	varchar(255)	YES		
tbl_expenses	6	amount	decimal(19,4)	NO		
tbl_expenses	7	created_at	bigint	YES		
tbl_expenses	8	updated_at	bigint	YES		
tbl_expenses	9	deleted_at	bigint	YES		
tbl_feature_flags	1	id	bigint unsigned	NO		auto_increment
tbl_feature_flags	2	store_id	bigint unsigned	NO		
tbl_feature_flags	3	feature_group	varchar(50)	NO		
tbl_feature_flags	4	feature_key	varchar(100)	NO		
tbl_feature_flags	5	is_enabled	tinyint(1)	YES	1	
tbl_feature_flags	6	created_at	bigint	NO		
tbl_feature_flags	7	updated_at	bigint	YES		
tbl_ingredients	1	id	bigint	NO		auto_increment
tbl_ingredients	2	store_id	varchar(255)	NO		
tbl_ingredients	3	min_stock_level	decimal(19,4)	YES		
tbl_ingredients	4	name	varchar(255)	NO		
tbl_ingredients	5	stock_quantity	decimal(19,4)	YES		
tbl_ingredients	6	unit	varchar(255)	YES		
tbl_items	1	id	bigint unsigned	NO		auto_increment
tbl_items	2	store_id	bigint unsigned	NO		
tbl_items	3	category_id	bigint unsigned	NO		
tbl_items	4	external_id	varchar(255)	NO		
tbl_items	5	name	varchar(255)	YES		
tbl_items	6	sku	varchar(255)	YES		
tbl_items	7	barcode	varchar(255)	YES		
tbl_items	8	price	decimal(19,4)	NO		
tbl_items	9	cost	decimal(19,4)	YES	0.0000	
tbl_items	10	stock	decimal(19,4)	YES		
tbl_items	11	description	varchar(255)	YES		
tbl_items	12	img_url	varchar(255)	YES		
tbl_items	13	version	bigint	YES	0	
tbl_items	14	created_at	bigint	YES		
tbl_items	15	updated_at	bigint	YES		
tbl_items	16	deleted_at	bigint	YES		
tbl_items	17	item_id	varchar(255)	NO		
tbl_items	18	update_at	datetime(6)	YES		
tbl_order_items	1	id	bigint unsigned	NO		auto_increment
tbl_order_items	2	order_id	bigint unsigned	NO		
tbl_order_items	3	item_id	bigint unsigned	NO		
tbl_order_items	4	item_name_snapshot	varchar(255)	NO		
tbl_order_items	5	base_price	decimal(19,4)	NO	0.0000	
tbl_order_items	6	final_price	decimal(19,4)	NO	0.0000	
tbl_order_items	7	cost_snapshot	decimal(19,4)	NO	0.0000	
tbl_order_items	8	tax_snapshot	decimal(19,4)	YES	0.0000	
tbl_order_items	9	discount_snapshot	decimal(19,4)	YES	0.0000	
tbl_order_items	10	service_snapshot	decimal(19,4)	YES	0.0000	
tbl_order_items	11	modifier_snapshot	json	YES		
tbl_order_items	12	quantity	decimal(19,4)	NO		
tbl_order_items	13	sub_total	decimal(19,4)	NO		
tbl_order_items	14	kitchen_status	enum('OPEN','PREPARING','READY','SERVED','VOID')	YES	OPEN	
tbl_order_items	15	station_name	varchar(255)	YES		
tbl_order_items	16	is_void	tinyint(1)	YES	0	
tbl_order_items	17	void_reason	text	YES		
tbl_order_items	18	notes	text	YES		
tbl_order_items	19	created_at	bigint	NO		
tbl_order_items	20	updated_at	bigint	YES		
tbl_order_items	21	item_name	varchar(255)	YES		
tbl_order_items	22	price	decimal(19,4)	YES		
tbl_order_payments	1	id	bigint unsigned	NO		auto_increment
tbl_order_payments	2	external_id	varchar(100)	NO		
tbl_order_payments	3	order_id	bigint unsigned	NO		
tbl_order_payments	4	method	enum('CASH','QRIS','CARD','TRANSFER','EWALLET')	NO		
tbl_order_payments	5	amount	decimal(19,4)	NO		
tbl_order_payments	6	reference_no	varchar(100)	YES		
tbl_order_payments	7	payment_gateway_response	json	YES		
tbl_order_payments	8	status	enum('PENDING','PAID','FAILED','REFUNDED')	YES	PAID	
tbl_order_payments	9	created_at	bigint	NO		
tbl_order_payments	10	updated_at	bigint	YES		
tbl_order_payments	11	deleted_at	bigint	YES		
tbl_orders	1	id	bigint unsigned	NO		auto_increment
tbl_orders	2	store_id	bigint unsigned	NO		
tbl_orders	3	shift_id	bigint unsigned	NO		
tbl_orders	4	customer_id	bigint unsigned	YES		
tbl_orders	5	external_id	varchar(255)	YES		
tbl_orders	6	order_number	varchar(255)	NO		
tbl_orders	7	business_date	date	NO		
tbl_orders	8	timezone	varchar(100)	YES	Asia/Jakarta	
tbl_orders	9	customer_name	varchar(255)	YES		
tbl_orders	10	table_number	varchar(255)	YES		
tbl_orders	11	sub_total	decimal(19,4)	YES	0.0000	
tbl_orders	12	discount_amount	decimal(19,4)	YES	0.0000	
tbl_orders	13	tax_amount	decimal(19,4)	YES	0.0000	
tbl_orders	14	service_amount	decimal(19,4)	YES	0.0000	
tbl_orders	15	rounding_amount	decimal(19,4)	YES	0.0000	
tbl_orders	16	total_amount	decimal(19,4)	NO		
tbl_orders	17	order_status	enum('ACTIVE','COMPLETED','VOID','CANCELLED')	YES	ACTIVE	
tbl_orders	18	payment_status	enum('UNPAID','PARTIAL','PAID','REFUNDED')	YES	UNPAID	
tbl_orders	19	fulfillment_status	enum('OPEN','PREPARING','READY','SERVED','COMPLETED')	YES	OPEN	
tbl_orders	20	sync_status	enum('PENDING','SYNCED','FAILED')	YES	SYNCED	
tbl_orders	21	source_channel	varchar(50)	YES	POS	
tbl_orders	22	idempotency_key	varchar(255)	YES		
tbl_orders	23	special_instructions	text	YES		
tbl_orders	24	receipt_snapshot_json	json	YES		
tbl_orders	25	created_by	bigint	YES		
tbl_orders	26	updated_by	bigint unsigned	YES		
tbl_orders	27	deleted_by	bigint unsigned	YES		
tbl_orders	28	void_by	bigint	YES		
tbl_orders	29	void_reason	varchar(255)	YES		
tbl_orders	30	delete_reason	varchar(255)	YES		
tbl_orders	31	offline_created_at	bigint	YES		
tbl_orders	32	created_at	bigint	YES		
tbl_orders	33	updated_at	bigint	YES		
tbl_orders	34	void_at	bigint	YES		
tbl_orders	35	deleted_at	bigint	YES		
tbl_orders	36	version	bigint	YES	0	
tbl_orders	37	finalized_by	varchar(255)	YES		
tbl_orders	38	payment_type	varchar(255)	YES		
tbl_orders	39	queue_number	int	YES		
tbl_orders	40	rounding	decimal(19,4)	YES		
tbl_orders	41	service_charge	decimal(19,4)	YES		
tbl_orders	42	status	varchar(255)	NO		
tbl_orders	43	terminal_id	varchar(255)	YES		
tbl_orders	44	user_id	varchar(255)	YES		
tbl_recipes	1	id	bigint unsigned	NO		auto_increment
tbl_recipes	2	store_id	bigint unsigned	NO		
tbl_recipes	3	item_id	bigint unsigned	NO		
tbl_recipes	4	ingredient_item_id	bigint unsigned	NO		
tbl_recipes	5	quantity_required	decimal(19,4)	NO		
tbl_recipes	6	unit	varchar(20)	YES		
tbl_recipes	7	created_at	bigint	NO		
tbl_recipes	8	updated_at	bigint	YES		
tbl_recipes	9	ingredient_id	bigint	NO		
tbl_refunds	1	id	bigint unsigned	NO		auto_increment
tbl_refunds	2	external_id	varchar(100)	NO		
tbl_refunds	3	store_id	bigint unsigned	NO		
tbl_refunds	4	order_id	bigint unsigned	NO		
tbl_refunds	5	payment_id	bigint unsigned	YES		
tbl_refunds	6	refund_type	enum('FULL','PARTIAL')	NO		
tbl_refunds	7	amount	decimal(19,4)	NO		
tbl_refunds	8	reason	text	YES		
tbl_refunds	9	approved_by	bigint unsigned	YES		
tbl_refunds	10	created_by	bigint unsigned	NO		
tbl_refunds	11	created_at	bigint	NO		
tbl_restaurant_tables	1	id	bigint unsigned	NO		auto_increment
tbl_restaurant_tables	2	store_id	bigint unsigned	NO		
tbl_restaurant_tables	3	zone_id	bigint unsigned	YES		
tbl_restaurant_tables	4	external_id	varchar(100)	NO		
tbl_restaurant_tables	5	table_number	varchar(50)	NO		
tbl_restaurant_tables	6	capacity	int	NO	1	
tbl_restaurant_tables	7	table_shape	enum('SQUARE','ROUND','RECTANGLE')	YES	SQUARE	
tbl_restaurant_tables	8	pos_x	int	NO	0	
tbl_restaurant_tables	9	pos_y	int	NO	0	
tbl_restaurant_tables	10	width	int	NO	120	
tbl_restaurant_tables	11	height	int	NO	120	
tbl_restaurant_tables	12	rotation	int	NO	0	
tbl_restaurant_tables	13	status	enum('AVAILABLE','OCCUPIED','RESERVED','DIRTY','DISABLED')	YES	AVAILABLE	
tbl_restaurant_tables	14	created_at	bigint	NO		
tbl_restaurant_tables	15	updated_at	bigint	YES		
tbl_restaurant_tables	16	deleted_at	bigint	YES		
tbl_settings	1	id	bigint unsigned	NO		auto_increment
tbl_settings	2	store_id	bigint unsigned	NO		
tbl_settings	3	store_name	varchar(255)	YES		
tbl_settings	4	currency_symbol	varchar(10)	YES		
tbl_settings	5	tax_rate	decimal(5,2)	YES	11.00	
tbl_settings	6	service_rate	decimal(5,2)	YES	5.00	
tbl_settings	7	default_float_amount	decimal(19,4)	YES		
tbl_settings	8	day_close_hour	time	YES	03:00:00	
tbl_settings	9	created_at	bigint	NO		
tbl_settings	10	updated_at	bigint	YES		
tbl_shift_cash_movements	1	id	bigint unsigned	NO		auto_increment
tbl_shift_cash_movements	2	external_id	varchar(100)	NO		
tbl_shift_cash_movements	3	shift_id	bigint unsigned	NO		
tbl_shift_cash_movements	4	type	enum('OPENING','SALE','EXPENSE','DROP','REFUND','CLOSING')	NO		
tbl_shift_cash_movements	5	amount	decimal(19,4)	NO		
tbl_shift_cash_movements	6	notes	text	YES		
tbl_shift_cash_movements	7	created_by	bigint unsigned	NO		
tbl_shift_cash_movements	8	created_at	bigint	NO		
tbl_shift_cash_movements	9	updated_at	bigint	YES		
tbl_shift_sessions	1	id	bigint unsigned	NO		auto_increment
tbl_shift_sessions	2	user_id	bigint	YES		
tbl_shift_sessions	3	terminal_id	bigint unsigned	NO		
tbl_shift_sessions	4	session_token	varchar(255)	YES		
tbl_shift_sessions	5	refresh_token	varchar(255)	YES		
tbl_shift_sessions	6	ip_address	varchar(45)	YES		
tbl_shift_sessions	7	device_fingerprint	varchar(255)	YES		
tbl_shift_sessions	8	login_at	bigint	NO		
tbl_shift_sessions	9	logout_at	bigint	YES		
tbl_shift_sessions	10	is_active	tinyint(1)	YES	1	
tbl_shifts	1	id	bigint unsigned	NO		auto_increment
tbl_shifts	2	store_id	bigint unsigned	NO		
tbl_shifts	3	user_id	bigint unsigned	NO		
tbl_shifts	4	terminal_id	bigint unsigned	YES		
tbl_shifts	5	business_date	date	NO		
tbl_shifts	6	opening_balance	decimal(19,4)	YES	0.0000	
tbl_shifts	7	total_sales	decimal(19,4)	YES	0.0000	
tbl_shifts	8	total_sales_cash	decimal(19,4)	YES	0.0000	
tbl_shifts	9	total_sales_non_cash	decimal(19,4)	YES	0.0000	
tbl_shifts	10	total_expenses	decimal(19,4)	YES	0.0000	
tbl_shifts	11	expected_balance	decimal(19,4)	YES	0.0000	
tbl_shifts	12	actual_balance	decimal(19,4)	YES		
tbl_shifts	13	variance	decimal(19,4)	YES		
tbl_shifts	14	status	varchar(255)	YES		
tbl_shifts	15	start_time	bigint	YES		
tbl_shifts	16	end_time	bigint	YES		
tbl_shifts	17	opened_by	bigint unsigned	NO		
tbl_shifts	18	closed_by	bigint unsigned	YES		
tbl_shifts	19	created_at	bigint	YES		
tbl_shifts	20	updated_at	bigint	YES		
tbl_shifts	21	deleted_at	bigint	YES		
tbl_stock_ledger	1	id	bigint unsigned	NO		auto_increment
tbl_stock_ledger	2	store_id	bigint unsigned	NO		
tbl_stock_ledger	3	item_id	bigint unsigned	NO		
tbl_stock_ledger	4	transaction_type	varchar(255)	YES		
tbl_stock_ledger	5	quantity_change	decimal(19,4)	NO		
tbl_stock_ledger	6	balance_before	decimal(19,4)	NO		
tbl_stock_ledger	7	balance_after	decimal(19,4)	NO		
tbl_stock_ledger	8	reference_no	varchar(255)	YES		
tbl_stock_ledger	9	notes	text	YES		
tbl_stock_ledger	10	created_by	bigint	YES		
tbl_stock_ledger	11	created_at	bigint	YES		
tbl_stock_ledger	12	item_name	varchar(255)	YES		
tbl_stores	1	id	bigint unsigned	NO		auto_increment
tbl_stores	2	tenant_id	varchar(50)	NO		
tbl_stores	3	external_id	varchar(100)	NO		
tbl_stores	4	name	varchar(150)	NO		
tbl_stores	5	address	text	YES		
tbl_stores	6	phone	varchar(30)	YES		
tbl_stores	7	created_at	bigint	YES		
tbl_stores	8	updated_at	bigint	YES		
tbl_stores	9	deleted_at	bigint	YES		
tbl_suppliers	1	id	bigint unsigned	NO		auto_increment
tbl_suppliers	2	store_id	bigint unsigned	NO		
tbl_suppliers	3	external_id	varchar(100)	NO		
tbl_suppliers	4	name	varchar(150)	NO		
tbl_suppliers	5	phone	varchar(30)	YES		
tbl_suppliers	6	address	text	YES		
tbl_suppliers	7	created_at	bigint	NO		
tbl_suppliers	8	updated_at	bigint	YES		
tbl_suppliers	9	deleted_at	bigint	YES		
tbl_table_reservations	1	id	bigint unsigned	NO		auto_increment
tbl_table_reservations	2	store_id	bigint unsigned	NO		
tbl_table_reservations	3	table_id	bigint unsigned	NO		
tbl_table_reservations	4	customer_name	varchar(150)	NO		
tbl_table_reservations	5	customer_phone	varchar(50)	YES		
tbl_table_reservations	6	pax	int	NO	1	
tbl_table_reservations	7	reservation_time	bigint	NO		
tbl_table_reservations	8	notes	text	YES		
tbl_table_reservations	9	status	enum('PENDING','CONFIRMED','SEATED','CANCELLED','COMPLETED')	YES	PENDING	
tbl_table_reservations	10	created_at	bigint	NO		
tbl_table_reservations	11	updated_at	bigint	YES		
tbl_table_zones	1	id	bigint unsigned	NO		auto_increment
tbl_table_zones	2	store_id	bigint unsigned	NO		
tbl_table_zones	3	zone_name	varchar(100)	NO		
tbl_table_zones	4	created_at	bigint	NO		
tbl_table_zones	5	updated_at	bigint	YES		
tbl_terminals	1	id	bigint unsigned	NO		auto_increment
tbl_terminals	2	store_id	bigint unsigned	NO		
tbl_terminals	3	external_id	varchar(100)	NO		
tbl_terminals	4	name	varchar(100)	NO		
tbl_terminals	5	device_type	enum('CASHIER_DESKTOP','WAITER_TABLET','KITCHEN_DISPLAY')	NO		
tbl_terminals	6	is_active	tinyint(1)	YES	1	
tbl_terminals	7	last_active_at	bigint	YES		
tbl_terminals	8	created_at	bigint	NO		
tbl_terminals	9	updated_at	bigint	YES		
tbl_terminals	10	deleted_at	bigint	YES		
tbl_users	1	id	bigint unsigned	NO		auto_increment
tbl_users	2	store_id	bigint unsigned	NO		
tbl_users	3	external_id	varchar(255)	NO		
tbl_users	4	name	varchar(255)	YES		
tbl_users	5	email	varchar(255)	YES		
tbl_users	6	phone	varchar(255)	YES		
tbl_users	7	password	varchar(255)	NO		
tbl_users	8	pin	varchar(255)	NO		
tbl_users	9	pin_attempts	int	YES	0	
tbl_users	10	pin_locked_until	bigint	YES		
tbl_users	11	role	varchar(255)	YES		
tbl_users	12	status	enum('ACTIVE','INACTIVE','SUSPENDED')	YES	ACTIVE	
tbl_users	13	last_login	bigint	YES		
tbl_users	14	created_at	bigint	YES		
tbl_users	15	updated_at	bigint	YES		
tbl_users	16	deleted_at	bigint	YES		
tbl_users	17	user_id	varchar(255)	YES		
tbl_audit_logs	external_id	0	1	external_id	A	0	BTREE
tbl_audit_logs	FKqsc3t1bw4tlvtahmx7l7exgtm	1	1	user_id	A	0	BTREE
tbl_audit_logs	idx_audit_lookup	1	1	store_id	A	0	BTREE
tbl_audit_logs	idx_audit_lookup	1	2	action_type	A	0	BTREE
tbl_audit_logs	idx_audit_lookup	1	3	created_at	A	0	BTREE
tbl_audit_logs	PRIMARY	0	1	id	A	0	BTREE
tbl_authorizations	fk_auth_store	1	1	store_id	A	0	BTREE
tbl_authorizations	PRIMARY	0	1	id	A	0	BTREE
tbl_category	external_id	0	1	external_id	A	0	BTREE
tbl_category	fk_category_store	1	1	store_id	A	0	BTREE
tbl_category	PRIMARY	0	1	id	A	0	BTREE
tbl_category	UK6tqm19rficylm9e18oxdvr350	0	1	category_id	A	0	BTREE
tbl_counters	PRIMARY	0	1	id	A	0	BTREE
tbl_counters	uk_counter	0	1	store_id	A	0	BTREE
tbl_counters	uk_counter	0	2	counter_type	A	0	BTREE
tbl_counters	uk_counter	0	3	business_date	A	0	BTREE
tbl_customers	external_id	0	1	external_id	A	0	BTREE
tbl_customers	PRIMARY	0	1	id	A	0	BTREE
tbl_customers	uk_customer_phone	0	1	store_id	A	0	BTREE
tbl_customers	uk_customer_phone	0	2	phone	A	0	BTREE
tbl_domain_events	idx_event_processing	1	1	status	A	0	BTREE
tbl_domain_events	idx_event_processing	1	2	retry_count	A	0	BTREE
tbl_domain_events	idx_event_processing	1	3	created_at	A	0	BTREE
tbl_domain_events	PRIMARY	0	1	id	A	0	BTREE
tbl_expenses	fk_expense_shift	1	1	shift_id	A	0	BTREE
tbl_expenses	fk_expense_store	1	1	store_id	A	0	BTREE
tbl_expenses	fk_expense_user	1	1	user_id	A	0	BTREE
tbl_expenses	PRIMARY	0	1	id	A	0	BTREE
tbl_feature_flags	idx_feature_flags	1	1	store_id	A	0	BTREE
tbl_feature_flags	idx_feature_flags	1	2	feature_key	A	0	BTREE
tbl_feature_flags	idx_feature_flags	1	3	is_enabled	A	0	BTREE
tbl_feature_flags	PRIMARY	0	1	id	A	0	BTREE
tbl_feature_flags	uk_feature	0	1	store_id	A	0	BTREE
tbl_feature_flags	uk_feature	0	2	feature_key	A	0	BTREE
tbl_ingredients	PRIMARY	0	1	id	A	0	BTREE
tbl_items	external_id	0	1	external_id	A	0	BTREE
tbl_items	fk_item_category	1	1	category_id	A	0	BTREE
tbl_items	idx_item_lookup	1	1	store_id	A	0	BTREE
tbl_items	idx_item_lookup	1	2	category_id	A	0	BTREE
tbl_items	idx_item_lookup	1	3	deleted_at	A	0	BTREE
tbl_items	PRIMARY	0	1	id	A	0	BTREE
tbl_items	UKbbx9gl7bt5u3ktguqkw59ehhf	0	1	item_id	A	0	BTREE
tbl_order_items	fk_order_item_master	1	1	item_id	A	0	BTREE
tbl_order_items	idx_order_item_kitchen	1	1	order_id	A	0	BTREE
tbl_order_items	idx_order_item_kitchen	1	2	kitchen_status	A	0	BTREE
tbl_order_items	PRIMARY	0	1	id	A	0	BTREE
tbl_order_payments	external_id	0	1	external_id	A	0	BTREE
tbl_order_payments	fk_payment_order	1	1	order_id	A	0	BTREE
tbl_order_payments	idx_payment_status	1	1	status	A	0	BTREE
tbl_order_payments	idx_payment_status	1	2	created_at	A	0	BTREE
tbl_order_payments	PRIMARY	0	1	id	A	0	BTREE
tbl_orders	external_id	0	1	external_id	A	0	BTREE
tbl_orders	fk_order_customer	1	1	customer_id	A	0	BTREE
tbl_orders	fk_order_shift	1	1	shift_id	A	0	BTREE
tbl_orders	idx_orders_business	1	1	store_id	A	0	BTREE
tbl_orders	idx_orders_business	1	2	business_date	A	0	BTREE
tbl_orders	idx_orders_created	1	1	created_at	A	0	BTREE
tbl_orders	idx_orders_status	1	1	store_id	A	0	BTREE
tbl_orders	idx_orders_status	1	2	order_status	A	0	BTREE
tbl_orders	idx_orders_status	1	3	payment_status	A	0	BTREE
tbl_orders	PRIMARY	0	1	id	A	0	BTREE
tbl_orders	uk_idempotency_key_store	0	1	idempotency_key	A	0	BTREE
tbl_orders	uk_idempotency_key_store	0	2	store_id	A	0	BTREE
tbl_recipes	fk_recipe_ingredient	1	1	ingredient_item_id	A	0	BTREE
tbl_recipes	fk_recipe_item	1	1	item_id	A	0	BTREE
tbl_recipes	fk_recipe_store	1	1	store_id	A	0	BTREE
tbl_recipes	FKafdeft5ff3iif2h52e0yfyxci	1	1	ingredient_id	A	0	BTREE
tbl_recipes	PRIMARY	0	1	id	A	0	BTREE
tbl_refunds	external_id	0	1	external_id	A	0	BTREE
tbl_refunds	fk_refund_order	1	1	order_id	A	0	BTREE
tbl_refunds	fk_refund_payment	1	1	payment_id	A	0	BTREE
tbl_refunds	fk_refund_store	1	1	store_id	A	0	BTREE
tbl_refunds	PRIMARY	0	1	id	A	0	BTREE
tbl_restaurant_tables	idx_tables_status	1	1	status	A	0	BTREE
tbl_restaurant_tables	idx_tables_store	1	1	store_id	A	0	BTREE
tbl_restaurant_tables	idx_tables_store_status	1	1	store_id	A	0	BTREE
tbl_restaurant_tables	idx_tables_store_status	1	2	status	A	0	BTREE
tbl_restaurant_tables	idx_tables_store_zone	1	1	store_id	A	0	BTREE
tbl_restaurant_tables	idx_tables_store_zone	1	2	zone_id	A	0	BTREE
tbl_restaurant_tables	idx_tables_zone	1	1	zone_id	A	0	BTREE
tbl_restaurant_tables	PRIMARY	0	1	id	A	0	BTREE
tbl_restaurant_tables	uq_table_external_id	0	1	external_id	A	0	BTREE
tbl_restaurant_tables	uq_table_per_store	0	1	store_id	A	0	BTREE
tbl_restaurant_tables	uq_table_per_store	0	2	table_number	A	0	BTREE
tbl_settings	PRIMARY	0	1	id	A	0	BTREE
tbl_settings	uk_setting_store	0	1	store_id	A	0	BTREE
tbl_shift_cash_movements	external_id	0	1	external_id	A	0	BTREE
tbl_shift_cash_movements	fk_cash_shift	1	1	shift_id	A	0	BTREE
tbl_shift_cash_movements	PRIMARY	0	1	id	A	0	BTREE
tbl_shift_sessions	fk_session_terminal	1	1	terminal_id	A	0	BTREE
tbl_shift_sessions	fk_session_user	1	1	user_id	A	0	BTREE
tbl_shift_sessions	idx_session_token	1	1	session_token	A	0	BTREE
tbl_shift_sessions	PRIMARY	0	1	id	A	0	BTREE
tbl_shifts	fk_shift_closed_by	1	1	closed_by	A	0	BTREE
tbl_shifts	fk_shift_opened_by	1	1	opened_by	A	0	BTREE
tbl_shifts	fk_shift_terminal	1	1	terminal_id	A	0	BTREE
tbl_shifts	fk_shift_user	1	1	user_id	A	0	BTREE
tbl_shifts	idx_shift_business	1	1	store_id	A	0	BTREE
tbl_shifts	idx_shift_business	1	2	business_date	A	0	BTREE
tbl_shifts	PRIMARY	0	1	id	A	0	BTREE
tbl_stock_ledger	fk_stock_item	1	1	item_id	A	0	BTREE
tbl_stock_ledger	idx_stock_item	1	1	store_id	A	0	BTREE
tbl_stock_ledger	idx_stock_item	1	2	item_id	A	0	BTREE
tbl_stock_ledger	idx_stock_item	1	3	created_at	A	0	BTREE
tbl_stock_ledger	PRIMARY	0	1	id	A	0	BTREE
tbl_stores	external_id	0	1	external_id	A	2	BTREE
tbl_stores	idx_store_tenant	1	1	tenant_id	A	2	BTREE
tbl_stores	PRIMARY	0	1	id	A	2	BTREE
tbl_suppliers	external_id	0	1	external_id	A	0	BTREE
tbl_suppliers	fk_supplier_store	1	1	store_id	A	0	BTREE
tbl_suppliers	PRIMARY	0	1	id	A	0	BTREE
tbl_table_reservations	idx_reservation_status	1	1	status	A	0	BTREE
tbl_table_reservations	idx_reservation_store	1	1	store_id	A	0	BTREE
tbl_table_reservations	idx_reservation_store_status	1	1	store_id	A	0	BTREE
tbl_table_reservations	idx_reservation_store_status	1	2	status	A	0	BTREE
tbl_table_reservations	idx_reservation_store_time	1	1	store_id	A	0	BTREE
tbl_table_reservations	idx_reservation_store_time	1	2	reservation_time	A	0	BTREE
tbl_table_reservations	idx_reservation_table	1	1	table_id	A	0	BTREE
tbl_table_reservations	idx_reservation_time	1	1	reservation_time	A	0	BTREE
tbl_table_reservations	PRIMARY	0	1	id	A	0	BTREE
tbl_table_zones	idx_zone_store	1	1	store_id	A	0	BTREE
tbl_table_zones	PRIMARY	0	1	id	A	0	BTREE
tbl_table_zones	uq_zone_per_store	0	1	store_id	A	0	BTREE
tbl_table_zones	uq_zone_per_store	0	2	zone_name	A	0	BTREE
tbl_terminals	external_id	0	1	external_id	A	0	BTREE
tbl_terminals	fk_terminal_store	1	1	store_id	A	0	BTREE
tbl_terminals	PRIMARY	0	1	id	A	0	BTREE
tbl_users	external_id	0	1	external_id	A	1	BTREE
tbl_users	PRIMARY	0	1	id	A	1	BTREE
tbl_users	uk_user_email	0	1	store_id	A	1	BTREE
tbl_users	uk_user_email	0	2	email	A	1	BTREE
tbl_users	UKmjbs9x9gfunub398pfm26lmnd	0	1	user_id	A	1	BTREE
tbl_authorizations	fk_auth_store	store_id	tbl_stores	id	NO ACTION	CASCADE
tbl_category	fk_category_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_counters	fk_counter_store	store_id	tbl_stores	id	NO ACTION	CASCADE
tbl_customers	fk_customer_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_expenses	fk_expense_shift	shift_id	tbl_shifts	id	NO ACTION	RESTRICT
tbl_expenses	fk_expense_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_expenses	fk_expense_user	user_id	tbl_users	id	NO ACTION	RESTRICT
tbl_feature_flags	fk_feature_store	store_id	tbl_stores	id	NO ACTION	CASCADE
tbl_items	fk_item_category	category_id	tbl_category	id	NO ACTION	RESTRICT
tbl_items	fk_item_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_order_items	fk_order_item_master	item_id	tbl_items	id	NO ACTION	RESTRICT
tbl_order_items	fk_order_item_order	order_id	tbl_orders	id	NO ACTION	CASCADE
tbl_order_payments	fk_payment_order	order_id	tbl_orders	id	NO ACTION	RESTRICT
tbl_orders	fk_order_customer	customer_id	tbl_customers	id	NO ACTION	SET NULL
tbl_orders	fk_order_shift	shift_id	tbl_shifts	id	NO ACTION	RESTRICT
tbl_orders	fk_order_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_recipes	fk_recipe_ingredient	ingredient_item_id	tbl_items	id	NO ACTION	RESTRICT
tbl_recipes	fk_recipe_item	item_id	tbl_items	id	NO ACTION	CASCADE
tbl_recipes	fk_recipe_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_recipes	FKafdeft5ff3iif2h52e0yfyxci	ingredient_id	tbl_ingredients	id	NO ACTION	NO ACTION
tbl_refunds	fk_refund_order	order_id	tbl_orders	id	NO ACTION	RESTRICT
tbl_refunds	fk_refund_payment	payment_id	tbl_order_payments	id	NO ACTION	SET NULL
tbl_refunds	fk_refund_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_restaurant_tables	fk_restaurant_tables_store	store_id	tbl_stores	id	NO ACTION	CASCADE
tbl_restaurant_tables	fk_restaurant_tables_zone	zone_id	tbl_table_zones	id	NO ACTION	SET NULL
tbl_settings	fk_setting_store	store_id	tbl_stores	id	NO ACTION	CASCADE
tbl_shift_cash_movements	fk_cash_shift	shift_id	tbl_shifts	id	NO ACTION	RESTRICT
tbl_shift_sessions	fk_session_terminal	terminal_id	tbl_terminals	id	NO ACTION	CASCADE
tbl_shifts	fk_shift_closed_by	closed_by	tbl_users	id	NO ACTION	RESTRICT
tbl_shifts	fk_shift_opened_by	opened_by	tbl_users	id	NO ACTION	RESTRICT
tbl_shifts	fk_shift_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_shifts	fk_shift_terminal	terminal_id	tbl_terminals	id	NO ACTION	RESTRICT
tbl_shifts	fk_shift_user	user_id	tbl_users	id	NO ACTION	RESTRICT
tbl_stock_ledger	fk_stock_item	item_id	tbl_items	id	NO ACTION	RESTRICT
tbl_stock_ledger	fk_stock_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_suppliers	fk_supplier_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_table_reservations	fk_reservation_store	store_id	tbl_stores	id	NO ACTION	CASCADE
tbl_table_reservations	fk_reservation_table	table_id	tbl_restaurant_tables	id	NO ACTION	CASCADE
tbl_table_zones	fk_table_zones_store	store_id	tbl_stores	id	NO ACTION	CASCADE
tbl_terminals	fk_terminal_store	store_id	tbl_stores	id	NO ACTION	RESTRICT
tbl_users	fk_user_store	store_id	tbl_stores	id	NO ACTION	RESTRICT