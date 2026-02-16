plugins {
    id("spaceflightcomposeapp.android.feature")
}

android {
    namespace = "com.bedirhandroid.feature.news"
}

dependencies {
    implementation(libs.paging.compose)
    implementation(libs.coil.compose)
}
