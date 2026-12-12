plugins {
    id("readebooks.android.application")
    id("readebooks.hilt")
}

android {
    namespace = "ze.ebooks.reader.zddt3"

    defaultConfig {
        applicationId = "ze.ebooks.reader.zddt3"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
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
    implementation(libs.androidx.profileinstaller)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
