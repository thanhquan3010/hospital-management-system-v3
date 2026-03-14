# Patient Flow Remediation Plan

Date: 2026-03-13
Skills used: `planning`, `issue-resolution`

## Problem Summary

The patient-facing flow is currently split between real backend state and hardcoded frontend mock data. That produces the reported regressions:

- booking a doctor can land on the wrong doctor details
- successful booking is not reflected consistently after reload
- dashboard and discovery pages still show seeded/mock content
- avatar upload succeeds but the image resource cannot be fetched back reliably
- booking notifications are not visible in the patient UI
- dependent/profile persistence is inconsistent
- post-visit email only covers partial events instead of the complete patient package

## Root Cause Groups

### 1. Mock data overriding persisted data

- `frontend/src/app/departments/page.tsx`
- `frontend/src/app/doctors/[deptId]/page.tsx`
- `frontend/src/app/dashboard/page.tsx`

These pages still render static placeholder content, so the user sees default doctors and stale summaries even when backend data exists.

### 2. Patient identity and booking state are too loosely coupled

- `frontend/src/app/booking/[doctorId]/page.tsx`
- `frontend/src/app/appointments/page.tsx`
- `frontend/src/context/AuthContext.tsx`
- `backend/src/main/java/com/hospital/service/AppointmentService.java`

The flow mixes email-derived UI labels, profile records, and booking state. It needs to rely on actual patient profiles and saved appointments only.

### 3. File serving and notification transport are incomplete

- `backend/src/main/java/com/hospital/config/SecurityConfig.java`
- `frontend/src/app/notifications/page.tsx`
- `frontend/src/components/NotificationBadge.tsx`
- `backend/src/main/java/com/hospital/service/NotificationService.java`

Avatar files are uploaded but not publicly retrievable as image resources, and websocket URLs are hardcoded in the frontend instead of following environment configuration.

### 4. Post-visit communication is only partially implemented

- `backend/src/main/java/com/hospital/service/EmailNotificationListener.java`
- `backend/src/main/java/com/hospital/service/EmailService.java`
- `backend/src/main/resources/templates/email/*`

The system sends booking confirmation and receipt/prescription emails independently, but not a single post-visit patient summary containing invoice, medication, and advice.

## Product Decision Used For This Fix

- Patients can browse departments, doctors, facilities, and schedule availability without logging in.
- Login is required only when saving/managing protected state:
  appointments, dependents, notifications, billing, prescriptions, and profile data.
- Patient forms must never be auto-filled from mock or seed data. They may only be filled from `PatientProfile` records returned by the backend.

## Implementation Plan

1. Make patient read-only discovery endpoints public and remove patient-facing mock data from frontend discovery/dashboard pages.
2. Fix booking so the selected `doctorId` fully controls the booking view and the saved appointment drives subsequent cancel/rebook actions.
3. Fix profile/dependent persistence and avatar retrieval so reload shows the same saved backend state.
4. Restore visible booking notifications in both the page and navbar badge using the environment-derived websocket base URL.
5. Add a post-visit summary email that includes invoice details, prescription details, and doctor advice from the medical record.
6. Verify with targeted backend tests and frontend lint/build checks, then write the implementation outcome into `_bmad-output/03_implementation`.
