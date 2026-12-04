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
import moe.apex.breadboard.image.ImageBoardRequirement
import moe.apex.breadboard.navigation.ApiKeysSettings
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
fun GeneralSettingsScreen(navController: NavHostController) {
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)
    val viewModel = getGlobalViewModel()
    val scope = rememberCoroutineScope()

    var showAgeVerificationDialog by remember { mutableStateOf(false) }

    val preferencesRepository = LocalContext.current.prefs
    val currentSettings = LocalPreferences.current

    if (showAgeVerificationDialog) {
        AgeVerification.AgeVerifyDialog(
            onDismissRequest = { showAgeVerificationDialog = false },
            onAgeVerified = { showAgeVerificationDialog = false }
        )
    }

    MainScreenScaffold(
        topAppBar = {
            LargeTitleBar(
                title = stringResource(R.string.settings_general_title),
                scrollBehavior = scrollBehavior,
                navController = navController
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(MEDIUM_SPACER.dp)
        ) {
            LazyExpressiveGroup(desiredTopPadding = null) {
                item {
                    EnumPref(
                        title = stringResource(R.string.settings_general_content_source_title),
                        summary = stringResource(currentSettings.imageSource.label),
                        enumItems = ImageSource.entries,
                        selectedItem = currentSettings.imageSource,
                        onSelection = {
                            if (it == ImageSource.R34 && !AgeVerification.hasVerifiedAge(
                                    currentSettings
                                )
                            ) {
                                showAgeVerificationDialog = true
                                return@EnumPref
                            }
                            scope.launch {
                                preferencesRepository.updatePref(
                                    PreferenceKeys.IMAGE_SOURCE,
                                    it
                                )
                            }
                            viewModel.clearTagSuggestions()
                        }
                    )
                }
                item {
                    val authType = currentSettings.imageSource.imageBoard.apiKeyRequirement
                    val summary = when (authType) {
                        ImageBoardRequirement.REQUIRED -> R.string.settings_general_manage_api_keys_summary_required
                        ImageBoardRequirement.RECOMMENDED -> R.string.settings_general_manage_api_keys_summary_recommended
                        ImageBoardRequirement.NOT_NEEDED -> R.string.settings_general_manage_api_keys_summary_not_required
                    }
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.settings_general_manage_api_keys_title),
                        summary = stringResource(
                            summary,
                            stringResource(currentSettings.imageSource.label)
                        ),
                        trailingIcon = { ChevronRight() }
                    ) {
                        navController.navigate(ApiKeysSettings)
                    }
                }
                item {
                    SwitchPref(
                        checked = currentSettings.saveSearchHistory,
                        title = stringResource(R.string.settings_general_save_search_history_title),
                        summary = stringResource(R.string.settings_general_save_search_history_summary)
                    ) {
                        scope.launch {
                            if (!it) preferencesRepository.clearSearchHistory()
                            preferencesRepository.updatePref(
                                key = PreferenceKeys.SAVE_SEARCH_HISTORY,
                                to = it
                            )
                        }
                    }
                }
                item {
                    SwitchPref(
                        checked = currentSettings.useFixedLinks,
                        title = stringResource(R.string.settings_general_share_embeddable_links_title),
                        summary = stringResource(R.string.settings_general_share_embeddable_links_summary),
                        infoText = stringResource(R.string.settings_general_share_embeddable_links_info)
                    ) {
                        scope.launch {
                            preferencesRepository.updatePref(
                                PreferenceKeys.USE_FIXED_LINKS,
                                it
                            )
                        }
                    }
                }
            }
        }
    }
}
