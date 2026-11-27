package com.example.data.firebase

import androidx.annotation.Keep
import com.example.R
import com.example.data.model.CatalogData
import com.example.data.model.PartCategory
import com.example.data.model.Product
import com.example.data.model.StoreCategory
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CategoryDoc(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val nameAr: String = "",
    val subtitleAr: String = "",
    val iconKey: String = "bolt",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): StoreCategory = StoreCategory(
        id = id,
        arabicName = nameAr.ifBlank { "قسم جديد" },
        shortSubtitle = subtitleAr.ifBlank { "قطع غيار متخصصة" },
        iconKey = iconKey.ifBlank { "bolt" },
        imageRes = StoreCategory.imageResFor(id, iconKey),
        sortOrder = sortOrder.toInt()
    )
}

@Keep
@IgnoreExtraProperties
data class ProductDoc(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val nameAr: String = "",
    val subtitleAr: String = "",
    val categoryId: String = PartCategory.THROTTLES.id,
    val priceUsd: Double = 0.0,
    val oldPriceUsd: Double? = null,
    val voltageTag: String = "",
    val specHighlight: String = "",
    val compatibility: String = "",
    val warrantyMonths: Long = 6L,
    val rating: Double = 5.0,
    val reviewCount: Long = 0L,
    val stockCount: Long = 0L,
    val descriptionAr: String = "",
    val specsSerialized: String = "",
    val imageUrl: String? = null,
    val featured: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(categoriesMap: Map<String, StoreCategory> = emptyMap()): Product {
        val enumCategory = PartCategory.entries.firstOrNull { it.id == categoryId }
            ?: PartCategory.THROTTLES
        val dynamicCategory = categoriesMap[categoryId]
        val resolvedName = dynamicCategory?.arabicName ?: enumCategory.arabicName
        val fallbackImageRes = dynamicCategory?.imageRes
            ?: enumCategory.imageRes
            ?: R.drawable.img_cat_throttle
        val parsedSpecs = specsSerialized
            .split(";;")
            .mapNotNull { entry ->
                val parts = entry.split("::", limit = 2)
                if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                    parts[0] to parts[1]
                } else null
            }

        val legacyStarter = if (priceUsd < 500.0) CatalogData.findById(id) else null
        val resolvedPrice = legacyStarter?.priceUsd ?: priceUsd
        val resolvedOldPrice = if (legacyStarter != null) legacyStarter.oldPriceUsd else oldPriceUsd

        return Product(
            id = id,
            nameAr = nameAr,
            subtitleAr = subtitleAr,
            category = enumCategory,
            priceUsd = resolvedPrice,
            oldPriceUsd = resolvedOldPrice,
            voltageTag = voltageTag,
            specHighlight = specHighlight,
            compatibility = compatibility,
            warrantyMonths = warrantyMonths.toInt(),
            rating = rating,
            reviewCount = reviewCount.toInt(),
            stockCount = stockCount.toInt(),
            descriptionAr = descriptionAr,
            specs = parsedSpecs,
            imageRes = fallbackImageRes,
            customImagePath = imageUrl?.takeIf { it.isNotBlank() },
            isFeatured = featured,
            categoryId = categoryId.ifBlank { enumCategory.id },
            categoryNameAr = resolvedName
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CartItemDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val quantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderCode: String = "",
    val customerName: String = "",
    val phone: String = "",
    val address: String = "",
    val paymentMethod: String = "",
    val itemsSummary: String = "",
    val itemCount: Long = 0L,
    val subtotalAmount: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val discountAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val status: String = "قيد التجهيز",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatThreadDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val lastMessage: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderRole: String = "USER",
    val text: String = "",
    val attachedProductId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectLinkDoc(
    val title: String = "",
    val url: String = ""
)

@Keep
@IgnoreExtraProperties
data class StoreSettingsDoc(
    @DocumentId val id: String = "public",
    val whatsappPhone: String = "",
    val tiktokUrl: String = "",
    val facebookUrl: String = "",
    val directLinks: List<DirectLinkDoc> = emptyList(),
    val storeAbout: String = "",
    val storeAddress: String = "",
    val storeMapUrl: String = "",
    val payoutCardHolder: String = "",
    val payoutCardDisplay: String = "",
    val payoutBankName: String = "",
    val payoutNote: String = "",
    val appLogoUrl: String = "",
    val heroBannerUrl: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnnouncementDoc(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val title: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

