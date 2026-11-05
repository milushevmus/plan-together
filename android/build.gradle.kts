// AGP supplies built-in Kotlin; keep its compiler aligned with Compose/serialization.
buildscript {
    dependencies { classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.20") }
}
plugins {
    id("com.android.application") version "9.3.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.20" apply false
    id("com.google.devtools.ksp") version "2.3.12" apply false
}

// Keep generated classes/resources out of the synced checkout. Numbered copies
// in CloudDocs have repeatedly broken D8 and Android resource validation.
// Ordinary checkouts retain Gradle's default build directories.
if (rootDir.absolutePath.contains("/Library/Mobile Documents/com~apple~CloudDocs/")) {
    val checkoutId = java.security.MessageDigest.getInstance("SHA-256")
        .digest(rootDir.canonicalPath.toByteArray(Charsets.UTF_8))
        .take(8).joinToString("") { "%02x".format(it) }
    val localBuildRoot = java.io.File(System.getProperty("user.home"), "Library/Caches/PlanTogether/$checkoutId")
    layout.buildDirectory.set(localBuildRoot.resolve("root"))
    subprojects { layout.buildDirectory.set(localBuildRoot.resolve(name)) }
}
