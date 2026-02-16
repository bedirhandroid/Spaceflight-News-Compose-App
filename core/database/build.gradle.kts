plugins {
    id("spaceflightcomposeapp.android.library")
    id("spaceflightcomposeapp.android.hilt")
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.bedirhandroid.core.database"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))

    api(libs.bundles.room)
    ksp(libs.room.compiler)

    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.bundles.testing.unit)
    testImplementation(libs.room.testing)
}
