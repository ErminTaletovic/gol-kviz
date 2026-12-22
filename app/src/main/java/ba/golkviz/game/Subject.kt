package ba.golkviz.game

import ba.golkviz.game.english.PluralGenerator
import ba.golkviz.game.english.SentenceGenerator
import ba.golkviz.game.english.TimeGenerator
import ba.golkviz.game.english.ToBeGenerator
import ba.golkviz.game.music.DurationGenerator
import ba.golkviz.game.music.EarGenerator
import ba.golkviz.game.music.KeyboardGenerator
import ba.golkviz.game.music.MeasureGenerator
import ba.golkviz.game.music.NoteNaming
import ba.golkviz.game.music.SignGenerator
import ba.golkviz.game.music.StaffGenerator
import ba.golkviz.game.zmajevi.ZmajeviGenerator
import ba.golkviz.game.zmajevi.ZmajeviTopic
import kotlin.random.Random

/** Šta dijete vježba. Novi predmet = nova vrijednost + svoj QuestionGenerator. */
enum class Subject {
    MULTIPLICATION,
    DIVISION,
    ENGLISH_BE,
    ENGLISH_PLURAL,
    ENGLISH_TIME,
    ENGLISH_SENTENCES,
    MUSIC_STAFF,
    MUSIC_KEYS,
    MUSIC_DURATIONS,
    MUSIC_MEASURES,
    MUSIC_SIGNS,
    MUSIC_EAR,
    ZMAJEVI_PLAYERS,
    ZMAJEVI_STAFF,
    ZMAJEVI_MATCHES,
    ZMAJEVI_HISTORY,
    ZMAJEVI_ALL;

    /** Samo množenje otključava nove tablice. */
    val unlocksTables: Boolean get() = this == MULTIPLICATION

    /** Generator pitanja za ovaj predmet, prilagođen napretku i dosadašnjim greškama. */
    fun generator(
        progress: Progress,
        stats: Map<String, FactStats>,
        repetition: Repetition,
        naming: NoteNaming = NoteNaming.LETTERS,
        random: Random = Random.Default,
    ): QuestionGenerator = when (this) {
        MULTIPLICATION -> MultiplicationGenerator.forProgress(progress, stats, repetition, random)
        DIVISION -> DivisionGenerator.forProgress(progress, stats, repetition, random)
        ENGLISH_BE -> ToBeGenerator(stats, repetition, random)
        ENGLISH_PLURAL -> PluralGenerator(stats, repetition, random)
        ENGLISH_TIME -> TimeGenerator(stats, repetition, random)
        ENGLISH_SENTENCES -> SentenceGenerator(stats, repetition, random)
        MUSIC_STAFF -> StaffGenerator(stats, repetition, naming, random)
        MUSIC_KEYS -> KeyboardGenerator(stats, repetition, naming, random)
        MUSIC_DURATIONS -> DurationGenerator(stats, repetition, random)
        MUSIC_MEASURES -> MeasureGenerator(stats, repetition, random)
        MUSIC_SIGNS -> SignGenerator(stats, repetition, random)
        MUSIC_EAR -> EarGenerator(stats, repetition, random)
        ZMAJEVI_PLAYERS -> ZmajeviGenerator(ZmajeviTopic.PLAYERS, stats, repetition, random)
        ZMAJEVI_STAFF -> ZmajeviGenerator(ZmajeviTopic.STAFF, stats, repetition, random)
        ZMAJEVI_MATCHES -> ZmajeviGenerator(ZmajeviTopic.MATCHES, stats, repetition, random)
        ZMAJEVI_HISTORY -> ZmajeviGenerator(ZmajeviTopic.HISTORY, stats, repetition, random)
        ZMAJEVI_ALL -> ZmajeviGenerator(null, stats, repetition, random)
    }

    companion object {
        /** Tema kviza o reprezentaciji → predmet. */
        fun zmajevi(topic: ZmajeviTopic): Subject = when (topic) {
            ZmajeviTopic.PLAYERS -> ZMAJEVI_PLAYERS
            ZmajeviTopic.STAFF -> ZMAJEVI_STAFF
            ZmajeviTopic.MATCHES -> ZMAJEVI_MATCHES
            ZmajeviTopic.HISTORY -> ZMAJEVI_HISTORY
        }
    }
}
