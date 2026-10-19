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

Version choices are pinned in `android/build.gradle.kts`, `android/app/build.gradle.kts` and the Gradle wrapper. Record future backend/provider sources when those features are implemented.
