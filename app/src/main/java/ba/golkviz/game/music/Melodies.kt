package ba.golkviz.game.music

/** Jedna nota melodije: MIDI visina (c1 = 60) i trajanje u dobama (četvrtinka = 1). */
data class MelodyNote(val midi: Int, val beats: Double = 1.0)

/** Melodija za vježbu sviranja. [id] je za statistiku ("play:oda"). */
data class Melody(val id: String, val title: String, val notes: List<MelodyNote>)

/**
 * Poznate melodije bez autorskih prava (narodne ili stare stotinama godina),
 * prilagođene za c1–c2 i bijele tipke – baš onaj raspon koji se uči u 1. razredu.
 */
object Melodies {
    private const val C = 60
    private const val D = 62
    private const val E = 64
    private const val F = 65
    private const val G = 67
    private const val A = 69

    private fun n(midi: Int, beats: Double = 1.0) = MelodyNote(midi, beats)

    val ALL = listOf(
        Melody(
            "zvijezda", "Blistaj, blistaj, zvijezdo mala",
            listOf(n(C), n(C), n(G), n(G), n(A), n(A), n(G, 2.0), n(F), n(F), n(E), n(E), n(D), n(D), n(C, 2.0)),
        ),
        Melody(
            "martin", "Bratec Martin",
            listOf(n(C), n(D), n(E), n(C), n(C), n(D), n(E), n(C), n(E), n(F), n(G, 2.0), n(E), n(F), n(G, 2.0)),
        ),
        Melody(
            "janje", "Marija i janje",
            listOf(n(E), n(D), n(C), n(D), n(E), n(E), n(E, 2.0), n(D), n(D), n(D, 2.0), n(E), n(G), n(G, 2.0)),
        ),
        Melody(
            "oda", "Oda radosti (Beethoven)",
            listOf(
                n(E), n(E), n(F), n(G), n(G), n(F), n(E), n(D),
                n(C), n(C), n(D), n(E), n(E, 1.5), n(D, 0.5), n(D, 2.0),
            ),
        ),
        Melody(
            "zvoncici", "Zvončići (refren)",
            listOf(n(E), n(E), n(E, 2.0), n(E), n(E), n(E, 2.0), n(E), n(G), n(C), n(D), n(E, 4.0)),
        ),
    )

    private val WHITE_STEPS = mapOf(0 to 0, 2 to 1, 4 to 2, 5 to 3, 7 to 4, 9 to 5, 11 to 6)

    /** Bijela tipka (MIDI) → korak na linijskom sistemu (c1 = 0, c2 = 7). */
    fun stepOf(midi: Int): Int = WHITE_STEPS.getValue(Math.floorMod(midi - Notes.C1_MIDI, 12)) + 7 * Math.floorDiv(midi - Notes.C1_MIDI, 12)
}
