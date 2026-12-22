package ba.golkviz.game

import ba.golkviz.game.music.Melodies
import ba.golkviz.game.music.MusicSign
import ba.golkviz.game.music.RhythmSymbol
import ba.golkviz.game.zmajevi.ZmajeviBank
import ba.golkviz.game.zmajevi.ZmajeviGenerator

/** Jedan red u listi najtežih računa. */
data class HardFact(val label: String, val attempts: Int, val misses: Int)

/** Brojke za roditeljski ekran, izračunate iz statistike po računu. */
object ParentReport {

    private val MULTIPLICATION_KEY = Regex("""\d+x\d+""")
    private val DIVISION_KEY = Regex("""\d+:\d+""")

    /** "7x8" → "7 × 8", "56:8" → "56 : 8", "be:she" → "to be: she", "pl:box" → "množina: box" */
    fun label(key: String): String = when {
        MULTIPLICATION_KEY.matches(key) -> key.replace("x", " × ")
        DIVISION_KEY.matches(key) -> key.replace(":", " : ")
        key.startsWith("be:") -> "to be: " + key.removePrefix("be:")
        key.startsWith("pl:") -> "množina: " + key.removePrefix("pl:")
        key.startsWith("note:") -> "nota: " + key.removePrefix("note:")
        key.startsWith("key:") -> "tipka: " + key.removePrefix("key:")
        key.startsWith("dur:") -> "trajanje: " +
            (RhythmSymbol.entries.firstOrNull { it.name == key.removePrefix("dur:") }?.title ?: key.removePrefix("dur:"))
        key.startsWith("sign:") -> "znak: " +
            (MusicSign.entries.firstOrNull { it.name == key.removePrefix("sign:") }?.title ?: key.removePrefix("sign:"))
        key.startsWith("play:") -> "sviranje: " +
            (Melodies.ALL.firstOrNull { it.id == key.removePrefix("play:") }?.title ?: key.removePrefix("play:"))
        key.startsWith("ear:") -> "sluh: " + EAR_LABELS.getOrDefault(key, key.removePrefix("ear:"))
        key == "takt:fill" -> "takt: dopuni notu"
        key.startsWith("takt:") -> "takt: mjera " + key.removePrefix("takt:")
        key.startsWith("sent:") -> "rečenica: " + key.removePrefix("sent:")
        key.startsWith("time:") -> "sat: " + TIME_LABELS.getOrDefault(key.removePrefix("time:"), key.removePrefix("time:"))
        key.startsWith(ZmajeviGenerator.PREFIX) -> "Zmajevi: " +
            (ZmajeviBank.ALL.firstOrNull { ZmajeviGenerator.key(it) == key }?.question ?: key.removePrefix(ZmajeviGenerator.PREFIX))
        else -> key
    }

    /** Računi s najviše problema (po težini ponavljanja), samo oni s bar jednim promašajem. */
    fun hardestFacts(stats: Map<String, FactStats>, limit: Int = 8): List<HardFact> =
        stats.entries
            .filter { it.value.misses > 0 }
            .sortedWith(compareByDescending<Map.Entry<String, FactStats>> { it.value.weight() }.thenByDescending { it.value.misses })
            .take(limit)
            .map { (key, s) -> HardFact(label(key), s.attempts, s.misses) }

    /**
     * Tačnost (0.0–1.0) po tablici množenja 1–10; null ako tablica još nije vježbana.
     * Račun 7x8 se broji i u tablicu 7 i u tablicu 8.
     */
    fun tableAccuracy(stats: Map<String, FactStats>): Map<Int, Double?> =
        (1..10).associateWith { table ->
            val relevant = multiplication(stats).filterKeys { key ->
                key.split("x").map { it.toInt() }.contains(table)
            }.values
            val attempts = relevant.sumOf { it.attempts }
            if (attempts == 0) null else 1.0 - relevant.sumOf { it.misses }.toDouble() / attempts
        }

    /** Statistika samo za jedan predmet: množenje ("7x8"), dijeljenje ("56:8"), engleski ("be:…", "pl:…"). */
    fun division(stats: Map<String, FactStats>) = stats.filterKeys { DIVISION_KEY.matches(it) }
    fun multiplication(stats: Map<String, FactStats>) = stats.filterKeys { MULTIPLICATION_KEY.matches(it) }
    fun music(stats: Map<String, FactStats>) =
        stats.filterKeys { key -> listOf("note:", "key:", "dur:", "takt:", "sign:", "ear:", "play:").any { key.startsWith(it) } }

    private val EAR_LABELS = mapOf(
        "ear:step" to "susjedni tonovi", "ear:leap" to "veći skok", "ear:same" to "isti ton", "ear:melody" to "smjer melodije",
    )
    fun zmajevi(stats: Map<String, FactStats>) = stats.filterKeys { it.startsWith(ZmajeviGenerator.PREFIX) }
    fun english(stats: Map<String, FactStats>) = stats.filterKeys { key -> ENGLISH_PREFIXES.any { key.startsWith(it) } }

    private val ENGLISH_PREFIXES = listOf("be:", "pl:", "time:", "sent:")
    private val TIME_LABELS = mapOf(
        "oclock" to "o'clock", "quarterpast" to "quarter past", "half" to "half past", "quarterto" to "quarter to",
        "past" to "… past (5 min)", "to" to "… to (5 min)",
    )

    /** Ukupno odgovora i udio tačnih (null ako još nema odgovora). */
    fun overall(stats: Map<String, FactStats>): Pair<Int, Double?> {
        val attempts = stats.values.sumOf { it.attempts }
        val misses = stats.values.sumOf { it.misses }
        return attempts to (if (attempts == 0) null else 1.0 - misses.toDouble() / attempts)
    }
}
