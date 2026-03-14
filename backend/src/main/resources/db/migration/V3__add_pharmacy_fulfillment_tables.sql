CREATE TABLE IF NOT EXISTS rx_dispenses (
    id BIGSERIAL PRIMARY KEY,
    prescription_id BIGINT NOT NULL UNIQUE,
    processed_by_user_id BIGINT,
    status VARCHAR(50) NOT NULL,
    fulfillment_notes VARCHAR(1000),
    verified_at TIMESTAMP,
    ready_at TIMESTAMP,
    dispensed_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rx_dispenses_prescription FOREIGN KEY (prescription_id) REFERENCES prescriptions(id),
    CONSTRAINT fk_rx_dispenses_processed_by FOREIGN KEY (processed_by_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS rx_dispense_items (
    id BIGSERIAL PRIMARY KEY,
    dispense_id BIGINT NOT NULL,
    prescription_item_id BIGINT,
    medication_name VARCHAR(255) NOT NULL,
    dosage VARCHAR(255) NOT NULL,
    frequency VARCHAR(255) NOT NULL,
    duration_days INT NOT NULL,
    instructions VARCHAR(1000),
    CONSTRAINT fk_rx_dispense_items_dispense FOREIGN KEY (dispense_id) REFERENCES rx_dispenses(id),
    CONSTRAINT fk_rx_dispense_items_prescription_item FOREIGN KEY (prescription_item_id) REFERENCES prescription_items(id)
);

CREATE INDEX IF NOT EXISTS idx_rx_dispenses_status_created_at ON rx_dispenses (status, created_at);
CREATE INDEX IF NOT EXISTS idx_rx_dispenses_prescription ON rx_dispenses (prescription_id);
CREATE INDEX IF NOT EXISTS idx_rx_dispense_items_dispense ON rx_dispense_items (dispense_id);
