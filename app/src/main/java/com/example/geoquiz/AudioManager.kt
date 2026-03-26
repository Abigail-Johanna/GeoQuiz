package com.example.geoquiz

import android.content.Context
import android.media.MediaPlayer

class AudioManager private constructor(context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false

    init {
        // 初始化背景音乐
        mediaPlayer = MediaPlayer.create(context, R.raw.ricky_martin_la_copa_de_la_vida_spanish_version_1)
    }

    fun playBackgroundMusic() {
        try {
            if (mediaPlayer != null && !isPlaying) {
                mediaPlayer!!.setLooping(true) // 循环播放
                mediaPlayer!!.start()
                isPlaying = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun pauseBackgroundMusic() {
        try {
            if (mediaPlayer != null && isPlaying) {
                mediaPlayer!!.pause()
                isPlaying = false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopBackgroundMusic() {
        try {
            if (mediaPlayer != null) {
                mediaPlayer!!.stop()
                mediaPlayer!!.release()
                isPlaying = false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun resetMediaPlayer(context: Context) {
        stopBackgroundMusic()
        mediaPlayer = MediaPlayer.create(context, R.raw.ricky_martin_la_copa_de_la_vida_spanish_version_1)
    }

    companion object {
        @Volatile
        private var INSTANCE: AudioManager? = null

        fun getInstance(context: Context): AudioManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AudioManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}