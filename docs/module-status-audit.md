# HMS v3 Module Status Audit

*Date: March 11, 2026*

This audit categorizes the 25 core service modules in HMS v3 into four levels of implementation depth to provide an honest assessment of the system's current state.

## Classification Definitions

- **Scaffolded**: File exists, ≤1 method has real logic. mostly stubs.
- **Partial**: Some methods have real logic, others are stubs or hardcoded.
- **Functional**: Core CRUD works, connects to DB, but lacks edge cases, complex integrations, or access control.
- **Production-Ready**: Fully tested, validated, handles errors and security properly.

## Module Assessment

| Service Name | Current Status | Honest Functional Description & Notes |
|--------------|----------------|---------------------------------------|
| `AppointmentService` | **Functional** | Handles real appointment booking, slot decrementing, and status updates. |
| `MedicalRecordService` | **Functional** | Real DB CRUD for records and allergies. Lacks resource-level access control. |
| `LabResultService` | **Functional** | Full CRUD for lab results. No permissions or automated follow-ups. |
| `QueueService` | **Functional** | Proper numeric queueing, waiting time estimation, and status transitions. |
| `MessageService` | **Functional** | Real-time conversation tracking and unread counts. |
| `PatientProfileService` | **Functional** | Self and dependent profile CRUD. Weak ownership checks on updates. |
| `NotificationService` | **Functional** | Basic DB notifications. Does not yet trigger cross-module events (e.g., email sending). |
| `AnalyticsService` | **Functional** | Pulls real aggregate data for dashboards and utilization. |
| `SymptomCheckerService` | **Functional** | Keyword/rule-based router. **Honest Name:** Rule-Based Symptom Router (Not AI). |
| `TelemedicineService` | **Functional** | Manages session state and URLs. **Honest Name:** External Link Session Manager (No native video integration). |
| `AuditLogService` | **Functional** | Basic logging. Current implementation sets `userId` to null in many cases. |
| `DepartmentService` | **Functional** | Standard repository passthrough / CRUD. |
| `DoctorService` | **Functional** | Standard repository passthrough / CRUD. |
| `EmailService` | **Scaffolded** | Interface/stub definition likely exists, but heavy reliance on real SMTP setup required. |
| `FacilityService` | **Functional** | Standard repository passthrough / CRUD. |
| `HealthContentService` | **Functional** | Standard repository passthrough / CRUD. |
| `InvoiceService` | **Partial** | Basic creation, but lacks full automated payment integrations. |
| `LoyaltyService` | **Partial** | Point assignment logic exists but gamification ethics are unresolved. |
| `MedicationService` | **Functional** | Standard repository passthrough / CRUD. |
| `PaymentService` | **Partial** | Tracks payment status but needs real gateway integration. |
| `PrescriptionService` | **Functional** | Basic CRUD. Does not yet trigger pharmacy notifications. |
| `ScheduleService` | **Functional** | Core entity logic for doctor availability. |
| `SmartSchedulingService`| **Partial** | Generates flat Mon-Fri 9-17 schedules. **Honest Name:** Template Schedule Generator (Not AI). |
| `AutoRescheduleService` | **Partial** | Mass-cancels appointments, but does not actually reschedule them automatically. |
| `AuthService` (Controllers) | **Functional** | JWT issuance and role parsing works, though endpoint restrictions need hardening. |

## Next Actions
- Refer to the [Security Authorization Matrix](security-authorization-matrix.md) for how the Functional modules are being hardened.
- Integration tests will be prioritized for `AppointmentService` and `PaymentService` to push them toward Production-Ready status.
