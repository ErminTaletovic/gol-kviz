package ba.golkviz.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.CardBorder
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.Glass

/** Veliko žuto dugme preko cijele širine (IGRAJ, DALJE...). */
@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = BihYellow,
    textColor: Color = BihBlue,
    enabled: Boolean = true,
    textStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    height: Dp = 72.dp,
    border: BorderStroke? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(20.dp),
        border = border,
        contentPadding = PaddingValues(horizontal = 10.dp), // više mjesta za tekst u uskim dugmadima
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = textColor,
            disabledContainerColor = color.copy(alpha = 0.4f),
            disabledContentColor = textColor.copy(alpha = 0.5f),
        ),
    ) {
        Text(text, style = textStyle, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
    }
}

/** "Stakleno" dugme iz modernog stila: providna podloga, tanki rub, bijela slova (ponuđeni odgovori, tipke). */
@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    height: Dp = 72.dp,
    textColor: Color = Chalk,
) = BigButton(
    text, onClick, modifier,
    color = Glass, textColor = textColor, textStyle = textStyle, height = height,
    border = BorderStroke(1.dp, CardBorder),
)

/** Pločica predmeta na početnom ekranu: velika ikonica iznad natpisa. */
@Composable
fun SubjectTile(
    icon: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = BihYellow,
    textColor: Color = BihBlue,
    glass: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(84.dp),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        border = if (glass) BorderStroke(1.dp, CardBorder) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (glass) Glass else color,
            contentColor = if (glass) Chalk else textColor,
        ),
    ) {
        androidx.compose.foundation.layout.Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Text(icon, fontSize = 24.sp, lineHeight = 28.sp)
            Text(label, style = MaterialTheme.typography.titleLarge, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }
    }
}
