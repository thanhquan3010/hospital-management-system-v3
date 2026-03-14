# Adversarial Review: Patient Flow Remediation

Date: 2026-03-13
Skill used: `bmad-review-adversarial-general`
Content type reviewed: current patient-flow implementation changes across frontend and backend

## Findings

- Publicly permitting `GET /api/files/**` would expose every uploaded file, not just avatar images.
- Registration asked for a username that the backend ignored completely.
- Login fabricated a fake patient display name from the email local-part.
- Appointment cards still risked showing a misleading hardcoded fee.
- Appointment cards used department names in place of doctor specialty.
- Booking had no explicit invalid-doctor terminal state for stale or broken links.
- Booking could still fail late if doctor metadata was incomplete.
- Post-visit invoice and prescription HTML were built without escaping staff-entered strings.
- Existing avatar URLs needed backward-compatible rewriting when the file endpoint became image-public only.
- Booking success depended on in-page state for slot display instead of preferring backend-confirmed slot times.

## Remediation Applied

- Added a new public image-only endpoint: `/api/files/public/{filename}`.
- Tightened Spring Security so only `/api/files/public/**` is public, not all uploaded files.
- Changed upload responses for image files to return the public image endpoint automatically.
- Added frontend URL normalization so older `/api/files/...` avatar paths are rewritten to `/api/files/public/...`.
- Removed the unused username field from registration.
- Stopped deriving fake patient names from email local-parts during login.
- Updated appointment DTO/view mapping to use `doctorSpecialty` instead of relabeling the department as specialty.
- Removed misleading hardcoded consultation-fee messaging from patient appointment management and booking review.
- Added an explicit "Doctor not found" result state in booking.
- Added early booking guardrails when doctor metadata is incomplete.
- Escaped invoice and prescription HTML fragments before injecting them into the post-visit summary email.
- Preferred backend-confirmed slot times on the booking success state when available.

## Verification

- Frontend targeted lint for all modified patient-flow files: passed.
- Frontend production build: passed.
- Backend test suite: passed.
