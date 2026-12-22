package com.CF.magicdwonload

import android.app.Application
import android.util.Log
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class App : Application() {

    companion object {
        private const val TAG = "MagicDownload"

        val initResult = CompletableDeferred<Boolean>()
        @Volatile var isYoutubeDlReady: Boolean = false
            private set
        @Volatile var isFfmpegReady: Boolean = false
            private set
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            initMediaEngines()
        }
    }

    private fun initMediaEngines() {
        isYoutubeDlReady = runCatching {
            YoutubeDL.getInstance().init(this)
        }.onFailure { e ->
            Log.e(TAG, "Gagal init YoutubeDL", e)
        }.isSuccess

        isFfmpegReady = runCatching {
            FFmpeg.getInstance().init(this)
        }.onFailure { e ->
            Log.e(TAG, "Gagal init FFmpeg", e)
        }.isSuccess

        // Aria2c.init(this) dilepas dulu karena YoutubeDLExtractor tidak memakai "--downloader libaria2c.so".
        // Jika nanti ingin dipakai, tambahkan blok runCatching terpisah untuk Aria2c di sini.

        val allCoreReady = isYoutubeDlReady && isFfmpegReady
        if (allCoreReady) {
            Log.d(TAG, "Mesin inti (YoutubeDL & FFmpeg) siap digunakan")
        } else {
            Log.w(TAG, "Status init -> YoutubeDL=$isYoutubeDlReady, FFmpeg=$isFfmpegReady")
        }
        initResult.complete(allCoreReady)
    }
}