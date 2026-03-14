CREATE TABLE IF NOT EXISTS ins_payers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    payer_code VARCHAR(255) NOT NULL UNIQUE,
    contact_phone VARCHAR(255),
    contact_email VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ins_policies (
    id BIGSERIAL PRIMARY KEY,
    patient_profile_id BIGINT NOT NULL,
    payer_id BIGINT NOT NULL,
    policy_number VARCHAR(255) NOT NULL UNIQUE,
    member_number VARCHAR(255) NOT NULL,
    plan_name VARCHAR(255) NOT NULL,
    coverage_start DATE NOT NULL,
    coverage_end DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ins_policies_patient FOREIGN KEY (patient_profile_id) REFERENCES patient_profiles(id),
    CONSTRAINT fk_ins_policies_payer FOREIGN KEY (payer_id) REFERENCES ins_payers(id)
);

CREATE TABLE IF NOT EXISTS ins_eligibility_checks (
    id BIGSERIAL PRIMARY KEY,
    policy_id BIGINT NOT NULL,
    appointment_id BIGINT,
    invoice_id BIGINT,
    checked_by_user_id BIGINT,
    status VARCHAR(50) NOT NULL,
    response_summary VARCHAR(1000) NOT NULL,
    checked_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ins_eligibility_policy FOREIGN KEY (policy_id) REFERENCES ins_policies(id),
    CONSTRAINT fk_ins_eligibility_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(id),
    CONSTRAINT fk_ins_eligibility_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    CONSTRAINT fk_ins_eligibility_user FOREIGN KEY (checked_by_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS ins_prior_authorizations (
    id BIGSERIAL PRIMARY KEY,
    patient_profile_id BIGINT NOT NULL,
    policy_id BIGINT,
    appointment_id BIGINT,
    prescription_id BIGINT,
    invoice_id BIGINT,
    requested_by_user_id BIGINT,
    reviewed_by_user_id BIGINT,
    status VARCHAR(50) NOT NULL,
    requested_service VARCHAR(255) NOT NULL,
    service_type VARCHAR(255) NOT NULL,
    justification VARCHAR(1000) NOT NULL,
    notes VARCHAR(1000),
    submitted_at TIMESTAMP,
    decision_at TIMESTAMP,
    expires_at DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ins_prior_auth_patient FOREIGN KEY (patient_profile_id) REFERENCES patient_profiles(id),
    CONSTRAINT fk_ins_prior_auth_policy FOREIGN KEY (policy_id) REFERENCES ins_policies(id),
    CONSTRAINT fk_ins_prior_auth_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(id),
    CONSTRAINT fk_ins_prior_auth_prescription FOREIGN KEY (prescription_id) REFERENCES prescriptions(id),
    CONSTRAINT fk_ins_prior_auth_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    CONSTRAINT fk_ins_prior_auth_requested_by FOREIGN KEY (requested_by_user_id) REFERENCES users(id),
    CONSTRAINT fk_ins_prior_auth_reviewed_by FOREIGN KEY (reviewed_by_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS ins_claims (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    policy_id BIGINT NOT NULL,
    created_by_user_id BIGINT,
    claim_number VARCHAR(255) NOT NULL UNIQUE,
    status VARCHAR(50) NOT NULL,
    total_amount DECIMAL(19, 2) NOT NULL,
    scrub_summary VARCHAR(1000) NOT NULL,
    notes VARCHAR(1000),
    submitted_at TIMESTAMP,
    resolved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ins_claim_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    CONSTRAINT fk_ins_claim_policy FOREIGN KEY (policy_id) REFERENCES ins_policies(id),
    CONSTRAINT fk_ins_claim_created_by FOREIGN KEY (created_by_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS ins_claim_lines (
    id BIGSERIAL PRIMARY KEY,
    claim_id BIGINT NOT NULL,
    invoice_item_id BIGINT,
    description VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    scrub_passed BOOLEAN NOT NULL DEFAULT TRUE,
    scrub_issues VARCHAR(1000),
    CONSTRAINT fk_ins_claim_lines_claim FOREIGN KEY (claim_id) REFERENCES ins_claims(id),
    CONSTRAINT fk_ins_claim_lines_invoice_item FOREIGN KEY (invoice_item_id) REFERENCES invoice_items(id)
);

CREATE TABLE IF NOT EXISTS ins_claim_denials (
    id BIGSERIAL PRIMARY KEY,
    claim_id BIGINT NOT NULL,
    owner_user_id BIGINT,
    status VARCHAR(50) NOT NULL,
    reason_code VARCHAR(255) NOT NULL,
    reason_summary VARCHAR(1000) NOT NULL,
    follow_up_notes VARCHAR(1000),
    due_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP,
    CONSTRAINT fk_ins_claim_denials_claim FOREIGN KEY (claim_id) REFERENCES ins_claims(id),
    CONSTRAINT fk_ins_claim_denials_owner FOREIGN KEY (owner_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS ref_document_links (
    id BIGSERIAL PRIMARY KEY,
    file_metadata_id BIGINT NOT NULL,
    linked_by_user_id BIGINT,
    domain_type VARCHAR(100) NOT NULL,
    domain_entity_id BIGINT NOT NULL,
    label VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ref_document_links_file FOREIGN KEY (file_metadata_id) REFERENCES file_metadata(id),
    CONSTRAINT fk_ref_document_links_user FOREIGN KEY (linked_by_user_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_ins_policies_patient ON ins_policies (patient_profile_id);
CREATE INDEX IF NOT EXISTS idx_ins_eligibility_status ON ins_eligibility_checks (status, created_at);
CREATE INDEX IF NOT EXISTS idx_ins_prior_auth_status ON ins_prior_authorizations (status, created_at);
CREATE INDEX IF NOT EXISTS idx_ins_claim_status ON ins_claims (status, created_at);
CREATE INDEX IF NOT EXISTS idx_ins_claim_denials_status ON ins_claim_denials (status, due_at);
CREATE INDEX IF NOT EXISTS idx_ref_document_links_domain ON ref_document_links (domain_type, domain_entity_id);
