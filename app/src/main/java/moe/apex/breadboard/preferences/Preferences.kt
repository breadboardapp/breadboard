package moe.apex.breadboard.preferences

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import moe.apex.breadboard.R
import moe.apex.breadboard.navigation.AboutSettings
import moe.apex.breadboard.navigation.ApiKeysSettings
import moe.apex.breadboard.navigation.ContentSettings
import moe.apex.breadboard.navigation.DataSettings
import moe.apex.breadboard.navigation.ExperimentalSettings
import moe.apex.breadboard.navigation.GeneralSettings
import moe.apex.breadboard.navigation.LayoutSettings
import moe.apex.breadboard.ui.theme.shouldUseDarkTheme
import moe.apex.breadboard.util.ChevronRight
import moe.apex.breadboard.util.LazyExpressiveGroup
import moe.apex.breadboard.util.MEDIUM_SPACER
import moe.apex.breadboard.util.MainScreenScaffold
import moe.apex.breadboard.util.TitleSummary
import moe.apex.breadboard.util.generateColours


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferencesScreen(navController: NavHostController) {
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)

    MainScreenScaffold(
        title = "Settings",
        scrollBehavior = scrollBehavior,
        additionalActions = {
            var isDropdownVisible by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { isDropdownVisible = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.action_more)
                    )
                }
                DropdownMenu(
                    expanded = isDropdownVisible,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.medium,
                    onDismissRequest = { isDropdownVisible = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Experimental features") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = "Experimental features"
                            )
                        },
                        onClick = {
                            isDropdownVisible = false
                            navController.navigate(ExperimentalSettings)
                        }
                    )
                }
            }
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
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.settings_general_title),
                        summary = stringResource(R.string.settings_general_summary),
                        leadingIcon = {
                            ContainedIcon(imageVector = Icons.Rounded.Settings, label = "General")
                        },
                        trailingIcon = { ChevronRight() }
                    ) {
                        navController.navigate(GeneralSettings)
                    }
                }
                item {
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.settings_api_keys_title),
                        summary = stringResource(R.string.settings_api_keys_summary),
                        leadingIcon = {
                            ContainedIcon(imageVector = Icons.Rounded.Key, label = "API keys")
                        },
                        trailingIcon = { ChevronRight() }
                    ) {
                        navController.navigate(ApiKeysSettings)
                    }
                }
                item {
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.settings_content_title),
                        summary = stringResource(R.string.settings_content_summary),
                        leadingIcon = {
                            ContainedIcon(imageVector = Icons.Rounded.Visibility, label = "Content")
                        },
                        trailingIcon = { ChevronRight() }
                    ) {
                        navController.navigate(ContentSettings)
                    }
                }
                item {
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.settings_appearance_title),
                        summary = stringResource(R.string.settings_appearance_summary),
                        leadingIcon = {
                            // Keeping the original label here for colour reasons
                            ContainedIcon(
                                imageVector = Icons.Rounded.Dashboard,
                                label = "Behaviour and layout"
                            )
                        },
                        trailingIcon = { ChevronRight() }
                    ) {
                        navController.navigate(LayoutSettings)
                    }
                }
                item {
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.settings_data_and_storage_title),
                        summary = stringResource(R.string.settings_data_and_storage_summary),
                        leadingIcon = {
                            ContainedIcon(
                                imageVector = Icons.Rounded.Storage,
                                label = "Data and storage"
                            )
                        },
                        trailingIcon = { ChevronRight() }
                    ) {
                        navController.navigate(DataSettings)
                    }
                }
                item {
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.settings_about_title),
                        summary = stringResource(R.string.settings_about_summary),
                        leadingIcon = {
                            ContainedIcon(imageVector = Icons.Rounded.Info, label = "About")
                        },
                        trailingIcon = { ChevronRight() }
                    ) {
                        navController.navigate(AboutSettings)
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ContainedIcon(
    label: String,
    imageVector: ImageVector
) {
    val darkTheme = shouldUseDarkTheme()
    val colourPair = remember(label) {
        generateColours(darkTheme, label)
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(colourPair.first)
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = colourPair.second
        )
    }
}
