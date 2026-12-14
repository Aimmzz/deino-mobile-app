package com.deino.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.lib(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).orElseThrow { IllegalArgumentException("Library '$alias' tidak ada di libs.versions.toml") }

internal fun VersionCatalog.version(alias: String): String =
    findVersion(alias).orElseThrow { IllegalArgumentException("Versi '$alias' tidak ada di libs.versions.toml") }.requiredVersion

internal fun VersionCatalog.pluginId(alias: String): String =
    findPlugin(alias).orElseThrow { IllegalArgumentException("Plugin '$alias' tidak ada di libs.versions.toml") }.get().pluginId

/** Namespace Android diturunkan dari path Gradle, contoh `:core:designsystem` -> `com.deino.core.designsystem`. */
internal val Project.deinoNamespace: String
    get() = "com.deino" + path.replace(':', '.').replace('-', '_')
