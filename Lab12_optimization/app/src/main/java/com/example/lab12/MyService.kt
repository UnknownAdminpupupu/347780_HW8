package com.example.lab12

import android.app.Service
import android.content.Intent
import android.os.IBinder
import kotlin.concurrent.thread

class MyService : Service() {

    override fun onCreate() {
        super.onCreate()

        // 使用 Kotlin 內建的 thread 函式，更簡潔
        thread {
            try {
                Thread.sleep(3000) // 延遲 3 秒

                // 啟動 SecActivity
                Intent(this, SecActivity::class.java).apply {
                    // 因為是從 Service 啟動 Activity，必須加入此旗標
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(this)
                }
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }
}