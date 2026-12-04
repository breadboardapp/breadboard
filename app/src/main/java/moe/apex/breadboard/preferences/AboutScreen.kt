package moe.apex.breadboard.preferences

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes.Companion.Cookie9Sided
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import kotlinx.coroutines.delay
import moe.apex.breadboard.BuildConfig
import moe.apex.breadboard.R
import moe.apex.breadboard.navigation.LibrariesSettings
import moe.apex.breadboard.util.ChevronRight
import moe.apex.breadboard.util.LargeTitleBar
import moe.apex.breadboard.util.LazyExpressiveGroup
import moe.apex.breadboard.util.MEDIUM_SPACER
import moe.apex.breadboard.util.MainScreenScaffold
import moe.apex.breadboard.util.SMALL_SPACER
import moe.apex.breadboard.util.SmallVerticalSpacer
import moe.apex.breadboard.util.TitleSummary
import moe.apex.breadboard.util.WhatsNewState
import moe.apex.breadboard.util.openUrl
import moe.apex.breadboard.util.releasePlatform


private data class GitHubUser(
    val name: String,
    private val urlSlug: String
) {
    val url = "https://github.com/$urlSlug"
    val avatarUrl = "$url.png"
}


private val apex2504 = GitHubUser("apex2504", "apex2504")
private val devoxin = GitHubUser("devoxin", "devoxin")


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutScreen(navController: NavHostController) {
    val context = LocalContext.current
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)

    MainScreenScaffold(
        topAppBar = {
            LargeTitleBar(
                title = stringResource(R.string.settings_about_title),
                scrollBehavior = scrollBehavior,
                navController = navController
            )
        }
    ) {
        var easterEggCounter by remember { mutableIntStateOf(0) }

        LaunchedEffect(Unit) {
            while (true) {
                delay(timeMillis = 1000)
                if (easterEggCounter != 0) {
                    easterEggCounter--
                }
            }
        }

        val appNameLabel = stringResource(R.string.app_name)
        val maintainerLabel = stringResource(R.string.settings_about_maintainer_title)
        val originalConceptLabel = stringResource(R.string.settings_about_original_concept_title)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(MEDIUM_SPACER.dp)
        ) {
            item {
                var isMonochrome by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    /* The mismatch between box size and required image size is just a simple way of
                       zooming the image so the icon isn't so small. */
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(Cookie9Sided.toShape())
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                if (easterEggCounter == 5) {
                                    openUrl(
                                        context,
                                        "https://www.youtube.com/watch?v=3ZeHmdJnny4"
                                    ) // 🐟
                                    easterEggCounter = 0
                                } else {
                                    easterEggCounter++
                                    isMonochrome = !isMonochrome
                                }
                            }
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(
                                    if (isMonochrome) R.mipmap.ic_launcher_monochrome
                                    else R.mipmap.ic_launcher_foreground
                                )
                                .crossfade(true)
                                .build(),
                            contentDescription = stringResource(R.string.settings_about_app_icon_title),
                            colorFilter = if (isMonochrome) ColorFilter.tint(MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .requiredSize(112.dp)
                                .offset(y = (-2).dp),
                        )
                    }

                    SmallVerticalSpacer()

                    Text(
                        text = appNameLabel,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(SMALL_SPACER.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${BuildConfig.VERSION_NAME} (${releasePlatform.displayName})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = buildAnnotatedString {
                                withLink(
                                    LinkAnnotation.Clickable(
                                        tag = stringResource(R.string.settings_about_whats_new_title),
                                        styles = TextLinkStyles(
                                            style = SpanStyle(
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        )
                                    ) {
                                        WhatsNewState.show()
                                    }
                                ) {
                                    append(stringResource(R.string.settings_about_whats_new_title))
                                }
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            LazyExpressiveGroup(maintainerLabel) {
                item {
                    GitHubUserContainer(apex2504)
                }
            }

            LazyExpressiveGroup(originalConceptLabel) {
                item {
                    GitHubUserContainer(devoxin)
                }
            }

            LazyExpressiveGroup(appNameLabel) {
                item {
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = "GitHub",
                        summary = stringResource(R.string.settings_about_github_summary)
                    ) { openUrl(context, "https://github.com/breadboardapp/breadboard") }
                }
                item {
                    TitleSummary(
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.settings_libraries_title),
                        summary = stringResource(R.string.settings_libraries_summary),
                        trailingIcon = { ChevronRight() }
                    ) { navController.navigate(LibrariesSettings) }
                }
            }
        }
    }
}


@Composable
private fun GitHubUserContainer(user: GitHubUser) {
    val context = LocalContext.current

    TitleSummary(
        modifier = Modifier.fillMaxWidth(),
        title = user.name,
        summary = user.url,
        leadingIcon = {
            AsyncImage(
                model = user.avatarUrl,
                contentDescription = stringResource(R.string.settings_about_avatar_title),
                modifier = Modifier.clip(CircleShape)
            )
        },
        onClick = { openUrl(context, user.url) }
    )
}
