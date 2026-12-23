package ba.golkviz.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ba.golkviz.game.Progress
import ba.golkviz.game.Repetition
import ba.golkviz.game.music.NoteNaming
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "napredak")

/** Spremanje na telefonu (Jetpack DataStore). Fajl je u privatnom folderu aplikacije. */
class DataStoreProgressStore(private val context: Context) : ProgressStore {

    private object Keys {
        val LEVEL = intPreferencesKey("level")
        val RECENT = stringPreferencesKey("recent_accuracies")
        val DAY = stringPreferencesKey("day")
        val GOALS_TODAY = intPreferencesKey("goals_today")
        val SOUND_ON = booleanPreferencesKey("sound_on")
        val STATS = stringPreferencesKey("fact_stats")
        val REWARD_MINUTES = intPreferencesKey("reward_minutes")
        val REPETITION = stringPreferencesKey("repetition")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val REWARD_TEXT = stringPreferencesKey("reward_text")
        val PLAYER = stringPreferencesKey("player")
        val NOTE_NAMING = stringPreferencesKey("note_naming")
        val CHILD_FIRST = stringPreferencesKey("child_first_name")
        val CHILD_LAST = stringPreferencesKey("child_last_name")
    }

    override suspend fun load(): SavedData {
        val prefs = context.dataStore.data
            .catch { emit(emptyPreferences()) } // oštećen fajl → počni ispočetka umjesto pada
            .first()

        val level = (prefs[Keys.LEVEL] ?: 0).coerceIn(Progress.TABLE_GROUPS.indices)
        return SavedData(
            progress = Progress(level, SaveCodec.decodeAccuracies(prefs[Keys.RECENT].orEmpty())),
            day = prefs[Keys.DAY]?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            goalsToday = prefs[Keys.GOALS_TODAY] ?: 0,
            soundOn = prefs[Keys.SOUND_ON] ?: true,
            stats = SaveCodec.decodeStats(prefs[Keys.STATS].orEmpty()),
            settings = ParentSettings(
                rewardMinutes = prefs[Keys.REWARD_MINUTES] ?: ParentSettings().rewardMinutes,
                repetition = Repetition.entries.firstOrNull { it.name == prefs[Keys.REPETITION] } ?: Repetition.NORMAL,
                pinHash = prefs[Keys.PIN_HASH],
                rewardText = prefs[Keys.REWARD_TEXT] ?: ParentSettings.DEFAULT_REWARD_TEXT,
                player = Player.entries.firstOrNull { it.name == prefs[Keys.PLAYER] },
                noteNaming = NoteNaming.entries.firstOrNull { it.name == prefs[Keys.NOTE_NAMING] } ?: NoteNaming.LETTERS,
                childFirstName = prefs[Keys.CHILD_FIRST].orEmpty(),
                childLastName = prefs[Keys.CHILD_LAST].orEmpty(),
            ),
        )
    }

    override suspend fun save(data: SavedData) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LEVEL] = data.progress.level
            prefs[Keys.RECENT] = SaveCodec.encodeAccuracies(data.progress.recentAccuracies)
            data.day?.let { prefs[Keys.DAY] = it.toString() }
            prefs[Keys.GOALS_TODAY] = data.goalsToday
            prefs[Keys.SOUND_ON] = data.soundOn
            prefs[Keys.STATS] = SaveCodec.encodeStats(data.stats)
            prefs[Keys.REWARD_MINUTES] = data.settings.rewardMinutes
            prefs[Keys.REPETITION] = data.settings.repetition.name
            val pinHash = data.settings.pinHash
            if (pinHash != null) prefs[Keys.PIN_HASH] = pinHash else prefs.remove(Keys.PIN_HASH)
            prefs[Keys.REWARD_TEXT] = data.settings.rewardText
            val player = data.settings.player
            if (player != null) prefs[Keys.PLAYER] = player.name else prefs.remove(Keys.PLAYER)
            prefs[Keys.NOTE_NAMING] = data.settings.noteNaming.name
            prefs[Keys.CHILD_FIRST] = data.settings.childFirstName
            prefs[Keys.CHILD_LAST] = data.settings.childLastName
        }
    }
}
