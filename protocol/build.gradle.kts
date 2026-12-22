plugins {
    id("kit.kmp.library")
    id("kit.publish")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.poko)
}

description = "The VDK's wire contract: its methods, topics, their types and the error codes."

kotlin {
    // The module that declares KitInternal uses it everywhere.
    compilerOptions { optIn.add("com.macedonga.visor.kit.protocol.KitInternal") }

    sourceSets.commonMain.dependencies {
        api(libs.kotlinx.serialization.json)
    }
}
