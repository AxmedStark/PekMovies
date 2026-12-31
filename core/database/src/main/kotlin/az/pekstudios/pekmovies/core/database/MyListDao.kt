package az.pekstudios.pekmovies.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MyListDao {

    @Query("SELECT * FROM my_list ORDER BY addedAt DESC, tmdbId DESC")
    fun all(): Flow<List<ListedMovieEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(movie: ListedMovieEntity)

    @Query("DELETE FROM my_list WHERE tmdbId = :tmdbId")
    suspend fun remove(tmdbId: Int)
}
