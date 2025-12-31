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

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            intent.extras?.let {
                val channel = it.getString("channel")
                val msg = it.getString("msg")

                when (channel) {
                    "music" -> findViewById<TextView>(R.id.tv_music).text = "音樂: $msg"
                    "new" -> findViewById<TextView>(R.id.tv_new).text = "新聞: $msg"
                    "sport" -> findViewById<TextView>(R.id.tv_sport).text = "體育: $msg"
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btn_music).setOnClickListener {
            register("music")
        }

        findViewById<Button>(R.id.btn_new).setOnClickListener {
            register("new")
        }

        findViewById<Button>(R.id.btn_sport).setOnClickListener {
            register("sport")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(receiver)
    }

    private fun register(channel: String) {
        val intentFilter = IntentFilter(channel)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, intentFilter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(receiver, intentFilter)
        }

        val i = Intent(this, MyService::class.java)
        startService(i.putExtra("channel", channel))
    }
}