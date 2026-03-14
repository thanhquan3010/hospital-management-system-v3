# Phase 12-16 Operational Modules MVP Implemented

> Status: Implemented
> Date: 2026-03-11

## Summary

This delivery wave closes the remaining Phase 12 pharmacy operations work and lands working MVP slices for Phase 13 Insurance, Phase 14 Hospital Inventory, Phase 15 HR, and Phase 16 shared operational services.

## Delivered

- **Phase 12 complete**
- Pharmacy inventory now supports inter-facility transfer logging with `TRANSFER_OUT` and `TRANSFER_IN` stock movements.
- `/admin/pharmacy` now deep-links staff into low-stock and near-expiry drill-down views.
- `/admin/pharmacy/inventory` now supports status filtering, movement filtering, and transfer actions alongside receive and adjust flows.

- **Phase 13 Insurance MVP**
- Backend entities/services/controllers for `InsPayer`, `InsPolicy`, `InsEligibilityCheck`, `InsPriorAuthorization`, `InsClaim`, `InsClaimLine`, and `InsClaimDenial`.
- Claims are generated from existing invoices and run through rule-based scrub checks before submission.
- `/admin/insurance` is now a working operations console, with route wrappers for `/eligibility`, `/prior-auth`, `/claims`, and `/denials`.

- **Phase 14 Inventory MVP**
- Backend entities/services/controllers for `InvCategory`, `InvItem`, `InvStockLot`, `InvStockMovement`, `InvVendor`, `InvRequisition`, `InvPurchaseOrder`, `InvAsset`, and `InvMaintenanceSchedule`.
- Requisitions can be requested, approved, rejected, and fulfilled from stock; purchase orders can be received into lots with movement tracking.
- `/admin/inventory` is now a working operations console, with route wrappers for `/items`, `/requisitions`, `/purchase-orders`, and `/assets`.

- **Phase 15 HR MVP**
- Backend entities/services/controllers for `HrStaffProfile`, `HrCredential`, `HrShiftTemplate`, `HrShiftAssignment`, and `HrLeaveRequest`.
- Credential expiry now surfaces operationally, and expired credentials block shift assignment.
- `/admin/hr` is now a working operations console, with route wrappers for `/staff`, `/credentials`, `/shifts`, and `/leave`.

- **Phase 16 Shared Services**
- Generic reference lookup APIs now serve patients, invoices, facilities, departments, medications, payers, vendors, and staff option lists.
- `RefDocumentLink` and `/api/reference/attachments` now provide reusable attachment linking for cross-domain workflows.

## Verification

- `mvn test` passed.
- Targeted frontend `eslint` passed for the new admin pages and updated pharmacy pages.
- `npm.cmd run build` passed, including the new Insurance, Inventory, and HR routes.

## Notes

- The new operational modules are intentionally internal-workflow MVPs. They do not attempt live payer integration, advanced procurement orchestration, or AI scheduling.
- Shared services were kept narrow and practical: reference lookups and document links were added because multiple domains needed them immediately.
