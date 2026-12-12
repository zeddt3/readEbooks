plugins {
    id("readebooks.android.library.compose")
}

dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)
    api(libs.androidx.compose.ui)
}
