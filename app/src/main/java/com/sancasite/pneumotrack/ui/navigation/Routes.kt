package com.sancasite.pneumotrack.ui.navigation

object Routes {
    const val HOME = "home"
    const val GUIDANCE = "guidance"
    const val RECORDING = "recording"

    // loading/{recordingId} and result/{recordingId}
    const val LOADING = "loading"
    const val RESULT = "result"
    const val LIST = "list"
    const val PROFILE = "profile"

    const val ARG_RECORDING_ID = "recordingId"

    fun loading(recordingId: String) = "$LOADING/$recordingId"
    fun result(recordingId: String) = "$RESULT/$recordingId"
}
