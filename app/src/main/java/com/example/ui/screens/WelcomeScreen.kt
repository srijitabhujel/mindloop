package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AnimatedLoopBackground
import com.example.ui.components.MindLoopLogoMark
import com.example.ui.components.MindLoopPrimaryButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MindLoopColors
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(
    reducedMotion: Boolean,
    onStart: () -> Unit
) {
    val c = MindLoopColors
    var revealed by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            delay(80)
            revealed = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedLoopBackground(reducedMotion = reducedMotion, intensity = 1f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MindLoopLogoMark(size = 96.dp)

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "MINDLOOP",
                    style = MaterialTheme.typography.displayMedium.copy(
                        letterSpacing = 5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = c.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(42.dp))

                AnimatedVisibility(
                    visible = revealed,
                    enter = fadeIn() + slideInVertically { it / 5 }
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = c.border)
                        WelcomeLine("01", "Pattern Hunter", "Sequences, shapes & dual logic")
                        HorizontalDivider(color = c.border)
                        WelcomeLine("02", "Rule Breaker", "Adapt when hidden rules shift")
                        HorizontalDivider(color = c.border)
                        WelcomeLine("03", "Memory Loop", "Recall and echo under pressure")
                        HorizontalDivider(color = c.border)
                    }
                }
            }

            Spacer(Modifier.weight(1.3f))
            Spacer(Modifier.height(28.dp))

            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MindLoopPrimaryButton(
                    text = "Begin",
                    onClick = onStart,
                    testTag = "welcome_play_button"
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "36 puzzles  •  Offline  •  No account needed",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun WelcomeLine(
    index: String,
    title: String,
    subtitle: String
) {
    val c = MindLoopColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            text = index,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = c.accent
        )
        Spacer(Modifier.width(18.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary
            )
        }
    }
}
