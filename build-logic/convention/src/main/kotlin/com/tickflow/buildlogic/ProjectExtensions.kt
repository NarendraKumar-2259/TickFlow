package com.tickflow.buildlogic

import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/** The `libs` version catalog, readable from convention plugins. */
internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.lib(alias: String): Provider<MinimalExternalModuleDependency> = findLibrary(alias).get()

internal fun VersionCatalog.intVersion(alias: String): Int = findVersion(alias).get().requiredVersion.toInt()

/** Bytecode level for every module. Java 17 is the floor for AGP 9 and the Ktor server. */
internal val JAVA_VERSION = JavaVersion.VERSION_17

/**
 * Shared Kotlin compiler settings.
 *
 * Core modules use explicit API mode, so every public declaration must state its visibility
 * and return type. That keeps the module boundaries deliberate: nothing leaks by accident.
 */
internal fun Project.configureKotlin() {
    val explicitApi = path.startsWith(":core:")
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            if (explicitApi && !name.contains("Test")) {
                freeCompilerArgs.add("-Xexplicit-api=strict")
            }
        }
    }
}
