package com.example.lab13

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    // 定義廣播接收器
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            // 從 Intent 接收資料，使用解構宣告或直接存取
            val channel = intent.getStringExtra("channel")
            val msg = intent.getStringExtra("msg")

            // 更新 UI
            when (channel) {
                "music" -> findViewById<TextView>(R.id.tv_music).text = "音樂: $msg"
                "new" -> findViewById<TextView>(R.id.tv_new).text = "新聞: $msg"
                "sport" -> findViewById<TextView>(R.id.tv_sport).text = "體育: $msg"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // 處理系統邊框
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 設定按鈕監聽器
        setupButton(R.id.btn_music, "music")
        setupButton(R.id.btn_new, "new")
        setupButton(R.id.btn_sport, "sport")
    }

    override fun onDestroy() {
        super.onDestroy()
        // 確保在 Activity 銷毀時解除註冊
        unregisterReceiver(receiver)
    }

    // 封裝按鈕設定邏輯
    private fun setupButton(buttonId: Int, channel: String) {
        findViewById<Button>(buttonId).setOnClickListener {
            register(channel)
        }
    }

    private fun register(channel: String) {
        // 註冊廣播接收器，指定過濾器 (Filter)
        val intentFilter = IntentFilter(channel)

        // 根據 Android 版本選擇正確的註冊方式 (Tiramisu, API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, intentFilter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(receiver, intentFilter)
        }

        // 啟動 Service
        Intent(this, MyService::class.java).apply {
            putExtra("channel", channel)
            startService(this)
        }
    }
}