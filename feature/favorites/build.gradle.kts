plugins {
    id("spaceflightcomposeapp.android.feature")
}

android {
    namespace = "com.bedirhandroid.feature.favorites"
}

dependencies {
    implementation(libs.coil.compose)
}
