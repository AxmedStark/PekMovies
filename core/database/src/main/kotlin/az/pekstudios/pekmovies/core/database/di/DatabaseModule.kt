package az.pekstudios.pekmovies.core.database.di

import android.content.Context
import androidx.room.Room
import az.pekstudios.pekmovies.core.database.MyListDao
import az.pekstudios.pekmovies.core.database.PekMoviesDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PekMoviesDatabase =
        Room.databaseBuilder(context, PekMoviesDatabase::class.java, "pekmovies_db").build()

    @Provides
    fun provideMyListDao(database: PekMoviesDatabase): MyListDao = database.myListDao()
}
