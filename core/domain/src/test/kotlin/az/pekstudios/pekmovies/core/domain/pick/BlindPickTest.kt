package az.pekstudios.pekmovies.core.domain.pick

import az.pekstudios.pekmovies.core.model.ListedMovie
import az.pekstudios.pekmovies.core.model.Movie
import az.pekstudios.pekmovies.core.model.MovieId
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class BlindPickTest {

    @Test
    fun `an empty list is said as it is`() {
        assertThat(pick(list = emptyList())).isEqualTo(BlindPick.EmptyList)
    }

    @Test
    fun `without answers and filters every movie can win`() {
        assertThat(pick()).isEqualTo(BlindPick.Ready(listOf(SHORT, LONG, UNKNOWN), unknownLength = 0))
    }

    @Test
    fun `yes and no take a movie out of the pick`() {
        val pick = pick(answers = listOf(SHORT.answered(Answer.YES), LONG.answered(Answer.NO)))

        assertThat(pick).isEqualTo(BlindPick.Ready(listOf(UNKNOWN), unknownLength = 0))
    }

    @Test
    fun `later comes back on the seventh day and not before`() {
        val later = listOf(SHORT.answered(Answer.LATER), LONG.answered(Answer.NO), UNKNOWN.answered(Answer.NO))

        assertThat(pick(answers = later, today = TODAY.plusDays(6))).isEqualTo(BlindPick.AllLater(TODAY.plusDays(7)))
        assertThat(pick(answers = later, today = TODAY.plusDays(7)))
            .isEqualTo(BlindPick.Ready(listOf(SHORT), unknownLength = 0))
    }

    @Test
    fun `the first movie to come back is named`() {
        val later = listOf(
            SHORT.answered(Answer.LATER),
            LONG.answered(Answer.LATER, TODAY.minusDays(3)),
            UNKNOWN.answered(Answer.LATER, TODAY.minusDays(1)),
        )

        assertThat(pick(answers = later)).isEqualTo(BlindPick.AllLater(TODAY.plusDays(4)))
    }

    @Test
    fun `no to everything is not the same as later`() {
        val no = listOf(SHORT, LONG, UNKNOWN).map { it.answered(Answer.NO) }

        assertThat(pick(answers = no)).isEqualTo(BlindPick.AllAnswered)
    }

    /** The user may have removed the movie from the list after the answer. */
    @Test
    fun `an answer for a movie that is not in the list changes nothing`() {
        val gone = GivenAnswer(MovieId(99), Answer.LATER, TODAY)
        val no = listOf(SHORT, LONG, UNKNOWN).map { it.answered(Answer.NO) }

        assertThat(pick(answers = no + gone)).isEqualTo(BlindPick.AllAnswered)
    }

    @Test
    fun `a movie exactly as long as the limit fits`() {
        assertThat(pick(filter = EveningFilter(maxMinutes = 90)))
            .isEqualTo(BlindPick.Ready(listOf(SHORT), unknownLength = 1))
    }

    @Test
    fun `one of the genres is enough`() {
        assertThat(pick(filter = EveningFilter(genres = setOf(COMEDY, WESTERN))))
            .isEqualTo(BlindPick.Ready(listOf(SHORT), unknownLength = 0))
    }

    /** Else the app would say "1 without a length", but that one is no comedy. */
    @Test
    fun `an unknown length counts only when the genre fits`() {
        assertThat(pick(filter = EveningFilter(maxMinutes = 90, genres = setOf(COMEDY))))
            .isEqualTo(BlindPick.Ready(listOf(SHORT), unknownLength = 0))
    }

    @Test
    fun `a filter that leaves nothing says so`() {
        assertThat(pick(filter = EveningFilter(maxMinutes = 60))).isEqualTo(BlindPick.NothingFits(unknownLength = 1))
        assertThat(pick(filter = EveningFilter(genres = setOf(WESTERN))))
            .isEqualTo(BlindPick.NothingFits(unknownLength = 0))
    }

    private fun pick(
        list: List<Movie> = listOf(SHORT, LONG, UNKNOWN),
        answers: List<GivenAnswer> = emptyList(),
        filter: EveningFilter = EveningFilter(),
        today: LocalDate = TODAY,
    ) = blindPick(list.map { ListedMovie(it, Instant.EPOCH) }, answers, filter, today)

    private fun Movie.answered(answer: Answer, day: LocalDate = TODAY) = GivenAnswer(id, answer, day)

    private companion object {
        const val COMEDY = 35
        const val DRAMA = 18
        const val WESTERN = 37
        val TODAY: LocalDate = LocalDate.parse("2026-12-31")
        val SHORT = Movie(MovieId(1), "Short", minutes = 90, genres = setOf(COMEDY))
        val LONG = Movie(MovieId(2), "Long", minutes = 180, genres = setOf(DRAMA))
        val UNKNOWN = Movie(MovieId(3), "Unknown", minutes = null, genres = setOf(DRAMA))
    }
}
