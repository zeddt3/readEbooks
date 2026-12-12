plugins {
    id("readebooks.android.application")
    id("readebooks.hilt")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "ze.ebooks.reader.zddt3"

    defaultConfig {
        applicationId = "ze.ebooks.reader.zddt3"
        versionCode = 1
        versionName = "0.1.0"
    }

    // BuildConfig.DEBUG gates StrictMode; VERSION_NAME/CODE go into the anonymized crash report (T0.8).
    buildFeatures.buildConfig = true

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    testOptions.unitTests.isIncludeAndroidResources = true
}

roborazzi {
    // Golden images are committed next to the tests (record: recordRoborazziDebug, check: verifyRoborazziDebug).
    outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.designsystem)
    implementation(projects.domain)

    implementation(projects.data.library)
    implementation(projects.data.annotation)
    implementation(projects.data.backup)

    // Concrete engines are wired only here, via Hilt multibinding (docs/plan.md "Quy tắc phụ thuộc").
    implementation(projects.engine.api)
    implementation(projects.engine.epub)
    implementation(projects.engine.pdf)
    implementation(projects.engine.convert)
    // :engine:djvu is deferred (GPL, closed source); not wired into the app.

    implementation(projects.feature.library)
    implementation(projects.feature.reader)
    implementation(projects.feature.annotations)
    implementation(projects.feature.tts)
    implementation(projects.feature.settings)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.profileinstaller)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // Debug-only leak detection; never shipped in release (T0.8).
    debugImplementation(libs.leakcanary.android)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
