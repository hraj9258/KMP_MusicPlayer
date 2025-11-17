package com.hraj9258.kmpmusicplayer.music.presentation.trackList.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewDynamicColors
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hraj9258.kmpmusicplayer.core.ui.theme.KmpMusicPlayerTheme
import com.hraj9258.kmpmusicplayer.music.domain.Track
import java.util.concurrent.TimeUnit

@Composable
fun TrackListItem(
    track: Track,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        colors = ListItemDefaults.colors(
            containerColor = if (isPlaying) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
        ),
        leadingContent = {
            AsyncImage(
                model = track.thumbnailUrl,
                contentDescription = "Album art for ${track.title}",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .height(44.dp)
                    .width(56.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        },
        headlineContent = {
            Text(
                text = track.title,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                modifier = Modifier
            )
        },
        supportingContent = {
            Text(
                text = track.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        trailingContent = {
            Text(
                text = track.durationInSeconds.toFormattedDuration(),
                style = MaterialTheme.typography.bodySmall
            )
        }
    )
}

private fun Int.toFormattedDuration(): String {
    val minutes = TimeUnit.SECONDS.toMinutes(this.toLong())
    val seconds = this - TimeUnit.MINUTES.toSeconds(minutes)
    return String.format("%02d:%02d", minutes, seconds)
}

@PreviewFontScale
@PreviewDynamicColors
@PreviewLightDark
@Composable
private fun SongListItemPreview() {
    KmpMusicPlayerTheme {
        TrackListItem(
            track = PREVIEW_TRACK,
            isPlaying = false,
            onClick = { },
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.background
                )
        )
    }
}

val PREVIEW_TRACK = Track(
    id = "id",
    title = " Music Title",
    artist = "Artist Name",
    durationInSeconds = 340,
    thumbnailUrl = "thumbnail URL",
    audioUrl = "audio URL"
)