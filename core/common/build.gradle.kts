plugins {
    id("readebooks.android.library")
}

dependencies {
    api(projects.core.model)
    implementation(libs.kotlinx.coroutines.android)
}
