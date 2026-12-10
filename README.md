# FlowAssist AI

An internship-inspired Java full-stack prototype for support-ticket automation. It is an independent portfolio project, not a SimplAI product. Use fictional tickets only.

## What is included

- Java 21, Spring Boot 3.5.15, REST APIs, validation, Spring Data JPA and Hibernate.
- React dashboard for creating, searching, processing and resolving tickets.
- Persistent local H2 database; optional MySQL profile.
- Offline rule-based classification; optional OpenAI LLM classification using Spring AI 1.1.8 and structured Java records.
- Category-based retrieval of four fictional company policies (not a vector database or semantic RAG).
- Deterministic routing, approval guardrails, status transitions, latency measurement and audit history.
- Unit and integration test source files.

This is a controlled AI-assisted workflow, not an autonomous multi-agent system. The model does not execute tools, refunds, password resets or external actions. Approval is a local demonstration without authentication. Do not expose the service publicly or send real customer data to the model. Future work: RBAC, authenticated approvals, tool calling, semantic RAG, prompt-injection evaluation, rate limiting and production observability.

## Run on Windows using VS Code

1. Install JDK 21 (https://adoptium.net/), Apache Maven 3.9.x (https://maven.apache.org/download.cgi), and Node.js 22 LTS (https://nodejs.org/). Make sure Maven's `bin` directory and the JDK `bin` directory are on PATH. Install VS Code's Extension Pack for Java if useful. Restart VS Code after installation.
2. Extract the ZIP. Open the `FlowAssist-AI` directory in VS Code (File → Open Folder). Open a PowerShell terminal and check:

```powershell
java -version
mvn -version
node -v
npm -v
```

Maven must use Java 21. Node must be at least 22.12 in the 22.x line for Vite 7. First run requires internet to download dependencies.

3. In terminal 1 (starting from the root directory):

```powershell
cd backend
mvn spring-boot:run
```

Keep this terminal running. Open http://localhost:8080/api/health and expect `{"status":"UP","aiEnabled":false}` (field order can vary). H2 automatically creates a local database in `backend/data`.

4. In a new terminal (starting from the root directory):

```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 in your browser. If PowerShell blocks npm.ps1, use `npm.cmd install` and `npm.cmd run dev` instead. Vite proxies `/api` to port 8080; no CORS configuration is needed for this local demo.

5. Choose Duplicate payment → Create ticket → Run intelligent triage. Expect BILLING, HIGH, Finance, policy FIN-01, AWAITING_APPROVAL. Approve and then mark resolved. Verify the audit entries. Create a password-reset ticket and observe that it can be assigned and resolved without an approval. Refresh the page to verify persistence.

## Optional: real LLM integration

Create an API key at https://platform.openai.com/api-keys (API billing is separate from ChatGPT). Use synthetic tickets only: their text is sent to the model provider. Stop the backend with Ctrl+C. From the backend directory set these environment variables in PowerShell and restart:

```powershell
$env:OPENAI_API_KEY = Read-Host 'Enter your API key'
$env:FLOWASSIST_AI_ENABLED = 'true'
$env:OPENAI_MODEL = 'gpt-4.1-mini'
mvn spring-boot:run
```

Use a model available to your API project. Never paste a real key in source code or a public repo. The default model is configurable. If the API fails or returns invalid output, the application falls back to rules and requires review. The ticket's Processing mode displays `LLM`, `RULE_BASED` or `RULE_FALLBACK`. AI enabled means configured, not necessarily connected; verify using an actual ticket. To return to offline mode, stop the backend, run `Remove-Item Env:OPENAI_API_KEY -ErrorAction SilentlyContinue` and `$env:FLOWASSIST_AI_ENABLED = 'false'`, then restart.

## Optional: switch from H2 to MySQL

Install MySQL Server and use MySQL Workbench or the mysql CLI to create a database:

```sql
CREATE DATABASE flowassist;
```

Stop the backend and run from the backend folder:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'mysql'
$env:MYSQL_USER = 'root'
$env:MYSQL_PASSWORD = Read-Host 'MySQL password'
mvn spring-boot:run
```

Use a dedicated limited-permission database account for non-demo use. Set MYSQL_URL if your host or port differs. This uses a separate database; previously created H2 tickets are not copied. Hibernate creates tables for this prototype. To switch back, stop the server, `Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue`, and restart.

## API contract

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/health | Backend status and AI configuration |
| GET | /api/tickets | List tickets |
| GET | /api/tickets/{id} | Read one ticket |
| POST | /api/tickets | Create with title and description |
| POST | /api/tickets/{id}/process | Classify and route an open ticket |
| POST | /api/tickets/{id}/decision | Approve/reject with {"approved":true/false} |
| POST | /api/tickets/{id}/resolve | Resolve an assigned or approved ticket |

This deliberately does not expose arbitrary status updates or ticket deletion; audit history is preserved. Invalid state transitions return HTTP 409. Example PowerShell request:

```powershell
$t = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/tickets -ContentType 'application/json' -Body (@{title='Duplicate payment';description='I was charged twice'} | ConvertTo-Json)
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/tickets/$($t.id)/process" -ContentType 'application/json' -Body '{}'
```

## Testing

From the backend directory (separate terminal): `mvn test`. Tests cover billing approval, password reset, outage classification, guardrail bypass attempts, and state transitions. From the frontend: `npm run build`. These full builds and the real provider integration were not run in the authoring environment because Maven and network access were unavailable; run them locally before claiming a completed project.

## Architecture

```mermaid
flowchart TD
    A[React dashboard] -->|HTTP JSON| B[TicketController]
    B --> C[TicketService]
    C --> D[AiTriage]
    D -->|Optional Spring AI| E[LLM]
    D -->|Offline or failure| F[Rules engine]
    C --> G[PolicyCatalog]
    C --> H[Guardrails and approval state]
    H --> I[TicketRepository]
    I --> J[(H2 or MySQL)]
```

Read `INTERVIEW.md` for a simple explanation of each file and concepts.

## Push to GitHub after testing

Create a new empty repository named `FlowAssist-AI` on GitHub. From this project root (not the backend or frontend subfolder):

```powershell
git init
git add .
git status
git commit -m "Build FlowAssist AI support automation prototype"
git branch -M main
git remote add origin https://github.com/KashishUpadhyay30/FlowAssist-AI.git
git push -u origin main
```

Verify no keys or local databases are staged before committing. Add a screenshot of your running dashboard to your README if desired. Only claim the features you personally ran and can explain.
