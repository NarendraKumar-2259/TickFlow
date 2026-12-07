import com.tickflow.buildlogic.JAVA_VERSION
import com.tickflow.buildlogic.configureKotlin
import com.tickflow.buildlogic.lib
import com.tickflow.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

/**
 * `tickflow.jvm.library`: pure Kotlin modules (`core:model`, `core:common`).
 *
 * These modules have no Android dependency at all, so their tests run on the plain JVM
 * with JUnit 5 and are fast enough to run on every save.
 */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.jvm")

            extensions.configure<JavaPluginExtension> {
                sourceCompatibility = JAVA_VERSION
                targetCompatibility = JAVA_VERSION
            }
            configureKotlin()

            tasks.withType<Test>().configureEach { useJUnitPlatform() }

            dependencies {
                add("testImplementation", platform(libs.lib("junit5-bom")))
                add("testImplementation", libs.lib("junit5-jupiter"))
                add("testRuntimeOnly", libs.lib("junit5-platform-launcher"))
                add("testImplementation", libs.lib("kotlinx-coroutines-test"))
            }
        }
    }
}
