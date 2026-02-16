plugins {
    id("spaceflightcomposeapp.android.library")
    id("spaceflightcomposeapp.android.compose")
}

android {
    namespace = "com.bedirhandroid.core.designsystem"
}

dependencies {
    implementation(libs.coil.compose)
    implementation(libs.androidx.compose.material.icons.extended)

    api(libs.androidx.compose.material3)
    api(libs.bundles.compose)
}
