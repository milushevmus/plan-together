plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.plantogether"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.plantogether"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }
    val debugBackend = providers.gradleProperty("planTogetherBackendUrl").getOrElse("http://10.0.2.2:8000")
    val releaseBackend = providers.gradleProperty("planTogetherReleaseBackendUrl").getOrElse("")
    require(releaseBackend.isEmpty() || releaseBackend.startsWith("https://")) { "Release backend must use HTTPS" }
    buildTypes {
        getByName("debug") { buildConfigField("String", "BACKEND_URL", "\"${debugBackend.replace("\\", "\\\\").replace("\"", "\\\"")}\"") }
        getByName("release") { buildConfigField("String", "BACKEND_URL", "\"${releaseBackend.replace("\\", "\\\\").replace("\"", "\\\"")}\"") }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.navigation:navigation-compose:2.10.2")
    implementation("androidx.room:room-runtime:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    testImplementation("junit:junit:4.13.2")
}
