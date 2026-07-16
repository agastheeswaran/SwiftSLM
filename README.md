# SWIFT Intelligent Message Validator

Phase 1 scaffolds a Java 21 / Spring Boot 3 single Maven project for deterministic-first SWIFT validation with AI-assisted findings kept clearly subordinate to authoritative rules.

## Current Deliverable

- Single Maven project with domain-oriented packages under `src/main/java`.
- Common enums for message standard, validation status, stages, severity, rule categories, operators, and MT54x classification.
- Canonical MT/MX-neutral message records and MT54x canonical securities settlement model.
- Validation request, response, and error DTOs.
- Generic MT base models and parser.
- Sequence-aware MT54x parser foundation plus MT540-MT549 classifier.
- Validation pipeline and rule-engine contracts.
- Rule and rule-set JPA entities with optimistic locking.
- Initial Flyway migration for rules, rule sets, validation requests, and validation errors.
- Spring Boot configuration properties for validator, PostgreSQL, Redis, Kafka, and MinIO settings.
- Docker Compose for PostgreSQL, Redis, Kafka KRaft, MinIO, Prometheus, and Grafana.
- Sample MT103, pacs.008, and synthetic MT540-MT549 messages.

## Build

```powershell
mvn test
```

## Design Guardrails

Deterministic validation is authoritative. AI findings must include confidence and model version, be marked as AI-generated, and never override parser, schema, rule, reference-data, duplicate, or linkage failures. Raw messages and sensitive account/customer data must not be logged.

## Local Infrastructure

```powershell
docker compose up -d
```

Development defaults are intentionally not production secrets. Set environment variables before deploying beyond local testing.

## Module Map

```mermaid
flowchart LR
  common --> canonical
  common --> validationApi
  parser --> mtParser --> mt54xParser
  canonical --> validationCore
  validationApi --> validationCore
  validationApi --> ruleEngine
  canonical --> ruleEngine
  common --> ruleManagement
```

## Extension Points

Later phases should add official MT/MX rule packs, secure MX parsing and XSD registry loading, reference-data repositories, duplicate/idempotency stores, settlement linkage services, ONNX model inference, review workflows, REST controllers, and deployment manifests.
"# SwiftSLM" 
