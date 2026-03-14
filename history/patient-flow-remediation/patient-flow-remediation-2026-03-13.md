# Patient Flow Remediation Implementation

Date: 2026-03-13
Status: Completed

## Scope Completed

This remediation addressed the reported patient-flow defects across booking, profile/avatar, notifications, and post-visit email delivery.

## Implemented Changes

### 1. Removed patient-facing mock data from the core browsing flow

- Replaced static department discovery with live data from `GET /api/departments`.
- Replaced static doctor listing with live data from `GET /api/doctors?departmentId=...`.
- Reworked the patient dashboard to read real appointments, profile data, medical records, and prescriptions instead of showing seeded placeholders.

### 2. Corrected booking persistence and doctor selection

- `booking/[doctorId]` now loads the selected doctor from the route and no longer falls back to a mock doctor card.
- Browsing departments, doctors, facilities, and schedule slots is now available without login.
- Login is only required when saving the appointment.
- Booking success now keeps the created appointment in state, allowing:
  - immediate cancel of the new booking
  - immediate "book another visit" reset
  - direct navigation to real saved appointments
- Backend appointment DTOs now expose slot start/end times so patient views show real time windows instead of placeholder slot IDs.
- Backend appointment validation now ensures the chosen slot belongs to the chosen doctor and date.

### 3. Fixed profile/avatar and dependent ownership handling

- Avatar URLs now resolve through shared frontend URL helpers.
- File downloads for avatar images are publicly readable via `GET /api/files/**`, so the browser can display newly uploaded images immediately.
- Patient self profiles are normalized to relationship type `SELF`.
- Dependent deletion is now allowed for the owning patient account while still preventing self-profile deletion.

### 4. Restored booking notifications

- Appointment-created notifications now use `APPOINTMENT_BOOKED`, matching the patient UI expectations.
- Notification websocket clients now derive the SockJS endpoint from environment-aware frontend URL helpers instead of a hardcoded localhost URL.

### 5. Added post-visit email summary

- Payment completion still sends the payment receipt email.
- A new post-visit summary email is now generated on payment completion and includes:
  - invoice line items
  - medication/prescription summary
  - doctor advice derived from the latest medical record
- Added the `post-visit-summary.html` email template and supporting email service method.

### 6. Adversarial edge-case hardening

- Replaced broad public file access with an image-only public route for avatar rendering.
- Removed the unused registration username field and stopped deriving fake patient display names from email local-parts.
- Added explicit invalid-doctor handling and early metadata guards in booking.
- Escaped invoice and prescription HTML fragments before injecting them into post-visit summary emails.
- Added backward-compatible avatar URL normalization for previously stored file paths.

## Verification

### Passed

- Backend: `./mvnw test`
- Frontend targeted lint for modified files:
  `npx eslint src/lib/axios.ts src/components/FileUpload.tsx src/app/notifications/page.tsx src/components/NotificationBadge.tsx src/app/departments/page.tsx "src/app/doctors/[deptId]/page.tsx" src/app/dashboard/page.tsx src/app/profile/page.tsx src/app/appointments/page.tsx "src/app/booking/[doctorId]/page.tsx" src/app/login/page.tsx src/app/register/page.tsx`
- Frontend build: `npm run build`
- Live backend runtime on `8080` was restarted and re-verified for patient profile creation and fetch.

### Known Remaining Repo Debt

- Full-repo `npm run lint` still fails because of many pre-existing unrelated lint violations in untouched admin/utility pages and shared auth/context code.
- Those existing lint failures were not introduced by this remediation and were intentionally kept out of scope for the patient-flow fix pass.
