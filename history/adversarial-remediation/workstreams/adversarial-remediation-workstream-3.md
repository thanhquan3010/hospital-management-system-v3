# Adversarial Remediation — Workstream 3: Data Architecture & Migration (Completed)

## Overview
This workstream establishes a solid data foundation by documenting the Entity-Relationship Diagram (ERD), defining index strategies for high-traffic queries, and introducing Flyway for structured database migrations instead of relying solely on Hibernate's auto-DDL in production.

## 1. Entity-Relationship Diagram (Core Module)

```mermaid
erDiagram
    User ||--o{ PatientProfile : "Owns (1:N)"
    User ||--|{ Doctor : "Is a (1:1)"
    Doctor }|--|| Department : "Belongs to"
    PatientProfile ||--o{ Appointment : "Books"
    Doctor ||--o{ Appointment : "Handles"
    Appointment }|--|| Department : "Routed to"
    AppointmentSlot ||--o{ Appointment : "Fulfills"
    Appointment ||--o{ MedicalRecord : "Results in"
    Appointment ||--o{ LabResult : "Requires"
    Appointment ||--o{ Prescription : "Generates"
    QueueTicket ||--|| Appointment : "Corresponds to"
```

## 2. Indexing Strategy

To prevent full table scans as the database grows, the following indexes are targeted via Flyway migrations (`V2__add_indexes.sql`):

| Entity | Fields | Reason |
|--------|--------|--------|
| `appointments` | `(doctor_id, appointment_date)` | High volume lookup by ScheduleService |
| `appointments` | `(patient_profile_id)` | Core dashboard lookup |
| `queue_tickets` | `(department_id, queue_date, status)` | High frequency polling by QueueService |
| `medical_records`| `(patient_profile_id)` | Fast patient history retrieval |
| `messages` | `(sender_id, receiver_id)` | Chat loading |
| `notifications` | `(user_id, is_read)` | Unread badge counters |

## 3. Volume Estimates (Year 1)

| Table | Daily Growth | Annual Est. Records | Size Impact |
|-------|--------------|---------------------|-------------|
| `users` | ~50 | 18,000 | Low |
| `appointments` | ~500 | 180,000 | Medium |
| `messages` | ~2,000 | 730,000 | High |
| `audit_logs` | ~5,000 | 1.8M | High (needs archiving plan) |
| `queue_tickets` | ~500 | 180,000 | Medium |

## 4. Flyway Implementation
- Added `flyway-core` to `pom.xml`.
- Created `V1__baseline_schema.sql` to capture the base structure for standard initialization.
- Created `V2__add_indexes.sql` to apply the index strategy.
- Created `application-prod.yml` where `spring.jpa.hibernate.ddl-auto=validate`, locking down production schemas. Development (`application.yml`) retains `update` + Flyway baseline for speed.

## Next Steps
- Implement **Workstream 4: Test Infrastructure** to guarantee these entities and services work correctly.
