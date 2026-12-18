package ba.golkviz.data

import ba.golkviz.game.FactStats
import ba.golkviz.game.Progress
import ba.golkviz.game.Repetition
import java.time.LocalDate

/** Postavke koje mijenja samo roditelj (iza PIN-a). */
data class ParentSettings(
    val rewardMinutes: Int = 15,
    val repetition: Repetition = Repetition.NORMAL,
    val pinHash: String? = null, // null = PIN još nije postavljen
)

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
