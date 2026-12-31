package az.pekstudios.pekmovies.core.model

/** What a list or a card shows of a movie. Null is "not known", which happens often before a release. */
data class Movie(
    val id: MovieId,
    val title: String,
    val year: Int? = null,
    val minutes: Int? = null,
    /** TMDB's numbers of the genres. */
    val genres: Set<Int> = emptySet(),
    /** The last part of the picture's address at TMDB. */
    val posterPath: String? = null,
)
