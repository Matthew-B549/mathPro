plugins {
    id("com.android.application") version "9.1.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}

val customBuildRoot = providers.gradleProperty("customBuildDir").orNull
if (customBuildRoot != null) {
    subprojects {
        layout.buildDirectory.set(file("$customBuildRoot/$name"))
    }
}
