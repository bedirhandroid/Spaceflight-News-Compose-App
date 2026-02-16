plugins {
    id("spaceflightcomposeapp.android.feature")
}

android {
    namespace = "com.bedirhandroid.feature.search"
}

dependencies {
    implementation(libs.paging.compose)
    implementation(libs.coil.compose)
}
