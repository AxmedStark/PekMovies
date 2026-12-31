package az.pekstudios.pekmovies.core.model

data class MovieDetails(
    val movie: Movie,
    /** What the movie is about. Null is "not known". */
    val overview: String? = null,
    /** Empty means "not known". It never means that there is no scene. */
    val creditsScenes: Set<CreditsScene> = emptySet(),
)

/** Where an extra scene is. What happens in it would be a spoiler, so the app does not know it. */
enum class CreditsScene { DURING, AFTER }
