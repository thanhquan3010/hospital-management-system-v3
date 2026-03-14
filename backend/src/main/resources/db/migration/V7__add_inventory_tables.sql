CREATE TABLE IF NOT EXISTS inv_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(1000),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS inv_items (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    sku VARCHAR(255) NOT NULL UNIQUE,
    unit VARCHAR(100) NOT NULL,
    description VARCHAR(1000),
    reorder_point INT NOT NULL DEFAULT 10,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_items_category FOREIGN KEY (category_id) REFERENCES inv_categories(id)
);

CREATE TABLE IF NOT EXISTS inv_stock_lots (
    id BIGSERIAL PRIMARY KEY,
    item_id BIGINT NOT NULL,
    facility_id BIGINT,
    batch_number VARCHAR(255) NOT NULL,
    expiry_date DATE,
    quantity_on_hand INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_stock_lots_item FOREIGN KEY (item_id) REFERENCES inv_items(id),
    CONSTRAINT fk_inv_stock_lots_facility FOREIGN KEY (facility_id) REFERENCES facilities(id)
);

CREATE TABLE IF NOT EXISTS inv_stock_movements (
    id BIGSERIAL PRIMARY KEY,
    stock_lot_id BIGINT NOT NULL,
    performed_by_user_id BIGINT,
    movement_type VARCHAR(50) NOT NULL,
    quantity_change INT NOT NULL,
    resulting_quantity_on_hand INT NOT NULL,
    notes VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_stock_movements_lot FOREIGN KEY (stock_lot_id) REFERENCES inv_stock_lots(id),
    CONSTRAINT fk_inv_stock_movements_user FOREIGN KEY (performed_by_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS inv_vendors (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    contact_name VARCHAR(255),
    contact_phone VARCHAR(255),
    contact_email VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS inv_requisitions (
    id BIGSERIAL PRIMARY KEY,
    department_id BIGINT,
    facility_id BIGINT,
    item_id BIGINT NOT NULL,
    requested_by_user_id BIGINT,
    reviewed_by_user_id BIGINT,
    status VARCHAR(50) NOT NULL,
    quantity_requested INT NOT NULL,
    quantity_approved INT,
    reason VARCHAR(1000) NOT NULL,
    needed_by DATE,
    notes VARCHAR(1000),
    reviewed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_requisitions_department FOREIGN KEY (department_id) REFERENCES departments(id),
    CONSTRAINT fk_inv_requisitions_facility FOREIGN KEY (facility_id) REFERENCES facilities(id),
    CONSTRAINT fk_inv_requisitions_item FOREIGN KEY (item_id) REFERENCES inv_items(id),
    CONSTRAINT fk_inv_requisitions_requested_by FOREIGN KEY (requested_by_user_id) REFERENCES users(id),
    CONSTRAINT fk_inv_requisitions_reviewed_by FOREIGN KEY (reviewed_by_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS inv_purchase_orders (
    id BIGSERIAL PRIMARY KEY,
    vendor_id BIGINT NOT NULL,
    facility_id BIGINT,
    item_id BIGINT NOT NULL,
    created_by_user_id BIGINT,
    received_by_user_id BIGINT,
    po_number VARCHAR(255) NOT NULL UNIQUE,
    status VARCHAR(50) NOT NULL,
    quantity_ordered INT NOT NULL,
    quantity_received INT NOT NULL DEFAULT 0,
    unit_cost DECIMAL(19, 2) NOT NULL,
    expected_at DATE,
    received_at TIMESTAMP,
    notes VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_purchase_orders_vendor FOREIGN KEY (vendor_id) REFERENCES inv_vendors(id),
    CONSTRAINT fk_inv_purchase_orders_facility FOREIGN KEY (facility_id) REFERENCES facilities(id),
    CONSTRAINT fk_inv_purchase_orders_item FOREIGN KEY (item_id) REFERENCES inv_items(id),
    CONSTRAINT fk_inv_purchase_orders_created_by FOREIGN KEY (created_by_user_id) REFERENCES users(id),
    CONSTRAINT fk_inv_purchase_orders_received_by FOREIGN KEY (received_by_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS inv_assets (
    id BIGSERIAL PRIMARY KEY,
    vendor_id BIGINT,
    facility_id BIGINT,
    department_id BIGINT,
    asset_tag VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    serial_number VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    next_maintenance_date DATE,
    last_maintenance_at TIMESTAMP,
    notes VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_assets_vendor FOREIGN KEY (vendor_id) REFERENCES inv_vendors(id),
    CONSTRAINT fk_inv_assets_facility FOREIGN KEY (facility_id) REFERENCES facilities(id),
    CONSTRAINT fk_inv_assets_department FOREIGN KEY (department_id) REFERENCES departments(id)
);

CREATE TABLE IF NOT EXISTS inv_maintenance_schedules (
    id BIGSERIAL PRIMARY KEY,
    asset_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    due_date DATE NOT NULL,
    completed_at TIMESTAMP,
    notes VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_maintenance_asset FOREIGN KEY (asset_id) REFERENCES inv_assets(id)
);

CREATE INDEX IF NOT EXISTS idx_inv_stock_lots_item_facility ON inv_stock_lots (item_id, facility_id, expiry_date);
CREATE INDEX IF NOT EXISTS idx_inv_requisitions_status ON inv_requisitions (status, created_at);
CREATE INDEX IF NOT EXISTS idx_inv_purchase_orders_status ON inv_purchase_orders (status, created_at);
CREATE INDEX IF NOT EXISTS idx_inv_assets_maintenance ON inv_assets (next_maintenance_date, status);
