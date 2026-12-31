package az.pekstudios.pekmovies.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MyListDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        PekMoviesDatabase::class.java,
    ).allowMainThreadQueries().build()
    private val dao = database.myListDao()

    @After
    fun tearDown() = database.close()

    @Test
    fun `the newest movie comes first`() = runTest {
        dao.add(movie(1, addedAt = 100))
        dao.add(movie(2, addedAt = 300))
        dao.add(movie(3, addedAt = 200))

        assertThat(dao.all().first().map { it.tmdbId }).containsExactly(2, 3, 1).inOrder()
    }

    @Test
    fun `adding a movie again keeps its first date`() = runTest {
        dao.add(movie(1, addedAt = 100))
        dao.add(movie(1, addedAt = 900))

        assertThat(dao.all().first()).containsExactly(movie(1, addedAt = 100))
    }

    @Test
    fun `only the chosen movie is removed`() = runTest {
        dao.add(movie(1, addedAt = 100))
        dao.add(movie(2, addedAt = 200))

        dao.remove(1)

        assertThat(dao.all().first()).containsExactly(movie(2, addedAt = 200))
    }

    private fun movie(id: Int, addedAt: Long) = ListedMovieEntity(
        tmdbId = id,
        title = "Movie $id",
        year = null,
        minutes = null,
        genres = "",
        posterPath = null,
        addedAt = addedAt,
    )
}
