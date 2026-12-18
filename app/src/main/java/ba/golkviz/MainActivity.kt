package ba.golkviz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.golkviz.data.DataStoreProgressStore
import ba.golkviz.ui.GameViewModel
import ba.golkviz.ui.GolKvizApp
import ba.golkviz.ui.theme.GolKvizTheme

/** Ulazna tačka aplikacije. Sve ostalo je u Compose-u (ui/). */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // ViewModel preživi rotaciju i sl.; napredak se sprema na telefon (DataStore).
            val vm: GameViewModel = viewModel { GameViewModel(DataStoreProgressStore(applicationContext)) }
            GolKvizTheme {
                GolKvizApp(vm)
            }
        }
    }
}
