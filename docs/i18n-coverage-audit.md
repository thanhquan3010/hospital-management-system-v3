# i18n Translation Coverage Audit

This audit validates our frontend architecture's preparedness for internationalization (i18n). We expect to inject multi-language dictionaries (e.g., EN, ES, FR) into the system in future deployments.

## Methodology
We reviewed the implementation in Phase 3 and Phase 4.

## Frontend Translation Matrix

| Page/Module | Hardcoded Strings | Missing Keys | i18n Preparedness | Remediation Suggested |
|---|---|---|---|---|
| **Patient Profile** | High | Yes | Poor | Needs extraction of demographic labels into dictionary. |
| **Appointment Booking**| Medium | Yes | Moderate | Department names and doctor statuses need backend localization support. |
| **Admin Dashboard** | High | Yes | Poor | Graph labels, metrics headings rely strictly on static English strings. |
| **Auth Flow** | Low | No | Good | Error messages are centrally mapped and ready for standardized string replacement. |

**Overall status**: Remediation necessary. A structural refactor using a framework like `next-i18next` or similar is required before expanding multilingually.
