# Patient Profile Runtime Remediation

Date: 2026-03-13
Related skills: `issue-resolution`, `orchestrator`, `playwright`, `bmad-review-adversarial-general`

## Runtime Symptoms Investigated

- Dashboard threw an Axios `500` during the `Promise.all(...)` data load.
- Profile page threw an Axios `500` on `GET /api/patients/me`.
- Profile creation threw an Axios `400` from the frontend and a backend `500` on the live server process depending on which code version was running.

## Confirmed Root Causes

### 1. Live backend on port 8080 was still running stale code

The process serving `http://localhost:8080` was an older backend instance from before the `SELF` relationship-type fix.

Observed live error body on the stale server:

```json
{
  "status": 500,
  "message": "NULL not allowed for column \"RELATIONSHIP_TYPE\" ..."
}
```

That explains the profile creation failure even when valid data was sent.

### 2. Frontend profile form did not match backend validation

The backend requires:

- `fullName`
- `dob`
- `gender`
- `phone`

The profile form treated several of those as optional and also exposed an invalid gender option that does not exist in the backend enum.

### 3. Dashboard was too brittle

The dashboard used `Promise.all`, so one failed request blanked the whole page even when the other patient sections were still recoverable.

### 4. Patient profile read-path needed hardening

To reduce risk from legacy enum data and lazy-loading edge cases:

- custom converters were added for `Gender` and `RelationshipType`
- profile read methods were marked transactional read-only

## Fixes Applied

### Backend

- Added `GenderConverter` and `RelationshipTypeConverter` for safer enum reads.
- Switched `PatientProfile` enum fields to `@Convert(...)` instead of raw `@Enumerated`.
- Added transactional boundaries to:
  - `getMyProfiles`
  - `getProfileById`
  - `createSelfProfile`
  - `createDependentProfile`
  - `updateProfile`
  - `deleteProfile`
- Restarted the backend on `8080` with the current fixed source.

### Frontend

- Profile form now requires:
  - phone number
  - date of birth
  - gender
- Removed the invalid `"Prefer not to say"` gender option.
- Profile page now resets cleanly when no self profile exists instead of leaving stale state.
- Dashboard now uses `Promise.allSettled` so one failing section no longer crashes the entire page.
- Dashboard logs each failed section separately and shows a warning instead of a full-page failure.

## Verification

### API verification on restarted backend

Verified directly on `http://localhost:8080`:

- register patient account: passed
- login: passed
- `POST /api/patients` with valid self profile payload: passed
- `GET /api/patients/me`: passed

### Static verification

- Backend test suite: passed
- Targeted frontend eslint on modified patient-flow files: passed

## Operational Note

If the browser still shows the old `500`/`400` behavior, it means the frontend is pointed at an outdated backend process. The fixed source has already been verified, and the active remediation step is to ensure the running backend instance is the restarted one from this pass.
