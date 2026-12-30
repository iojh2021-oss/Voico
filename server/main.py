from fastapi import FastAPI
from fastapi.responses import JSONResponse

app = FastAPI(title="Voico Inference Gateway", version="0.1.0")

@app.get("/health")
def health():
    return {"ok": True, "service": "voico-gateway", "inference_ready": False,
            "message": "Gateway scaffold only; no voice model is installed."}

@app.get("/v1/capabilities")
def capabilities():
    return {"speech_generation": False, "speech_conversion": False,
            "singing_conversion": False, "models": [],
            "reason": "Install and validate a licensed model adapter before enabling inference."}

@app.post("/v1/jobs")
def create_job():
    return JSONResponse(status_code=503, content={
        "ok": False, "code": "INFERENCE_NOT_CONFIGURED",
        "message": "No validated inference adapter is configured. Audio was not accepted."
    })
