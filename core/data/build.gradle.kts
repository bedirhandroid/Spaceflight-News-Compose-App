plugins {
    id("spaceflightcomposeapp.android.library")
    id("spaceflightcomposeapp.android.hilt")
}

android {
    namespace = "com.bedirhandroid.core.data"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))

    implementation(libs.paging.runtime)
    implementation(libs.kotlinx.coroutines.core)

    // Room for RemoteMediator
    implementation(libs.room.ktx)

    // Retrofit for HttpException
    implementation(libs.retrofit.core)

    testImplementation(libs.bundles.testing.unit)
    testImplementation(libs.paging.testing)
}
