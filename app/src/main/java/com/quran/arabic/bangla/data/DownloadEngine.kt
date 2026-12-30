package com.quran.arabic.bangla.data

import android.os.StatFs
import kotlinx.coroutines.delay
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

/**
 * High-speed, resilient HTTP downloader with:
 * - Automatic retries with exponential backoff
 * - HTTP Range resume support for large files (.part)
 * - 64 KB buffered streams for minimal syscall overhead
 * - Transparent GZIP decompression for JSON/text endpoints
 * - Free storage verification via StatFs
 */
object DownloadEngine {
    private const val BUFFER_SIZE = 65_536
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 30_000
    private const val MAX_RETRIES = 4
    private const val USER_AGENT = "QuranArabicBangla/1.0 (Android; reliable-downloader)"

    /** Returns true if the directory's filesystem has at least [requiredBytes] free. */
    fun hasEnoughStorage(directory: File, requiredBytes: Long): Boolean {
        return try {
            val target = if (directory.exists()) directory else directory.parentFile ?: return true
            if (!target.exists()) target.mkdirs()
            val stat = StatFs(target.absolutePath)
            stat.availableBytes >= requiredBytes
        } catch (_: Exception) {
            true
        }
    }

    /** Returns available space in megabytes for display in friendly warnings. */
    fun availableSpaceMb(directory: File): Long {
        return try {
            val target = if (directory.exists()) directory else directory.parentFile ?: return -1L
            if (!target.exists()) target.mkdirs()
            StatFs(target.absolutePath).availableBytes / (1024L * 1024L)
        } catch (_: Exception) {
            -1L
        }
    }

    /**
     * Downloads a remote file to [target] with retries, exponential backoff, 64KB buffering,
     * and optional HTTP Range resume using [target].part.
     * Returns the final file size in bytes.
     */
    @Throws(IOException::class)
    suspend fun downloadFileWithRetry(
        remoteUrl: String,
        target: File,
        minValidBytes: Long = 1L,
        supportsResume: Boolean = false,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): Long {
        if (target.exists() && target.length() >= minValidBytes) {
            return target.length()
        }
        target.parentFile?.mkdirs()
        val part = File("${target.path}.part")

        var lastError: IOException? = null
        for (attempt in 1..MAX_RETRIES) {
            try {
                return executeFileDownload(
                    remoteUrl = remoteUrl,
                    target = target,
                    part = part,
                    minValidBytes = minValidBytes,
                    supportsResume = supportsResume,
                    onProgress = onProgress
                )
            } catch (e: IOException) {
                lastError = e
                // Don't retry permanent client errors (except 408 timeout / 429 rate-limit)
                val msg = e.message ?: ""
                if (msg.startsWith("HTTP 404") || msg.startsWith("HTTP 403") || msg.startsWith("HTTP 401")) {
                    throw e
                }
                if (attempt < MAX_RETRIES) {
                    val backoffMs = 500L * (1L shl (attempt - 1)) // 500ms, 1s, 2s
                    delay(backoffMs)
                }
            }
        }
        throw lastError ?: IOException("ডাউনলোড ব্যর্থ হয়েছে")
    }

    @Throws(IOException::class)
    private fun executeFileDownload(
        remoteUrl: String,
        target: File,
        part: File,
        minValidBytes: Long,
        supportsResume: Boolean,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit
    ): Long {
        val existingBytes = if (supportsResume && part.exists()) part.length() else 0L
        val connection = (URL(remoteUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = true
            useCaches = false
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Connection", "keep-alive")
            setRequestProperty("Accept-Encoding", "identity")
            if (existingBytes > 0L) {
                setRequestProperty("Range", "bytes=$existingBytes-")
            }
        }

        try {
            val code = connection.responseCode
            val isResumed = (code == HttpURLConnection.HTTP_PARTIAL && existingBytes > 0L)

            if (code == 416 && existingBytes >= minValidBytes) {
                // Server reports file is already fully downloaded inside .part
                if (!part.renameTo(target)) {
                    throw IOException("ফাইল সেভ করা যায়নি")
                }
                return target.length()
            }

            if (code != HttpURLConnection.HTTP_OK && !isResumed) {
                if (code == 416) part.delete()
                throw IOException("HTTP $code")
            }

            val contentLength = connection.contentLengthLong
            val totalExpected = when {
                isResumed && contentLength >= 0 -> existingBytes + contentLength
                !isResumed && contentLength >= 0 -> contentLength
                else -> -1L
            }

            var received = if (isResumed) existingBytes else 0L
            var lastReport = received

            if (isResumed) {
                onProgress(received, totalExpected)
            }

            BufferedInputStream(connection.inputStream, BUFFER_SIZE).use { input ->
                BufferedOutputStream(FileOutputStream(part, isResumed), BUFFER_SIZE).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        received += read
                        if (received - lastReport >= 65_536L || (totalExpected > 0 && received == totalExpected)) {
                            onProgress(received, totalExpected)
                            lastReport = received
                        }
                    }
                    output.flush()
                }
            }

            if (totalExpected >= 0 && received != totalExpected) {
                // Keep .part when supportsResume is true so next retry resumes seamlessly
                if (!supportsResume) part.delete()
                throw IOException("অসম্পূর্ণ ডাউনলোড ($received/$totalExpected)")
            }
            if (received < minValidBytes) {
                part.delete()
                throw IOException("ফাইলটি অসম্পূর্ণ বা খালি")
            }
            if (!part.renameTo(target)) {
                throw IOException("ফাইল সেভ করা যায়নি")
            }
            return received
        } catch (e: IOException) {
            if (!supportsResume) part.delete()
            throw e
        } finally {
            connection.disconnect()
        }
    }

    /**
     * Fetches small-to-medium text/JSON payloads with GZIP compression & retry backoff.
     * Returns null when HTTP 404 is returned and [allowNotFound] is true.
     */
    @Throws(IOException::class)
    suspend fun downloadBytesWithRetry(
        remoteUrl: String,
        allowNotFound: Boolean = false
    ): ByteArray? {
        var lastError: IOException? = null
        for (attempt in 1..MAX_RETRIES) {
            val conn = (URL(remoteUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Connection", "keep-alive")
                setRequestProperty("Accept-Encoding", "gzip")
            }
            try {
                val code = conn.responseCode
                if (code == HttpURLConnection.HTTP_NOT_FOUND && allowNotFound) {
                    return null
                }
                if (code != HttpURLConnection.HTTP_OK) {
                    val err = IOException("HTTP $code")
                    if (code == HttpURLConnection.HTTP_NOT_FOUND || code == HttpURLConnection.HTTP_FORBIDDEN) {
                        throw err
                    }
                    throw err
                }
                val isGzip = conn.contentEncoding?.contains("gzip", ignoreCase = true) == true
                val rawStream = if (isGzip) GZIPInputStream(conn.inputStream, BUFFER_SIZE) else conn.inputStream
                return BufferedInputStream(rawStream, BUFFER_SIZE).use { it.readBytes() }
            } catch (e: IOException) {
                lastError = e
                val msg = e.message ?: ""
                if (msg.startsWith("HTTP 404") || msg.startsWith("HTTP 403")) {
                    throw e
                }
                if (attempt < MAX_RETRIES) {
                    delay(450L * (1L shl (attempt - 1)))
                }
            } finally {
                conn.disconnect()
            }
        }
        throw lastError ?: IOException("ডাটা ডাউনলোড ব্যর্থ হয়েছে")
    }
}
