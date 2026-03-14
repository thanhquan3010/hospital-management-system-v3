-- V2: Add missing indexes for high-volume lookup optimizations based on Workstream 3

CREATE INDEX IF NOT EXISTS idx_appointments_doc_date ON appointments (doctor_id, appointment_date);
CREATE INDEX IF NOT EXISTS idx_appointments_patient ON appointments (patient_profile_id);
CREATE INDEX IF NOT EXISTS idx_queue_tickets_dept_date_status ON queue_tickets (department_id, queue_date, status);
CREATE INDEX IF NOT EXISTS idx_medical_records_patient ON medical_records (patient_profile_id);
CREATE INDEX IF NOT EXISTS idx_messages_participants ON messages (sender_id, receiver_id);
CREATE INDEX IF NOT EXISTS idx_notifications_user_unread ON notifications (user_id, is_read);
