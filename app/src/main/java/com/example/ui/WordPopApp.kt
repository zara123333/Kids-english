package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AppTab
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.FloatingBubblesBackground
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.WordDetailSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.CoralPink
import com.example.ui.theme.MintLeafDeep
import com.example.ui.theme.MintLeafSoft
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.SunnyYellowSoft
import com.example.viewmodel.WordPopViewModel

@Composable
fun WordPopApp(viewModel: WordPopViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val speakingWordId by viewModel.speakingWordId.collectAsStateWithLifecycle()

    val layoutDirection = if (state.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Back button from secondary tabs returns to Explore home
    BackHandler(enabled = state.currentTab != AppTab.EXPLORE) {
        viewModel.selectTab(AppTab.EXPLORE)
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val isExpanded = maxWidth >= 600.dp

            // Ambient colorful floating bubbles behind the whole app
            FloatingBubblesBackground()

            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        AppTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            val label = when (tab) {
                                AppTab.EXPLORE -> state.strings.tabExplore
                                AppTab.SAVED -> state.strings.tabSaved
                                AppTab.QUIZ -> state.strings.tabQuiz
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SkyBlue,
                                    selectedTextColor = SkyBlue,
                                    indicatorColor = SkyBlueSoft
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        WordPopHeader(
                            state = state,
                            onLanguageClick = viewModel::openLanguageSheet,
                            onToggleDarkMode = viewModel::toggleDarkMode,
                            onStarsClick = { viewModel.selectTab(AppTab.SAVED) }
                        )
                        TabContentArea(
                            viewModel = viewModel,
                            state = state,
                            speakingWordId = speakingWordId,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        Box(modifier = Modifier.statusBarsPadding()) {
                            WordPopHeader(
                                state = state,
                                onLanguageClick = viewModel::openLanguageSheet,
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onStarsClick = { viewModel.selectTab(AppTab.SAVED) }
                            )
                        }
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars,
                            modifier = Modifier
                                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                                .border(
                                    width = 1.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                                )
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = state.currentTab == tab
                                val label = when (tab) {
                                    AppTab.EXPLORE -> state.strings.tabExplore
                                    AppTab.SAVED -> state.strings.tabSaved
                                    AppTab.QUIZ -> state.strings.tabQuiz
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = SkyBlue,
                                        selectedTextColor = SkyBlue,
                                        indicatorColor = SkyBlueSoft,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    TabContentArea(
                        viewModel = viewModel,
                        state = state,
                        speakingWordId = speakingWordId,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }

            // Celebratory rainbow confetti burst on top of everything!
            ConfettiBurstOverlay(burstKey = state.confettiBurstKey)

            // Universal ISO 639-1 Language Code Picker Sheet
            if (state.isLanguageSheetOpen) {
                LanguagePickerSheet(
                    currentLanguage = state.language,
                    strings = state.strings,
                    onSelectLanguage = viewModel::selectLanguage,
                    onDismiss = viewModel::closeLanguageSheet
                )
            }

            // Full Word Pop Detail Modal Sheet
            val detailWord = state.detailWord
            if (detailWord != null) {
                WordDetailSheet(
                    word = detailWord,
                    language = state.language,
                    strings = state.strings,
                    isFavorite = detailWord.id in state.favoriteIds,
                    isSpeakingEnglish = speakingWordId == detailWord.id,
                    isSpeakingTranslation = speakingWordId == "${detailWord.id}_tr",
                    onSpeakEnglish = { viewModel.speakWord(detailWord, includeMeaning = true) },
                    onSpeakTranslation = { viewModel.speakTranslation(detailWord) },
                    onToggleFavorite = { viewModel.toggleFavorite(detailWord) },
                    onDismiss = viewModel::closeWordDetail
                )
            }
        }
    }
}

@Composable
private fun TabContentArea(
    viewModel: WordPopViewModel,
    state: com.example.viewmodel.WordPopUiState,
    speakingWordId: String?,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = state.currentTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "tab_content_switch",
        modifier = modifier
    ) { tab ->
        when (tab) {
            AppTab.EXPLORE -> ExploreScreen(
                state = state,
                speakingWordId = speakingWordId,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onCategorySelected = viewModel::selectCategory,
                onLetterSelected = viewModel::selectLetter,
                onWordCardClick = viewModel::onWordCardClicked,
                onSpeakWord = { word -> viewModel.speakWord(word, includeMeaning = false) },
                onToggleFavorite = viewModel::toggleFavorite,
                onOpenDetail = viewModel::openWordDetail,
                onClearFilters = viewModel::clearFilters
            )
            AppTab.SAVED -> SavedScreen(
                state = state,
                speakingWordId = speakingWordId,
                onSelectFilter = viewModel::selectSavedFilter,
                onWordCardClick = viewModel::onWordCardClicked,
                onSpeakWord = { word -> viewModel.speakWord(word, includeMeaning = false) },
                onToggleFavorite = viewModel::toggleFavorite,
                onOpenDetail = viewModel::openWordDetail,
                onGoExplore = { viewModel.selectTab(AppTab.EXPLORE) }
            )
            AppTab.QUIZ -> QuizScreen(
                state = state,
                speakingWordId = speakingWordId,
                onAnswerClick = viewModel::answerQuiz,
                onNextQuestion = viewModel::nextQuizQuestion,
                onSpeakClue = {
                    val target = state.quizQuestion.targetWord
                    val tr = target.translationFor(state.language)
                    viewModel.speaker.speak(
                        "${target.id}_clue",
                        tr.oneLine,
                        state.language.localeTag
                    )
                }
            )
        }
    }
}

@Composable
private fun WordPopHeader(
    state: com.example.viewmodel.WordPopUiState,
    onLanguageClick: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onStarsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App mascot icon
        Image(
            painter = painterResource(id = R.drawable.wordpop_icon_art),
            contentDescription = stringResource(R.string.cd_app_mascot),
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(2.dp, SunnyYellow, RoundedCornerShape(14.dp))
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "WordPop",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(MintLeafDeep, CircleShape)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = state.strings.offlineBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MintLeafDeep,
                    maxLines = 1
                )
            }
        }

        // Bedtime / Sunlight theme toggle
        IconButton(
            onClick = onToggleDarkMode,
            modifier = Modifier.testTag("theme_toggle_button")
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (state.isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = if (state.isDarkMode) SunnyYellow else CoralPink,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.width(4.dp))

        // Universal ISO 639-1 Language Code Pill
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .height(40.dp)
                .testTag("language_picker_button")
                .clip(RoundedCornerShape(50.dp))
                .background(state.language.badgeColor)
                .clickable(onClick = onLanguageClick)
                .padding(horizontal = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = stringResource(R.string.cd_language_button),
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = state.language.code.uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        Spacer(Modifier.width(6.dp))

        // Star Counter Pill
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .height(40.dp)
                .testTag("star_counter_pill")
                .clip(RoundedCornerShape(50.dp))
                .background(SunnyYellowSoft)
                .border(1.5.dp, SunnyYellowDeep.copy(alpha = 0.6f), RoundedCornerShape(50.dp))
                .clickable(onClick = onStarsClick)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = stringResource(R.string.cd_star_counter),
                    tint = SunnyYellowDeep,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = state.stars.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF5E4300)
                )
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.EXPLORE -> if (selected) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories
    AppTab.SAVED -> if (selected) Icons.Rounded.CollectionsBookmark else Icons.Outlined.CollectionsBookmark
    AppTab.QUIZ -> if (selected) Icons.Rounded.Extension else Icons.Outlined.Extension
}
