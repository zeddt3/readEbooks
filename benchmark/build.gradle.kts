// Macrobenchmarks and Baseline Profile generation (NFR-01..04, AT type B).
// Runs on a real device only: ./gradlew :benchmark:connectedBenchmarkAndroidTest
plugins {
    alias(libs.plugins.android.test)
}

android {
    namespace = "ze.ebooks.reader.zddt3.benchmark"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        minSdk = 28 // Macrobenchmark requires API 28+
        targetSdk = 36
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    targetProjectPath = ":app"
    experimentalProperties["android.experimental.self-instrumenting"] = true
}

dependencies {
    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.uiautomator)
}
