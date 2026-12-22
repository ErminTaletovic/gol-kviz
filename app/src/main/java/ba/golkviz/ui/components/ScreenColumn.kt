package ba.golkviz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.ScreenBrush

/**
 * Zajednička podloga svih ekrana: tamnozeleni prelaz, bijeli tekst, centriran sadržaj.
 * [scrollable] za ekrane s više sadržaja (npr. lekcije): tada se sadržaj može pomjerati.
 */
@Composable
fun ScreenColumn(scrollable: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    CompositionLocalProvider(LocalContentColor provides Chalk) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBrush)
                .systemBarsPadding()
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            content = content,
        )
    }
}
