plugins {
    // Compose: FakeReaderNavigator implements the @Composable ReaderNavigator.Content.
    id("readebooks.android.library.compose")
}

dependencies {
    api(projects.core.model)
    api(projects.domain)
    api(projects.engine.api)
    api(platform(libs.junit5.bom))
    api(libs.junit5.jupiter)
    api(libs.kotlinx.coroutines.test)

    testImplementation(libs.turbine)
    testImplementation(libs.mockk)
}
