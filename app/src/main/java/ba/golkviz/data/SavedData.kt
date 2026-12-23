package ba.golkviz.data

import ba.golkviz.game.FactStats
import ba.golkviz.game.Progress
import ba.golkviz.game.Repetition
import ba.golkviz.game.music.NoteNaming
import java.time.LocalDate

/** Ko igra: za tekstove u muškom ili ženskom rodu ("Pobijedio/Pobijedila si!"). */
enum class Player {
    GIRL,
    BOY;

    /** Bira riječ prema rodu: player.say("Pobijedila", "Pobijedio"). */
    fun say(girl: String, boy: String) = if (this == GIRL) girl else boy
}

/** Postavke koje mijenja samo roditelj (iza PIN-a), osim [player] koji se bira i pri prvom pokretanju. */
data class ParentSettings(
    val rewardMinutes: Int = 15,
    val rewardText: String = DEFAULT_REWARD_TEXT,
    val repetition: Repetition = Repetition.NORMAL,
    val pinHash: String? = null, // null = PIN još nije postavljen
    val player: Player? = null,  // null = još nije izabrano (prikazuje se ekran dobrodošlice)
    val noteNaming: NoteNaming = NoteNaming.LETTERS,
    val childFirstName: String = "", // ime i prezime djeteta: samo na telefonu, nigdje se ne šalje
    val childLastName: String = "",
) {
    /** Ime za pozdrav ("Zdravo, Ana!"); null ako nije upisano. */
    val greetingName: String? get() = childFirstName.trim().takeIf { it.isNotEmpty() }

    /** "Ana Anić" (ili samo ime); null ako ništa nije upisano. */
    val fullName: String? get() = listOf(childFirstName, childLastName).map { it.trim() }
        .filter { it.isNotEmpty() }.joinToString(" ").takeIf { it.isNotEmpty() }

    companion object {
        const val NAME_MAX = 30
        const val DEFAULT_REWARD_TEXT = "po dogovoru s roditeljima"
        const val REWARD_TEXT_MAX = 40
    }
}

/** Sve što aplikacija pamti između pokretanja. Sve ostaje samo na telefonu. */
data class SavedData(
    val progress: Progress = Progress(),
    val day: LocalDate? = null,      // dan na koji se odnosi goalsToday
    val goalsToday: Int = 0,
    val soundOn: Boolean = true,
    val stats: Map<String, FactStats> = emptyMap(),
    val settings: ParentSettings = ParentSettings(),
)

/** Gdje se SavedData čuva. Pravo spremanje je DataStoreProgressStore; za testove InMemoryProgressStore. */
interface ProgressStore {
    suspend fun load(): SavedData
    suspend fun save(data: SavedData)
}

class InMemoryProgressStore(var data: SavedData = SavedData()) : ProgressStore {
    override suspend fun load() = data
    override suspend fun save(data: SavedData) {
        this.data = data
    }
}
