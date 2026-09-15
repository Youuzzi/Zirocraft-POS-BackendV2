TABLE_NAME	COLUMN_NAME	COLUMN_TYPE	IS_NULLABLE	EXTRA
tbl_audit_logs	id	bigint unsigned	NO	auto_increment
tbl_audit_logs	store_id	bigint unsigned	YES	
tbl_audit_logs	user_id	bigint unsigned	YES	
tbl_ingredients	id	bigint unsigned	NO	auto_increment
tbl_ingredients	store_id	bigint unsigned	NO	
tbl_orders	id	bigint unsigned	NO	auto_increment
tbl_orders	store_id	bigint unsigned	NO	
tbl_orders	shift_id	bigint unsigned	NO	
tbl_orders	created_by	bigint unsigned	YES	
tbl_orders	updated_by	bigint unsigned	YES	
tbl_orders	deleted_by	bigint unsigned	YES	
tbl_orders	void_by	bigint unsigned	YES	
tbl_recipes	ingredient_id	bigint unsigned	NO	
tbl_shift_sessions	user_id	bigint unsigned	YES	
tbl_stock_ledger	created_by	bigint unsigned	YES	
tbl_stores	id	bigint unsigned	NO	auto_increment
tbl_users	id	bigint unsigned	NO	auto_increment
tbl_users	store_id	bigint unsigned	NO	
check_name	failure_count
recipes.ingredient_id	0
TABLE_NAME	INDEX_NAME	indexed_columns	NON_UNIQUE
tbl_items	uk_item_barcode_store	store_id,barcode	0
tbl_items	uk_item_sku_store	store_id,sku	0
tbl_orders	uk_idempotency_key_store	idempotency_key,store_id	0
tbl_users	uk_user_email	store_id,email	0
check_name	duplicate_count
duplicate_user_email_per_store	0
duplicate_order_idempotency_per_store	0
duplicate_item_sku_per_store	0
duplicate_item_barcode_per_store	0
TABLE_NAME	CONSTRAINT_NAME	COLUMN_NAME	REFERENCED_TABLE_NAME	REFERENCED_COLUMN_NAME
tbl_audit_logs	fk_audit_logs_store	store_id	tbl_stores	id
tbl_audit_logs	fk_audit_logs_user	user_id	tbl_users	id
tbl_orders	fk_orders_created_by	created_by	tbl_users	id
tbl_orders	fk_orders_void_by	void_by	tbl_users	id
tbl_recipes	FKafdeft5ff3iif2h52e0yfyxci	ingredient_id	tbl_ingredients	id
tbl_shift_sessions	fk_shift_sessions_user	user_id	tbl_users	id
tbl_stock_ledger	fk_stock_ledger_created_by	created_by	tbl_users	id
check_name	failure_count
recipes.ingredient_id	0
orders.created_by	0
orders.void_by	0
stock_ledger.created_by	0
audit_logs.user_id	0
audit_logs.store_id	0
shift_sessions.user_id	0
check_name	failure_count
orders.created_by_cross_store	0
orders.void_by_cross_store	0
orders.shift_cross_store	0
child_table	child_column	child_type	parent_table	parent_column	parent_type	type_check
tbl_audit_logs	store_id	bigint unsigned	tbl_stores	id	bigint unsigned	PASS
tbl_audit_logs	user_id	bigint unsigned	tbl_users	id	bigint unsigned	PASS
tbl_orders	created_by	bigint unsigned	tbl_users	id	bigint unsigned	PASS
tbl_orders	void_by	bigint unsigned	tbl_users	id	bigint unsigned	PASS
tbl_recipes	ingredient_id	bigint unsigned	tbl_ingredients	id	bigint unsigned	PASS
tbl_shift_sessions	user_id	bigint unsigned	tbl_users	id	bigint unsigned	PASS
tbl_stock_ledger	created_by	bigint unsigned	tbl_users	id	bigint unsigned	PASS
