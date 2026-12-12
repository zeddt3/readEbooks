plugins {
    id("readebooks.android.library")
}

dependencies {
    implementation(projects.domain)
    implementation(projects.core.common)
    implementation(projects.core.database)
    implementation(projects.core.datastore)
}
