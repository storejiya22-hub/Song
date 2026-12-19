package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.ui.theme.*
import java.io.File
import kotlin.math.abs

@Composable
fun PlayerScreen(
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val aiThumbnail by viewModel.aiThumbnail.collectAsState()
    val thumbnailLoading by viewModel.thumbnailLoading.collectAsState()
    val metadataResult by viewModel.metadataResult.collectAsState()
    val metadataLoading by viewModel.metadataLoading.collectAsState()

    val gradientColors = remember(currentSong?.title, currentSong?.seed) {
        val title = currentSong?.title ?: "Default"
        val seed = currentSong?.seed ?: 0L
        val h = abs((title + seed).hashCode()) % 360
        listOf(
            Color.hsl(h.toFloat(), 0.78f, 0.54f),
            Color.hsl(((h + 60) % 360).toFloat(), 0.75f, 0.42f)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KashiBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Player Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = KashiCard),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, KashiBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(gradientColors)),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbnailLoading) {
                        CircularProgressIndicator(color = Color.White)
                    } else if (aiThumbnail != null) {
                        Image(
                            bitmap = aiThumbnail!!.asImageBitmap(),
                            contentDescription = "AI Thumbnail",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 1-Click AI Thumbnail Button
                Button(
                    onClick = { viewModel.generateAiThumbnail() },
                    enabled = currentSong != null && !thumbnailLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KashiCard2),
                    border = BorderStroke(1.dp, KashiAccent.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = KashiAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (thumbnailLoading) "Creating AI Thumbnail..." else "🎨 1-Click AI Thumbnail",
                        color = KashiText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = currentSong?.title ?: "Select a song",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = KashiText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = currentSong?.styles ?: "Tap any track in Library or create one",
                    fontSize = 12.sp,
                    color = KashiMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (currentSong != null) {
                                viewModel.togglePlay()
                            }
                        },
                        enabled = currentSong != null,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.horizontalGradient(listOf(KashiAccent, KashiAccent2)),
                                    shape = RoundedCornerShape(999.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPlaying) "Pause" else "Play",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            currentSong?.let { song ->
                                val wavBytes = viewModel.getWavData(song)
                                val file = File(context.cacheDir, "${song.title.replace(Regex("[^\\w-]"), "_")}.wav")
                                file.writeBytes(wavBytes)
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "audio/wav"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Download / Export WAV"))
                            }
                        },
                        enabled = currentSong != null,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KashiCard2),
                        border = BorderStroke(1.dp, KashiBorder)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = KashiText)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Download WAV",
                            color = KashiText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // AI Titles, Description & Tags Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = KashiCard),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, KashiBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "✨ AI Titles, Description & Tags",
                        fontSize = 13.sp,
                        color = KashiText,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = { viewModel.generateAiMetadata() },
                        enabled = currentSong != null && !metadataLoading
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = KashiAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (metadataLoading) "Generating..." else "Generate", fontSize = 12.sp, color = KashiAccent)
                    }
                }

                if (metadataResult != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Alternative Titles:", fontSize = 11.sp, color = KashiMuted, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    metadataResult!!.altTitles.forEach { alt ->
                        Text("• $alt", fontSize = 13.sp, color = KashiText)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Description:", fontSize = 11.sp, color = KashiMuted, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(metadataResult!!.description, fontSize = 13.sp, color = Color(0xFFD8DFED), lineHeight = 18.sp)

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Tags & Hashtags:", fontSize = 11.sp, color = KashiMuted, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(metadataResult!!.tags.joinToString(" "), fontSize = 13.sp, color = KashiAccent)
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap 'Generate' to create catchy titles, description, and tags for social media or YouTube.",
                        fontSize = 12.sp,
                        color = KashiMuted
                    )
                }
            }
        }

        // Lyrics Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = KashiCard),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, KashiBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Lyrics Preview",
                    fontSize = 12.sp,
                    color = KashiMuted,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = currentSong?.lyrics?.ifBlank { "No lyrics added" } ?: "—",
                    fontSize = 14.sp,
                    color = Color(0xFFD8DFED),
                    lineHeight = 22.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
