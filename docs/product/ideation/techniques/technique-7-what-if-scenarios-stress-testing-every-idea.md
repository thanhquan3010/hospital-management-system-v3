# ⚡ TECHNIQUE 7: What If Scenarios — Stress-Testing Every Idea

| What If... | Impact on System | Module Response |
|------------|-----------------|-----------------|
| What if 5,000 patients try to book simultaneously on a holiday Monday? | System crash, double bookings | → **WebSocket Real-Time Sync**, distributed locking, booking queue |
| What if a doctor gets sick and cancels all appointments today? | 50 patients stranded | → **Auto-Rescheduling Engine** — notify patients, offer alternatives |
| What if a patient has a medical emergency during telemedicine? | Liability, safety | → **Emergency Protocol Module** — auto-alert nearest hospital, log incident |
| What if the hospital expands to 3 branches? | Single-tenant architecture breaks | → **Multi-Facility Architecture** with shared patient records |
| What if Vietnam mandates digital health ID integration? | Compliance requirement | → **External Integration Module** with pluggable adapters |
| What if a patient doesn't speak Vietnamese or English? | Accessibility barrier | → **Multi-Language Module** with at least 3 languages |
| What if 90% of patients are elderly with poor tech skills? | Low adoption | → **Simplified UI Mode** + **SMS-Only Booking** fallback |

---
