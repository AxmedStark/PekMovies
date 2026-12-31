package az.pekstudios.pekmovies.core.domain.pick

import az.pekstudios.pekmovies.core.model.ListedMovie
import az.pekstudios.pekmovies.core.model.Movie
import java.time.LocalDate

/** The movies the user can choose from tonight, or why there are none. */
sealed interface BlindPick {

    /**
     * @property movies in the order of the list. Who shows them mixes them.
     * @property unknownLength how many were left out only because nobody knows how long they are.
     */
    data class Ready(val movies: List<Movie>, val unknownLength: Int) : BlindPick

    data object EmptyList : BlindPick

    /** There are movies, but none fits the filter. */
    data class NothingFits(val unknownLength: Int) : BlindPick

    /** Nothing is left today, but [nextDay] brings a movie back. */
    data class AllLater(val nextDay: LocalDate) : BlindPick

    /** The user answered every movie, and none comes back by itself. */
    data object AllAnswered : BlindPick
}

fun blindPick(
    list: List<ListedMovie>,
    answers: Collection<GivenAnswer>,
    filter: EveningFilter,
    today: LocalDate,
): BlindPick {
    val answerOf = answers.associateBy { it.movie }
    val open = list.map { it.movie }.filter { answerOf[it.id].isOpen(today) }
    return when {
        list.isEmpty() -> BlindPick.EmptyList
        open.isEmpty() -> nothingOpen(list.mapNotNull { answerOf[it.movie.id] })
        else -> filtered(open, filter)
    }
}

private fun nothingOpen(answers: List<GivenAnswer>): BlindPick =
    answers.mapNotNull { it.returnsOn() }.minOrNull()?.let(BlindPick::AllLater) ?: BlindPick.AllAnswered

private fun filtered(open: List<Movie>, filter: EveningFilter): BlindPick {
    val inGenre = open.filter { filter.genres.isEmpty() || it.genres.any(filter.genres::contains) }
    val fitting = inGenre.filter { it.fits(filter.maxMinutes) }
    val unknownLength = if (filter.maxMinutes == null) 0 else inGenre.count { it.minutes == null }
    return if (fitting.isEmpty()) {
        BlindPick.NothingFits(unknownLength)
    } else {
        BlindPick.Ready(fitting, unknownLength)
    }
}

private const val DAYS_UNTIL_LATER = 7L

private fun GivenAnswer?.isOpen(today: LocalDate): Boolean =
    this == null || returnsOn()?.let { !today.isBefore(it) } == true

/** Null when the movie does not come back by itself. */
private fun GivenAnswer.returnsOn(): LocalDate? = day.plusDays(DAYS_UNTIL_LATER).takeIf { answer == Answer.LATER }

private fun Movie.fits(maxMinutes: Int?): Boolean = maxMinutes == null || minutes?.let { it <= maxMinutes } == true
