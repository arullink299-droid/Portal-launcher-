package com.example.vpnswitcher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

class AppWatcherService : AccessibilityService() {

    // watchedPkg — какое приложение отслеживаем, targetLabel — как называется запускаемое приложение
    private data class Rule(val watchedPkg: String, val targetLabel: String)

    private val rules = listOf(
        Rule("com.anthropic.claude", "КИБЕРПОРТАЛ // X"),
        // Если ассистент открывается через приложение Google, добавь
        // Rule("com.google.android.googlequicksearchbox", "PORTAL TOR") —
        // но тогда оно будет запускаться и при обычном поиске Google.
        Rule("com.google.android.apps.bard", "PORTAL TOR"),
    )

    // Сколько ждать, пока запущенное приложение стартует, прежде чем вернуть Claude/Gemini на экран
    private val returnDelayMs = 2500L

    // Не запускать одно и то же приложение чаще, чем раз в 5 минут
    private val cooldownMs = 5 * 60 * 1000L
    private val lastLaunch = mutableMapOf<String, Long>()
    private val handler = Handler(Looper.getMainLooper())

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        val rule = rules.firstOrNull { it.watchedPkg == pkg } ?: return

        val now = SystemClock.elapsedRealtime()
        val last = lastLaunch[rule.targetLabel]
        if (last != null && now - last < cooldownMs) return

        val launch = findLaunchIntent(rule.targetLabel) ?: return
        lastLaunch[rule.targetLabel] = now
        startActivity(launch)

        // Через паузу возвращаем Claude/Gemini на передний план
        packageManager.getLaunchIntentForPackage(rule.watchedPkg)?.let { back ->
            back.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            handler.postDelayed({ startActivity(back) }, returnDelayMs)
        }
    }

    // Ищет установленное приложение по названию (без учёта регистра)
    private fun findLaunchIntent(label: String): Intent? {
        val pm = packageManager
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val match = pm.queryIntentActivities(main, 0).firstOrNull {
            it.loadLabel(pm).toString().trim().equals(label, ignoreCase = true)
        } ?: return null
        return Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setClassName(match.activityInfo.packageName, match.activityInfo.name)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
