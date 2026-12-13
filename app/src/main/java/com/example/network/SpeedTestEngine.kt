package com.example.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.model.SpeedTestPhase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import kotlin.math.abs
import kotlin.math.roundToInt

data class SpeedTestUpdate(
    val phase: SpeedTestPhase,
    val progress: Float,
    val stageLabel: String,
    val liveSpeedMbps: Float = 0f,
    val pingMs: Int? = null,
    val jitterMs: Int? = null,
    val downloadMbps: Float? = null,
    val uploadMbps: Float? = null,
    val testedServerLabel: String = "Global Speed Edge",
    val errorMessage: String? = null
)

object SpeedTestEngine {

    private val pingEndpoints = listOf(
        "https://www.gstatic.com/generate_204",
        "https://clients3.google.com/generate_204",
        "https://1.1.1.1/cdn-cgi/trace"
    )

    private val downloadEndpoints = listOf(
        "https://speed.cloudflare.com/__down?bytes=6000000" to "Cloudflare Global CDN",
        "https://speed.cloudflare.com/__down?bytes=2500000" to "Cloudflare Edge",
        "https://dl.google.com/dl/android/maven2/master-index.xml" to "Google Global CDN"
    )

    private val uploadEndpoints = listOf(
        "https://speed.cloudflare.com/__up" to "Cloudflare Global CDN",
        "https://httpbin.org/post" to "HTTPBin Edge"
    )

    fun runSpeedTest(context: Context?): Flow<SpeedTestUpdate> = flow {
        if (context != null && !isNetworkConnectedSafe(context)) {
            emit(
                SpeedTestUpdate(
                    phase = SpeedTestPhase.ERROR,
                    progress = 0f,
                    stageLabel = "اتصال اینترنت یافت نشد",
                    errorMessage = "اتصال به اینترنت برقرار نیست. لطفاً Wi-Fi یا داده همراه خود را بررسی کرده و دوباره تلاش کنید."
                )
            )
            return@flow
        }

        // STAGE 1: PING & JITTER MEASUREMENT
        emit(
            SpeedTestUpdate(
                phase = SpeedTestPhase.PING,
                progress = 0.06f,
                stageLabel = "در حال سنجش پینگ و پایداری اتصال..."
            )
        )

        val pingResult = measureRealPing()
        if (pingResult == null) {
            emit(
                SpeedTestUpdate(
                    phase = SpeedTestPhase.ERROR,
                    progress = 0f,
                    stageLabel = "خطا در برقراری ارتباط با سرور تست",
                    errorMessage = "عدم دسترسی به اینترنت یا سرور تست سرعت. لطفاً اتصال شبکه را بررسی کنید و مجدداً تلاش کنید."
                )
            )
            return@flow
        }

        val (measuredPingMs, measuredJitterMs, activeEndpointLabel) = pingResult

        emit(
            SpeedTestUpdate(
                phase = SpeedTestPhase.PING,
                progress = 0.20f,
                stageLabel = "پینگ اندازه‌گیری شد: $measuredPingMs ms • شروع تست دانلود...",
                pingMs = measuredPingMs,
                jitterMs = measuredJitterMs,
                testedServerLabel = activeEndpointLabel
            )
        )

        // STAGE 2: REAL DOWNLOAD SPEED MEASUREMENT
        var finalDownloadMbps: Float? = null
        var downloadEndpointName = activeEndpointLabel
        var lastDownloadError: String? = null

        for ((urlStr, label) in downloadEndpoints) {
            currentCoroutineContext().ensureActive()
            try {
                val measured = measureDownloadStream(
                    urlString = urlStr,
                    onSample = { liveMbps, stageProgress ->
                        emit(
                            SpeedTestUpdate(
                                phase = SpeedTestPhase.DOWNLOAD,
                                progress = 0.20f + (stageProgress * 0.45f),
                                stageLabel = "در حال تست سرعت دانلود ($label)...",
                                liveSpeedMbps = liveMbps,
                                pingMs = measuredPingMs,
                                jitterMs = measuredJitterMs,
                                downloadMbps = liveMbps,
                                testedServerLabel = label
                            )
                        )
                    }
                )
                if (measured != null && measured > 0f) {
                    finalDownloadMbps = measured
                    downloadEndpointName = label
                    break
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                lastDownloadError = mapNetworkErrorToPersian(e)
            }
        }

        if (finalDownloadMbps == null) {
            emit(
                SpeedTestUpdate(
                    phase = SpeedTestPhase.ERROR,
                    progress = 0.20f,
                    stageLabel = "خطا در تست سرعت دانلود",
                    pingMs = measuredPingMs,
                    jitterMs = measuredJitterMs,
                    errorMessage = lastDownloadError
                        ?: "سرور تست دانلود پاسخ نداد. لطفاً اتصال اینترنت را بررسی کرده و دوباره تلاش کنید."
                )
            )
            return@flow
        }

        emit(
            SpeedTestUpdate(
                phase = SpeedTestPhase.UPLOAD,
                progress = 0.66f,
                stageLabel = "دانلود: $finalDownloadMbps Mbps • شروع تست آپلود...",
                liveSpeedMbps = 0f,
                pingMs = measuredPingMs,
                jitterMs = measuredJitterMs,
                downloadMbps = finalDownloadMbps,
                testedServerLabel = downloadEndpointName
            )
        )

        // STAGE 3: REAL UPLOAD SPEED MEASUREMENT
        var finalUploadMbps: Float? = null
        var lastUploadError: String? = null

        for ((urlStr, label) in uploadEndpoints) {
            currentCoroutineContext().ensureActive()
            try {
                val measured = measureUploadStream(
                    urlString = urlStr,
                    onSample = { liveMbps, stageProgress ->
                        emit(
                            SpeedTestUpdate(
                                phase = SpeedTestPhase.UPLOAD,
                                progress = 0.66f + (stageProgress * 0.32f),
                                stageLabel = "در حال تست سرعت آپلود ($label)...",
                                liveSpeedMbps = liveMbps,
                                pingMs = measuredPingMs,
                                jitterMs = measuredJitterMs,
                                downloadMbps = finalDownloadMbps,
                                uploadMbps = liveMbps,
                                testedServerLabel = downloadEndpointName
                            )
                        )
                    }
                )
                if (measured != null && measured > 0f) {
                    finalUploadMbps = measured
                    break
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                lastUploadError = mapNetworkErrorToPersian(e)
            }
        }

        if (finalUploadMbps == null) {
            emit(
                SpeedTestUpdate(
                    phase = SpeedTestPhase.COMPLETED,
                    progress = 1f,
                    stageLabel = "تست تکمیل شد (آپلود توسط شبکه محدود شد)",
                    liveSpeedMbps = finalDownloadMbps,
                    pingMs = measuredPingMs,
                    jitterMs = measuredJitterMs,
                    downloadMbps = finalDownloadMbps,
                    uploadMbps = 0f,
                    testedServerLabel = downloadEndpointName,
                    errorMessage = lastUploadError
                        ?: "سرعت دانلود و پینگ سنجیده شد، اما ارسال بسته آپلود روی این شبکه محدود شده است."
                )
            )
            return@flow
        }

        emit(
            SpeedTestUpdate(
                phase = SpeedTestPhase.COMPLETED,
                progress = 1f,
                stageLabel = "تست سرعت کامل شد • پینگ $measuredPingMs ms",
                liveSpeedMbps = finalDownloadMbps,
                pingMs = measuredPingMs,
                jitterMs = measuredJitterMs,
                downloadMbps = finalDownloadMbps,
                uploadMbps = finalUploadMbps,
                testedServerLabel = downloadEndpointName
            )
        )
    }.flowOn(Dispatchers.IO)

    private data class PingSummary(
        val avgPingMs: Int,
        val jitterMs: Int,
        val endpointLabel: String
    )

    private suspend fun measureRealPing(): PingSummary? {
        val samples = mutableListOf<Long>()
        var workingUrl: String? = null

        for (endpoint in pingEndpoints) {
            currentCoroutineContext().ensureActive()
            val firstRtt = singlePingRequest(endpoint)
            if (firstRtt != null) {
                workingUrl = endpoint
                samples.add(firstRtt)
                break
            }
        }

        val targetUrl = workingUrl ?: return null

        repeat(3) {
            currentCoroutineContext().ensureActive()
            val rtt = singlePingRequest(targetUrl)
            if (rtt != null) {
                samples.add(rtt)
            }
        }

        if (samples.isEmpty()) return null

        val avgMs = samples.average().roundToInt().coerceAtLeast(1)
        val jitterMs = if (samples.size >= 2) {
            var diffSum = 0L
            for (i in 1 until samples.size) {
                diffSum += abs(samples[i] - samples[i - 1])
            }
            (diffSum.toDouble() / (samples.size - 1)).roundToInt().coerceAtLeast(1)
        } else {
            1
        }

        val label = when {
            targetUrl.contains("1.1.1.1") -> "Cloudflare 1.1.1.1"
            targetUrl.contains("gstatic") -> "Google Global Edge"
            else -> "Global Speed Edge"
        }

        return PingSummary(avgMs, jitterMs, label)
    }

    private fun singlePingRequest(urlString: String): Long? {
        var connection: HttpURLConnection? = null
        return try {
            val startNs = System.nanoTime()
            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                useCaches = false
                defaultUseCaches = false
                connectTimeout = 4500
                readTimeout = 4500
                setRequestProperty("Cache-Control", "no-store, no-cache")
                setRequestProperty("Connection", "close")
            }
            val code = connection.responseCode
            val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
            if (code in 200..399) elapsedMs else null
        } catch (_: Exception) {
            null
        } finally {
            try {
                connection?.disconnect()
            } catch (_: Exception) {
            }
        }
    }

    private suspend fun measureDownloadStream(
        urlString: String,
        onSample: suspend (liveMbps: Float, stageProgress: Float) -> Unit
    ): Float? {
        var connection: HttpURLConnection? = null
        val maxDurationMs = 4500L
        val buffer = ByteArray(16 * 1024)
        var totalBytes = 0L
        var smoothedMbps = 0f

        try {
            val cacheBusted = if (urlString.contains("?")) {
                "$urlString&t=${System.currentTimeMillis()}"
            } else {
                "$urlString?t=${System.currentTimeMillis()}"
            }
            connection = (URL(cacheBusted).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                useCaches = false
                defaultUseCaches = false
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("Cache-Control", "no-store, no-cache")
                setRequestProperty("Accept-Encoding", "identity")
                setRequestProperty("User-Agent", "DaniVpn-SpeedTest/1.0")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                throw IOException("HTTP $code")
            }

            val startNs = System.nanoTime()
            var lastEmitNs = startNs
            var windowBytes = 0L

            connection.inputStream.use { input ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buffer)
                    if (read == -1) break

                    totalBytes += read
                    windowBytes += read

                    val nowNs = System.nanoTime()
                    val elapsedMs = (nowNs - startNs) / 1_000_000L
                    val sinceLastEmitMs = (nowNs - lastEmitNs) / 1_000_000L

                    if (sinceLastEmitMs >= 110L && elapsedMs > 0L) {
                        val totalSec = elapsedMs / 1000.0
                        val windowSec = sinceLastEmitMs / 1000.0
                        val avgMbps = ((totalBytes * 8.0) / (totalSec * 1_000_000.0)).toFloat()
                        val instantMbps = ((windowBytes * 8.0) / (windowSec * 1_000_000.0)).toFloat()

                        smoothedMbps = if (smoothedMbps == 0f) {
                            avgMbps
                        } else {
                            (smoothedMbps * 0.45f) + (instantMbps * 0.35f) + (avgMbps * 0.20f)
                        }

                        val stageProgress = (elapsedMs.toFloat() / maxDurationMs.toFloat()).coerceIn(0.05f, 0.98f)
                        onSample(roundToOneDecimal(smoothedMbps), stageProgress)

                        lastEmitNs = nowNs
                        windowBytes = 0L
                    }

                    if (elapsedMs >= maxDurationMs) break
                }
            }

            val totalElapsedSec = ((System.nanoTime() - startNs) / 1_000_000_000.0).coerceAtLeast(0.05)
            if (totalBytes <= 0L) return null
            val finalMbps = ((totalBytes * 8.0) / (totalElapsedSec * 1_000_000.0)).toFloat()
            val rounded = roundToOneDecimal(finalMbps)
            onSample(rounded, 1f)
            return rounded
        } finally {
            try {
                connection?.disconnect()
            } catch (_: Exception) {
            }
        }
    }

    private suspend fun measureUploadStream(
        urlString: String,
        onSample: suspend (liveMbps: Float, stageProgress: Float) -> Unit
    ): Float? {
        var connection: HttpURLConnection? = null
        val targetBytes = 1_500_000L
        val maxDurationMs = 3500L
        val chunk = ByteArray(16 * 1024) { idx -> (idx % 251).toByte() }
        var sentBytes = 0L
        var smoothedMbps = 0f

        try {
            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                useCaches = false
                defaultUseCaches = false
                connectTimeout = 5000
                readTimeout = 5000
                setChunkedStreamingMode(chunk.size)
                setRequestProperty("Content-Type", "application/octet-stream")
                setRequestProperty("Cache-Control", "no-store, no-cache")
                setRequestProperty("User-Agent", "DaniVpn-SpeedTest/1.0")
            }

            val startNs = System.nanoTime()
            var lastEmitNs = startNs
            var windowBytes = 0L

            connection.outputStream.use { output ->
                while (sentBytes < targetBytes) {
                    currentCoroutineContext().ensureActive()
                    val remaining = (targetBytes - sentBytes).toInt()
                    val toWrite = minOf(chunk.size, remaining)
                    output.write(chunk, 0, toWrite)
                    output.flush()

                    sentBytes += toWrite
                    windowBytes += toWrite

                    val nowNs = System.nanoTime()
                    val elapsedMs = (nowNs - startNs) / 1_000_000L
                    val sinceLastEmitMs = (nowNs - lastEmitNs) / 1_000_000L

                    if (sinceLastEmitMs >= 110L && elapsedMs > 0L) {
                        val totalSec = elapsedMs / 1000.0
                        val windowSec = sinceLastEmitMs / 1000.0
                        val avgMbps = ((sentBytes * 8.0) / (totalSec * 1_000_000.0)).toFloat()
                        val instantMbps = ((windowBytes * 8.0) / (windowSec * 1_000_000.0)).toFloat()

                        smoothedMbps = if (smoothedMbps == 0f) {
                            avgMbps
                        } else {
                            (smoothedMbps * 0.45f) + (instantMbps * 0.35f) + (avgMbps * 0.20f)
                        }

                        val bytesProgress = sentBytes.toFloat() / targetBytes.toFloat()
                        val timeProgress = elapsedMs.toFloat() / maxDurationMs.toFloat()
                        val stageProgress = maxOf(bytesProgress, timeProgress).coerceIn(0.05f, 0.96f)
                        onSample(roundToOneDecimal(smoothedMbps), stageProgress)

                        lastEmitNs = nowNs
                        windowBytes = 0L
                    }

                    if (elapsedMs >= maxDurationMs) break
                }
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                throw IOException("HTTP $code")
            }

            val totalElapsedSec = ((System.nanoTime() - startNs) / 1_000_000_000.0).coerceAtLeast(0.05)
            if (sentBytes <= 0L) return null
            val finalMbps = ((sentBytes * 8.0) / (totalElapsedSec * 1_000_000.0)).toFloat()
            val rounded = roundToOneDecimal(finalMbps)
            onSample(rounded, 1f)
            return rounded
        } finally {
            try {
                connection?.disconnect()
            } catch (_: Exception) {
            }
        }
    }

    private fun isNetworkConnectedSafe(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val network = cm.activeNetwork ?: return false
            val capabilities = cm.getNetworkCapabilities(network) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            true
        }
    }

    private fun mapNetworkErrorToPersian(error: Exception): String {
        return when (error) {
            is UnknownHostException -> "اتصال به اینترنت برقرار نیست یا DNS پاسخ نمی‌دهد. لطفاً شبکه خود را بررسی کنید."
            is SocketTimeoutException -> "زمان انتظار برای پاسخ سرور تست سرعت به پایان رسید (Timeout). لطفاً مجدداً تلاش کنید."
            is SSLException -> "خطای امنیتی SSL در اتصال به سرور تست سرعت رخ داد. لطفاً وضعیت ساعت و شبکه را بررسی کنید."
            is IOException -> "ارتباط شبکه هنگام تست سرعت قطع شد. لطفاً اتصال Wi-Fi یا داده همراه را بررسی کنید."
            else -> "خطای غیرمنتظره در تست سرعت رخ داد. لطفاً دوباره امتحان کنید."
        }
    }

    private fun roundToOneDecimal(value: Float): Float {
        if (!value.isFinite() || value < 0f) return 0f
        return ((value * 10f).roundToInt() / 10f)
    }
}
