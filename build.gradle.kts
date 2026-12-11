plugins {
    kotlin("jvm") version "2.3.21"
    id("org.jetbrains.intellij.platform") version "2.13.1"
}

group = "dev.ayahwaqfa"
version = "0.1.1"

repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}

dependencies {
    intellijPlatform {
        val studioPath = providers.gradleProperty("studioPath").orNull
        if (studioPath != null) local(studioPath) else androidStudio("2026.2.3.6")
        pluginVerifier()
    }
    testImplementation("junit:junit:4.13.2")
}

kotlin { jvmToolchain(25) }

intellijPlatform {
    buildSearchableOptions = false
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "262"
            untilBuild = "262.*"
        }
    }
    pluginVerification {
        ides {
            val studioPath = providers.gradleProperty("studioPath").orNull
            if (studioPath != null) local(studioPath) else create(org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.AndroidStudio, "2026.2.3.6")
        }
    }
}
