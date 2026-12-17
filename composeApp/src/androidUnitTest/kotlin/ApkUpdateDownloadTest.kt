package com.vrcn.app

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ApkUpdateDownloadTest {
    @Test
    fun movesToTheNextSourceWhenTheFastestOneDoesNotServeTheApk() = runBlocking {
        val apk = validApkBytes()
        val directDownloadStarted = CompletableDeferred<Unit>()
        val client = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    when (request.url.host) {
                        // 直连最先响应探测，真正下载时却回了一张 200 的人机验证网页
                        "github.com" -> if (request.headers[HttpHeaders.Range] != null) {
                            respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                        } else {
                            directDownloadStarted.complete(Unit)
                            respond("<html>challenge</html>", headers = headersOf(HttpHeaders.ContentType, "text/html"))
                        }
                        // 镜像等直连开始下载后才响应探测，保证它排在直连后面
                        "ghfast.top" -> {
                            if (request.headers[HttpHeaders.Range] != null) directDownloadStarted.await()
                            respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                        }
                        else -> respondError(HttpStatusCode.BadGateway)
                    }
                }
            }
        }
        val target = File.createTempFile("update", ".apk")
        var verified = false
        val progress = mutableListOf<Long>()
        try {
            client.downloadFromFastestSource(
                source = "https://github.com/vrcn-team/VRCN/releases/download/9.9.9/VRCN-v9.9.9.apk",
                target = target,
                tagName = "9.9.9",
                verify = { file, _ ->
                    check(file.readBytes().contentEquals(apk)) { "Not the APK" }
                    verified = true
                },
                onProgress = { downloaded, _ ->
                    if (downloaded == apk.size.toLong()) assertTrue(verified)
                    progress += downloaded
                },
            )

            assertContentEquals(apk, target.readBytes())
            assertEquals(1, progress.count { it == apk.size.toLong() })
        } finally {
            target.delete()
            client.close()
        }
    }

    @Test
    fun stopsRetryingWhenDownloadedApkHasTheWrongIdentity() = runBlocking {
        val apk = validApkBytes()
        val directProbeFinished = CompletableDeferred<Unit>()
        val downloadedHosts = mutableListOf<String>()
        val client = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    when (request.url.host) {
                        "github.com" -> if (request.headers[HttpHeaders.Range] != null) {
                            directProbeFinished.complete(Unit)
                            respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                        } else {
                            downloadedHosts += request.url.host
                            respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                        }
                        else -> {
                            if (request.headers[HttpHeaders.Range] != null) directProbeFinished.await()
                            else downloadedHosts += request.url.host
                            respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                        }
                    }
                }
            }
        }
        val target = File.createTempFile("update", ".apk")
        try {
            assertFailsWith<ApkIdentityException> {
                client.downloadFromFastestSource(
                    source = "https://github.com/vrcn-team/VRCN/releases/download/9.9.9/VRCN-v9.9.9.apk",
                    target = target,
                    tagName = "9.9.9",
                    verify = { _, _ -> throw ApkIdentityException("wrong package") },
                    onProgress = { _, _ -> },
                )
            }
            assertEquals(1, downloadedHosts.size)
        } finally {
            target.delete()
            client.close()
        }
    }

    /** 1.1.01 的线上回归：源回 200 + APK MIME，内容却是整个上传请求体——只信 HEAD/MIME 就会把它当可用源。 */
    @Test
    fun skipsSourceThatServesTheUploadRequestInsteadOfTheApk() = runBlocking {
        val apk = validApkBytes()
        val uploadBody = "--b8f11708-3b95-41e9-9688-54a835c45d62\r\n" +
            "Content-Disposition: form-data; name=\"tag_name\"\r\n\r\n1.1.01\r\n" +
            "--b8f11708-3b95-41e9-9688-54a835c45d62--\r\n".toByteArray()
        val client = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    when (request.url.host) {
                        "github.com" -> if (request.headers[HttpHeaders.Range] != null) {
                            // 坏包装体：状态码和 MIME 都像安装包，开头字节不是 ZIP 魔数
                            respond(
                                uploadBody,
                                headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE),
                            )
                        } else {
                            respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                        }
                        "ghfast.top" -> respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                        else -> respondError(HttpStatusCode.BadGateway)
                    }
                }
            }
        }
        val target = File.createTempFile("update", ".apk")
        try {
            client.downloadFromFastestSource(
                source = "https://github.com/vrcn-team/VRCN/releases/download/1.1.01/VRCN-1.1.01.apk",
                target = target,
                tagName = "1.1.01",
                verify = { file, _ -> check(file.readBytes().contentEquals(apk)) { "Not the APK" } },
                onProgress = { _, _ -> },
            )
            assertContentEquals(apk, target.readBytes())
        } finally {
            target.delete()
            client.close()
        }
    }

    @Test
    fun failsWithAggregatedReasonsWhenEverySourceServesAnInvalidApk() = runBlocking {
        val apk = validApkBytes()
        val hosts = mutableListOf<String>()
        val client = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    hosts += request.url.host
                    respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                }
            }
        }
        val target = File.createTempFile("update", ".apk")
        try {
            val error = assertFailsWith<IOException> {
                client.downloadFromFastestSource(
                    source = "https://github.com/vrcn-team/VRCN/releases/download/9.9.9/VRCN-v9.9.9.apk",
                    target = target,
                    tagName = "9.9.9",
                    verify = { _, _ -> throw ApkValidationException("not a valid APK") },
                    onProgress = { _, _ -> },
                )
            }
            assertTrue(error.message!!.startsWith("Every APK download source failed"))
            assertTrue(hosts.contains("github.com"))
        } finally {
            target.delete()
            client.close()
        }
    }

    @Test
    fun rejectsDownloadShorterThanAnnouncedSize() = runBlocking {
        val body = byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x14, 0x00, 0x00, 0x00, 0x00, 0x00)
        val client = lyingSingleSourceClient(announcedSize = 20, body = body)
        val target = File.createTempFile("update", ".apk")
        try {
            val error = assertFailsWith<IOException> {
                client.downloadFromFastestSource(
                    source = "https://github.com/vrcn-team/VRCN/releases/download/9.9.9/VRCN-v9.9.9.apk",
                    target = target,
                    tagName = "9.9.9",
                    verify = { _, _ -> },
                    onProgress = { _, _ -> },
                )
            }
            assertTrue(error.message!!.contains("of 20 bytes"), "实际错误：${error.message}")
        } finally {
            target.delete()
            client.close()
        }
    }

    @Test
    fun rejectsDownloadLongerThanAnnouncedSize() = runBlocking {
        val body = ByteArray(20)
        val client = lyingSingleSourceClient(announcedSize = 10, body = body)
        val target = File.createTempFile("update", ".apk")
        try {
            val error = assertFailsWith<IOException> {
                client.downloadFromFastestSource(
                    source = "https://github.com/vrcn-team/VRCN/releases/download/9.9.9/VRCN-v9.9.9.apk",
                    target = target,
                    tagName = "9.9.9",
                    verify = { _, _ -> },
                    onProgress = { _, _ -> },
                )
            }
            assertTrue(error.message!!.contains("of 10 bytes"), "实际错误：${error.message}")
        } finally {
            target.delete()
            client.close()
        }
    }

    @Test
    fun acceptsDownloadWithoutAnnouncedSize() = runBlocking {
        val apk = validApkBytes()
        val client = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    // 源没给 Content-Length：读到流结束就算完整，成败交给 verify
                    respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                }
            }
        }
        val target = File.createTempFile("update", ".apk")
        try {
            client.downloadFromFastestSource(
                source = "https://github.com/vrcn-team/VRCN/releases/download/9.9.9/VRCN-v9.9.9.apk",
                target = target,
                tagName = "9.9.9",
                verify = { file, _ -> check(file.readBytes().contentEquals(apk)) { "Not the APK" } },
                onProgress = { _, total -> assertFalse(total != null) },
            )
            assertContentEquals(apk, target.readBytes())
        } finally {
            target.delete()
            client.close()
        }
    }

    @Test
    fun skipsSourceThatRespondsTooManyRequests() = runBlocking {
        val apk = validApkBytes()
        val client = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    when (request.url.host) {
                        "github.com" -> if (request.headers[HttpHeaders.Range] != null) {
                            respondError(HttpStatusCode.TooManyRequests)
                        } else {
                            respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                        }
                        "ghfast.top" -> respond(apk, headers = headersOf(HttpHeaders.ContentType, APK_CONTENT_TYPE))
                        else -> respondError(HttpStatusCode.BadGateway)
                    }
                }
            }
        }
        val target = File.createTempFile("update", ".apk")
        try {
            client.downloadFromFastestSource(
                source = "https://github.com/vrcn-team/VRCN/releases/download/9.9.9/VRCN-v9.9.9.apk",
                target = target,
                tagName = "9.9.9",
                verify = { file, _ -> check(file.readBytes().contentEquals(apk)) { "Not the APK" } },
                onProgress = { _, _ -> },
            )
            assertContentEquals(apk, target.readBytes())
        } finally {
            target.delete()
            client.close()
        }
    }

    @Test
    fun looksLikeZipRejectsCorruptFiles() {
        val valid = File.createTempFile("valid", ".zip").apply {
            ZipOutputStream(outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("entry.txt"))
                zip.write(byteArrayOf(1, 2, 3))
                zip.closeEntry()
            }
        }
        val garbage = File.createTempFile("garbage", ".zip").apply { writeBytes(ByteArray(64)) }
        val truncated = File.createTempFile("truncated", ".zip").apply {
            ZipOutputStream(outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("entry.txt"))
                zip.write(byteArrayOf(1, 2, 3))
                zip.closeEntry()
            }
            // 砍掉中央目录：只剩本地文件头
            val full = readBytes()
            writeBytes(full.copyOfRange(0, full.size - 44))
        }
        try {
            assertTrue(looksLikeZip(valid))
            assertFalse(looksLikeZip(garbage))
            assertFalse(looksLikeZip(truncated))
        } finally {
            valid.delete()
            garbage.delete()
            truncated.delete()
        }
    }

    @Test
    fun matchesReleaseVersionComparesTags() {
        assertTrue(matchesReleaseVersion("1.1.01", "1.1.01"))
        assertTrue(matchesReleaseVersion("v1.2.0", "1.2"))
        assertTrue(matchesReleaseVersion("1.2", "1.2.0"))
        assertFalse(matchesReleaseVersion("1.1.6", "1.0.1"))
        assertFalse(matchesReleaseVersion(null, "1.1.01"))
        assertFalse(matchesReleaseVersion("", "1.1.01"))
        assertFalse(matchesReleaseVersion("1.1.01", ""))
    }

    /** 声明 Content-Length 为 announcedSize，响应体实际只有 body 字节：模拟截断或超长响应。 */
    private fun lyingSingleSourceClient(announcedSize: Int, body: ByteArray): HttpClient = HttpClient(MockEngine) {
        engine {
            addHandler { request ->
                respond(
                    body,
                    headers = headersOf(
                        HttpHeaders.ContentType to listOf(APK_CONTENT_TYPE),
                        HttpHeaders.ContentLength to listOf(announcedSize.toString()),
                    ),
                )
            }
        }
    }

    private fun validApkBytes(): ByteArray {
        val sink = File.createTempFile("apk", ".apk")
        sink.outputStream().use { output ->
            ZipOutputStream(output).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zip.write(byteArrayOf(0x50, 0x4B, 0x03, 0x04))
                zip.closeEntry()
            }
        }
        val bytes = sink.readBytes()
        sink.delete()
        return bytes
    }
}

private const val APK_CONTENT_TYPE = "application/vnd.android.package-archive"
