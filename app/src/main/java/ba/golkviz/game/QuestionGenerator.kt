package ba.golkviz.game

/** Izvor pitanja. Svaki predmet (množenje, dijeljenje, engleski) ima svoju implementaciju. */
interface QuestionGenerator {
    /** Vraća novo pitanje; izbjegava činjenice iz [avoid] kad god je to moguće. */
    fun next(avoid: Set<String> = emptySet()): Question
}
