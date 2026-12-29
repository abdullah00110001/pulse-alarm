package com.pulsealarm.app.domain.rep

/**
 * Turns per-frame form booleans into a 0-100 score for the session.
 */
class FormEvaluator {
    private var good = 0
    private var total = 0

    fun onFrame(formOk: Boolean) {
        total++
        if (formOk) good++
    }

    fun score(): Int {
        if (total == 0) return 100
        return ((good.toFloat() / total) * 100).toInt().coerceIn(0, 100)
    }

    fun reset() {
        good = 0; total = 0
    }
}
