package az.pekstudios.pekmovies.core.domain.pick

import az.pekstudios.pekmovies.core.model.MovieId
import java.time.LocalDate

/** What the user said about a movie in the blind pick. */
enum class Answer {
    YES,

    /** Out of the pick, but still in the list. */
    NO,

    /** Not today, but later: the movie comes back by itself. */
    LATER,
}

/** An answer and the day it was given. A movie has only its last one. */
data class GivenAnswer(val movie: MovieId, val answer: Answer, val day: LocalDate)
