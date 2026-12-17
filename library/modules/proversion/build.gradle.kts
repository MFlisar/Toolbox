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
    // org.jetbrains.compose
    alias(libs.plugins.jetbrains.compose)
    // docs, publishing, validation
    alias(libs.plugins.dokka)
    alias(libs.plugins.vanniktech.maven.publish.base)
    alias(libs.plugins.binary.compatibility.validator)
    // build tools
    alias(mflisar.plugins.kmpdevtools.buildplugin)
    // others
    // ...
}

// ------------------------
// Setup
// ------------------------

val module = LibraryModuleConfig.read(project)

val buildTargets = Targets(
    Target.ANDROID,
    Target.IOS
)

val androidConfig = AndroidLibraryConfig.create(
    libraryModuleConfig = module,
    compileSdk = app.versions.compileSdk,
    minSdk = app.versions.minSdk,
    enableAndroidResources = false
)

// ------------------------
// Kotlin
// ------------------------

val KMP_IAP_VERSION = deps.versions.openiap.get()

kotlin {

    //-------------
    // Targets
    //-------------

    buildTargets.setupTargetsLibrary(module)
    android {
        buildTargets.setupTargetsAndroidLibrary(module, androidConfig, this)

        //localDependencySelection {
        //    productFlavorDimension("platform") {
        //        selectFrom.set(listOf("play"))
        //    }
        //}
    }

    // -------
    // Sources
    // -------

    sourceSets {

        // ---------------------
        // custom source sets
        // ---------------------

        // --

        // ---------------------
        // dependencies
        // ---------------------

        commonMain.dependencies {

            // compose
            implementation(libs.jetbrains.compose.runtime)
            implementation(libs.jetbrains.compose.material.icons.core)
            implementation(libs.jetbrains.compose.material.icons.extended)

            // compose preview
            implementation(libs.jetbrains.compose.ui.tooling.preview)

            implementation(mflisar.kotpreferences.core)

            //implementation(mflisar.composedialogs.core)
            //implementation(mflisar.composedialogs.dialog.info)

            implementation(mflisar.composestyled.libraries.dialogs)

            implementation("io.github.hyochan:kmp-iap:${KMP_IAP_VERSION}") {
                attributes {
                    attribute(
                        Attribute.of(
                            "com.android.build.api.attributes.ProductFlavor:platform",
                            String::class.java
                        ),
                        "play"
                    )
                }
            }
            //implementation(deps.openiap)


            // Library
            api(project(":toolbox:core"))

        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

/*
        androidMain.dependencies {
            // we must select an implementation on android only (amazon, google play, ...)
            //implementation("io.github.hyochan:kmp-iap-android-play:3.5.0")
            implementation(deps.openiap.android)
        }

        iosArm64Main.dependencies {
            //implementation("io.github.hyochan:kmp-iap-iosarm64:3.5.0")
            implementation(deps.openiap.iosarm64)
        }

        iosSimulatorArm64Main.dependencies {
            //implementation("io.github.hyochan:kmp-iap-iossimulatorarm64:3.5.0")
            implementation(deps.openiap.iossimulatorarm64)
        }
 */
    }
}

dependencies {
    // compose preview
    androidRuntimeClasspath(libs.jetbrains.compose.ui.tooling)

}

// -------------------
// Publish
// -------------------

BuildFileUtil.setupMavenPublish(module)