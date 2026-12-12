plugins {
    id("readebooks.android.library.compose")
    alias(libs.plugins.roborazzi)
}

android {
    testOptions.unitTests.isIncludeAndroidResources = true
}

roborazzi {
    // Golden images are committed next to the tests (record: recordRoborazziDebug, check: verifyRoborazziDebug).
    outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
}

dependencies {
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
