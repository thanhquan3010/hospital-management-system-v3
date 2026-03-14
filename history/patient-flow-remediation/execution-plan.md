# Execution Plan: Patient Flow Remediation

Epic: epic-7
Generated: 2026-03-13

## Tracks

| Track | Agent       | Beads (in order)      | File Scope        |
| ----- | ----------- | --------------------- | ----------------- |
| 1     | BlueLake    | bead-1-1 → bead-1-2   | `backend/**`      |
| 2     | GreenCastle | bead-2-1 → bead-2-2   | `frontend/src/app/(discovery|dashboard)/**` |
| 3     | RedStone    | bead-3-1 → bead-3-2   | `frontend/src/app/booking/**`, `backend/**/NotificationService.java` |

## Track Details

### Track 1: BlueLake - Backend Infrastructure & Persistence
**File scope**: `backend/**`
**Beads**:
1. `bead-1-1`: Make discovery endpoints public and fix static resource mapping for avatars in `SecurityConfig.java`.
2. `bead-1-2`: Ensure consistent persistence in `PatientService.java`.

### Track 2: GreenCastle - Frontend Discovery & Dashboard
**File scope**: `frontend/src/app/(discovery|dashboard)/**`
**Beads**:
1. `bead-2-1`: Replace mock data in `departments/page.tsx` and `doctors/[deptId]/page.tsx`.
2. `bead-2-2`: Connect dashboard stats in `dashboard/page.tsx`.

### Track 3: RedStone - Integration & Real-time Notifications
**File scope**: `frontend/src/app/booking/**`, `backend/**/NotificationService.java`
**Beads**:
1. `bead-3-1`: Fix booking logic in `booking/[doctorId]/page.tsx` to use doctorId from URL.
2. `bead-3-2`: Configure WebSocket base URL in `NotificationService.java` and `NotificationBadge.tsx`.

## Cross-Track Dependencies
- Track 2 (bead-2-1) depends on Track 1 (bead-1-1) completing (public endpoints).
- Track 3 (bead-3-1) depends on Track 1 (bead-1-1) for reliable doctor data.
