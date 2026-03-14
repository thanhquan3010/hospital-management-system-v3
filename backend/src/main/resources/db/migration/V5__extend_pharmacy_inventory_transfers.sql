CREATE INDEX IF NOT EXISTS idx_rx_inventory_batches_lookup
    ON rx_inventory_batches (medication_id, facility_id, batch_number, expiry_date);
