package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.FunWord
import com.example.model.UiStrings
import com.example.ui.theme.CoralPink
import com.example.ui.theme.CoralPinkSoft
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordDetailSheet(
    word: FunWord,
    language: AppLanguage,
    strings: UiStrings,
    isFavorite: Boolean,
    isSpeakingEnglish: Boolean,
    isSpeakingTranslation: Boolean,
    onSpeakEnglish: () -> Unit,
    onSpeakTranslation: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val bobOffset = rememberFloatingOffset(amplitudeDp = 5f, durationMs = 2100)
    val heartScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "detail_heart_scale"
    )
    val translation = word.translationFor(language)
    val catLabel = strings.categories[word.category] ?: word.category.name

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: category badge + close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .background(word.category.softBg, RoundedCornerShape(50.dp))
                        .border(1.5.dp, word.category.accent.copy(alpha = 0.5f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(word.category.emoji, fontSize = 14.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = catLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = word.category.accentDeep
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_word_detail")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_sheet),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Big playful emoji medallion
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .offset(y = bobOffset.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(word.category.softBg, word.category.accent.copy(alpha = 0.25f))
                        ),
                        CircleShape
                    )
                    .border(3.dp, word.category.accent.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = word.emoji, fontSize = 54.sp)
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = word.english,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            if (!word.syllables.equals(word.english, ignoreCase = true)) {
                Text(
                    text = "${word.syllables}  ·  /${word.phonetic}/",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(14.dp))

            // Action Buttons Row: Listen + Favorite Sticker
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToyBlockCard(
                    onClick = onSpeakEnglish,
                    containerColor = word.category.accent,
                    lipColor = word.category.accentDeep,
                    borderColor = word.category.accentDeep,
                    cornerRadius = 50.dp,
                    lipHeight = 4.dp,
                    testTag = "detail_listen_button"
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isSpeakingEnglish) "🔊 ${strings.listen}..." else strings.listen,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                ToyBlockCard(
                    onClick = onToggleFavorite,
                    containerColor = if (isFavorite) CoralPinkSoft else MaterialTheme.colorScheme.surface,
                    lipColor = if (isFavorite) CoralPink else MaterialTheme.colorScheme.outline,
                    borderColor = if (isFavorite) CoralPink else MaterialTheme.colorScheme.outline,
                    cornerRadius = 50.dp,
                    lipHeight = 4.dp,
                    testTag = "detail_favorite_button"
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_favorite_word),
                            tint = if (isFavorite) CoralPink else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(22.dp)
                                .scale(heartScale)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Primary 1-line meaning card (English)
            InfoBubbleCard(
                icon = Icons.Rounded.RecordVoiceOver,
                iconTint = word.category.accentDeep,
                bgColor = word.category.softBg,
                borderColor = word.category.accent.copy(alpha = 0.45f),
                title = "EN · English",
                body = word.oneLineEn
            )

            // Translation card whenever non-English universal code has a dedicated translation
            if (language != AppLanguage.EN && word.translations.containsKey(language.code)) {
                Spacer(Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    InfoBubbleCard(
                        icon = Icons.Rounded.Translate,
                        iconTint = language.badgeColor,
                        bgColor = language.badgeColor.copy(alpha = 0.12f),
                        borderColor = language.badgeColor.copy(alpha = 0.45f),
                        title = "${language.code.uppercase()} · ${strings.translationLabel}",
                        body = "${translation.word} — ${translation.oneLine}",
                        trailing = {
                            AnimatedSpeakerButton(
                                isSpeaking = isSpeakingTranslation,
                                tint = language.badgeColor,
                                backgroundColor = MaterialTheme.colorScheme.surface,
                                onClick = onSpeakTranslation,
                                testTag = "detail_listen_translation",
                                visualSize = 34.dp
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Example sentence
            InfoBubbleCard(
                icon = Icons.Rounded.VolumeUp,
                iconTint = MaterialTheme.colorScheme.primary,
                bgColor = MaterialTheme.colorScheme.surface,
                borderColor = MaterialTheme.colorScheme.outline,
                title = strings.exampleLabel,
                body = "\"${word.exampleEn}\""
            )

            Spacer(Modifier.height(10.dp))

            // Fun Fact bubble
            InfoBubbleCard(
                icon = Icons.Rounded.AutoAwesome,
                iconTint = Color(0xFFB38000),
                bgColor = SunnyYellowSoft,
                borderColor = SunnyYellow.copy(alpha = 0.8f),
                title = strings.funFactLabel,
                body = word.funFactEn
            )
        }
    }
}

@Composable
private fun InfoBubbleCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    bgColor: Color,
    borderColor: Color,
    title: String,
    body: String,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(20.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconTint.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = iconTint,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(4.dp))
            trailing()
        }
    }
}
