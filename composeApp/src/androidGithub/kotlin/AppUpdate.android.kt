package com.vrcn.app

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.vrcn.app.core.shared.AppConst
import com.vrcn.app.service.isNewerVersion
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.contentLength
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * GitHub 渠道的应用内更新：从 GitHub 或镜像下载新版本 APK，确认是本应用、同一签名后交给系统安装器覆盖安装。
 * 安装包放在应用私有的缓存目录，校验过的文件不会被其他应用替换。
 */
internal class ApkUpdateInstaller(context: Context) : AppUpdateInstaller {
    private val context = context.applicationContext

    override suspend fun download(
        tagName: String,
        downloadUrls: List<String>,
        onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
    ): Result<DownloadedAppUpdate> = withContext(Dispatchers.IO) {
        try {
            val source = downloadUrls.firstOrNull(::isApkDownloadUrl)
                ?: error("This release has no Android APK")
            // 没开"允许安装未知应用"就先别下：下完也装不了，白占流量
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
                throw SecurityException("This app is not allowed to install packages")
            }
            val directory = File(context.cacheDir, UPDATE_DIRECTORY)
            check(directory.isDirectory || directory.mkdirs()) { "Unable to create $directory" }
            val apk = File(directory, apkFileName(tagName))
            // 只留这个版本的安装包
            directory.listFiles()?.forEach { if (it != apk) it.delete() }
            // 上次下好但在安装器里取消了的，校验通过就直接用
            if (apk.isFile && runCatching { verifyApk(apk, tagName) }.isSuccess) {
                onProgress(apk.length(), apk.length())
            } else {
                HttpClient(OkHttp) {
                    install(HttpTimeout) {
                        connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
                        // 这么久收不到数据就当这个源断了，换下一个
                        socketTimeoutMillis = STALL_TIMEOUT_MILLIS
                    }
                }.use { client -> client.downloadFromFastestSource(source, apk, tagName, ::verifyApk, onProgress) }
            }
            Result.success(DownloadedAppUpdate(apk.path))
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: Exception) {
            Result.failure(cause)
        }
    }

    override fun install(update: DownloadedAppUpdate): Result<Unit> = runCatching {
        val apk = File(update.path)
        // 缓存可能被系统清理掉，这时要重新下载
        check(apk.isFile) { "Downloaded APK no longer exists" }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            // 没开"允许安装未知应用"：直接拉设置页让用户开，而不是把安装包交给系统安装器后无声失败
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
            throw SecurityException("This app is not allowed to install packages")
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, APK_MIME_TYPE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            },
        )
    }

    /**
     * 缓存目录里只留比当前版本新、还没装的安装包：安装器可能还在读它，用户也可能稍后再装。
     * 另外删掉 1.1.2、1.1.3 用 DownloadManager 下到外部存储的安装包；文件没了，系统会自己清掉对应的下载记录。
     */
    override fun deleteObsoletePackages() {
        File(context.cacheDir, UPDATE_DIRECTORY).listFiles()?.forEach { file ->
            val tagName = file.name.removeSurrounding(APK_NAME_PREFIX, APK_NAME_SUFFIX)
            val pendingInstall = tagName != file.name && isNewerVersion(tagName, AppConst.APP_VERSION)
            if (!pendingInstall) file.delete()
        }
        val legacyRecord = context.getSharedPreferences(LEGACY_UPDATE_PREFS, Context.MODE_PRIVATE)
        // 用过旧版应用内更新才有这份记录；没有就不碰外部存储，免得凭空建出下载目录
        if (legacyRecord.all.isEmpty()) return
        context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?.listFiles { file -> file.name.startsWith(APK_NAME_PREFIX) && file.name.endsWith(APK_NAME_SUFFIX) }
            ?.forEach(File::delete)
        context.deleteSharedPreferences(LEGACY_UPDATE_PREFS)
    }

    /**
     * 下到的必须是本应用、版本与 Release 一致、确实比已装版本新、且同一签名的安装包，
     * 否则系统不能覆盖安装：版本或签名不符时换源也不会变好，直接失败。
     */
    private fun verifyApk(apk: File, tagName: String) {
        check(apk.isFile && apk.length() > 0) { "Downloaded APK is empty" }
        check(looksLikeZip(apk)) { "Downloaded file is not a ZIP archive" }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }
        val archive = context.packageManager.getPackageArchiveInfo(apk.path, flags)
            ?: throw ApkValidationException("Downloaded file is not a valid APK")
        if (archive.packageName != context.packageName) {
            throw ApkIdentityException("Downloaded APK package does not match")
        }
        if (!matchesReleaseVersion(archive.versionName, tagName)) {
            throw ApkIdentityException("Downloaded APK version does not match release $tagName")
        }
        val installed = context.packageManager.getPackageInfo(context.packageName, flags)
        if (archive.longVersionCode <= installed.longVersionCode) {
            throw ApkIdentityException("Downloaded APK is not newer than the installed version")
        }
        if (!signatures(archive).contentDeepEquals(signatures(installed))) {
            throw ApkIdentityException("Downloaded APK signature does not match")
        }
    }
}

/** ZIP 魔数与结尾的中央目录记录：损坏的下载包在这里被拦下，而不是拖到安装器才发现。 */
internal fun looksLikeZip(file: File): Boolean = runCatching {
    if (file.length() < END_OF_CENTRAL_DIRECTORY_SIZE) return@runCatching false
    RandomAccessFile(file, "r").use { randomAccess ->
        val header = ByteArray(ZIP_SIGNATURE.size)
        if (randomAccess.read(header) != header.size ||
            header[0] != ZIP_SIGNATURE[0] || header[1] != ZIP_SIGNATURE[1]
        ) {
            return@runCatching false
        }
        // 中央目录记录后面可能挂着注释，先按注释长度回退定位记录
        randomAccess.seek(file.length() - END_OF_CENTRAL_DIRECTORY_SIZE)
        val tail = ByteArray(END_OF_CENTRAL_DIRECTORY_SIZE)
        randomAccess.readFully(tail)
        val commentLength = (tail[EOCD_COMMENT_LENGTH_OFFSET].toInt() and 0xFF) or
            ((tail[EOCD_COMMENT_LENGTH_OFFSET + 1].toInt() and 0xFF) shl 8)
        val recordOffset = file.length() - END_OF_CENTRAL_DIRECTORY_SIZE - commentLength
        if (recordOffset < 0) return@runCatching false
        randomAccess.seek(recordOffset)
        val record = ByteArray(EOCD_SIGNATURE.size)
        randomAccess.readFully(record)
        record.contentEquals(EOCD_SIGNATURE)
    }
}.getOrDefault(false)

/** 安装包里的版本名与 Release tag 是否同一版本：1.2 与 1.2.0 视为相同（versionName 常补零）。 */
internal fun matchesReleaseVersion(versionName: String?, tagName: String): Boolean {
    val archiveVersion = versionName?.trim().orEmpty()
    val expectedVersion = tagName.trim().trimStart('v', 'V')
    if (archiveVersion.isEmpty() || expectedVersion.isEmpty()) return false
    val archiveParts = archiveVersion.split('.').map { it.trim().trimStart('v', 'V').takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
    val expectedParts = expectedVersion.split('.').map { it.trim().trimStart('v', 'V').takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
    val size = maxOf(archiveParts.size, expectedParts.size)
    return (0 until size).all { index ->
        archiveParts.getOrElse(index) { 0 } == expectedParts.getOrElse(index) { 0 }
    }
}

/**
 * 把 [source] 下载到 [target]。GitHub 直连在国内常常很慢，所以同时探测直连和各个镜像，按响应先后逐个下载；
 * 某个源中途断开、长时间没有数据，或者下到的文件内容无效，就换下一个源；安装包身份不匹配时直接失败。
 * 全部可重试的源都失败时抛出汇总各源原因的异常。
 */
internal suspend fun HttpClient.downloadFromFastestSource(
    source: String,
    target: File,
    tagName: String,
    verify: (File, String) -> Unit,
    onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
): Unit = coroutineScope {
    val candidates = Channel<String>(Channel.UNLIMITED)
    // 先试自己的 CDN（国内可直连），再试 GitHub 直连和镜像
    candidates.send(cdnUrl(source))
    val probing = launch {
        downloadMirrors.map { prefix ->
            launch {
                val url = mirrorUrl(prefix, source)
                if (servesFile(url)) candidates.send(url)
            }
        }.joinAll()
        candidates.close()
    }
    val failures = mutableListOf<String>()
    for (url in candidates) {
        try {
            // 整体超时：任何源卡住都放弃换下一个（10MB 的包 3 分钟足够）
            val progress = withTimeoutOrNull(DOWNLOAD_TIMEOUT_MILLIS) {
                downloadTo(url, target, onProgress)
            } ?: throw IOException("Download timed out after ${DOWNLOAD_TIMEOUT_MILLIS / 1000}s")
            verify(target, tagName)
            onProgress(progress.downloadedBytes, progress.totalBytes)
            probing.cancel()
            return@coroutineScope
        } catch (cause: ApkIdentityException) {
            target.delete()
            throw cause
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: Exception) {
            target.delete()
            failures += "${Url(url).host}: ${cause.message ?: cause::class.simpleName}"
        }
    }
    throw IOException(
        if (failures.isEmpty()) "No APK download source is reachable"
        else "Every APK download source failed (${failures.joinToString("; ")})",
    )
}

/**
 * 下载源能否给出真正的安装包。有的镜像用不了时也回 200，内容却是一张网页（例如人机验证页）；
 * 甚至有把整个上传请求体当文件发过来的（Content-Type 仍是 APK，见 1.1.01 的线上事故）。
 * 所以不能只信 HEAD 和 MIME：用一小段 Range GET 取开头字节，确认是 ZIP 安装包。
 * 最先响应的源会马上开始下载，超时只影响慢的源，所以给得宽，免得慢网络下把能用的源全部排除。
 */
private suspend fun HttpClient.servesFile(url: String): Boolean {
    val response = try {
        withTimeoutOrNull(PROBE_TIMEOUT_MILLIS) {
            prepareGet(url) {
                header(HttpHeaders.UserAgent, USER_AGENT)
                header(HttpHeaders.Range, "bytes=0-${ZIP_SIGNATURE.size - 1}")
            }.execute()
        }
    } catch (cause: CancellationException) {
        throw cause
    } catch (cause: Exception) {
        return false
    }
    if (response == null || !response.status.isSuccess()) return false
    if (response.contentType()?.match(ContentType.Text.Html) == true) return false
    val body = response.bodyAsChannel()
    val head = ByteArray(ZIP_SIGNATURE.size)
    var read = 0
    while (read < ZIP_SIGNATURE.size) {
        val count = body.readAvailable(head, read, ZIP_SIGNATURE.size - read)
        if (count < 0) break
        read += count
    }
    body.cancel(CancellationException("APK probe finished"))
    return read == ZIP_SIGNATURE.size && head[0] == ZIP_SIGNATURE[0] && head[1] == ZIP_SIGNATURE[1] &&
        head[2] == ZIP_SIGNATURE[2] && head[3] == ZIP_SIGNATURE[3]
}

private suspend fun HttpClient.downloadTo(
    url: String,
    target: File,
    onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
): DownloadProgress = prepareGet(url) { header(HttpHeaders.UserAgent, USER_AGENT) }.execute { response ->
    check(response.status.isSuccess()) { "HTTP ${response.status.value}" }
    val total = response.contentLength()?.takeIf { it > 0 }
    val body = response.bodyAsChannel()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var downloaded = 0L
    var reported = 0L
    onProgress(0, total)
    target.outputStream().use { output ->
        while (true) {
            // 有 content-length 时读满即可结束：有些镜像不会正常关闭响应体，
            // 一直等 readAvailable 返回 -1 会卡在 99%。
            if (total != null && downloaded >= total) break
            val read = body.readAvailable(buffer)
            if (read < 0) break
            output.write(buffer, 0, read)
            downloaded += read
            if (downloaded - reported >= PROGRESS_STEP_BYTES && downloaded < (total ?: Long.MAX_VALUE)) {
                reported = downloaded
                onProgress(downloaded, total)
            }
        }
    }
    // 读满但响应体没结束的情况：补齐剩余字节
    if (total != null) {
        check(downloaded == total) {
            "Downloaded $downloaded of $total bytes"
        }
    }
    DownloadProgress(downloaded, total)
}

private data class DownloadProgress(
    val downloadedBytes: Long,
    val totalBytes: Long?,
)

/** APK 内容不完整时可以换下载源；身份不匹配时换源也不会改变结果。 */
internal open class ApkValidationException(message: String) : IOException(message)

internal class ApkIdentityException(message: String) : ApkValidationException(message)

private fun signatures(info: PackageInfo): Array<ByteArray> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        info.signingInfo?.apkContentsSigners.orEmpty().map { it.toByteArray() }.toTypedArray()
    } else {
        @Suppress("DEPRECATION")
        info.signatures.orEmpty().map { it.toByteArray() }.toTypedArray()
    }

/** 安装包按版本命名，启动清理时据此判断它是否已经装过。 */
private fun apkFileName(tagName: String) =
    APK_NAME_PREFIX + tagName.replace(Regex("[^A-Za-z0-9._-]"), "_") + APK_NAME_SUFFIX

private fun mirrorUrl(prefix: String, source: String) = if (prefix.isEmpty()) source else prefix + source

/** 自己的 Pages CDN：GitHub 下载在国内常被掐，自己的域名实测可直连。 */
private fun cdnUrl(source: String): String {
    val name = source.substringAfterLast('/')
    return "https://vrcn-heartbeat.pages.dev/apk/$name"
}
private fun isApkDownloadUrl(rawUrl: String): Boolean = runCatching {
    Url(rawUrl).encodedPath.substringAfterLast('/').endsWith(APK_NAME_SUFFIX, ignoreCase = true)
}.getOrDefault(false)
private val downloadMirrors = listOf(
    "",
    "https://gh-proxy.com/",
    "https://gh.ddlc.top/",
    "https://ghfast.top/",
    "https://gh-proxy.net/",
)
private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
private const val UPDATE_DIRECTORY = "updates"
private const val APK_NAME_PREFIX = "VRCN-"
private const val APK_NAME_SUFFIX = ".apk"

/** 1.1.2、1.1.3 的应用内更新在这里记下 DownloadManager 的下载任务。 */
private const val LEGACY_UPDATE_PREFS = "vrcn_update"
private const val USER_AGENT = "VRCN/${AppConst.APP_VERSION}"
private const val PROBE_TIMEOUT_MILLIS = 30_000L
private const val CONNECT_TIMEOUT_MILLIS = 10_000L
private const val STALL_TIMEOUT_MILLIS = 60_000L
private const val PROGRESS_STEP_BYTES = 64 * 1024L
private const val DOWNLOAD_TIMEOUT_MILLIS = 180_000L

private val ZIP_SIGNATURE = byteArrayOf(0x50, 0x4B, 0x03, 0x04)

/** ZIP 中央目录记录（EOCD）签名，与本地文件头魔数不同。 */
private val EOCD_SIGNATURE = byteArrayOf(0x50, 0x4B, 0x05, 0x06)

/** ZIP 中央目录记录（EOCD）固定 22 字节；记录与文件尾之间可能隔着注释。 */
private const val END_OF_CENTRAL_DIRECTORY_SIZE = 22

/** EOCD 里注释长度字段的位置：记录末尾起第 20、21 字节。 */
private const val EOCD_COMMENT_LENGTH_OFFSET = 20
