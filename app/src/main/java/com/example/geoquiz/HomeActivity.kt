package com.example.geoquiz

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {
    
    private lateinit var startQuizButton: Button
    private lateinit var audioManager: AudioManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        audioManager = AudioManager.getInstance(this)
        
        startQuizButton = findViewById(R.id.start_quiz_button)
        
        startQuizButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }
    
    override fun onResume() {
        super.onResume()
        // 在主页时播放背景音乐
        audioManager.playBackgroundMusic()
    }
    
    override fun onPause() {
        super.onPause()
        // 暂停背景音乐
        audioManager.pauseBackgroundMusic()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // 清理音频资源
        audioManager.stopBackgroundMusic()
    }
}