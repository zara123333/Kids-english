package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FunWord
import com.example.model.WordCategory
import com.example.ui.components.ToyBlockCard
import com.example.ui.components.WordCard
import com.example.ui.components.rememberFloatingOffset
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.SunnyYellowSoft
import com.example.viewmodel.WordPopUiState

@Composable
fun ExploreScreen(
    state: WordPopUiState,
    speakingWordId: String?,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (WordCategory) -> Unit,
    onLetterSelected: (Char?) -> Unit,
    onWordCardClick: (FunWord) -> Unit,
    onSpeakWord: (FunWord) -> Unit,
    onToggleFavorite: (FunWord) -> Unit,
    onOpenDetail: (FunWord) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bobOffset = rememberFloatingOffset(amplitudeDp = 4f, durationMs = 2400)
    val wordOfDay = state.wordOfDay

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Hero Banner with Word of the Day overlay
        item(span = { GridItemSpan(maxLineSpan) }) {
            ToyBlockCard(
                onClick = { onOpenDetail(wordOfDay) },
                containerColor = SunnyYellowSoft,
                lipColor = SunnyYellowDeep,
                borderColor = SunnyYellow,
                cornerRadius = 28.dp,
                lipHeight = 5.dp,
                testTag = "word_of_day_banner",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Soft readability gradient scrim on the start side
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xEFFFFFFF),
                                        Color(0xCCFFFDF5),
                                        Color(0x33FFFFFF)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier
                                    .background(SunnyYellow, RoundedCornerShape(50.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF5E4300),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = state.strings.wordOfDay,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF5E4300),
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = wordOfDay.english,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF233044),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = wordOfDay.oneLineFor(state.language),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF3E4E65),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .offset(y = bobOffset.dp)
                                .background(Color.White.copy(alpha = 0.92f), CircleShape)
                                .border(2.5.dp, SunnyYellow, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = wordOfDay.emoji, fontSize = 36.sp)
                        }
                    }
                }
            }
        }

        // Instant Offline Search Pill
        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = state.strings.searchHint,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = SkyBlue
                    )
                },
                trailingIcon = {
                    AnimatedVisibility(visible = state.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = SkyBlue,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }

        // Horizontal Colorful Category Chips
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WordCategory.entries.forEach { category ->
                    val isSelected = category == state.selectedCategory
                    val label = state.strings.categories[category] ?: category.name
                    val bg = if (isSelected) category.accent else MaterialTheme.colorScheme.surface
                    val textColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    val borderColor = if (isSelected) category.accentDeep else MaterialTheme.colorScheme.outline

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .testTag("category_chip_${category.id}")
                            .clip(RoundedCornerShape(50.dp))
                            .background(bg)
                            .border(2.dp, borderColor, RoundedCornerShape(50.dp))
                            .clickable { onCategorySelected(category) }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = category.emoji, fontSize = 16.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = textColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // A–Z Quick-Jump Letter Bar (shown on All & A–Z categories!)
        if (state.selectedCategory == WordCategory.ALL || state.selectedCategory == WordCategory.ALPHABET_AZ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val allSelected = state.selectedLetter == null
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .testTag("letter_chip_all")
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (allSelected) SkyBlue else MaterialTheme.colorScheme.surface)
                            .border(
                                1.5.dp,
                                if (allSelected) SkyBlueDeep else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onLetterSelected(null) }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "A–Z",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    ('A'..'Z').forEach { letter ->
                        val isSelected = state.selectedLetter == letter
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .testTag("letter_chip_${letter.lowercaseChar()}")
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) SkyBlue else MaterialTheme.colorScheme.surface)
                                .border(
                                    1.5.dp,
                                    if (isSelected) SkyBlueDeep else MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onLetterSelected(letter) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Friendly word count pill
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val catName = state.strings.categories[state.selectedCategory] ?: state.selectedCategory.name
                val title = if (state.selectedLetter != null) {
                    "$catName · ${state.selectedLetter}"
                } else {
                    catName
                }
                Text(
                    text = "${state.selectedCategory.emoji} $title",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${state.filteredWords.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Word Grid or Friendly Empty Search State
        if (state.filteredWords.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🔍", fontSize = 52.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = state.strings.emptySearchTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = state.strings.emptySearchBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    ToyBlockCard(
                        onClick = onClearFilters,
                        containerColor = SkyBlue,
                        lipColor = SkyBlueDeep,
                        borderColor = SkyBlueDeep,
                        cornerRadius = 50.dp,
                        lipHeight = 4.dp,
                        testTag = "reset_filters_button"
                    ) {
                        Text(
                            text = state.strings.clearSearchButton,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        } else {
            items(state.filteredWords, key = { it.id }) { word ->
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
