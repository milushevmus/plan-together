# Local personalisation service

Python 3.12 (verified 3.12.14), FastAPI, Pydantic v2 and Uvicorn. No database,
accounts or API key are needed for the deterministic demo. The Android catalogue
remains authoritative. See [the v1 contract](../docs/PERSONALISATION_API.md).

From the repository root, with Docker Desktop running:

```sh
docker compose up --build -d --wait
curl --fail http://127.0.0.1:8000/health
curl --fail -H 'Content-Type: application/json' --data-binary @backend/examples/request.json http://127.0.0.1:8000/v1/personalise
docker compose stop
```

The image pins Python by version/digest and installs the complete pinned runtime
graph in `requirements.txt`. The service runs as a non-root UID, read-only, on
host **loopback** port 8000; Compose has a real HTTP health check. No credentials
enter the image. Access logging is disabled. Do not publish this unauthenticated
development service to the internet.

For local Python development, from `backend/`:

```sh
python3.12 -m venv .venv
.venv/bin/python -m pip install -r requirements.txt
.venv/bin/python -m pip check
.venv/bin/python -m unittest discover -s tests -v
.venv/bin/python -m uvicorn app.main:app --host 127.0.0.1 --port 8000 --no-access-log
```

The six focused unit cases use Python's standard `unittest` and fake providers/HTTP;
no additional testing framework or API key is required. `requirements.in` records
the selected direct versions; `requirements.txt` records their resolved graph.
Only deliberately re-resolve it when changing dependencies.

Compose reads optional ignored `.env` in the repository root; copy `.env.example`
for local configuration. To exercise failure modes without secrets:

```sh
FAKE_MODE=invalid docker compose up -d --force-recreate --wait
FAKE_MODE=failure docker compose up -d --force-recreate --wait
FAKE_MODE=timeout docker compose up -d --force-recreate --wait
FAKE_MODE=rate_limit docker compose up -d --force-recreate --wait
FAKE_MODE=slow_success PROVIDER_TIMEOUT_SECONDS=6 docker compose up -d --force-recreate --wait
FAKE_MODE=success docker compose up -d --force-recreate --wait
```

Each new Android round calls the service once. Existing/saved rounds never
regenerate; edit with the reset confirmation or create a new session to test a
different mode. Stopping Compose exercises unreachable-service fallback. All
provider failures return `CURATED_FALLBACK` and keep the Android snapshots usable.
`slow_success` delays the same deterministic output by three seconds, allowing a
manual check that continuing immediately freezes curated content before choices.

Android debug builds default to `http://10.0.2.2:8000`, the emulator's host alias.
On Android 17/API 37, allow the debug build's system **Nearby devices / local
network** permission prompt. If denied, curated fallback remains usable; access
can be enabled later under Android Settings → Apps → Plan Together → Permissions,
then prepare a new round. The permission is requested once and declared only in
the debug manifest. Internet permission alone is insufficient on target API 37.
`localhost` on a phone means that phone. A USB device can use
`adb reverse tcp:8000 tcp:8000` and build with
`-PplanTogetherBackendUrl=http://127.0.0.1:8000`. Debug HTTP exceptions cover only
these development addresses. Release builds have no HTTP exception and use
curated-only mode unless `-PplanTogetherReleaseBackendUrl=https://…` is configured.
No provider key belongs in either Gradle property or the APK.

## Optional live Groq

After the demo works, set `PERSONALISATION_PROVIDER=groq`, `GROQ_API_KEY` and
`GROQ_MODEL` in the ignored root `.env`. The adapter uses Groq's official HTTPS
REST endpoint and JSON object mode, with the same strict semantic validation as
the fake provider, no retries, and a bounded completion size. Unsupported models,
missing credentials and provider errors leave curated plans available.

Rebuild after code changes, then check actual account access without printing a key:

```sh
docker compose build
docker compose run --rm --no-deps backend python -m app.check_groq
docker compose up -d --force-recreate --wait
```

The explicit probe authenticates the active-model lookup, checks the configured
model, makes one small real request, validates it, and prints only provenance and
observed rate-limit headers. A fallback is not live success. Groq's request-limit
headers describe requests/day and its token headers tokens/minute; verify other
account limits on [the account limits page](https://console.groq.com/settings/limits).
Public model tables are not evidence of this account's quota. Once configured,
review a few real app outputs and record actual model/source/limits in the project
log before calling live evaluation complete. Missing credentials do not block
Docker, fake-provider development or offline planning.
