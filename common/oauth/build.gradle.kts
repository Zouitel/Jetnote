plugins {
    alias(libs.plugins.zouitel.androidLibrary)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.zouitel.oauth"
}

dependencies {
    api(libs.okhttp)

    implementation(libs.androidx.browser)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.cio)
}