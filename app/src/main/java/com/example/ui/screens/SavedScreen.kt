package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FunWord
import com.example.model.SavedFilter
import com.example.ui.components.ToyBlockCard
import com.example.ui.components.WordCard
import com.example.ui.theme.CoralPink
import com.example.ui.theme.CoralPinkDeep
import com.example.ui.theme.MintLeaf
import com.example.ui.theme.MintLeafDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.SunnyYellowSoft
import com.example.viewmodel.WordPopUiState

@Composable
fun SavedScreen(
    state: WordPopUiState,
    speakingWordId: String?,
    onSelectFilter: (SavedFilter) -> Unit,
    onWordCardClick: (FunWord) -> Unit,
    onSpeakWord: (FunWord) -> Unit,
    onToggleFavorite: (FunWord) -> Unit,
    onOpenDetail: (FunWord) -> Unit,
    onGoExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCount = state.allWords.size.coerceAtLeast(1)
    val discoveredCount = state.discoveredIds.size
    val progressTarget = discoveredCount.toFloat() / totalCount.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(),
        label = "sticker_progress"
    )

    val displayWords = when (state.savedFilter) {
        SavedFilter.FAVORITES -> state.allWords.filter { it.id in state.favoriteIds }
        SavedFilter.DISCOVERED -> state.allWords.filter { it.id in state.discoveredIds }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Sticker Book Progress Banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            ToyBlockCard(
                onClick = {},
                containerColor = SunnyYellowSoft,
                lipColor = SunnyYellowDeep,
                borderColor = SunnyYellow,
                cornerRadius = 26.dp,
                lipHeight = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(SunnyYellow, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFF5E4300),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.strings.savedTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color(0xFF233044)
                            )
                            Text(
                                text = "$discoveredCount / $totalCount ${state.strings.savedProgressLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF5E4300)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = MintLeafDeep,
                        trackColor = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(50.dp))
                    )
                }
            }
        }

        // Toggle Chips: Favorites / Discovered
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterPill(
                    label = "${state.strings.filterFavorites} (${state.favoriteIds.size})",
                    icon = Icons.Rounded.Favorite,
                    selected = state.savedFilter == SavedFilter.FAVORITES,
                    accent = CoralPink,
                    accentDeep = CoralPinkDeep,
                    testTag = "filter_favorites_pill",
                    onClick = { onSelectFilter(SavedFilter.FAVORITES) },
                    modifier = Modifier.weight(1f)
                )
                FilterPill(
                    label = "${state.strings.filterDiscovered} (${state.discoveredIds.size})",
                    icon = Icons.Rounded.AutoAwesome,
                    selected = state.savedFilter == SavedFilter.DISCOVERED,
                    accent = MintLeaf,
                    accentDeep = MintLeafDeep,
                    testTag = "filter_discovered_pill",
                    onClick = { onSelectFilter(SavedFilter.DISCOVERED) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (displayWords.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_stickers),
                        contentDescription = stringResource(R.string.cd_empty_stickers),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(190.dp)
                            .clip(RoundedCornerShape(32.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = state.strings.emptySavedTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = state.strings.emptySavedBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    ToyBlockCard(
                        onClick = onGoExplore,
                        containerColor = SkyBlue,
                        lipColor = SkyBlueDeep,
                        borderColor = SkyBlueDeep,
                        cornerRadius = 50.dp,
                        lipHeight = 4.dp,
                        testTag = "go_explore_button"
                    ) {
                        Text(
                            text = state.strings.goExploreButton,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 26.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        } else {
            items(displayWords, key = { it.id }) { word ->
                WordCard(
                    word = word,
                    language = state.language,
                    strings = state.strings,
                    isExpanded = state.expandedWordId == word.id,
                    isFavorite = word.id in state.favoriteIds,
                    isDiscovered = word.id in state.discoveredIds,
                    isSpeaking = speakingWordId == word.id,
                    onCardClick = { onWordCardClick(word) },
                    onSpeakClick = { onSpeakWord(word) },
                    onFavoriteClick = { onToggleFavorite(word) },
                    onMoreClick = { onOpenDetail(word) }
                )
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    accentDeep: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(50.dp))
            .background(if (selected) accent else MaterialTheme.colorScheme.surface)
            .border(
                2.dp,
                if (selected) accentDeep else MaterialTheme.colorScheme.outline,
                RoundedCornerShape(50.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
