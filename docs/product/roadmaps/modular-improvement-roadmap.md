# HMS v3 Modular Improvement Roadmap

This document outlines the strategic plan for transitioning from the initial MVP phases to a production-hardened, modular, and interconnected healthcare ecosystem.

## Strategic Pillars

1.  **Module Interconnection**: 10+ new event contracts for seamless cross-module orchestration.
2.  **Architectural Modularization**: Domain-aligned package restructuring and decomposition of "God Services".
3.  **Production Hardening**: Target 80%+ test coverage, robust email templating, and standardized error handling.
4.  **Patient Experience Revolution**: Real-time queue tracking, "Continue Care" dashboard, and interactive refill flows.
5.  **Intelligence Layer**: Transformation of rule-based "AI" into an automated management command center.

## 12-Week Execution Plan

### Wave 1: Foundation & Connections (Weeks 1-3)
- [x] **1.1 Add 6 new event contracts**: `QueuePositionChangedEvent`, `MedicalRecordUpdatedEvent`, `LabResultAbnormalEvent`, `PaymentCompletedEvent`, `CredentialExpiringEvent`, `StockLowEvent`.
- [x] **1.2 Wire event subscribers across modules**: End-to-end integration with the `NotificationService` and core services.
- [ ] **1.3 Expand test suite**: Reach 40+ unit/integration tests covering core flows.
- [ ] **1.4 Fix EmailService**: Implementation of template engine (Thymeleaf/FreeMarker) and asynchronous sending.
- [ ] **1.5 Standardize error handling**: Consistent global exception handling and API response formats.

### Wave 2: Architectural Refactoring (Weeks 4-6)
- [ ] **2.1 Package restructuring**: Domain-aligned restructuring (core, clinical, pharmacy, hr, analytics).
- [ ] **2.2 Service Decomposition (Phase A)**: Split `InsuranceService` and `InventoryService` into focused domain services.
- [ ] **2.3 Service Decomposition (Phase B)**: Split `HrService` and Pharmacy services.
- [ ] **2.4 API Documentation**: Implementation of Springdoc OpenAPI/Swagger for all modules.

### Wave 3: Patient Experience & Engagement (Weeks 7-9)
- [ ] **3.1 WebSocket Real-time Queue**: Live position tracking for patients via mobile/web.
- [ ] **3.2 "Continue Care" Dashboard**: Unified patient view for prescriptions, visits, and follow-ups.
- [ ] **3.3 Smart Notifications v2**: Multi-channel, actionable notifications for all event types.
- [ ] **3.4 E-commerce Refill Flow**: Simplified prescription refill and pharmacy pickup management.

### Wave 4: Management Intelligence & Reporting (Weeks 10-12)
- [ ] **4.1 Command Center Dashboard**: Real-time KPI visualization for hospital administrators.
- [ ] **4.2 Enhanced Analytics**: Predictive insights with seasonal adjustment and capacity planning.
- [ ] **4.3 Automated Weekly Reports**: Generate and distribute PDF management summaries.
- [ ] **4.4 Advanced Symptom Routing**: Expansion of the rule-based triage system.
