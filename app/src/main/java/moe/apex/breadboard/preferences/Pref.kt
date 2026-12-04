package moe.apex.breadboard.preferences

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.Keep
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.byteArrayPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.cbor.Cbor
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import moe.apex.breadboard.BuildConfig
import moe.apex.breadboard.R
import moe.apex.breadboard.history.SearchHistoryEntry
import moe.apex.breadboard.image.AI_TAG_NAMES
import moe.apex.breadboard.image.Danbooru
import moe.apex.breadboard.image.Gelbooru
import moe.apex.breadboard.image.Image
import moe.apex.breadboard.image.ImageBoard
import moe.apex.breadboard.image.ImageBoardAuth
import moe.apex.breadboard.image.ImageRating
import moe.apex.breadboard.image.Rule34
import moe.apex.breadboard.image.Safebooru
import moe.apex.breadboard.image.Yandere
import moe.apex.breadboard.tag.TagCategory
import moe.apex.breadboard.ui.theme.doesSystemSupportDarkTheme
import moe.apex.breadboard.util.AgeVerification
import moe.apex.breadboard.util.MigrationOnlyField
import moe.apex.breadboard.util.PixivArtwork
import moe.apex.breadboard.util.SecretsManager
import moe.apex.breadboard.util.WhatsNewState
import moe.apex.breadboard.util.availableRatingsForSource
import moe.apex.breadboard.util.decodeHtml
import moe.apex.breadboard.util.replaceGelbooruSubdomain
import java.io.IOException


val LocalPreferences = compositionLocalOf {
    Prefs.DEFAULT
}


interface PrefEnum<T : Enum<T>> {
    @get:StringRes
    val label: Int
    val enabledIcon: ImageVector?
        get() = null
}


data object PrefNames {
    const val DATA_SAVER = "data_saver"
    const val STORAGE_LOCATION = "storage_location"
    const val FAVOURITE_IMAGES = "favourite_images"
    const val EXCLUDE_AI = "exclude_ai"
    const val IMAGE_SOURCE = "image_source"
    const val FAVOURITES_FILTER = "favourites_filter"
    const val LAST_USED_VERSION_CODE = "last_used_version_code"
    const val RATINGS_FILTER = "ratings_filter"
    const val FAVOURITES_RATING_FILTER = "favourites_rating_filter"
    const val FILTER_RATINGS_LOCALLY = "filter_ratings_locally"
    const val USE_STAGGERED_GRID = "use_staggered_grid"
    const val SAVE_SEARCH_HISTORY = "save_search_history"
    const val SEARCH_HISTORY = "search_history"
    const val USE_FIXED_LINKS = "use_fixed_links"
    const val IMAGE_BOARD_AUTHS = "image_board_auths"
    const val MANUALLY_BLOCKED_TAGS = "manually_blocked_tags"
    const val IMAGE_VIEWER_ACTION_ORDER = "image_viewer_action_order"
    const val DEFAULT_START_DESTINATION = "default_start_destination"
    const val RECOMMEND_ALL_RATINGS = "recommend_all_ratings"
    const val ENABLED_EXPERIMENTS = "enabled_experiments"
    const val HAS_VERIFIED_AGE = "has_verified_age"
    const val FLAG_SECURE_MODE = "flag_secure_mode"
    const val UNFOLLOWED_TAGS = "unfollowed_tags"
    const val RECOMMENDATIONS_TAG_COUNT = "recommendations_tag_count"
    const val RECOMMENDATIONS_POOL_SIZE = "recommendations_pool_size"
    const val INTERNAL_IGNORE_LIST_TIMESTAMP = "internal_ignore_list_timestamp"
    const val INTERNAL_IGNORE_LIST = "internal_ignore_list"
    const val AUTOPLAY_VIDEOS = "autoplay_videos"
    const val UNIFIED_INFO_SHEET = "unified_info_sheet"
    const val DARK_THEME = "dark_theme"
    const val FOLLOWED_TAGS = "followed_tags"
    const val DEFAULT_BROWSE_TAB = "default_browse_tab"
    const val PROFILES_FOR_ALL_TAGS = "profiles_for_all_tags"
    const val SAUCENAO_API_KEY = "saucenao_api_key"
    const val SAUCENAO_ALLOW_NSFW = "saucenao_allow_nsfw"
    const val SHOW_RESULTS_COUNT = "show_results_count"
}


object PreferenceKeys {
    val DATA_SAVER = stringPreferencesKey(PrefNames.DATA_SAVER)
    val STORAGE_LOCATION = stringPreferencesKey(PrefNames.STORAGE_LOCATION)
    val FAVOURITE_IMAGES = byteArrayPreferencesKey(PrefNames.FAVOURITE_IMAGES)
    val EXCLUDE_AI = booleanPreferencesKey(PrefNames.EXCLUDE_AI)
    val IMAGE_SOURCE = stringPreferencesKey(PrefNames.IMAGE_SOURCE)
    val FAVOURITES_FILTER = stringSetPreferencesKey(PrefNames.FAVOURITES_FILTER)
    val LAST_USED_VERSION_CODE = intPreferencesKey(PrefNames.LAST_USED_VERSION_CODE)
    val RATINGS_FILTER = stringSetPreferencesKey(PrefNames.RATINGS_FILTER)
    val FAVOURITES_RATING_FILTER = stringSetPreferencesKey(PrefNames.FAVOURITES_RATING_FILTER)
    val FILTER_RATINGS_LOCALLY = booleanPreferencesKey(PrefNames.FILTER_RATINGS_LOCALLY)
    val USE_STAGGERED_GRID = booleanPreferencesKey(PrefNames.USE_STAGGERED_GRID)
    val SAVE_SEARCH_HISTORY = booleanPreferencesKey(PrefNames.SAVE_SEARCH_HISTORY)
    val SEARCH_HISTORY = byteArrayPreferencesKey(PrefNames.SEARCH_HISTORY)
    val USE_FIXED_LINKS = booleanPreferencesKey(PrefNames.USE_FIXED_LINKS)
    val IMAGE_BOARD_AUTHS = byteArrayPreferencesKey(PrefNames.IMAGE_BOARD_AUTHS)
    val MANUALLY_BLOCKED_TAGS = stringSetPreferencesKey(PrefNames.MANUALLY_BLOCKED_TAGS)
    val IMAGE_VIEWER_ACTION_ORDER = stringPreferencesKey(PrefNames.IMAGE_VIEWER_ACTION_ORDER)
    val DEFAULT_START_DESTINATION = stringPreferencesKey(PrefNames.DEFAULT_START_DESTINATION)
    val RECOMMEND_ALL_RATINGS = booleanPreferencesKey(PrefNames.RECOMMEND_ALL_RATINGS)
    val ENABLED_EXPERIMENTS = stringSetPreferencesKey(PrefNames.ENABLED_EXPERIMENTS)
    val HAS_VERIFIED_AGE = booleanPreferencesKey(PrefNames.HAS_VERIFIED_AGE)
    val FLAG_SECURE_MODE = stringPreferencesKey(PrefNames.FLAG_SECURE_MODE)
    val UNFOLLOWED_TAGS = stringSetPreferencesKey(PrefNames.UNFOLLOWED_TAGS)
    val RECOMMENDATIONS_TAG_COUNT = intPreferencesKey(PrefNames.RECOMMENDATIONS_TAG_COUNT)
    val RECOMMENDATIONS_POOL_SIZE = intPreferencesKey(PrefNames.RECOMMENDATIONS_POOL_SIZE)
    val INTERNAL_IGNORE_LIST_TIMESTAMP =
        longPreferencesKey(PrefNames.INTERNAL_IGNORE_LIST_TIMESTAMP)
    val INTERNAL_IGNORE_LIST = stringSetPreferencesKey(PrefNames.INTERNAL_IGNORE_LIST)
    val AUTOPLAY_VIDEOS = stringPreferencesKey(PrefNames.AUTOPLAY_VIDEOS)
    val UNIFIED_INFO_SHEET = booleanPreferencesKey(PrefNames.UNIFIED_INFO_SHEET)
    val DARK_THEME = stringPreferencesKey(PrefNames.DARK_THEME)
    val FOLLOWED_TAGS = stringSetPreferencesKey(PrefNames.FOLLOWED_TAGS)
    val DEFAULT_BROWSE_TAB = stringPreferencesKey(PrefNames.DEFAULT_BROWSE_TAB)
    val PROFILES_FOR_ALL_TAGS = booleanPreferencesKey(PrefNames.PROFILES_FOR_ALL_TAGS)
    val SAUCENAO_API_KEY = stringPreferencesKey(PrefNames.SAUCENAO_API_KEY)
    val SAUCENAO_ALLOW_NSFW = booleanPreferencesKey(PrefNames.SAUCENAO_ALLOW_NSFW)
    val SHOW_RESULTS_COUNT = booleanPreferencesKey(PrefNames.SHOW_RESULTS_COUNT)
}


enum class PrefCategory(val label: String) {
    BUILD("Build"),
    SETTING("Settings"),
    FAVOURITE_IMAGES("Favourite posts"),
    SEARCH_HISTORY("Search history")
}


data class PrefMeta(
    val category: PrefCategory,
    val exportable: Boolean = true,
    val mergeable: Boolean = false
)


enum class DataSaver(
    @StringRes override val label: Int
) : PrefEnum<DataSaver> {
    ON(R.string.settings_data_and_storage_data_saver_on),
    OFF(R.string.settings_data_and_storage_data_saver_off),
    AUTO(R.string.settings_data_and_storage_data_saver_auto)
}


/* v3.3.3 changed the order of these.
   Previously:  DOWNLOAD, TOGGLE_HD, SHARE, FAVOURITE, INFO
   After 3.3.3: SHARE, TOGGLE_HD, DOWNLOAD, FAVOURITE, INFO
   The first action is displayed in a dedicated FAB in the UI. */
enum class ToolbarAction(
    @StringRes override val label: Int,
    override val enabledIcon: ImageVector
) : PrefEnum<ToolbarAction> {
    SHARE(R.string.action_share, Icons.Rounded.Share),
    TOGGLE_HD(R.string.action_toggle_hd, Icons.Rounded.Hd),
    DOWNLOAD(R.string.action_download, Icons.Rounded.Download),
    FAVOURITE(R.string.action_favourite, Icons.Rounded.Favorite),
    INFO(R.string.action_about, Icons.Rounded.Info)
}


enum class StartDestination(
    @StringRes override val label: Int
) : PrefEnum<StartDestination> {
    HOME(R.string.browse_title),
    SEARCH(R.string.search_title),
    FAVOURITES(R.string.favourites_title)
}


enum class FlagSecureMode(
    @StringRes override val label: Int
) : PrefEnum<FlagSecureMode> {
    ON(R.string.settings_appearance_hide_app_content_on),
    OFF(R.string.settings_appearance_hide_app_content_off),
    AUTO(R.string.settings_appearance_hide_app_content_auto)
}

enum class AutoplayVideosMode(
    @StringRes override val label: Int
) : PrefEnum<AutoplayVideosMode> {
    ON(R.string.settings_content_autoplay_on),
    OFF(R.string.settings_content_autoplay_off),
    AUTO(R.string.settings_content_autoplay_auto)
}

enum class BrowseTab(
    @StringRes override val label: Int
) : PrefEnum<BrowseTab> {
    FOR_YOU(R.string.browse_for_you_title),
    FOLLOWING(R.string.browse_following_title)
}

enum class Experiment(
    @StringRes override val label: Int,
    @StringRes val description: Int? = null
) : PrefEnum<Experiment> {
    ALWAYS_ANIMATE_SCROLL(
        R.string.settings_experimental_features_always_animate_scroll_title,
        R.string.settings_experimental_features_always_animate_scroll_summary
    ),
    IMMERSIVE_UI_EFFECTS(
        R.string.settings_experimental_features_immersive_ui_title,
        R.string.settings_experimental_features_immersive_ui_summary
    ),
    COPY_TO_CLIPBOARD(
        R.string.settings_experimental_features_copy_to_clipboard_title,
        R.string.settings_experimental_features_copy_to_clipboard_summary
    ), ;


    @Composable
    fun isEnabled(): Boolean {
        val prefs = LocalPreferences.current
        return prefs.isExperimentEnabled(this)
    }
}


data class Prefs(
    val dataSaver: DataSaver,
    val storageLocation: Uri,
    val favouriteImages: List<Image>,
    val excludeAi: Boolean,
    val imageSource: ImageSource,
    val favouritesFilter: Set<ImageSource>,
    val lastUsedVersionCode: Int,
    val ratingsFilter: Set<ImageRating>,
    val favouritesRatingsFilter: Set<ImageRating>,
    val filterRatingsLocally: Boolean,
    val useStaggeredGrid: Boolean,
    val saveSearchHistory: Boolean,
    val searchHistory: List<SearchHistoryEntry>,
    val useFixedLinks: Boolean,
    val imageBoardAuths: Map<ImageSource, ImageBoardAuth>,
    val manuallyBlockedTags: Set<String>,
    val imageViewerActions: List<ToolbarAction>,
    val defaultStartDestination: StartDestination,
    val recommendAllRatings: Boolean,
    val enabledExperiments: Set<Experiment>,
    private val hasVerifiedAge: Boolean,
    val flagSecureMode: FlagSecureMode,
    val unfollowedTags: Set<String>,
    val recommendationsTagCount: Int,
    val recommendationsPoolSize: Int,
    val internalIgnoreListTimestamp: Long,
    val internalIgnoreList: Set<String>,
    val autoplayVideos: AutoplayVideosMode,
    val unifiedInfoSheet: Boolean,
    val darkTheme: DarkTheme,
    val followedTags: Set<String>,
    val defaultBrowseTab: BrowseTab,
    val profilesForAllTags: Boolean,
    val saucenaoApiKey: String,
    val saucenaoAllowNsfw: Boolean,
    val showResultsCount: Boolean,
) {
    companion object {
        val DEFAULT = Prefs(
            dataSaver = DataSaver.AUTO,
            storageLocation = Uri.EMPTY,
            favouriteImages = emptyList(),
            excludeAi = false,
            imageSource = ImageSource.SAFEBOORU,
            favouritesFilter = ImageSource.entries.toSet(),
            lastUsedVersionCode = 0, // We'll update this later
            ratingsFilter = setOf(ImageRating.SAFE),
            favouritesRatingsFilter = setOf(ImageRating.SAFE),
            filterRatingsLocally = true,
            useStaggeredGrid = true,
            saveSearchHistory = true,
            searchHistory = emptyList(),
            useFixedLinks = false,
            imageBoardAuths = emptyMap(),
            manuallyBlockedTags = emptySet(),
            imageViewerActions = ToolbarAction.entries.toList(),
            defaultStartDestination = StartDestination.HOME,
            recommendAllRatings = false,
            enabledExperiments = emptySet(),
            hasVerifiedAge = false,
            flagSecureMode = FlagSecureMode.AUTO,
            unfollowedTags = emptySet(),
            recommendationsTagCount = 3,
            recommendationsPoolSize = 7,
            internalIgnoreListTimestamp = 0,
            internalIgnoreList = emptySet(),
            autoplayVideos = AutoplayVideosMode.OFF,
            unifiedInfoSheet = false, // Unified is called 'Classic' in the UI
            darkTheme = DarkTheme.AUTO,
            followedTags = emptySet(),
            defaultBrowseTab = BrowseTab.FOR_YOU,
            profilesForAllTags = false,
            saucenaoApiKey = "",
            saucenaoAllowNsfw = false,
            showResultsCount = false,
        )
    }


    /** Use [AgeVerification.hasVerifiedAge] instead. */
    fun getInternalAgeVerificationStatus(): Boolean {
        return hasVerifiedAge
    }


    fun authFor(source: ImageSource, context: Context): ImageBoardAuth? {
        if (source == ImageSource.R34) {
            return ImageBoardAuth(BuildConfig.R34_APP_ID, SecretsManager.getApiKey(context)!!)
        }
        return imageBoardAuths[source].takeIf {
            it?.user?.isNotEmpty() == true && it.apiKey.isNotEmpty()
        }
    }


    /** The users manually blocked tags, plus the AI tags if `excludeAi` is enabled. */
    val blockedTags: Set<String>
        get() = manuallyBlockedTags.toMutableSet().apply {
            if (excludeAi) addAll(AI_TAG_NAMES)
        }


    fun isExperimentEnabled(experiment: Experiment): Boolean {
        return experiment in enabledExperiments
    }
}


class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {
    companion object {
        val keyMetaMapping = mapOf(
            // I am sorry
            PreferenceKeys.DATA_SAVER to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.STORAGE_LOCATION to PrefMeta(PrefCategory.SETTING, exportable = false),
            PreferenceKeys.FAVOURITE_IMAGES to PrefMeta(
                PrefCategory.FAVOURITE_IMAGES,
                mergeable = true
            ),
            PreferenceKeys.EXCLUDE_AI to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.IMAGE_SOURCE to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.FAVOURITES_FILTER to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.LAST_USED_VERSION_CODE to PrefMeta(PrefCategory.BUILD),
            PreferenceKeys.RATINGS_FILTER to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.FAVOURITES_RATING_FILTER to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.FILTER_RATINGS_LOCALLY to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.USE_STAGGERED_GRID to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.SAVE_SEARCH_HISTORY to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.SEARCH_HISTORY to PrefMeta(PrefCategory.SEARCH_HISTORY),
            PreferenceKeys.USE_FIXED_LINKS to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.IMAGE_BOARD_AUTHS to PrefMeta(PrefCategory.SETTING, exportable = false),
            PreferenceKeys.MANUALLY_BLOCKED_TAGS to PrefMeta(
                PrefCategory.SETTING,
                mergeable = true
            ),
            PreferenceKeys.IMAGE_VIEWER_ACTION_ORDER to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.DEFAULT_START_DESTINATION to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.RECOMMEND_ALL_RATINGS to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.ENABLED_EXPERIMENTS to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.HAS_VERIFIED_AGE to PrefMeta(PrefCategory.SETTING, exportable = false),
            PreferenceKeys.FLAG_SECURE_MODE to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.UNFOLLOWED_TAGS to PrefMeta(PrefCategory.SETTING, mergeable = true),
            PreferenceKeys.RECOMMENDATIONS_TAG_COUNT to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.RECOMMENDATIONS_POOL_SIZE to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.INTERNAL_IGNORE_LIST_TIMESTAMP to PrefMeta(
                PrefCategory.SETTING,
                exportable = false
            ),
            PreferenceKeys.INTERNAL_IGNORE_LIST to PrefMeta(
                PrefCategory.SETTING,
                exportable = false
            ),
            PreferenceKeys.UNIFIED_INFO_SHEET to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.DARK_THEME to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.FOLLOWED_TAGS to PrefMeta(PrefCategory.SETTING, mergeable = true),
            PreferenceKeys.DEFAULT_BROWSE_TAB to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.PROFILES_FOR_ALL_TAGS to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.SAUCENAO_API_KEY to PrefMeta(PrefCategory.SETTING, exportable = false),
            PreferenceKeys.SAUCENAO_ALLOW_NSFW to PrefMeta(PrefCategory.SETTING),
            PreferenceKeys.SHOW_RESULTS_COUNT to PrefMeta(PrefCategory.SETTING)
        )
    }


    val getPreferences: Flow<Prefs> = dataStore.data
        .catch { exception ->
            // dataStore.data throws an IOException when an error is encountered when reading data
            if (exception is IOException) {
                Log.e("preferences", "Error reading preferences.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            mapUserPreferences(preferences)
        }


    fun ensureNotMalformed(target: Preferences): Boolean {
        try {
            mapUserPreferences(target)
            return true
        } catch (e: Exception) {
            Log.e("preferences", "Malformed preferences data.", e)
            return false
        }
    }


    @OptIn(ExperimentalSerializationApi::class, MigrationOnlyField::class)
    @Suppress("DEPRECATION")
    suspend fun handleMigration(context: Context) {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val isOnFirstInstallVersion = packageInfo.firstInstallTime == packageInfo.lastUpdateTime

        val currentPreferences = dataStore.data.first()
        val lastUsedVersionCode = currentPreferences[PreferenceKeys.LAST_USED_VERSION_CODE] ?: 0

        /* Version 3.3.2 introduces the manual dark theme preference. Android 9 had some partial
           support for system dark theme, but older versions would have no support whatsoever.
           Set the default dark theme preference to a manual OFF state on those versions. */
        val darkTheme = currentPreferences[PreferenceKeys.DARK_THEME]

        if (
            !doesSystemSupportDarkTheme() &&
            (darkTheme == null || darkTheme == DarkTheme.AUTO.name)
        ) {
            updatePref(PreferenceKeys.DARK_THEME, DarkTheme.OFF)
        }

        /* lastUsedVersionCode can be 0 if the user had it installed already but cleared the data.
           In such a case, we can't reliably determine what their previous version was. Just load
           the default settings. */
        if (isOnFirstInstallVersion || lastUsedVersionCode == 0)
            return updateLastUsedVersionCode()

        /* As of version code 270, the migration to keep users on the R34 source if they updated
           from older than 230 was removed. Users updating from below 230 straight to 270+ will have
           their source reset to Safebooru and rating set to Safe, so they will no longer see NSFW
           content without adjusting their settings. */

        /* Version code 240 introduced the ratings filter. Keep all ratings enabled for existing
           users. New users will get the default set of ratings (only SAFE). */
        if (lastUsedVersionCode < 240) {
            val validSearchRatings = ImageRating.entries.filter { it != ImageRating.UNKNOWN }
            updateSet(PreferenceKeys.RATINGS_FILTER, validSearchRatings.map { it.name })
            updateSet(PreferenceKeys.FAVOURITES_RATING_FILTER, validSearchRatings.map { it.name })
        }

        /* Version code 251 introduced grouped tags, which use the new groupedTags property of ImageMetadata.
           Additionally, it made the Pixiv ID extractor account for posts with multiple images.
           Move old tags of existing users' favourites to the new grouped tags.
           Also remove older copies of duplicate images and try to extract Pixiv ID again. */
        if (lastUsedVersionCode < 251) {
            val images = mutableListOf<Image>()

            for (image in getPreferences.first().favouriteImages) {
                val existing =
                    images.find { it.fileName == image.fileName && it.imageSource == image.imageSource }
                if (existing != null) {
                    /* As favouriteImages stores favourites in the order they were added, we can
                       safely remove the older duplicate as it will have the out-of-date metadata. */
                    images.remove(existing)
                }

                images.add(
                    image.copy(
                        metadata = image.metadata?.copy(
                            uncategorisedTags = null,
                            groupedTags = if (!image.metadata.uncategorisedTags.isNullOrEmpty()) listOf(
                                TagCategory.GENERAL.group(image.metadata.tags)
                            )
                            else emptyList(),
                            pixivArtworkId = image.metadata.pixivId
                                ?: PixivArtwork.fromUrl(image.metadata.source)?.id
                        )
                    )
                )
            }

            updateFavouriteImages(images)
        }

        /* Version code 251 updated the local filter setting (introduced in version 240) to be
           enabled by default.
           However, we don't want to change it for anyone who had access to the setting previously
           and never toggled it. */
        if (lastUsedVersionCode in 240..250) {
            val data = dataStore.data.first()
            val filterRatingsLocally = data[PreferenceKeys.FILTER_RATINGS_LOCALLY]
            if (filterRatingsLocally == null)
                updatePref(PreferenceKeys.FILTER_RATINGS_LOCALLY, false)
        }

        // v3 (code 300) migrations start here

        /* Versions 270 and 271 had a bug where staggered might still be disabled by default for new
           installs. We'll keep it disabled for people affected by this but it will be enabled by
           default for new installations of v3.

           v3 supports having multiple artists for an image. Migrate existing favourites by splitting
           the artist string by a space. */
        if (lastUsedVersionCode < 300) {
            val data = dataStore.data.first()
            val useStaggeredGrid = data[PreferenceKeys.USE_STAGGERED_GRID]
            if (useStaggeredGrid == null)
                updatePref(PreferenceKeys.USE_STAGGERED_GRID, false)

            val favImagesByteArray = data[PreferenceKeys.FAVOURITE_IMAGES]
            if (favImagesByteArray != null) {
                val favImages: List<Image> = Cbor.decodeFromByteArray(favImagesByteArray)
                val migrated = favImages.map { image ->
                    val meta = image.metadata
                    if (meta != null) {
                        image.copy(
                            metadata = meta.copy(
                                artistsString = null,
                                artists = meta.artistsString?.split(" ") ?: emptyList()
                            )
                        )
                    } else image
                }
                updateFavouriteImages(migrated)
            }
        }

        /* Version 3.0.5 added support for specifying a key for R34 as unauthenticated requests
           started being blocked. Since then, Breadboard has been granted an unlimited R34 API key.
           As a result, we no longer need to store personal API keys from the user for R34. */
        if (lastUsedVersionCode in 305..306) {
            val data = dataStore.data.first()
            val auths = data[PreferenceKeys.IMAGE_BOARD_AUTHS]
            if (auths != null) {
                val decodedAuths: Map<ImageSource, ImageBoardAuth> = Cbor.decodeFromByteArray(auths)
                if (decodedAuths[ImageSource.R34] != null) {
                    setAuth(ImageSource.R34, null, null)
                }
            }
        }

        /* Version 3.1.0 changes experiments to be a set rather than individual Pref items.
           Migrate the old "search pull to refresh" and "always animate scroll to top" settings
           to the new experiments set. */
        if (lastUsedVersionCode < 310) {
            val data = dataStore.data.first()
            val enabledExperiments = Prefs.DEFAULT.enabledExperiments.toMutableSet()
            val searchPtrKey = booleanPreferencesKey("search_pull_to_refresh")
            val alwaysAnimateScrollKey = booleanPreferencesKey("always_animate_scroll")
            val alwaysAnimateScroll = data[alwaysAnimateScrollKey] ?: false

            if (alwaysAnimateScroll) {
                enabledExperiments.add(Experiment.ALWAYS_ANIMATE_SCROLL)
            }

            updateSet(PreferenceKeys.ENABLED_EXPERIMENTS, enabledExperiments.map { it.name })
            dataStore.edit { prefs ->
                prefs.remove(searchPtrKey) // Now enabled by default
                prefs.remove(alwaysAnimateScrollKey)
            }
        }

        /* Version 3.1.1 removes the pref to show unfollowed tags in the frequents list.
           The option still exists at this time but is no longer persisted across sessions. */
        if (lastUsedVersionCode == 310) {
            val showIgnoredKey = booleanPreferencesKey("show_unfollowed_tags_in_frequents_list")
            dataStore.edit { prefs ->
                prefs.remove(showIgnoredKey)
            }
        }

        /* Version 3.2.0 fixes HTML-encoded tags in favourites. */
        if (lastUsedVersionCode < 320) {
            val data = dataStore.data.first()
            val favImagesByteArray = data[PreferenceKeys.FAVOURITE_IMAGES]
            if (favImagesByteArray != null) {
                val favImages: List<Image> = Cbor.decodeFromByteArray(favImagesByteArray)
                val migrated = favImages.map { image ->
                    val meta = image.metadata
                    if (meta != null) {
                        image.copy(
                            metadata = meta.copy(
                                groupedTags = meta.groupedTags.map { group ->
                                    group.copy(tags = group.tags.map { it.decodeHtml() })
                                },
                                artists = meta.artists.map { it.decodeHtml() }
                            )
                        )
                    } else image
                }
                updateFavouriteImages(migrated)
            }
        }

        /* Version 3.2.2 removes the weighted tags pref in favour of a new recommendation system. */
        if (lastUsedVersionCode < 322) {
            val data = dataStore.data.first()
            val key = booleanPreferencesKey("recommendations_weighted_selection")
            if (data.contains(key)) {
                dataStore.edit { prefs ->
                    prefs.remove(key)
                }
            }

            val favouritesByteArray = data[PreferenceKeys.FAVOURITE_IMAGES]

            if (favouritesByteArray != null) {
                val favouriteImages: List<Image> = Cbor.decodeFromByteArray(favouritesByteArray)
                val tempFavourites = favouriteImages.toMutableList()
                tempFavourites.forEachIndexed { index, img ->
                    if (img.imageSource == ImageSource.GELBOORU) {
                        val fixedImage = img.copy(
                            previewUrl = replaceGelbooruSubdomain(img.previewUrl),
                            fileUrl = replaceGelbooruSubdomain(img.fileUrl),
                            sampleUrl = replaceGelbooruSubdomain(img.sampleUrl)
                        )
                        tempFavourites[index] = fixedImage
                    }
                }
                updateFavouriteImages(tempFavourites)
            }
        }

        /* Version 3.2.3 removes AI tags from the manual section in favour of handling them all
           with the EXCLUDE_AI pref. */
        if (lastUsedVersionCode < 323) {
            val data = dataStore.data.first()
            val blockedTags = data[PreferenceKeys.MANUALLY_BLOCKED_TAGS] ?: emptySet()
            val blockedTagsWithoutAi = blockedTags.filterNot { it in AI_TAG_NAMES }
            if (blockedTags.size != blockedTagsWithoutAi.size) {
                updateSet(PreferenceKeys.MANUALLY_BLOCKED_TAGS, blockedTagsWithoutAi)
                updatePref(PreferenceKeys.EXCLUDE_AI, true)
            }
        }

        /* We're going to show a What's New sheet on major updates, starting with 3.3.0.
           Adding a pref for it adds unnecessary complexity, but controlling it here makes sense. */
        if (lastUsedVersionCode < 330) {
            WhatsNewState.show()
        }

        /* Version 3.3.3 changed the default order of the image viewer actions.
           Version code 300 was the first version to make them re-orderable.
           As that version changed also the design of the image action bar,
           I think it's safe to let v2 updaters receive the new order too.
           For existing v3 users, we won't change things. */
        if (lastUsedVersionCode in 300..332) {
            val data = dataStore.data.first()
            if (data[PreferenceKeys.IMAGE_VIEWER_ACTION_ORDER] == null) {
                updateEnumList(
                    key = PreferenceKeys.IMAGE_VIEWER_ACTION_ORDER,
                    to = listOf( // The original order
                        ToolbarAction.DOWNLOAD,
                        ToolbarAction.TOGGLE_HD,
                        ToolbarAction.FAVOURITE,
                        ToolbarAction.SHARE,
                        ToolbarAction.INFO
                    )
                )
            }
        }

        /* Always clear the internal ignored list on updates. */
        if (BuildConfig.VERSION_CODE != lastUsedVersionCode) {
            dataStore.edit { prefs ->
                prefs[PreferenceKeys.INTERNAL_IGNORE_LIST] = emptySet()
                prefs[PreferenceKeys.INTERNAL_IGNORE_LIST_TIMESTAMP] = 0
            }
        }

        // Place any future migrations above this line by checking the last used version code.
        if (BuildConfig.VERSION_CODE >= lastUsedVersionCode)
            updateLastUsedVersionCode()
    }


    private suspend fun <T> updatePrefMain(key: Preferences.Key<T>, to: T) {
        dataStore.edit { preferences ->
            preferences[key] = to
        }
    }


    private suspend fun updateLastUsedVersionCode() {
        updatePrefMain(PreferenceKeys.LAST_USED_VERSION_CODE, BuildConfig.VERSION_CODE)
    }


    suspend fun updatePref(key: Preferences.Key<Boolean>, to: Boolean) {
        updatePrefMain(key, to)
    }


    suspend fun updatePref(key: Preferences.Key<String>, to: PrefEnum<*>) {
        updatePrefMain(key, (to as Enum<*>).name)
    }


    suspend fun updatePref(key: Preferences.Key<String>, to: String) {
        updatePrefMain(key, to)
    }


    suspend fun updatePref(key: Preferences.Key<Int>, to: Int) {
        updatePrefMain(key, to)
    }


    suspend fun updateEnumList(key: Preferences.Key<String>, to: List<PrefEnum<*>>) {
        updatePref(key, to.joinToString(",") { (it as Enum<*>).name })
    }


    /** You should probably use [addToSet] or [removeFromSet] instead.
     *  Only use this if using the alternatives would complicate things. */
    suspend fun updateSet(key: Preferences.Key<Set<String>>, to: Collection<String>) {
        updatePrefMain(key, to.toSet())
    }


    suspend fun addToSet(
        key: Preferences.Key<Set<String>>,
        item: String,
        default: Set<String> = emptySet()
    ) {
        val set = (dataStore.data.first()[key] ?: default).toMutableSet()
        set.add(item)
        updateSet(key, set)
    }


    suspend fun removeFromSet(
        key: Preferences.Key<Set<String>>,
        item: String,
        default: Set<String> = emptySet()
    ) {
        val set = (dataStore.data.first()[key] ?: default).toMutableSet()
        set.remove(item)
        updateSet(key, set)
    }


    suspend fun addToSet(
        key: Preferences.Key<Set<String>>,
        item: PrefEnum<*>,
        default: Set<PrefEnum<*>> = emptySet()
    ) {
        addToSet(key, (item as Enum<*>).name, default.map { (it as Enum<*>).name }.toSet())
    }


    suspend fun removeFromSet(
        key: Preferences.Key<Set<String>>,
        item: PrefEnum<*>,
        default: Set<PrefEnum<*>> = emptySet()
    ) {
        removeFromSet(key, (item as Enum<*>).name, default.map { (it as Enum<*>).name }.toSet())
    }


    suspend fun replaceImageRatings(newRatings: Set<ImageRating>) {
        updateSet(PreferenceKeys.RATINGS_FILTER, newRatings.map { it.name })
    }


    @OptIn(ExperimentalSerializationApi::class)
    private suspend inline fun <reified T> updateByteArray(key: Preferences.Key<ByteArray>, to: T) {
        updatePrefMain(key, Cbor.encodeToByteArray(to))
    }


    private suspend fun updateFavouriteImages(images: List<Image>) {
        updateByteArray(PreferenceKeys.FAVOURITE_IMAGES, images)
    }


    suspend fun addFavouriteImage(image: Image) {
        val images = getPreferences.first().favouriteImages.toMutableList().apply { add(image) }
        updateFavouriteImages(images)
    }


    suspend fun removeFavouriteImage(image: Image) {
        val images = getPreferences.first().favouriteImages.toMutableList().apply {
            removeAll { it.fileName == image.fileName }
        }
        updateFavouriteImages(images)
    }


    suspend fun updateFavouriteImage(image: Image, newImage: Image) {
        val images = getPreferences.first().favouriteImages.toMutableList()
        val index = images.indexOfFirst { it.key == image.key }
            .takeIf { it != -1 } ?: images.indexOf(image)
        if (index != -1) {
            images[index] = newImage
            updateFavouriteImages(images)
        }
    }


    private fun findDuplicate(
        incoming: SearchHistoryEntry,
        history: List<SearchHistoryEntry>
    ): SearchHistoryEntry? {
        /* Since not all ratings are available for all sources, we should only check the
           ones that are available when determining whether a search history entry is a duplicate.

           Additionally, check the formatted labels of tags rather than the objects themselves
           as ones added from pasting will be missing metadata. */
        val validRatings = availableRatingsForSource(incoming.source)
        val incomingRatings = validRatings.filter { it in incoming.ratings }
        val incomingTagLabels = incoming.tags.mapTo(mutableSetOf()) { it.formattedLabel }

        for (existing in history) {
            if (incoming.source != existing.source) continue
            if (incomingRatings != validRatings.filter { it in existing.ratings }) continue

            if (incomingTagLabels == existing.tags.mapTo(mutableSetOf()) { it.formattedLabel })
                return existing
        }
        return null
    }


    private suspend fun updateSearchHistory(to: List<SearchHistoryEntry>) {
        updateByteArray(PreferenceKeys.SEARCH_HISTORY, to)
    }


    suspend fun addSearchHistoryEntry(entry: SearchHistoryEntry) {
        val history = getPreferences.first().searchHistory.toMutableList()
        val existing = findDuplicate(entry, history)

        history.apply {
            if (existing != null) remove(existing)
            if (size == 10) removeAt(0)
            add(entry)
        }

        updateSearchHistory(history)
    }


    suspend fun setAuth(source: ImageSource, username: String?, apiKey: String?) {
        val auths = getPreferences.first().imageBoardAuths.toMutableMap()
        if (username == null && apiKey == null) {
            auths.remove(source)
        } else {
            auths[source] = ImageBoardAuth(username!!, apiKey!!)
        }
        updateByteArray(PreferenceKeys.IMAGE_BOARD_AUTHS, auths)
    }


    suspend fun removeSearchHistoryEntry(entry: SearchHistoryEntry) {
        val history = getPreferences.first().searchHistory.toMutableList().apply {
            removeIf { it == entry }
        }
        updateSearchHistory(history)
    }


    suspend fun clearSearchHistory() {
        updateSearchHistory(emptyList())
    }


    inline fun <reified T : Enum<T>> parseSerializedEnumList(serializedString: String): List<T> {
        if (serializedString.isEmpty()) {
            return emptyList()
        }

        return serializedString
            .split(",")
            .map { enumValues<T>().first { item -> item.name == it } }
    }


    @OptIn(ExperimentalSerializationApi::class)
    private fun mapUserPreferences(preferences: Preferences): Prefs {
        val dataSaver = preferences[PreferenceKeys.DATA_SAVER]?.let { DataSaver.valueOf(it) }
            ?: Prefs.DEFAULT.dataSaver
        val storageLocation =
            preferences[PreferenceKeys.STORAGE_LOCATION]?.toUri() ?: Prefs.DEFAULT.storageLocation

        val favouriteImagesRaw = preferences[PreferenceKeys.FAVOURITE_IMAGES]
        val favouriteImages: List<Image> = favouriteImagesRaw?.let { Cbor.decodeFromByteArray(it) }
            ?: Prefs.DEFAULT.favouriteImages

        val excludeAi = preferences[PreferenceKeys.EXCLUDE_AI] ?: Prefs.DEFAULT.excludeAi
        val imageSource = preferences[PreferenceKeys.IMAGE_SOURCE]?.let { ImageSource.valueOf(it) }
            ?: Prefs.DEFAULT.imageSource
        val favouritesFilter =
            (preferences[PreferenceKeys.FAVOURITES_FILTER]?.map { ImageSource.valueOf(it) }?.toSet()
                ?: Prefs.DEFAULT.favouritesFilter)
        val lastUsedVersionCode =
            preferences[PreferenceKeys.LAST_USED_VERSION_CODE] ?: Prefs.DEFAULT.lastUsedVersionCode
        val ratingsFilter =
            (preferences[PreferenceKeys.RATINGS_FILTER]?.map { ImageRating.valueOf(it) }?.toSet()
                ?: Prefs.DEFAULT.ratingsFilter)
        val favouritesRatingsFilter =
            (preferences[PreferenceKeys.FAVOURITES_RATING_FILTER]?.map { ImageRating.valueOf(it) }
                ?.toSet() ?: Prefs.DEFAULT.favouritesRatingsFilter)
        val filterRatingsLocally = (preferences[PreferenceKeys.FILTER_RATINGS_LOCALLY]
            ?: Prefs.DEFAULT.filterRatingsLocally)
        val useStaggeredGrid =
            (preferences[PreferenceKeys.USE_STAGGERED_GRID] ?: Prefs.DEFAULT.useStaggeredGrid)
        val saveSearchHistory =
            (preferences[PreferenceKeys.SAVE_SEARCH_HISTORY] ?: Prefs.DEFAULT.saveSearchHistory)

        val searchHistoryRaw = preferences[PreferenceKeys.SEARCH_HISTORY]
        val searchHistory: List<SearchHistoryEntry> =
            searchHistoryRaw?.let { Cbor.decodeFromByteArray(it) } ?: Prefs.DEFAULT.searchHistory

        val useFixedLinks =
            (preferences[PreferenceKeys.USE_FIXED_LINKS] ?: Prefs.DEFAULT.useFixedLinks)

        val imageBoardAuthsRaw = preferences[PreferenceKeys.IMAGE_BOARD_AUTHS]
        val imageBoardAuths: Map<ImageSource, ImageBoardAuth> =
            imageBoardAuthsRaw?.let { Cbor.decodeFromByteArray(it) }
                ?: Prefs.DEFAULT.imageBoardAuths

        val manuallyBlockedTags =
            preferences[PreferenceKeys.MANUALLY_BLOCKED_TAGS] ?: Prefs.DEFAULT.manuallyBlockedTags

        /* If an update adds a new ToolbarAction, add it to the users prefs.
           This seemed better than making a new migration every time there's a new action. */

        val imageViewerActions = preferences[PreferenceKeys.IMAGE_VIEWER_ACTION_ORDER]
            ?.let { parseSerializedEnumList<ToolbarAction>(it) }
            ?.let {
                it.toMutableList().apply {
                    for (action in ToolbarAction.entries) {
                        if (action !in this) {
                            add(action)
                        }
                    }
                }
            }
            ?: Prefs.DEFAULT.imageViewerActions

        val defaultStartDestination =
            preferences[PreferenceKeys.DEFAULT_START_DESTINATION]?.let { StartDestination.valueOf(it) }
                ?: Prefs.DEFAULT.defaultStartDestination
        val recommendAllRatings =
            preferences[PreferenceKeys.RECOMMEND_ALL_RATINGS] ?: Prefs.DEFAULT.recommendAllRatings
        val enabledExperiments = preferences[PreferenceKeys.ENABLED_EXPERIMENTS]?.mapNotNull {
            try {
                Experiment.valueOf(it)
            } catch (_: IllegalArgumentException) {
                null
            }
        }?.toSet() ?: Prefs.DEFAULT.enabledExperiments
        val hasVerifiedAge = preferences[PreferenceKeys.HAS_VERIFIED_AGE]
            ?: Prefs.DEFAULT.getInternalAgeVerificationStatus()
        val flagSecureMode =
            preferences[PreferenceKeys.FLAG_SECURE_MODE]?.let { FlagSecureMode.valueOf(it) }
                ?: Prefs.DEFAULT.flagSecureMode
        val unfollowedTags =
            preferences[PreferenceKeys.UNFOLLOWED_TAGS] ?: Prefs.DEFAULT.unfollowedTags
        val recommendationsTagCount = preferences[PreferenceKeys.RECOMMENDATIONS_TAG_COUNT]
            ?: Prefs.DEFAULT.recommendationsTagCount
        val recommendationsPoolSize = preferences[PreferenceKeys.RECOMMENDATIONS_POOL_SIZE]
            ?: Prefs.DEFAULT.recommendationsPoolSize
        val internalIgnoreListTimestamp = preferences[PreferenceKeys.INTERNAL_IGNORE_LIST_TIMESTAMP]
            ?: Prefs.DEFAULT.internalIgnoreListTimestamp
        val internalIgnoreList =
            preferences[PreferenceKeys.INTERNAL_IGNORE_LIST] ?: Prefs.DEFAULT.internalIgnoreList
        val autoplayVideos =
            preferences[PreferenceKeys.AUTOPLAY_VIDEOS]?.let { AutoplayVideosMode.valueOf(it) }
                ?: Prefs.DEFAULT.autoplayVideos
        val unifiedInfoSheet =
            preferences[PreferenceKeys.UNIFIED_INFO_SHEET] ?: Prefs.DEFAULT.unifiedInfoSheet
        val darkTheme = preferences[PreferenceKeys.DARK_THEME]?.let { DarkTheme.valueOf(it) }
            ?: Prefs.DEFAULT.darkTheme
        val followedTags = preferences[PreferenceKeys.FOLLOWED_TAGS] ?: Prefs.DEFAULT.followedTags
        val defaultBrowseTab =
            preferences[PreferenceKeys.DEFAULT_BROWSE_TAB]?.let { BrowseTab.valueOf(it) }
                ?: Prefs.DEFAULT.defaultBrowseTab
        val profilesForAllTags =
            preferences[PreferenceKeys.PROFILES_FOR_ALL_TAGS] ?: Prefs.DEFAULT.profilesForAllTags
        val saucenaoApiKey =
            preferences[PreferenceKeys.SAUCENAO_API_KEY] ?: Prefs.DEFAULT.saucenaoApiKey
        val saucenaoAllowNsfw =
            preferences[PreferenceKeys.SAUCENAO_ALLOW_NSFW] ?: Prefs.DEFAULT.saucenaoAllowNsfw
        val showResultsCount =
            preferences[PreferenceKeys.SHOW_RESULTS_COUNT] ?: Prefs.DEFAULT.showResultsCount

        return Prefs(
            dataSaver,
            storageLocation,
            favouriteImages,
            excludeAi,
            imageSource,
            favouritesFilter,
            lastUsedVersionCode,
            ratingsFilter,
            favouritesRatingsFilter,
            filterRatingsLocally,
            useStaggeredGrid,
            saveSearchHistory,
            searchHistory,
            useFixedLinks,
            imageBoardAuths,
            manuallyBlockedTags,
            imageViewerActions,
            defaultStartDestination,
            recommendAllRatings,
            enabledExperiments,
            hasVerifiedAge,
            flagSecureMode,
            unfollowedTags,
            recommendationsTagCount,
            recommendationsPoolSize,
            internalIgnoreListTimestamp,
            internalIgnoreList,
            autoplayVideos,
            unifiedInfoSheet,
            darkTheme,
            followedTags,
            defaultBrowseTab,
            profilesForAllTags,
            saucenaoApiKey,
            saucenaoAllowNsfw,
            showResultsCount,
        )
    }
}


// I don't know why Proguard is removing this.
@Keep
enum class ImageSource(
    @StringRes override val label: Int,
    val imageBoard: ImageBoard
) : PrefEnum<ImageSource> {
    SAFEBOORU(R.string.settings_general_content_source_safebooru, Safebooru),
    DANBOORU(R.string.settings_general_content_source_danbooru, Danbooru),
    GELBOORU(R.string.settings_general_content_source_gelbooru, Gelbooru),
    YANDERE(R.string.settings_general_content_source_yandere, Yandere),
    R34(R.string.settings_general_content_source_rule34, Rule34)
}


enum class DarkTheme(
    @StringRes override val label: Int
) : PrefEnum<DarkTheme> {
    ON(R.string.settings_appearance_dark_theme_on),
    OFF(R.string.settings_appearance_dark_theme_off),
    AUTO(R.string.settings_appearance_dark_theme_auto)
}
