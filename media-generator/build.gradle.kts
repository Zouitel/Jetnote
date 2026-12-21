plugins {
    alias(libs.plugins.zouitel.androidLibrary)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.zouitel.media_generator"
}

dependencies {
    implementation(projects.common.logic)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
}