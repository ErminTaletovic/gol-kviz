package ba.golkviz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.CardBorder
import ba.golkviz.ui.theme.HintText
import ba.golkviz.ui.theme.PitchDark

/** Kartica modernog stila: tamna podloga, zaobljeni uglovi, tanki svijetli rub. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    color: Color = PitchDark,
    border: Color = CardBorder,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .fillMaxWidth()
            .background(color, shape)
            .border(1.dp, border, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = horizontalAlignment,
        content = content,
    )
}

/** Pomoć u žutom okviru (💡 + tekst). */
@Composable
fun HintBox(text: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .fillMaxWidth()
            .background(BihYellow.copy(alpha = 0.10f), shape)
            .border(1.dp, BihYellow.copy(alpha = 0.25f), shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("💡", style = MaterialTheme.typography.bodyLarge)
        Text(text, style = MaterialTheme.typography.bodyLarge, color = HintText)
    }
}
