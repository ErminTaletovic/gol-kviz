package ba.golkviz.game.music

/**
 * Znakovi za trajanje: note i pauze. [beats] je trajanje u dobama (četvrtinka = 1).
 * [EIGHTH_PAIR] su dvije osminke spojene gredom (zajedno 1 doba) – tako se pišu u taktu.
 */
enum class RhythmSymbol(val beats: Double, val title: String, val isRest: Boolean = false) {
    WHOLE(4.0, "cijela nota"),
    DOTTED_HALF(3.0, "polovinka s tačkom"),
    HALF(2.0, "polovinka"),
    QUARTER(1.0, "četvrtinka"),
    EIGHTH(0.5, "osminka"),
    EIGHTH_PAIR(1.0, "dvije osminke"),
    WHOLE_REST(4.0, "cijela pauza", isRest = true),
    HALF_REST(2.0, "polovinska pauza", isRest = true),
    QUARTER_REST(1.0, "četvrtinska pauza", isRest = true),
    EIGHTH_REST(0.5, "osminska pauza", isRest = true),
}

/**
 * Ritam za crtanje uz pitanje: jedan znak ili cijeli takt.
 * [beatsPerMeasure] je gornji broj taktne oznake (2, 3 ili 4 → 2/4, 3/4, 4/4);
 * [showTimeSignature] = false kad je pitanje baš "koja je mjera?".
 * [missingIndex] je mjesto koje se crta kao "?".
 */
data class Rhythm(
    val symbols: List<RhythmSymbol>,
    val beatsPerMeasure: Int? = null,
    val showTimeSignature: Boolean = false,
    val missingIndex: Int? = null,
)

object Beats {
    /** 4.0 → "4 dobe", 1.0 → "1 doba", 0.5 → "½ dobe" */
    fun text(beats: Double): String = when (beats) {
        0.5 -> "½ dobe"
        1.0 -> "1 doba"
        else -> "${beats.toInt()} dobe"
    }

    /** 1 + 2 + 1 (za rješenje); pola dobe kao ½. */
    fun sum(symbols: List<RhythmSymbol>): String =
        symbols.joinToString(" + ") { if (it.beats == 0.5) "½" else it.beats.toInt().toString() }
}
