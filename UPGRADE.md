# FlowAssist AI 2.0 — Phase 1: evidence retrieval

This upgrade preserves the original ticket lifecycle and adds an independent, retrieval-augmented advisory layer. All policies are fictional. No refund, deletion, password reset, or other external action is performed. It is not yet a dynamically tool-selecting agent.

## Run on Windows (PowerShell)

Extract the ZIP to a new folder. Open the extracted `FlowAssist-AI-2.0` folder in VS Code, then open two terminals. Requires Java 21, Maven 3.9+, Node.js 22.12+ and npm. The public Render demo remains the old version until you deploy the changes.

Terminal 1 (from the project root):

```powershell
cd backend
mvn test
mvn spring-boot:run
```

Terminal 2 (from the project root):

```powershell
cd frontend
npm ci
npm run dev
```

Open http://localhost:5173. Choose Duplicate payment, click Create ticket, then Run intelligent triage. You should see the mandatory routing policy, retrieval mode, policy evidence with IDs and similarity scores, an advisory draft, and approval controls. Try Password reset, Application outage, and an unrelated ticket such as “purple nebula astronomy telescope.”

### Optional dense neural embeddings (no cloud API key for retrieval)

Install Ollama from https://ollama.com/download, open it, then run `ollama pull nomic-embed-text` in PowerShell. In the backend terminal, stop the server (Ctrl+C) and run:

```powershell
$env:FLOWASSIST_RAG_OLLAMA_ENABLED = 'true'
mvn spring-boot:run
```

The default endpoint is http://localhost:11434/api/embed. Check that the UI reports `OLLAMA_DENSE`, not `LEXICAL_FALLBACK`. The first request may take longer as the model loads. A fallback indicates that Ollama is unreachable or returned an invalid response. Turn it off with `$env:FLOWASSIST_RAG_OLLAMA_ENABLED = 'false'` and restart. The public Docker demo defaults to lexical retrieval; it does not bundle an Ollama model.

Optional dense retrieval settings: `FLOWASSIST_RAG_OLLAMA_URL`, `FLOWASSIST_RAG_OLLAMA_MODEL`, `FLOWASSIST_RAG_DENSE_THRESHOLD` (default 0.50). The threshold is a starting point, not a calibrated confidence value. Use synthetic data only.

### Optional LLM generation

Follow the existing README Groq instructions to set the API key in your terminal and enable `FLOWASSIST_AI_ENABLED`. Never commit credentials. With both dense retrieval and Groq enabled, the evidence layer implements neural-vector RAG: retrieve relevant policy sections and pass them to an LLM to draft a cited advisory response. Check that the mode says `LLM_DRAFT`. If it says `EXTRACTIVE_FALLBACK`, the model call or citation validation failed. Without Groq, the system displays retrieved excerpts rather than generating new text; do not call that generative RAG. The lexical mode with Groq is retrieval-augmented generation using sparse retrieval.

## What changed

- `backend/src/main/resources/policies/index.tsv`: eight independently identifiable policy sections (ID, title, text). They are short, pre-segmented documents, not a PDF ingestion system.
- `PolicyIndex.java`: builds in-memory TF-IDF vectors with a small synonym dictionary, ranks by cosine similarity, returns top three above a threshold. Also supports dense-vector ranking. The sparse fallback is lexical retrieval, not a pretrained semantic embedding model.
- `PolicyRetrieval.java`: optional Ollama `/api/embed` batch indexing and query embedding. Caches policy vectors in memory; explicitly falls back to lexical retrieval if the provider fails. No external vector database is needed for this small corpus.
- `EvidenceDraft.java`: optional LLM-generated advisory summary with cited policy IDs; rejects missing or unknown IDs and falls back to extracts. Citation validation checks source membership, not factual entailment. Drafts cannot authorize or control actions.
- `TicketService.java`: adds retrieval and evidence draft while retaining mandatory routing policy, financial/security approval guards and local-only status transitions. Missing evidence or sensitive top-ranked evidence also triggers human review.
- `Ticket.java` and `PolicyEvidence.java`: persist retrieval mode, draft mode, source excerpts and similarity scores, with audit entries.
- `frontend/src/main.jsx` and `style.css`: display evidence, modes, citations, advisory warnings and approval status.

## Validation

`mvn test` should run the original six JUnit tests plus seven new index/service tests (13 total). These tests were authored but could not be run here: Maven and dependencies are unavailable. The frontend production build and live Ollama/Groq calls also have not been run here. Run `npm run build` in the frontend after `npm ci` and verify both providers if enabled.

A dependency-free Java 21 smoke test was actually run: see `backend/evaluation/smoke-results.txt` for ten offline fixture queries and two vector math checks. These are hand-written smoke cases, not a held-out accuracy benchmark. The dense ranking test uses synthetic vectors, not real model embeddings.

To reproduce the smoke test from the backend directory (PowerShell):

```powershell
New-Item -ItemType Directory -Force .\smoke-out | Out-Null
javac -d smoke-out src/main/java/com/flowassist/service/PolicyIndex.java evaluation/RetrievalSmoke.java
java -cp 'smoke-out;src/main/resources' RetrievalSmoke
```

## Interview explanation (after local testing)

The original application routed tickets by category. I added an independent document-retrieval layer that indexes eight synthetic policies. It computes similarity between ticket text and policy vectors, retrieves up to three relevant sections, and shows their IDs and excerpts. With Ollama enabled, a pretrained embedding model produces dense vectors. With Groq enabled, retrieved evidence is supplied to the language model to generate an advisory draft with source IDs. Offline, TF-IDF retrieval and verbatim excerpts keep the demo available. The backend retains the final authority over approval and routing, so generated text never executes external actions. The current execution order remains deterministic; a dynamic tool-selecting agent is a possible next phase.

## GitHub

Use the separately supplied patch with your original clean repository if you prefer to keep its history. Do not overwrite the main branch or claim the optional integrations work until you test them. See the chat instructions for applying the patch and committing a feature branch.
