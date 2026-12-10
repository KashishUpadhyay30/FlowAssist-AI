# FlowAssist AI

**Intelligent Enterprise Support Automation Platform**

[Live demo](https://flowassist-ai-m1jt.onrender.com) · [Source code](https://github.com/KashishUpadhyay30/FlowAssist-AI)

FlowAssist AI is an independent, internship-inspired Java full-stack prototype that automates support-ticket triage while keeping sensitive decisions under human review. It combines LLM-based classification with deterministic routing, policy lookup and approval rules.

## Features

- Create, search and filter support tickets in a React dashboard.
- Classify tickets by category and priority using Spring AI and GPT-OSS 20B through Groq.
- Route tickets to the appropriate department and retrieve a matching fictional company policy.
- Enforce backend guardrails for financial, security and critical requests.
- Require human review when an LLM request fails; fall back to deterministic classification.
- Record local approval/rejection decisions, resolution status, processing latency and execution audit events.
- Persist local records using H2; an optional MySQL profile is included.

## Technology stack

| Layer | Technologies |
|---|---|
| Frontend | React, JavaScript, CSS, Vite |
| Backend | Java 21, Spring Boot, REST APIs, Jakarta Validation |
| AI integration | Spring AI, Groq, GPT-OSS 20B |
| Persistence | Spring Data JPA, Hibernate, H2; optional MySQL |
| Build and testing | Maven, npm, JUnit 5 |
| Deployment | Docker, Render |

## Architecture

```mermaid
flowchart TD
    A[React dashboard] -->|HTTP and JSON| B[TicketController]
    B --> C[TicketService]
    C --> D[AiTriage]
    D -->|AI enabled| E[Groq LLM]
    D -->|Offline or failure| F[Rules engine]
    E --> C
    F --> C
    C --> G[PolicyCatalog]
    C --> H[Backend guardrails and approval workflow]
    H --> I[TicketRepository]
    I --> J[(H2 database)]
```

The LLM returns a structured category and priority. The Java service selects a policy and department, checks whether review is required and persists the result. The model cannot execute external actions or bypass backend approval checks for rule-detected sensitive cases.

## Try the demo

Open the [public dashboard](https://flowassist-ai-m1jt.onrender.com), choose a sample ticket, create it and select **Run intelligent triage**. Review the recommendation, policy and audit trail. Approve or reject the ticket when required.

| Sample | Category | Priority | Department |
|---|---|---|---|
| Duplicate payment | BILLING | HIGH | Finance |
| Password reset | ACCOUNT | LOW | IT Support |
| Application outage | TECHNICAL | CRITICAL | Engineering |

The public demo runs in **rule-based mode** to protect API quota. It uses an in-memory H2 database, so data may reset when the service restarts. The free hosting instance may take time to wake up. Use fictional tickets only; the demo is shared and does not authenticate users.

## Run locally

Prerequisites: Java 21, Maven 3.9 or newer, Node.js 22 (22.12+), npm and Git.

```powershell
git clone https://github.com/KashishUpadhyay30/FlowAssist-AI.git
cd FlowAssist-AI
cd backend
mvn spring-boot:run
```

In a second terminal, starting from the repository root:

```powershell
cd frontend
npm ci
npm run dev
```

Open http://localhost:5173. The backend health endpoint is http://localhost:8080/api/health. Vite proxies API calls to the local Java backend.

### Optional: enable Groq LLM processing

Create a Groq API key at https://console.groq.com/keys. Stop the backend and run the following in the backend terminal. At the prompt, paste only the API key; never put the key in a source file or commit.

```powershell
$secret = Read-Host 'Groq API key' -AsSecureString
$env:OPENAI_API_KEY = [System.Net.NetworkCredential]::new('', $secret).Password.Trim()
$env:SPRING_AI_OPENAI_API_KEY = $env:OPENAI_API_KEY
$env:SPRING_AI_OPENAI_CHAT_API_KEY = $env:OPENAI_API_KEY
$env:SPRING_AI_OPENAI_BASE_URL = 'https://api.groq.com/openai'
$env:SPRING_AI_OPENAI_CHAT_BASE_URL = 'https://api.groq.com/openai'
$env:SPRING_AI_OPENAI_CHAT_COMPLETIONS_PATH = '/v1/chat/completions'
$env:OPENAI_MODEL = 'openai/gpt-oss-20b'
$env:FLOWASSIST_AI_ENABLED = 'true'
mvn spring-boot:run
```

The variable names reflect Spring AI's OpenAI-compatible integration, even when Groq is the provider. Provider availability and quotas apply. Only synthetic ticket text should be sent to the provider.

Processing modes: `LLM` (successful model classification), `RULE_BASED` (offline), and `RULE_FALLBACK` (model request or response processing failed). To run offline again, stop the backend, set `FLOWASSIST_AI_ENABLED` to `false` and restart.

### Optional: MySQL

Create a database named `flowassist`, configure `MYSQL_USER` and `MYSQL_PASSWORD` as environment variables and set `SPRING_PROFILES_ACTIVE=mysql` before starting the backend. Set `MYSQL_URL` if needed. The MySQL profile is included but has not been verified in the demonstrated workflow.

## REST API

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Service status and AI configuration |
| GET | `/api/tickets` | List tickets |
| GET | `/api/tickets/{id}` | Get ticket details |
| POST | `/api/tickets` | Create a ticket (title and description) |
| POST | `/api/tickets/{id}/process` | Process an open ticket |
| POST | `/api/tickets/{id}/decision` | Record approval or rejection (`approved`: true/false) |
| POST | `/api/tickets/{id}/resolve` | Resolve an assigned or approved ticket |

## Testing and validation

Run `mvn test` in `backend`. The local test run passed all six JUnit tests (four rule tests and two service integration tests), covering payment approval, routine account routing, critical outages, guardrail checks and status transitions. A local Groq test also successfully routed a membership-renewal complaint to Finance with BILLING and HIGH classifications.

## Deployment

The multi-stage Dockerfile builds the React frontend, includes the static assets in the Spring Boot JAR, and runs the application as a single web service on Render. The public service uses `/api/health` as its health check and disables external LLM calls.

## Limitations and future work

This is a controlled AI-assisted prototype, not an autonomous multi-agent system. Policy retrieval is a category-based lookup, not semantic/vector RAG. Approvals are local status changes and do not issue refunds, reset passwords or perform external transactions. Future improvements include authentication and role-based access, rate limiting, semantic retrieval, evaluation datasets, and production monitoring.
