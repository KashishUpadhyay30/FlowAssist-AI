# FlowAssist AI — interview guide

## 45-second explanation (after you have run and understood the project)

My internship at SimplAI exposed me to AI workflows and API integration, which inspired this independent support automation prototype. I used React for the interface and Java Spring Boot for REST APIs and business logic. A ticket is classified into a category and priority, either through deterministic rules or an optional LLM integrated using Spring AI. The backend retrieves a corresponding fictional company policy, assigns the ticket to a department and requires human approval for sensitive cases. Spring Data JPA persists the ticket and audit trail. I designed the workflow so that the AI cannot directly execute sensitive actions, and the application can still operate without an AI API. [Mention MySQL or LLM mode only if you have actually tested it.]

## Walk through a duplicate payment

1. React stores the form input using useState. When Create ticket is clicked it sends POST /api/tickets with JSON.
2. TicketController validates and deserializes the request into a Java record. TicketService creates a Ticket object.
3. TicketRepository.save stores it via Spring Data JPA and Hibernate. The DB assigns an ID. The response is serialized into JSON and shown by React.
4. Run intelligent triage calls POST /api/tickets/{id}/process. AiTriage returns category BILLING and priority HIGH using the local rules or optional Spring AI LLM.
5. PolicyCatalog selects FIN-01 and the Finance department. TicketService checks hard-coded approval rules independently of the AI.
6. Ticket becomes AWAITING_APPROVAL. The administrator can approve or reject in the demo. Approving records a decision; it does not refund money.
7. On approval, the user can mark the ticket resolved. Status transitions and processing latency are persisted with the ticket audit trail.

## Files to study first

| File | Purpose |
|---|---|
| backend/pom.xml | Maven dependencies and Spring Boot plugin |
| FlowAssistApplication.java | Application entry point and Spring Boot startup |
| model/Ticket.java | Entity, enums, state, audit history and encapsulation |
| repository/TicketRepository.java | JpaRepository interface: inherited save, findById, findAll |
| api/TicketController.java | HTTP mappings, request validation and response JSON |
| service/TicketService.java | Workflow orchestration, business rules, transactions |
| service/TriageRules.java | Pure Java keyword classification and independent approval checks |
| service/AiTriage.java | Optional ChatClient structured output and fallback |
| service/PolicyCatalog.java | Fictional policy lookup by category |
| application.properties | Database, server and AI configuration |
| frontend/src/main.jsx | React components, state, fetch, filtering and dashboard |
| frontend/vite.config.js | Local proxy for API calls |

## Common questions

**What is Spring Boot?** A framework built on Spring that simplifies Java application setup using starters, auto-configuration and an embedded server.

**What is REST?** An architectural style for resource-oriented HTTP APIs. GET reads; POST here creates a resource or requests a workflow transition. The application uses JSON representations and HTTP status codes.

**What is dependency injection?** Spring constructs and supplies required objects. TicketService receives TicketRepository, AiTriage and PolicyCatalog through its constructor. It does not manually instantiate them.

**What is JPA versus Hibernate?** JPA is a Java persistence specification. Hibernate is an implementation of that specification. Spring Data JPA builds repository abstractions on top of it. The entity maps Java fields to database columns.

**What is OOP here?** Ticket is a class; each stored complaint is an object. Private fields provide encapsulation. TicketRepository is an interface that extends JpaRepository, inheriting database operations. The framework implements it at runtime.

**What is a transaction?** A unit of database work. @Transactional groups the status and audit changes so they commit or roll back together. @Version helps detect conflicting concurrent updates.

**What is React state?** A component's changing data. useState stores form input and tickets; state updates trigger rendering. useEffect fetches initial data.

**Why use Spring AI?** It enables a Java application to call an LLM and convert model responses into typed Java records with ChatClient. Offline mode does not invoke the LLM.

**What is the guardrail?** Backend approval rules independent of model output. State transitions prevent resolving an approval-required ticket before approval. This is an illustrative safeguard, not comprehensive production safety.

**Is this RAG or a fully autonomous agent?** Not in this version. PolicyCatalog retrieves a fixed policy by classification. It is a controlled workflow with an optional LLM, not semantic RAG or autonomous model-selected tools. Next I would add a read-only search tool and semantic retrieval, with server-side approval constraints.

**What if the AI gives a wrong answer?** Validate enum values, fall back on invalid or failed responses, do not let the model downgrade detected sensitive cases, and enforce independent approval rules. Test more adversarial and ambiguous inputs in future.

**What are its limitations?** Local prototype, no authentication or real integrations, no semantic vector search, no autonomous tool calls, limited keyword rules and test coverage. Real support systems need authorization, sensitive-data redaction, broader evaluation, monitoring, idempotency, retry policy and production database migrations.
