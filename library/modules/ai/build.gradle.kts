import com.michaelflisar.kmpdevtools.BuildFileUtil
import com.michaelflisar.kmpdevtools.Targets
import com.michaelflisar.kmpdevtools.configs.*
import com.michaelflisar.kmpdevtools.core.Target
import com.michaelflisar.kmpdevtools.setupDependencies

plugins {
    // kmp + app/library
    alias(libs.plugins.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.android.library.kmp)
    // org.jetbrains.kotlin
    alias(libs.plugins.jetbrains.kotlin.compose)
    alias(libs.plugins.jetbrains.kotlin.serialization)
    // org.jetbrains.compose
    alias(libs.plugins.jetbrains.compose)
    // docs, publishing, validation
    alias(libs.plugins.dokka)
    alias(libs.plugins.vanniktech.maven.publish.base)
    alias(libs.plugins.binary.compatibility.validator)
    // build tools
    alias(mflisar.plugins.kmpdevtools.buildplugin)
}

// ------------------------
// Setup
// ------------------------

val module = LibraryModuleConfig.read(project)

val buildTargets = Targets(
    Target.ANDROID,
    Target.IOS,
    Target.JVM,
    Target.WASM
)

val androidConfig = AndroidLibraryConfig.create(
    libraryModuleConfig = module,
    compileSdk = app.versions.compileSdk,
    minSdk = app.versions.minSdk,
    enableAndroidResources = true
)

compose.resources {
    packageOfResClass = "${module.projectNamespace}.ai.resources"
    publicResClass = true
}

// -------------------
// Kotlin
// -------------------

kotlin {

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    //-------------
    // Targets
    //-------------

    buildTargets.setupTargetsLibrary(module)
    android {
        buildTargets.setupTargetsAndroidLibrary(module, androidConfig, this) {
            optimization {
                consumerKeepRules.apply {
                    publish = true
                    file("consumer-rules.pro")
                }
            }
        }
    }

    // -------
    // Sources
    // -------

    sourceSets {

        // ---------------------
        // custom source sets
        // ---------------------

        val aiNotSupportedMain = create("aiNotSupportedMain") { dependsOn(commonMain.get()) }
        val aiRoomMain = create("aiRoomMain") { dependsOn(commonMain.get()) }

        setupDependencies(module, buildTargets, sourceSets) {

            aiNotSupportedMain supportedBy !Target.ANDROID
            // Room has no Wasm target; keep its optional adapter out of Wasm metadata.
            aiRoomMain supportedBy !Target.WASM

        }

        // ---------------------
        // dependencies
        // ---------------------

        commonMain.dependencies {
            api(libs.jetbrains.compose.foundation)
            api(libs.jetbrains.compose.runtime)
            api(libs.jetbrains.compose.components.resources)
            implementation(libs.jetbrains.compose.ui.backhandler)
            api(libs.jetbrains.kotlinx.coroutines.core)
            api(libs.jetbrains.kotlinx.serialization.core)
            api(libs.jetbrains.kotlinx.serialization.json)
            api(mflisar.composestyled.core)

            implementation(libs.jetbrains.compose.material.icons.extended)
            implementation(libs.jetbrains.kotlinx.datetime)
            implementation(mflisar.lumberjack.core)
        }

        aiRoomMain.dependencies {
            api(project(":toolbox:modules:room"))
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(deps.google.mlkit.genai.prompt)
        }
    }
}

// -------------------
// Publish
// -------------------

BuildFileUtil.setupMavenPublish(module)
