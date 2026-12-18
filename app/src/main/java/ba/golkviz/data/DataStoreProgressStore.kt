package ba.golkviz.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ba.golkviz.game.Progress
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
        }
    }
}
