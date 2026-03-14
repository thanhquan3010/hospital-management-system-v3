# Phase 12-16 Implementation Plan

> Status: In Progress
> Date: 2026-03-11
> Source: `../01_ideation/sessions/brainstorming-session-2026-03-11-120300.md`

## Goal

Turn the Phase 12-16 brainstorming session into an executable delivery plan that fits the current HMS v3 codebase instead of assuming a greenfield rewrite.

## Progress Update - 2026-03-11

- Phase 0 hardening is partially implemented: new Flyway migration for pharmacy fulfillment, structured API errors, admin shell placeholders, and new-domain test coverage are in place.
- Phase 12 PR-1 is implemented: prescription-created events now open pharmacy fulfillment work, staff can verify or dispense from `/admin/pharmacy`, and doctors can see pharmacy status on `/doctor/prescriptions`.
- Phase 12 PR-2 is implemented: pharmacy batch inventory, FEFO stock allocation on `READY_FOR_PICKUP`, cancellation stock return, stock movement logging, and `/admin/pharmacy/inventory` are now live.
- Patient-facing prescription status is implemented: patients can now open `/prescriptions` to track pharmacy status, and the route is surfaced from the main navigation and patient dashboard.
- Notification deep-linking is implemented: pharmacy status notifications now route patients into `/prescriptions?prescriptionId=...`, auto-open the matching record, and mark unread notifications as read from both the badge menu and notifications center.
- Phase 12 completion pass is implemented: pharmacy inventory now supports inter-facility transfer logging, movement filtering, and dashboard drill-down links for low-stock and near-expiry review.
- Phase 13 MVP is implemented: internal insurance operations now include payer/policy setup, eligibility checks, prior authorization workflow, claim generation from invoices with scrub summaries, denial tracking, and `/admin/insurance` plus subroutes.
- Phase 14 MVP is implemented: hospital inventory now includes category/item setup, stock lots and movements, requisitions with approval/fulfillment, purchase orders with receiving, assets, maintenance schedules, and `/admin/inventory` plus subroutes.
- Phase 15 MVP is implemented: HR now includes staff profiles, credential tracking with expiry visibility, shift templates and assignments, leave approvals, and `/admin/hr` plus subroutes.
- Phase 16 shared operational services are implemented as first-use shared seams: reference lookup APIs now power Insurance, Inventory, and HR forms, and generic document-link APIs are available via `RefDocumentLink`.

## Current Codebase Anchors

- Backend is a flat Spring Boot package structure under `backend/src/main/java/com/hospital` with shared `entity`, `repository`, `dto`, `service`, `controller`, `event`, and `security` packages.
- Frontend is a Next.js App Router app under `frontend/src/app`, with operational staff work currently living under `/admin/*` and doctor workflows under `/doctor/*`.
- Roles are currently `PATIENT`, `DOCTOR`, `STAFF`, and `ADMIN`. There is no dedicated pharmacist, HR, procurement, or claims role yet.
- Existing pharmacy-adjacent building blocks already exist: `Medication`, `Prescription`, `PrescriptionItem`, doctor prescription pages, notification events, audit logs, email templates, and admin medication management.
- Cross-module events already use Spring `ApplicationEventPublisher` plus `@EventListener`; Flyway exists but schema ownership is still mixed with Hibernate auto-update.

## Planning Rules

1. Keep the current package layout for the next delivery wave. Do not spend Phase 12 on a full backend refactor.
2. Prefix new classes and tables by domain to stay readable inside the flat layout: `Rx*`, `Ins*`, `Inv*`, `Hr*`, `Ref*`, `Wf*` and `rx_*`, `ins_*`, `inv_*`, `hr_*`, `ref_*`, `wf_*`.
3. Treat Flyway migrations as the source of truth for every new domain table from this point forward.
4. Use `STAFF` and `ADMIN` for the first operational portals. Add finer-grained roles only after the workflows stabilize.
5. Every multi-step workflow must include four things on day one: audit log entry, status enum, notification trigger, and controller-level authorization.
6. Build generic shared services only after at least two domains need them. Avoid premature abstraction.

## Phase 0 - Foundation Hardening

Estimated effort: 1 week

| Area | Work | Output |
|------|------|--------|
| Schema discipline | Add new migrations for every operational domain instead of relying on Hibernate updates | `db/migration/V3__*.sql` onward |
| Error model | Introduce domain exceptions and consistent API error payloads for new modules | `exception` package + controller advice updates |
| Naming convention | Standardize prefixes for classes, DTOs, enums, repos, routes, and tables | Short architecture note inside this file's implementation PR |
| Auth model | Keep initial access under `ROLE_ADMIN` and `ROLE_STAFF`; use `ROLE_DOCTOR` only where physician action is required | Updated `@PreAuthorize` usage |
| UI shell | Reserve admin routes and menu entries for Pharmacy, Insurance, Inventory, and HR | `frontend/src/app/admin/layout.tsx` |
| Test templates | Add one service test and one controller test template for the new domain modules | `backend/src/test/java/com/hospital/...` |

### Exit Criteria

- New modules can be added without schema drift.
- New API errors return predictable status codes.
- Admin navigation has visible placeholders for the next domains.
- The team agrees that new operational staff features ship under `STAFF`/`ADMIN` first.

## Phase 12 - Pharmacy Management

Estimated effort: 4 weeks

### Outcome

Convert the current doctor-only prescription feature into an operational pharmacy workflow with fulfillment status, batch inventory, and FEFO-based dispensing.

### Scope

- Reuse `Prescription` as the clinical order.
- Add pharmacy fulfillment as a separate operational layer rather than overloading the existing prescription entity.
- Extend the current `Medication` catalog instead of replacing it.

### Backend Deliverables

| Slice | Work |
|------|------|
| Fulfillment workflow | Add `RxDispense`, `RxDispenseItem`, and `RxDispenseStatus` to track verification, ready-for-pickup, dispensed, cancelled |
| Batch inventory | Add `RxInventoryBatch` and `RxStockMovement` with lot number, expiry date, quantity on hand, facility, and movement type |
| Allocation logic | Create FEFO allocation service that reserves the earliest-expiring valid batch when dispensing |
| Operational APIs | Add controllers/services for pharmacy dashboard, fulfillment queue, dispense action, inventory batches, stock adjustments, and expiry alerts |
| Event integration | On `PrescriptionCreatedEvent`, create a pending fulfillment record and notify staff; on dispense completion, notify patient |
| Audit/compliance | Log dispense, stock adjustment, override, and cancellation actions through `AuditLogService` |

### Frontend Deliverables

| Route | Work |
|------|------|
| `/admin/pharmacy` | KPI dashboard for pending prescriptions, low stock, near expiry, and dispensed today |
| `/admin/pharmacy/fulfillment` | Queue view for verify, reserve, dispense, and cancel actions |
| `/admin/pharmacy/inventory` | Batch inventory table, manual adjustments, expiry alerts |
| `/doctor/prescriptions` | Show pharmacy fulfillment status to doctors |
| Patient-facing status | Surface ready/dispensed status through the existing patient-facing prescription area before building a separate medication portal |

### Data Model Notes

- Keep `Prescription` immutable after clinical creation except for lightweight display fields already present.
- Store operational state in `RxDispense*` tables, not in `Prescription`.
- Use `rx_*` table prefixes so pharmacy operational data is easy to isolate later.

### Done When

- A doctor-created prescription automatically appears in a pharmacy queue.
- Pharmacy staff can allocate stock, dispense, and record batch usage.
- Patients receive a ready/dispensed notification.
- FEFO warnings and low-stock alerts are visible in the admin pharmacy dashboard.

## Phase 13 - Insurance and Revenue Cycle

Estimated effort: 4 weeks

### Outcome

Move from billing-only flows to payer-aware eligibility, prior authorization, claim creation, and denial handling.

### Backend Deliverables

| Slice | Work |
|------|------|
| Eligibility | Add `InsPayer`, `InsPolicy`, and `InsEligibilityCheck` tied to patient and appointment/invoice context |
| Prior authorization | Add `InsPriorAuthorization` with workflow states for requested, submitted, approved, denied, expired |
| Claims | Add `InsClaim`, `InsClaimLine`, and `InsClaimStatus` linked to invoices, prescriptions, and procedures |
| Claim scrubbing | Build rule-based validators before submission; keep AI coding assistance out of MVP |
| Denials | Add `InsClaimDenial` and follow-up actions with deadlines and status tracking |
| Analytics | Extend analytics service with clean claim rate, denial rate, and prior auth turnaround |

### Frontend Deliverables

| Route | Work |
|------|------|
| `/admin/insurance` | Revenue-cycle dashboard and work queue summary |
| `/admin/insurance/eligibility` | Eligibility search and history |
| `/admin/insurance/prior-auth` | Prior authorization queue and detail page |
| `/admin/insurance/claims` | Claim list, scrub results, submit/resubmit actions |
| `/admin/insurance/denials` | Denial triage board with due dates and owner |

### Integration Notes

- Start with internal workflow tracking only. Do not attempt real payer APIs until the internal model is stable.
- Use the existing invoice/payment entities as the financial source of truth.
- Reuse notifications for auth approvals, claim denials, and missing documentation.

### Done When

- Staff can verify coverage before service.
- Expensive prescriptions or procedures can enter a prior-auth workflow.
- Claims can be generated from invoices, scrubbed, submitted internally, and tracked through denial resolution.

## Phase 14 - Hospital Inventory and Supply Chain

Estimated effort: 4 weeks

### Outcome

Generalize inventory control beyond medications into hospital consumables, requisitions, vendors, and key equipment tracking.

### Backend Deliverables

| Slice | Work |
|------|------|
| Core inventory | Add `InvItem`, `InvStockLot`, `InvStockMovement`, and `InvCategory` |
| Department requests | Add `InvRequisition` and approval states for staff-to-procurement requests |
| Procurement | Add `InvVendor`, `InvPurchaseOrder`, and receiving workflow |
| Equipment | Add `InvAsset` and `InvMaintenanceSchedule` for high-value devices |
| Analytics | Add par-level alerts, stockout risk, waste, and vendor scorecard metrics |

### Frontend Deliverables

| Route | Work |
|------|------|
| `/admin/inventory` | Stock KPIs, stockout alerts, wastage summary |
| `/admin/inventory/items` | Item catalog and current stock |
| `/admin/inventory/requisitions` | Department request queue and approvals |
| `/admin/inventory/purchase-orders` | PO creation, receiving, vendor status |
| `/admin/inventory/assets` | Equipment lifecycle and maintenance calendar |

### Integration Notes

- Keep pharmacy inventory separate from general inventory tables in v1; connect them later through shared reporting.
- Reuse facility references from the existing multi-facility work.
- Reuse notifications for approvals, low stock, overdue receiving, and maintenance due alerts.

### Done When

- Departments can request stock through the portal.
- Procurement can create and receive purchase orders.
- Stock movements are auditable and visible by item and facility.
- Critical equipment has a maintenance schedule inside the system.

## Phase 15 - Staff HR and Workforce

Estimated effort: 4 weeks

### Outcome

Add workforce management for credentials, shifts, leave, and staff operational visibility without rebuilding the entire auth system.

### Backend Deliverables

| Slice | Work |
|------|------|
| Staff records | Add `HrStaffProfile`, `HrCredential`, `HrTrainingRecord`, and `HrSkill` |
| Scheduling | Add `HrShiftTemplate`, `HrShiftAssignment`, and `HrShiftSwapRequest` |
| Leave/self-service | Add `HrLeaveRequest` and approval flow |
| Compliance | Credential expiry tracking and scheduling guard hooks |
| Analytics | Overtime, burnout indicators, coverage gaps, and labor-cost summaries |

### Frontend Deliverables

| Route | Work |
|------|------|
| `/admin/hr` | Workforce dashboard and compliance summary |
| `/admin/hr/credentials` | Credential tracking and expiry alerts |
| `/admin/hr/shifts` | Shift planning, assignment, and swap queue |
| `/admin/hr/leave` | Leave approval board |
| `/admin/hr/staff` | Staff profile and skills matrix management |

### Integration Notes

- Do not introduce new login roles yet; represent pharmacists, HR clerks, and procurement clerks as `STAFF`.
- Integrate credential checks with the existing doctor/staff scheduling flows before attempting AI rostering.
- Burnout analytics should stay rule-based first and use existing predictive analytics later.

### Done When

- Staff credentials and expiries are centrally visible.
- Shifts, swaps, and leave requests are handled in-system.
- Expired credentials can block scheduling or surface a warning before assignment.

## Phase 16 - Shared Operational Services

Estimated effort: 3 weeks, partially overlapping Phases 13-15

### Outcome

Introduce only the shared abstractions that are justified by Phase 12-15 implementation work.

### Deliverables

| Service | Practical scope |
|--------|------------------|
| Reference data service | Shared access patterns for payers, drug catalogs, facility-aware lookups, vendor master data |
| Workflow engine | Start with concrete workflow tables only if prior auth and requisition approvals now share the same state-machine pattern |
| Document linking | Reuse `FileMetadata` where possible; add linking tables for claims, credentials, and procurement attachments |
| Event cleanup | Move listeners out of monolithic services where needed and standardize event payload naming |
| Dashboard composition | Extract repeated admin dashboard cards/tables only after two or more domains duplicate the same UI pattern |

### Important Constraint

Do not build a generic workflow engine, reference catalog, or widget framework before the domain modules produce a real second use case. Shared services are phase outcomes, not phase prerequisites.

### Done When

- Shared lookup data is not duplicated across Pharmacy, Insurance, Inventory, and HR.
- Repeated attachment handling is standardized.
- Cross-domain events are easy to trace and extend.

## Suggested Sprint Order

| Sprint | Focus |
|-------|-------|
| Sprint 0 | Phase 0 hardening, route placeholders, migration discipline |
| Sprint 1 | Pharmacy fulfillment workflow |
| Sprint 2 | Pharmacy inventory, FEFO, notifications |
| Sprint 3 | Insurance eligibility and prior auth |
| Sprint 4 | Claims, scrubbing, denials |
| Sprint 5 | Inventory catalog, requisitions, stock movement |
| Sprint 6 | Procurement and equipment lifecycle |
| Sprint 7 | HR credentials and staff records |
| Sprint 8 | HR shifts, leave, workforce analytics |
| Sprint 9 | Shared services justified by earlier phases |

## Immediate Next Tickets

1. Add richer stock operations such as inter-facility transfers, batch merge rules, and receiving history filters.
2. Add expiry-detail and low-stock drill-down actions from the pharmacy dashboard cards.
3. Deep-link prescription-ready notifications directly into the new patient prescription route.
4. Start the Phase 13 internal workflow model for eligibility and prior authorization.
