package com.sancasite.pneumotrack.work

import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.ForegroundInfo
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import androidx.core.app.NotificationCompat
import com.sancasite.pneumotrack.PneumoApp
import com.sancasite.pneumotrack.R
import com.sancasite.pneumotrack.data.repository.RecordingRepository.UploadOutcome
import com.sancasite.pneumotrack.notification.ResultNotifier
import java.util.concurrent.TimeUnit

/**
 * Uploads one recording and stores its result. Retries on transient network
 * failure (constraint + exponential backoff); gives up on permanent errors.
 */
class UploadResultWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val repository = (appContext as PneumoApp).container.recordingRepository

    override suspend fun doWork(): Result {
        val recordingId = inputData.getString(KEY_RECORDING_ID)
            ?: return Result.failure()

        return when (val outcome = repository.uploadAndAnalyze(recordingId)) {
            is UploadOutcome.Success -> {
                ResultNotifier.notifySuccess(
                    applicationContext,
                    recordingId,
                    isPneumonia = outcome.prediction.equals("Pneumonia", ignoreCase = true)
                )
                Result.success()
            }

            is UploadOutcome.RetryableFailure -> {
                if (runAttemptCount < MAX_ATTEMPTS) {
                    Result.retry()
                } else {
                    repository.markStatus(
                        recordingId,
                        com.sancasite.pneumotrack.data.db.RecordingStatus.FAILED
                    )
                    ResultNotifier.notifyFailure(applicationContext, recordingId)
                    Result.failure()
                }
            }

            is UploadOutcome.PermanentFailure -> {
                ResultNotifier.notifyFailure(applicationContext, recordingId)
                Result.failure()
            }
        }
    }

    /** Used if the expedited job runs as a foreground service (quota fallback). */
    override suspend fun getForegroundInfo(): ForegroundInfo {
        ResultNotifier.ensureChannel(applicationContext)
        val notification = NotificationCompat.Builder(applicationContext, ResultNotifier.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(applicationContext.getString(R.string.notif_uploading_title))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(FOREGROUND_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(FOREGROUND_ID, notification)
        }
    }

    companion object {
        const val KEY_RECORDING_ID = "recordingId"
        private const val MAX_ATTEMPTS = 5
        private const val FOREGROUND_ID = 42

        /** Enqueues a unique upload job keyed by recording id (KEEP avoids dupes). */
        fun enqueue(context: Context, recordingId: String) {
            val request = OneTimeWorkRequestBuilder<UploadResultWorker>()
                .setInputData(workDataOf(KEY_RECORDING_ID to recordingId))
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
                .addTag(TAG)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniqueWork(recordingId, ExistingWorkPolicy.KEEP, request)
        }

        const val TAG = "upload_result"
    }
}
