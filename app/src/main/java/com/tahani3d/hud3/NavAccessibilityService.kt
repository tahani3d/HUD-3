package com.tahani3d.hud3

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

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

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val packageName = event.packageName?.toString() ?: return
        if (!supportedPackages.contains(packageName)) return

        val values = ArrayList<String>()
        event.text?.forEach { values.add(it.toString()) }
        collectVisibleText(event.source, values, 0)
        collectVisibleText(rootInActiveWindow, values, 0)
        windows?.forEach { window ->
            collectVisibleText(window.root, values, 0)
        }
        NavState.updateNavigation(values.distinct(), packageName)
    }

    private fun collectVisibleText(node: AccessibilityNodeInfo?, output: MutableList<String>, depth: Int) {
        if (node == null || depth > 18 || output.size > 180) return
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let { output.add(it) }
        node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let { output.add(it) }
        for (index in 0 until node.childCount) {
            collectVisibleText(node.getChild(index), output, depth + 1)
        }
    }

    override fun onInterrupt() {}
}