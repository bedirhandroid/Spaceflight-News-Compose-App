plugins {
    id("spaceflightcomposeapp.android.library")
    id("spaceflightcomposeapp.android.hilt")
}

android {
    namespace = "com.bedirhandroid.core.domain"
}

dependencies {
    implementation(project(":core:common"))

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.paging.common)

    testImplementation(libs.bundles.testing.unit)
}
