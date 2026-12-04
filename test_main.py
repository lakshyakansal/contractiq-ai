from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)

def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "UP"

def test_explain_fallback_or_llm():
    response = client.post("/explain", json={"report": {"findings": []}})
    assert response.status_code == 200
    assert "explanation" in response.json()
