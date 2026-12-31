package az.pekstudios.pekmovies.core.data.repository

import az.pekstudios.pekmovies.core.domain.repository.MovieRepository
import az.pekstudios.pekmovies.core.model.Movie
import az.pekstudios.pekmovies.core.model.MovieDetails
import az.pekstudios.pekmovies.core.model.MovieId
import az.pekstudios.pekmovies.core.network.remote.TmdbApi
import az.pekstudios.platform.common.PekResult
import az.pekstudios.platform.common.orNotFound
import az.pekstudios.platform.network.runCatchingData
import javax.inject.Inject

internal class MovieRepositoryImpl @Inject constructor(private val api: TmdbApi) : MovieRepository {

    override suspend fun search(words: String): PekResult<List<Movie>> {
        val query = words.trim()
        if (query.isEmpty()) return PekResult.Success(emptyList())
        return runCatchingData("Movie search") {
            api.search(query).results.orEmpty().mapNotNull { it.toMovie() }.distinctBy { it.id }
        }
    }

    override suspend fun details(id: MovieId): PekResult<MovieDetails> =
        runCatchingData("Movie details") { api.movie(id.tmdb).toDetails() }.orNotFound()
}
