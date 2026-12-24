package com.vrcn.app.service

import com.vrcn.app.network.api.avatars.AvatarsApi
import com.vrcn.app.network.api.avatars.data.AvatarData
import com.vrcn.app.network.api.groups.GroupsApi
import com.vrcn.app.network.api.groups.data.GroupData
import com.vrcn.app.network.api.users.UsersApi
import com.vrcn.app.network.api.users.data.UserData
import com.vrcn.app.network.api.worlds.WorldsApi
import com.vrcn.app.network.api.worlds.data.WorldData
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import kotlinx.coroutines.CancellationException

internal enum class OfficialLinkType(
    internal val pathSegment: String,
    internal val idPrefix: String,
) {
    User("user", "usr_"),
    World("world", "wrld_"),
    Group("group", "grp_"),
    Avatar("avatar", "avtr_"),
}

internal data class OfficialLinkTarget(
    val type: OfficialLinkType,
    val id: String,
)

internal sealed interface OfficialLinkContent {
    data class User(val data: UserData) : OfficialLinkContent
    data class World(val data: WorldData) : OfficialLinkContent
    data class Group(val data: GroupData) : OfficialLinkContent
    data class Avatar(val data: AvatarData) : OfficialLinkContent
}

private const val VRCHAT_LINK_HOST = "vrchat.com"

private val officialLinkHosts = setOf(VRCHAT_LINK_HOST, "www.vrchat.com")

private const val LEGACY_USER_ID_PATTERN = "[A-Za-z0-9]{10}"
private val legacyUserIdPattern = Regex(LEGACY_USER_ID_PATTERN)

private val clipboardContentIdPattern = run {
    val prefixes = OfficialLinkType.entries.joinToString("|") { it.idPrefix }
    Regex("""(?:^|[^A-Za-z0-9_-])((?:$prefixes)[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12})(?![A-Za-z0-9_-])""")
}

private val clipboardLegacyUserLinkPattern = run {
    val hosts = officialLinkHosts.joinToString("|") { Regex.escape(it) }
    Regex("""(?:^|[^A-Za-z0-9_+./?=&%#@-])(?i:https\\?://(?:$hosts))/home/user/($LEGACY_USER_ID_PATTERN)/?(?![A-Za-z0-9_/%-])""")
}

/** Finds the first prefixed UUID, with legacy user IDs accepted in trusted profile links. */
internal fun parseOfficialClipboardTarget(value: String): OfficialLinkTarget? {
    clipboardContentIdPattern.find(value)?.let { return parseOfficialId(it.groupValues[1]) }
    return clipboardLegacyUserLinkPattern.find(value)
        ?.let { OfficialLinkTarget(OfficialLinkType.User, it.groupValues[1]) }
}

/** Parses a standalone ID for a VRChat content type that VRCN can open. */
internal fun parseOfficialId(value: String): OfficialLinkTarget? {
    val id = value.trim()
    val type = OfficialLinkType.entries.firstOrNull { id.startsWith(it.idPrefix) }
        ?: return null
    return type.targetFor(id)
}

/** Parses public VRChat profile and world launch URLs, checking the host and content ID. */
internal fun parseOfficialLink(value: String): OfficialLinkTarget? {
    val url = runCatching { Url(value.trim()) }.getOrNull() ?: return null
    if (url.protocol != URLProtocol.HTTPS) return null
    if (url.host != "vrchat.com" && url.host != "www.vrchat.com") return null

    val path = url.encodedPath
    if (path == "/home/launch") {
        val worldId = url.parameters.getAll("worldId")?.singleOrNull() ?: return null
        return OfficialLinkType.World.targetFor(worldId)
    }

    val segments = path.split('/').filter(String::isNotEmpty)
    if (segments.size != 3 || segments[0] != "home") return null
    val type = OfficialLinkType.entries.firstOrNull { it.pathSegment == segments[1] }
        ?: return null
    return type.targetFor(segments[2])
}

private fun OfficialLinkType.targetFor(id: String): OfficialLinkTarget? =
    id.takeIf {
        Regex("$idPrefix[A-Za-z0-9-]+").matches(it) ||
            (this == OfficialLinkType.User && legacyUserIdPattern.matches(it))
    }?.let { OfficialLinkTarget(type = this, id = it) }

internal class OfficialLinkService(
    private val usersApi: UsersApi,
    private val worldsApi: WorldsApi,
    private val groupsApi: GroupsApi,
    private val avatarsApi: AvatarsApi,
    private val authService: AuthService,
) {
    suspend fun resolve(target: OfficialLinkTarget): Result<OfficialLinkContent> {
        val result = authService.reTryAuthCatching {
            when (target.type) {
                OfficialLinkType.User -> OfficialLinkContent.User(usersApi.fetchUser(target.id))
                OfficialLinkType.World -> OfficialLinkContent.World(worldsApi.getWorldById(target.id))
                OfficialLinkType.Group -> OfficialLinkContent.Group(
                    groupsApi.fetchGroup(target.id, includeRoles = true)
                )
                OfficialLinkType.Avatar -> OfficialLinkContent.Avatar(
                    avatarsApi.getAvatarById(target.id)
                )
            }
        }
        result.exceptionOrNull()?.let { if (it is CancellationException) throw it }
        return result
    }
}