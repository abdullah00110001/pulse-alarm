package com.pulsealarm.app.ui.navigation

object Routes {
    const val ONBOARDING  = "onboarding"
    const val HOME        = "home"
    const val NEW_ALARM   = "new_alarm"
    const val SOUND_PICKER= "sound_picker"
    const val GET_READY   = "get_ready/{exercise}/{reps}/{name}"
    const val EXERCISE    = "exercise/{exercise}/{reps}/{name}"
    const val RINGING     = "ringing/{exercise}/{reps}/{name}"
    const val SUCCESS     = "success/{reps}/{sec}/{score}/{alarmId}"
    const val SETTINGS    = "settings"
    const val PROGRESS    = "progress"

    fun getReady(ex: String, reps: Int, name: String) = "get_ready/$ex/$reps/${urlEnc(name)}"
    fun exercise(ex: String, reps: Int, name: String) = "exercise/$ex/$reps/${urlEnc(name)}"
    fun ringing(ex: String, reps: Int, name: String) = "ringing/$ex/$reps/${urlEnc(name)}"
    fun success(reps: Int, sec: Int, score: Int, alarmId: Long) = "success/$reps/$sec/$score/$alarmId"

    private fun urlEnc(s: String) = java.net.URLEncoder.encode(s, "UTF-8")
}
