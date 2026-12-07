import com.android.build.api.dsl.LibraryExtension
import com.tickflow.buildlogic.JAVA_VERSION
import com.tickflow.buildlogic.configureKotlin
import com.tickflow.buildlogic.intVersion
import com.tickflow.buildlogic.lib
import com.tickflow.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

/**
 * `tickflow.android.library`: the base for every Android library module.
 *
 * The namespace is derived from the Gradle path (`:core:network` becomes
 * `com.tickflow.core.network`), so modules never have to repeat it.
 */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")

            extensions.configure<LibraryExtension> {
                namespace = "com.tickflow" + path.replace(':', '.')
                compileSdk {
                    version =
                        release(libs.intVersion("compileSdk")) {
                            minorApiLevel = libs.intVersion("compileSdkMinor")
                        }
                }
                defaultConfig {
                    minSdk = libs.intVersion("minSdk")
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                compileOptions {
                    sourceCompatibility = JAVA_VERSION
                    targetCompatibility = JAVA_VERSION
                }
                testOptions {
                    unitTests.isIncludeAndroidResources = true
                }
            }
            configureKotlin()

            // Modules that have no tests yet must not fail Gradle's "no tests discovered" check.
            tasks.withType<Test>().configureEach { failOnNoDiscoveredTests.set(false) }

            dependencies {
                add("testImplementation", libs.lib("junit4"))
                add("testImplementation", libs.lib("kotlinx-coroutines-test"))
            }
        }
    }
}
