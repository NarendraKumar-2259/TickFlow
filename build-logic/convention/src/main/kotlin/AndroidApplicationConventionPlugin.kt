import com.android.build.api.dsl.ApplicationExtension
import com.tickflow.buildlogic.JAVA_VERSION
import com.tickflow.buildlogic.configureKotlin
import com.tickflow.buildlogic.intVersion
import com.tickflow.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** `tickflow.android.application`: SDK levels, Java/Kotlin targets and lint for the app module. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")

            extensions.configure<ApplicationExtension> {
                compileSdk {
                    version =
                        release(libs.intVersion("compileSdk")) {
                            minorApiLevel = libs.intVersion("compileSdkMinor")
                        }
                }
                defaultConfig {
                    minSdk = libs.intVersion("minSdk")
                    targetSdk = libs.intVersion("targetSdk")
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                compileOptions {
                    sourceCompatibility = JAVA_VERSION
                    targetCompatibility = JAVA_VERSION
                }
                lint {
                    checkDependencies = true
                    abortOnError = true
                    warningsAsErrors = false
                }
            }
            configureKotlin()
        }
    }
}
