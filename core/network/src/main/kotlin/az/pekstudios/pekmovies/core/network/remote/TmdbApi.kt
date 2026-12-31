package az.pekstudios.pekmovies.core.network.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** The movies of TMDB. The key is added to every request by the client. */
interface TmdbApi {

    @GET("search/movie?include_adult=false")
    suspend fun search(@Query("query") words: String): SearchDto

    /** With the keywords in the same answer, because they say if there is a scene after the credits. */
    @GET("movie/{id}?append_to_response=keywords")
    suspend fun movie(@Path("id") id: Int): MovieDto

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3/"
    }
}

data class SearchDto(val results: List<FoundMovieDto>?)

data class FoundMovieDto(
    val id: Int?,
    val title: String?,
    /** "2026-12-31", or empty when there is no date yet. */
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("genre_ids") val genreIds: List<Int>?,
    @SerializedName("poster_path") val posterPath: String?,
)

data class MovieDto(
    val id: Int?,
    val title: String?,
    @SerializedName("release_date") val releaseDate: String?,
    /** In minutes. 0 when nobody knows it. */
    val runtime: Int?,
    val genres: List<GenreDto>?,
    @SerializedName("poster_path") val posterPath: String?,
    val overview: String?,
    val keywords: KeywordsDto?,
)

data class GenreDto(val id: Int?)

data class KeywordsDto(val keywords: List<KeywordDto>?)

data class KeywordDto(val id: Int?)
