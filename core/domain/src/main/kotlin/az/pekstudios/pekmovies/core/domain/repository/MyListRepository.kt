package az.pekstudios.pekmovies.core.domain.repository

import az.pekstudios.pekmovies.core.model.ListedMovie
import az.pekstudios.pekmovies.core.model.Movie
import az.pekstudios.pekmovies.core.model.MovieId
import az.pekstudios.platform.common.PekResult
import kotlinx.coroutines.flow.Flow

/** The movies the user wants to see. They are saved on the phone and need no account. */
interface MyListRepository {

    /** The newest first, and again after each change. A failure is not an empty list. */
    val movies: Flow<PekResult<List<ListedMovie>>>

    /** A movie that is already in the list stays as it is. */
    suspend fun add(movie: Movie): PekResult<Unit>

    suspend fun remove(id: MovieId): PekResult<Unit>
}
