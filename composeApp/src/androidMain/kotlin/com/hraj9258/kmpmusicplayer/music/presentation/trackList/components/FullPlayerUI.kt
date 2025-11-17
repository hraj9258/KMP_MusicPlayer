package com.hraj9258.kmpmusicplayer.music.presentation.trackList.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.hraj9258.kmpmusicplayer.core.ui.theme.KmpMusicPlayerTheme
import com.hraj9258.kmpmusicplayer.music.domain.Track
import com.hraj9258.kmpmusicplayer.music.presentation.trackList.TrackListAction

@Composable
fun FullPlayerUI(
    track: Track,
    isPlaying: Boolean,
    totalDuration: Long,
    progressProvider: () -> Long,
    onIntent: (TrackListAction) -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var sliderPosition by remember { mutableStateOf<Float?>(null) }
    val currentProgress = progressProvider()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {
            // Album Art
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9F)
                ,
                shape = CircleShape.copy(all = CornerSize(20.dp))
            ) {
                AsyncImage(
                    model = track.thumbnailUrl,
                    contentDescription = "Album art for ${track.title}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                )
            }


            // Track Info
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = track.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = track.artist,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Seek Bar and Timestamps
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = sliderPosition ?: currentProgress.toFloat(),
                    onValueChange = { sliderPosition = it },
                    onValueChangeFinished = {
                        sliderPosition?.let { onSeek(it.toLong()) }
                        sliderPosition = null
                    },
                    valueRange = 0f..(totalDuration.takeIf { it > 0 }?.toFloat() ?: 1f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        formatDuration(sliderPosition?.toLong() ?: currentProgress),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        formatDuration(totalDuration),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { onIntent(TrackListAction.PreviousTrack) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        modifier = Modifier.size(36.dp)
                    )
                }
                Button(
                    onClick = { onIntent(TrackListAction.TogglePlayback) },
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        modifier = Modifier.size(36.dp)
                    )
                }
                FilledTonalIconButton(
                    onClick = { onIntent(TrackListAction.NextTrack) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.SkipNext,
                        contentDescription = "Next",
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Preview
@Composable
private fun FullPlayerUiPreview() {
    KmpMusicPlayerTheme {
        FullPlayerUI(
            track = PREVIEW_TRACK,
            isPlaying = true,
            totalDuration = 10000L,
            progressProvider = { 5000L },
            onIntent = {},
            onSeek = {},
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
    }

}