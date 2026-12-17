import com.michaelflisar.kmpdevtools.BuildFileUtil
import com.michaelflisar.kmpdevtools.configs.*

plugins {
    // kmp + app/library
    alias(libs.plugins.android.application)
    // org.jetbrains.kotlin
    alias(libs.plugins.jetbrains.kotlin.compose)
    // org.jetbrains.compose
    // --
    // docs, publishing, validation
    // --
    // build tools
    alias(mflisar.plugins.kmpdevtools.buildplugin)
    // others
    // ...
}

// ------------------------
// Setup
// ------------------------

val module = AppModuleConfig.read(project)

val androidConfig = AndroidAppConfig(
    compileSdk = app.versions.compileSdk,
    minSdk = app.versions.minSdk,
    targetSdk = app.versions.targetSdk
)

// -------------------
// Configurations
// -------------------

// android configuration
android {

    androidResources {
        generateLocaleConfig = true
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
    }

    BuildFileUtil.setupAndroidApp(
        appModuleConfig = module,
        androidAppConfig = androidConfig,
        generateResAppName = true,
        buildConfig = true,
        checkDebugKeyStoreProperty = true,
        setupBuildTypesDebugAndRelease = true
    )

    //defaultConfig {
    //    missingDimensionStrategy("platform", "play")
    //}
}

dependencies {

    // desugar
    coreLibraryDesugaring(libs.desugar)

    // Library
    implementation(project(":demo:shared"))
    implementation("io.github.hyochan:kmp-iap:${deps.versions.openiap.get()}") {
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
}

// ------------------------
// Proguard Map aus AAB extrahieren + im release Ordner abspeichern
// ------------------------

BuildFileUtil.registerExtractProguardMapFromAABTask(
    appModuleConfig = module
)