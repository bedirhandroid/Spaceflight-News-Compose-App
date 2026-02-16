import com.android.build.gradle.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * Feature modulleri icin convention plugin.
 * Compose, Hilt, Navigation ve ortak bagimliliklari icerir.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply {
                apply("spaceflightcomposeapp.android.library")
                apply("spaceflightcomposeapp.android.compose")
                apply("spaceflightcomposeapp.android.hilt")
                apply("org.jetbrains.kotlin.plugin.serialization")
            }

            extensions.configure<LibraryExtension> {
                defaultConfig {
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
            }

            dependencies {
                add("implementation", project(":core:common"))
                add("implementation", project(":core:domain"))
                add("implementation", project(":core:designsystem"))

                add("implementation", versionCatalog.findLibrary("hilt-navigation-compose").get())
                add("implementation", versionCatalog.findLibrary("androidx-lifecycle-runtime-compose").get())
                add("implementation", versionCatalog.findLibrary("androidx-lifecycle-viewmodel-compose").get())
                add("implementation", versionCatalog.findLibrary("androidx-navigation-compose").get())
                add("implementation", versionCatalog.findLibrary("kotlinx-serialization-json").get())

                add("testImplementation", versionCatalog.findBundle("testing-unit").get())
                add("androidTestImplementation", versionCatalog.findBundle("testing-android").get())
            }
        }
    }
}
