# Phase 12 PR-2 Pharmacy Inventory Implemented

> Status: Implemented
> Date: 2026-03-11
> Scope: Phase 12 inventory, FEFO allocation, and stock movement workflow

## Delivered

### Backend

- Added `RxInventoryBatch`, `RxStockMovement`, and `RxDispenseAllocation` to track medication batches, inventory movements, and dispense-to-batch allocation history.
- Added `V4__add_pharmacy_inventory_tables.sql` to extend pharmacy persistence with quantity requirements, inventory batches, allocation records, and stock movements.
- Added `PharmacyInventoryService` and `PharmacyInventoryController` for inventory overview, batch receipt, manual adjustment, and recent stock movement APIs.
- Wired FEFO allocation into `PharmacyDispenseService` so moving a prescription to `READY_FOR_PICKUP` deducts stock from the earliest-expiring valid batches.
- Added stock return on cancellation from `READY_FOR_PICKUP` so allocated stock is restored with audit and movement history.
- Extended pharmacy DTOs and dashboard stats with quantity-required, allocated-batch detail, and low-stock / near-expiry / expired counts.

### Frontend

- Replaced the pharmacy inventory placeholder with a working `/admin/pharmacy/inventory` screen for overview cards, batch receipt, manual adjustment, and movement history.
- Extended `/admin/pharmacy` to show inventory pressure alongside fulfillment queue metrics.
- Extended `/admin/pharmacy/fulfillment` to show required quantity, allocated quantity, and FEFO batch detail inside dispense records.

## Verification

- Backend: `mvn test` passed with 15 tests after adding inventory service and controller coverage.
- Frontend: targeted `eslint` passed for:
  - `src/app/admin/pharmacy/page.tsx`
  - `src/app/admin/pharmacy/fulfillment/page.tsx`
  - `src/app/admin/pharmacy/inventory/page.tsx`
- Frontend: `npm.cmd run build` passed.

## Not Delivered Yet

- Patient-facing prescription status surface
- Inter-facility transfers and advanced receiving workflows
- Dashboard drill-down pages for expiry and low-stock investigations
- Phase 13 insurance workflow

## Recommended Next Step

Implement the patient-facing prescription status view, then move into Phase 13 eligibility and prior-authorization workflow foundations.
