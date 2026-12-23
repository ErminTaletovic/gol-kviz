package ba.golkviz.ui.components

import androidx.compose.ui.text.style.LineBreak
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ba.golkviz.BuildConfig
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Muted

/**
 * Footer početnog ekrana: posveta razredu i autor. Tekst dolazi iz lokalnog `razred.properties`
 * (BuildConfig), pa imena nisu u kodu na GitHubu. Prazno = ništa se ne prikazuje.
 */
@Composable
fun HomeFooter(
    dedication: String = BuildConfig.FOOTER_DEDICATION,
    author: String = BuildConfig.FOOTER_AUTHOR,
    modifier: Modifier = Modifier,
) {
    if (dedication.isBlank() && author.isBlank()) return
    Column(
        modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (dedication.isNotBlank()) {
            Text(
                // zadnja kratka riječ ("Š.") ne ostaje sama u redu
                dedication.replace(Regex(" (\\S{1,3})$"), "\u00A0$1"),
                style = MaterialTheme.typography.bodyMedium.copy(lineBreak = LineBreak.Paragraph), // ravnomjerni redovi
                color = BihYellow,
                textAlign = TextAlign.Center,
            )
        }
        if (author.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Igricu kreirao", style = MaterialTheme.typography.bodyMedium, color = Muted)
                DragonAvatar(24.dp)
                Text(author, style = MaterialTheme.typography.bodyMedium, color = Muted, fontWeight = FontWeight.Bold)
            }
        }
    }
}
