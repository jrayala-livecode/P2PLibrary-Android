package io.github.jrayala_livecode.p2plibrary.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.jrayala_livecode.p2plibrary.R
import io.github.jrayala_livecode.p2plibrary.api.AlbumItem
import io.github.jrayala_livecode.p2plibrary.api.ArtistItem
import io.github.jrayala_livecode.p2plibrary.api.TrackItem

/** Turns server-relative image URLs into absolute ones. */
val LocalImageUrl = staticCompositionLocalOf<(String?) -> String?> { { it } }

@Composable
fun Cover(url: String?, size: Dp, modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(6.dp)) {
    Box(
        modifier.size(size).clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_music),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AsyncImage(
            model = LocalImageUrl.current(url),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size),
        )
    }
}

@Composable
fun PlaceholderRow() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(12.dp)
            .background(MaterialTheme.colorScheme.surfaceContainer),
    )
}

@Composable
fun MediaRow(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
    leading: @Composable () -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        leading()
        Column(Modifier.weight(1f).alpha(if (dimmed) 0.6f else 1f)) {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotEmpty()) {
                Text(
                    subtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing()
    }
}

fun durationText(sec: Int?): String =
    if (sec == null || sec <= 0) "" else "%d:%02d".format(sec / 60, sec % 60)

fun availabilityText(availability: String): String? = when (availability) {
    "missing" -> "Not in library"
    "queued" -> "Waiting to download"
    "downloading" -> "Downloading"
    "failed" -> "Download failed"
    else -> null
}

fun trackSubtitle(track: TrackItem): String =
    listOfNotNull(track.artistName, availabilityText(track.availability)).joinToString(" · ")

@Composable
fun AlbumRow(album: AlbumItem, onClick: () -> Unit) {
    MediaRow(
        title = album.title,
        subtitle = listOfNotNull(album.artistName, album.year, album.primaryType).joinToString(" · "),
        modifier = Modifier.clickable(onClickLabel = "Open album", onClick = onClick),
        leading = { Cover(album.coverUrl, 48.dp) },
    )
}

@Composable
fun ArtistRow(artist: ArtistItem, onClick: () -> Unit) {
    val count = artist.trackCount?.let { if (it == 1) "1 song" else "$it songs" }
    MediaRow(
        title = artist.name,
        subtitle = listOfNotNull(artist.disambiguation, count).joinToString(" · "),
        modifier = Modifier.clickable(onClickLabel = "Open artist", onClick = onClick),
        leading = { Cover(artist.imageUrl, 48.dp, shape = CircleShape) },
    )
}
