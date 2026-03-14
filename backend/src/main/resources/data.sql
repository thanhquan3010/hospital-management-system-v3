-- Add Initial Admin User (password is 'admin123' bcrypt encoded)
INSERT INTO users (email, password_hash, role, status, created_at)
VALUES ('admin@hospital.com', '$2a$10$alOXdKn4G.BVRlnkkzNI0uroYNzHNpnXI1nuBD9KAwau.FeiMYEuK', 'ADMIN', 'ACTIVE', NOW());

-- Seed departments
INSERT INTO departments (name, description, is_active)
VALUES ('Cardiology', 'Heart and blood vessel diseases', true),
       ('Neurology', 'Disorders of the nervous system', true),
       ('Orthopedics', 'Musculoskeletal system', true),
       ('Pediatrics', 'Medical care of infants, children, and adolescents', true);

-- Seed medications
INSERT INTO medications (name, unit, description, is_active)
VALUES ('Paracetamol 500mg', 'Tablet', 'Fever and pain relief', true),
       ('Amoxicillin 250mg', 'Capsule', 'Antibiotic', true),
       ('Lisinopril 10mg', 'Tablet', 'High blood pressure medication', true),
       ('Ibuprofen 400mg', 'Tablet', 'Anti-inflammatory pain reliever', true),
       ('Metformin 500mg', 'Tablet', 'Type 2 diabetes management', true),
       ('Omeprazole 20mg', 'Capsule', 'Acid reflux and ulcer treatment', true),
       ('Cetirizine 10mg', 'Tablet', 'Antihistamine for allergies', true),
       ('Azithromycin 500mg', 'Tablet', 'Broad-spectrum antibiotic', true);

-- Seed doctor users (password is 'doctor123' bcrypt encoded)
INSERT INTO users (email, password_hash, role, status, created_at)
VALUES ('dr.nguyen@hospital.com', '$2a$10$5oPvwYt6go6V566wio.bEe3Oje3nzzG/wpYSIK8HIZRkpWPE.6MIu', 'DOCTOR', 'ACTIVE', NOW());

INSERT INTO users (email, password_hash, role, status, created_at)
VALUES ('dr.tran@hospital.com', '$2a$10$5oPvwYt6go6V566wio.bEe3Oje3nzzG/wpYSIK8HIZRkpWPE.6MIu', 'DOCTOR', 'ACTIVE', NOW());

