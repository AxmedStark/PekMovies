package az.pekstudios.pekmovies.core.data.repository

import android.database.SQLException
import az.pekstudios.pekmovies.core.database.ListedMovieEntity
import az.pekstudios.pekmovies.core.database.MyListDao
import az.pekstudios.pekmovies.core.domain.repository.MyListRepository
import az.pekstudios.pekmovies.core.model.ListedMovie
import az.pekstudios.pekmovies.core.model.Movie
import az.pekstudios.pekmovies.core.model.MovieId
import az.pekstudios.platform.common.DataError
import az.pekstudios.platform.common.PekResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.time.Clock
import javax.inject.Inject

internal class MyListRepositoryImpl @Inject constructor(private val dao: MyListDao, private val clock: Clock) :
    MyListRepository {

    override val movies: Flow<PekResult<List<ListedMovie>>> = dao.all()
        .map<_, PekResult<List<ListedMovie>>> { movies ->
            PekResult.Success(movies.map(ListedMovieEntity::toListedMovie))
        }
        .catch { problem ->
            // Anything else is a mistake in the code and has to be seen.
            if (problem !is SQLException) throw problem
            Timber.w(problem, "The list could not be read")
            emit(PekResult.Failure(DataError.Unknown(problem)))
        }

    override suspend fun add(movie: Movie): PekResult<Unit> =
        change { dao.add(ListedMovie(movie, clock.instant()).toEntity()) }

    override suspend fun remove(id: MovieId): PekResult<Unit> = change { dao.remove(id.tmdb) }

    private suspend fun change(block: suspend () -> Unit): PekResult<Unit> = try {
        PekResult.Success(block())
    } catch (e: SQLException) {
        Timber.w(e, "The list could not be changed")
        PekResult.Failure(DataError.Unknown(e))
    }
}
