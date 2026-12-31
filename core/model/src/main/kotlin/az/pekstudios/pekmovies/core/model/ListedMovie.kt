package az.pekstudios.pekmovies.core.model

import java.time.Instant

/** A movie in the user's own list. */
data class ListedMovie(val movie: Movie, val addedAt: Instant)
