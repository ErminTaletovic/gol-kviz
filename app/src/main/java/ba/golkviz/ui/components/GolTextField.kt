package ba.golkviz.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.Muted

/** Polje za tekst u stilu igre (bijela slova, žuti rub kad je aktivno). */
@Composable
fun GolTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    words: Boolean = false, // velika početna slova (imena)
    imeAction: ImeAction = ImeAction.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = true,
        modifier = modifier,
        keyboardOptions = KeyboardOptions(
            capitalization = if (words) KeyboardCapitalization.Words else KeyboardCapitalization.Sentences,
            imeAction = imeAction,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Chalk, unfocusedTextColor = Chalk,
            focusedBorderColor = BihYellow, unfocusedBorderColor = Muted,
            focusedLabelColor = BihYellow, unfocusedLabelColor = Muted, cursorColor = BihYellow,
            focusedPlaceholderColor = Muted, unfocusedPlaceholderColor = Muted,
        ),
    )
}
