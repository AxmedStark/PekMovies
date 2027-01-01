package az.pekstudios.pekmovies.core.domain.repository

import az.pekstudios.pekmovies.core.model.Movie
import az.pekstudios.pekmovies.core.model.MovieDetails
import az.pekstudios.pekmovies.core.model.MovieId
import az.pekstudios.platform.common.PekResult

/** All movies there are, from the internet. */
interface MovieRepository {

    /** The best match first. The length of a found movie is not known, only [details] has it. */
    suspend fun search(words: String): PekResult<List<Movie>>

    suspend fun details(id: MovieId): PekResult<MovieDetails>
}
