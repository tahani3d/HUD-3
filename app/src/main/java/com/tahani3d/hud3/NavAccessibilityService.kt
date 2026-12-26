package com.tahani3d.hud3

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.os.Handler
import android.os.Looper

class NavAccessibilityService : AccessibilityService() {
    private val supportedPackages = setOf(
        "com.google.android.apps.maps",
        "com.baladmaps",
        "ir.balad",
        "ir.balad.maps",
        "com.balad",
        "org.rajman.neshan.traffic.tehran.navigator",
        "org.rajman.neshan",
        "ir.neshan"
    )
    private var windowManager: WindowManager? = null
    private var overlayView: HudView? = null
    private val handler = Handler(Looper.getMainLooper())
    private val refreshOverlay = object : Runnable {
        override fun run() {
            overlayView?.invalidate()
            if (overlayView != null) handler.postDelayed(this, 250L)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val packageName = event.packageName?.toString() ?: return
        if (!supportedPackages.contains(packageName)) {
            if (packageName != this.packageName && event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                removeOverlay()
            }
            return
        }
        ensureOverlay()
        val values = ArrayList<String>()
        event.text?.forEach { values.add(it.toString()) }
        collectVisibleText(event.source, values, 0)
        collectVisibleText(rootInActiveWindow, values, 0)
        windows?.forEach { window ->
            collectVisibleText(window.root, values, 0)
        }
        NavState.updateNavigation(values.distinct(), packageName)
    }

    private fun ensureOverlay() {
        if (overlayView != null || !Settings.canDrawOverlays(this)) return
        try {
            windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
            overlayView = HudView(this, true)
            val density = resources.displayMetrics.density
            val height = (280f * density).toInt()
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                height,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )
            params.gravity = Gravity.BOTTOM
            windowManager?.addView(overlayView, params)
            handler.post(refreshOverlay)
        } catch (exception: Exception) {
            overlayView = null
        }
    }

    private fun removeOverlay() {
        handler.removeCallbacks(refreshOverlay)
        try {
            overlayView?.let { windowManager?.removeView(it) }
        } catch (exception: Exception) {
        }
        overlayView = null
    }

    private fun collectVisibleText(node: AccessibilityNodeInfo?, output: MutableList<String>, depth: Int) {
        if (node == null || depth > 18 || output.size > 180) return
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let { output.add(it) }
        node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let { output.add(it) }
        for (index in 0 until node.childCount) {
            collectVisibleText(node.getChild(index), output, depth + 1)
        }
    }

    override fun onInterrupt() {
        removeOverlay()
    }

    override fun onDestroy() {
        removeOverlay()
        super.onDestroy()
    }
}