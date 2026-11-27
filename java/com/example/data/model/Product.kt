package com.example.data.model

import androidx.annotation.DrawableRes

data class Product(
    val id: String,
    val nameAr: String,
    val subtitleAr: String,
    val category: PartCategory,
    val priceUsd: Double,
    val oldPriceUsd: Double? = null,
    val voltageTag: String,
    val specHighlight: String,
    val compatibility: String,
    val warrantyMonths: Int,
    val rating: Double,
    val reviewCount: Int,
    val stockCount: Int,
    val descriptionAr: String,
    val specs: List<Pair<String, String>>,
    @DrawableRes val imageRes: Int,
    val customImagePath: String? = null,
    val isFeatured: Boolean = false,
    val categoryId: String = category.id,
    val categoryNameAr: String = category.arabicName
) {
    val isLowStock: Boolean get() = stockCount in 1..4
}

data class CartItemDetail(
    val product: Product,
    val quantity: Int
) {
    val lineTotal: Double get() = product.priceUsd * quantity
}
