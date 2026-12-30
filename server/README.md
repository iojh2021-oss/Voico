# Voico backend gateway

This FastAPI service is an integration scaffold, not an inference server yet.

Run locally:
```bash
python -m venv .venv
. .venv/bin/activate
pip install -r requirements.txt
uvicorn main:app --host 127.0.0.1 --port 8000
```

- `GET /health`: gateway health and inference readiness.
- `GET /v1/capabilities`: currently disabled capabilities.
- `POST /v1/jobs`: returns HTTP 503 until a tested model adapter is configured.

Before internet exposure, require HTTPS and authentication, add rate limits, private object storage, explicit retention/deletion policy, upload size/type validation, and audit logging. Model weights are not included. Verify each upstream repository's license and model-card terms before downloading or serving it.
