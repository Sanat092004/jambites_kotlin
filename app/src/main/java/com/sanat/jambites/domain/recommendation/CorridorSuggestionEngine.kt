package com.sanat.jambites.domain.recommendation

import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.OrderItem
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import java.util.Locale

enum class SuggestionReasonKind {
    EXACT_REORDER,
    SIMILAR_PAST_ITEM,
    SAME_CATEGORY_HISTORY,
    EXPRESS_UNDER_99,
    POPULAR_AHEAD,
}

data class CorridorSuggestion(
    val product: Product,
    val vendor: Vendor,
    val score: Double,
    val reasonKind: SuggestionReasonKind,
    val matchedItemNameEn: String? = null,
    val matchedItemNameHi: String? = null,
    val distanceAheadMeters: Int = vendor.distanceAheadMeters,
)

data class CorridorSuggestionResult(
    val items: List<CorridorSuggestion>,
    val isColdStart: Boolean,
)

/**
 * Pure-Kotlin offline suggestion engine combining real Room HANDED_OVER history with
 * active corridor eligibility, proximity, express status, and jam context.
 *
 * Score = 0.45 * HistoryAffinity + 0.25 * Recency + 0.20 * LocationFit + 0.10 * CorridorContext
 */
object CorridorSuggestionEngine {

    private const val WEIGHT_HISTORY = 0.45
    private const val WEIGHT_RECENCY = 0.25
    private const val WEIGHT_LOCATION = 0.20
    private const val WEIGHT_CONTEXT = 0.10

    private const val DAY_MS = 24L * 60L * 60L * 1000L
    private val NON_WORD_REGEX = Regex("[^\\p{L}\\p{M}\\p{N}\\s]+")

    private val BROAD_TAGS = setOf(
        "under99", "hot", "cold", "rx", "nppa", "generic", "substitute", "otc",
        "bottle", "cup", "pack", "strip", "fresh", "quick", "classic",
    )

    private val GENERIC_NAME_WORDS = setOf(
        "the", "and", "with", "hot", "cold", "fresh", "classic", "chilled", "spiced",
        "mini", "cup", "bottle", "pack", "strip", "combo", "box", "express", "ready",
        "drink", "roll", "rolls", "2", "1", "500mg", "625", "40", "1l", "ml",
        "गरम", "ठंडा", "ठंडी", "कप", "बोतल", "पैक", "स्ट्रिप",
    )

    fun rankSuggestions(
        activeCorridorId: String,
        severity: JamSeverity,
        allProducts: List<Product>,
        allVendors: List<Vendor>,
        completedOrderItems: List<OrderItem>,
        nowEpochMs: Long = System.currentTimeMillis(),
        maxItems: Int = 5,
    ): CorridorSuggestionResult {
        val vendorsById = allVendors.associateBy { it.id }
        val productsById = allProducts.associateBy { it.id }

        // 1. Hard eligibility gate: only in-stock items from open vendors ahead on the active corridor.
        val eligibleCandidates = allProducts.mapNotNull { product ->
            if (!product.inStock) return@mapNotNull null
            val vendor = vendorsById[product.vendorId] ?: return@mapNotNull null
            if (!vendor.isOpen) return@mapNotNull null
            if (vendor.corridorId != activeCorridorId) return@mapNotNull null
            if (vendor.distanceAheadMeters < 0) return@mapNotNull null
            product to vendor
        }

        if (eligibleCandidates.isEmpty()) {
            return CorridorSuggestionResult(items = emptyList(), isColdStart = completedOrderItems.isEmpty())
        }

        val validHistory = completedOrderItems.filter {
            it.status == OrderStage.HANDED_OVER && it.completedAtEpochMs != null
        }

        // 2. Cold-start fallback when zero HANDED_OVER orders exist.
        if (validHistory.isEmpty()) {
            val rankedColdStart = eligibleCandidates
                .map { (product, vendor) ->
                    val loc = locationFitScore(vendor)
                    val ctx = corridorContextScore(product, vendor, severity)
                    val under99Bonus = if (product.priceInr <= 99.0) 0.25 else 0.0
                    val rxPenalty = if (product.isPrescriptionRequired) -0.15 else 0.0
                    val total = (0.55 * loc + 0.30 * ctx + under99Bonus + rxPenalty).coerceIn(0.0, 1.0)
                    val reason = if (vendor.isExpress && product.priceInr <= 99.0) {
                        SuggestionReasonKind.EXPRESS_UNDER_99
                    } else {
                        SuggestionReasonKind.POPULAR_AHEAD
                    }
                    CorridorSuggestion(
                        product = product,
                        vendor = vendor,
                        score = total,
                        reasonKind = reason,
                        distanceAheadMeters = vendor.distanceAheadMeters,
                    )
                }
                .sortedWith(
                    compareByDescending<CorridorSuggestion> { it.score }
                        .thenBy { it.distanceAheadMeters }
                        .thenBy { it.product.priceInr },
                )

            return CorridorSuggestionResult(
                items = pickDiverseTop(rankedColdStart, maxItems),
                isColdStart = true,
            )
        }

        // Precompute repeat counts and latest timestamps from HANDED_OVER order_items.
        val exactCounts = validHistory.groupingBy { it.productId }.eachCount()
        val exactLatestMs = validHistory
            .groupBy { it.productId }
            .mapValues { (_, list) -> list.mapNotNull { it.completedAtEpochMs }.maxOrNull() ?: 0L }

        // 3. Weighted composite scoring over eligible candidates.
        val scored = eligibleCandidates.map { (product, vendor) ->
            val historyEval = evaluateHistoryMatch(
                candidate = product,
                history = validHistory,
                productsById = productsById,
                exactCounts = exactCounts,
                exactLatestMs = exactLatestMs,
            )

            val recency = if (historyEval.matchedEpochMs > 0L) {
                recencyScore(nowEpochMs - historyEval.matchedEpochMs)
            } else {
                0.0
            }
            val locationFit = locationFitScore(vendor)
            val contextScore = corridorContextScore(product, vendor, severity)

            val total = (
                WEIGHT_HISTORY * historyEval.affinity +
                    WEIGHT_RECENCY * recency +
                    WEIGHT_LOCATION * locationFit +
                    WEIGHT_CONTEXT * contextScore
                ).coerceIn(0.0, 1.0)

            CorridorSuggestion(
                product = product,
                vendor = vendor,
                score = total,
                reasonKind = historyEval.reasonKind,
                matchedItemNameEn = historyEval.matchedNameEn,
                matchedItemNameHi = historyEval.matchedNameHi,
                distanceAheadMeters = vendor.distanceAheadMeters,
            )
        }.sortedWith(
            compareByDescending<CorridorSuggestion> { it.score }
                .thenBy { it.distanceAheadMeters }
                .thenBy { it.product.priceInr },
        )

        return CorridorSuggestionResult(
            items = pickDiverseTop(scored, maxItems),
            isColdStart = false,
        )
    }

    private fun evaluateHistoryMatch(
        candidate: Product,
        history: List<OrderItem>,
        productsById: Map<String, Product>,
        exactCounts: Map<String, Int>,
        exactLatestMs: Map<String, Long>,
    ): HistoryEvaluation {
        // Strongest match: exact productId previously HANDED_OVER
        val exactCount = exactCounts[candidate.id] ?: 0
        if (exactCount > 0) {
            val affinity = (0.78 + (exactCount - 1) * 0.11).coerceAtMost(1.0)
            return HistoryEvaluation(
                affinity = affinity,
                matchedEpochMs = exactLatestMs[candidate.id] ?: 0L,
                reasonKind = SuggestionReasonKind.EXACT_REORDER,
                matchedNameEn = candidate.nameEn,
                matchedNameHi = candidate.nameHi,
            )
        }

        val candidateKeywords = meaningfulKeywords(candidate.nameEn)
        val candidateTags = candidate.tags.map { it.lowercase(Locale.ROOT) }.filter { it !in BROAD_TAGS }.toSet()

        var bestEval = HistoryEvaluation(
            affinity = 0.0,
            matchedEpochMs = 0L,
            reasonKind = if (candidate.priceInr <= 99.0) {
                SuggestionReasonKind.EXPRESS_UNDER_99
            } else {
                SuggestionReasonKind.POPULAR_AHEAD
            },
        )

        history.forEach { pastItem ->
            val pastEpochMs = pastItem.completedAtEpochMs ?: return@forEach
            val pastProduct = productsById[pastItem.productId]
            val pastKeywords = pastProduct?.let { meaningfulKeywords(it.nameEn) }.orEmpty()
            val pastTags = pastItem.tags.map { it.lowercase(Locale.ROOT) }.filter { it !in BROAD_TAGS }.toSet()

            val sharedKeyword = candidateKeywords.firstOrNull { it in pastKeywords }
            val sharedTag = candidateTags.firstOrNull { it in pastTags }

            val candidateEval = when {
                sharedKeyword != null -> HistoryEvaluation(
                    affinity = 0.72,
                    matchedEpochMs = pastEpochMs,
                    reasonKind = SuggestionReasonKind.SIMILAR_PAST_ITEM,
                    matchedNameEn = sharedKeyword.replaceFirstChar { it.uppercase() },
                    matchedNameHi = pastProduct?.nameHi ?: sharedKeyword,
                )
                sharedTag != null -> HistoryEvaluation(
                    affinity = 0.56,
                    matchedEpochMs = pastEpochMs,
                    reasonKind = SuggestionReasonKind.SIMILAR_PAST_ITEM,
                    matchedNameEn = pastProduct?.nameEn ?: sharedTag.replaceFirstChar { it.uppercase() },
                    matchedNameHi = pastProduct?.nameHi ?: sharedTag,
                )
                pastItem.category == candidate.category -> HistoryEvaluation(
                    affinity = 0.34,
                    matchedEpochMs = pastEpochMs,
                    reasonKind = SuggestionReasonKind.SAME_CATEGORY_HISTORY,
                    matchedNameEn = pastProduct?.nameEn,
                    matchedNameHi = pastProduct?.nameHi,
                )
                else -> null
            }

            if (candidateEval != null && (
                candidateEval.affinity > bestEval.affinity ||
                    (candidateEval.affinity == bestEval.affinity && candidateEval.matchedEpochMs > bestEval.matchedEpochMs)
                )
            ) {
                bestEval = candidateEval
            }
        }

        return bestEval
    }

    private fun recencyScore(ageMs: Long): Double = when {
        ageMs <= DAY_MS -> 1.0
        ageMs <= 7L * DAY_MS -> 0.70
        ageMs <= 30L * DAY_MS -> 0.40
        else -> 0.15
    }

    private fun locationFitScore(vendor: Vendor): Double {
        val proximity = 1.0 - (vendor.distanceAheadMeters / 2500.0).coerceIn(0.0, 1.0)
        val expressBonus = if (vendor.isExpress) 0.35 else 0.0
        return (0.65 * proximity + expressBonus).coerceIn(0.0, 1.0)
    }

    private fun corridorContextScore(
        product: Product,
        vendor: Vendor,
        severity: JamSeverity,
    ): Double = when (severity) {
        JamSeverity.STANDSTILL, JamSeverity.HEAVY -> {
            val affordable = if (product.priceInr <= 99.0) 0.55 else 0.15
            val fastPrep = if (vendor.prepTimeMinutes <= 5) 0.45 else if (vendor.prepTimeMinutes <= 8) 0.25 else 0.05
            (affordable + fastPrep).coerceIn(0.0, 1.0)
        }
        JamSeverity.MODERATE, JamSeverity.CLEAR -> {
            val affordable = if (product.priceInr <= 99.0) 0.40 else 0.15
            val fastPrep = if (vendor.prepTimeMinutes <= 8) 0.30 else 0.10
            val verified = if (vendor.offlinePriceVerified) 0.30 else 0.0
            (affordable + fastPrep + verified).coerceIn(0.0, 1.0)
        }
    }

    private fun meaningfulKeywords(raw: String): Set<String> =
        raw.lowercase(Locale.ROOT)
            .replace(NON_WORD_REGEX, " ")
            .split(' ')
            .map { it.trim() }
            .filter { it.length >= 3 && it !in GENERIC_NAME_WORDS }
            .toSet()

    /**
     * Picks up to [maxItems] keeping variety across vendors (max 2 items from the same vendor
     * on the first pass, filling remaining slots if needed).
     */
    private fun pickDiverseTop(
        ranked: List<CorridorSuggestion>,
        maxItems: Int,
    ): List<CorridorSuggestion> {
        val picked = mutableListOf<CorridorSuggestion>()
        val vendorCounts = mutableMapOf<String, Int>()
        val overflow = mutableListOf<CorridorSuggestion>()

        for (candidate in ranked) {
            if (picked.size >= maxItems) break
            val count = vendorCounts[candidate.vendor.id] ?: 0
            if (count < 2) {
                picked.add(candidate)
                vendorCounts[candidate.vendor.id] = count + 1
            } else {
                overflow.add(candidate)
            }
        }
        for (extra in overflow) {
            if (picked.size >= maxItems) break
            picked.add(extra)
        }
        return picked
    }

    private data class HistoryEvaluation(
        val affinity: Double,
        val matchedEpochMs: Long,
        val reasonKind: SuggestionReasonKind,
        val matchedNameEn: String? = null,
        val matchedNameHi: String? = null,
    )
}
