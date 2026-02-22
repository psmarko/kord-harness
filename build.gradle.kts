plugins {
    kotlin("multiplatform") version "2.3.0"
}

repositories {
    mavenCentral()
    maven("https://jitpack.io") // For com.github.walkyst.JAADec-fork:jaadec-ext-aac & ibxm-fork:com.github.walkyst:ibxm-fork
}

kotlin {
    jvm()

    sourceSets {
        commonMain {
            dependencies {
                implementation("dev.kord:core-voice")
            }
        }

        jvmMain {
            dependencies {
                implementation("org.slf4j:slf4j-simple:2.0.17")
                implementation("dev.arbjerg:lavaplayer:2.2.6")
            }
        }
    }
}