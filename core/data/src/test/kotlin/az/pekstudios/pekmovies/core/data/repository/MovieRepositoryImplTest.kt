package az.pekstudios.pekmovies.core.data.repository

import az.pekstudios.pekmovies.core.model.CreditsScene
import az.pekstudios.pekmovies.core.model.Movie
import az.pekstudios.pekmovies.core.model.MovieDetails
import az.pekstudios.pekmovies.core.model.MovieId
import az.pekstudios.pekmovies.core.network.remote.FoundMovieDto
import az.pekstudios.pekmovies.core.network.remote.GenreDto
import az.pekstudios.pekmovies.core.network.remote.KeywordDto
import az.pekstudios.pekmovies.core.network.remote.KeywordsDto
import az.pekstudios.pekmovies.core.network.remote.MovieDto
import az.pekstudios.pekmovies.core.network.remote.SearchDto
import az.pekstudios.pekmovies.core.network.remote.TmdbApi
import az.pekstudios.platform.common.DataError
import az.pekstudios.platform.common.PekResult
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class MovieRepositoryImplTest {

    private val api = FakeTmdbApi()
    private val repository = MovieRepositoryImpl(api)

    @Test
    fun `the found movies keep the order of the search`() = runTest {
        api.found = listOf(
            FoundMovieDto(2, "The Duck 2", "", emptyList(), null),
            FoundMovieDto(1, "The Duck", "2026-12-31", listOf(35), "/duck.jpg"),
        )

        assertThat(repository.search(" the duck ")).isEqualTo(
            PekResult.Success(
                listOf(
                    Movie(MovieId(2), "The Duck 2"),
                    Movie(MovieId(1), "The Duck", 2026, genres = setOf(35), posterPath = "/duck.jpg"),
                ),
            ),
        )
        assertThat(api.words).containsExactly("the duck")
    }

    /** Two equal keys in a list would crash the screen. */
    @Test
    fun `broken and double movies are left out`() = runTest {
        api.found = listOf(
            FoundMovieDto(null, "No number", null, null, null),
            FoundMovieDto(3, " ", null, null, null),
            FoundMovieDto(1, "The Duck", null, null, null),
            FoundMovieDto(1, "The Duck", null, null, null),
        )

        assertThat(repository.search("duck")).isEqualTo(PekResult.Success(listOf(Movie(MovieId(1), "The Duck"))))
    }

    @Test
    fun `empty words ask nobody`() = runTest {
        assertThat(repository.search("  ")).isEqualTo(PekResult.Success(emptyList<Movie>()))
        assertThat(api.words).isEmpty()
    }

    @Test
    fun `no internet is not an empty result`() = runTest {
        api.error = IOException("offline")

        assertThat(repository.search("duck")).isEqualTo(PekResult.Failure(DataError.Network))
        assertThat(repository.details(MovieId(1))).isEqualTo(PekResult.Failure(DataError.Network))
    }

    @Test
    fun `the details have the length and the scenes`() = runTest {
        api.movie = DUCK.copy(keywords = KeywordsDto(listOf(KeywordDto(7), KeywordDto(179430), KeywordDto(179431))))

        assertThat(repository.details(MovieId(1))).isEqualTo(
            PekResult.Success(
                MovieDetails(
                    movie = Movie(MovieId(1), "The Duck", 2026, 95, setOf(35), "/duck.jpg"),
                    overview = "A duck.",
                    creditsScenes = setOf(CreditsScene.DURING, CreditsScene.AFTER),
                ),
            ),
        )
    }

    /** 0 minutes would pass every "not longer than" filter. */
    @Test
    fun `what TMDB does not know is not known`() = runTest {
        api.movie = MovieDto(1, "The Duck", "", 0, null, null, "", null)

        assertThat(repository.details(MovieId(1)))
            .isEqualTo(PekResult.Success(MovieDetails(Movie(MovieId(1), "The Duck"))))
    }

    @Test
    fun `details without a title are not found`() = runTest {
        api.movie = DUCK.copy(title = null)

        assertThat(repository.details(MovieId(1))).isEqualTo(PekResult.Failure(DataError.NotFound))
    }

    private class FakeTmdbApi : TmdbApi {
        var found: List<FoundMovieDto>? = null
        var movie = DUCK
        var error: IOException? = null
        val words = mutableListOf<String>()

        override suspend fun search(words: String): SearchDto {
            error?.let { throw it }
            this.words += words
            return SearchDto(found)
        }

        override suspend fun movie(id: Int): MovieDto {
            error?.let { throw it }
            return movie
        }
    }

    private companion object {
        val DUCK = MovieDto(1, "The Duck", "2026-12-31", 95, listOf(GenreDto(35)), "/duck.jpg", "A duck.", null)
    }
}
