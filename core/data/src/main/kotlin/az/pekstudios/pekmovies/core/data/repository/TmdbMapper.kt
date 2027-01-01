package az.pekstudios.pekmovies.core.data.repository

import az.pekstudios.pekmovies.core.model.CreditsScene
import az.pekstudios.pekmovies.core.model.Movie
import az.pekstudios.pekmovies.core.model.MovieDetails
import az.pekstudios.pekmovies.core.model.MovieId
import az.pekstudios.pekmovies.core.network.remote.FoundMovieDto
import az.pekstudios.pekmovies.core.network.remote.MovieDto

/** TMDB's keyword "aftercreditsstinger". */
private const val AFTER_CREDITS = 179430

/** TMDB's keyword "duringcreditsstinger". */
private const val DURING_CREDITS = 179431

private const val YEAR_LENGTH = 4

/** Null when the answer has no number or no title, because such a movie can't be shown. */
internal fun FoundMovieDto.toMovie(): Movie? = movie(id, title)?.copy(
    year = releaseDate.year(),
    genres = genreIds.orEmpty().toSet(),
    posterPath = posterPath,
)

/** Null for the same reason. */
internal fun MovieDto.toDetails(): MovieDetails? = movie(id, title)?.let { movie ->
    val keywordIds = keywords?.keywords.orEmpty().mapNotNull { it.id }
    MovieDetails(
        movie = movie.copy(
            year = releaseDate.year(),
            minutes = runtime?.takeIf { it > 0 },
            genres = genres.orEmpty().mapNotNull { it.id }.toSet(),
            posterPath = posterPath,
        ),
        overview = overview?.takeIf(String::isNotBlank),
        creditsScenes = buildSet {
            if (DURING_CREDITS in keywordIds) add(CreditsScene.DURING)
            if (AFTER_CREDITS in keywordIds) add(CreditsScene.AFTER)
        },
    )
}

private fun movie(id: Int?, title: String?): Movie? =
    if (id == null || title.isNullOrBlank()) null else Movie(MovieId(id), title)

private fun String?.year(): Int? = this?.take(YEAR_LENGTH)?.toIntOrNull()
