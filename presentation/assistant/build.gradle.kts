plugins {
    alias(libs.plugins.zouitel.androidLibrary)
    alias(libs.plugins.zouitel.androidCompose)
    alias(libs.plugins.zouitel.composeVoyager)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "zouitel.neighborhood.assistant"
}

dependencies {
    //Modules.
    implementation(projects.domain)
    implementation(projects.common.ui)
    implementation(projects.common.logic)
    implementation(projects.common.permissions)
    implementation(projects.common.oauth)
    api(projects.ai)
    implementation(projects.feedback)
    implementation(projects.document)

    //Serialization.
    implementation(libs.kotlinx.serialization.json)

    //Pebble (template engine)
    implementation(libs.pebble)

    //Okhttp.
    implementation(libs.okhttp)
    implementation(libs.okhttp.sse)
    implementation(libs.okhttp.logging)

    //Firebase.
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.config)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)

    //QuickJs.
    implementation(libs.quickjs)
    implementation(libs.lifecycle.process)

    //Apache commons
    implementation(libs.commons.text)

    //Cloudy.
    implementation(libs.compose.cloudy)

    //Coil.
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)
    implementation(libs.zoomable.coil)

    //Ucrop.
    implementation(libs.ucrop)

    // ktor client
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)

    // mcp
    implementation(libs.modelcontextprotocol.kotlin.sdk)

    // YAML front matter
    implementation(libs.snakeyaml)

    implementation(libs.zxing.core)
    // EXIF orientation for picked images
    implementation(libs.androidx.exifinterface)
    // Image metadata extractor
    // https://github.com/drewnoakes/metadata-extractor
    implementation(libs.metadata.extractor)
}