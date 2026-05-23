package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.InteractiveWaveform
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.SlateGrey

@Composable
fun NowPlayingScreen(
    viewModel: MusicViewModel,
    modifier: Modifier = Modifier
) {
    val selectedSong by viewModel.selectedSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPositionMs by viewModel.currentPlaybackPositionMs.collectAsState()
    val isShuffleEnabled by viewModel.isShuffleEnabled.collectAsState()
    val repeatMode by viewModel.repeatMode.collectAsState()

    val song = selectedSong ?: return

    val context = LocalContext.current
    val imageResId = remember(song.coverResName) {
        val resId = context.resources.getIdentifier(song.coverResName, "drawable", context.packageName)
        if (resId != 0) resId else R.drawable.img_cover_ekon_1779571199004
    }

    // Helper functions for formatting time e.g., 01:32
    fun formatTime(ms: Int): String {
        val totalSecs = ms / 1000
        val mins = totalSecs / 60
        val secs = totalSecs % 60
        return String.format("%02d:%02d", mins, secs)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp)
            .padding(top = 16.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Navigation Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.setScreen("Discover") },
                modifier = Modifier
                    .size(44.dp)
                    .testTag("now_playing_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = DarkCharcoal,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = "Now Playing",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DarkCharcoal,
                    fontSize = 17.sp
                ),
                textAlign = TextAlign.Center
            )

            // Horizontal Menu Dots
            IconButton(
                onClick = { viewModel.toggleFavorite(song) },
                modifier = Modifier.width(36.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(DarkCharcoal, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(DarkCharcoal, CircleShape)
                    )
                }
            }
        }

        // Album Art Box
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .aspectRatio(1f)
                    .fillMaxHeight(0.85f)
                    .shadow(16.dp, RoundedCornerShape(28.dp), clip = false)
                    .clip(RoundedCornerShape(28.dp))
                    .testTag("now_playing_album_art")
            )
        }

        // Song Info (Title & Artist) - Left aligned matching design
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkCharcoal
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(6.dp))
            
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = SlateGrey
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Waveform Row (Progress + duration labels)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Current position stamp
            Text(
                text = formatTime(currentPositionMs),
                fontSize = 12.sp,
                color = DarkCharcoal,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(42.dp)
            )

            // Waveform in Center
            InteractiveWaveform(
                currentPositionMs = currentPositionMs,
                durationMs = song.durationMs,
                onSeekRequested = { viewModel.seekTo(it) },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )

            // Right total duration stamp
            Text(
                text = formatTime(song.durationMs),
                fontSize = 12.sp,
                color = DarkCharcoal,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.width(42.dp)
            )
        }

        // Play controllers navigation Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle Button
            IconButton(
                onClick = { viewModel.toggleShuffle() },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("shuffle_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (isShuffleEnabled) com.example.ui.theme.GoldAccent else SlateGrey,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Previous Button
            IconButton(
                onClick = { viewModel.playPrev() },
                modifier = Modifier
                    .size(54.dp)
                    .testTag("prev_button")
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Previous Song",
                    tint = DarkCharcoal,
                    modifier = Modifier.size(34.dp)
                )
            }

            // Central circular Play/Pause trigger
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .shadow(6.dp, CircleShape)
                    .background(DarkCharcoal, CircleShape)
                    .clickable { viewModel.togglePlayPause() }
                    .testTag("play_pause_button")
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play Code Button",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Next Button
            IconButton(
                onClick = { viewModel.playNext() },
                modifier = Modifier
                    .size(54.dp)
                    .testTag("next_button")
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next Song",
                    tint = DarkCharcoal,
                    modifier = Modifier.size(34.dp)
                )
            }

            // Repeat Button
            val repeatIcon = when (repeatMode) {
                2 -> Icons.Default.RepeatOne
                else -> Icons.Default.Repeat
            }
            val repeatTint = when (repeatMode) {
                0 -> SlateGrey
                else -> com.example.ui.theme.GoldAccent
            }
            IconButton(
                onClick = { viewModel.toggleRepeat() },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("repeat_button")
            ) {
                Icon(
                    imageVector = repeatIcon,
                    contentDescription = "Repeat Mode Button",
                    tint = repeatTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Bottom Chevron up anchor (Transitions smoothly back to Dashboard)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.setScreen("Discover") }
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = "Up",
                tint = SlateGrey,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "SONGS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SlateGrey,
                letterSpacing = 2.sp
            )
        }
    }
}
