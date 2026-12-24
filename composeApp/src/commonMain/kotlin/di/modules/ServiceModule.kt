package com.vrcn.app.di.modules

import com.vrcn.app.service.*
import com.vrcn.app.network.api.invite.InviteApi
import com.vrcn.app.network.websocket.WebSocketSessionRecovery
import com.vrcn.app.service.meetup.DecorationResolver
import com.vrcn.app.service.meetup.DecorationTemplateSource
import com.vrcn.app.service.meetup.DefaultMeetupCardRemoteDataSource
import com.vrcn.app.service.meetup.DefaultMeetupCardRepository
import com.vrcn.app.service.meetup.HttpMeetupRemoteBytesLoader
import com.vrcn.app.service.meetup.InventoryDecorationTemplateSource
import com.vrcn.app.service.meetup.MeetupCardRemoteDataSource
import com.vrcn.app.service.meetup.MeetupCardRepository
import com.vrcn.app.service.meetup.MeetupCurrentUserSnapshotProvider
import com.vrcn.app.service.meetup.MeetupRemoteBytesLoader
import com.vrcn.app.network.api.profile.ProfileAppearanceApi
import com.vrcn.app.storage.meetup.MeetupCardAssetStore
import com.vrcn.app.storage.meetup.MeetupProfileSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.module.Module
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose as onDefinitionClose
import com.vrcn.app.presentation.screens.scan.DefaultQrImageDecoder
import com.vrcn.app.presentation.screens.scan.QrImageDecoder

val serviceModule: Module = module {
    singleOf(::DefaultQrImageDecoder) bind QrImageDecoder::class
    singleOf(::VersionService)
    singleOf(::AuthService) {
        onClose { it?.close() }
    } bind WebSocketSessionRecovery::class
    single { UserProfileEnrichmentService(get()) }
    singleOf(::FavoriteService)
    singleOf(::FavoriteEditService)
    singleOf(::FriendService)
    singleOf(::FriendActivityService)
    singleOf(::HeartbeatService)
    singleOf(::StatisticsTransferService)
    singleOf(::FriendOnlineNotificationService)
    singleOf(::VrchatStatusNotificationService)
    singleOf(::NetworkBoopRequest) bind BoopRequest::class
    singleOf(::BoopService)
    single { BoopImageResolver(authService = get(), inventoryApi = get(), fileApi = get(), logger = get()) }
    singleOf(::NetworkBoopEmojiCatalogSource) bind BoopEmojiCatalogSource::class
    single { BoopEmojiCatalogService(source = get(), logger = get()) }
    singleOf(::NetworkRewardCodeRedeemer) bind RewardCodeRedeemer::class
    single {
        StoreAndBundleClaimService(
            authService = get(),
            economyApi = get(),
            inventoryApi = get(),
            settingsDao = get(),
            logger = get(),
        )
    } onDefinitionClose { it?.close() }
    singleOf(::NetworkBoopPrivacyRequest) bind BoopPrivacyRequest::class
    single { BoopPrivacyService(get<AuthService>(), get<BoopPrivacyRequest>()) }
    singleOf(::ImageInviteService) bind ImageInviteRemote::class
    single { InviteMessageActionService(get<AuthService>(), get<InviteApi>()) }
    singleOf(::InvitePhotoResponseService)
    singleOf(::HomeWorldService) bind HomeWorldManager::class
    singleOf(::NetworkInstanceCreationRequest) bind InstanceCreationRequest::class
    singleOf(::InstanceCreationService)
    singleOf(::WorldPlatformService)
    singleOf(::OfficialLinkService)
    singleOf(::DeviceAuthService) bind DeviceAuthGateway::class
    singleOf(::ContentReportService)
    singleOf(::AuthenticatedPlayerModerationCleanupSource) bind PlayerModerationCleanupSource::class
    singleOf(::HttpMeetupRemoteBytesLoader) bind MeetupRemoteBytesLoader::class
    singleOf(::InventoryDecorationTemplateSource) bind DecorationTemplateSource::class
    singleOf(::DecorationResolver)
    singleOf(::DefaultMeetupCardRemoteDataSource) bind MeetupCardRemoteDataSource::class
    single<MeetupCardRepository> {
        val authService = get<AuthService>()
        val featureScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val assetStore = get<MeetupCardAssetStore>()
        // 上次写素材时被杀进程会留下 .tmp 孤儿，卡片功能首次装配时扫一遍。
        featureScope.launch { assetStore.sweepAbandonedTemporaryFiles() }
        DefaultMeetupCardRepository(
            configDao = get(),
            assetStore = assetStore,
            remote = get(),
            decorationResolver = get(),
            accountCacheManager = get(),
            currentUserSnapshotProvider = MeetupCurrentUserSnapshotProvider { ownerId ->
                authService.currentUserState.value
                    ?.takeIf { it.id == ownerId }
                    ?.let { user ->
                        MeetupProfileSnapshot(
                            displayName = user.displayName,
                            avatarUrl = user.iconUrl,
                            pronouns = user.pronouns.orEmpty(),
                            languages = user.speakLanguages,
                            status = user.status.value,
                            statusDescription = user.statusDescription,
                            links = user.bioLinks,
                        )
                    }
            },
            scope = featureScope,
        )
    }
}
