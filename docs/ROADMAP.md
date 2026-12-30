# Voico implementation roadmap

## Milestone 1 — source foundation
- Android recorder and playback UI.
- HTTPS-only backend connectivity.
- Backend health/capability endpoints.
- Manual debug APK workflow; no release or automatic publication.

## Milestone 2 — verified inference adapters
Implement adapters behind a common interface only after checking upstream repository, exact checkpoint, license, runtime, and VRAM requirements:
- Speech generation / voice conversion.
- Singing voice conversion.
- Model capability discovery and job status.
- Server-side upload validation, authentication, rate limiting, and deletion.

## Milestone 3 — end-to-end validation
- Test on a real Android device.
- Test speech and singing separately with permitted voice samples.
- Compare output quality and latency.
- Verify upload deletion and access controls.
- Only create a release after explicit user approval.

No model weights or public inference host are included in this repository at this stage.
