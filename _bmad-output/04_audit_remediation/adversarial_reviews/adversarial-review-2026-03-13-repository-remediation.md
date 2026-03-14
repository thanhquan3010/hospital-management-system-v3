# Adversarial Review Remediation

Reviewed source: `adversarial-review-2026-03-13-repository.md`
Date: 2026-03-13
Status: Implemented

## Scope

This remediation pass implemented the critical and high-severity fixes from the adversarial repository review, plus the directly related frontend issues that were in active paths.

## Implemented fixes

- Added resource-level authorization checks for appointments, medical records, lab results, payments, invoices, notifications, and messages.
- Restricted appointment reads and state transitions to the owning patient, assigned doctor, or staff/admin as appropriate.
- Restricted medical record and lab result reads to the owning patient, related doctor, or staff/admin.
- Restricted payment creation and retrieval to the owning patient or staff/admin.
- Enforced invoice-backed payment totals on the backend instead of trusting the client-supplied amount.
- Added authenticated access control to file downloads by removing public `GET /api/files/**` access.
- Hardened file upload validation with extension checks and basic file-signature validation.
- Enforced account status in Spring Security so inactive and banned users do not remain effectively enabled.
- Fixed "my records" and "my lab results" to query by patient user relationship instead of incorrectly treating user IDs as patient profile IDs.
- Restored audit log actor IDs instead of writing null for authenticated actions.
- Changed low-stock notifications to notify admin/staff recipients instead of hardcoding user `1`.
- Fixed the frontend lab-results role check to use `ROLE_*` values.
- Removed the frontend checkout fallback amount and blocked payment creation until an invoice exists.
- Added null-safe insurance claim mapping that was breaking the backend test suite.

## Key files changed

- `backend/src/main/java/com/hospital/security/SecurityService.java`
- `backend/src/main/java/com/hospital/config/SecurityConfig.java`
- `backend/src/main/java/com/hospital/security/UserDetailsImpl.java`
- `backend/src/main/java/com/hospital/controller/AppointmentController.java`
- `backend/src/main/java/com/hospital/controller/MedicalRecordController.java`
- `backend/src/main/java/com/hospital/controller/LabResultController.java`
- `backend/src/main/java/com/hospital/controller/PaymentController.java`
- `backend/src/main/java/com/hospital/controller/InvoiceController.java`
- `backend/src/main/java/com/hospital/controller/NotificationController.java`
- `backend/src/main/java/com/hospital/controller/MessageController.java`
- `backend/src/main/java/com/hospital/service/PaymentService.java`
- `backend/src/main/java/com/hospital/service/FileStorageService.java`
- `backend/src/main/java/com/hospital/service/NotificationService.java`
- `backend/src/main/java/com/hospital/service/MedicalRecordService.java`
- `backend/src/main/java/com/hospital/service/LabResultService.java`
- `backend/src/main/java/com/hospital/service/InvoiceService.java`
- `backend/src/main/java/com/hospital/service/AuditLogService.java`
- `backend/src/main/resources/application-prod.yml`
- `frontend/src/app/payment/checkout/page.tsx`
- `frontend/src/app/lab-results/page.tsx`

## Verification

- Backend: `backend\\.\\mvnw.cmd test` -> passed
- Frontend targeted lint: `npx eslint src/app/payment/checkout/page.tsx src/app/lab-results/page.tsx` -> passed
- Full frontend lint: still has many pre-existing errors outside the touched files and was not fully remediated in this pass

## Remaining risks

- JWTs are still stored in frontend `localStorage`, so XSS remains a session-theft risk.
- File access is now authenticated, but there is still no per-file ownership or role-aware access model.
- Several other endpoints outside this fix set may still need deeper resource-level authorization review.
- The full frontend lint baseline is still unhealthy and should be cleaned up separately.
