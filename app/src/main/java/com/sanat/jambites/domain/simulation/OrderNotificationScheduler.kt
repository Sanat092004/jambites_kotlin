package com.sanat.jambites.domain.simulation

import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.domain.model.OrderStage

/**
 * Abstraction keeping [OrderSimulationEngine] independent of Android/WorkManager APIs.
 */
interface OrderNotificationScheduler {
    fun notifyStage(
        orderId: String,
        stage: OrderStage,
        language: AppLanguage,
    )
}
