package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.SongEntity
import com.example.ui.theme.*
import java.io.File
import kotlin.math.abs

@Composable
fun LibraryScreen(
    viewModel: MainViewModel,
    onSongSelected: () -> Unit
) {
    val context = LocalContext.current
    val searchQuery by viewModel.searchQuery.collectAsState()
    val songs by viewModel.songs.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KashiBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Search my songs...", color = KashiMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = KashiMuted) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = KashiCard,
                unfocusedContainerColor = KashiCard,
                focusedBorderColor = KashiAccent,
                unfocusedBorderColor = KashiBorder,
                focusedTextColor = KashiText,
                unfocusedTextColor = KashiText
            ),
            singleLine = true
        )

        if (songs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No songs yet. Create one in the Create tab!",
                    color = KashiMuted,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(songs, key = { it.id }) { song ->
                    SongItemRow(
                        song = song,
                        onClick = {
                            viewModel.playSong(song)
                            onSongSelected()
                        },
                        onWavClick = {
                            val wavBytes = viewModel.getWavData(song)
                            val file = File(context.cacheDir, "${song.title.replace(Regex("[^\\w-]"), "_")}.wav")
                            file.writeBytes(wavBytes)
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "audio/wav"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share WAV Song"))
                        },
                        onDeleteClick = {
                            viewModel.deleteSong(song.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SongItemRow(
    song: SongEntity,
    onClick: () -> Unit,
    onWavClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val gradientColors = remember(song.title, song.seed) {
        val h = abs((song.title + song.seed).hashCode()) % 360
        listOf(
            Color.hsl(h.toFloat(), 0.78f, 0.54f),
            Color.hsl(((h + 60) % 360).toFloat(), 0.75f, 0.42f)
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = KashiCard),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, KashiBorder)
    ) {
        Row(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(gradientColors))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = song.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = KashiText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = song.styles,
                    fontSize = 11.sp,
                    color = KashiMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onWavClick() },
                color = KashiCard2,
                border = BorderStroke(1.dp, KashiBorder)
            ) {
                Text(
                    text = "WAV",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = KashiText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Delete", tint = KashiMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}
