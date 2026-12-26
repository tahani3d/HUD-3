package com.tahani3d.hud3

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.net.Uri
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class MainActivity : Activity(), LocationListener, SensorEventListener {
    private lateinit var locationManager: LocationManager
    private lateinit var sensorManager: SensorManager
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 14, 22)
        window.navigationBarColor = android.graphics.Color.rgb(9, 14, 22)
        buildScreen()
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        requestLocation()
    }

    private fun buildScreen() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(24, 28, 24, 24)
        root.setBackgroundColor(android.graphics.Color.rgb(9, 14, 22))
        root.gravity = Gravity.CENTER_HORIZONTAL
        val title = TextView(this)
        title.text = "ناوی هاد"
        title.textSize = 34f
        title.setTextColor(android.graphics.Color.WHITE)
        title.gravity = Gravity.CENTER
        root.addView(title, LinearLayout.LayoutParams(-1, 72))
        val subtitle = TextView(this)
        subtitle.text = "نمایشگر هوشمند مسیر"
        subtitle.textSize = 15f
        subtitle.setTextColor(0xFF9BAFC4.toInt())
        subtitle.gravity = Gravity.CENTER
        root.addView(subtitle, LinearLayout.LayoutParams(-1, 36))
        status = TextView(this)
        status.text = "در انتظار دریافت موقعیت"
        status.textSize = 14f
        status.setTextColor(0xFF5CE0B5.toInt())
        status.gravity = Gravity.CENTER
        root.addView(status, LinearLayout.LayoutParams(-1, 52))
        addAction(root, "نمایشگر مسیر") {
            startActivity(Intent(this, HudActivity::class.java))
        }
        addAction(root, "فعال‌سازی نمایش روی نقشه") {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + packageName))
                startActivity(intent)
            } else {
                Toast.makeText(this, "نمایش شناور فعال است", Toast.LENGTH_SHORT).show()
            }
        }
        addAction(root, "فعال‌سازی خواندن اطلاعات نقشه") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        addAction(root, "فعال‌سازی اعلان‌های مسیریابی") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        addAction(root, "دسترسی موقعیت مکانی") { requestLocation() }
        addAction(root, "تغییر حالت آینه‌ای") {
            NavState.mirror = !NavState.mirror
            Toast.makeText(this, if (NavState.mirror) "نمایش آینه‌ای فعال شد" else "نمایش آینه‌ای غیرفعال شد", Toast.LENGTH_SHORT).show()
        }
        setContentView(root)
    }

    private fun addAction(root: LinearLayout, label: String, action: () -> Unit) {
        val button = Button(this)
        button.text = label
        button.textSize = 13f
        button.setOnClickListener { action() }
        val params = LinearLayout.LayoutParams(-1, 58)
        params.topMargin = 10
        root.addView(button, params)
    }

    private fun requestLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 10)
            return
        }
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500L, 0.5f, this)
            status.text = "موقعیت مکانی فعال است"
        } catch (exception: Exception) {
            status.text = "موقعیت مکانی در دسترس نیست"
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 10 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) requestLocation()
    }

    override fun onLocationChanged(location: Location) {
        NavState.speedKmh = location.speed * 3.6f
        if (location.hasBearing()) NavState.bearing = location.bearing
        status.text = "موقعیت مکانی فعال است"
    }

    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}
    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, statusValue: Int, extras: Bundle?) {}

    override fun onResume() {
        super.onResume()
        if (::sensorManager.isInitialized) {
            sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            }
        }
        if (::locationManager.isInitialized && checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) requestLocation()
    }

    override fun onPause() {
        super.onPause()
        if (::sensorManager.isInitialized) sensorManager.unregisterListener(this)
        if (::locationManager.isInitialized) locationManager.removeUpdates(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
            val matrix = FloatArray(9)
            val orientation = FloatArray(3)
            SensorManager.getRotationMatrixFromVector(matrix, event.values)
            SensorManager.getOrientation(matrix, orientation)
            NavState.bearing = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}