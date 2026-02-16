plugins {
    id("spaceflightcomposeapp.android.library")
    id("spaceflightcomposeapp.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.bedirhandroid.core.network"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))

    implementation(libs.bundles.network)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.bundles.testing.unit)
}
