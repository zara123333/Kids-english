package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.FunWord
import com.example.model.UiStrings
import com.example.ui.theme.CoralPink
import com.example.ui.theme.SunnyYellowDeep

/**
 * Tactile kid-friendly word card.
 * Clicking pops open its short one-line information right inline with spring animation!
 */
@Composable
fun WordCard(
    word: FunWord,
    language: AppLanguage,
    strings: UiStrings,
    isExpanded: Boolean,
    isFavorite: Boolean,
    isDiscovered: Boolean,
    isSpeaking: Boolean,
    onCardClick: () -> Unit,
    onSpeakClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val translation = word.translationFor(language)
    val emojiScale by animateFloatAsState(
        targetValue = if (isExpanded) 1.14f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "word_emoji_pop"
    )
    val heartScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "word_heart_pop"
    )

    val containerBg = if (isExpanded) word.category.softBg else MaterialTheme.colorScheme.surface
    val lip = if (isExpanded) word.category.accent else word.category.accent.copy(alpha = 0.5f)

    ToyBlockCard(
        onClick = onCardClick,
        containerColor = containerBg,
        lipColor = lip,
        borderColor = word.category.accent.copy(alpha = if (isExpanded) 0.9f else 0.4f),
        cornerRadius = 24.dp,
        lipHeight = 5.dp,
        testTag = "word_card_${word.id}",
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top micro row: discovered star + category dot + quick heart
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            if (isDiscovered) word.category.accent.copy(alpha = 0.2f)
                            else Color.Transparent,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDiscovered) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = SunnyYellowDeep,
                            modifier = Modifier.size(15.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(word.category.accent, CircleShape)
                        )
                    }
                }

                // Compact heart badge (always full 48dp accessible hit area on expanded bar;
                // here a subtle status indicator so card stays clean and uncluttered)
                if (isFavorite && !isExpanded) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = CoralPink,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Cheerful bouncing emoji medallion
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .scale(emojiScale)
                    .background(word.category.softBg, CircleShape)
                    .border(
                        width = 2.dp,
                        color = word.category.accent.copy(alpha = 0.45f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = word.emoji,
                    fontSize = 32.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            // Word title
            Text(
                text = word.english,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Secondary translated word (or localized category tag) when non-English code is active
            if (language != AppLanguage.EN) {
                val secondaryLabel = if (word.translations.containsKey(language.code)) {
                    translation.word
                } else {
                    strings.categories[word.category] ?: word.category.name
                }
                Text(
                    text = secondaryLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = language.badgeColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Collapsed hint vs Expanded one-line fun info
            AnimatedVisibility(
                visible = !isExpanded,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = word.category.accentDeep.copy(alpha = 0.7f),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = strings.tapToPop,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                ) + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Short one-line meaning pill!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surface,
                                RoundedCornerShape(16.dp)
                            )
                            .border(
                                1.5.dp,
                                word.category.accent.copy(alpha = 0.4f),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = translation.oneLine,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            if (language != AppLanguage.EN && word.translations.containsKey(language.code)) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = word.oneLineEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Accessible action row: Listen + Heart + More Fun detail card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedSpeakerButton(
                            isSpeaking = isSpeaking,
                            tint = word.category.accentDeep,
                            backgroundColor = MaterialTheme.colorScheme.surface,
                            onClick = onSpeakClick,
                            testTag = "word_speak_${word.id}",
                            visualSize = 36.dp
                        )

                        IconButton(
                            onClick = onFavoriteClick,
                            modifier = Modifier.testTag("word_fav_${word.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                                    .border(
                                        1.5.dp,
                                        if (isFavorite) CoralPink else MaterialTheme.colorScheme.outline,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = stringResource(R.string.cd_favorite_word),
                                    tint = if (isFavorite) CoralPink else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .scale(heartScale)
                                )
                            }
                        }

                        IconButton(
                            onClick = onMoreClick,
                            modifier = Modifier.testTag("word_more_${word.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(word.category.accent, CircleShape)
                                    .clip(CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInFull,
                                    contentDescription = stringResource(R.string.cd_more_info),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
