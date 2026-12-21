package com.tahani3d.hud3

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager

class HudActivity : Activity() {
    private lateinit var hudView: HudView
    private val refresh = object : Runnable {
        override fun run() {
            if (::hudView.isInitialized) {
                hudView.invalidate()
                hudView.postDelayed(this, 250L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        hudView = HudView(this)
        setContentView(hudView)
    }

    override fun onResume() {
        super.onResume()
        if (::hudView.isInitialized) hudView.post(refresh)
    }

    override fun onPause() {
        super.onPause()
        if (::hudView.isInitialized) hudView.removeCallbacks(refresh)
    }
}
