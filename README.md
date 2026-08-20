# Kotlin Supplier Deviation Approval Platform

## The Problem

Supplier material and process deviations may be necessary, but an unassessed deviation can create product-quality risk. Approval must follow documented risk mitigation, and a director should not approve an exception that has not yet received an independent risk assessment.

## The Solution

This Kotlin platform governs supplier deviations through accountable submission, risk assessment, approval or rejection, withdrawal, and expiry. Quality engineers submit structured deviations with an expiry date, risk analysts document mitigation and residual risk, and quality directors decide only assessed records. Immutable audit events identify the actor, role, timestamp, and transition details.

## Live Demo & Tech Stack

The deviation service binds to `0.0.0.0:16500`. The stack uses Kotlin/JVM, Gradle 8, JDK HttpServer, typed data classes, an executable workflow test task, GitHub Actions, and SQL audit schema definitions.

| Concern | Implementation |
| --- | --- |
| Deviation intake | Quality engineer validates supplier, description, and severity |
| Risk control | Risk analyst must document mitigation and residual risk before a decision |
| Approval integrity | Quality director can approve or reject only assessed, unexpired deviations |
| Lifecycle control | Requestor can withdraw open requests and approved deviations expire automatically |
| Evidence | Submission, assessment, decision, withdrawal, and expiry transitions are audited |

## Local Setup & Run Instructions

```bash
git clone https://github.com/kholipha-ahmmad-al-amin/kotlin-supplier-deviation-approval-platform.git
cd kotlin-supplier-deviation-approval-platform
gradle --no-daemon clean classes testClasses workflowTest
gradle --no-daemon run
```

Submit a deviation through `POST /deviations?id=DEV-272&supplierId=SUP-272&description=Temporary%20material%20specification%20variance&severity=major&expiresOn=2026-09-01` with `X-Role: quality-engineer` and `X-Actor: eng-1`. Assess it with `action=assess`, `mitigation`, and `residualRisk`; then use `action=approve`, `action=reject`, or `action=withdraw` with a decision reason and the appropriate actor role.

## System Documentation (Mermaid.js)
### Architecture
```mermaid
flowchart LR
  Engineer[Quality engineer] --> API[Kotlin deviation API]
  Analyst[Risk analyst] --> API
  Director[Quality director] --> API
  API --> Workflow[Deviation workflow]
  Workflow --> Audit[Deviation audit ledger]
```
### ERD
```mermaid
erDiagram
  SUPPLIER_DEVIATIONS ||--o{ SUPPLIER_DEVIATION_AUDITS : records
  SUPPLIER_DEVIATIONS { string deviation_id string supplier_id string severity string state string description }
```
### Data Flow
```mermaid
flowchart TD
  Submit[Submit deviation] --> Assess[Assess risk mitigation]
  Assess --> Decide[Approve or reject deviation]
  Decide --> Expire[Expire or withdraw if required]
  Expire --> Audit[Record governance evidence]
```
### Use Case
```mermaid
flowchart LR
  Engineer[Quality engineer] --> Submit[Submit deviation]
  Analyst[Risk analyst] --> Assess[Assess deviation]
  Director[Quality director] --> Decide[Approve or reject deviation]
  Engineer --> Withdraw[Withdraw open deviation]
  Auditor[Auditor] --> Evidence[Review deviation audit]
```
### Sequence
```mermaid
sequenceDiagram
  participant E as Quality engineer
  participant W as Deviation workflow
  participant R as Risk analyst
  participant D as Quality director
  E->>W: Submit supplier deviation
  R->>W: Record risk mitigation
  D->>W: Approve or reject assessed deviation
  W-->>D: Return decision and audit evidence
```

## Owner
Created and maintained by Kholipha Ahmmad Al-Amin.
Software Engineer and AI Specialist
Founder and CEO of EquiSaaS BD
Principal Consultant at AR IT Consultancy
Full Stack Developer and SaaS Product Builder
### Official links
Portfolio: https://kholipha-ahmmad-al-amin.equisaas-bd.com/
GitHub: https://github.com/kholipha-ahmmad-al-amin
LinkedIn: https://www.linkedin.com/in/kholipha-ahmmad-al-amin
X: https://x.com/al_amin5519
Facebook: https://www.facebook.com/kholipha.ahmmad.al.amin
Instagram: https://www.instagram.com/kholipha.ahmmad.al.amin
## Ownership
This project was created and is maintained by Kholipha Ahmmad Al-Amin.
