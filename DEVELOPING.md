# FINCAP Investment Hub Domain Model Implementation Plan

## Notes
- User provided a comprehensive domain model and implementation guide for an investment platform (Spring Boot, PostgreSQL).
- Entities: Company, CompanyAdmin, InvestmentInstrument, InstrumentDetail, InvestmentRequest, User (KYC snapshot), WebhookConfig, WebhookLog.
- Relationships and constraints are clearly defined (OneToMany, ManyToOne, Embeddable, etc.).
- Enumerations and validation requirements specified.
- Service layer and API endpoint structure provided.
- Security, audit logging, idempotency, and rate limiting are key requirements.
- User requests detailed, clean, and well-organized code with separation of concerns.
- Domain entities have been implemented as per requirements.
- User requested creation of request/response DTOs and addition of JsonType dependency.
- JsonType dependency has been added to pom.xml.
- Company DTOs (request/response) and BaseResponse have been created.
- InvestmentInstrument and InvestmentRequest DTOs have been created.
- Webhook and CompanyAdmin DTOs have been created.
- Implemented BaseRepository and BaseRepositoryImpl for soft delete support.
- Configured custom base repository in JpaConfig.
- Implemented service layer for Company, InvestmentInstrument, InvestmentRequest, and Webhook management.
- Implemented WebhookUtils for payload serialization, signature, and URL validation.
- Implemented scheduled tasks for webhook retries and log cleanup.
- Added OpenAI dependency to pom.xml for AI-powered features.
- Implemented InvestmentAnalysisService for AI-powered investment analysis and recommendations.
- Implemented AiConfig and AiProperties for AI configuration.
- Implemented AiAnalysisController to expose AI-powered endpoints.
- Created unit and integration tests for AI-powered features.
- Documented AI-powered features in AI_FEATURES.md.

## Task List
- [ ] Analyze and confirm directory structure for domain implementation.
- [ ] Create base package structure: `domain`, `repository`, `service`, `web`, `config`.
- [x] Implement all domain entities:
  - [x] Company
  - [x] CompanyAdmin
  - [x] InvestmentInstrument
  - [x] InstrumentDetail (Embeddable)
  - [x] InvestmentRequest
  - [x] User (Embeddable KYC Snapshot)
  - [x] WebhookConfig
  - [x] WebhookLog
- [ ] Define all enumerations (Industry, VerificationStatus, CompanyRole, InstrumentType, KycStatus, RiskProfile, InvestmentStatus, WebhookEvent).
- [ ] Set up JPA relationships and constraints (OneToMany, ManyToOne, Embeddable, validation annotations).
- [ ] Add auditing fields and annotations where required.
- [x] Prepare repository interfaces for all entities.
- [x] Implement BaseRepository and BaseRepositoryImpl for soft delete.
- [x] Configure custom base repository in JpaConfig.
- [x] Review and refine for clean code and separation of concerns.
- [x] Create Company request/response DTOs and BaseResponse.
- [x] Create InvestmentInstrument request/response DTOs.
- [x] Create InvestmentRequest request/response DTOs.
- [x] Add JsonType dependency to pom.xml.
- [x] Create request/response DTOs for Webhook, CompanyAdmin.
- [x] Create request/response DTOs for User (KYC), WebhookLog.
- [x] Implement service layer for Company, InvestmentInstrument, InvestmentRequest, Webhook.
- [x] Implement WebhookUtils for webhook utility functions.
- [x] Implement scheduled tasks for webhook retries and log cleanup.
- [x] Implement API controllers for all services.
- [x] Add request/response DTOs and mappers for controllers.
- [x] Implement input validation and error handling in controllers.
- [x] Configure Spring Security and implement authentication/authorization.
- [x] Write unit and integration tests for services and controllers.
- [x] Add API documentation (Swagger/OpenAPI) and usage examples.
- [x] Add OpenAI dependency to pom.xml.
- [x] Implement AI-powered InvestmentAnalysisService.
- [x] Implement AiConfig and AiProperties for AI configuration.
- [x] Implement AiAnalysisController with endpoints for analysis, comparison, and strategy.
- [x] Test and document AI-powered features.

## Current Goal
Review and finalize AI-powered features.