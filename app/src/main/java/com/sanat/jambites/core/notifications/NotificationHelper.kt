package com.sanat.jambites.core.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sanat.jambites.MainActivity
import com.sanat.jambites.R
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.domain.model.OrderStage
import java.util.Locale

object NotificationHelper {
    const val CHANNEL_ID_ORDER_UPDATES = "jambites_order_updates"
    const val EXTRA_ORDER_ID = "extra_order_id"

    fun ensureOrderUpdatesChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID_ORDER_UPDATES)
        if (existing != null) return

        val channel = NotificationChannel(
            CHANNEL_ID_ORDER_UPDATES,
            context.getString(R.string.notification_channel_order_updates),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_order_updates_desc)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showOrderStageNotification(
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
        if (!hasNotificationPermission(context)) return

        ensureOrderUpdatesChannel(context)

        val localizedContext = localizedContextFor(context, language)
        val (titleRes, bodyRes) = when (stage) {
            OrderStage.DISPATCHED -> R.string.notif_dispatched_title to R.string.notif_dispatched_body
            OrderStage.NEARBY -> R.string.notif_nearby_title to R.string.notif_nearby_body
            OrderStage.HANDED_OVER -> R.string.notif_handed_over_title to R.string.notif_handed_over_body
            OrderStage.PLACED,
            OrderStage.CONFIRMED,
            OrderStage.PREPARING,
            OrderStage.RIDER_ASSIGNED,
            OrderStage.VERIFY_PIN,
            OrderStage.CANCELLED,
            -> return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ORDER_ID, orderId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            orderId.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_ORDER_UPDATES)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(localizedContext.getString(titleRes, orderId))
            .setContentText(localizedContext.getString(bodyRes, orderId))
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(localizedContext.getString(bodyRes, orderId)),
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(
                notificationIdFor(orderId, stage),
                notification,
            )
        }
    }

    private fun notificationIdFor(orderId: String, stage: OrderStage): Int =
        (orderId.hashCode() * 31 + stage.ordinal) and 0x7FFFFFFF

    private fun localizedContextFor(context: Context, language: AppLanguage): Context {
        val locale = Locale.forLanguageTag(language.bcp47Tag)
        val config = android.content.res.Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }
}
