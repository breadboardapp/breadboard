package moe.apex.breadboard.util

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingToolbarColors
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.AndroidUiDispatcher
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.getSystemService
import androidx.core.graphics.ColorUtils
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.apex.breadboard.history.SearchHistoryEntry
import moe.apex.breadboard.navigation.ApiKeysSettings
import moe.apex.breadboard.preferences.Experiment
import moe.apex.breadboard.preferences.ImageSource
import moe.apex.breadboard.preferences.LocalPreferences
import moe.apex.breadboard.prefs
import moe.apex.breadboard.ui.theme.BreadboardTheme
import moe.apex.breadboard.ui.theme.prefTitle


private const val LARGE_CORNER_DP = 20
private const val SMALL_CORNER_DP = 4

/** 24dp spacing */
const val LARGE_SPACER = 24

/** 20dp spacing */
const val MEDIUM_LARGE_SPACER = 20

/** 16dp spacing */
const val SMALL_LARGE_SPACER = 16

/** 18dp spacing */
const val TITLE_SUMMARY_VERTICAL_SPACING = 18

/** 12dp spacing */
const val MEDIUM_SPACER = 12

/** 8dp spacing */
const val SMALL_SPACER = 8

/** 4dp spacing */
const val TINY_SPACER = 4
private const val VERTICAL_DIVIDER_SPACING = 32
const val BOTTOM_APP_BAR_HEIGHT = 80
const val CHIP_SPACING = 12
const val DISABLED_OPACITY = 0.38f
private val CHIP_TOTAL_VERTICAL_PADDING = 16.dp
private val CHIP_TOTAL_HEIGHT = FilterChipDefaults.Height + 16.dp


enum class ListItemPosition(val topSize: Dp, val bottomSize: Dp) {
    TOP(LARGE_CORNER_DP.dp, SMALL_CORNER_DP.dp),
    MIDDLE(SMALL_CORNER_DP.dp, SMALL_CORNER_DP.dp),
    BOTTOM(SMALL_CORNER_DP.dp, LARGE_CORNER_DP.dp),
    SINGLE_ELEMENT(LARGE_CORNER_DP.dp, LARGE_CORNER_DP.dp);

    companion object {
        fun fromIndex(collection: List<Any>, index: Int): ListItemPosition {
            return when {
                collection.size == 1 -> SINGLE_ELEMENT
                index == 0 -> TOP
                index == collection.lastIndex -> BOTTOM
                else -> MIDDLE
            }
        }
    }
}


@Composable
fun animateTopCornerSizeForPosition(position: ListItemPosition): Dp {
    val cornerSize by animateDpAsState(position.topSize)
    return cornerSize
}


@Composable
fun animateBottomCornerSizeForPosition(position: ListItemPosition): Dp {
    val cornerSize by animateDpAsState(position.bottomSize)
    return cornerSize
}


/** Default drop-in navigation icon to be used in top bars.

Includes padding by default to fit Breadboard style. For more control, use the overload with
a `modifier` parameter. **/
@Composable
fun NavigationIcon(navController: NavController?) {
    NavigationIcon(
        modifier = Modifier.padding(horizontal = SMALL_SPACER.dp),
        navController = navController
    )
}


/** A lower level navigation icon that accepts a [modifier] to allow for more flexible behaviour and
appearance. */
@Composable
fun NavigationIcon(
    modifier: Modifier,
    navController: NavController? = null
) {
    val context = LocalContext.current
    if (navController != null) {
        FilledIconButton(
            modifier = modifier,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = IconButtonDefaults.filledIconButtonColors().disabledContainerColor.copy(
                    alpha = 0.065f
                ),
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            onClick = {
                if (navController.previousBackStackEntry != null) {
                    navController.navigateUp()
                } else {
                    (context as Activity).finish()
                }
            }
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back"
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LargeTitleBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior?,
    navController: NavController? = null,
    additionalActions: @Composable RowScope.() -> Unit = { }
) {
    LargeTopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        scrollBehavior = scrollBehavior,
        actions = additionalActions,
        navigationIcon = { NavigationIcon(navController) },
        colors = TopAppBarDefaults.topAppBarColors().copy(
            scrolledContainerColor = BreadboardTheme.colors.titleBar
        ),
        windowInsets = TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Vertical)
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LargeTitleBar(
    title: @Composable () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior?,
    navController: NavController? = null,
    additionalActions: @Composable RowScope.() -> Unit = { }
) {
    LargeTopAppBar(
        title = title,
        scrollBehavior = scrollBehavior,
        actions = additionalActions,
        navigationIcon = { NavigationIcon(navController) },
        colors = TopAppBarDefaults.topAppBarColors().copy(
            scrolledContainerColor = BreadboardTheme.colors.titleBar
        ),
        windowInsets = TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Vertical)
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmallTitleBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    navController: NavController? = null,
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(
        scrolledContainerColor = BreadboardTheme.colors.titleBar
    ),
    additionalActions: @Composable RowScope.() -> Unit = { }
) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        scrollBehavior = scrollBehavior,
        actions = additionalActions,
        colors = colors,
        navigationIcon = { NavigationIcon(navController) },
        windowInsets = TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Vertical)
    )
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FullscreenLoadingSpinner() {
    Row(
        Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        LoadingIndicator()
    }
}


@Composable
fun PaddingValues.withoutVertical(top: Boolean = true, bottom: Boolean = true): PaddingValues {
    val lld = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(lld),
        end = calculateEndPadding(lld),
        top = if (top) 0.dp else calculateTopPadding(),
        bottom = if (bottom) 0.dp else calculateBottomPadding()
    )
}


/** A higher level MainScreenScaffold that provides two preset types of top bars. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenScaffold(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    largeTopBar: Boolean = true,
    addBottomPadding: Boolean = true,
    blur: Boolean = false,
    floatingActionButton: (@Composable () -> Unit)? = null,
    additionalActions: @Composable RowScope.() -> Unit = { },
    content: @Composable (PaddingValues) -> Unit
) {
    MainScreenScaffold(
        topAppBar = {
            if (largeTopBar) {
                LargeTitleBar(title, scrollBehavior, additionalActions = additionalActions)
            } else {
                SmallTitleBar(
                    title,
                    scrollBehavior = scrollBehavior,
                    additionalActions = additionalActions
                )
            }
        },
        addBottomPadding = addBottomPadding,
        blur = blur,
        floatingActionButton = floatingActionButton,
        content = content
    )
}


/** A lower level MainScreenScaffold that allows passing in a custom top bar for more
fine grained control over its behaviour and appearance.

[blur] is not supported on Android 11 or below.*/
@Composable
fun MainScreenScaffold(
    topAppBar: @Composable () -> Unit,
    addBottomPadding: Boolean = true,
    blur: Boolean = false,
    floatingActionButton: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    val isBlurEnabled = rememberIsBlurEnabled()
    val graphicsLayer = rememberGraphicsLayer()

    /* Animating the blur radius gets expensive and performs badly on low end devices.
       Instead, we're going to fade in a "copy" of the content with a pre-applied blur effect.
       It doesn't look as good as animating the radius but it is much better for performance.
       https://developer.android.com/develop/ui/compose/graphics/draw/modifiers#composable-to-bitmap
    */

    Scaffold(
        modifier = if (isBlurEnabled) {
            Modifier.drawWithContent {
                graphicsLayer.record {
                    this@drawWithContent.drawContent()
                }
                drawLayer(graphicsLayer)
            }
        } else Modifier,
        topBar = topAppBar,
        floatingActionButton = {
            floatingActionButton?.let {
                Box(Modifier.offset(y = if (addBottomPadding) -BOTTOM_APP_BAR_HEIGHT.dp else 0.dp)) {
                    it()
                }
            }
        },
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Vertical)
    ) {
        val lld = LocalLayoutDirection.current
        val newPadding = PaddingValues(
            start = it.calculateStartPadding(lld),
            end = it.calculateEndPadding(lld),
            top = it.calculateTopPadding(),
            bottom = if (addBottomPadding) it.calculateBottomPadding() + BOTTOM_APP_BAR_HEIGHT.dp else 0.dp
        )
        content(newPadding)
    }

    AnimatedVisibility(
        visible = blur && isBlurEnabled,
        enter = fadeIn(tween(400)),
        exit = fadeOut(tween(400))
    ) {
        var bitmap: ImageBitmap? by remember { mutableStateOf(null) }

        LaunchedEffect(Unit) {
            bitmap = graphicsLayer.toImageBitmap()
        }

        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(48.dp)
            )
        }
    }
}


@Composable
fun MediumEmphasisCenteredLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth() then modifier
    )
}


@Composable
fun Summary(
    modifier: Modifier = Modifier,
    text: String
) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall,
        modifier = modifier.fillMaxWidth()
    )
}


@Composable
fun TitleSummary(
    modifier: Modifier = Modifier,
    title: String,
    summary: String? = null,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    TitleSummary(
        modifier = modifier,
        title = title,
        summary = summary,
        enabled = enabled,
        leadingIcon = leadingIcon,
        leadingIconSize = 42.dp,
        trailingIcon = trailingIcon,
        onClick = onClick
    )
}


@Composable
fun FeaturedImageTitleSummary(
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    enabled: Boolean = true,
    featuredImage: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    TitleSummary(
        modifier = modifier,
        title = title,
        summary = summary,
        enabled = enabled,
        leadingIcon = featuredImage,
        leadingIconSize = 80.dp,
        trailingIcon = trailingIcon,
        onClick = onClick
    )
}


@Composable
private fun TitleSummary(
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    leadingIconSize: Dp,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    if (title == null && summary == null) {
        throw IllegalArgumentException("Provide at least one of `title` or `summary`.")
    }

    val baseModifier = modifier.heightIn(min = 72.dp)
    val finalModifier = onClick?.let { baseModifier.clickable(enabled) { it() } } ?: baseModifier

    Row(
        modifier = finalModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        leadingIcon?.let {
            Spacer(Modifier.width(SMALL_LARGE_SPACER.dp))
            Box(
                modifier = Modifier
                    .padding(vertical = SMALL_LARGE_SPACER.dp)
                    .size(leadingIconSize)
                    .alpha(if (enabled) 1f else DISABLED_OPACITY),
                contentAlignment = Alignment.Center
            ) {
                it()
            }
        }
        Column(
            // H/V padding are mismatched but this looks more comfortable to me.
            modifier = Modifier
                .weight(1f)
                .padding(
                    horizontal = SMALL_LARGE_SPACER.dp,
                    vertical = TITLE_SUMMARY_VERTICAL_SPACING.dp,
                )
                .alpha(if (enabled) 1f else DISABLED_OPACITY),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            title?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.prefTitle,
                )
            }

            summary?.let {
                Summary(text = it)
            }
        }
        trailingIcon?.let {
            Box(
                modifier = Modifier
                    .padding(end = SMALL_SPACER.dp)
                    .size(42.dp)
                    .alpha(if (enabled) 1f else DISABLED_OPACITY),
                contentAlignment = Alignment.Center
            ) {
                it()
            }
        }
    }
}


@Composable
fun ChevronRight() {
    Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary
    )
}


/** A heading with no horizontal padding */
@Composable
fun BaseHeading(
    modifier: Modifier,
    text: String
) {
    Text(
        modifier = modifier,
        text = text,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleMedium
    )
}


/** A heading with 16dp horizontal padding */
@Composable
fun Heading(modifier: Modifier = Modifier, text: String) {
    BaseHeading(modifier.padding(horizontal = SMALL_LARGE_SPACER.dp), text)
}


/** A heading with 20dp horizontal padding */
@Composable
fun ExpressiveGroupHeading(modifier: Modifier = Modifier, text: String) {
    BaseHeading(modifier.padding(horizontal = MEDIUM_LARGE_SPACER.dp), text)
}


@Composable
fun SmallVerticalSpacer() {
    Spacer(Modifier.height(SMALL_SPACER.dp))
}


/** A vertical spacer with 12dp height. */
@Composable
fun VerticalSpacer() {
    Spacer(Modifier.height(MEDIUM_SPACER.dp))
}


/** A vertical spacer with 20dp height. */
@Composable
fun MediumLargeVerticalSpacer() {
    Spacer(Modifier.height(MEDIUM_LARGE_SPACER.dp))
}


/** A vertical spacer with 24dp height. */
@Composable
fun LargeVerticalSpacer() {
    Spacer(Modifier.height(LARGE_SPACER.dp))
}


/** A vertical spacer with the height of the navigation bar. */
@Composable
fun NavBarHeightVerticalSpacer() {
    Spacer(
        modifier = Modifier.height(
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        )
    )
}


@Composable
fun HorizontallyScrollingChipsWithLabels(
    modifier: Modifier = Modifier,
    labels: List<String>,
    content: List<List<@Composable () -> Unit>>
) {
    if (labels.size != content.size) {
        throw IllegalArgumentException(
            "labels and content lists must be the same size. " +
                    "labels: ${labels.size}, content: ${content.size}"
        )
    }
    if (labels.isEmpty()) return
    val rows = labels.zip(content)

    Surface(
        modifier = modifier,
        shape = largerShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(
                    start = MEDIUM_LARGE_SPACER.dp,
                    top = SMALL_SPACER.dp,
                    bottom = SMALL_SPACER.dp
                )
                .height(CHIP_TOTAL_HEIGHT * labels.size)
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceAround,
                modifier = Modifier.fillMaxHeight(),
            ) {
                for (item in rows) {
                    Text(
                        text = item.first,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp
                    )
                }
            }

            VerticalDivider(
                modifier = Modifier
                    .height(CHIP_TOTAL_HEIGHT * labels.size - CHIP_TOTAL_VERTICAL_PADDING)
                    .padding(start = VERTICAL_DIVIDER_SPACING.dp)
            )

            LazyColumn(
                userScrollEnabled = false,
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                contentPadding = PaddingValues(
                    start = VERTICAL_DIVIDER_SPACING.dp,
                    end = SMALL_LARGE_SPACER.dp
                )
            ) {
                for (item in rows) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(CHIP_SPACING.dp)) {
                            item.second.forEach { it() }
                        }
                    }
                }
            }
        }
    }
}


val filterChipSolidColor: SelectableChipColors
    @Composable
    get() = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    )


fun String.pluralise(count: Int, pluralised: String): String {
    return if (count == 1) this else pluralised
}


suspend fun copyText(
    context: Context,
    clipboard: Clipboard,
    text: String,
    message: String = "Copied to clipboard"
) {
    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(null, text)))
    // Android 13 has its own text copied popup but we'll ignore that for now
    withContext(Dispatchers.Main) {
        showToast(context, message)
    }
}


/** A FilterChip that supports both click and long click actions.
 *  @param modifier The modifier to be applied to the chip.
 *  @param label The composable content to be displayed inside the chip.
 *  @param selected Whether the chip is selected or not.
 *  @param warning Whether the chip is in a warning state. If true, will override `selected`.
 *  @param onLongClick The action to be performed when the chip is long clicked.
 *  @param onClick The action to be performed when the chip is clicked.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CombinedClickableFilterChip(
    modifier: Modifier = Modifier,
    label: @Composable () -> Unit,
    selected: Boolean = true,
    warning: Boolean = false,
    onLongClick: () -> Unit,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    CombinedClickableAction(
        interactionSource = interactionSource,
        onClick = onClick,
        onLongClick = onLongClick
    ) {
        FilterChip(
            onClick = onClick,
            selected = selected && !warning,
            label = label,
            modifier = modifier,
            interactionSource = interactionSource,
            colors = if (!warning) {
                filterChipSolidColor
            } else {
                FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    labelColor = MaterialTheme.colorScheme.onErrorContainer,
                )
            },
            border = null
        )
    }
}


@Composable
private fun SpacePaddedChips(
    desiredPaddingDp: Int = 16,
    content: @Composable () -> Unit
) {
    Spacer(Modifier.width((desiredPaddingDp - CHIP_SPACING).coerceAtLeast(0).dp))
    content()
    Spacer(Modifier.width((desiredPaddingDp - CHIP_SPACING).coerceAtLeast(0).dp))
}


@Composable
fun SearchHistoryListItem(
    item: SearchHistoryEntry,
    onContainerClick: () -> Unit
) {
    /* We share the interactionSource between the result's Surface and the touch-blocking Box.
       This allows the ripple animation to cover the whole thing while simultaneously allowing the
       touch blocker to still work. */
    val interactionSource = remember { MutableInteractionSource() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .weight(1f, true)
                .fillMaxHeight()
                .clip(largerShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current
                ) {
                    onContainerClick()
                }
        ) {
            Column(Modifier.padding(vertical = SMALL_SPACER.dp)) {
                /* We're preventing the chips from consuming touch actions by placing the chips
                   column inside a Box, and then placing an invisible composable of the same
                   size in the same box. This invisible composable sits on top of the column
                   and effectively steals the touches. */
                Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    Column {
                        Row(horizontalArrangement = Arrangement.spacedBy(CHIP_SPACING.dp)) {
                            SpacePaddedChips {
                                for (t in item.tags) {
                                    FilterChip(
                                        onClick = { },
                                        label = { Text(t.value) },
                                        colors = filterChipSolidColor,
                                        border = null,
                                        selected = !t.isExcluded
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(CHIP_SPACING.dp)) {
                            val allowedRatings = availableRatingsForSource(item.source)
                            SpacePaddedChips {
                                for (r in item.ratings) {
                                    if (r !in allowedRatings) continue
                                    FilterChip(
                                        onClick = { },
                                        label = { Text(stringResource(r.label)) },
                                        selected = true
                                    )
                                }
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(
                                interactionSource = interactionSource, // Shared with the main Surface
                                indication = null // The Surface will show the ripple so we don't need one here
                            ) {
                                onContainerClick()
                            }
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .clip(largerShape)
                .clickable { onContainerClick() }
        ) {
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .fillMaxHeight()
                    .clickable { scope.launch { context.prefs.removeSearchHistoryEntry(item) } },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TitledModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden),
    contentWindowInsets: @Composable () -> WindowInsets = {
        BottomSheetDefaults.modalWindowInsets.only(
            WindowInsetsSides.Horizontal
        )
    },
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    LaunchedEffect(Unit) {
        if (sheetState.hasPartiallyExpandedState) {
            sheetState.partialExpand()
        } else {
            sheetState.expand()
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier.windowInsetsPadding(WindowInsets.statusBars),
        sheetState = sheetState,
        contentWindowInsets = contentWindowInsets
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(SMALL_LARGE_SPACER.dp)
        )
        VerticalSpacer()
        content()
    }
}


/** A wrapper around HorizontalFloatingToolbar to keep things consistent.
 *
 *  Something to note is that the layout height of the two toolbars is different depending on
 *  whether or not the FAB is present, even though they look like they should be the same.
 *  The one with FAB has an extra 8dp padding at the default contentPadding.
 *  This wrapper doesn't allow for contentPadding adjustment, so if you are adding padding,
 *  you should probably set it to 8dp less than what you normally would. Weird. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HorizontalFloatingToolbarOptionalFab(
    modifier: Modifier = Modifier,
    colors: FloatingToolbarColors = FloatingToolbarDefaults.standardFloatingToolbarColors(
        toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ),
    floatingActionButton: (@Composable () -> Unit)? = null,
    elevation: Dp = 6.dp, // This is what spec says it's supposed to be
    actions: @Composable RowScope.() -> Unit
) {
    if (floatingActionButton != null) {
        HorizontalFloatingToolbar(
            modifier = modifier,
            colors = colors,
            expanded = true,
            expandedShadowElevation = elevation,
            floatingActionButton = floatingActionButton,
            content = actions
        )
    } else {
        HorizontalFloatingToolbar(
            modifier = modifier,
            colors = colors,
            expanded = true,
            expandedShadowElevation = elevation,
            content = actions
        )
    }
}


@Composable
fun ExpressiveTagEntryContainer(
    modifier: Modifier = Modifier,
    label: String,
    supportingLabel: String? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    position: ListItemPosition,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(
                RoundedCornerShape(
                    animateTopCornerSizeForPosition(position),
                    animateTopCornerSizeForPosition(position),
                    animateBottomCornerSizeForPosition(position),
                    animateBottomCornerSizeForPosition(position)
                )
            )
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick != null) { onClick!!() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        leadingContent?.let {
            Box(
                modifier = Modifier
                    .padding(start = SMALL_LARGE_SPACER.dp)
                    .size(40.dp)
            ) {
                it()
            }
        }
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = SMALL_LARGE_SPACER.dp)
                .weight(1f, true)
        ) {
            Text(
                text = label,
                fontSize = 16.sp,
                lineHeight = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            supportingLabel?.let {
                Text(
                    text = it,
                    fontSize = 12.sp,
                    lineHeight = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailingContent?.let {
            Row(Modifier.padding(end = SMALL_SPACER.dp)) {
                it()
            }
        }
    }
}


/** A higher level expressive container.
This has medium width horizontal padding by default so acts as a drop-in container ideal for
placement in columns and pairs well with the [ExpressiveGroupHeading]. */
@Composable
fun ExpressiveContainer(
    modifier: Modifier = Modifier,
    position: ListItemPosition,
    content: @Composable () -> Unit
) {
    BasicExpressiveContainer(
        modifier = modifier.padding(horizontal = MEDIUM_SPACER.dp),
        position = position,
        content = content
    )
}


/** A lower level expressive container.
This does not add padding by default so allows for more flexible placement. */
@Composable
fun BasicExpressiveContainer(
    modifier: Modifier = Modifier,
    position: ListItemPosition,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(
            topStart = animateTopCornerSizeForPosition(position),
            topEnd = animateTopCornerSizeForPosition(position),
            bottomStart = animateBottomCornerSizeForPosition(position),
            bottomEnd = animateBottomCornerSizeForPosition(position)
        )
    ) {
        content()
    }
}


/** Okay so this shouldn't need to exist.
 *  Ideally we would just use the normal [BasicExpressiveContainer],
 *  but for some reason when the content inside is really long (like hundreds of tags),
 *  it might just completely stop recognising all touch interactions after a certain point.
 *  It seems like something to do with the clipping to shape but I don't know exactly what.
 *
 *  This exists as a workaround for that. Ripple clipping will be broken. */
@Composable
private fun BoxBasedBasicExpressiveContainer(
    modifier: Modifier = Modifier,
    position: ListItemPosition,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(
                    topStart = animateTopCornerSizeForPosition(position),
                    topEnd = animateTopCornerSizeForPosition(position),
                    bottomStart = animateBottomCornerSizeForPosition(position),
                    bottomEnd = animateBottomCornerSizeForPosition(position)
                )
            )
            .semantics(mergeDescendants = false) {
                isTraversalGroup = true
            }
    ) {
        content()
    }
}


interface ExpressiveGroupScope {
    fun item(content: @Composable () -> Unit)
}


class ExpressiveGroupScopeImpl : ExpressiveGroupScope {
    val items = mutableListOf<@Composable () -> Unit>()

    override fun item(content: @Composable () -> Unit) {
        items.add(content)
    }
}


@Composable
fun ExpressiveGroup(
    title: String? = null,
    content: ExpressiveGroupScope.() -> Unit
) {
    val scope = ExpressiveGroupScopeImpl()
    scope.content()

    title?.let {
        ExpressiveGroupHeading(
            modifier = Modifier.padding(bottom = SMALL_SPACER.dp),
            text = title
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        scope.items.forEachIndexed { index, itemContent ->
            ExpressiveContainer(
                position = when {
                    scope.items.size == 1 -> ListItemPosition.SINGLE_ELEMENT
                    index == 0 -> ListItemPosition.TOP
                    index == scope.items.lastIndex -> ListItemPosition.BOTTOM
                    else -> ListItemPosition.MIDDLE
                }
            ) {
                itemContent()
            }
        }
    }
}


@Composable
fun BasicExpressiveGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: ExpressiveGroupScope.() -> Unit
) {
    val scope = ExpressiveGroupScopeImpl()
    scope.content()

    title?.let {
        BaseHeading(
            modifier = modifier.padding(
                start = SMALL_SPACER.dp,
                end = SMALL_SPACER.dp,
                bottom = SMALL_SPACER.dp
            ),
            text = title
        )
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        scope.items.forEachIndexed { index, itemContent ->
            BasicExpressiveContainer(
                position = when {
                    scope.items.size == 1 -> ListItemPosition.SINGLE_ELEMENT
                    index == 0 -> ListItemPosition.TOP
                    index == scope.items.lastIndex -> ListItemPosition.BOTTOM
                    else -> ListItemPosition.MIDDLE
                }
            ) {
                itemContent()
            }
        }
    }
}


/** A reimplementation of [ExpressiveGroup] suitable for use in a [LazyColumn].
 *
 * This assumes the verticalArrangement in the [LazyColumn] is `Arrangement.spacedBy(0.dp)`.
 *
 * This does not add horizontal padding except for the title.
 * You should handle the group's padding in the [LazyColumn]'s `contentPadding`.
 *
 * If you don't want to add space above this group, set [desiredTopPadding] to `null`.
 * Otherwise, set it to the total spacing wanted between groups (usually [LARGE_SPACER] dp).
 *
 * For some reason, the inner container may stop responding to taps after a certain point if the
 * content inside is really long. It's something to do with clipping the shape but I don't know
 * exactly what or why. Set [clip] to `false` if this is likely to happen.
 * Note this will prevent tap ripples from conforming to the shape of the container. */
fun LazyListScope.LazyExpressiveGroup(
    title: String? = null,
    desiredTopPadding: Dp? = LARGE_SPACER.dp,
    clip: Boolean = true,
    content: ExpressiveGroupScope.() -> Unit
) {
    val scope = ExpressiveGroupScopeImpl()
    scope.content()

    if (scope.items.isEmpty()) return

    if (desiredTopPadding != null) {
        item {
            Spacer(Modifier.height(desiredTopPadding))
        }
    }

    title?.let {
        item {
            BaseHeading(
                modifier = Modifier.padding(
                    start = SMALL_SPACER.dp,
                    end = SMALL_SPACER.dp,
                    bottom = SMALL_SPACER.dp
                ),
                text = title
            )
        }
    }

    scope.items.forEachIndexed { index, itemContent ->
        // The small spacing between the containers
        if (index != 0) {
            item {
                Spacer(Modifier.height(2.dp))
            }
        }
        item {
            val position = remember { ListItemPosition.fromIndex(scope.items, index) }

            if (clip) {
                BasicExpressiveContainer(position = position) {
                    itemContent()
                }
            } else {
                BoxBasedBasicExpressiveContainer(position = position) {
                    itemContent()
                }
            }
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CombinedClickableAction(
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Box(contentAlignment = Alignment.Center) {
        content()
        Box(
            modifier = Modifier
                .matchParentSize()
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick,
                    onLongClick = onLongClick
                ),
        )
    }
}


class PullToRefreshController(
    enabled: Boolean,
    val state: PullToRefreshState,
    indicator: @Composable BoxScope.(PullToRefreshController) -> Unit,
    refreshCallback: suspend () -> Unit
) {
    var enabled by mutableStateOf(enabled)
    var indicator by mutableStateOf(indicator)
    internal var refreshCallback by mutableStateOf(refreshCallback)

    /* We are using the main thread because this is the thread that animations must run on.
       In this case it's for showing/hiding the indicator.
       We'll explicitly use the IO thread when doing the callback. */
    private val scope = CoroutineScope(AndroidUiDispatcher.Main)
    var isRefreshing by mutableStateOf(false)
        private set

    private fun startRefreshing(animate: Boolean) {
        if (isRefreshing) return
        if (animate) {
            scope.launch { state.animateToThreshold() }
        }
        isRefreshing = true
    }

    private fun stopRefreshing(animate: Boolean) {
        if (!isRefreshing) return
        if (animate) {
            scope.launch { state.animateToHidden() }
        }
        isRefreshing = false
    }

    fun refresh(animate: Boolean = false) {
        startRefreshing(animate)
        scope.launch(Dispatchers.IO) {
            refreshCallback()
        }.invokeOnCompletion {
            stopRefreshing(animate)
        }
    }
}


@Composable
fun rememberPullToRefreshController(
    state: PullToRefreshState = rememberPullToRefreshState(),
    indicator: @Composable BoxScope.(PullToRefreshController) -> Unit = {
        PullToRefreshControllerDefaults.Indicator(
            modifier = Modifier.align(Alignment.TopCenter),
            controller = it
        )
    },
    enabled: Boolean = true,
    onRefresh: suspend () -> Unit = { }
): PullToRefreshController {
    val controller = remember(state) {
        PullToRefreshController(
            enabled = enabled,
            state = state,
            indicator = indicator,
            refreshCallback = onRefresh
        )
    }

    controller.enabled = enabled
    controller.refreshCallback = onRefresh
    controller.indicator = indicator

    return controller
}


object PullToRefreshControllerDefaults {
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun Indicator(
        modifier: Modifier = Modifier,
        controller: PullToRefreshController,
    ) {
        PullToRefreshDefaults.LoadingIndicator(
            state = controller.state,
            isRefreshing = controller.isRefreshing,
            modifier = modifier
        )
    }
}


/** A button that scrolls image grids back to the top.

Set [animate] to false to scroll immediately without animation. This option is mostly intended
to work around what I can only assume is a Compose bug whereby the scrolling animation is jumpy
when there is a full width item in the grid (like the filter). */
@Composable
fun ScrollToTopArrow(
    scrollableState: ScrollableState,
    animate: Boolean = true,
    enterAnimation: EnterTransition = fadeIn(),
    exitAnimation: ExitTransition = fadeOut(),
    alsoOnClick: (() -> Unit)? = null
) {
    if (scrollableState is LazyStaggeredGridState) {
        ScrollToTopArrow(
            lazyStaggeredGridState = scrollableState,
            animate = animate,
            enterAnimation = enterAnimation,
            exitAnimation = exitAnimation,
            alsoOnClick = alsoOnClick
        )
    } else if (scrollableState is LazyGridState) {
        ScrollToTopArrow(
            lazyGridState = scrollableState,
            animate = animate,
            enterAnimation = enterAnimation,
            exitAnimation = exitAnimation,
            alsoOnClick = alsoOnClick
        )
    } else {
        throw NotImplementedError("Not implemented for non-grid scroll states.")
    }
}


@Composable
private fun ScrollToTopArrow(
    lazyGridState: LazyGridState,
    animate: Boolean = true,
    enterAnimation: EnterTransition = fadeIn(),
    exitAnimation: ExitTransition = fadeOut(),
    alsoOnClick: (() -> Unit)? = null
) {
    val isScrolledPastFirst by remember(lazyGridState) {
        derivedStateOf { lazyGridState.firstVisibleItemIndex != 0 }
    }

    ScrollToTopArrow(
        visible = isScrolledPastFirst,
        enterAnimation = enterAnimation,
        exitAnimation = exitAnimation,
        onScrollToTop = {
            if (animate) {
                lazyGridState.animateScrollToItem(0)
            } else {
                lazyGridState.scrollToItem(0)
            }
        },
        onClick = alsoOnClick
    )
}


@Composable
private fun ScrollToTopArrow(
    lazyStaggeredGridState: LazyStaggeredGridState,
    animate: Boolean = true,
    enterAnimation: EnterTransition = fadeIn(),
    exitAnimation: ExitTransition = fadeOut(),
    alsoOnClick: (() -> Unit)? = null
) {
    val isScrolledPastFirst by remember(lazyStaggeredGridState) {
        derivedStateOf { lazyStaggeredGridState.firstVisibleItemIndex != 0 }
    }

    ScrollToTopArrow(
        visible = isScrolledPastFirst,
        enterAnimation = enterAnimation,
        exitAnimation = exitAnimation,
        onScrollToTop = {
            if (animate) {
                lazyStaggeredGridState.animateScrollToItem(0)
            } else {
                lazyStaggeredGridState.scrollToItem(0)
            }
        },
        onClick = alsoOnClick
    )
}


@Composable
private fun ScrollToTopArrow(
    visible: Boolean,
    enterAnimation: EnterTransition = fadeIn(),
    exitAnimation: ExitTransition = fadeOut(),
    onScrollToTop: suspend () -> Unit,
    onClick: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()

    AnimatedVisibility(
        enter = enterAnimation,
        exit = exitAnimation,
        visible = visible
    ) {
        IconButton(
            onClick = {
                scope.launch {
                    onScrollToTop()
                }
                onClick?.invoke()
            }
        ) {
            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Scroll to top")
        }
    }
}


// Sometimes it's okay to break spec :3
/** An button intended to be used inside a list (of buttons).
 *
 *  @param label The composable content to be displayed inside the button.
 *  @param icon An optional icon to display before the label.
 *  @param modifier The modifier to be applied to the button.
 *  @param enabled Whether or not the button is enabled.
 *  @param colors The colors to be used for the button. If null, the default light colours will be used.
 *  @param position The position of the button in the list, used to determine its shape.
 *  @param horizontalArrangement The horizontal arrangement of the button's content. If [icon] is null, defaults to [Arrangement.Center], otherwise defaults to [Arrangement.Start].
 *  @param onClick The action to be performed when the button is clicked.
 */
@Composable
fun ButtonListItem(
    label: @Composable () -> Unit,
    icon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    position: ListItemPosition,
    horizontalArrangement: Arrangement.Horizontal = if (icon == null) Arrangement.Center else Arrangement.Start,
    onClick: () -> Unit,
) {
    /* We're going to use the system colours but always the light variants.
       Android's permission dialogs used to do this until they made them subjectively worse.
       https://www.androidauthority.com/android-16-permissions-dialog-redesign-3573255/ */
    BreadboardTheme(darkTheme = false) {
        val colors = colors ?: ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
        Surface(
            onClick = onClick,
            modifier = modifier.then(
                Modifier.alpha(if (enabled) 1f else DISABLED_OPACITY)
            ),
            enabled = enabled,
            color = colors.containerColor,
            contentColor = colors.contentColor,
            shape = RoundedCornerShape(
                topStart = animateTopCornerSizeForPosition(position),
                topEnd = animateTopCornerSizeForPosition(position),
                bottomStart = animateBottomCornerSizeForPosition(position),
                bottomEnd = animateBottomCornerSizeForPosition(position)
            )
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .padding(horizontal = MEDIUM_LARGE_SPACER.dp, vertical = SMALL_SPACER.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = horizontalArrangement
            ) {
                icon?.let {
                    it()
                    Spacer(Modifier.width(SMALL_LARGE_SPACER.dp))
                }

                label()
            }
        }
    }
}


/** An button intended to be used inside a list (of buttons).
 *
 *  @param label The text to be displayed inside the button.
 *  @param icon An optional icon to display before the label.
 *  @param modifier The modifier to be applied to the button.
 *  @param enabled Whether or not the button is enabled.
 *  @param colors The colors to be used for the button. If null, the default light colours will be used.
 *  @param position The position of the button in the list, used to determine its shape.
 *  @param horizontalArrangement The horizontal arrangement of the button's label. If [icon] is null, defaults to [Arrangement.Center], otherwise defaults to [Arrangement.Start].
 *  @param onClick The action to be performed when the button is clicked.
 */
@Composable
fun ButtonListItem(
    label: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    position: ListItemPosition,
    horizontalArrangement: Arrangement.Horizontal = if (icon == null) Arrangement.Center else Arrangement.Start,
    onClick: () -> Unit,
) {
    ButtonListItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
        },
        icon = icon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        position = position,
        horizontalArrangement = horizontalArrangement,
        onClick = onClick
    )
}


// Values taken from expressive motion scheme default spatial spec
fun <T> bouncyAnimationSpec(): FiniteAnimationSpec<T> = spring(
    dampingRatio = 0.8f,
    stiffness = 380f,
)


@Composable
fun rememberIsBlurEnabled(): Boolean {
    val prefs = LocalPreferences.current
    val context = LocalContext.current
    val powerManager = context.getSystemService<PowerManager>()!!
    // TODO: Maybe also check if the Window-level blurs developer option is enabled?
    return remember(powerManager.isPowerSaveMode) {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && prefs.isExperimentEnabled(Experiment.IMMERSIVE_UI_EFFECTS)
                && !powerManager.isPowerSaveMode
    }
}


@Composable
fun WideLinearWavyProgressIndicator(modifier: Modifier = Modifier) {
    LinearWavyProgressIndicator(
        modifier = modifier,
        amplitude = 0.6f,
        wavelength = 40.dp,
    )
}


@Composable
fun ExpressivePromptWithActions(
    modifier: Modifier = Modifier,
    title: String,
    summary: String? = null,
    actions: @Composable RowScope.() -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MEDIUM_SPACER.dp)
    ) {
        ExpressiveContainer(position = ListItemPosition.SINGLE_ELEMENT) {
            TitleSummary(
                title = title,
                summary = summary,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(MEDIUM_SPACER.dp)) {
            actions()
        }
    }
}


@Composable
fun ApiKeyPrompt(
    title: String,
    summary: String,
    modifier: Modifier = Modifier,
    beforeActions: (@Composable RowScope.() -> Unit)? = null,
    onSettingsClick: () -> Unit
) {
    ExpressivePromptWithActions(
        modifier = modifier,
        title = title,
        summary = summary
    ) {
        beforeActions?.invoke(this)

        Button(
            onClick = onSettingsClick,
            shapes = ButtonDefaults.shapes()
        ) {
            Text("API key settings")
        }
    }
}


@Composable
fun ApiKeyRequiredPrompt(
    modifier: Modifier = Modifier,
    source: ImageSource,
    navController: NavController,
    beforeActions: (@Composable RowScope.() -> Unit)? = null
) {
    ApiKeyPrompt(
        title = "API key needed",
        summary = "To use ${stringResource(source.label)}, you must first set an API key.\n" +
                "Alternatively, choose a different source.",
        modifier = modifier,
        beforeActions = beforeActions
    ) {
        navController.navigate(ApiKeysSettings)
    }
}


@Composable
fun AiWarning(
    modifier: Modifier = Modifier,
    text: String
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            MEDIUM_SPACER.dp,
            Alignment.CenterHorizontally
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            imageVector = Icons.Outlined.Info,
            contentDescription = null
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


fun generateColours(
    darkTheme: Boolean,
    seed: Any
): Pair<Color, Color> {
    // Generate a base hue from on the seed.
    val seed = seed.hashCode()
    val hue = (seed and Integer.MAX_VALUE).rem(360).toFloat()

    /* We're going for light backgrounds with a darker inner icon.
       The specific saturation and lightness depend on darkTheme. */
    val (bgSat, bgLight) = if (darkTheme) {
        0.42f to 0.70f
    } else {
        0.65f to 0.87f
    }

    val (iconSat, iconLight) = if (darkTheme) {
        0.60f to 0.20f
    } else {
        0.65f to 0.27f
    }

    val bgInt = ColorUtils.HSLToColor(floatArrayOf(hue, bgSat, bgLight))
    val iconInt = ColorUtils.HSLToColor(floatArrayOf(hue, iconSat, iconLight))

    val bgColour = Color(bgInt)
    val iconTint = Color(iconInt)

    return bgColour to iconTint
}


val bottomAppBarAndNavBarHeight: Dp
    @Composable
    get() = BOTTOM_APP_BAR_HEIGHT.dp + navBarHeight

val navBarHeight: Dp
    @Composable
    get() = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

val largerShapeCornerSize = LARGE_CORNER_DP.dp
val largerShape = RoundedCornerShape(largerShapeCornerSize)
