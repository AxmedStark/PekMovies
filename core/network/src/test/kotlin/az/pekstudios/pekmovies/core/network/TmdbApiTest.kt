package az.pekstudios.pekmovies.core.network

import az.pekstudios.pekmovies.core.network.remote.FoundMovieDto
import az.pekstudios.pekmovies.core.network.remote.GenreDto
import az.pekstudios.pekmovies.core.network.remote.KeywordDto
import az.pekstudios.pekmovies.core.network.remote.KeywordsDto
import az.pekstudios.pekmovies.core.network.remote.MovieDto
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

/** The answers are written by hand after TMDB's documentation, with made-up movies. */
class TmdbApiTest {

    private val server = MockWebServer()

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.close()

    @Test
    fun `the found movies are read from the answer`() = runBlocking<Unit> {
        answer(
            """{"page":1,"results":[
                {"id":1,"title":"The Duck","release_date":"2026-12-31","genre_ids":[35,18],"poster_path":"/duck.jpg"},
                {"id":2,"title":"The Duck 2","release_date":"","genre_ids":[],"poster_path":null}
            ],"total_pages":1}""",
        )

        assertThat(api().search("the duck").results).containsExactly(
            FoundMovieDto(1, "The Duck", "2026-12-31", listOf(35, 18), "/duck.jpg"),
            FoundMovieDto(2, "The Duck 2", "", emptyList(), null),
        ).inOrder()
    }

    @Test
    fun `the words, the key and no adult movies are asked for`() = runBlocking<Unit> {
        answer("""{"results":[]}""")

        api().search("duck & goose")

        val url = server.takeRequest().url
        assertThat(url.encodedPath).isEqualTo("/search/movie")
        assertThat(url.queryParameter("query")).isEqualTo("duck & goose")
        assertThat(url.queryParameter("include_adult")).isEqualTo("false")
        assertThat(url.queryParameter("api_key")).isEqualTo("test")
    }

    @Test
    fun `the details come with the keywords in one request`() = runBlocking<Unit> {
        answer(
            """{"id":1,"title":"The Duck","release_date":"2026-12-31","runtime":95,"genres":[{"id":35,"name":"Comedy"}],
                "poster_path":"/duck.jpg","overview":"A duck.","keywords":{"keywords":[{"id":7,"name":"duck"}]}}""",
        )

        assertThat(api().movie(1)).isEqualTo(
            MovieDto(
                id = 1,
                title = "The Duck",
                releaseDate = "2026-12-31",
                runtime = 95,
                genres = listOf(GenreDto(35)),
                posterPath = "/duck.jpg",
                overview = "A duck.",
                keywords = KeywordsDto(listOf(KeywordDto(7))),
            ),
        )
        val url = server.takeRequest().url
        assertThat(url.encodedPath).isEqualTo("/movie/1")
        assertThat(url.queryParameter("append_to_response")).isEqualTo("keywords")
    }

    /** Else the key would go to the other server. */
    @Test
    fun `a redirect is not followed`() {
        server.enqueue(MockResponse.Builder().code(302).setHeader("Location", server.url("/elsewhere")).build())

        assertThrows(HttpException::class.java) { runBlocking { api().movie(1) } }
        assertThat(server.requestCount).isEqualTo(1)
    }

    private fun api() = tmdbApi(server.url("/").toString(), OkHttpClient(), key = "test")

    private fun answer(body: String) = server.enqueue(MockResponse.Builder().body(body).build())
}
