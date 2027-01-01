plugins {
    alias(libs.plugins.pek.android.library)
    alias(libs.plugins.pek.android.hilt)
}

android {
    namespace = "az.pekstudios.pekmovies.core.data"
}

dependencies {
    api(projects.core.domain)
    implementation(projects.core.database)
    implementation(projects.core.network)

    implementation(libs.timber)

    testImplementation(projects.platform.testing)
}
