# Adversarial Remediation — Workstream 2: Security & Authorization Hardening (Completed)

## Overview
This workstream addresses the adversarial finding regarding broken access control (BOLA/IDOR), where earlier roles-based authorization allowed any doctor to view any patient's records. We implemented resource-level ownership guards using Spring Security SpEL expressions.

## Implementation Details

### 1. `SecurityService` Created
A new shared `@Service` (`com.hospital.security.SecurityService`) was created to provide runtime evaluation of resource ownership:
- `isOwnUser(targetUserId)`
- `isOwnProfile(patientProfileId)`
- `hasPatientRelationship(patientProfileId)`: Verifies if the requesting doctor has a confirmed/completed appointment with the patient.
- `isParticipantInConversation(otherUserId)`: Verifies conversation participation.

### 2. Controller Endpoints Hardened
The following controllers were updated to enforce resource-level access instead of just role-based access:

| Controller | Endpoint | Security Guard |
|------------|----------|----------------|
| `MedicalRecordController` | `getByPatient` | `hasRole('ADMIN')` OR `hasRole('STAFF')` OR (`hasRole('DOCTOR')` AND `@securityService.hasPatientRelationship`) |
| `MedicalRecordController` | `getAllergies` | Admins/Staff OR Doctor with Relationship OR `isOwnProfile` |
| `LabResultController` | `getByPatient` | Admins/Staff OR Doctor with Relationship |
| `LabResultController` | `getAbnormal...` | Admins/Staff OR Doctor with Relationship |
| `PatientProfileController` | `getProfileById` | Admins/Staff OR `isOwnProfile` OR Doctor with Relationship |
| `PatientProfileController` | `updateProfile` | Admins/Staff OR `isOwnProfile` |
| `PatientProfileController` | `deleteProfile` | `hasRole('ADMIN')` |
| `MessageController` | `getConversation`| Admins/Staff OR `@securityService.isParticipantInConversation` |
| `MessageController` | `mark...Read` | Admins/Staff OR `@securityService.isParticipantInConversation` |
| `AuditLogController` | All endpoints | Already locked down to `ADMIN` only |

## Next Steps
- Implement **Workstream 3: Data Architecture & Migration** to solidify the database foundation.
