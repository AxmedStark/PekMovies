package az.pekstudios.pekmovies.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "my_list")
data class ListedMovieEntity(
    @PrimaryKey val tmdbId: Int,
    val title: String,
    val year: Int?,
    val minutes: Int?,
    /** Numbers with commas between them, for example "28,12". */
    val genres: String,
    val posterPath: String?,
    /** Milliseconds since 1970. */
    val addedAt: Long,
)
