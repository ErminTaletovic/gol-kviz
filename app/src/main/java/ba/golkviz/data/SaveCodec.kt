package ba.golkviz.data

import ba.golkviz.game.FactStats

/**
 * Pretvara liste i statistiku u kratak, čitljiv tekst i nazad.
 * Primjer statistike: "7x8:5:2;56:8:3:1;be:she:4:0" (račun:pokušaji:promašaji).
 * Ključ smije sadržavati ':' (dijeljenje "56:8", engleski "be:she"), pa se brojevi čitaju s kraja.
 * Oštećeni dijelovi se preskaču, da aplikacija nikad ne padne zbog spremljenog zapisa.
 */
object SaveCodec {

    fun encodeStats(stats: Map<String, FactStats>): String =
        stats.entries.joinToString(";") { (key, s) -> "$key:${s.attempts}:${s.misses}" }

    fun decodeStats(text: String): Map<String, FactStats> =
        text.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            val key = parts.dropLast(2).joinToString(":")
            val attempts = parts.getOrNull(parts.size - 2)?.toIntOrNull()
            val misses = parts.lastOrNull()?.toIntOrNull()
            if (parts.size >= 3 && key.isNotBlank() && attempts != null && misses != null) {
                key to FactStats(attempts, misses)
            } else {
                null
            }
        }.toMap()

    fun encodeAccuracies(values: List<Double>): String = values.joinToString(",")

    fun decodeAccuracies(text: String): List<Double> =
        text.split(",").mapNotNull { it.toDoubleOrNull() }
}
