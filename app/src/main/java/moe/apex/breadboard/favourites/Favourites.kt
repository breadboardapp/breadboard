package moe.apex.breadboard.favourites

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import moe.apex.breadboard.detailview.FlexibleImageGrid
import moe.apex.breadboard.detailview.FlexibleImageGridDefaults
import moe.apex.breadboard.image.ImageRating
import moe.apex.breadboard.largeimageview.OffsetBasedLargeImageView
import moe.apex.breadboard.preferences.Experiment
import moe.apex.breadboard.preferences.ImageSource
import moe.apex.breadboard.preferences.LocalPreferences
import moe.apex.breadboard.preferences.PreferenceKeys
import moe.apex.breadboard.prefs
import moe.apex.breadboard.util.HorizontallyScrollingChipsWithLabels
import moe.apex.breadboard.util.MainScreenScaffold
import moe.apex.breadboard.util.SMALL_LARGE_SPACER
import moe.apex.breadboard.util.ScrollToTopArrow
import moe.apex.breadboard.util.TINY_SPACER
import moe.apex.breadboard.util.bottomAppBarAndNavBarHeight
import moe.apex.breadboard.util.filterChipSolidColor
import moe.apex.breadboard.util.onScroll
import moe.apex.breadboard.util.refreshImageMetadata
import moe.apex.breadboard.viewmodel.FavouritesViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesPage(
    navController: NavController,
    viewModel: FavouritesViewModel = viewModel(),
    navBarVisibilityCallback: (Boolean) -> Unit = { }
) {
    val context = LocalContext.current
    val prefs = LocalPreferences.current
    val preferencesRepository = LocalContext.current.prefs
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)
    var isImageCarouselVisible by remember { mutableStateOf(false) }
    var selectedImageIndex by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    val blur = prefs.isExperimentEnabled(Experiment.IMMERSIVE_UI_EFFECTS)

    val images = prefs.favouriteImages.reversed().filter {
        it.imageSource in prefs.favouritesFilter
                &&
                if (it.metadata?.rating == null) ImageRating.UNKNOWN in prefs.favouritesRatingsFilter
                else it.metadata.rating in prefs.favouritesRatingsFilter
    }

    val state = if (prefs.useStaggeredGrid) {
        viewModel.staggeredGridState
    } else {
        viewModel.uniformGridState
    }

    val chips = mutableListOf<List<@Composable () -> Unit>>()
    chips.add(ImageSource.entries.map {
        {
            FilterChip(
                selected = it in prefs.favouritesFilter,
                label = { Text(stringResource(it.label)) },
                colors = filterChipSolidColor,
                border = null,
                onClick = {
                    scope.launch {
                        if (it in prefs.favouritesFilter) {
                            preferencesRepository.removeFromSet(
                                key = PreferenceKeys.FAVOURITES_FILTER,
                                item = it,
                                default = prefs.favouritesFilter
                            )
                        } else {
                            preferencesRepository.addToSet(
                                key = PreferenceKeys.FAVOURITES_FILTER,
                                item = it,
                                default = prefs.favouritesFilter
                            )
                        }
                    }
                }
            )
        }
    })
    chips.add(ImageRating.entries.map {
        {
            FilterChip(
                selected = it in prefs.favouritesRatingsFilter,
                label = { Text(stringResource(it.label)) },
                colors = filterChipSolidColor,
                border = null,
                onClick = {
                    scope.launch {
                        if (it in prefs.favouritesRatingsFilter) {
                            preferencesRepository.removeFromSet(
                                key = PreferenceKeys.FAVOURITES_RATING_FILTER,
                                item = it,
                                default = prefs.favouritesRatingsFilter
                            )
                        } else {
                            preferencesRepository.addToSet(
                                key = PreferenceKeys.FAVOURITES_RATING_FILTER,
                                item = it,
                                default = prefs.favouritesRatingsFilter
                            )
                        }
                    }
                }
            )
        }
    })

    MainScreenScaffold(
        title = "Favourite posts",
        scrollBehavior = scrollBehavior,
        addBottomPadding = false,
        blur = isImageCarouselVisible && blur,
        additionalActions = {
            ScrollToTopArrow(
                scrollableState = if (prefs.useStaggeredGrid) viewModel.staggeredGridState else viewModel.uniformGridState,
                animate = Experiment.ALWAYS_ANIMATE_SCROLL.isEnabled()
            ) {
                navBarVisibilityCallback(true)
            }
        }
    ) { padding ->
        FlexibleImageGrid(
            gridState = state,
            modifier = Modifier
                .padding(padding)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .onScroll(state) {
                    navBarVisibilityCallback(!it.lastScrolledForward)
                },
            images = images,
            onImageClick = { index, _ ->
                Snapshot.withMutableSnapshot {
                    selectedImageIndex = index
                    isImageCarouselVisible = true
                }
            },
            noImagesContent = {
                FlexibleImageGridDefaults.NoImages(
                    text = if (prefs.favouritesFilter.isEmpty() && prefs.favouritesRatingsFilter.isEmpty()) {
                        "No sources or ratings selected."
                    } else if (prefs.favouritesFilter.isEmpty()) {
                        "No sources selected."
                    } else if (prefs.favouritesRatingsFilter.isEmpty()) {
                        "No ratings selected."
                    } else {
                        "No favourite posts yet.\nStart browsing to find your new favourite art!"
                    }
                )
            },
            contentPadding = PaddingValues(
                top = SMALL_LARGE_SPACER.dp,
                start = SMALL_LARGE_SPACER.dp,
                end = SMALL_LARGE_SPACER.dp,
                bottom = bottomAppBarAndNavBarHeight
            ),
            headerItems = {
                item {
                    HorizontallyScrollingChipsWithLabels(
                        modifier = Modifier.padding(bottom = TINY_SPACER.dp),
                        labels = listOf("Sources", "Ratings"),
                        content = chips
                    )
                }
            }
        )
    }

    OffsetBasedLargeImageView(
        navController = navController,
        isActive = isImageCarouselVisible,
        initialSelectedImageIndex = selectedImageIndex,
        allImages = images,
        onActiveStateChanged = {
            isImageCarouselVisible = it
            navBarVisibilityCallback(!it)
        }
    ) { image ->
        refreshImageMetadata(image, prefs.authFor(image.imageSource, context)) { newImage ->
            scope.launch {
                preferencesRepository.updateFavouriteImage(image, newImage)
            }
        }
    }
}
