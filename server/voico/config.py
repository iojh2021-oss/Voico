from pydantic_settings import BaseSettings, SettingsConfigDict

class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_prefix="VOICO_", extra="ignore")
    max_upload_bytes: int = 40 * 1024 * 1024
    storage_dir: str = "/tmp/voico-audio"
    retain_uploads: bool = False

settings = Settings()
