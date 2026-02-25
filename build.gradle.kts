plugins {
    kotlin("jvm") version "1.8.22"
    id("org.jetbrains.compose") version "1.5.11"
    kotlin("plugin.serialization") version "1.8.22"
}

repositories {
    google()
    mavenCentral()
}

kotlin {
    sourceSets {
        main {
            kotlin.srcDirs("src")
        }
    }
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
}

compose.desktop {
    application {
        mainClass = "MainKt"

        nativeDistributions {
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.AppImage,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Deb
            )
            packageName = "KotlinProductivity"
            packageVersion = "1.0.0"
        }
    }
}
