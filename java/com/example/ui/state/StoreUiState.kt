package com.example.ui.state

import com.example.data.firebase.AnnouncementDoc
import com.example.data.firebase.ChatMessageDoc
import com.example.data.firebase.ChatThreadDoc
import com.example.data.firebase.DirectLinkDoc
import com.example.data.firebase.OrderDoc
import com.example.data.model.CartItemDetail
import com.example.data.model.PartCategory
import com.example.data.model.Product
import com.example.data.model.StoreCategory

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class CatalogUiState(
    val categories: List<StoreCategory> = StoreCategory.defaultStoreCategories,
    val selectedCategoryId: String = "all",
    val selectedCategory: PartCategory = PartCategory.ALL,
    val selectedVoltage: String = "الكل",
    val searchQuery: String = "",
    val allProducts: List<Product> = emptyList(),
    val filteredProducts: List<Product> = emptyList(),
    val featuredProducts: List<Product> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class CartUiState(
    val items: List<CartItemDetail> = emptyList(),
    val promoCodeInput: String = "",
    val appliedPromoCode: String? = null,
    val promoError: String? = null,
    val subtotal: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val discountAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val lastPlacedOrderCode: String? = null
) {
    val totalItemCount: Int get() = items.sumOf { it.quantity }
}

data class ChatUiState(
    val messages: List<ChatMessageDoc> = emptyList(),
    val allThreads: List<ChatThreadDoc> = emptyList(),
    val activeThreadUserId: String = "",
    val pendingProductAttachment: Product? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class OrdersUiState(
    val orders: List<OrderDoc> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class StoreSettingsUiState(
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
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
)

data class AnnouncementsUiState(
    val items: List<AnnouncementDoc> = emptyList(),
    val isLoading: Boolean = false,
    val isSending: Boolean = false
)


