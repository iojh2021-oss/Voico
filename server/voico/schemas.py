from pydantic import BaseModel, Field

class JobAccepted(BaseModel):
    ok: bool
    code: str
    message: str

class Capabilities(BaseModel):
    speech_generation: bool = False
    speech_conversion: bool = False
    singing_conversion: bool = False
    models: list[str] = Field(default_factory=list)
