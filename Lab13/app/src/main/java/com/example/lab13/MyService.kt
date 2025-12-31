package com.example.lab13

import android.app.Service
import android.content.Intent
import android.os.IBinder

class MyService : Service() {
    private var channel = ""
    private var thread: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.extras?.let {
            channel = it.getString("channel", "")
        }

        if (thread == null || !thread!!.isAlive) {
            thread = Thread {
                try {
                    while (true) {
                        Thread.sleep(1000)
                        val i = Intent(channel)
                        i.putExtra("channel", channel)
                        i.putExtra("msg", "現在播放 $channel 頻道")
                        sendBroadcast(i)
                    }
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
            thread?.start()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }
}