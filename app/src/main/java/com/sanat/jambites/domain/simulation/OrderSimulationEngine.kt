package com.sanat.jambites.domain.simulation

import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.GeoPoint
import com.sanat.jambites.domain.model.JamHandoffSuggestion
import com.sanat.jambites.domain.model.Order
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.RiderInfo
import com.sanat.jambites.domain.model.RoadWaypoint
import com.sanat.jambites.domain.repository.CorridorRepository
import com.sanat.jambites.domain.repository.OrderRepository
import com.sanat.jambites.domain.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

data class OrderSimulationState(
    val orderId: String,
    val stage: OrderStage = OrderStage.PLACED,
    val isPaused: Boolean = false,
    val isAutoRunning: Boolean = false,
    val etaSeconds: Int = 220,
    val riderProgressFraction: Float = 0f,
    val rider: RiderInfo? = null,
    val userWaypointIndex: Int = 1,
    val movedDistanceMeters: Int = 0,
    val activeLayBy: RoadWaypoint? = null,
    val handoffSuggestion: JamHandoffSuggestion? = null,
    val pinError: Boolean = false,
)

/**
 * App-scoped Coroutines + StateFlow simulation engine driving active orders through
 * PLACED -> CONFIRMED -> PREPARING -> RIDER_ASSIGNED -> DISPATCHED -> NEARBY -> VERIFY_PIN -> HANDED_OVER.
 *
 * Smoothly interpolates fictional rider Arjun Verma along the active corridor's 2W bypass geometry,
 * detects >300 m jam movement to emit a Dynamic Jam-Clear Handoff suggestion, keeps normalized
 * order_items in sync via OrderRepository.updateOrderProgress, and triggers WorkManager notifications
 * on DISPATCHED, NEARBY, and HANDED_OVER.
 */
class OrderSimulationEngine(
    private val orderRepository: OrderRepository,
    private val corridorRepository: CorridorRepository,
    private val preferencesRepository: PreferencesRepository,
    private val simulationController: SimulationController,
    private val notificationScheduler: OrderNotificationScheduler,
    private val appScope: CoroutineScope,
) {
    private val _simulations = MutableStateFlow<Map<String, OrderSimulationState>>(emptyMap())
    val simulations: StateFlow<Map<String, OrderSimulationState>> = _simulations.asStateFlow()

    private val jobsByOrder = mutableMapOf<String, Job>()
    private val cachedOrders = mutableMapOf<String, Order>()
    private val cachedCorridors = mutableMapOf<String, Corridor>()

    fun observeSimulation(orderId: String): Flow<OrderSimulationState?> =
        _simulations.map { it[orderId] }

    fun startSimulation(orderId: String) {
        appScope.launch {
            val order = orderRepository.observeOrderWithEvents(orderId).firstOrNull() ?: return@launch
            val corridor = corridorRepository.observeCorridor(order.corridorId).firstOrNull()
            val prefs = preferencesRepository.preferences.firstOrNull()

            cachedOrders[orderId] = order
            if (corridor != null) cachedCorridors[order.corridorId] = corridor

            val existing = _simulations.value[orderId]
            val baseWaypointIdx = (prefs?.userWaypointIndex ?: corridor?.defaultUserWaypointIndex ?: 1)
                .coerceIn(0, ((corridor?.waypoints?.size ?: 1) - 1).coerceAtLeast(0))
            val initialLayBy = resolveInitialLayBy(order, corridor, baseWaypointIdx)
            val initialProgress = existing?.riderProgressFraction ?: defaultProgressForStage(order.stage)
            val initialEta = existing?.etaSeconds ?: defaultEtaSecondsForStage(order.stage, initialProgress)
            val initialRider = if (order.stage.ordinal >= OrderStage.RIDER_ASSIGNED.ordinal &&
                order.stage != OrderStage.CANCELLED
            ) {
                buildRiderInfo(
                    corridor = corridor,
                    targetWaypointIndex = initialLayBy?.sequenceIndex ?: baseWaypointIdx,
                    progressFraction = initialProgress,
                    etaSeconds = initialEta,
                )
            } else {
                order.rider
            }

            _simulations.update { map ->
                map + (
                    orderId to (existing?.copy(
                        stage = order.stage,
                        rider = initialRider ?: existing.rider,
                        activeLayBy = existing.activeLayBy ?: initialLayBy,
                    ) ?: OrderSimulationState(
                        orderId = orderId,
                        stage = order.stage,
                        isPaused = simulationController.isSimulationPaused.value,
                        isAutoRunning = !order.stage.isTerminal && order.stage != OrderStage.VERIFY_PIN,
                        etaSeconds = initialEta,
                        riderProgressFraction = initialProgress,
                        rider = initialRider,
                        userWaypointIndex = baseWaypointIdx,
                        movedDistanceMeters = prefs?.userMovedMeters ?: 0,
                        activeLayBy = initialLayBy,
                    ))
                )
            }

            if (order.stage.isTerminal || order.stage == OrderStage.VERIFY_PIN) {
                stopAutoLoop(orderId)
                return@launch
            }

            if (jobsByOrder[orderId]?.isActive == true) return@launch

            jobsByOrder[orderId] = appScope.launch {
                runAutoLoop(orderId)
            }
        }
    }

    private suspend fun runAutoLoop(orderId: String) {
        var elapsedInStageMs = 0L
        while (true) {
            delay(INTERPOLATION_TICK_MS)
            val state = _simulations.value[orderId] ?: break
            if (state.stage.isTerminal || state.stage == OrderStage.VERIFY_PIN) {
                updateSimState(orderId) { it.copy(isAutoRunning = false) }
                break
            }
            if (state.isPaused || simulationController.isSimulationPaused.value) {
                continue
            }

            elapsedInStageMs += INTERPOLATION_TICK_MS

            // Smooth rider movement during DISPATCHED and NEARBY
            if (state.stage == OrderStage.DISPATCHED || state.stage == OrderStage.NEARBY) {
                val targetProgress = if (state.stage == OrderStage.DISPATCHED) 0.72f else 0.96f
                val step = if (state.stage == OrderStage.DISPATCHED) 0.048f else 0.022f
                val nextProgress = (state.riderProgressFraction + step).coerceAtMost(targetProgress)
                val nextEta = computeEtaSeconds(nextProgress, state.stage)
                val order = cachedOrders[orderId]
                val corridor = order?.let { cachedCorridors[it.corridorId] }
                val targetIdx = state.activeLayBy?.sequenceIndex ?: state.userWaypointIndex
                val nextRider = buildRiderInfo(corridor, targetIdx, nextProgress, nextEta)

                updateSimState(orderId) {
                    it.copy(
                        riderProgressFraction = nextProgress,
                        etaSeconds = nextEta,
                        rider = nextRider,
                        isAutoRunning = true,
                    )
                }
            }

            if (elapsedInStageMs >= STAGE_AUTO_INTERVAL_MS) {
                elapsedInStageMs = 0L
                val currentStage = _simulations.value[orderId]?.stage ?: break
                if (currentStage.isTerminal || currentStage == OrderStage.VERIFY_PIN) break
                val nextStage = currentStage.nextSimulationStage()
                if (nextStage == OrderStage.HANDED_OVER) {
                    // Auto-loop stops at VERIFY_PIN so user can enter PIN manually.
                    updateSimState(orderId) { it.copy(isAutoRunning = false) }
                    break
                }
                transitionToStage(orderId, nextStage)
            }
        }
    }

    fun togglePause(orderId: String) {
        updateSimState(orderId) { current ->
            val nextPaused = !current.isPaused
            current.copy(
                isPaused = nextPaused,
                isAutoRunning = !nextPaused && !current.stage.isTerminal && current.stage != OrderStage.VERIFY_PIN,
            )
        }
    }

    fun advanceStage(orderId: String) {
        appScope.launch {
            ensureLoaded(orderId)
            val current = _simulations.value[orderId] ?: return@launch
            if (current.stage.isTerminal || current.stage == OrderStage.VERIFY_PIN) return@launch
            val next = current.stage.nextSimulationStage()
            if (next == OrderStage.HANDED_OVER) return@launch
            transitionToStage(orderId, next)
        }
    }

    fun jumpToVerifyPin(orderId: String) {
        appScope.launch {
            ensureLoaded(orderId)
            val current = _simulations.value[orderId] ?: return@launch
            if (current.stage.isTerminal) return@launch
            stopAutoLoop(orderId)
            transitionToStage(orderId, OrderStage.VERIFY_PIN, forceProgress = 1f)
        }
    }

    fun simulateJamJump(
        orderId: String,
        deltaMeters: Int = DEFAULT_JAM_JUMP_METERS,
    ) {
        appScope.launch {
            ensureLoaded(orderId)
            val order = cachedOrders[orderId] ?: return@launch
            val corridor = cachedCorridors[order.corridorId] ?: return@launch
            val current = _simulations.value[orderId] ?: return@launch
            if (current.stage.isTerminal) return@launch

            val maxIdx = (corridor.waypoints.size - 1).coerceAtLeast(0)
            val nextWaypointIdx = (current.userWaypointIndex + 1).coerceAtMost(maxIdx)
            val newMovedMeters = current.movedDistanceMeters + deltaMeters

            preferencesRepository.setUserProgress(
                waypointIndex = nextWaypointIdx,
                movedMeters = newMovedMeters,
            )

            val suggestedLayBy = corridor.safeLayBys
                .firstOrNull { it.sequenceIndex >= nextWaypointIdx && it.sequenceIndex != current.activeLayBy?.sequenceIndex }
                ?: corridor.nearestLayByAfter(nextWaypointIdx)

            val shouldSuggest = order.dynamicHandoffEnabled &&
                newMovedMeters >= HANDOFF_THRESHOLD_METERS &&
                suggestedLayBy != null &&
                suggestedLayBy.sequenceIndex != current.activeLayBy?.sequenceIndex

            // Keep ETA monotonically non-increasing when jumping forward in traffic so the
            // countdown pill never jumps upward while moving toward the handoff point.
            val updatedEta = current.etaSeconds
            val suggestion = if (shouldSuggest) {
                JamHandoffSuggestion(
                    originalWaypointIndex = current.userWaypointIndex,
                    suggestedLayBy = suggestedLayBy,
                    movedDistanceMeters = newMovedMeters,
                    reasonEn = "Traffic moved +${newMovedMeters} m ahead. Switching to ${suggestedLayBy.landmarkNameEn} saves ~1 min for the 2W rider.",
                    reasonHi = "ट्रैफ़िक +${newMovedMeters} मी आगे बढ़ा। ${suggestedLayBy.landmarkNameHi} पर हैंडऑफ़ करने से राइडर का ~1 मि बचेगा।",
                    accepted = false,
                )
            } else {
                current.handoffSuggestion
            }

            val updatedRider = current.rider?.copy(
                etaMinutes = ((updatedEta + 59) / 60).coerceAtLeast(1),
            )

            updateSimState(orderId) {
                it.copy(
                    userWaypointIndex = nextWaypointIdx,
                    movedDistanceMeters = newMovedMeters,
                    etaSeconds = if (shouldSuggest) updatedEta else it.etaSeconds,
                    rider = updatedRider ?: it.rider,
                    handoffSuggestion = suggestion,
                )
            }
        }
    }

    fun acceptHandoff(orderId: String) {
        appScope.launch {
            ensureLoaded(orderId)
            val current = _simulations.value[orderId] ?: return@launch
            val suggestion = current.handoffSuggestion ?: return@launch
            val newLayBy = suggestion.suggestedLayBy

            orderRepository.updateHandoffLayBy(
                orderId = orderId,
                layByNameEn = newLayBy.landmarkNameEn,
                layByNameHi = newLayBy.landmarkNameHi,
            )

            val order = cachedOrders[orderId]
            val corridor = order?.let { cachedCorridors[it.corridorId] }
            val fasterEta = (current.etaSeconds - 60).coerceAtLeast(30)
            val updatedRider = if (current.stage.ordinal >= OrderStage.RIDER_ASSIGNED.ordinal && !current.stage.isTerminal) {
                buildRiderInfo(
                    corridor = corridor,
                    targetWaypointIndex = newLayBy.sequenceIndex,
                    progressFraction = current.riderProgressFraction,
                    etaSeconds = fasterEta,
                )
            } else {
                current.rider
            }

            updateSimState(orderId) {
                it.copy(
                    activeLayBy = newLayBy,
                    handoffSuggestion = null,
                    etaSeconds = if (current.stage == OrderStage.VERIFY_PIN) 0 else fasterEta,
                    rider = updatedRider,
                )
            }
        }
    }

    fun dismissHandoff(orderId: String) {
        updateSimState(orderId) { it.copy(handoffSuggestion = null) }
    }

    fun clearPinError(orderId: String) {
        updateSimState(orderId) { it.copy(pinError = false) }
    }

    suspend fun verifyPinAndComplete(
        orderId: String,
        enteredPin: String,
    ): Boolean {
        ensureLoaded(orderId)
        val order = cachedOrders[orderId] ?: orderRepository.observeOrderWithEvents(orderId).firstOrNull()
            ?: return false
        val cleaned = enteredPin.trim()
        if (cleaned.length != 4 || cleaned != order.deliveryPin4) {
            updateSimState(orderId) { it.copy(pinError = true) }
            return false
        }

        updateSimState(orderId) { it.copy(pinError = false, isAutoRunning = false) }
        stopAutoLoop(orderId)
        transitionToStage(orderId, OrderStage.HANDED_OVER, forceProgress = 1f)
        return true
    }

    fun cancelOrder(orderId: String) {
        appScope.launch {
            ensureLoaded(orderId)
            val current = _simulations.value[orderId]
            if (current?.stage?.isTerminal == true) return@launch
            stopAutoLoop(orderId)
            updateSimState(orderId) {
                it.copy(
                    stage = OrderStage.CANCELLED,
                    isAutoRunning = false,
                    handoffSuggestion = null,
                    etaSeconds = 0,
                )
            }
            orderRepository.updateOrderProgress(
                orderId = orderId,
                stage = OrderStage.CANCELLED,
                rider = current?.rider,
                noteEn = "Order cancelled by commuter (demo).",
                noteHi = "यात्री द्वारा ऑर्डर रद्द किया गया (डेमो)।",
            )
        }
    }

    private suspend fun ensureLoaded(orderId: String) {
        if (orderId !in cachedOrders) {
            orderRepository.observeOrderWithEvents(orderId).firstOrNull()?.let { order ->
                cachedOrders[orderId] = order
                if (order.corridorId !in cachedCorridors) {
                    corridorRepository.observeCorridor(order.corridorId).firstOrNull()?.let { c ->
                        cachedCorridors[order.corridorId] = c
                    }
                }
            }
        }
        if (orderId !in _simulations.value) {
            val order = cachedOrders[orderId] ?: return
            val corridor = cachedCorridors[order.corridorId]
            val prefs = preferencesRepository.preferences.firstOrNull()
            val wpIdx = (prefs?.userWaypointIndex ?: corridor?.defaultUserWaypointIndex ?: 1)
                .coerceIn(0, ((corridor?.waypoints?.size ?: 1) - 1).coerceAtLeast(0))
            val layBy = resolveInitialLayBy(order, corridor, wpIdx)
            val progress = defaultProgressForStage(order.stage)
            val eta = defaultEtaSecondsForStage(order.stage, progress)
            val rider = if (order.stage.ordinal >= OrderStage.RIDER_ASSIGNED.ordinal &&
                order.stage != OrderStage.CANCELLED
            ) {
                buildRiderInfo(corridor, layBy?.sequenceIndex ?: wpIdx, progress, eta)
            } else {
                order.rider
            }
            _simulations.update { map ->
                map + (
                    orderId to OrderSimulationState(
                        orderId = orderId,
                        stage = order.stage,
                        isPaused = simulationController.isSimulationPaused.value,
                        isAutoRunning = false,
                        etaSeconds = eta,
                        riderProgressFraction = progress,
                        rider = rider,
                        userWaypointIndex = wpIdx,
                        movedDistanceMeters = prefs?.userMovedMeters ?: 0,
                        activeLayBy = layBy,
                    )
                )
            }
        }
    }

    private suspend fun transitionToStage(
        orderId: String,
        targetStage: OrderStage,
        forceProgress: Float? = null,
    ) {
        val current = _simulations.value[orderId] ?: return
        val order = cachedOrders[orderId] ?: return
        val corridor = cachedCorridors[order.corridorId]
        val nextProgress = forceProgress ?: defaultProgressForStage(targetStage).coerceAtLeast(current.riderProgressFraction)
        val nextEta = defaultEtaSecondsForStage(targetStage, nextProgress)
        val targetWpIdx = current.activeLayBy?.sequenceIndex ?: current.userWaypointIndex
        val nextRider = if (targetStage.ordinal >= OrderStage.RIDER_ASSIGNED.ordinal &&
            targetStage != OrderStage.CANCELLED
        ) {
            buildRiderInfo(
                corridor = corridor,
                targetWaypointIndex = targetWpIdx,
                progressFraction = nextProgress,
                etaSeconds = nextEta,
            )
        } else {
            null
        }

        val (noteEn, noteHi) = stageEventCopy(targetStage, current.activeLayBy)
        updateSimState(orderId) {
            it.copy(
                stage = targetStage,
                riderProgressFraction = nextProgress,
                etaSeconds = nextEta,
                rider = nextRider,
                isAutoRunning = !targetStage.isTerminal && targetStage != OrderStage.VERIFY_PIN && !it.isPaused,
                handoffSuggestion = if (targetStage.isTerminal) null else it.handoffSuggestion,
            )
        }

        orderRepository.updateOrderProgress(
            orderId = orderId,
            stage = targetStage,
            rider = nextRider,
            noteEn = noteEn,
            noteHi = noteHi,
        )

        if (targetStage == OrderStage.DISPATCHED ||
            targetStage == OrderStage.NEARBY ||
            targetStage == OrderStage.HANDED_OVER
        ) {
            val language = preferencesRepository.preferences.firstOrNull()?.language ?: AppLanguage.ENGLISH
            notificationScheduler.notifyStage(orderId, targetStage, language)
        }
    }

    private fun stopAutoLoop(orderId: String) {
        jobsByOrder.remove(orderId)?.cancel()
    }

    private fun updateSimState(
        orderId: String,
        transform: (OrderSimulationState) -> OrderSimulationState,
    ) {
        _simulations.update { map ->
            val current = map[orderId] ?: return@update map
            map + (orderId to transform(current))
        }
    }

    private fun resolveInitialLayBy(
        order: Order,
        corridor: Corridor?,
        userWaypointIndex: Int,
    ): RoadWaypoint? {
        if (corridor == null) return null
        if (!order.handoffLayByNameEn.isNullOrBlank()) {
            corridor.safeLayBys.firstOrNull { it.landmarkNameEn == order.handoffLayByNameEn }?.let { return it }
        }
        return corridor.nearestLayByAfter(userWaypointIndex)
    }

    private fun defaultProgressForStage(stage: OrderStage): Float = when (stage) {
        OrderStage.PLACED, OrderStage.CONFIRMED, OrderStage.PREPARING -> 0f
        OrderStage.RIDER_ASSIGNED -> 0.08f
        OrderStage.DISPATCHED -> 0.25f
        OrderStage.NEARBY -> 0.80f
        OrderStage.VERIFY_PIN, OrderStage.HANDED_OVER -> 1f
        OrderStage.CANCELLED -> 0f
    }

    private fun defaultEtaSecondsForStage(stage: OrderStage, progress: Float): Int = when (stage) {
        OrderStage.PLACED -> 420
        OrderStage.CONFIRMED -> 375
        OrderStage.PREPARING -> 310
        OrderStage.RIDER_ASSIGNED -> 260
        OrderStage.DISPATCHED -> computeEtaSeconds(progress, stage)
        OrderStage.NEARBY -> computeEtaSeconds(progress, stage)
        OrderStage.VERIFY_PIN, OrderStage.HANDED_OVER, OrderStage.CANCELLED -> 0
    }

    private fun computeEtaSeconds(progressFraction: Float, stage: OrderStage): Int {
        val remaining = (1f - progressFraction.coerceIn(0f, 1f))
        return when (stage) {
            OrderStage.NEARBY -> (remaining * 180f).roundToInt().coerceIn(15, 95)
            else -> (remaining * 300f).roundToInt().coerceIn(45, 260)
        }
    }

    private fun buildRiderInfo(
        corridor: Corridor?,
        targetWaypointIndex: Int,
        progressFraction: Float,
        etaSeconds: Int,
    ): RiderInfo {
        val targetWaypoint = corridor?.waypoints?.getOrNull(targetWaypointIndex)
            ?: corridor?.waypoints?.firstOrNull()
        val geometry = corridor?.twoWheelerBypassGeometry?.takeIf { it.size >= 2 }
            ?: corridor?.routeGeometry?.takeIf { it.size >= 2 }
            ?: listOf(GeoPoint(28.6289, 77.2195), GeoPoint(28.6129, 77.2295))

        // Rider starts at the ahead end of the corridor (vendor hub) and weaves backward along 2W bypass
        // toward the user's pinned waypoint / active lay-by.
        val targetIndexInGeo = if (targetWaypoint != null) {
            geometry.indices.minByOrNull { idx ->
                val p = geometry[idx]
                hypot(p.lat - targetWaypoint.lat, p.lng - targetWaypoint.lng)
            } ?: 0
        } else {
            0
        }

        val startIndexInGeo = geometry.lastIndex
        val pos = interpolateAlongGeometry(
            geometry = geometry,
            startIndex = startIndexInGeo,
            endIndex = targetIndexInGeo,
            fraction = progressFraction.coerceIn(0f, 1f),
        )

        return RiderInfo(
            name = RIDER_NAME,
            vehicleModel = RIDER_VEHICLE,
            plateNumber = RIDER_PLATE,
            rating = RIDER_RATING,
            phonePlaceholder = RIDER_PHONE,
            etaMinutes = ((etaSeconds + 59) / 60).coerceAtLeast(if (etaSeconds > 0) 1 else 0),
            currentLat = pos.lat,
            currentLng = pos.lng,
            progressFraction = progressFraction.coerceIn(0f, 1f),
        )
    }

    private fun interpolateAlongGeometry(
        geometry: List<GeoPoint>,
        startIndex: Int,
        endIndex: Int,
        fraction: Float,
    ): GeoPoint {
        if (geometry.isEmpty()) return GeoPoint(28.6289, 77.2195)
        if (geometry.size == 1 || startIndex == endIndex) return geometry[endIndex.coerceIn(geometry.indices)]

        val exactIdx = startIndex + (endIndex - startIndex) * fraction.coerceIn(0f, 1f)
        val lower = exactIdx.toInt().coerceIn(geometry.indices)
        val upper = if (endIndex >= startIndex) {
            (lower + 1).coerceAtMost(geometry.lastIndex)
        } else {
            (lower - 1).coerceAtLeast(0)
        }
        val t = abs(exactIdx - lower).coerceIn(0f, 1f)
        val a = geometry[lower]
        val b = geometry[upper]
        return GeoPoint(
            lat = a.lat + (b.lat - a.lat) * t,
            lng = a.lng + (b.lng - a.lng) * t,
        )
    }

    private fun stageEventCopy(
        stage: OrderStage,
        layBy: RoadWaypoint?,
    ): Pair<String, String> = when (stage) {
        OrderStage.PLACED -> "Order received on corridor (demo)." to "कॉरिडोर पर ऑर्डर मिला (डेमो)।"
        OrderStage.CONFIRMED -> "Vendor confirmed offline prices & stock." to "दुकान ने ऑफ़लाइन दाम व स्टॉक की पुष्टि की।"
        OrderStage.PREPARING -> "Packing spill-safe commuter pouch." to "लीक-प्रूफ़ कम्यूटर पैक तैयार हो रहा है।"
        OrderStage.RIDER_ASSIGNED -> "$RIDER_NAME assigned ($RIDER_VEHICLE)." to "$RIDER_NAME राइडर असाइन हुआ ($RIDER_VEHICLE)।"
        OrderStage.DISPATCHED -> "Rider took the 2W bypass lane." to "राइडर ने टू-व्हीलर बायपास लेन पकड़ी।"
        OrderStage.NEARBY -> {
            val en = layBy?.landmarkNameEn?.let { "Approaching $it." } ?: "Approaching your traffic lane."
            val hi = layBy?.landmarkNameHi?.let { "$it के पास पहुँच रहे हैं।" } ?: "आपकी लेन के पास पहुँच रहे हैं।"
            en to hi
        }
        OrderStage.VERIFY_PIN -> "Rider at handoff point — share 4-digit PIN." to "राइडर हैंडऑफ़ पर है — 4-अंकीय पिन बताएँ।"
        OrderStage.HANDED_OVER -> "Handover complete! Drive safely." to "डिलीवरी पूरी हुई! सुरक्षित ड्राइव करें।"
        OrderStage.CANCELLED -> "Order cancelled." to "ऑर्डर रद्द किया गया।"
    }

    companion object {
        const val RIDER_NAME = "Arjun Verma"
        const val RIDER_VEHICLE = "Honda Activa 6G"
        const val RIDER_PLATE = "DL 8S XX 1924"
        const val RIDER_RATING = 4.8
        const val RIDER_PHONE = "+91 98XXX X1924"

        const val DEFAULT_JAM_JUMP_METERS = 500
        const val HANDOFF_THRESHOLD_METERS = 300
        private const val STAGE_AUTO_INTERVAL_MS = 6_500L
        private const val INTERPOLATION_TICK_MS = 500L
    }
}
