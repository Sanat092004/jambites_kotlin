package com.sanat.jambites.domain.search

import com.sanat.jambites.domain.model.DispatchType
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory

data class SearchMatchResult(
    val products: List<Product>,
    val vendors: List<Vendor>,
    val correctedQuery: String? = null,
)

/**
 * Pure-Kotlin offline search engine supporting:
 * 1. Unicode-safe EN + Devanagari normalization
 * 2. Category / Hinglish / symptom synonym intents
 * 3. Weighted relevance ranking (no noisy mid-word description substring matches)
 * 4. Damerau-Levenshtein fuzzy typo correction (transpositions like "chia" -> "chai")
 */
object SearchMatcher {

    private val PHARMACY_INTENT_TOKENS: Set<String> = setOf(
        "medicine", "medicines", "med", "meds", "tablet", "tablets", "tab", "tabs",
        "pill", "pills", "capsule", "capsules", "strip", "pharma", "pharmacy",
        "chemist", "medical", "health", "otc", "rx", "dawai", "dawa", "dawaiya",
        "goli", "दवा", "दवाई", "दवाइयाँ", "दवाइयां", "फ़ार्मेसी", "फार्मेसी", "मेडिकल", "केमिस्ट",
    )

    private val BEVERAGE_INTENT_TOKENS: Set<String> = setOf(
        "chai", "tea", "coffee", "drink", "drinks", "beverage", "beverages",
        "cooler", "juice", "shake", "soda", "chaas", "lassi", "latte",
        "paani", "pani", "water", "चाय", "पेय", "पानी", "कॉफ़ी", "शेक", "छाछ",
    )

    private val SNACK_INTENT_TOKENS: Set<String> = setOf(
        "snack", "snacks", "food", "eat", "bite", "bites", "khana", "nashta",
        "roll", "rolls", "momo", "momos", "samosa", "bun", "sandwich", "poha",
        "kachori", "pakora", "chana", "makhana", "chikki",
        "नाश्ता", "खाना", "समोसा", "रोल", "मोमोज़", "पोहा", "कचौड़ी",
    )

    private val BROAD_PHARMACY_TOKENS: Set<String> = setOf(
        "medicine", "medicines", "med", "meds", "tablet", "tablets", "pill", "pills",
        "capsule", "capsules", "pharma", "pharmacy", "chemist", "medical", "health",
        "otc", "rx", "dawai", "dawa", "dawaiya", "goli",
        "दवा", "दवाई", "दवाइयाँ", "दवाइयां", "फ़ार्मेसी", "फार्मेसी", "मेडिकल", "केमिस्ट",
    )

    private val BROAD_BEVERAGE_TOKENS: Set<String> = setOf(
        "drink", "drinks", "beverage", "beverages", "cooler", "colddrink", "पेय",
    )

    private val BROAD_SNACK_TOKENS: Set<String> = setOf(
        "snack", "snacks", "food", "eat", "bite", "bites", "khana", "nashta", "नाश्ता", "खाना",
    )

    private val SPECIFIC_SYNONYMS: Map<String, Set<String>> = mapOf(
        "water" to setOf("water", "paani", "pani", "mineral", "पानी"),
        "paani" to setOf("water", "paani", "pani", "पानी"),
        "pani" to setOf("water", "paani", "pani", "पानी"),
        "पानी" to setOf("water", "paani", "pani", "पानी"),
        "chai" to setOf("chai", "tea", "चाय"),
        "tea" to setOf("chai", "tea", "चाय"),
        "चाय" to setOf("chai", "tea", "चाय"),
        "samosa" to setOf("samosa", "समोसा", "समोसे"),
        "समोसा" to setOf("samosa", "समोसा", "समोसे"),
        "coffee" to setOf("coffee", "latte", "कॉफ़ी", "लट्टे"),
        "headache" to setOf("headache", "fever", "pain", "paracetamol", "balm", "sirdard", "bukhar", "dard"),
        "fever" to setOf("fever", "headache", "paracetamol", "bukhar", "बुख़ार"),
        "bukhar" to setOf("fever", "paracetamol", "बुख़ार"),
        "dard" to setOf("pain", "headache", "balm", "spray", "paracetamol", "दर्द"),
        "acidity" to setOf("acidity", "gas", "antacid", "pantoprazole", "eno", "pet", "एसिडिटी"),
        "gas" to setOf("gas", "acidity", "antacid", "pantoprazole", "eno", "गैस"),
        "pet" to setOf("acidity", "gas", "antacid", "pantoprazole", "eno"),
        "dehydration" to setOf("ors", "hydration", "electral", "electrolyte", "energy"),
        "energy" to setOf("ors", "hydration", "energy", "chikki"),
        "electrolyte" to setOf("ors", "hydration", "electral"),
        "travel" to setOf("travel", "nausea", "motion", "vomit", "chakkar", "ulti"),
        "vomit" to setOf("nausea", "travel", "motion", "ulti"),
        "nausea" to setOf("nausea", "travel", "motion", "ulti"),
        "momo" to setOf("momos", "momo", "मोमोज़"),
        "momos" to setOf("momos", "momo", "मोमोज़"),
        "roll" to setOf("roll", "rolls", "रोल"),
        "charger" to setOf("charger", "cable", "usb", "केबल", "चार्जर"),
        "cable" to setOf("cable", "usb", "charger", "केबल"),
    )

    fun normalize(raw: String): String = buildString(raw.length) {
        var lastWasSpace = true
        for (ch in raw.lowercase()) {
            val keep = ch.isLetterOrDigit() ||
                ch.category == CharCategory.NON_SPACING_MARK ||
                ch.category == CharCategory.COMBINING_SPACING_MARK ||
                ch.category == CharCategory.ENCLOSING_MARK
            if (keep) {
                append(ch)
                lastWasSpace = false
            } else if (!lastWasSpace) {
                append(' ')
                lastWasSpace = true
            }
        }
    }.trim()

    fun tokenize(raw: String): List<String> {
        val norm = normalize(raw)
        if (norm.isBlank()) return emptyList()
        return norm.split(' ').filter { it.isNotBlank() }
    }

    fun match(
        rawQuery: String,
        products: List<Product>,
        vendors: List<Vendor>,
    ): SearchMatchResult {
        val normalizedQuery = normalize(rawQuery)
        val queryTokens = tokenize(rawQuery)
        if (normalizedQuery.isBlank() || queryTokens.isEmpty()) {
            return SearchMatchResult(products = products, vendors = vendors, correctedQuery = null)
        }

        val vendorsById = vendors.associateBy { it.id }

        // First pass: exact / prefix / synonym / salt / tag / word-boundary description match.
        val directProductScores = scoreProducts(normalizedQuery, queryTokens, products, vendorsById)
        val directVendorScores = scoreVendors(normalizedQuery, queryTokens, vendors, products)

        if (directProductScores.isNotEmpty() || directVendorScores.isNotEmpty()) {
            val rankedProducts = directProductScores
                .sortedWith(compareByDescending<ScoredItem<Product>> { it.score }.thenBy { it.item.priceInr })
                .map { it.item }
            val rankedVendors = directVendorScores
                .sortedWith(compareByDescending<ScoredItem<Vendor>> { it.score }.thenBy { it.item.distanceAheadMeters })
                .map { it.item }
            return SearchMatchResult(
                products = rankedProducts,
                vendors = rankedVendors,
                correctedQuery = null,
            )
        }

        // Second pass: fuzzy Damerau-Levenshtein typo correction over dynamic vocabulary.
        val vocabulary = buildVocabulary(products, vendors)
        val corrections = queryTokens.map { token ->
            if (token in vocabulary) {
                token to 0
            } else {
                findBestFuzzyMatch(token, vocabulary) ?: (token to -1)
            }
        }
        val anyCorrected = corrections.any { it.second > 0 }
        if (!anyCorrected) {
            return SearchMatchResult(products = emptyList(), vendors = emptyList(), correctedQuery = null)
        }

        val correctedTokens = corrections.map { it.first }
        val correctedQuery = correctedTokens.joinToString(" ")
        val maxDistance = corrections.maxOf { it.second }.coerceAtLeast(1)

        val fuzzyProductScores = scoreProducts(
            normalizedQuery = correctedQuery,
            queryTokens = correctedTokens,
            products = products,
            vendorsById = vendorsById,
            isFuzzyPass = true,
            fuzzyDistance = maxDistance,
        )
        val fuzzyVendorScores = scoreVendors(
            normalizedQuery = correctedQuery,
            queryTokens = correctedTokens,
            vendors = vendors,
            products = products,
            isFuzzyPass = true,
            fuzzyDistance = maxDistance,
        )

        val rankedProducts = fuzzyProductScores
            .sortedWith(compareByDescending<ScoredItem<Product>> { it.score }.thenBy { it.item.priceInr })
            .map { it.item }
        val rankedVendors = fuzzyVendorScores
            .sortedWith(compareByDescending<ScoredItem<Vendor>> { it.score }.thenBy { it.item.distanceAheadMeters })
            .map { it.item }

        return SearchMatchResult(
            products = rankedProducts,
            vendors = rankedVendors,
            correctedQuery = if (rankedProducts.isNotEmpty() || rankedVendors.isNotEmpty()) correctedQuery else null,
        )
    }

    private fun scoreProducts(
        normalizedQuery: String,
        queryTokens: List<String>,
        products: List<Product>,
        vendorsById: Map<String, Vendor>,
        isFuzzyPass: Boolean = false,
        fuzzyDistance: Int = 0,
    ): List<ScoredItem<Product>> {
        val isBroadPharmacy = queryTokens.any { token ->
            token in BROAD_PHARMACY_TOKENS ||
                (token.length >= 4 && BROAD_PHARMACY_TOKENS.any { it.startsWith(token) })
        }
        val isBroadBeverage = queryTokens.any { token ->
            token in BROAD_BEVERAGE_TOKENS
        }
        val isBroadSnack = queryTokens.any { token ->
            token in BROAD_SNACK_TOKENS
        }
        val fuzzyPenalty = if (isFuzzyPass) 260 + (fuzzyDistance * 20) else 0

        return products.mapNotNull { product ->
            val vendor = vendorsById[product.vendorId]
            val nameEnNorm = normalize(product.nameEn)
            val nameHiNorm = normalize(product.nameHi)
            val nameTokens = tokenize(product.nameEn) + tokenize(product.nameHi)
            val saltNorm = product.saltComposition?.let(::normalize).orEmpty()
            val saltTokens = product.saltComposition?.let(::tokenize).orEmpty()
            val tagTokens = product.tags.flatMap(::tokenize)
            val descTokens = tokenize(product.descriptionEn) + tokenize(product.descriptionHi)
            val vendorTokens = if (vendor != null) {
                tokenize(vendor.name) + tokenize(vendor.nameHi)
            } else {
                emptyList()
            }

            var score = 0

            // 1. Exact full title match (prefix only for queries >= 3 chars so short queries like "me"
            //    never match unrelated mid-word substrings or short unrelated titles)
            if (nameEnNorm == normalizedQuery || nameHiNorm == normalizedQuery) {
                score = maxOf(score, 1000)
            } else if (normalizedQuery.length >= 3 &&
                (nameEnNorm.startsWith(normalizedQuery) || nameHiNorm.startsWith(normalizedQuery))
            ) {
                score = maxOf(score, 880)
            }

            // 2. Multi-token match check: count matching tokens across weighted fields.
            var matchedTokens = 0
            var tokenScoreSum = 0

            queryTokens.forEach { qToken ->
                val expandedSynonyms = SPECIFIC_SYNONYMS[qToken].orEmpty() + qToken
                val bestForToken = when {
                    // Exact title word match
                    nameTokens.any { it == qToken } -> 820
                    // Title word prefix match (length >= 3 prevents noisy 1-2 char hits)
                    qToken.length >= 3 && nameTokens.any { it.startsWith(qToken) } -> 760
                    // Exact category / intent / Hinglish match
                    isBroadPharmacy && (product.dispatchType == DispatchType.PHARMACY || product.category == VendorCategory.PHARMACY) -> 660
                    isBroadBeverage && product.category == VendorCategory.BEVERAGES -> 640
                    isBroadSnack && product.category == VendorCategory.SNACKS -> 640
                    // Synonym match against title/tags/salt
                    expandedSynonyms.any { syn ->
                        nameTokens.any { it == syn } || tagTokens.any { it == syn }
                    } -> 650
                    // Exact salt composition or tag token
                    saltTokens.any { it == qToken } || tagTokens.any { it == qToken } -> 560
                    // Prefix match on salt or tag (len >= 3)
                    qToken.length >= 3 && (saltTokens.any { it.startsWith(qToken) } || tagTokens.any { it.startsWith(qToken) }) -> 510
                    // Exact vendor name token match
                    vendorTokens.any { it == qToken } || (qToken.length >= 3 && vendorTokens.any { it.startsWith(qToken) }) -> 420
                    // Word-boundary full-token match in description (NEVER mid-word substring like "medi" in "immediate")
                    descTokens.any { it == qToken } -> 140
                    else -> 0
                }
                if (bestForToken > 0) {
                    matchedTokens++
                    tokenScoreSum += bestForToken
                }
            }

            if (matchedTokens > 0) {
                val coverageBonus = if (matchedTokens == queryTokens.size) 100 else 0
                val avgTokenScore = tokenScoreSum / queryTokens.size
                score = maxOf(score, avgTokenScore + coverageBonus)
            }

            // Phrase match on salt composition (e.g. "Amoxycillin 500mg + Clavulanic Acid 125mg")
            if (saltNorm.isNotBlank() && saltNorm == normalizedQuery) {
                score = maxOf(score, 900)
            } else if (saltNorm.isNotBlank() && normalizedQuery.length >= 5 && saltNorm.contains(normalizedQuery)) {
                score = maxOf(score, 720)
            }

            // Extra guard: if query has multiple tokens and none are broad intents, require all tokens OR exact phrase
            if (queryTokens.size >= 2 &&
                matchedTokens < queryTokens.size &&
                !isBroadPharmacy &&
                !isBroadBeverage &&
                !isBroadSnack &&
                !(normalizedQuery.length >= 3 && nameEnNorm.contains(normalizedQuery)) &&
                !(normalizedQuery.length >= 3 && nameHiNorm.contains(normalizedQuery)) &&
                !saltNorm.contains(normalizedQuery)
            ) {
                return@mapNotNull null
            }

            val finalScore = (score - fuzzyPenalty).coerceAtLeast(0)
            if (finalScore > 0) ScoredItem(product, finalScore) else null
        }
    }

    private fun scoreVendors(
        normalizedQuery: String,
        queryTokens: List<String>,
        vendors: List<Vendor>,
        products: List<Product>,
        isFuzzyPass: Boolean = false,
        fuzzyDistance: Int = 0,
    ): List<ScoredItem<Vendor>> {
        val productsByVendor = products.groupBy { it.vendorId }
        val isBroadPharmacy = queryTokens.any { token ->
            token in BROAD_PHARMACY_TOKENS ||
                (token.length >= 4 && BROAD_PHARMACY_TOKENS.any { it.startsWith(token) })
        }
        val isBroadBeverage = queryTokens.any { it in BROAD_BEVERAGE_TOKENS }
        val isBroadSnack = queryTokens.any { it in BROAD_SNACK_TOKENS }
        val fuzzyPenalty = if (isFuzzyPass) 260 + (fuzzyDistance * 20) else 0

        return vendors.mapNotNull { vendor ->
            val nameNorm = normalize(vendor.name)
            val nameHiNorm = normalize(vendor.nameHi)
            val nameTokens = tokenize(vendor.name) + tokenize(vendor.nameHi)
            val addressTokens = tokenize(vendor.addressNote) + tokenize(vendor.addressNoteHi)
            val vendorProducts = productsByVendor[vendor.id].orEmpty()
            val vendorProductTagTokens = vendorProducts.flatMap { it.tags }.flatMap(::tokenize)

            var score = 0
            if (nameNorm == normalizedQuery || nameHiNorm == normalizedQuery) {
                score = maxOf(score, 1000)
            } else if (normalizedQuery.length >= 3 &&
                (nameNorm.startsWith(normalizedQuery) || nameHiNorm.startsWith(normalizedQuery))
            ) {
                score = maxOf(score, 880)
            }

            var matchedTokens = 0
            var tokenScoreSum = 0
            queryTokens.forEach { qToken ->
                val expandedSynonyms = SPECIFIC_SYNONYMS[qToken].orEmpty() + qToken
                val bestForToken = when {
                    nameTokens.any { it == qToken } -> 820
                    qToken.length >= 3 && nameTokens.any { it.startsWith(qToken) } -> 760
                    isBroadPharmacy && (vendor.category == VendorCategory.PHARMACY || vendor.acceptsRx) -> 660
                    isBroadBeverage && vendor.category == VendorCategory.BEVERAGES -> 640
                    isBroadSnack && vendor.category == VendorCategory.SNACKS -> 640
                    expandedSynonyms.any { syn ->
                        nameTokens.any { it == syn } || addressTokens.any { it == syn }
                    } -> 610
                    addressTokens.any { it == qToken } -> 460
                    qToken.length >= 3 && addressTokens.any { it.startsWith(qToken) } -> 410
                    expandedSynonyms.any { syn -> vendorProductTagTokens.any { it == syn } } &&
                        qToken in setOf("chai", "tea", "चाय", "coffee", "water", "पानी", "ors", "samosa", "समोसा") -> 430
                    else -> 0
                }
                if (bestForToken > 0) {
                    matchedTokens++
                    tokenScoreSum += bestForToken
                }
            }

            if (matchedTokens > 0) {
                val coverageBonus = if (matchedTokens == queryTokens.size) 100 else 0
                score = maxOf(score, (tokenScoreSum / queryTokens.size) + coverageBonus)
            }

            if (queryTokens.size >= 2 && matchedTokens < queryTokens.size && !isBroadPharmacy) {
                return@mapNotNull null
            }

            val finalScore = (score - fuzzyPenalty).coerceAtLeast(0)
            if (finalScore > 0) ScoredItem(vendor, finalScore) else null
        }
    }

    private fun buildVocabulary(
        products: List<Product>,
        vendors: List<Vendor>,
    ): Set<String> = buildSet {
        products.forEach { product ->
            addAll(tokenize(product.nameEn))
            addAll(tokenize(product.nameHi))
            product.saltComposition?.let { addAll(tokenize(it)) }
            product.tags.forEach { addAll(tokenize(it)) }
        }
        vendors.forEach { vendor ->
            addAll(tokenize(vendor.name))
            addAll(tokenize(vendor.nameHi))
        }
        addAll(PHARMACY_INTENT_TOKENS)
        addAll(BEVERAGE_INTENT_TOKENS)
        addAll(SNACK_INTENT_TOKENS)
        addAll(SPECIFIC_SYNONYMS.keys)
    }.filter { it.length >= 3 }.toSet()

    private fun findBestFuzzyMatch(
        queryToken: String,
        vocabulary: Set<String>,
    ): Pair<String, Int>? {
        if (queryToken.length < 3) return null
        val maxAllowed = if (queryToken.length <= 5) 1 else 2

        var bestWord: String? = null
        var bestDistance = Int.MAX_VALUE

        vocabulary.forEach { candidate ->
            // Fast length pruning
            if (kotlin.math.abs(candidate.length - queryToken.length) > maxAllowed) return@forEach
            val distance = damerauLevenshtein(queryToken, candidate)
            if (distance in 1..maxAllowed && distance < bestDistance) {
                bestDistance = distance
                bestWord = candidate
            }
        }
        return bestWord?.let { it to bestDistance }
    }

    /**
     * Optimal String Alignment (restricted Damerau-Levenshtein) distance handling
     * insertions, deletions, substitutions, and adjacent transpositions ("chia" <-> "chai").
     */
    fun damerauLevenshtein(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        if (m == 0) return n
        if (n == 0) return m

        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j

        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var value = minOf(
                    dp[i - 1][j] + 1,      // deletion
                    dp[i][j - 1] + 1,      // insertion
                    dp[i - 1][j - 1] + cost, // substitution
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    value = minOf(value, dp[i - 2][j - 2] + 1) // adjacent transposition
                }
                dp[i][j] = value
            }
        }
        return dp[m][n]
    }

    private data class ScoredItem<T>(
        val item: T,
        val score: Int,
    )
}
