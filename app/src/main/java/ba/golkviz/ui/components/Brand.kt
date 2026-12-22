package ba.golkviz.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ba.golkviz.R
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.CardBorder
import ba.golkviz.ui.theme.Muted

/** Ime i moto igre (jedno mjesto za promjenu). */
object Brand {
    const val NAME = "Bosanski Zmaj"
    const val MOTTO = "Učite uz BiH zmajeve"
}

/**
 * Glavna slika zmaja (puna rezolucija, `drawable-nodpi`), obrezana na zadanu visinu.
 * FilterQuality.High: kvalitetno smanjenje i na malom ekranu.
 */
@Composable
fun DragonBanner(modifier: Modifier = Modifier, height: Dp = 150.dp) {
    val shape = RoundedCornerShape(22.dp)
    Image(
        bitmap = ImageBitmap.imageResource(R.drawable.zmaj_banner),
        contentDescription = "Plavo-žuti zmaj s ljiljanima leti iznad planina",
        contentScale = ContentScale.Crop,
        filterQuality = FilterQuality.High,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .border(1.dp, CardBorder, shape),
    )
}

/** Okrugla glava zmaja sa žutim rubom (avatar/logo). */
@Composable
fun DragonAvatar(size: Dp = 56.dp, modifier: Modifier = Modifier) {
    Image(
        bitmap = ImageBitmap.imageResource(R.drawable.zmaj_icon),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        filterQuality = FilterQuality.High,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(if (size >= 40.dp) 2.dp else 1.dp, BihYellow, CircleShape),
    )
}

/** Logo + ime + moto u jednom redu (početni ekran). */
@Composable
fun BrandTitle(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DragonAvatar(56.dp)
        Column {
            Text(Brand.NAME, style = MaterialTheme.typography.headlineMedium, color = BihYellow)
            Text(Brand.MOTTO, style = MaterialTheme.typography.bodyMedium, color = Muted)
        }
    }
}
