plugins {
    id("readebooks.android.library")
}

dependencies {
    api(projects.core.model)
    api(projects.domain)
    api(platform(libs.junit5.bom))
    api(libs.junit5.jupiter)
    api(libs.kotlinx.coroutines.test)
}
