
# FlowAssist AI 2.0

### Agentic RAG-Based Enterprise Support Automation Platform

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-Backend-6DB33F?style=for-the-badge&logo=springboot)
![React](https://img.shields.io/badge/React-Frontend-61DAFB?style=for-the-badge&logo=react)
![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1?style=for-the-badge&logo=mysql)
![Groq](https://img.shields.io/badge/Groq-Generative_AI-F55036?style=for-the-badge)
![Docker](https://img.shields.io/badge/Docker-Deployment-2496ED?style=for-the-badge&logo=docker)
![Tests](https://img.shields.io/badge/Tests-13_Passed-success?style=for-the-badge)

## Overview

FlowAssist AI 2.0 is an intelligent, full-stack enterprise service desk prototype that combines Generative AI, Retrieval-Augmented Generation (RAG), agentic tool calling, and deterministic business workflows to automate support ticket processing.

The platform intelligently classifies incoming support requests, determines their priority, retrieves relevant organizational policies, and generates evidence-based recommendations using Groq-powered large language models.

Sensitive decisions are governed by backend guardrails and human-in-the-loop approval, ensuring accountable workflow automation.

### Live Demo

[Launch FlowAssist AI](https://flowassist-ai-m1jt.onrender.com)

> The hosted demo may display an earlier version until the latest deployment is completed.

> This project uses fictional enterprise policies and synthetic ticket data. No real refunds, password resets, or external transactions are executed.

---

## Key Features

### Intelligent Ticket Management

- Automated ticket classification and priority assignment.
- Department routing based on organizational policies.
- Searchable ticket dashboard with status-based filtering.
- Human approval and rejection workflow.
- Persistent ticket history and execution audit logs.

### Retrieval-Augmented Generation (RAG)

- Enterprise policy knowledge base.
- TF-IDF-based sparse vector representation.
- Cosine similarity-based document ranking.
- Top-K policy retrieval.
- Evidence-grounded LLM recommendations.
- Source citations and citation ID validation.
- Extractive fallback when generation fails.

### Agentic AI

- Dynamic tool selection using Groq function calling.
- Read-only tool execution.
- Bounded agent execution loop.
- Separate tool selection and final response generation.
- Evidence-based decision support.
- Automatic fallback to the standard RAG workflow.

### Responsible AI and Reliability

- Human-in-the-loop approval.
- Deterministic backend guardrails.
- Restricted agent permissions.
- Source citation validation.
- Rule-based fallback when the LLM is unavailable.
- Transparent execution audit trail.
- AI-generated advisory disclaimers.

---

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React.js, JavaScript, CSS, Vite |
| Backend | Java 21, Spring Boot |
| AI Framework | Spring AI |
| Large Language Model | Groq GPT-OSS 20B |
| Agentic AI | Groq Function Calling, Java HTTP Client |
| RAG | TF-IDF, Cosine Similarity, Top-K Retrieval |
| Database | MySQL, H2 |
| ORM | Spring Data JPA, Hibernate |
| API Architecture | REST APIs, JSON |
| Data Processing | Jackson |
| Testing | JUnit, Maven |
| Deployment | Docker, Render |
| Version Control | Git, GitHub |

---

## System Architecture

```mermaid
flowchart TD
    U["User / Support Administrator"] --> UI["React Enterprise Dashboard"]

    UI -->|"HTTP / JSON"| API["Spring Boot REST API"]
    API --> TC["TicketController"]
    TC --> TS["TicketService"]

    TS --> AT["AiTriage"]
    AT -->|"AI Enabled"| LLM["Groq GPT-OSS 20B"]
    AT -->|"API Failure / Offline"| RULES["Deterministic Rules Engine"]

    LLM --> CL["Category and Priority"]
    RULES --> CL

    CL --> PC["PolicyCatalog - Mandatory Routing"]

    TS --> PR["PolicyRetrieval"]

    DOC["Enterprise Policy Knowledge Base"] --> IDX["PolicyIndex"]
    IDX --> TF["TF-IDF Vectorization"]
    TF --> SIM["Cosine Similarity"]
    SIM --> TOP["Top-K Policy Evidence"]
    TOP --> PR

    PC --> AG["AgentAdvisor"]
    PR --> AG

    AG --> GROQ["Groq Tool Selection"]

    GROQ --> T1["get_policy_evidence"]
    GROQ --> T2["get_routing_policy"]
    GROQ --> T3["get_ticket_assessment"]

    T1 --> RESULT["Read-only Tool Results"]
    T2 --> RESULT
    T3 --> RESULT

    RESULT --> AG

    AG --> GEN["Final LLM Advisory"]
    GEN --> CV{"Citation Validation"}

    CV -->|"Valid"| GUARD["Backend Guardrails"]
    CV -->|"Invalid"| FALL["Standard RAG / Extractive Fallback"]
    AG -->|"Agent Failure"| FALL

    FALL --> GUARD

    GUARD --> REVIEW{"Human Review Required?"}

    REVIEW -->|"Yes"| WAIT["Awaiting Approval"]
    REVIEW -->|"No"| ASSIGN["Assigned Ticket"]

    WAIT --> REPO["Spring Data JPA Repository"]
    ASSIGN --> REPO

    REPO --> ORM["Hibernate ORM"]
    ORM --> MYSQL[("MySQL - Local Development")]
    ORM --> H2[("H2 - Demo and Testing")]

    REPO --> AUDIT["Execution Audit Logs"]
    REPO --> UI

    UI -->|"Approve / Reject / Resolve"| API

    classDef frontend fill:#DBEAFE,stroke:#2563EB,color:#172554;
    classDef backend fill:#DCFCE7,stroke:#16A34A,color:#14532D;
    classDef ai fill:#EDE9FE,stroke:#7C3AED,color:#3B0764;
    classDef safety fill:#FEF3C7,stroke:#D97706,color:#78350F;
    classDef database fill:#CFFAFE,stroke:#0891B2,color:#164E63;

    class U,UI frontend;
    class API,TC,TS,PC,REPO,ORM backend;
    class AT,LLM,PR,IDX,TF,SIM,TOP,AG,GROQ,T1,T2,T3,RESULT,GEN ai;
    class RULES,CV,FALL,GUARD,REVIEW,WAIT,AUDIT safety;
    class MYSQL,H2,DOC database;
```

Tickets and audit events are persisted before human review. Approval, rejection, and resolution are separate REST API requests that update the stored ticket status.

---

## RAG Pipeline

The retrieval system uses sparse vector representations to identify relevant enterprise policies before generating recommendations.

```mermaid
flowchart LR
    A["Policy Documents"] --> B["Text Processing"]
    B --> C["TF-IDF Vectors"]
    C --> D["In-Memory Policy Index"]

    E["Support Ticket"] --> F["Query Vector"]

    D --> G["Cosine Similarity"]
    F --> G

    G --> H["Top-K Retrieval"]
    H --> I["Relevant Policy Evidence"]
    I --> J["Groq LLM / Agent"]
    J --> K["Cited Advisory"]
    K --> L["Citation Validation"]
```

### TF-IDF

Term Frequency-Inverse Document Frequency converts text into numerical vectors by measuring the importance of terms within a document collection.

### Cosine Similarity

Cosine similarity compares the ticket vector with policy document vectors.

The most relevant policy sections are ranked and selected using Top-K retrieval.

### Grounded Generation

Retrieved policy excerpts and their source identifiers are supplied to the LLM.

The generated recommendation must reference available policy identifiers.

Citation ID validation confirms that cited identifiers exist in the retrieved evidence. It does not guarantee the correctness of every generated claim.

---

## Agentic AI Workflow

Unlike a completely fixed AI pipeline, FlowAssist allows the LLM to dynamically select permitted tools during advisory generation.

```mermaid
flowchart TD
    A["Support Ticket"] --> B["LLM Triage"]
    B --> C["AgentAdvisor"]
    C --> D["Groq Function Calling"]

    D --> E{"Select Required Tool"}

    E --> F["Policy Evidence Tool"]
    E --> G["Routing Policy Tool"]
    E --> H["Ticket Assessment Tool"]

    F --> I["Return Tool Results"]
    G --> I
    H --> I

    I --> J["Evaluate Available Evidence"]
    J --> K["Generate Final Advisory"]
    K --> L{"Validate Citations"}

    L -->|"Pass"| M["Grounded Recommendation"]
    L -->|"Fail"| N["Standard Advisory Fallback"]

    M --> O["Backend Guardrails"]
    N --> O
```

### Available Agent Tools

| Tool | Responsibility |
|---|---|
| `get_policy_evidence` | Access retrieved policy excerpts and source IDs |
| `get_routing_policy` | Access mandatory routing and approval policies |
| `get_ticket_assessment` | Access ticket category and priority |

The agent operates within predefined execution limits and only has access to allowlisted read-only tools.

It cannot execute arbitrary functions, modify account records, authorize payments, or bypass backend approval requirements.

---

## Example Workflow

### Input Ticket

**Title:** Suspicious account activity

**Description:**

I noticed an unfamiliar login to my account. Please check the security policy and recommend the appropriate next steps.

### Observed System Output

| Field | Result |
|---|---|
| Category | Account |
| Priority | High |
| Department | IT Support |
| Processing Mode | LLM |
| Retrieval Mode | Lexical TF-IDF |
| Retrieved Evidence | ACC-SECURITY, ACC-RESET |
| Agent Tool | get_policy_evidence |
| Advisory Mode | LLM_DRAFT |
| Human Approval | Required |

### Generated Advisory

Report the suspected compromised account to IT security, preserve relevant evidence, and require human review.

Source: `[ACC-SECURITY]`

### Execution Audit

```text
Ticket created
Agent tool executed: get_policy_evidence (read-only)
Agent advisory completed; citation IDs validated; advisory only
Routed to IT Support
Approval required by backend guardrail
Policy retrieval: LEXICAL_TFIDF
Evidence draft: LLM_DRAFT; advisory only
```

---

## Database and Persistence

FlowAssist uses Spring Data JPA and Hibernate for object-relational mapping.

### MySQL

Used for persistent local development, storing ticket records, retrieved evidence, and workflow audit events.

### H2

Used for lightweight offline demonstrations and automated testing without requiring a separate database server.

```mermaid
flowchart TD
    A["Spring Boot Service"] --> B["Spring Data JPA"]
    B --> C["Hibernate ORM"]
    C --> D{"Active Spring Profile"}
    D -->|"mysql"| E[("MySQL Database")]
    D -->|"default"| F[("H2 Database")]
```

---

## Project Structure

```text
FlowAssist-AI/
|
|-- backend/
|   |-- src/
|   |   |-- main/
|   |   |   |-- java/com/flowassist/
|   |   |   |   |-- api/
|   |   |   |   |-- model/
|   |   |   |   |-- repository/
|   |   |   |   |-- service/
|   |   |   |   |   |-- AiTriage.java
|   |   |   |   |   |-- AgentAdvisor.java
|   |   |   |   |   |-- EvidenceDraft.java
|   |   |   |   |   |-- PolicyCatalog.java
|   |   |   |   |   |-- PolicyIndex.java
|   |   |   |   |   |-- PolicyRetrieval.java
|   |   |   |   |   |-- TicketService.java
|   |   |   |   |   |-- TriageRules.java
|   |   |   |
|   |   |   |-- resources/
|   |   |       |-- policies/
|   |   |       |-- application.properties
|   |   |       |-- application-mysql.properties
|   |   |
|   |   |-- test/
|   |
|   |-- evaluation/
|   |-- pom.xml
|
|-- frontend/
|   |-- src/
|   |   |-- main.jsx
|   |   |-- style.css
|   |-- package.json
|   |-- vite.config.js
|
|-- Dockerfile
|-- README.md
|-- UPGRADE.md
|-- .gitignore
```

---

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Application health and AI status |
| GET | `/api/tickets` | Retrieve all tickets |
| GET | `/api/tickets/{id}` | Retrieve ticket details |
| POST | `/api/tickets` | Create a support ticket |
| POST | `/api/tickets/{id}/process` | Run intelligent triage |
| POST | `/api/tickets/{id}/decision` | Approve or reject a ticket |
| POST | `/api/tickets/{id}/resolve` | Resolve a ticket |

---

## Installation and Local Setup

### Prerequisites

- Java 21
- Maven
- Node.js 22.12+
- npm
- Git
- MySQL Server 8.0 (optional)
- Groq API key (optional)

### 1. Clone the Repository

```bash
git clone https://github.com/KashishUpadhyay30/FlowAssist-AI.git
cd FlowAssist-AI
```

### 2. Run Backend in Offline Mode

```bash
cd backend
mvn spring-boot:run
```

The default configuration uses H2 and does not require an external AI provider.

Backend:

```text
http://localhost:8080
```

### 3. Run Frontend

Open a separate terminal from the project root.

```bash
cd frontend
npm ci
npm run dev
```

Frontend:

```text
http://localhost:5173
```

---

## MySQL Configuration

Create the database using MySQL Workbench.

```sql
CREATE DATABASE IF NOT EXISTS flowassist;

CREATE USER 'flowassist_app'@'localhost'
IDENTIFIED BY 'REPLACE_WITH_PRIVATE_PASSWORD';

GRANT ALL PRIVILEGES ON flowassist.*
TO 'flowassist_app'@'localhost';
```

Replace the password placeholder privately before execution. For an existing user, use ALTER USER instead of CREATE USER.

These permissions are intended for local development.

In the backend PowerShell terminal:

```powershell
$secret = Read-Host "MySQL application password" -AsSecureString
$env:MYSQL_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
$env:SPRING_PROFILES_ACTIVE = "mysql"

mvn spring-boot:run
```

Hibernate automatically creates or updates the required local database tables.

---

## Enable Groq and Agentic AI

Obtain an API key from:

https://console.groq.com/keys

Configure the environment variables in the backend PowerShell terminal:

```powershell
$groqSecret = Read-Host "Groq API key" -AsSecureString

$env:OPENAI_API_KEY = [System.Net.NetworkCredential]::new('', $groqSecret).Password.Trim()

$env:SPRING_AI_OPENAI_API_KEY = $env:OPENAI_API_KEY
$env:SPRING_AI_OPENAI_CHAT_API_KEY = $env:OPENAI_API_KEY

$env:SPRING_AI_OPENAI_BASE_URL = "https://api.groq.com/openai"
$env:SPRING_AI_OPENAI_CHAT_BASE_URL = "https://api.groq.com/openai"

$env:SPRING_AI_OPENAI_CHAT_COMPLETIONS_PATH = "/v1/chat/completions"

$env:OPENAI_MODEL = "openai/gpt-oss-20b"

$env:FLOWASSIST_AI_ENABLED = "true"
$env:FLOWASSIST_AGENT_ENABLED = "true"
$env:FLOWASSIST_RAG_OLLAMA_ENABLED = "false"

mvn spring-boot:run
```

The OPENAI environment variable names refer to Spring AI's OpenAI-compatible API interface. Requests are sent to Groq.

No additional local model download is required for the demonstrated TF-IDF-based RAG workflow.

Never commit API keys or database passwords to GitHub.

---

## Testing and Validation

The application has been evaluated through automated offline tests and manual live integration testing.

| Test | Observed Result |
|---|---|
| Maven automated tests | 13/13 Passed |
| Test failures | 0 |
| Test errors | 0 |
| Offline retrieval smoke tests | 10/10 Passed |
| MySQL persistence | Verified locally |
| Groq authentication | Verified locally |
| LLM ticket classification | Verified locally |
| RAG advisory generation | Verified locally |
| Agent tool execution | Verified locally |
| Agent citation validation | Verified locally |
| Fallback mechanism | Verified locally |
| Frontend production build | Successful |

### Run Automated Tests

```powershell
cd backend

$env:SPRING_PROFILES_ACTIVE = "default"
$env:FLOWASSIST_AI_ENABLED = "false"
$env:FLOWASSIST_AGENT_ENABLED = "false"
$env:SPRING_DATASOURCE_DRIVER_CLASS_NAME = "org.h2.Driver"

mvn test
```

### Verified Backend Test Results

```text
Tests run: 13
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

The automated tests were executed using H2 with external AI disabled. MySQL, Groq, and agentic functionality were verified separately using live local integration tests.

### Build Frontend

```bash
cd frontend
npm ci
npm run build
```

The frontend production build successfully transformed 23 modules.

---

## Docker Deployment

The project includes a multi-stage Dockerfile that builds the React frontend and packages it with the Spring Boot backend.

```bash
docker build -t flowassist-ai .
docker run -p 8080:8080 flowassist-ai
```

The default Docker deployment is designed for offline demonstration.

Cloud deployment can be performed using Render.

The free hosted demonstration uses H2 rather than a paid cloud MySQL instance. Hosted ticket data may be temporary.

---

## Security and Responsible AI

FlowAssist incorporates multiple safety mechanisms:

- API credentials stored using environment variables.
- Deterministic approval policies.
- Human-in-the-loop decision-making.
- Read-only agent tools.
- Bounded agent execution.
- Citation ID validation.
- Execution audit logging.
- Automatic fallback on AI failures.
- Advisory-only AI recommendations.

The public demonstration is a prototype and does not provide production authentication or role-based authorization.

Users must not submit confidential or personal information.

---

## Limitations and Future Enhancements

- Neural semantic embeddings and dedicated vector database integration.
- Improved retrieval for paraphrased requests.
- More granular security incident routing.
- Role-based authentication and authorization.
- Multi-agent collaboration.
- Automated AI evaluation and larger benchmark datasets.
- Redis caching.
- Production database migrations.
- Cloud-hosted persistent database.
- Advanced monitoring and analytics.

The current verified implementation uses lexical TF-IDF retrieval rather than neural embeddings. It implements a bounded advisory agent, not a fully autonomous or multi-agent transaction system.

---

## Developer

**Kashish Upadhyay**

B.Tech in Computer Science and Engineering

Vellore Institute of Technology, Vellore

[GitHub Profile](https://github.com/KashishUpadhyay30)

---

### FlowAssist AI 2.0

*Combining intelligent automation, enterprise software engineering, retrieval-augmented generation, and responsible agentic AI.*
