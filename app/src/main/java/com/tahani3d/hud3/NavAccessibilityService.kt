package com.tahani3d.hud3

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class NavAccessibilityService : AccessibilityService() {
    private val supportedPackages = setOf(
        "com.google.android.apps.maps",
        "com.baladmaps",
        "org.rajman.neshan.traffic.tehran.navigator"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val packageName = event.packageName?.toString() ?: return
        if (!supportedPackages.contains(packageName)) return
        val values = ArrayList<String>()
        event.text?.forEach { values.add(it.toString()) }
        collectVisibleText(rootInActiveWindow, values, 0)
        NavState.updateNavigation(values, packageName)
    }

    private fun collectVisibleText(node: AccessibilityNodeInfo?, output: MutableList<String>, depth: Int) {
        if (node == null || depth > 14 || output.size > 100) return
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let { output.add(it) }
        node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let { output.add(it) }
        for (index in 0 until node.childCount) collectVisibleText(node.getChild(index), output, depth + 1)
    }

    override fun onInterrupt() {}
}
