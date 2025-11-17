package com.hraj9258.kmpmusicplayer.music.presentation.trackList

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Companion.Down
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Companion.Up
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hraj9258.kmpmusicplayer.audio.MusicService
import com.hraj9258.kmpmusicplayer.core.ui.theme.KmpMusicPlayerTheme
import com.hraj9258.kmpmusicplayer.music.domain.Track
import com.hraj9258.kmpmusicplayer.music.presentation.trackList.components.FullPlayerUI
import com.hraj9258.kmpmusicplayer.music.presentation.trackList.components.PREVIEW_TRACK
import com.hraj9258.kmpmusicplayer.music.presentation.trackList.components.PlayerBar
import com.hraj9258.kmpmusicplayer.music.presentation.trackList.components.TrackListItem
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TrackListScreenRoot(
    modifier: Modifier = Modifier,
    viewModel: TrackListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackListScreen(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun TrackListScreen(
    state: TrackListState,
    onIntent: (TrackListAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var musicService by remember { mutableStateOf<MusicService?>(null) }

    val serviceConnection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val binder = service as MusicService.MusicServiceBinder
                musicService = binder.getService()
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                musicService = null
            }
        }
    }

    DisposableEffect(context) {
        val intent = Intent(context, MusicService::class.java)
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        onDispose {
            context.unbindService(serviceConnection)
        }
    }

    val isPlaying by musicService?.isPlaying?.collectAsState() ?: remember { mutableStateOf(false) }
    val progress by musicService?.progress?.collectAsState() ?: remember { mutableStateOf(0L) }


    LaunchedEffect(state.nowPlayingTrack) {
        val track = state.nowPlayingTrack
        if (track != null) {
            val intent = Intent(context, MusicService::class.java).apply {
                action = MusicService.ACTION_PLAY
                putExtra(MusicService.EXTRA_URL, track.audioUrl)
            }
            context.startService(intent)
        }
    }

    LaunchedEffect(state.isPlaying, musicService) {
        if (musicService == null || state.nowPlayingTrack == null) return@LaunchedEffect

        if (state.isPlaying) {
            musicService?.resume()
        } else {
            musicService?.pause()
        }
    }

    val isComplete by musicService?.isComplete?.collectAsState() ?: remember { mutableStateOf(false) }

    LaunchedEffect(isComplete) {
        if (isComplete) {
            onIntent(TrackListAction.PlaybackCompleted)
        }
    }


    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.Hidden,
        skipHiddenState = false
    )

    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)
    val peekHeight = 80.dp

    LaunchedEffect(state.nowPlayingTrack, sheetState) {
        if (state.nowPlayingTrack != null) {
            sheetState.partialExpand()
        } else {
            sheetState.hide()
        }
    }

    val coroutineScope = rememberCoroutineScope()

    BackHandler(sheetState.currentValue == SheetValue.Expanded) {
        coroutineScope.launch {
            sheetState.partialExpand()
        }
    }

    BottomSheetScaffold(
        sheetContent = {
            state.nowPlayingTrack?.let { nowPlaying ->
                val currentValue = sheetState.currentValue

                AnimatedContent(
                    targetState = currentValue,
                    transitionSpec = {
                        slideIntoContainer(
                            animationSpec = tween(100, easing = EaseIn),
                            towards = Up
                        ).togetherWith(
                            slideOutOfContainer(
                                animationSpec = tween(100, easing = EaseOut),
                                towards = Down
                            )
                        )
                    }
                ) { animatedValue ->
                    when (animatedValue) {
                        SheetValue.Expanded -> {
                            FullPlayerUI(
                                modifier = Modifier,
                                track = nowPlaying,
                                isPlaying = state.isPlaying,
                                totalDuration = state.totalDuration,
                                progressProvider = { progress },
                                onIntent = onIntent,
                                onSeek = { position -> musicService?.seekTo(position) }
                            )
                        }

                        SheetValue.PartiallyExpanded -> {
                            PlayerBar(
                                modifier = Modifier
                                    .clickable(onClick = {
                                        coroutineScope.launch {
                                            sheetState.expand()
                                        }
                                    }),
                                state = state,
                                onIntent = onIntent,
                            )
                        }

                        else -> {}
                    }
                }
            }
        },
        modifier = modifier,
        scaffoldState = scaffoldState,
        sheetPeekHeight = if (state.nowPlayingTrack != null) peekHeight else 0.dp,
        sheetSwipeEnabled = false,
        sheetDragHandle = {},
        sheetShape = if (sheetState.currentValue == SheetValue.PartiallyExpanded) {
            RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
        } else BottomSheetDefaults.ExpandedShape,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "KMP Music Player",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                })
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Sorting Controls
            SortControls(
                currentSortMode = state.currentSortMode,
                onSortChanged = { newSortMode ->
                    onIntent(TrackListAction.SortTracks(newSortMode))
                }
            )

            // Content Area
            PullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = {
                    onIntent(TrackListAction.ForceFetchTracks)
                },
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator()
                } else if (state.error != null) {
                    Text(text = state.error, color = MaterialTheme.colorScheme.error)
                } else {
                    TrackList(
                        tracks = state.tracks,
                        nowPlayingId = state.nowPlayingTrack?.id,
                        onTrackClicked = { track -> onIntent(TrackListAction.PlayTrack(track)) }
                    )
                }
            }
        }

    }
}

@Composable
fun SortControls(
    currentSortMode: SortMode,
    onSortChanged: (SortMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = currentSortMode == SortMode.BY_NAME,
            onClick = { onSortChanged(SortMode.BY_NAME) },
            label = { Text("Sort by Name") }
        )
        FilterChip(
            selected = currentSortMode == SortMode.BY_DURATION,
            onClick = { onSortChanged(SortMode.BY_DURATION) },
            label = { Text("Sort by Duration") }
        )
    }
}

@Composable
fun TrackList(
    tracks: List<Track>,
    nowPlayingId: String?,
    onTrackClicked: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 0.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
            val modifier = if (index == 0) {
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            } else {
                Modifier
                    .fillMaxWidth()
            }
            TrackListItem(
                track = track,
                isPlaying = track.id == nowPlayingId,
                onClick = { onTrackClicked(track) },
                modifier = modifier
            )
        }
    }
}

@PreviewLightDark
@Preview
@Composable
private fun TrackListScreenPreview() {
    KmpMusicPlayerTheme {
        TrackListScreen(
            state = TrackListState(
                tracks = (1..100).map {
                    PREVIEW_TRACK.copy(id = it.toString())
                },
                nowPlayingTrack = PREVIEW_TRACK
            ),
            onIntent = {},
        )
    }
}

