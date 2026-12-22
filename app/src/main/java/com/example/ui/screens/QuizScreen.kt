package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.FunWord
import com.example.ui.components.AnimatedSpeakerButton
import com.example.ui.components.ToyBlockCard
import com.example.ui.components.wobbleOnTrigger
import com.example.ui.theme.CoralPink
import com.example.ui.theme.CoralPinkSoft
import com.example.ui.theme.GrapeJelly
import com.example.ui.theme.GrapeJellyDeep
import com.example.ui.theme.GrapeJellySoft
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.GrassGreenDeep
import com.example.ui.theme.GrassGreenSoft
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.SunnyYellowSoft
import com.example.ui.theme.Tangerine
import com.example.viewmodel.WordPopUiState

@Composable
fun QuizScreen(
    state: WordPopUiState,
    speakingWordId: String?,
    onAnswerClick: (FunWord) -> Unit,
    onNextQuestion: () -> Unit,
    onSpeakClue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = state.quizQuestion
    val target = question.targetWord
    val clueTranslation = target.translationFor(state.language)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Playful Quiz Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(2.dp, GrapeJelly.copy(alpha = 0.4f), RoundedCornerShape(26.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_quiz_banner),
                    contentDescription = stringResource(R.string.cd_quiz_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE8F4EEFF), Color(0x88F4EEFF), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                        .fillMaxWidth(0.68f)
                ) {
                    Text(
                        text = state.strings.quizTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = GrapeJellyDeep
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = state.strings.quizSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF3E355C)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Streak & Stars Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChip(
                    icon = Icons.Rounded.LocalFireDepartment,
                    tint = Tangerine,
                    bg = SunnyYellowSoft,
                    label = "${state.strings.quizStreak}: ${state.streak}",
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    icon = Icons.Rounded.Star,
                    tint = SunnyYellowDeep,
                    bg = GrapeJellySoft,
                    label = "${state.strings.quizScore}: ${state.stars}",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Clue Card
            ToyBlockCard(
                onClick = onSpeakClue,
                containerColor = MaterialTheme.colorScheme.surface,
                lipColor = GrapeJelly.copy(alpha = 0.6f),
                borderColor = GrapeJelly.copy(alpha = 0.55f),
                cornerRadius = 28.dp,
                lipHeight = 5.dp,
                testTag = "quiz_clue_card",
                modifier = Modifier
                    .fillMaxWidth()
                    .wobbleOnTrigger(state.quizWobbleKey)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = state.strings.quizPrompt,
                            style = MaterialTheme.typography.labelLarge,
                            color = GrapeJelly
                        )
                        Spacer(Modifier.width(6.dp))
                        AnimatedSpeakerButton(
                            isSpeaking = speakingWordId == "${target.id}_clue",
                            tint = GrapeJellyDeep,
                            backgroundColor = GrapeJellySoft,
                            onClick = onSpeakClue,
                            testTag = "quiz_speak_clue",
                            visualSize = 34.dp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "\"${clueTranslation.oneLine}\"",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    if (state.language != AppLanguage.EN && target.translations.containsKey(state.language.code)) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = target.oneLineEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // 4 Big Colorful Chunky Options (2x2 grid)
            val rows = question.options.chunked(2)
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { option ->
                        val isSelected = state.quizSelectedWordId == option.id
                        val isTarget = option.id == target.id
                        val revealCorrect = state.quizIsCorrect == true && isTarget
                        val isWrongTap = state.quizIsCorrect == false && isSelected

                        val bg = when {
                            revealCorrect -> GrassGreenSoft
                            isWrongTap -> CoralPinkSoft
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val lip = when {
                            revealCorrect -> GrassGreenDeep
                            isWrongTap -> CoralPink
                            else -> option.category.accent.copy(alpha = 0.6f)
                        }
                        val border = when {
                            revealCorrect -> GrassGreen
                            isWrongTap -> CoralPink
                            else -> option.category.accent.copy(alpha = 0.45f)
                        }

                        ToyBlockCard(
                            onClick = { onAnswerClick(option) },
                            containerColor = bg,
                            lipColor = lip,
                            borderColor = border,
                            cornerRadius = 24.dp,
                            lipHeight = 5.dp,
                            testTag = "quiz_option_${option.id}",
                            modifier = Modifier
                                .weight(1f)
                                .height(112.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(text = option.emoji, fontSize = 34.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = option.english,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Friendly Feedback + Next Word Button
            AnimatedVisibility(
                visible = state.quizIsCorrect != null,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()
            ) {
                val correct = state.quizIsCorrect == true
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (correct) GrassGreenSoft else CoralPinkSoft,
                                RoundedCornerShape(20.dp)
                            )
                            .border(
                                2.dp,
                                if (correct) GrassGreen else CoralPink,
                                RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (correct) "🎉 ${state.strings.quizCorrect}"
                            else "💪 ${state.strings.quizTryAgain}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (correct) GrassGreenDeep else Color(0xFFB52B4D),
                            textAlign = TextAlign.Center
                        )
                    }

                    if (correct) {
                        Spacer(Modifier.height(14.dp))
                        ToyBlockCard(
                            onClick = onNextQuestion,
                            containerColor = GrapeJelly,
                            lipColor = GrapeJellyDeep,
                            borderColor = GrapeJellyDeep,
                            cornerRadius = 50.dp,
                            lipHeight = 4.dp,
                            testTag = "quiz_next_button"
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 28.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = state.strings.quizNext,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    bg: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .background(bg, RoundedCornerShape(50.dp))
            .border(1.5.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(50.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF233044),
            maxLines = 1
        )
    }
}
