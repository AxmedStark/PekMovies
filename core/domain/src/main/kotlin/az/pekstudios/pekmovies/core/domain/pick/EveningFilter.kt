package az.pekstudios.pekmovies.core.domain.pick

/** What the user wants tonight. Null and an empty set mean "anything". */
data class EveningFilter(
    val maxMinutes: Int? = null,
    /** TMDB's numbers. A movie needs only one of them. */
    val genres: Set<Int> = emptySet(),
)
