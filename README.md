# Voico

Voico is an Android-first, hybrid voice studio. The phone handles recording, playback, consent, and project management; a separately deployed inference service handles heavyweight speech and singing models.

## Current implementation status

This repository is being initialized from an empty repository. The first milestone is a buildable Android client and a secure backend integration scaffold. It does **not** claim that model weights are bundled or that voice conversion works until a compatible model server is configured and tested.

## Architecture

- Android app (Kotlin): recording, playback, API configuration, upload and job status.
- Backend (FastAPI): health/status endpoints, upload validation, consent declaration, job orchestration interface.
- Model adapters: optional integrations for compatible speech and singing inference services. Each model must be installed separately and its own model-card/license terms reviewed.
- GitHub Actions: build and test APK artifact. No APK is published automatically.

## Safety and privacy

Voico is intended for the user's own voice or voices for which they have explicit permission. The client requires an ownership/permission confirmation before upload. Do not upload another person's voice without their informed permission. Uploaded audio should be stored only for the minimum time required by the operator; configure authenticated HTTPS, access controls, retention limits, and deletion before exposing a server publicly.

## Build

Open the project in Android Studio or use Gradle:
```bash
gradle assembleDebug
```
The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Backend

See `server/README.md`. The backend scaffold is not a public hosted service. Deploy it on infrastructure you control, configure HTTPS and authentication, then enter its base URL in the app.

## Model integration

Candidate projects include Vevo/Amphion, Seed-VC, CosyVoice, GPT-SoVITS, and OpenVoice. They are not interchangeable drop-in libraries: speech synthesis, speech conversion, and singing conversion require different interfaces and model assets. Voico will expose adapters only after their exact upstream APIs, model licenses, and hardware requirements are verified.
