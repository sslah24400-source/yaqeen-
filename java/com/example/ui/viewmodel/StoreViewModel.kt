package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.firebase.AnnouncementDoc
import com.example.data.firebase.ChatMessageDoc
import com.example.data.firebase.ChatThreadDoc
import com.example.data.firebase.DirectLinkDoc
import com.example.data.firebase.OrderDoc
import com.example.data.firebase.StoreSettingsDoc
import com.example.data.model.CatalogData
import com.example.data.model.PartCategory
import com.example.data.model.Product
import com.example.data.model.StoreCategory
import com.example.data.repository.StoreRepository
import com.example.ui.state.AnnouncementsUiState
import com.example.ui.state.CartUiState
import com.example.ui.state.CatalogUiState
import com.example.ui.state.ChatUiState
import com.example.ui.state.OrdersUiState
import com.example.ui.state.StoreSettingsUiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class StoreViewModel(
    private val appContext: Context,
    private val repository: StoreRepository,
    val currentUserId: String,
    val currentUserEmail: String?,
    val currentUserName: String,
    initialEmailVerified: Boolean,
    val isGuest: Boolean = false
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(
        !isGuest && initialEmailVerified && currentUserEmail.equals("sslah24400@gmail.com", ignoreCase = true)
    )
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _uiMessages = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val uiMessages: SharedFlow<String> = _uiMessages.asSharedFlow()

    private val selectedCategoryId = MutableStateFlow("all")
    private val selectedVoltage = MutableStateFlow("الكل")
    private val searchQuery = MutableStateFlow("")

    private val promoCodeInput = MutableStateFlow("")
    private val appliedPromoCode = MutableStateFlow<String?>(null)
    private val promoError = MutableStateFlow<String?>(null)
    private val lastPlacedOrderCode = MutableStateFlow<String?>(null)

    private val pendingChatProduct = MutableStateFlow<Product?>(null)
    private val activeChatThreadUserId = MutableStateFlow(currentUserId)

    private val guestCartMapFlow = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val guestFavoritesFlow = MutableStateFlow<Set<String>>(emptySet())

    init {
        if (!isGuest) {
            viewModelScope.launch {
                val verifiedAdmin = repository.checkIsAdmin(
                    userId = currentUserId,
                    email = currentUserEmail,
                    emailVerified = initialEmailVerified
                )
                _isAdmin.value = verifiedAdmin
                if (verifiedAdmin) {
                    repository.seedInitialCategoriesIfAdmin(appContext, forceRestore = false)
                    repository.seedInitialCatalogIfAdmin()
                }
            }
        }
    }

    private sealed interface StreamState<out T> {
        data object Loading : StreamState<Nothing>
        data class Data<T>(val value: T) : StreamState<T>
        data class Error(val message: String) : StreamState<Nothing>
    }

    private val categoriesStream: StateFlow<List<StoreCategory>> = if (isGuest) {
        MutableStateFlow(StoreCategory.defaultStoreCategories).asStateFlow()
    } else {
        repository.observeCategories(appContext)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(StoreCategory.defaultStoreCategories)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = StoreCategory.defaultStoreCategories
            )
    }

    private val productsStream = if (isGuest) {
        flowOf<StreamState<List<Product>>>(StreamState.Data(CatalogData.products)).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StreamState.Data(CatalogData.products)
        )
    } else {
        isAdmin.flatMapLatest { admin ->
            repository.observeProducts(admin, categoriesStream)
                .map<List<Product>, StreamState<List<Product>>> { StreamState.Data(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    emit(StreamState.Error(rootError.message ?: "تعذر تحميل المنتجات"))
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StreamState.Loading
        )
    }

    private val productsListFlow = productsStream.map { state ->
        when (state) {
            is StreamState.Data -> state.value
            else -> CatalogData.products
        }
    }

    private val favoritesStream = if (isGuest) {
        guestFavoritesFlow
    } else {
        repository.observeFavorites(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(emptySet())
            }
    }

    private val filterInputsFlow = combine(
        categoriesStream,
        selectedCategoryId,
        selectedVoltage,
        searchQuery
    ) { cats, catId, volt, query ->
        FilterInputs(cats, catId, volt, query)
    }

    private data class FilterInputs(
        val categories: List<StoreCategory>,
        val categoryId: String,
        val voltage: String,
        val query: String
    )

    val catalogState: StateFlow<CatalogUiState> = combine(
        productsStream,
        filterInputsFlow,
        favoritesStream
    ) { prodState, inputs, favorites ->
        val products = when (prodState) {
            is StreamState.Data -> prodState.value
            else -> CatalogData.products
        }
        val trimmedQuery = inputs.query.trim()
        val filtered = products.filter { product ->
            val matchesCat = when (inputs.categoryId) {
                "all" -> true
                "favorites" -> favorites.contains(product.id)
                else -> product.categoryId == inputs.categoryId
            }
            val matchesVolt = inputs.voltage == "الكل" ||
                product.voltageTag.contains(inputs.voltage, ignoreCase = true) ||
                product.compatibility.contains(inputs.voltage, ignoreCase = true)
            val matchesQuery = trimmedQuery.isEmpty() ||
                product.nameAr.contains(trimmedQuery, ignoreCase = true) ||
                product.subtitleAr.contains(trimmedQuery, ignoreCase = true) ||
                product.categoryNameAr.contains(trimmedQuery, ignoreCase = true) ||
                product.voltageTag.contains(trimmedQuery, ignoreCase = true)
            matchesCat && matchesVolt && matchesQuery
        }
        val legacyCat = PartCategory.entries.firstOrNull { it.id == inputs.categoryId } ?: PartCategory.ALL
        CatalogUiState(
            categories = inputs.categories,
            selectedCategoryId = inputs.categoryId,
            selectedCategory = legacyCat,
            selectedVoltage = inputs.voltage,
            searchQuery = inputs.query,
            allProducts = products,
            filteredProducts = filtered,
            featuredProducts = products.filter { it.isFeatured },
            favoriteIds = favorites,
            isLoading = prodState is StreamState.Loading,
            errorMessage = (prodState as? StreamState.Error)?.message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CatalogUiState(isLoading = true)
    )

    private val cartItemsFlow = if (isGuest) {
        combine(guestCartMapFlow, productsListFlow) { cartMap, products ->
            val productMap = products.associateBy { it.id }
            cartMap.entries.mapNotNull { (productId, qty) ->
                val product = productMap[productId] ?: CatalogData.findById(productId)
                product?.let { com.example.data.model.CartItemDetail(product = it, quantity = qty) }
            }
        }
    } else {
        repository.observeCart(currentUserId, productsListFlow)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(emptyList())
            }
    }

    val cartState: StateFlow<CartUiState> = combine(
        cartItemsFlow,
        promoCodeInput,
        appliedPromoCode,
        promoError,
        lastPlacedOrderCode
    ) { items, promoInput, appliedPromo, error, orderCode ->
        val subtotal = items.sumOf { it.lineTotal }
        val delivery = when {
            items.isEmpty() -> 0.0
            subtotal >= 200_000.0 -> 0.0
            else -> 5_000.0
        }
        val discount = if (appliedPromo == "VOLT10") (subtotal * 0.10) else 0.0
        val total = (subtotal - discount + delivery).coerceAtLeast(0.0)
        CartUiState(
            items = items,
            promoCodeInput = promoInput,
            appliedPromoCode = appliedPromo,
            promoError = error,
            subtotal = subtotal,
            deliveryFee = delivery,
            discountAmount = discount,
            totalAmount = total,
            lastPlacedOrderCode = orderCode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CartUiState()
    )

    private val chatMessagesStream = if (isGuest) {
        flowOf<StreamState<List<ChatMessageDoc>>>(StreamState.Data(emptyList()))
    } else {
        activeChatThreadUserId.flatMapLatest { threadUid ->
            repository.observeChatMessages(threadUid)
                .map<List<ChatMessageDoc>, StreamState<List<ChatMessageDoc>>> { StreamState.Data(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    emit(StreamState.Error(rootError.message ?: "تعذر تحميل المحادثة"))
                }
        }
    }

    private val allThreadsStream = if (isGuest) {
        flowOf(emptyList<ChatThreadDoc>())
    } else {
        isAdmin.flatMapLatest { admin ->
            if (admin) {
                repository.observeAllChatThreads()
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(emptyList<ChatThreadDoc>())
                    }
            } else {
                flowOf(emptyList())
            }
        }
    }

    val chatState: StateFlow<ChatUiState> = combine(
        chatMessagesStream,
        allThreadsStream,
        activeChatThreadUserId,
        pendingChatProduct
    ) { msgState, threads, threadUid, pendingProduct ->
        ChatUiState(
            messages = (msgState as? StreamState.Data)?.value ?: emptyList(),
            allThreads = threads,
            activeThreadUserId = threadUid,
            pendingProductAttachment = pendingProduct,
            isLoading = msgState is StreamState.Loading,
            errorMessage = (msgState as? StreamState.Error)?.message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ChatUiState(activeThreadUserId = currentUserId, isLoading = !isGuest)
    )

    val ordersState: StateFlow<OrdersUiState> = if (isGuest) {
        MutableStateFlow(OrdersUiState()).asStateFlow()
    } else {
        isAdmin.flatMapLatest { admin ->
            repository.observeOrders(currentUserId, admin)
                .map<List<OrderDoc>, OrdersUiState> { OrdersUiState(orders = it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    emit(OrdersUiState(errorMessage = rootError.message ?: "تعذر تحميل الطلبات"))
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = OrdersUiState(isLoading = true)
        )
    }

    private val isSavingStoreSettings = MutableStateFlow(false)

    val storeSettingsState: StateFlow<StoreSettingsUiState> = if (isGuest) {
        MutableStateFlow(StoreSettingsUiState()).asStateFlow()
    } else {
        combine(
            repository.observeStoreSettings()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(StoreSettingsDoc())
                },
            isSavingStoreSettings
        ) { doc, saving ->
            StoreSettingsUiState(
                whatsappPhone = doc.whatsappPhone,
                tiktokUrl = doc.tiktokUrl,
                facebookUrl = doc.facebookUrl,
                directLinks = doc.directLinks,
                storeAbout = doc.storeAbout,
                storeAddress = doc.storeAddress,
                storeMapUrl = doc.storeMapUrl,
                payoutCardHolder = doc.payoutCardHolder,
                payoutCardDisplay = doc.payoutCardDisplay,
                payoutBankName = doc.payoutBankName,
                payoutNote = doc.payoutNote,
                appLogoUrl = doc.appLogoUrl,
                heroBannerUrl = doc.heroBannerUrl,
                isLoading = false,
                isSaving = saving
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StoreSettingsUiState(isLoading = true)
        )
    }

    private val isSendingAnnouncement = MutableStateFlow(false)

    val announcementsState: StateFlow<AnnouncementsUiState> = if (isGuest) {
        MutableStateFlow(AnnouncementsUiState()).asStateFlow()
    } else {
        combine(
            repository.observeAnnouncements()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(emptyList<AnnouncementDoc>())
                },
            isSendingAnnouncement
        ) { items, sending ->
            AnnouncementsUiState(
                items = items,
                isLoading = false,
                isSending = sending
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AnnouncementsUiState(isLoading = true)
        )
    }

    fun selectCategoryById(categoryId: String) {
        selectedCategoryId.value = categoryId
    }

    fun selectCategory(category: PartCategory) {
        selectedCategoryId.value = category.id
    }

    fun selectVoltage(voltage: String) {
        selectedVoltage.value = voltage
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun getProduct(productId: String): Product? =
        catalogState.value.allProducts.firstOrNull { it.id == productId }
            ?: CatalogData.findById(productId)

    fun addOwnerCategory(nameAr: String, subtitleAr: String, iconKey: String) {
        viewModelScope.launch {
            val nextOrder = (catalogState.value.categories.maxOfOrNull { it.sortOrder } ?: -1) + 1
            repository.addCategory(
                context = appContext,
                nameAr = nameAr,
                subtitleAr = subtitleAr,
                iconKey = iconKey,
                sortOrder = nextOrder
            ).onSuccess {
                _uiMessages.tryEmit("تمت إضافة القسم الجديد بنجاح")
            }.onFailure {
                _uiMessages.tryEmit("تعذر إضافة القسم: تأكد من الاسم وصلاحيات المالك")
            }
        }
    }

    fun deleteOwnerCategory(categoryId: String) {
        viewModelScope.launch {
            repository.deleteCategory(appContext, categoryId)
                .onSuccess {
                    if (selectedCategoryId.value == categoryId) {
                        selectedCategoryId.value = "all"
                    }
                    _uiMessages.tryEmit("تم حذف القسم من المتجر")
                }
                .onFailure {
                    _uiMessages.tryEmit("تعذر حذف القسم: صلاحيات المالك مطلوبة")
                }
        }
    }

    fun restoreDefaultCategories() {
        viewModelScope.launch {
            repository.seedInitialCategoriesIfAdmin(appContext, forceRestore = true)
                .onSuccess { _uiMessages.tryEmit("تمت استعادة الأقسام الافتراضية") }
        }
    }

    fun saveOwnerProduct(
        existingId: String?,
        nameAr: String,
        subtitleAr: String,
        categoryId: String,
        priceUsd: Double,
        oldPriceUsd: Double?,
        voltageTag: String,
        specHighlight: String,
        compatibility: String,
        warrantyMonths: Int,
        stockCount: Int,
        descriptionAr: String,
        imageUrl: String?,
        isFeatured: Boolean
    ) {
        viewModelScope.launch {
            val existing = existingId?.let { getProduct(it) }
            val matchedDynamic = catalogState.value.categories.firstOrNull { it.id == categoryId }
            val enumCat = PartCategory.entries.firstOrNull { it.id == categoryId } ?: PartCategory.THROTTLES
            val resolvedName = matchedDynamic?.arabicName ?: enumCat.arabicName
            val resolvedSubtitle = matchedDynamic?.shortSubtitle ?: enumCat.shortSubtitle
            val resolvedImage = matchedDynamic?.imageRes ?: enumCat.imageRes ?: R.drawable.img_cat_throttle

            val product = Product(
                id = existingId ?: "",
                nameAr = nameAr.trim(),
                subtitleAr = subtitleAr.trim().ifBlank { resolvedSubtitle },
                category = enumCat,
                priceUsd = priceUsd,
                oldPriceUsd = oldPriceUsd,
                voltageTag = voltageTag.trim().ifBlank { "48V" },
                specHighlight = specHighlight.trim().ifBlank { "ضمان $warrantyMonths أشهر" },
                compatibility = compatibility.trim().ifBlank { "متوافق مع دراجات الشحن" },
                warrantyMonths = warrantyMonths,
                rating = existing?.rating ?: 5.0,
                reviewCount = existing?.reviewCount ?: 1,
                stockCount = stockCount.coerceAtLeast(1),
                descriptionAr = descriptionAr.trim().ifBlank { subtitleAr.trim() },
                specs = existing?.specs?.takeIf { it.isNotEmpty() } ?: listOf(
                    "القسم" to resolvedName,
                    "الفولتية / المقاس" to voltageTag.trim().ifBlank { "48V" },
                    "التوافق" to compatibility.trim().ifBlank { "دراجات الشحن الكهربائية" },
                    "الضمان" to "$warrantyMonths أشهر"
                ),
                imageRes = resolvedImage,
                customImagePath = imageUrl?.trim()?.takeIf { it.isNotEmpty() },
                isFeatured = isFeatured,
                categoryId = categoryId,
                categoryNameAr = resolvedName
            )
            repository.saveProduct(existingId, product, imageUrl)
                .onSuccess { _uiMessages.tryEmit("تم حفظ المنتج ومزامنته سحابياً بنجاح") }
                .onFailure { _uiMessages.tryEmit("تعذر حفظ المنتج: صلاحيات المالك مطلوبة") }
        }
    }

    fun deleteOwnerProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
                .onSuccess { _uiMessages.tryEmit("تم حذف المنتج من المتجر السحابي") }
                .onFailure { _uiMessages.tryEmit("تعذر حذف المنتج: صلاحيات المالك مطلوبة") }
        }
    }

    fun addToCart(productId: String, quantity: Int = 1) {
        if (isGuest) {
            val current = guestCartMapFlow.value.toMutableMap()
            val prev = current[productId] ?: 0
            current[productId] = (prev + quantity).coerceIn(1, 99)
            guestCartMapFlow.value = current
            return
        }
        viewModelScope.launch {
            repository.addToCart(currentUserId, productId, quantity)
                .onFailure { _uiMessages.tryEmit("تعذر الإضافة للسلة، حاول مرة أخرى") }
        }
    }

    fun updateCartQuantity(productId: String, newQuantity: Int) {
        if (isGuest) {
            val current = guestCartMapFlow.value.toMutableMap()
            if (newQuantity <= 0) {
                current.remove(productId)
            } else {
                current[productId] = newQuantity.coerceIn(1, 99)
            }
            guestCartMapFlow.value = current
            return
        }
        viewModelScope.launch {
            repository.updateCartQuantity(currentUserId, productId, newQuantity)
        }
    }

    fun removeFromCart(productId: String) {
        if (isGuest) {
            val current = guestCartMapFlow.value.toMutableMap()
            current.remove(productId)
            guestCartMapFlow.value = current
            return
        }
        viewModelScope.launch {
            repository.removeFromCart(currentUserId, productId)
        }
    }

    fun toggleFavorite(productId: String) {
        if (isGuest) {
            val current = guestFavoritesFlow.value.toMutableSet()
            if (current.contains(productId)) {
                current.remove(productId)
            } else {
                current.add(productId)
            }
            guestFavoritesFlow.value = current
            return
        }
        viewModelScope.launch {
            repository.toggleFavorite(currentUserId, productId)
        }
    }

    fun updatePromoInput(input: String) {
        promoCodeInput.value = input
        if (promoError.value != null) promoError.value = null
    }

    fun applyPromoCode() {
        val code = promoCodeInput.value.trim().uppercase()
        if (code == "VOLT10") {
            appliedPromoCode.value = code
            promoError.value = null
        } else if (code.isEmpty()) {
            appliedPromoCode.value = null
            promoError.value = "أدخل كود الخصم أولاً (جرب VOLT10)"
        } else {
            promoError.value = "كود غير صالح، استخدم VOLT10 لخصم 10%"
        }
    }

    fun clearPromoCode() {
        appliedPromoCode.value = null
        promoCodeInput.value = ""
        promoError.value = null
    }

    fun placeOrder(
        customerName: String,
        phone: String,
        address: String,
        paymentMethod: String
    ) {
        if (isGuest) {
            _uiMessages.tryEmit("يرجى تسجيل الدخول بحساب Google لإرسال الطلب ومتابعته")
            return
        }
        val snapshot = cartState.value
        if (snapshot.items.isEmpty()) return
        viewModelScope.launch {
            repository.placeOrder(
                userId = currentUserId,
                customerName = customerName,
                phone = phone,
                address = address,
                paymentMethod = paymentMethod,
                items = snapshot.items,
                subtotal = snapshot.subtotal,
                deliveryFee = snapshot.deliveryFee,
                discountAmount = snapshot.discountAmount,
                totalAmount = snapshot.totalAmount
            ).onSuccess { code ->
                appliedPromoCode.value = null
                promoCodeInput.value = ""
                lastPlacedOrderCode.value = code
            }.onFailure {
                _uiMessages.tryEmit("تعذر إرسال الطلب، تحقق من الاتصال")
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        if (isGuest) return
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
                .onSuccess { _uiMessages.tryEmit("تم تحديث حالة الطلب إلى ($newStatus)") }
        }
    }

    fun dismissOrderConfirmation() {
        lastPlacedOrderCode.value = null
    }

    fun attachProductToChat(product: Product) {
        pendingChatProduct.value = product
    }

    fun clearPendingProductAttachment() {
        pendingChatProduct.value = null
    }

    fun selectChatThread(chatUserId: String) {
        activeChatThreadUserId.value = chatUserId
    }

    fun sendChatMessage(text: String) {
        if (isGuest) {
            _uiMessages.tryEmit("يرجى تسجيل الدخول بحساب Google لاستخدام الدردشة المباشرة")
            return
        }
        val cleanText = text.trim()
        val attachedProduct = pendingChatProduct.value
        if (cleanText.isEmpty() && attachedProduct == null) return

        val finalMessage = if (cleanText.isNotEmpty()) {
            cleanText
        } else {
            "مرحباً، أستفسر عن توافق قطعة: ${attachedProduct?.nameAr}"
        }
        pendingChatProduct.value = null

        val targetThreadUid = activeChatThreadUserId.value
        val role = if (_isAdmin.value && targetThreadUid != currentUserId) "SUPPORT" else "USER"

        viewModelScope.launch {
            repository.sendChatMessage(
                chatUserId = targetThreadUid,
                senderRole = role,
                customerName = currentUserName,
                text = finalMessage,
                attachedProductId = attachedProduct?.id
            ).onFailure {
                _uiMessages.tryEmit("تعذر إرسال الرسالة، حاول مجدداً")
            }
        }
    }

    private fun normalizeHttpUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val withScheme = if (trimmed.contains("://")) trimmed else "https://$trimmed"
        val lower = withScheme.lowercase()
        return if (lower.startsWith("https://") || lower.startsWith("http://")) {
            withScheme
        } else {
            null
        }
    }

    private fun saveCurrentStoreSettings(
        whatsappPhone: String = storeSettingsState.value.whatsappPhone,
        tiktokUrl: String = storeSettingsState.value.tiktokUrl,
        facebookUrl: String = storeSettingsState.value.facebookUrl,
        directLinks: List<DirectLinkDoc> = storeSettingsState.value.directLinks,
        storeAbout: String = storeSettingsState.value.storeAbout,
        storeAddress: String = storeSettingsState.value.storeAddress,
        storeMapUrl: String = storeSettingsState.value.storeMapUrl,
        payoutCardHolder: String = storeSettingsState.value.payoutCardHolder,
        payoutCardDisplay: String = storeSettingsState.value.payoutCardDisplay,
        payoutBankName: String = storeSettingsState.value.payoutBankName,
        payoutNote: String = storeSettingsState.value.payoutNote,
        appLogoUrl: String = storeSettingsState.value.appLogoUrl,
        heroBannerUrl: String = storeSettingsState.value.heroBannerUrl,
        successMessage: String
    ) {
        val cleanTikTok = normalizeHttpUrl(tiktokUrl)
        val cleanFacebook = normalizeHttpUrl(facebookUrl)
        val cleanMapUrl = normalizeHttpUrl(storeMapUrl)
        if (cleanTikTok == null || cleanFacebook == null || cleanMapUrl == null) {
            _uiMessages.tryEmit("يرجى إدخال روابط تبدأ بـ https:// أو http://")
            return
        }
        val cleanLogo = if (appLogoUrl.trim().startsWith("data:image/", ignoreCase = true)) {
            appLogoUrl.trim()
        } else {
            normalizeHttpUrl(appLogoUrl)
        }
        val cleanBanner = if (heroBannerUrl.trim().startsWith("data:image/", ignoreCase = true)) {
            heroBannerUrl.trim()
        } else {
            normalizeHttpUrl(heroBannerUrl)
        }
        if (cleanLogo == null || cleanBanner == null) {
            _uiMessages.tryEmit("يرجى اختيار صورة من الهاتف أو رابط صورة صحيح")
            return
        }
        viewModelScope.launch {
            isSavingStoreSettings.value = true
            repository.saveStoreSettings(
                whatsappPhone = whatsappPhone,
                tiktokUrl = cleanTikTok,
                facebookUrl = cleanFacebook,
                directLinks = directLinks,
                storeAbout = storeAbout,
                storeAddress = storeAddress,
                storeMapUrl = cleanMapUrl,
                payoutCardHolder = payoutCardHolder,
                payoutCardDisplay = payoutCardDisplay,
                payoutBankName = payoutBankName,
                payoutNote = payoutNote,
                appLogoUrl = cleanLogo,
                heroBannerUrl = cleanBanner
            ).onSuccess {
                _uiMessages.tryEmit(successMessage)
            }.onFailure {
                _uiMessages.tryEmit("تعذر الحفظ: صلاحيات المالك مطلوبة")
            }
            isSavingStoreSettings.value = false
        }
    }

    fun saveStoreSettings(
        whatsappPhone: String,
        tiktokUrl: String,
        facebookUrl: String,
        directLinks: List<DirectLinkDoc> = storeSettingsState.value.directLinks
    ) {
        saveCurrentStoreSettings(
            whatsappPhone = whatsappPhone,
            tiktokUrl = tiktokUrl,
            facebookUrl = facebookUrl,
            directLinks = directLinks,
            successMessage = "تم حفظ روابط التواصل والروابط المباشرة سحابياً"
        )
    }

    fun saveStoreBioAndLocation(
        storeAbout: String,
        storeAddress: String,
        storeMapUrl: String
    ) {
        saveCurrentStoreSettings(
            storeAbout = storeAbout,
            storeAddress = storeAddress,
            storeMapUrl = storeMapUrl,
            successMessage = "تم حفظ نبذة المتجر وموقع المحل سحابياً"
        )
    }

    fun saveOwnerPayoutCard(
        cardHolder: String,
        cardDisplay: String,
        bankName: String,
        payoutNote: String
    ) {
        saveCurrentStoreSettings(
            payoutCardHolder = cardHolder,
            payoutCardDisplay = cardDisplay,
            payoutBankName = bankName,
            payoutNote = payoutNote,
            successMessage = "تم حفظ بيانات بطاقة استلام الأموال بنجاح"
        )
    }

    fun saveStoreBrandingImages(
        appLogoUrl: String,
        heroBannerUrl: String
    ) {
        saveCurrentStoreSettings(
            appLogoUrl = appLogoUrl,
            heroBannerUrl = heroBannerUrl,
            successMessage = "تم تحديث صورة وشعار التطبيق لجميع المستخدمين"
        )
    }

    fun addDirectLink(title: String, rawUrl: String) {
        val cleanTitle = title.trim()
        val normalizedUrl = normalizeHttpUrl(rawUrl)
        if (cleanTitle.isEmpty() || normalizedUrl.isNullOrEmpty()) {
            _uiMessages.tryEmit("يرجى إدخال اسم الرابط وعنوان ويب صحيح")
            return
        }
        val updatedLinks = (storeSettingsState.value.directLinks + DirectLinkDoc(title = cleanTitle, url = normalizedUrl)).take(15)
        saveCurrentStoreSettings(
            directLinks = updatedLinks,
            successMessage = "تمت إضافة الرابط المباشر"
        )
    }

    fun removeDirectLink(index: Int) {
        val current = storeSettingsState.value
        if (index !in current.directLinks.indices) return
        val updatedLinks = current.directLinks.filterIndexed { i, _ -> i != index }
        saveCurrentStoreSettings(
            directLinks = updatedLinks,
            successMessage = "تم حذف الرابط المباشر"
        )
    }

    fun sendOwnerNotification(title: String, body: String) {
        viewModelScope.launch {
            isSendingAnnouncement.value = true
            repository.sendAnnouncement(title, body)
                .onSuccess {
                    _uiMessages.tryEmit("تم إرسال الإشعار لجميع مستخدمي التطبيق")
                }
                .onFailure {
                    _uiMessages.tryEmit("تعذر إرسال الإشعار: تأكد من الحقول وصلاحيات المالك")
                }
            isSendingAnnouncement.value = false
        }
    }

    fun deleteOwnerNotification(announcementId: String) {
        viewModelScope.launch {
            repository.deleteAnnouncement(announcementId)
                .onSuccess { _uiMessages.tryEmit("تم حذف الإشعار") }
                .onFailure { _uiMessages.tryEmit("تعذر حذف الإشعار") }
        }
    }
}

