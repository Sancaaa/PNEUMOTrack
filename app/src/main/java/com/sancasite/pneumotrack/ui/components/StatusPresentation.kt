package com.sancasite.pneumotrack.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sancasite.pneumotrack.R
import com.sancasite.pneumotrack.data.db.RecordingStatus
import com.sancasite.pneumotrack.data.db.RecordingWithResult
import com.sancasite.pneumotrack.ui.theme.PneumoPalette

/** Whether a finished recording carries a pneumonia detection (drives red theme). */
fun RecordingWithResult?.isPneumonia(): Boolean =
    this?.result?.isPneumonia == true

fun RecordingWithResult?.paletteForStatus(): PneumoPalette =
    PneumoPalette.forResult(isPneumonia())

/** Human-readable status line shared by Home and the recordings list. */
@Composable
fun RecordingWithResult.statusText(): String = when (recording.status) {
    RecordingStatus.PENDING, RecordingStatus.UPLOADING -> stringResource(R.string.status_processing)
    RecordingStatus.FAILED -> stringResource(R.string.status_failed)
    RecordingStatus.SUCCESS ->
        if (result?.isPneumonia == true) stringResource(R.string.status_pneumonia)
        else stringResource(R.string.status_clear)
}
