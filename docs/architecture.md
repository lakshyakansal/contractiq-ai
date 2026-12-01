# Architecture notes

## Request flow
1. React sends old and new OpenAPI JSON documents to Spring Boot.
2. Spring validates the document envelope and invokes the deterministic analyzer.
3. The analyzer produces typed findings and a score.
4. Spring persists the report and returns it to the UI.
5. On request, Spring calls the FastAPI AI service to explain the saved findings.
6. FastAPI calls Ollama if configured; otherwise it returns a safe fallback plan.

## Trust boundaries
- OpenAPI documents are untrusted input. Never execute examples or external references.
- LLM output is advisory and must not be applied automatically.
- The current MVP has no user authentication; deploy behind access controls until authentication is implemented.
