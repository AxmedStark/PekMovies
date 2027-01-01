package az.pekstudios.pekmovies.core.data.di

import az.pekstudios.pekmovies.core.data.repository.MovieRepositoryImpl
import az.pekstudios.pekmovies.core.data.repository.MyListRepositoryImpl
import az.pekstudios.pekmovies.core.domain.repository.MovieRepository
import az.pekstudios.pekmovies.core.domain.repository.MyListRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {

    @Binds
    @Singleton
    fun bindMyListRepository(impl: MyListRepositoryImpl): MyListRepository

    @Binds
    @Singleton
    fun bindMovieRepository(impl: MovieRepositoryImpl): MovieRepository
}
