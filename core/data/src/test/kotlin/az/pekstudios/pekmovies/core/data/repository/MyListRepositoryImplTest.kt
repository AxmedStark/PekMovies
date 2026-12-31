package az.pekstudios.pekmovies.core.data.repository

import android.database.SQLException
import az.pekstudios.pekmovies.core.database.ListedMovieEntity
import az.pekstudios.pekmovies.core.database.MyListDao
import az.pekstudios.pekmovies.core.model.ListedMovie
import az.pekstudios.pekmovies.core.model.Movie
import az.pekstudios.pekmovies.core.model.MovieId
import az.pekstudios.platform.common.PekResult
import az.pekstudios.platform.common.isSuccess
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class MyListRepositoryImplTest {

    private val dao = FakeMyListDao()
    private val repository = MyListRepositoryImpl(dao, Clock.fixed(NOW, ZoneOffset.UTC))

    @Test
    fun `an added movie comes back with everything and the time`() = runTest {
        repository.add(MOVIE)

        assertThat(repository.movies.first()).isEqualTo(PekResult.Success(listOf(ListedMovie(MOVIE, NOW))))
    }

    @Test
    fun `a movie that is not out yet can be added without details`() = runTest {
        val announced = Movie(MovieId(7), "Announced")

        repository.add(announced)

        assertThat(repository.movies.first()).isEqualTo(PekResult.Success(listOf(ListedMovie(announced, NOW))))
    }

    @Test
    fun `a removed movie is gone`() = runTest {
        repository.add(MOVIE)

        repository.remove(MOVIE.id)

        assertThat(repository.movies.first()).isEqualTo(PekResult.Success(emptyList<ListedMovie>()))
    }

    /** An empty list would tell the user that all movies are lost. */
    @Test
    fun `a broken database is a failure and not an empty list`() = runTest {
        dao.error = SQLException("disk full")

        assertThat(repository.add(MOVIE).isSuccess).isFalse()
        assertThat(repository.remove(MOVIE.id).isSuccess).isFalse()
        assertThat(repository.movies.first().isSuccess).isFalse()
    }

    private class FakeMyListDao : MyListDao {
        private val saved = mutableMapOf<Int, ListedMovieEntity>()
        var error: SQLException? = null

        override fun all() = flow {
            error?.let { throw it }
            emit(saved.values.toList())
        }

        override suspend fun add(movie: ListedMovieEntity) {
            error?.let { throw it }
            saved[movie.tmdbId] = movie
        }

        override suspend fun remove(tmdbId: Int) {
            error?.let { throw it }
            saved.remove(tmdbId)
        }
    }

    private companion object {
        val NOW: Instant = Instant.parse("2026-12-31T20:00:00Z")
        val MOVIE = Movie(MovieId(1), "First", 2026, minutes = 118, genres = setOf(28, 12), posterPath = "/first.jpg")
    }
}
