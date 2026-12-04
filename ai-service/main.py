import os
import httpx
from fastapi import FastAPI
from pydantic import BaseModel, Field
from typing import Any

app = FastAPI(title="ContractIQ AI Service", version="1.0.0")
OLLAMA_BASE_URL = os.getenv("OLLAMA_BASE_URL", "http://localhost:11434").rstrip("/")
OLLAMA_MODEL = os.getenv("OLLAMA_MODEL", "qwen2.5:3b")

class ExplainRequest(BaseModel):
    report: dict[str, Any] = Field(default_factory=dict)

@app.get("/health")
def health():
    return {"status": "UP", "service": "contractiq-ai"}

def fallback(report: dict[str, Any]):
    findings = report.get("findings") or []
    critical = [f for f in findings if f.get("severity") in ("CRITICAL", "HIGH")]
    explanation = (
        f"The compatibility scan found {len(findings)} potential issue(s), "
        f"including {len(critical)} high-priority issue(s). "
        "Removed paths, operations, fields, or changed types can break consumers "
        "that rely on the previous contract. Confirm actual consumer usage before release."
    )
    steps = [
        "Identify the affected endpoint, schema, and downstream consumers.",
        "Prefer an additive change or introduce a new versioned endpoint for incompatible changes.",
        "Update client SDKs and consumer contract tests.",
        "Publish migration notes and a deprecation window where appropriate.",
        "Re-run the compatibility scan before merging or deploying."
    ]
    return {"mode": "fallback", "explanation": explanation, "migrationPlan": steps}

@app.post("/explain")
async def explain(request: ExplainRequest):
    report = request.report
    prompt = (
        "You are a senior API compatibility engineer. Explain only the findings supplied. "
        "Do not invent endpoints, consumers, or facts. Distinguish confirmed structural "
        "changes from possible downstream impact. Return concise JSON with keys "
        "'explanation' (string) and 'migrationPlan' (array of strings). "
        "Report: " + str(report)[:12000]
    )
    try:
        async with httpx.AsyncClient(timeout=35.0) as client:
            response = await client.post(
                f"{OLLAMA_BASE_URL}/api/generate",
                json={"model": OLLAMA_MODEL, "prompt": prompt, "stream": False,
                      "format": "json"},
            )
            response.raise_for_status()
            data = response.json()
            import json
            parsed = json.loads(data.get("response", "{}"))
            if not isinstance(parsed, dict) or "explanation" not in parsed:
                return fallback(report)
            return {"mode": "llm", **parsed}
    except Exception:
        return fallback(report)
