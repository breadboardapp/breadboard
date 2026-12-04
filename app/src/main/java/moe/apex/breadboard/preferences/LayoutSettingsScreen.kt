package moe.apex.breadboard.preferences

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import moe.apex.breadboard.R
import moe.apex.breadboard.prefs
import moe.apex.breadboard.ui.theme.doesSystemSupportDarkTheme
import moe.apex.breadboard.util.LargeTitleBar
import moe.apex.breadboard.util.LazyExpressiveGroup
import moe.apex.breadboard.util.MEDIUM_SPACER
import moe.apex.breadboard.util.MainScreenScaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayoutSettingsScreen(navController: NavHostController) {
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)
    val scope = rememberCoroutineScope()
    val preferencesRepository = LocalContext.current.prefs
    val currentSettings = LocalPreferences.current

    MainScreenScaffold(
        topAppBar = {
            LargeTitleBar(
                title = stringResource(R.string.settings_appearance_title),
                scrollBehavior = scrollBehavior,
                navController = navController
            )
        }
    ) {
        val appearanceAndLayoutLabel =
            stringResource(R.string.settings_appearance_appearance_and_layout_title)
        val behaviourLabel =
            stringResource(R.string.settings_appearance_behaviour_title)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(MEDIUM_SPACER.dp),
        ) {
            LazyExpressiveGroup(
                title = appearanceAndLayoutLabel,
                desiredTopPadding = null
            ) {
                item {
                    EnumPref(
                        title = stringResource(R.string.settings_appearance_dark_theme_title),
                        summary = stringResource(currentSettings.darkTheme.label),
                        enumItems = DarkTheme.entries.filter { entry ->
                            // Hide the auto option if system dark theme is not supported
                            !(entry == DarkTheme.AUTO && !doesSystemSupportDarkTheme())
                        },
                        selectedItem = currentSettings.darkTheme,
                        onSelection = {
                            scope.launch {
                                preferencesRepository.updatePref(
                                    PreferenceKeys.DARK_THEME,
                                    it
                                )
                            }
                        }
                    )
                }
                item {
                    ReorderablePref(
                        title = stringResource(R.string.settings_appearance_reorder_image_actions_title),
                        dialogTitle = stringResource(R.string.settings_appearance_reorder_image_actions_dialog_title),
                        summary = stringResource(R.string.settings_appearance_reorder_image_actions_summary),
                        items = currentSettings.imageViewerActions
                    ) {
                        scope.launch {
                            preferencesRepository.updateEnumList(
                                PreferenceKeys.IMAGE_VIEWER_ACTION_ORDER,
                                it
                            )
                        }
                    }
                }
                item {
                    SwitchPref(
                        checked = currentSettings.useStaggeredGrid,
                        title = stringResource(R.string.settings_appearance_staggered_grid_title),
                        summary = stringResource(R.string.settings_appearance_staggered_grid_summary)
                    ) {
                        scope.launch {
                            preferencesRepository.updatePref(
                                PreferenceKeys.USE_STAGGERED_GRID,
                                it
                            )
                        }
                    }
                }
                item {
                    SwitchPref(
                        checked = currentSettings.unifiedInfoSheet,
                        title = stringResource(R.string.settings_appearance_classic_info_sheet_title),
                        summary = stringResource(R.string.settings_appearance_classic_info_sheet_summary)
                    ) {
                        scope.launch {
                            preferencesRepository.updatePref(
                                PreferenceKeys.UNIFIED_INFO_SHEET,
                                it
                            )
                        }
                    }
                }
                item {
                    SwitchPref(
                        checked = currentSettings.showResultsCount,
                        title = stringResource(R.string.settings_appearance_show_search_result_count_title),
                        summary = stringResource(R.string.settings_appearance_show_search_result_count_summary)
                    ) {
                        scope.launch {
                            preferencesRepository.updatePref(
                                PreferenceKeys.SHOW_RESULTS_COUNT,
                                it
                            )
                        }
                    }
                }
            }

            LazyExpressiveGroup(behaviourLabel) {
                item {
                    EnumPref(
                        title = stringResource(R.string.settings_appearance_start_page_title),
                        summary = stringResource(currentSettings.defaultStartDestination.label),
                        enumItems = StartDestination.entries,
                        selectedItem = currentSettings.defaultStartDestination,
                    ) {
                        scope.launch {
                            preferencesRepository.updatePref(
                                PreferenceKeys.DEFAULT_START_DESTINATION,
                                it
                            )
                        }
                    }
                }
                /* It's an enum so EnumPref would be the "correct" implementation,
                   but I think this is a better UX as there are currently only two options. */
                item {
                    SwitchPref(
                        checked = currentSettings.defaultBrowseTab == BrowseTab.FOLLOWING,
                        title = stringResource(R.string.settings_appearance_prefer_following_tab_title),
                        summary = stringResource(R.string.settings_appearance_prefer_following_tab_summary),
                    ) { following ->
                        scope.launch {
                            preferencesRepository.updatePref(
                                PreferenceKeys.DEFAULT_BROWSE_TAB,
                                if (following) BrowseTab.FOLLOWING else BrowseTab.FOR_YOU
                            )
                        }
                    }
                }
                item {
                    EnumPref(
                        title = stringResource(R.string.settings_appearance_hide_app_content_title),
                        summary = stringResource(currentSettings.flagSecureMode.label),
                        enumItems = FlagSecureMode.entries,
                        selectedItem = currentSettings.flagSecureMode
                    ) {
                        scope.launch {
                            preferencesRepository.updatePref(
                                PreferenceKeys.FLAG_SECURE_MODE,
                                it
                            )
                        }
                    }
                }
            }
        }
    }
}
