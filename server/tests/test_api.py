from fastapi.testclient import TestClient
from main import app

client = TestClient(app)

def test_health_is_explicit_about_model_state():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["inference_ready"] is False

def test_unconfigured_jobs_are_not_accepted():
    response = client.post("/v1/jobs")
    assert response.status_code == 503
    assert response.json()["code"] == "INFERENCE_NOT_CONFIGURED"
