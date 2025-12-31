package com.example.lab14

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    // 請求權限後的結果處理
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // 如果請求代碼是 0 且所有權限都被允許，則載入地圖
        if (requestCode == 0 && grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            loadMap()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // 處理視窗邊距
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        loadMap()
    }

    // 載入地圖 Fragment
    private fun loadMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    // 地圖準備完成後的回呼
    override fun onMapReady(googleMap: GoogleMap) {
        // 檢查定位權限 (Fine Location 和 Coarse Location)
        val hasFineLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarseLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!hasFineLocation || !hasCoarseLocation) {
            // 如果沒有權限，則請求權限
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                0
            )
        } else {
            // 權限已允許，進行地圖設定
            googleMap.apply {
                isMyLocationEnabled = true // 顯示藍色定位點

                // 定義地標座標
                val location101 = LatLng(25.033611, 121.565000)
                val locationStation = LatLng(25.047924, 121.517081)
                val locationMid = LatLng(25.032728, 121.564137) // 中間點，讓線條稍微彎曲

                // 加入標記 (Marker)
                addMarker(MarkerOptions()
                    .position(location101)
                    .title("台北101")
                    .snippet("停車資訊: 101停車場"))

                addMarker(MarkerOptions()
                    .position(locationStation)
                    .title("台北車站")
                    .snippet("停車資訊: 車站地下停車場"))

                // 移動鏡頭並縮放
                moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(25.034, 121.545), 13f))

                // 繪製連接線 (Polyline)
                addPolyline(
                    PolylineOptions()
                        .add(location101)
                        .add(locationMid)
                        .add(locationStation)
                        .color(Color.BLUE)
                        .width(10f)
                )
            }
        }
    }
}