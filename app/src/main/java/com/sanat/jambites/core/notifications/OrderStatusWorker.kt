package com.sanat.jambites.core.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.simulation.OrderNotificationScheduler

/**
 * Lightweight WorkManager worker posting localized order-stage notifications with a
 * deep-link PendingIntent back into OrderTracking(orderId).
 */
class OrderStatusWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val orderId = inputData.getString(KEY_ORDER_ID) ?: return Result.failure()
        val stageName = inputData.getString(KEY_STAGE) ?: return Result.failure()
        val languageTag = inputData.getString(KEY_LANGUAGE) ?: AppLanguage.ENGLISH.bcp47Tag

        val stage = runCatching { OrderStage.valueOf(stageName) }.getOrNull()
            ?: return Result.failure()
        val language = AppLanguage.fromTag(languageTag)

        NotificationHelper.showOrderStageNotification(
            context = applicationContext,
            orderId = orderId,
            stage = stage,
            language = language,
        )
        return Result.success()
    }

    companion object {
        const val KEY_ORDER_ID = "key_order_id"
        const val KEY_STAGE = "key_stage"
        const val KEY_LANGUAGE = "key_language"

        fun enqueue(
            context: Context,
            orderId: String,
            stage: OrderStage,
            language: AppLanguage,
        ) {
            if (stage != OrderStage.DISPATCHED &&
                stage != OrderStage.NEARBY &&
                stage != OrderStage.HANDED_OVER
            ) {
                return
            }
            if (!NotificationHelper.hasNotificationPermission(context)) return

            val request = OneTimeWorkRequestBuilder<OrderStatusWorker>()
                .setInputData(
                    workDataOf(
                        KEY_ORDER_ID to orderId,
                        KEY_STAGE to stage.name,
                        KEY_LANGUAGE to language.bcp47Tag,
                    ),
                )
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "order_status_${orderId}_${stage.name}",
                ExistingWorkPolicy.REPLACE,
                request,
            )
        }
    }
}

class WorkManagerOrderNotificationScheduler(
    private val context: Context,
) : OrderNotificationScheduler {
    override fun notifyStage(
        orderId: String,
        stage: OrderStage,
        language: AppLanguage,
    ) {
        OrderStatusWorker.enqueue(
            context = context,
            orderId = orderId,
            stage = stage,
            language = language,
        )
    }
}
