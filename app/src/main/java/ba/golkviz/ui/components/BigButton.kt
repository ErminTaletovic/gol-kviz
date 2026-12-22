package ba.golkviz.ui.components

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
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow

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
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(20.dp),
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
