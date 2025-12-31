package com.example.lab13

import android.app.Service
import android.content.Intent
import android.os.IBinder
import kotlin.concurrent.thread

class MyService : Service() {
    private var channel = ""
    private var isRunning = false // 加入旗標來管理執行狀態

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 獲取頻道資訊
        channel = intent?.getStringExtra("channel") ?: ""

        // 如果尚未執行，則啟動新的執行緒
        if (!isRunning) {
            isRunning = true
            thread {
                try {
                    while (isRunning) {
                        Thread.sleep(1000) // 模擬耗時操作 (每秒一次)

                        // 建立並發送廣播
                        Intent(channel).apply {
                            putExtra("channel", channel)
                            putExtra("msg", "現在播放 $channel 頻道")
                            sendBroadcast(this)
                        }
                    }
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        // Service 結束時停止迴圈
        isRunning = false
    }
}