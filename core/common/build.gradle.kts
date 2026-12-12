plugins {
    id("readebooks.android.library")
    id("readebooks.hilt")
}

dependencies {
    api(projects.core.model)
    implementation(libs.kotlinx.coroutines.android)
}
