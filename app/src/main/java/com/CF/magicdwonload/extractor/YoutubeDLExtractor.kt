package com.CF.magicdwonload.extractor

import android.net.Uri
import android.util.Log
import android.util.Log.e
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.ArrayDeque
import com.CF.magicdwonload.App
import java.util.UUID

// CLASS MEDIAEXTRACTOR
class YoutubeDLExtractor : MediaExtractor {

    companion object {
        private const val TAG = "YoutubeDLExtractor"
        private const val MAX_LOG_LINES = 6

        private val PROGRESS_REGEX = Regex("([0-9.]+%)\\s+of\\s+([~0-9.a-zA-Z]+)")
        private val INTERMEDIATE_FORMAT_REGEX = Regex("\\.f\\d+\\.")
    }

    override fun isUrlValid(url: String?): Boolean {
        if (url.isNullOrBlank()) return false

        val trimmed = url.trim()
        if (trimmed.any { it.isWhitespace() || it.isISOControl() }) return false

        val parsed = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
        val scheme = parsed.scheme?.lowercase()
        val host = parsed.host

        return scheme == "https" && !host.isNullOrBlank()
    }


    // ALL MEDIA PLATFORM
    override suspend fun downloadMedia(
        url: String,
        quality: String,
        outputDir: File,
        onProgressUpdate: (Float, Long, String) -> Unit
    ): String {
        return withContext(Dispatchers.IO) {
            val taskId = "MAGIC_DL_${UUID.randomUUID()}"
            val recentLogs = ArrayDeque<String>(MAX_LOG_LINES)

            val isEngineReady = App.initResult.await()
            if (!isEngineReady) {
                return@withContext "ERROR+INIT: Mesin belum siap (YoutubeDL=${App.isYoutubeDlReady}, FFmpeg=${App.isFfmpegReady})"
            }


            try {
                if (!isUrlValid(url)) {
                    return@withContext "ERROR_VALIDASI: Tautan HTTPS tidak valid."
                }

                if (!outputDir.exists() && !outputDir.mkdirs()) {
                    return@withContext "ERROR_STORAGE: Folder tujuan tidak dapat dibuat."
                }

                val sanitizedQuality = quality
                    .replace(" ", "_")
                    .replace("(", "")
                    .replace(")", "")
                val outputTemplate = "${outputDir.absolutePath}/MagicDL_%(title)s_${sanitizedQuality}.%(ext)s"

                val request = YoutubeDLRequest(url.trim()).apply {
                    addOption("--no-update")
                    addOption("--rm-cache-dir")
                    addOption("-o", outputTemplate)
                    addOption("--merge-output-format", "mkv")
                    addOption("--embed-thumbnail")
                    addOption("--add-metadata")

                    when {
                        quality.contains("1080p") -> {
                            addOption("-f", "bestvideo[height<=1080]+bestaudio/best[height<=1080]/best")
                        }
                        quality.contains("720p") -> {
                            addOption("-f", "bestvideo[height<=720]+bestaudio/best[height<=720]/best")
                        }
                        quality.contains("480p") -> {
                            addOption("-f", "bestvideo[height<=480]+bestaudio/best[height<=480]/best")
                        }
                        quality.contains("360p") -> {
                            addOption("-f", "bestvideo[height<=360]+bestaudio/best[height<=360]/best")
                        }
                        quality.contains("320kbps") -> {
                            addOption("-f", "bestaudio/best")
                            addOption("--extract-audio")
                            addOption("--audio-format", "mp3")
                            addOption("--audio-quality", "320k")
                        }
                        quality.contains("128kbps") -> {
                            addOption("-f", "bestaudio/best")
                            addOption("--extract-audio")
                            addOption("--audio-format", "mp3")
                            addOption("--audio-quality", "128k")
                        }
                        else -> addOption("-f", "best")
                    }
                }

                var downloadStatus = "Mempersiapkan jalur unduhan..."
                var finalFilePath = ""

                val response = YoutubeDL.getInstance().execute(request, taskId) { progress, eta, line ->
                    if (!line.isNullOrBlank()) {
                        if (recentLogs.size == MAX_LOG_LINES) {
                            recentLogs.removeFirst()
                        }
                        recentLogs.addLast(line)

                        if (line.contains("[download]")) {
                            val match = PROGRESS_REGEX.find(line)
                            if (match != null) {
                                downloadStatus = "Mengunduh: ${match.groupValues[1]} dari ${match.groupValues[2]}"
                            }
                        }

                        when {
                            line.contains("Merging formats") || line.contains("[Merger]") -> {
                                downloadStatus = "Menyatukan Video & Audio (Muxing)..."
                            }
                            line.contains("[VideoConvertor]") || line.contains("Extracting audio") -> {
                                downloadStatus = "Mengonversi berkas ke MP3..."
                            }
                        }

                        when {
                            line.contains("Destination:") &&
                                    !INTERMEDIATE_FORMAT_REGEX.containsMatchIn(line) &&
                                    !line.endsWith(".part") -> {
                                finalFilePath = line.substringAfter("Destination: ").trim()
                            }
                            line.contains("Merging formats into") -> {
                                finalFilePath = line.substringAfter("into \"").substringBeforeLast("\"")
                            }
                            line.contains("has already been downloaded") -> {
                                finalFilePath = line.substringAfter("]").substringBefore(" has already").trim()
                            }
                        }
                    }
                    onProgressUpdate(progress, eta, downloadStatus)
                }

                if (response.exitCode == 0) {
                    val outputFile = File(finalFilePath)
                    if (finalFilePath.isNotBlank() && outputFile.exists()) {
                        "SUKSES|$finalFilePath"
                    } else {
                        Log.w(TAG, "Exit 0 tetapi path file tidak ditemukan: $finalFilePath")
                        "ERROR_FILE: Berkas hasil tidak ditemukan setelah proses selesai."
                    }
                } else {
                    val lastLog = recentLogs.lastOrNull().orEmpty()
                    e(TAG, "Exit code ${response.exitCode}. Log terakhir:\n${recentLogs.joinToString("\n")}")
                    "ERROR_SERVER: Kode ${response.exitCode} ($lastLog)"
                }
            } catch (e: CancellationException) {
                YoutubeDL.getInstance().destroyProcessById(taskId)
                throw e
            } catch (e: Exception) {
                e(TAG, "Exception saat menjalankan YoutubeDL", e)
                "ERROR_SYSTEM: ${e.message ?: "Terjadi kesalahan tidak dikenal"}"
            }
        }
    }
}