ALTER TABLE rx_dispense_items
    ADD COLUMN IF NOT EXISTS quantity_required INT NOT NULL DEFAULT 1;

CREATE TABLE IF NOT EXISTS rx_inventory_batches (
    id BIGSERIAL PRIMARY KEY,
    medication_id BIGINT NOT NULL,
    facility_id BIGINT,
    created_by_user_id BIGINT,
    batch_number VARCHAR(255) NOT NULL,
    expiry_date DATE NOT NULL,
    quantity_received INT NOT NULL,
    quantity_on_hand INT NOT NULL,
    low_stock_threshold INT NOT NULL DEFAULT 10,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rx_inventory_batches_medication FOREIGN KEY (medication_id) REFERENCES medications(id),
    CONSTRAINT fk_rx_inventory_batches_facility FOREIGN KEY (facility_id) REFERENCES facilities(id),
    CONSTRAINT fk_rx_inventory_batches_created_by FOREIGN KEY (created_by_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS rx_dispense_allocations (
    id BIGSERIAL PRIMARY KEY,
    dispense_id BIGINT NOT NULL,
    dispense_item_id BIGINT NOT NULL,
    inventory_batch_id BIGINT NOT NULL,
    quantity_allocated INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rx_dispense_allocations_dispense FOREIGN KEY (dispense_id) REFERENCES rx_dispenses(id),
    CONSTRAINT fk_rx_dispense_allocations_dispense_item FOREIGN KEY (dispense_item_id) REFERENCES rx_dispense_items(id),
    CONSTRAINT fk_rx_dispense_allocations_batch FOREIGN KEY (inventory_batch_id) REFERENCES rx_inventory_batches(id)
);

CREATE TABLE IF NOT EXISTS rx_stock_movements (
    id BIGSERIAL PRIMARY KEY,
    inventory_batch_id BIGINT NOT NULL,
    dispense_id BIGINT,
    dispense_item_id BIGINT,
    performed_by_user_id BIGINT,
    movement_type VARCHAR(50) NOT NULL,
    quantity_change INT NOT NULL,
    resulting_quantity_on_hand INT NOT NULL,
    notes VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rx_stock_movements_batch FOREIGN KEY (inventory_batch_id) REFERENCES rx_inventory_batches(id),
    CONSTRAINT fk_rx_stock_movements_dispense FOREIGN KEY (dispense_id) REFERENCES rx_dispenses(id),
    CONSTRAINT fk_rx_stock_movements_dispense_item FOREIGN KEY (dispense_item_id) REFERENCES rx_dispense_items(id),
    CONSTRAINT fk_rx_stock_movements_performed_by FOREIGN KEY (performed_by_user_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_rx_inventory_batches_medication_expiry
    ON rx_inventory_batches (medication_id, expiry_date);

CREATE INDEX IF NOT EXISTS idx_rx_inventory_batches_facility
    ON rx_inventory_batches (facility_id);

CREATE INDEX IF NOT EXISTS idx_rx_dispense_allocations_dispense
    ON rx_dispense_allocations (dispense_id);

CREATE INDEX IF NOT EXISTS idx_rx_dispense_allocations_item
    ON rx_dispense_allocations (dispense_item_id);

CREATE INDEX IF NOT EXISTS idx_rx_stock_movements_created_at
    ON rx_stock_movements (created_at DESC);
