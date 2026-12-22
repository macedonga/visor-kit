import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    id("org.jetbrains.kotlin.multiplatform")
}

// The JVM target for Android, Visor on a computer and the visor command; the iOS targets for Visor on an iPhone.
kotlin {
    compilerOptions.freeCompilerArgs.add("-Xexpect-actual-classes")

    jvm {
        // Phones run this code, so only the JDK 17 API, whichever JDK runs Gradle.
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            freeCompilerArgs.add("-Xjdk-release=17")
        }
    }
    iosArm64()
    iosSimulatorArm64()
}

// The ABI promise is the JVM one: what apps built against a released VDK call.
val jvmMain = the<KotlinMultiplatformExtension>().jvm().compilations["main"]
publicApiRules().configure { classes.from(jvmMain.output.classesDirs) }
