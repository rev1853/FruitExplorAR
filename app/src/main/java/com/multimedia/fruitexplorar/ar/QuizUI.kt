package com.multimedia.fruitexplorar.ar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Manages the UI for the "Take a Guess!" quiz flow.
 */
@Composable
fun QuizContent(
    quizState: QuizState,
    onAnswerClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 64.dp), // Lift up slightly from the very edge
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .background(
                    color = Color.White.copy(alpha = 0.8f), // Semi-transparent background for readability
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(24.dp)
        ) {
            // Question Text
            Text(
                text = "Take a Guess!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A4E85), // Purple-ish dark color
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Dynamic text based on listening state
            if (quizState == QuizState.LISTENING) {
                Text(
                    text = "Listening...",
                    fontSize = 20.sp,
                    color = Color.Gray
                )
            } else {
                // Answer Button
                Button(
                    onClick = onAnswerClicked,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFDD835)) // Yellowish
                ) {
                    Text(
                        text = "Answer",
                        fontSize = 18.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * A temporary dialog to show if the user's answer was correct or incorrect.
 */
@Composable
fun ResultDialog(isCorrect: Boolean) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFFF9800), // Green or Orange
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 32.dp, vertical = 24.dp)
        ) {
            Text(
                text = if (isCorrect) "Correct!" else "Nice Try!",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}