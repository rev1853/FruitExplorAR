package com.multimedia.fruitexplorar.ar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun ThanksPageUI(
    speak: (String) -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentSentenceIndex by remember { mutableStateOf(-1) }

    val sentences = listOf(
        "Thank you for spending your time learning with us.",
        "We created this experience with care, hoping it brings joy and curiosity into your day.",
        "Every detail you see and hear was crafted to make learning feel alive and meaningful.",
        "Your willingness to explore inspires us to keep creating.",
        "Thank you for being part of this journey with our team."
    )

    // Sequence Logic
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            for (i in sentences.indices) {
                currentSentenceIndex = i
                speak(sentences[i])
                // Rough estimation for reading time or fixed delay + small buffer
                // Assuming 0.8s delay requested is "pause between sentences"
                // We need to wait for the sentence to likely finish. 
                // Let's use a fixed duration per char or a longer fixed delay.
                // Or simpler: just the requested 0.8s delay *after* triggering.
                // But TTS is async. For simplicity with the request "0.8 seconds delay each sentence",
                // we will wait a bit longer to let it read.
                delay(4000) // Read time
                delay(800)  // Requested pause
            }
            isPlaying = false
            currentSentenceIndex = -1
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (!isPlaying) {
            Button(
                onClick = { isPlaying = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)) // Green
            ) {
                Text(
                    text = "Thank You",
                    fontSize = 24.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp)
                )
            }
        } else {
            // Show current sentence
            if (currentSentenceIndex in sentences.indices) {
                Box(
                    modifier = Modifier
                        .padding(32.dp)
                        .background(
                            color = Color.White.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(24.dp)
                ) {
                    Text(
                        text = sentences[currentSentenceIndex],
                        fontSize = 20.sp,
                        color = Color(0xFF6A4E85),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}