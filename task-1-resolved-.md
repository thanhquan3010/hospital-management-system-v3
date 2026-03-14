# Hospital Appointment Booking System v3 - Task List

## Phase 1: Bootstrap
- [x] Initialize Spring Boot project (Java 17, Spring Web, Spring Data JPA, PostgreSQL, Spring Security).
- [x] Initialize Next.js project (Next.js 14, App Router, TypeScript, Tailwind, Ant Design 5).
- [x] Setup Database schema (JPA Entities for User, PatientProfile, Department, Doctor, Schedule, Appointment, etc.).
- [x] Implement robust Authentication (JWT setup, UserDetails, SecurityFilterChain, /api/auth endpoints).
- [x] Add seed data (data.sql or programmatic seeder).

## Phase 2: Core Backend REST APIs
- [x] Patients (`/api/patients`)
- [x] Departments (`/api/departments`)
- [x] Doctors (`/api/doctors`)
- [x] Schedules & Slots (`/api/schedules`) - including generation logic
- [x] Appointments (`/api/appointments`) - booking matching with Patient Profiles & Time Slots

## Phase 3: Patient Frontend
- [x] Set up layout, Ant Design provider, and authentication flow.
- [x] Landing page (`/`)
- [x] Auth pages (`/login`, `/register`)
- [x] Patient Dashboard (`/dashboard`)
- [x] Profile & Dependents (`/profile`, `/dependents`)
- [x] Department/Doctor Browsing (`/departments`, `/doctors/[deptId]`)
- [x] Booking Wizard (`/booking/[doctorId]`)
- [x] My Appointments List & Detail (`/appointments`)

## Phase 4: Admin & Staff Frontend
- [x] Admin Dashboard layout & metrics (`/admin/dashboard`)
- [x] Departments & Doctors CRUD (`/admin/departments`, `/admin/doctors`)
- [x] Schedules UI / Calendar (`/admin/schedules`)
- [x] Master Appointments list & Status management (`/admin/appointments`)
- [x] Check-in System UI (`/admin/checkin`)

## Phase 5: Prescription & Email Integration
- [x] Medications catalog CRUD API & UI (`/admin/medications`)
- [x] Prescription API (Doctor creation of prescriptions)
- [x] Spring Mail implementation for sending prescriptions
- [x] Doctor Frontend (Schedule, Write Prescription, My Prescriptions)

## Phase 6: Polish
- [x] Mock or simple Payments integration (Online vs At Counter)
- [x] Final end-to-end testing
- [x] Cleanup UI/UX animations and styling.
