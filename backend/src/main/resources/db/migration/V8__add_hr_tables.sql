CREATE TABLE IF NOT EXISTS hr_staff_profiles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT UNIQUE,
    department_id BIGINT,
    facility_id BIGINT,
    full_name VARCHAR(255) NOT NULL,
    staff_code VARCHAR(255) NOT NULL UNIQUE,
    role_title VARCHAR(255) NOT NULL,
    phone VARCHAR(255),
    email VARCHAR(255),
    skills_summary VARCHAR(1000),
    training_summary VARCHAR(1000),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hr_staff_profiles_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_hr_staff_profiles_department FOREIGN KEY (department_id) REFERENCES departments(id),
    CONSTRAINT fk_hr_staff_profiles_facility FOREIGN KEY (facility_id) REFERENCES facilities(id)
);

CREATE TABLE IF NOT EXISTS hr_credentials (
    id BIGSERIAL PRIMARY KEY,
    staff_profile_id BIGINT NOT NULL,
    credential_type VARCHAR(255) NOT NULL,
    credential_number VARCHAR(255) NOT NULL,
    issuing_authority VARCHAR(255),
    issued_at DATE,
    expiry_date DATE NOT NULL,
    notes VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hr_credentials_staff FOREIGN KEY (staff_profile_id) REFERENCES hr_staff_profiles(id)
);

CREATE TABLE IF NOT EXISTS hr_shift_templates (
    id BIGSERIAL PRIMARY KEY,
    department_id BIGINT,
    facility_id BIGINT,
    name VARCHAR(255) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_hr_shift_templates_department FOREIGN KEY (department_id) REFERENCES departments(id),
    CONSTRAINT fk_hr_shift_templates_facility FOREIGN KEY (facility_id) REFERENCES facilities(id)
);

CREATE TABLE IF NOT EXISTS hr_shift_assignments (
    id BIGSERIAL PRIMARY KEY,
    staff_profile_id BIGINT NOT NULL,
    shift_template_id BIGINT NOT NULL,
    assigned_by_user_id BIGINT,
    shift_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    notes VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hr_shift_assignments_staff FOREIGN KEY (staff_profile_id) REFERENCES hr_staff_profiles(id),
    CONSTRAINT fk_hr_shift_assignments_template FOREIGN KEY (shift_template_id) REFERENCES hr_shift_templates(id),
    CONSTRAINT fk_hr_shift_assignments_user FOREIGN KEY (assigned_by_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS hr_leave_requests (
    id BIGSERIAL PRIMARY KEY,
    staff_profile_id BIGINT NOT NULL,
    reviewed_by_user_id BIGINT,
    leave_type VARCHAR(255) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    reason VARCHAR(1000) NOT NULL,
    review_notes VARCHAR(1000),
    reviewed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hr_leave_requests_staff FOREIGN KEY (staff_profile_id) REFERENCES hr_staff_profiles(id),
    CONSTRAINT fk_hr_leave_requests_user FOREIGN KEY (reviewed_by_user_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_hr_credentials_expiry ON hr_credentials (expiry_date);
CREATE INDEX IF NOT EXISTS idx_hr_shift_assignments_date ON hr_shift_assignments (shift_date, status);
CREATE INDEX IF NOT EXISTS idx_hr_leave_requests_status ON hr_leave_requests (status, created_at);
