package az.pekstudios.pekmovies.core.network

import az.pekstudios.pekmovies.core.network.remote.TmdbApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

/** The general client comes from `:platform:network`. */
@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun provideTmdbApi(client: OkHttpClient): TmdbApi = tmdbApi(TmdbApi.BASE_URL, client, BuildConfig.TMDB_API_KEY)
}

/** Only this client knows the key, so it can't reach another server. */
internal fun tmdbApi(baseUrl: String, client: OkHttpClient, key: String): TmdbApi {
    val withKey = client.newBuilder()
        .followRedirects(false)
        .addInterceptor { chain ->
            val url = chain.request().url.newBuilder().addQueryParameter("api_key", key).build()
            chain.proceed(chain.request().newBuilder().url(url).build())
        }
        .build()
    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(withKey)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TmdbApi::class.java)
}
