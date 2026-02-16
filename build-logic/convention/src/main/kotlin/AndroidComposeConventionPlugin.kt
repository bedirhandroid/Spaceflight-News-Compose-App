import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Jetpack Compose icin convention plugin.
 * Compose compiler ve UI bagimliliklarini yapilandirir.
 */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            val extension = extensions.findByType(CommonExtension::class.java)
            extension?.apply {
                buildFeatures {
                    compose = true
                }
            }

            dependencies {
                val bom = versionCatalog.findLibrary("androidx-compose-bom").get()
                add("implementation", platform(bom))
                add("androidTestImplementation", platform(bom))

                add("implementation", versionCatalog.findBundle("compose").get())
                add("debugImplementation", versionCatalog.findBundle("compose-debug").get())
            }
        }
    }
}
