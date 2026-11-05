# Technical sources used

Consulted 19 October 2026. Original catalogue content and product wording were written for this project. Framework documentation informed implementation; no unrelated application code was copied.

- [AGP 9.3 release and compatibility notes](https://developer.android.com/build/releases/agp-9-3-0-release-notes): stable AGP, required Gradle/JDK and API 37 support.
- [Built-in Kotlin in AGP](https://developer.android.com/build/migrate-to-built-in-kotlin): use AGP's Kotlin support, align the compiler through the buildscript classpath instead of applying the legacy Android Kotlin plugin.
- [Kotlin Gradle compatibility](https://kotlinlang.org/docs/gradle-configure-project.html): Kotlin 2.4.20 supports Gradle through 9.7.0 and AGP 9.3.1; later AGP patch versions are allowed but outside the explicitly tested table. We selected AGP 9.3.3 for the documented patch fixes and verify it with this project's build.
- [Gradle compatibility](https://docs.gradle.org/current/userguide/compatibility.html): JDK 21 runtime.
- [Compose BOM](https://developer.android.com/develop/ui/compose/bom): stable BOM 2026.09.00; Compose compiler uses the Kotlin version.
- [AndroidX stable release channel](https://developer.android.com/jetpack/androidx/versions/stable-channel): stable Activity/Lifecycle dependencies.
- [Navigation release notes](https://developer.android.com/jetpack/androidx/releases/navigation): Navigation Compose 2.10.2 and API requirements.
- [Room release notes](https://developer.android.com/jetpack/androidx/releases/room) and [Room guide](https://developer.android.com/training/data-storage/room): Room 2.8.5, KSP processing, entities/DAO/database and exported schema.
- [KSP releases](https://github.com/google/ksp/releases): stable KSP 2.3.12.
- [Android data layer](https://developer.android.com/topic/architecture/data-layer): repository boundary, observable persisted state, coroutine mutations.
- [Navigation documentation](https://developer.android.com/guide/navigation): Compose navigation host and destinations. Private participant stages deliberately do not become separate back-stack destinations.

Version choices are pinned in `android/build.gradle.kts`, `android/app/build.gradle.kts` and the Gradle wrapper.

## Backend and local networking — consulted 21 October 2026

- [FastAPI Docker deployment](https://fastapi.tiangolo.com/deployment/docker/): build a small service image from the official Python base.
- Maintainer-published [FastAPI](https://pypi.org/project/fastapi/), [Pydantic](https://pypi.org/project/pydantic/), [Uvicorn](https://pypi.org/project/uvicorn/) and [HTTPX](https://pypi.org/project/httpx/) package metadata: Python compatibility and stable direct dependency versions. Selected FastAPI 0.156.8, Pydantic 2.14.1, Uvicorn 0.54.0, HTTPX 0.28.1 with Python 3.12.14. Full resolved graph is pinned in `backend/requirements.txt`.
- [Pydantic models](https://docs.pydantic.dev/latest/concepts/models/): strict types, forbidden extra fields and explicit consistency checks. JSON structure alone cannot validate arbitrary generated activity prose, so the contract uses approved framing/tag selections instead.
- [Android network security configuration](https://developer.android.com/privacy-and-security/security-config): debug-resource-only HTTP exceptions, explicit domains/subdomain policy and release cleartext denial.
- [Android emulator networking](https://developer.android.com/studio/run/emulator-networking): emulator-to-host networking. The configured `10.0.2.2:8000` route is verified independently in the walkthrough; physical-device loopback needs ADB reverse forwarding.
- [Android 17 local-network permission](https://developer.android.com/privacy-and-security/local-network-permission): target API 37 needs runtime `ACCESS_LOCAL_NETWORK` for LAN sockets. This explained the first app fallback despite successful host-alias reachability from ADB. The declaration/request is confined to debug local development.
- [Groq compatibility](https://console.groq.com/docs/openai), [structured outputs / JSON object mode](https://console.groq.com/docs/structured-outputs), [active model lookup](https://console.groq.com/docs/models) and [rate limits](https://console.groq.com/docs/rate-limits): official sources for the configurable REST adapter. Public model/limit tables do not establish this account's access or real quota; live verification requires local credentials.


## Local build-output isolation — consulted 4 November 2026

- [Gradle project layout build directory](https://docs.gradle.org/current/kotlin-dsl/gradle/org.gradle.api.file/-project-layout/get-build-directory.html) and [Gradle-managed directories](https://docs.gradle.org/current/userguide/directory_layout.html): configure each project's `layout.buildDirectory` separately from its source. Applied only to CloudDocs checkouts after numbered generated class/resource copies repeatedly broke local builds. The local file observations establish the immediate failure; the mechanism creating those copies has not been conclusively established.
