import java.util.Properties

plugins {
    alias(libs.plugins.pek.android.library)
    alias(libs.plugins.pek.android.hilt)
}

// The environment first, so that GitHub never writes a file with a key.
// secrets.properties is for the own computer and is not in git.
val secrets = Properties().apply {
    rootProject.file("secrets.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}
val tmdbApiKey: String = System.getenv("TMDB_API_KEY") ?: secrets.getProperty("TMDB_API_KEY") ?: ""

android {
    namespace = "az.pekstudios.pekmovies.core.network"

    defaultConfig {
        buildConfigField("String", "TMDB_API_KEY", "\"$tmdbApiKey\"")
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    // api: who calls a service also turns its exceptions into errors.
    api(projects.platform.network)
    implementation(libs.retrofit.converter.gson)

    testImplementation(projects.platform.testing)
    testImplementation(libs.okhttp.mockwebserver)
}
