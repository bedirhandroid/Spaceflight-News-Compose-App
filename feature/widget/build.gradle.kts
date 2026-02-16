plugins {
    id("spaceflightcomposeapp.android.library")
    id("spaceflightcomposeapp.android.hilt")
}

android {
    namespace = "com.bedirhandroid.feature.widget"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(project(":core:database"))

    implementation(libs.glance.appwidget)
    implementation(libs.glance.material3)
    implementation(libs.work.runtime.ktx)
    implementation(libs.hilt.work)
    ksp(libs.hilt.work.compiler)

    implementation(libs.coil.compose)
    implementation(libs.kotlinx.coroutines.android)
}
