package com.mobile.tracker.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityEvent
import com.mobile.tracker.parser.ParserRegistry
import com.mobile.tracker.repository.TransactionRepository

class TransactionAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        serviceInfo = serviceInfo.apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            notificationTimeout = 300
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        val parser = ParserRegistry.getParser(pkg) ?: return

        val root = rootInActiveWindow ?: return
        try {
            val found = parser.parse(root)
            found.forEach { TransactionRepository.add(it) }
        } finally {
            root.recycle()
        }
    }

    override fun onInterrupt() = Unit
}
