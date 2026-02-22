package com.multimedia.fruitexplorar.ar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * UI content displayed for a fruit marker, including the button to trigger speech.
 */
@Composable
fun FruitPageContent(
    isSpeaking: Boolean,
    onToggleSpeech: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 48.dp), 
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Button(
                onClick = onToggleSpeech,
                colors = ButtonDefaults.buttonColors(
                    // Use a slightly different color for "Stop" for better UX
                    containerColor = if (isSpeaking) Color(0xFFC62828) else Color(0xFF7C902C) 
                )
            ) {
                Text(
                    text = if (isSpeaking) "Stop" else "Tell me more",
                    fontSize = 18.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}