package ba.golkviz.data

import ba.golkviz.game.FactStats

/**
 * Pretvara liste i statistiku u kratak, čitljiv tekst i nazad.
 * Primjer statistike: "7x8:5:2;6x9:3:1" (račun:pokušaji:promašaji).
 * Oštećeni dijelovi se preskaču, da aplikacija nikad ne padne zbog spremljenog zapisa.
 */
object SaveCodec {

    fun encodeStats(stats: Map<String, FactStats>): String =
        stats.entries.joinToString(";") { (key, s) -> "$key:${s.attempts}:${s.misses}" }

    fun decodeStats(text: String): Map<String, FactStats> =
        text.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            val attempts = parts.getOrNull(1)?.toIntOrNull()
            val misses = parts.getOrNull(2)?.toIntOrNull()
            if (parts.size == 3 && parts[0].isNotBlank() && attempts != null && misses != null) {
                parts[0] to FactStats(attempts, misses)
            } else {
                null
            }
        }.toMap()

    fun encodeAccuracies(values: List<Double>): String = values.joinToString(",")

    fun decodeAccuracies(text: String): List<Double> =
        text.split(",").mapNotNull { it.toDoubleOrNull() }
}
