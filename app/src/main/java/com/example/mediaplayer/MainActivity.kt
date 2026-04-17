package com.example.mediaplayer

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import com.example.mediaplayer.ui.theme.MediaPlayerTheme
import kotlinx.coroutines.delay

// Branding: BITS Pilani Institutional Palette
val BitsNavy = Color(0xFF003366)
val BitsGold = Color(0xFFD4AF37)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MediaPlayerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text("CS 15 | SDPD", color = Color.White, fontWeight = FontWeight.Bold) },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BitsNavy)
                        )
                    },
                    bottomBar = {
                        BottomAppBar(containerColor = BitsNavy) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("Developed by SDPD Faculty Team", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            }
                        }
                    }
                ) { innerPadding ->
                    HardwarePlayerUI(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun HardwarePlayerUI(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Initialize MediaPlayer - Ensure 'mysong.mp3' exists in res/raw/
    val mediaPlayer = remember { MediaPlayer.create(context, R.raw.mysong) }

    // UI State for the Seekbar
    var currentPosition by remember { mutableFloatStateOf(0f) }
    val totalDuration = if (mediaPlayer != null) mediaPlayer.duration.toFloat() else 0f

    // Background thread to poll hardware position every second
    LaunchedEffect(mediaPlayer?.isPlaying) {
        while (mediaPlayer?.isPlaying == true) {
            currentPosition = mediaPlayer.currentPosition.toFloat()
            delay(1000L)
        }
    }

    // Mandatory cleanup: Frees hardware memory when app closes
    DisposableEffect(Unit) {
        onDispose { mediaPlayer?.release() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BitsNavy, Color.Black))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // Visualizer Circle
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .border(3.dp, BitsGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(90.dp),
                    tint = BitsGold
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Professional Control Card
            Card(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Hardware Support: Audio & Media", color = BitsGold, fontWeight = FontWeight.Bold)
                    Text("App -> MediaPlayer -> Framework -> Hardware", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)

                    Spacer(modifier = Modifier.height(20.dp))

                    // Live Seekbar (Slider)
                    Slider(
                        value = currentPosition,
                        onValueChange = {
                            currentPosition = it
                            mediaPlayer?.seekTo(it.toInt())
                        },
                        valueRange = 0f..totalDuration,
                        colors = SliderDefaults.colors(thumbColor = BitsGold, activeTrackColor = BitsGold)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // PAUSE
                        IconButton(onClick = { if (mediaPlayer?.isPlaying == true) mediaPlayer.pause() }) {
                            Text("||", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                        }

                        // PLAY
                        LargeFloatingActionButton(
                            onClick = { mediaPlayer?.start() },
                            containerColor = BitsGold,
                            contentColor = BitsNavy,
                            shape = CircleShape
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play", modifier = Modifier.size(36.dp))
                        }

                        // STOP & RESET
                        IconButton(onClick = {
                            mediaPlayer?.stop()
                            mediaPlayer?.prepare()
                            currentPosition = 0f
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }
}