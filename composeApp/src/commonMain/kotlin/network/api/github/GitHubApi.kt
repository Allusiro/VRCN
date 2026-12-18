package com.vrcn.app.network.api.github

import com.vrcn.app.network.api.github.data.ReleaseData
import com.vrcn.app.network.extensions.checkSuccess
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.http.*

class GitHubApi(
    private val client: HttpClient
) {

    suspend fun latestRelease(releaseUrl: String): Result<ReleaseData> =
        runCatching {
            client.get(releaseUrl) {
                if (url.host == "api.github.com") {
                    githubAuthToken()?.let { token ->
                        header(HttpHeaders.Authorization, "Bearer $token")
                    }
                }
            }.checkSuccess<ReleaseData>()
        }

}
