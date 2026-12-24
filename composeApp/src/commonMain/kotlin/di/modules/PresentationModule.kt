package com.vrcn.app.di.modules

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.disk.DiskCache
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import coil3.util.DebugLogger
import com.vrcn.app.presentation.screens.auth.AuthScreenModel
import com.vrcn.app.presentation.screens.activity.FriendActivityTimelineModel
import com.vrcn.app.presentation.favorites.AuthenticatedFavoriteEntrySource
import com.vrcn.app.presentation.favorites.FavoriteEntrySource
import com.vrcn.app.presentation.screens.avatar.AvatarGalleryLoader
import com.vrcn.app.presentation.screens.avatar.NetworkAvatarGalleryLoader
import com.vrcn.app.presentation.screens.avatar.AvatarCoverLimits
import com.vrcn.app.presentation.screens.avatar.AvatarDeleter
import com.vrcn.app.presentation.screens.avatar.AvatarDeletionResultStore
import com.vrcn.app.presentation.screens.avatar.AvatarEditor
import com.vrcn.app.presentation.screens.avatar.AvatarModerationSource
import com.vrcn.app.presentation.screens.avatar.AvatarFallbackSetter
import com.vrcn.app.presentation.screens.avatar.AvatarSelector
import com.vrcn.app.presentation.screens.avatar.AvatarImpostorDeletionSource
import com.vrcn.app.presentation.screens.avatar.AvatarImpostorBuilder
import com.vrcn.app.presentation.screens.avatar.AvatarProfileLoader
import com.vrcn.app.presentation.screens.avatar.AvatarProfileScreenModel
import com.vrcn.app.presentation.screens.avatar.NetworkAvatarDeleter
import com.vrcn.app.presentation.screens.avatar.NetworkAvatarEditor
import com.vrcn.app.presentation.screens.avatar.NetworkAvatarModerationSource
import com.vrcn.app.presentation.screens.avatar.NetworkAvatarFallbackSetter
import com.vrcn.app.presentation.screens.avatar.NetworkAvatarProfileLoader
import com.vrcn.app.presentation.screens.avatar.NetworkAvatarSelector
import com.vrcn.app.presentation.screens.avatar.AvatarGalleryUploader
import com.vrcn.app.presentation.screens.avatar.NetworkAvatarGalleryUploader
import com.vrcn.app.presentation.screens.avatar.NetworkAvatarImpostorDeletionSource
import com.vrcn.app.presentation.screens.avatar.NetworkAvatarImpostorBuilder
import com.vrcn.app.presentation.screens.gallery.GalleryScreenModel
import com.vrcn.app.presentation.screens.favorites.FavoritesGroupsModel
import com.vrcn.app.presentation.screens.gallery.GalleryDataSource
import com.vrcn.app.presentation.screens.gallery.GallerySelectionSessionStore
import com.vrcn.app.presentation.screens.gallery.NetworkGalleryDataSource
import com.vrcn.app.presentation.screens.gallery.editor.CropTransformCalculator
import com.vrcn.app.presentation.screens.gallery.editor.AvatarCoverCanvasSpec
import com.vrcn.app.presentation.screens.gallery.editor.DefaultPrintImageProcessor
import com.vrcn.app.presentation.screens.gallery.editor.ImageEditorSubmitter
import com.vrcn.app.presentation.screens.gallery.editor.ImageEditorTarget
import com.vrcn.app.presentation.screens.gallery.editor.NetworkImageEditorSubmitter
import com.vrcn.app.presentation.screens.gallery.editor.PrintImageEditorScreenModel
import com.vrcn.app.presentation.screens.gallery.editor.PrintImageEditorSessionStore
import com.vrcn.app.presentation.screens.gallery.editor.PrintImageLimits
import com.vrcn.app.presentation.screens.gallery.editor.PrintImageProcessor
import com.vrcn.app.presentation.screens.gallery.editor.canvasSpec
import com.vrcn.app.presentation.screens.group.GroupProfileScreenModel
import com.vrcn.app.presentation.screens.home.HomeScreenModel
import com.vrcn.app.presentation.screens.inventory.InventoryScreenModel
import com.vrcn.app.presentation.screens.meetup.MeetupCardScreenModel
import com.vrcn.app.presentation.screens.notification.NotificationCenterModel
import com.vrcn.app.presentation.screens.settings.RewardCodeScreenModel
import com.vrcn.app.presentation.screens.settings.AuthenticatedInviteMessageSlotsSource
import com.vrcn.app.presentation.screens.settings.InviteMessageSlotsModel
import com.vrcn.app.presentation.screens.settings.InviteMessageSlotsSource
import com.vrcn.app.presentation.screens.settings.PlayerModerationListScreenModel
import com.vrcn.app.presentation.screens.meetup.editor.MeetupPhotoPreparer
import com.vrcn.app.presentation.screens.meetup.editor.MeetupPhotoSelectionCoordinator
import com.vrcn.app.presentation.screens.meetup.editor.MeetupPhotoSessionStore
import com.vrcn.app.presentation.screens.home.pager.FriendListPagerModel
import com.vrcn.app.presentation.screens.home.pager.FriendLocationPagerModel
import com.vrcn.app.presentation.screens.home.pager.GroupInstancePagerModel
import com.vrcn.app.presentation.screens.home.pager.SearchListPagerModel
import com.vrcn.app.presentation.screens.user.FriendNetworkScreenModel
import com.vrcn.app.presentation.screens.user.MutualFriendsScreenModel
import com.vrcn.app.presentation.screens.user.UserProfileScreenModel
import com.vrcn.app.presentation.screens.world.RecentWorldsScreenModel
import com.vrcn.app.presentation.screens.world.WorldProfileScreenModel
import com.vrcn.app.presentation.screens.world.NetworkWorldEditor
import com.vrcn.app.presentation.screens.world.WorldEditor
import com.vrcn.app.presentation.screens.world.NetworkWorldImageEditor
import com.vrcn.app.presentation.screens.world.WorldImageEditor
import com.vrcn.app.presentation.settings.SettingsModel
import com.vrcn.app.presentation.settings.theme.ThemeColor
import com.vrcn.app.network.api.inventory.InventoryApi
import com.vrcn.app.service.AuthService
import com.vrcn.app.service.PrintUploadService
import com.vrcn.app.service.PrintUploader
import com.vrcn.app.service.FriendActivityService
import com.vrcn.app.service.FriendService
import com.vrcn.app.core.shared.SharedFlowCentre
import io.ktor.client.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import okio.FileSystem
import org.koin.core.definition.Definition
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.singleOf
import com.vrcn.app.presentation.screens.scan.QrScannerModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

private val AvatarCoverImageProcessorQualifier = named("avatar-cover-image-processor")

val presentationModule: Module = module {
    // Single so the Application side and the settings UI share one instance, and with it the
    // background monitoring report; it only holds the settings DAO and the theme color list.
    single { SettingsModel(get(), getAll()) }
    viewModelOf(::AuthScreenModel)
    viewModel { FriendActivityTimelineModel(get<FriendActivityService>()) }
    viewModel {
        HomeScreenModel(
            authService = get(),
            usersApi = get(),
            logger = get(),
            meetupCardRepository = get(),
        )
    }
    viewModel { QrScannerModel(get(), com.vrcn.app.core.shared.SharedFlowCentre.currentSession, get()) }
    viewModel {
        InventoryScreenModel(
            authService = get<AuthService>(),
            inventoryApi = get<InventoryApi>(),
            economyApi = get(),
            storeAndBundleClaimService = get(),
            accountCacheManager = get(),
        )
    }
    singleOf(::NotificationCenterModel) {
        onClose { it?.close() }
    }
    singleOf(::AuthenticatedInviteMessageSlotsSource) bind InviteMessageSlotsSource::class
    viewModel { InviteMessageSlotsModel(get()) }
    viewModelOf(::PlayerModerationListScreenModel)
    viewModel { parameters ->
        UserProfileScreenModel(
            userProfileVO = parameters.get(),
            authService = get(),
            usersApi = get(),
            profileAppearanceApi = get(),
            groupsApi = get(),
            friendService = get(),
            notificationApi = get(),
            playerChatboxModerationApi = get(),
            playerModerationApi = get(),
            logger = get(),
            instancesApi = get(),
            worldsApi = get(),
            avatarsApi = get(),
            favoriteApi = get(),
            inviteApi = get(),
            gallerySelectionSessionStore = get(),
            imageInviteRemote = get(),
            inviteMessageActionService = get(),
            userProfileCacheStore = get(),
            favoriteListCacheStore = get(),
            accountCacheManager = get(),
            friendLocationPagerModel = get(),
            friendActivityService = get(),
            boopService = get(),
            boopPrivacyService = get(),
        )
    }
    viewModelOf(::MutualFriendsScreenModel)
    viewModelOf(::FriendNetworkScreenModel)
    singleOf(::NetworkGalleryDataSource) bind GalleryDataSource::class
    viewModel { GalleryScreenModel(get(), get()) }
    single { CropTransformCalculator() }
    singleOf(::PrintImageEditorSessionStore)
    singleOf(::GallerySelectionSessionStore)
    single { MeetupPhotoSessionStore() }
    single { MeetupPhotoPreparer(get(), get()) }
    singleOf(::MeetupPhotoSelectionCoordinator)
    viewModel { parameters ->
        MeetupCardScreenModel(
            ownerUserId = parameters.get(),
            repository = get(),
            photoSessions = get(),
        )
    }
    single<PrintImageProcessor> { DefaultPrintImageProcessor(get()) }
    single<PrintImageProcessor>(AvatarCoverImageProcessorQualifier) {
        DefaultPrintImageProcessor(
            codec = get(),
            spec = AvatarCoverCanvasSpec,
            maxFileBytes = AvatarCoverLimits.MAX_FILE_BYTES.toInt(),
        )
    }
    singleOf(::PrintUploadService) bind PrintUploader::class
    singleOf(::NetworkWorldImageEditor) bind WorldImageEditor::class
    singleOf(::NetworkAvatarGalleryUploader) bind AvatarGalleryUploader::class
    single<ImageEditorSubmitter> { NetworkImageEditorSubmitter(get(), get(), get(), get(), get()) }
    viewModel { parameters ->
        val sessionId = parameters.get<String>()
        val sessionStore = get<PrintImageEditorSessionStore>()
        val session = requireNotNull(sessionStore.get(sessionId)) {
            "Print image editor session is unavailable"
        }
        PrintImageEditorScreenModel(
            source = session.source,
            prepared = session.prepared,
            croppedSource = session.croppedSource,
            calculator = get(),
            processor = when (session.target) {
                ImageEditorTarget.Print -> get()
                is ImageEditorTarget.AvatarCover -> get(AvatarCoverImageProcessorQualifier)
                is ImageEditorTarget.AvatarGallery -> DefaultPrintImageProcessor(
                    codec = get(),
                    spec = session.target.canvasSpec,
                    maxOutputBytes = PrintImageLimits.MAX_GALLERY_ENCODED_OUTPUT_BYTES,
                    limitOutputToVisibleSource = true,
                    shrinkOversizedOutput = true,
                )
                is ImageEditorTarget.WorldCover -> get(AvatarCoverImageProcessorQualifier)
                is ImageEditorTarget.Gallery -> DefaultPrintImageProcessor(
                    codec = get(),
                    spec = session.target.canvasSpec,
                    maxOutputBytes = PrintImageLimits.MAX_GALLERY_ENCODED_OUTPUT_BYTES,
                    limitOutputToVisibleSource = true,
                    shrinkOversizedOutput = true,
                )
            },
            submitter = get(),
            target = session.target,
            sessionId = sessionId,
            sessionStore = sessionStore,
        )
    }
    singleOf (::FriendLocationPagerModel)
    viewModelOf(::GroupInstancePagerModel)
    viewModelOf(::FriendListPagerModel)
    viewModelOf(::FavoritesGroupsModel)
    viewModelOf(::SearchListPagerModel)
    viewModelOf(::WorldProfileScreenModel)
    viewModel {
        GroupProfileScreenModel(
            groupsApi = get(),
            usersApi = get(),
            authService = get(),
            logger = get(),
            groupProfileCacheStore = get(),
            friends = get<FriendService>().friendState,
        )
    }
    singleOf(::AuthenticatedFavoriteEntrySource) bind FavoriteEntrySource::class
    singleOf(::NetworkAvatarProfileLoader) bind AvatarProfileLoader::class
    singleOf(::NetworkAvatarGalleryLoader) bind AvatarGalleryLoader::class
    singleOf(::NetworkAvatarSelector) bind AvatarSelector::class
    singleOf(::NetworkAvatarModerationSource) bind AvatarModerationSource::class
    singleOf(::NetworkAvatarFallbackSetter) bind AvatarFallbackSetter::class
    singleOf(::NetworkAvatarEditor) bind AvatarEditor::class
    singleOf(::NetworkAvatarDeleter) bind AvatarDeleter::class
    single { AvatarDeletionResultStore() }
    singleOf(::NetworkAvatarImpostorDeletionSource) bind AvatarImpostorDeletionSource::class
    singleOf(::NetworkAvatarImpostorBuilder) bind AvatarImpostorBuilder::class
    singleOf(::NetworkWorldEditor) bind WorldEditor::class
    viewModel {
        AvatarProfileScreenModel(
            avatarProfileLoader = get(),
            avatarSelector = get(),
            avatarModerationSource = get(),
            favoriteEntrySource = get(),
            avatarEditor = get(),
            avatarImpostorDeletionSource = get(),
            avatarImpostorBuilder = get(),
            avatarGalleryLoader = get(),
            avatarDeleter = get(),
            avatarDeletionResults = get(),
            avatarFallbackSetter = get(),
        )
    }
    viewModelOf(::RecentWorldsScreenModel)
    viewModel {
        RewardCodeScreenModel(
            redeemer = get(),
            sessions = SharedFlowCentre.currentSession,
            requestDispatcher = Dispatchers.IO,
        )
    }
    single<ImageLoader> { imageLoaderDefinition(it) }
    configThemeColor()
}

private val imageLoaderDefinition: Definition<ImageLoader> = {
    val context = get<PlatformContext>()
    ImageLoader.Builder(context)
        .components {
            add(KtorNetworkFetcherFactory(get<HttpClient>()))
        }
        .diskCache {
            DiskCache.Builder()
                .maxSizePercent(0.03)
                .directory(FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "vrcn_coil_disk_cache")
                .build()
        }
        .crossfade(500)
        .logger(DebugLogger())
        .build()
}

private fun Module.configThemeColor() {
    ThemeColor.all.forEach { themeColor ->
        single(named(themeColor.name)) { themeColor }
    }
}