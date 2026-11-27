package com.example

import com.example.data.model.CatalogData
import com.example.data.model.PartCategory
import com.example.ui.components.formatUsd
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalog_contains_all_four_required_categories() {
        val categories = PartCategory.storeCategories
        assertEquals(4, categories.size)
        assertTrue(categories.contains(PartCategory.THROTTLES))
        assertTrue(categories.contains(PartCategory.TIRES))
        assertTrue(categories.contains(PartCategory.BATTERIES))
        assertTrue(categories.contains(PartCategory.CHARGERS))

        categories.forEach { category ->
            val items = CatalogData.products.filter { it.category == category }
            assertTrue("Category ${category.arabicName} must have products", items.isNotEmpty())
            items.forEach { product ->
                assertTrue("Product ${product.id} must have IQD price >= 5000", product.priceUsd >= 5000.0)
            }
        }
    }

    @Test
    fun catalog_findById_returns_valid_products() {
        val battery = CatalogData.findById("bat_01")
        assertNotNull(battery)
        assertEquals(PartCategory.BATTERIES, battery?.category)
        assertEquals("48V", battery?.voltageTag)
    }

    @Test
    fun formatUsd_formats_iraqi_dinar_with_commas() {
        assertEquals("25,000 د.ع", formatUsd(25000.0))
        assertEquals("240,000 د.ع", formatUsd(240000.0))
        assertEquals("5,000 د.ع", formatUsd(5000.0))
    }
}
