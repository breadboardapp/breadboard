package moe.apex.breadboard.preferences

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import moe.apex.breadboard.R
import moe.apex.breadboard.navigation.BlockedTagsSettings
import moe.apex.breadboard.navigation.RecommendationsSettings
import moe.apex.breadboard.prefs
import moe.apex.breadboard.util.AgeVerification
import moe.apex.breadboard.util.ChevronRight
import moe.apex.breadboard.util.LargeTitleBar
import moe.apex.breadboard.util.LazyExpressiveGroup
import moe.apex.breadboard.util.MEDIUM_SPACER
import moe.apex.breadboard.util.MainScreenScaffold
import moe.apex.breadboard.util.TitleSummary
import moe.apex.breadboard.viewmodel.getGlobalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentSettingsScreen(navController: NavHostController) {
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)
    val viewModel = getGlobalViewModel()
    val scope = rememberCoroutineScope()
    val preferencesRepository = LocalContext.current.prefs
    val currentSettings = LocalPreferences.current

    var showAgeVerificationDialog by remember { mutableStateOf(false) }

    if (showAgeVerificationDialog) {
        AgeVerification.AgeVerifyDialog(
            onDismissRequest = { showAgeVerificationDialog = false },
            onAgeVerified = { showAgeVerificationDialog = false }
        )
    }

    MainScreenScaffold(
        topAppBar = {
            LargeTitleBar(
                title = stringResource(R.string.settings_content_title),
                scrollBehavior = scrollBehavior,
                navController = navController
            )
        }
    ) {
        val filteringTitle = stringResource(R.string.settings_content_filtering_title)
        val advancedTitle = stringResource(R.string.settings_content_advanced_title)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(MEDIUM_SPACER.dp),
        ) {
            LazyExpressiveGroup(desiredTopPadding = null) {
                item {
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.settings_content_manage_recommendations_title),
                        summary = stringResource(R.string.settings_content_manage_recommendations_summary),
                        trailingIcon = { ChevronRight() }
                    ) {
                        navController.navigate(RecommendationsSettings)
                    }
                }
                item {
                    EnumPref(
                        title = stringResource(R.string.settings_content_autoplay_title),
                        summary = stringResource(currentSettings.autoplayVideos.label),
                        infoText = stringResource(R.string.settings_content_autoplay_info),
                        enumItems = AutoplayVideosMode.entries,
                        selectedItem = currentSettings.autoplayVideos,
                        onSelection = {
                            scope.launch {
                                preferencesRepository.updatePref(
                                    PreferenceKeys.AUTOPLAY_VIDEOS,
                                    it
                                )
                            }
                        }
                    )
                }
            }

            LazyExpressiveGroup(filteringTitle) {
                item {
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.settings_content_manage_blocked_tags_title),
                        summary = stringResource(R.string.settings_content_manage_blocked_tags_summary),
                        trailingIcon = { ChevronRight() }
                    ) {
                        navController.navigate(BlockedTagsSettings)
                    }
                }
                item {
                    SwitchPref(
                        checked = currentSettings.excludeAi,
                        title = stringResource(R.string.settings_content_hide_ai_generated_images_title),
                        summary = stringResource(R.string.settings_content_hide_ai_generated_images_summary)
                    ) {
                        scope.launch {
                            preferencesRepository.updatePref(
                                PreferenceKeys.EXCLUDE_AI,
                                it
                            )
                        }
                        viewModel.resetProviders()
                    }
                }
            }

            LazyExpressiveGroup("SauceNAO") {
                item {
                    SwitchPref(
                        checked = currentSettings.saucenaoAllowNsfw,
                        title = stringResource(R.string.settings_content_show_all_title),
                        summary = stringResource(R.string.settings_content_show_all_summary)
                    ) {
                        if (!AgeVerification.hasVerifiedAge(currentSettings)) {
                            showAgeVerificationDialog = true
                        } else {
                            scope.launch {
                                preferencesRepository.updatePref(
                                    PreferenceKeys.SAUCENAO_ALLOW_NSFW,
                                    it
                                )
                            }
                        }
                    }
                }
            }

            LazyExpressiveGroup(advancedTitle) {
                item {
                    SwitchPref(
                        checked = currentSettings.filterRatingsLocally,
                        title = stringResource(R.string.settings_content_filter_locally_title),
                        summary = stringResource(R.string.settings_content_filter_locally_summary),
                        infoText = stringResource(R.string.settings_content_filter_locally_info)
                    ) {
                        scope.launch {
                            preferencesRepository.updatePref(
                                PreferenceKeys.FILTER_RATINGS_LOCALLY,
                                it
                            )
                        }
                    }
                }
                item {
                    SwitchPref(
                        checked = currentSettings.profilesForAllTags,
                        title = stringResource(R.string.settings_content_view_profile_for_general_tags_title),
                        summary = stringResource(R.string.settings_content_view_profile_for_general_tags_summary),
                        infoText = stringResource(R.string.settings_content_view_profile_for_general_tags_info)
                    ) {
                        scope.launch {
                            preferencesRepository.updatePref(
                                PreferenceKeys.PROFILES_FOR_ALL_TAGS,
                                it
                            )
                        }
                    }
                }
            }
        }
    }
}
