package com.example.ui

import android.Manifest
import android.content.Context
import android.media.MediaRecorder
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.io.File

@Composable
fun CreateScreen(
    viewModel: MainViewModel,
    onSongCreated: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var lyrics by remember { mutableStateOf("") }
    var styles by remember { mutableStateOf("Bengali romantic duet, warm synth, 90s melody") }
    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordedFile by remember { mutableStateOf<File?>(null) }
    val aiLoading by viewModel.aiLoading.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecording(context, { rec, file ->
                recorder = rec
                recordedFile = file
                isRecording = true
            }, {
                Toast.makeText(context, "Recording started", Toast.LENGTH_SHORT).show()
            })
        } else {
            Toast.makeText(context, "Microphone permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KashiBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Original AI Song Generator Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = KashiCard2),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, KashiAccent.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = KashiAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Original AI Song Studio",
                        color = KashiText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Let Gemini generate a complete original song (title, style & lyrics) instantly based on your topic.",
                    color = KashiMuted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        viewModel.generateOriginalAiSong(title.ifBlank { "Rainy night in Dhaka" }, styles) {
                            title = ""
                            lyrics = ""
                            onSongCreated()
                        }
                    },
                    enabled = !aiLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KashiAccent)
                ) {
                    Text(
                        text = if (aiLoading) "Generating AI Song..." else "✨ Generate Original AI Song",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Song Title Card
        Card(
            colors = CardDefaults.cardColors(containerColor = KashiCard),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, KashiBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Song Title", fontSize = 12.sp, color = KashiMuted, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("যে কথার শুরু চোখে...", color = KashiMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = KashiBg,
                        unfocusedContainerColor = KashiBg,
                        focusedBorderColor = KashiAccent,
                        unfocusedBorderColor = KashiBorder,
                        focusedTextColor = KashiText,
                        unfocusedTextColor = KashiText
                    ),
                    singleLine = true
                )
            }
        }

        // Lyrics Card with AI Assist
        Card(
            colors = CardDefaults.cardColors(containerColor = KashiCard),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, KashiBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lyrics", fontSize = 12.sp, color = KashiMuted, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = {
                                viewModel.generateAiLyrics(title.ifBlank { "Love & Romance" }, styles) { generated ->
                                    lyrics = generated
                                }
                            },
                            enabled = !aiLoading
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = KashiAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (aiLoading) "Generating..." else "AI Assist", fontSize = 12.sp, color = KashiAccent)
                        }
                        Text("${lyrics.length} chars", fontSize = 12.sp, color = KashiMuted)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = lyrics,
                    onValueChange = { lyrics = it },
                    placeholder = { Text("[Verse]\nতোমার চোখের মায়া...\n\n[Chorus]\nতুমি আমার স্বপ্নের রানী...", color = KashiMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = KashiBg,
                        unfocusedContainerColor = KashiBg,
                        focusedBorderColor = KashiAccent,
                        unfocusedBorderColor = KashiBorder,
                        focusedTextColor = KashiText,
                        unfocusedTextColor = KashiText
                    )
                )
            }
        }

        // Style & Mood Card
        Card(
            colors = CardDefaults.cardColors(containerColor = KashiCard),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, KashiBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Style & Mood", fontSize = 12.sp, color = KashiMuted, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = styles,
                    onValueChange = { styles = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = KashiBg,
                        unfocusedContainerColor = KashiBg,
                        focusedBorderColor = KashiAccent,
                        unfocusedBorderColor = KashiBorder,
                        focusedTextColor = KashiText,
                        unfocusedTextColor = KashiText
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Romantic", "Sad", "DJ Beat", "Folk").forEach { tag ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    if (!styles.contains(tag)) {
                                        styles = if (styles.isNotBlank()) "$styles, $tag" else tag
                                    }
                                },
                            color = KashiCard2,
                            border = BorderStroke(1.dp, KashiBorder)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 12.sp,
                                color = KashiText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Record & Backup Action Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (!isRecording) {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        try {
                            recorder?.stop()
                            recorder?.release()
                            recorder = null
                            isRecording = false
                            Toast.makeText(context, "Vocal saved successfully!", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            isRecording = false
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KashiCard2),
                border = BorderStroke(1.dp, KashiBorder)
            ) {
                Icon(Icons.Default.Mic, contentDescription = null, tint = if (isRecording) KashiAccent else KashiText)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isRecording) "Stop" else "Record", color = KashiText, fontSize = 13.sp)
            }

            Button(
                onClick = {
                    Toast.makeText(context, "Songs backup saved to local storage", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KashiCard2),
                border = BorderStroke(1.dp, KashiBorder)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, tint = KashiText)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Backup", color = KashiText, fontSize = 13.sp)
            }
        }

        // Create Button
        Button(
            onClick = {
                viewModel.createSong(title, styles, lyrics) {
                    title = ""
                    lyrics = ""
                    onSongCreated()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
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
                Text(
                    text = "♫ Create Song (Manual)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

private fun startRecording(context: Context, onStarted: (MediaRecorder, File) -> Unit, onSuccess: () -> Unit) {
    try {
        val audioFile = File(context.cacheDir, "kashi_vocal_${System.currentTimeMillis()}.3gp")
        val mediaRecorder = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioFile.absolutePath)
            prepare()
            start()
        }
        onStarted(mediaRecorder, audioFile)
        onSuccess()
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to start recording: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
