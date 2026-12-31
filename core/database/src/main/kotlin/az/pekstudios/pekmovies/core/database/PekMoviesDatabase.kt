package az.pekstudios.pekmovies.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ListedMovieEntity::class], version = 1, exportSchema = true)
abstract class PekMoviesDatabase : RoomDatabase() {
    abstract fun myListDao(): MyListDao
}
