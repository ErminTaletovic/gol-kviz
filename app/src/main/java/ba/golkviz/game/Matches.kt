package ba.golkviz.game

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Utakmice reprezentacije za kartice na početnom ekranu. Aplikacija nema internet,
 * pa se podaci mijenjaju ručno ovdje (i izdaje nova verzija).
 */
data class Match(
    val competition: String,
    val title: String,
    val date: LocalDate,
    val time: String = "",
    val place: String = "",
    val note: String = "",
) {
    /** Kartica "Next" se prikazuje do dana utakmice (uključivo), poslije sama nestane. */
    fun isUpcoming(today: LocalDate): Boolean = !today.isAfter(date)

    fun daysUntil(today: LocalDate): Long = ChronoUnit.DAYS.between(today, date)
}

object Matches {
    /** "Best of BiH": utakmica kojom je BiH izborila SP 2026. */
    val BEST = Match(
        competition = "Finale baraža za SP",
        title = "BiH 1:1 Italija · penali 4:1",
        date = LocalDate.of(2026, 3, 31),
        place = "Zenica",
        note = "Donnarummi zabili sva 4 penala – idemo na SP! 🇧🇦",
    )

    /** Sljedeća utakmica (izvor: UEFA, NFSBiH). */
    val NEXT = Match(
        competition = "UEFA Liga nacija · baraž, 1. meč",
        title = "BiH – Danska",
        date = LocalDate.of(2027, 3, 25),
        time = "20:45",
        place = "Zenica · Bilino Polje",
    )

    /** "Još 92 dana", "Sutra!", "Danas!". */
    fun countdown(match: Match, today: LocalDate): String = when (val d = match.daysUntil(today)) {
        0L -> "Danas! ⚽"
        1L -> "Sutra! ⚽"
        else -> "Još $d ${daysWord(d)}"
    }

    /** 1 dan, 2–4 dana, 5+ dana (21 dan, 22 dana, 11–14 dana). */
    internal fun daysWord(n: Long): String = if (n % 10 == 1L && n % 100 != 11L) "dan" else "dana"
}
