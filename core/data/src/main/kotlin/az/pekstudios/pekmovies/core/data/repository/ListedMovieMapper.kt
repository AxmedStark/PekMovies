package az.pekstudios.pekmovies.core.data.repository

import az.pekstudios.pekmovies.core.database.ListedMovieEntity
import az.pekstudios.pekmovies.core.model.ListedMovie
import az.pekstudios.pekmovies.core.model.Movie
import az.pekstudios.pekmovies.core.model.MovieId
import java.time.Instant

internal fun ListedMovie.toEntity() = ListedMovieEntity(
    tmdbId = movie.id.tmdb,
    title = movie.title,
    year = movie.year,
    minutes = movie.minutes,
    genres = movie.genres.joinToString(","),
    posterPath = movie.posterPath,
    addedAt = addedAt.toEpochMilli(),
)

internal fun ListedMovieEntity.toListedMovie() = ListedMovie(
    movie = Movie(
        id = MovieId(tmdbId),
        title = title,
        year = year,
        minutes = minutes,
        genres = genres.split(",").mapNotNull(String::toIntOrNull).toSet(),
        posterPath = posterPath,
    ),
    addedAt = Instant.ofEpochMilli(addedAt),
)
