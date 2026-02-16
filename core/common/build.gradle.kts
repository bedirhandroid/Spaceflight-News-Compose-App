plugins {
    id("spaceflightcomposeapp.android.library")
    id("spaceflightcomposeapp.android.compose")
    id("spaceflightcomposeapp.android.hilt")
}

android {
    namespace = "com.bedirhandroid.core.common"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.ui)

    testImplementation(libs.bundles.testing.unit)
}
