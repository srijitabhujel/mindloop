package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PuzzleBank
import com.example.ui.components.AnimatedLoopBackground
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.MindLoopPrimaryButton
import com.example.ui.components.MindLoopSecondaryButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MindLoopColors
import com.example.viewmodel.MindLoopScreen

@Composable
fun LevelCompleteScreen(
    data: MindLoopScreen.LevelComplete,
    reducedMotion: Boolean,
    onContinue: () -> Unit,
    onHome: () -> Unit
) {
    BackHandler(onBack = onHome)
    val c = MindLoopColors
    val accuracy = if (data.sessionTotal > 0) {
        ((data.sessionCorrect * 100f) / data.sessionTotal).toInt().coerceIn(0, 100)
    } else 100

    val unlockedBadges = PuzzleBank.allAchievements.filter { it.id in data.newlyUnlockedBadgeIds }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedLoopBackground(reducedMotion = reducedMotion, intensity = 0.85f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressRing(
                    progress = accuracy / 100f,
                    size = 112.dp,
                    strokeWidth = 5.dp
                ) {
                    Text(
                        text = "$accuracy%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp,
                        color = c.textPrimary
                    )
                }

                Spacer(Modifier.height(26.dp))

                Text(
                    text = data.mode.title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = c.accent
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = c.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(28.dp))
                HorizontalDivider(color = c.border)
                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CompleteMetric("SCORE", "+${data.sessionScore}")
                    CompleteMetric("ACCURACY", "$accuracy%")
                    CompleteMetric("STREAK", "${data.sessionBestStreak}")
                }

                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = c.border)

                if (unlockedBadges.isNotEmpty()) {
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "BADGE${if (unlockedBadges.size > 1) "S" else ""} UNLOCKED",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = c.accent
                    )
                    Spacer(Modifier.height(10.dp))
                    unlockedBadges.forEach { badge ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.surface)
                                .border(1.dp, c.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = badge.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = c.textPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "· ${badge.description}",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(30.dp))

                if (data.nextMode != null && data.nextPuzzleId != null) {
                    MindLoopPrimaryButton(
                        text = "Continue",
                        onClick = onContinue,
                        testTag = "complete_continue_button"
                    )
                    Spacer(Modifier.height(10.dp))
                }

                MindLoopSecondaryButton(
                    text = stringResource(R.string.back_to_home),
                    onClick = onHome,
                    testTag = "complete_home_button"
                )
            }
        }
    }
}

@Composable
private fun CompleteMetric(label: String, value: String) {
    val c = MindLoopColors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            color = c.textPrimary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.textSecondary
        )
    }
}
