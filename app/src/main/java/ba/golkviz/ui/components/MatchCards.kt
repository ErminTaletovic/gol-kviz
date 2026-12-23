package ba.golkviz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ba.golkviz.game.Match
import ba.golkviz.game.Matches
import ba.golkviz.ui.theme.Baloo
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.CardBorder
import ba.golkviz.ui.theme.Chalk
import java.time.LocalDate

private val DenmarkRed = Color(0xFFC8102E)

/** Mala oznaka u uglu kartice ("BEST OF BiH", "NEXT"). */
@Composable
private fun Badge(text: String, background: Color, color: Color) {
    Text(
        text,
        fontFamily = Baloo,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 13.sp,
        color = color,
        modifier = Modifier
            .background(background, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 2.dp),
    )
}

@Composable
private fun MatchCardFrame(brush: Brush, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .background(brush, shape)
            .border(1.dp, CardBorder, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) { content() }
}

/** Plavo-žuta kartica s najdražom utakmicom (BiH – Italija), na vrhu početnog ekrana. */
@Composable
fun BestOfBihCard(match: Match = Matches.BEST) {
    MatchCardFrame(Brush.linearGradient(listOf(BihBlue, Color(0xFF0B3BC4)))) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Badge("⭐ BEST OF BiH", BihYellow, BihBlue)
            Spacer(Modifier.weight(1f))
            Text("31. 3. 2026.", fontSize = 14.sp, color = Chalk.copy(alpha = 0.85f))
        }
        Text(match.competition + " · " + match.place, fontSize = 14.sp, color = Chalk.copy(alpha = 0.85f))
        Text(match.title, fontFamily = Baloo, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp, color = BihYellow)
        Text(match.note, style = MaterialTheme.typography.bodyMedium, color = Chalk)
    }
}

/** Kartica sa sljedećom utakmicom (crveno-bijela za protivnika, plavi akcenat), s odbrojavanjem. */
@Composable
fun NextMatchCard(today: LocalDate, match: Match = Matches.NEXT) {
    MatchCardFrame(Brush.linearGradient(listOf(Color(0xFF8E0B21), DenmarkRed))) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Badge("NEXT ▶", Chalk, DenmarkRed)
            Spacer(Modifier.weight(1f))
            Badge(Matches.countdown(match, today), BihBlue, BihYellow)
        }
        Text(match.competition, fontSize = 14.sp, color = Chalk.copy(alpha = 0.9f))
        Text(match.title, fontFamily = Baloo, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp, color = Chalk)
        Text(
            "📅 ${match.date.dayOfMonth}. ${match.date.monthValue}. ${match.date.year}. · ${match.time}",
            style = MaterialTheme.typography.bodyMedium,
            color = Chalk,
        )
        Text("📍 ${match.place}", style = MaterialTheme.typography.bodyMedium, color = Chalk)
    }
}
