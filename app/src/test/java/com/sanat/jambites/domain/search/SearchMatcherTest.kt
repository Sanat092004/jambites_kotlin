package com.sanat.jambites.domain.search

import com.sanat.jambites.data.seed.DelhiSeedData
import com.sanat.jambites.domain.model.DispatchType
import com.sanat.jambites.domain.model.VendorCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchMatcherTest {

    private val products = DelhiSeedData.products
    private val vendors = DelhiSeedData.vendors

    @Test
    fun medicineAndMedicinesMatchAllPharmacyItems() {
        val totalPharmacyCount = products.count { it.dispatchType == DispatchType.PHARMACY }
        val res1 = SearchMatcher.match("medicine", products, vendors)
        val res2 = SearchMatcher.match("medicines", products, vendors)
        assertEquals(totalPharmacyCount, res1.products.size)
        assertEquals(totalPharmacyCount, res2.products.size)
        assertTrue(res1.products.all { it.dispatchType == DispatchType.PHARMACY })
    }

    @Test
    fun pharmacyReturnsPharmacyItemsAndPharmacyVendors() {
        val result = SearchMatcher.match("pharmacy", products, vendors)
        assertTrue(result.products.isNotEmpty())
        assertTrue(result.vendors.isNotEmpty())
        assertTrue(result.products.all { it.dispatchType == DispatchType.PHARMACY })
        assertTrue(result.vendors.all { it.category == VendorCategory.PHARMACY })
    }

    @Test
    fun mediDoesNotMatchUnrelatedDrinks() {
        val result = SearchMatcher.match("medi", products, vendors)
        assertTrue(result.products.isNotEmpty())
        assertFalse(result.products.any { it.nameEn.contains("Sattu", ignoreCase = true) })
        assertFalse(result.products.any { it.nameEn.contains("Nimbu", ignoreCase = true) })
        assertTrue(result.products.all { it.dispatchType == DispatchType.PHARMACY })
    }

    @Test
    fun fuzzyTyposCorrectCleanly() {
        val chia = SearchMatcher.match("chia", products, vendors)
        assertEquals("chai", chia.correctedQuery)
        assertTrue(chia.products.any { it.nameEn.contains("Chai", ignoreCase = true) })

        val samsa = SearchMatcher.match("samsa", products, vendors)
        assertEquals("samosa", samsa.correctedQuery)
        assertTrue(samsa.products.any { it.nameEn.contains("Samosa", ignoreCase = true) })

        val paracetmol = SearchMatcher.match("paracetmol", products, vendors)
        assertNotNull(paracetmol.correctedQuery)
        assertTrue(paracetmol.products.any { it.nameEn.contains("Paracetamol", ignoreCase = true) })

        val augmntin = SearchMatcher.match("augmntin", products, vendors)
        assertNotNull(augmntin.correctedQuery)
        assertTrue(augmntin.products.any { it.nameEn.contains("Augmentin", ignoreCase = true) })

        val medicin = SearchMatcher.match("medicin", products, vendors)
        assertTrue(medicin.products.isNotEmpty())
        assertTrue(medicin.products.all { it.dispatchType == DispatchType.PHARMACY })

        val phrmacy = SearchMatcher.match("phrmacy", products, vendors)
        assertNotNull(phrmacy.correctedQuery)
        assertTrue(phrmacy.vendors.any { it.category == VendorCategory.PHARMACY })
    }

    @Test
    fun hinglishAndDevanagariQueriesWork() {
        val dawai = SearchMatcher.match("dawai", products, vendors)
        assertTrue(dawai.products.isNotEmpty())
        assertTrue(dawai.products.all { it.dispatchType == DispatchType.PHARMACY })

        val chaiHi = SearchMatcher.match("चाय", products, vendors)
        assertTrue(chaiHi.products.any { it.nameEn.contains("Chai", ignoreCase = true) })

        val paniHi = SearchMatcher.match("पानी", products, vendors)
        assertTrue(paniHi.products.any { it.nameEn.contains("Water", ignoreCase = true) })

        val aug = SearchMatcher.match("Augmentin 625", products, vendors)
        assertEquals(1, aug.products.size)
        assertEquals("p-rx-augmentin-625", aug.products.first().id)

        val augHi = SearchMatcher.match("ऑगमेंटिन 625", products, vendors)
        assertEquals(1, augHi.products.size)
        assertEquals("p-rx-augmentin-625", augHi.products.first().id)
    }
}
