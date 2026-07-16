# Rule Configuration and Execution Manual

This guide explains how to configure, govern, and execute validation rules in the SWIFT Intelligent Message Validator.

## Core Principle

Deterministic rules are authoritative. A deterministic `ERROR` or `FATAL` finding cannot be overridden by semantic model findings, anomaly scoring, or human-readable suggestions. AI findings are advisory and must remain marked as AI-generated.

## Rule Object

Rules are represented by `ValidationRule`:

```json
{
  "ruleCode": "MT103-32A-001",
  "ruleName": "Validate settlement currency",
  "messageStandard": "MT",
  "messageFamily": "PAYMENT",
  "messageType": "MT103",
  "messageVersion": "SR2026",
  "category": "REFERENCE_DATA",
  "severity": "ERROR",
  "executionOrder": 100,
  "condition": null,
  "validation": {
    "field": "currency",
    "operator": "IN_REFERENCE_SET",
    "value": "CURRENCY",
    "compareToField": null,
    "values": null
  },
  "error": {
    "code": "INVALID_CURRENCY",
    "message": "Currency is not in the approved currency reference set.",
    "suggestion": "Use an ISO 4217 currency configured in reference data."
  },
  "active": true,
  "version": "1"
}
```

## Supported Rule Categories

| Category | Current executor behavior |
| --- | --- |
| `MANDATORY` | Field must be present and non-blank. |
| `REGEX` / `FORMAT` | Field value must match the configured Java regular expression. |
| `LENGTH` | Supports `MIN_LENGTH`, `MAX_LENGTH`, and `EXACT_LENGTH`. |
| `CROSS_FIELD` | Supports field-to-field equality/inequality and date comparisons. |
| `REFERENCE_DATA` / `CODE_LIST` | Field value must exist in the named reference-data set. |
| `BUSINESS` / `CONDITIONAL` | Supports equality, inequality, numeric comparisons, `IN`, and `NOT_IN`. |
| `CHECKSUM` | Supports `BIC_VALID`, `IBAN_VALID`, `ISIN_VALID`, and basic checksum-present checks. |

Categories such as `DUPLICATE`, `LINKAGE`, `SEMANTIC`, and `ANOMALY` are handled by dedicated platform services rather than generic field-rule executors.

## Addressable Fields

The current field resolver supports these canonical fields directly:

| Field | Source |
| --- | --- |
| `messageType` | `CanonicalSwiftMessage.messageType` |
| `messageVersion` | `CanonicalSwiftMessage.messageVersion` |
| `senderBic` | `CanonicalSwiftMessage.senderBic` |
| `receiverBic` | `CanonicalSwiftMessage.receiverBic` |
| `transactionReference` | `CanonicalSwiftMessage.transactionReference` |
| `settlementDate` | `CanonicalSwiftMessage.settlementDate` |
| `currency` | `CanonicalSwiftMessage.currency` |
| `amount` | `CanonicalSwiftMessage.amount` |

Any other field name is resolved from `CanonicalSwiftMessage.fields`. For example, MT field `20` can be normalized into `fields["field20"]`, and MT54x paths can be normalized into keys such as `GENL.20C.SEME`.

## Operator Usage

### Mandatory Field

```json
{
  "category": "MANDATORY",
  "validation": {
    "field": "transactionReference",
    "operator": "NOT_EMPTY"
  }
}
```

### Regex or Format

```json
{
  "category": "FORMAT",
  "validation": {
    "field": "field20",
    "operator": "MATCHES",
    "value": "^[A-Z0-9]{1,16}$"
  }
}
```

### Length

```json
{
  "category": "LENGTH",
  "validation": {
    "field": "senderBic",
    "operator": "EXACT_LENGTH",
    "value": "11"
  }
}
```

### Numeric Business Rule

```json
{
  "category": "BUSINESS",
  "validation": {
    "field": "amount",
    "operator": "GREATER_THAN",
    "value": "0"
  }
}
```

### Reference Data

```json
{
  "category": "REFERENCE_DATA",
  "validation": {
    "field": "currency",
    "operator": "IN_REFERENCE_SET",
    "value": "CURRENCY"
  }
}
```

### Cross-Field Rule

```json
{
  "category": "CROSS_FIELD",
  "validation": {
    "field": "currency",
    "operator": "FIELD_EQUALS_FIELD",
    "compareToField": "settlementCurrency"
  }
}
```

### Date Rule

```json
{
  "category": "CROSS_FIELD",
  "validation": {
    "field": "settlementDate",
    "operator": "DATE_NOT_IN_PAST"
  }
}
```

### Financial Identifier Rule

```json
{
  "category": "CHECKSUM",
  "validation": {
    "field": "senderBic",
    "operator": "BIC_VALID"
  }
}
```

## Execution Order

Rules execute in stable order:

1. `executionOrder` ascending
2. `ruleCode` ascending

Use gaps such as `100`, `200`, `300` for `executionOrder` so later rules can be inserted without renumbering existing rule packs.

Recommended bands:

| Range | Use |
| --- | --- |
| `100-199` | Mandatory and structure rules |
| `200-299` | Format, regex, length |
| `300-399` | Code-list and reference-data checks |
| `400-499` | Cross-field and date rules |
| `500-599` | Business rules |
| `600-699` | Duplicate and linkage service rules |
| `700-799` | Semantic and anomaly advisory checks |

## Maker-Checker Workflow

Rules are governed through `/api/v1/rules`.

### Create Draft Rule

```powershell
Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/v1/rules `
  -ContentType application/json `
  -Body '{
    "code": "MT103-32A-001",
    "payload": "{\"category\":\"REFERENCE_DATA\",\"validation\":{\"field\":\"currency\",\"operator\":\"IN_REFERENCE_SET\",\"value\":\"CURRENCY\"}}",
    "actor": "maker.user"
  }'
```

The response includes the generated `id`. Use that `id` in the following steps.

### Submit

```powershell
Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/v1/rules/{id}/submit `
  -ContentType application/json `
  -Body '{"actor":"maker.user","reason":"Ready for checker review"}'
```

### Approve

```powershell
Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/v1/rules/{id}/approve `
  -ContentType application/json `
  -Body '{"actor":"checker.user","reason":"Reviewed rule logic and sample results"}'
```

The maker cannot approve their own artifact.

### Publish and Activate

```powershell
Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/v1/rules/{id}/publish `
  -ContentType application/json `
  -Body '{"actor":"publisher.user","reason":"Approved for SR2026"}'

Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/v1/rules/{id}/activate `
  -ContentType application/json `
  -Body '{"actor":"publisher.user","reason":"Activate for DEFAULT_MT"}'
```

## Testing a Rule

The current test endpoint accepts the governed rule payload and returns `PASS` when the request reaches the service:

```powershell
Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/v1/rules/test `
  -ContentType application/json `
  -Body '{
    "code": "MT103-32A-001",
    "payload": "{\"category\":\"REFERENCE_DATA\"}",
    "actor": "maker.user"
  }'
```

For executor-level verification, add JUnit tests similar to `RuleExecutorScenarioTest`. This is the preferred way to prove exact field/operator behavior.

## Reference Data Setup

Reference-data rules depend on named sets. Seed or update a set through `/api/v1/reference-data`.

```powershell
Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/v1/reference-data `
  -ContentType application/json `
  -Body '{
    "setName": "CURRENCY",
    "values": ["USD", "EUR", "GBP", "JPY", "INR"],
    "actor": "reference.maker"
  }'
```

Then use:

```json
{
  "field": "currency",
  "operator": "IN_REFERENCE_SET",
  "value": "CURRENCY"
}
```

## Execution in Validation Flow

The validation pipeline receives `ValidationRequest` through:

- `POST /api/v1/swift/messages/validate`
- `POST /api/v1/swift/messages/validate/mt`
- `POST /api/v1/swift/messages/validate/mx`
- `POST /api/v1/swift/mt54x/validate`

Current validation execution includes parsing, duplicate detection, semantic model advisory checks, audit recording, and Kafka event publication. Rule executor classes are available and tested; production rule-set loading should wire active governed rule payloads into `RuleExecutorRegistry` during the next persistence hardening step.

## Error Output

When a rule fails, executors return `ValidationError`:

```json
{
  "code": "INVALID_CURRENCY",
  "message": "Currency is not in the approved currency reference set.",
  "fieldPath": "currency",
  "stage": "REFERENCE_DATA",
  "source": "RULE_ENGINE",
  "severity": "ERROR",
  "ruleCode": "MT103-32A-001",
  "suggestion": "Use an ISO 4217 currency configured in reference data.",
  "aiGenerated": false,
  "confidence": null,
  "modelVersion": null
}
```

## Safety Rules

- Do not place raw SWIFT messages, account numbers, IBANs, names, or remittance text in rule error messages.
- Do not use arbitrary Java, JavaScript, shell, Python, SQL, or unrestricted expression language in rule payloads.
- Use named reference-data sets instead of embedding long code lists in rules.
- Make effective dates and standards-release versions explicit in rule metadata.
- Keep AI/model findings advisory. Deterministic rule failures remain authoritative.

## Extending the Engine

To add a new rule type:

1. Implement `ValidationRuleExecutor`.
2. Keep the executor deterministic and side-effect free unless it is explicitly a repository/reference lookup.
3. Add the executor to `RuleEngineConfiguration`.
4. Add scenario tests for pass and fail cases.
5. Document the category/operator combination in this manual.

The extension point is intentionally narrow: rule configuration describes what to evaluate, but executable behavior stays in reviewed Java code.
