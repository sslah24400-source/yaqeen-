package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.AnnouncementDoc
import com.example.data.firebase.CartItemDoc
import com.example.data.firebase.CategoryDoc
import com.example.data.firebase.ChatMessageDoc
import com.example.data.firebase.ChatThreadDoc
import com.example.data.firebase.DirectLinkDoc
import com.example.data.firebase.FavoriteDoc
import com.example.data.firebase.OperationType
import com.example.data.firebase.OrderDoc
import com.example.data.firebase.ProductDoc
import com.example.data.firebase.StoreSettingsDoc
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.CartItemDetail
import com.example.data.model.CatalogData
import com.example.data.model.Product
import com.example.data.model.StoreCategory
import com.example.data.preferences.ThemePreferences
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class StoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")
    }

    suspend fun checkIsAdmin(userId: String, email: String?, emailVerified: Boolean): Boolean {
        if (emailVerified && email.equals("sslah24400@gmail.com", ignoreCase = true)) {
            return true
        }
        return try {
            db.collection("admins").document(userId).get().await().exists()
        } catch (_: Exception) {
            false
        }
    }

    fun observeCategories(context: Context): Flow<List<StoreCategory>> = flow {
        val uid = requireUserId()
        val path = "categories"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    val docs = snapshot.toObjects(
                        CategoryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    if (docs.isEmpty()) {
                        val seeded = ThemePreferences.isCategoriesSeeded(context)
                        if (seeded) emptyList() else StoreCategory.defaultStoreCategories
                    } else {
                        docs.sortedBy { it.sortOrder }.map { it.toDomain() }
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun seedInitialCategoriesIfAdmin(context: Context, forceRestore: Boolean = false): Result<Unit> {
        val path = "categories"
        return try {
            val uid = requireUserId()
            if (!forceRestore && ThemePreferences.isCategoriesSeeded(context)) {
                return Result.success(Unit)
            }
            val existing = db.collection(path).limit(1).get().await()
            if (!existing.isEmpty && !forceRestore) {
                ThemePreferences.setCategoriesSeeded(context, true)
                return Result.success(Unit)
            }

            val batch = db.batch()
            StoreCategory.defaultStoreCategories.forEachIndexed { index, category ->
                val docRef = db.collection(path).document(category.id)
                val payload = mapOf(
                    "ownerId" to uid,
                    "nameAr" to category.arabicName,
                    "subtitleAr" to category.shortSubtitle,
                    "iconKey" to category.iconKey,
                    "sortOrder" to index.toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(docRef, payload)
            }
            batch.commit().await()
            ThemePreferences.setCategoriesSeeded(context, true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addCategory(
        context: Context,
        nameAr: String,
        subtitleAr: String,
        iconKey: String,
        sortOrder: Int
    ): Result<Unit> {
        var docPath = "categories"
        return try {
            val uid = requireUserId()
            val cleanName = nameAr.trim().take(60)
            require(cleanName.length >= 2) { "اسم القسم يجب أن يكون حرفين على الأقل" }
            val cleanSubtitle = subtitleAr.trim().ifBlank { "قطع غيار $cleanName" }.take(120)
            val safeId = "cat_${System.currentTimeMillis()}"
            val docRef = db.collection("categories").document(safeId)
            docPath = docRef.path

            val payload = mapOf(
                "ownerId" to uid,
                "nameAr" to cleanName,
                "subtitleAr" to cleanSubtitle,
                "iconKey" to iconKey.trim().ifBlank { "bolt" }.take(40),
                "sortOrder" to sortOrder.toLong().coerceIn(0L, 10000L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            ThemePreferences.setCategoriesSeeded(context, true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(context: Context, categoryId: String): Result<Unit> {
        val docPath = "categories/$categoryId"
        return try {
            requireUserId()
            require(categoryId.isNotBlank())
            ThemePreferences.setCategoriesSeeded(context, true)
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeProducts(
        isAdmin: Boolean,
        categoriesFlow: Flow<List<StoreCategory>>
    ): Flow<List<Product>> = flow {
        val uid = requireUserId()
        val path = "products"
        val query: Query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("active", true)
        }
        val docsFlow = query.snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ProductDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }

        emitAll(
            combine(docsFlow, categoriesFlow) { docs, categories ->
                val catMap = categories.associateBy { it.id }
                if (docs.isEmpty()) {
                    CatalogData.products
                } else {
                    docs.sortedByDescending { it.createdAt?.seconds ?: 0L }
                        .map { it.toDomain(catMap) }
                }
            }
        )
    }

    suspend fun seedInitialCatalogIfAdmin(): Result<Unit> {
        val path = "products"
        return try {
            val uid = requireUserId()
            val existing = db.collection(path).limit(1).get().await()
            if (!existing.isEmpty) return Result.success(Unit)

            val batch = db.batch()
            CatalogData.products.forEach { product ->
                val docRef = db.collection(path).document(product.id)
                val serializedSpecs = product.specs.joinToString(";;") { "${it.first}::${it.second}" }
                val payload = mutableMapOf<String, Any>(
                    "ownerId" to uid,
                    "nameAr" to product.nameAr,
                    "subtitleAr" to product.subtitleAr,
                    "categoryId" to product.category.id,
                    "priceUsd" to product.priceUsd,
                    "voltageTag" to product.voltageTag,
                    "specHighlight" to product.specHighlight,
                    "compatibility" to product.compatibility,
                    "warrantyMonths" to product.warrantyMonths.toLong(),
                    "rating" to product.rating,
                    "reviewCount" to product.reviewCount.toLong(),
                    "stockCount" to product.stockCount.toLong(),
                    "descriptionAr" to product.descriptionAr,
                    "specsSerialized" to serializedSpecs,
                    "featured" to product.isFeatured,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (product.oldPriceUsd != null) {
                    payload["oldPriceUsd"] = product.oldPriceUsd
                }
                batch.set(docRef, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveProduct(
        existingId: String?,
        product: Product,
        imageUrl: String?
    ): Result<Unit> {
        var docPath = "products"
        return try {
            val uid = requireUserId()
            require(product.nameAr.length in 2..120) { "اسم المنتج يجب أن يكون بين حرفين و120 حرفاً." }
            require(product.priceUsd > 0.0 && product.priceUsd <= 100_000_000.0) { "السعر غير صالح." }

            val serializedSpecs = product.specs.joinToString(";;") { "${it.first}::${it.second}" }
                .take(1000)

            val trimmedImage = imageUrl?.trim()
            val cleanImage = trimmedImage?.takeIf { candidate ->
                val lower = candidate.lowercase()
                candidate.length <= 160_000 && (
                    lower.startsWith("http://") ||
                        lower.startsWith("https://") ||
                        lower.startsWith("data:image/jpeg;base64,") ||
                        lower.startsWith("data:image/png;base64,") ||
                        lower.startsWith("data:image/webp;base64,")
                    )
            }

            if (existingId != null) {
                val docRef = db.collection("products").document(existingId)
                docPath = docRef.path
                val updateMap = mutableMapOf<String, Any>(
                    "nameAr" to product.nameAr.take(120),
                    "subtitleAr" to product.subtitleAr.take(200),
                    "categoryId" to product.categoryId.ifBlank { product.category.id },
                    "priceUsd" to product.priceUsd,
                    "voltageTag" to product.voltageTag.take(40),
                    "specHighlight" to product.specHighlight.take(80),
                    "compatibility" to product.compatibility.take(150),
                    "warrantyMonths" to product.warrantyMonths.toLong().coerceIn(0L, 120L),
                    "rating" to product.rating.coerceIn(0.0, 5.0),
                    "reviewCount" to product.reviewCount.toLong().coerceAtLeast(0L),
                    "stockCount" to product.stockCount.toLong().coerceIn(0L, 100000L),
                    "descriptionAr" to product.descriptionAr.take(1000),
                    "specsSerialized" to serializedSpecs,
                    "featured" to product.isFeatured,
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val cleanOldPrice = product.oldPriceUsd?.takeIf { it > product.priceUsd && it <= 200_000_000.0 }
                if (cleanOldPrice != null) {
                    updateMap["oldPriceUsd"] = cleanOldPrice
                }
                if (trimmedImage != null) {
                    updateMap["imageUrl"] = cleanImage ?: ""
                }
                docRef.update(updateMap).await()
            } else {
                val docRef = db.collection("products").document()
                docPath = docRef.path
                val createMap = mutableMapOf<String, Any?>(
                    "ownerId" to uid,
                    "nameAr" to product.nameAr.take(120),
                    "subtitleAr" to product.subtitleAr.take(200),
                    "categoryId" to product.categoryId.ifBlank { product.category.id },
                    "priceUsd" to product.priceUsd,
                    "oldPriceUsd" to product.oldPriceUsd?.takeIf { it > product.priceUsd && it <= 200_000_000.0 },
                    "voltageTag" to product.voltageTag.take(40),
                    "specHighlight" to product.specHighlight.take(80),
                    "compatibility" to product.compatibility.take(150),
                    "warrantyMonths" to product.warrantyMonths.toLong().coerceIn(0L, 120L),
                    "rating" to product.rating.coerceIn(0.0, 5.0),
                    "reviewCount" to product.reviewCount.toLong().coerceAtLeast(0L),
                    "stockCount" to product.stockCount.toLong().coerceIn(0L, 100000L),
                    "descriptionAr" to product.descriptionAr.take(1000),
                    "specsSerialized" to serializedSpecs,
                    "imageUrl" to cleanImage,
                    "featured" to product.isFeatured,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        val docPath = "products/$productId"
        return try {
            requireUserId()
            require(productId.isNotBlank())
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeCart(userId: String, productsFlow: Flow<List<Product>>): Flow<List<CartItemDetail>> {
        val path = "users/$userId/cart"
        val cartDocsFlow = db.collection("users").document(userId).collection("cart")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CartItemDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }

        return combine(cartDocsFlow, productsFlow) { cartDocs, products ->
            val productMap = products.associateBy { it.id }
            cartDocs.mapNotNull { doc ->
                val product = productMap[doc.productId] ?: CatalogData.findById(doc.productId)
                product?.let { CartItemDetail(product = it, quantity = doc.quantity.toInt().coerceAtLeast(1)) }
            }
        }
    }

    suspend fun addToCart(userId: String, productId: String, quantityToAdd: Int = 1): Result<Unit> {
        val docPath = "users/$userId/cart/$productId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user cart write." }
            val docRef = db.collection("users").document(uid).collection("cart").document(productId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val currentQty = (snap.getLong("quantity") ?: 0L).toInt()
                val newQty = (currentQty + quantityToAdd).coerceIn(1, 99).toLong()
                docRef.update(
                    mapOf(
                        "quantity" to newQty,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "productId" to productId,
                        "quantity" to quantityToAdd.coerceIn(1, 99).toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(userId: String, productId: String, quantity: Int): Result<Unit> {
        val docPath = "users/$userId/cart/$productId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("cart").document(productId)
            if (quantity <= 0) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to quantity.coerceIn(1, 99).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeFromCart(userId: String, productId: String): Result<Unit> {
        val docPath = "users/$userId/cart/$productId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(uid).collection("cart").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeFavorites(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FavoriteDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.productId }.toSet()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleFavorite(userId: String, productId: String): Result<Unit> {
        val docPath = "users/$userId/favorites/$productId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("favorites").document(productId)
            if (docRef.get().await().exists()) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "productId" to productId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeOrders(userId: String, isAdmin: Boolean): Flow<List<OrderDoc>> = flow {
        val path = "orders"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("userId", userId)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        OrderDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun placeOrder(
        userId: String,
        customerName: String,
        phone: String,
        address: String,
        paymentMethod: String,
        items: List<CartItemDetail>,
        subtotal: Double,
        deliveryFee: Double,
        discountAmount: Double,
        totalAmount: Double
    ): Result<String> {
        var docPath = "orders"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(items.isNotEmpty())
            val code = "IB-${Random.nextInt(10000, 99999)}"
            val summary = items.joinToString(" • ") { "${it.product.nameAr} (×${it.quantity})" }.take(1500)
            val totalCount = items.sumOf { it.quantity }.toLong().coerceIn(1L, 1000L)

            val docRef = db.collection("orders").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "orderCode" to code,
                "customerName" to customerName.trim().take(100),
                "phone" to phone.trim().take(32),
                "address" to address.trim().take(300),
                "paymentMethod" to paymentMethod.trim().take(120),
                "itemsSummary" to summary,
                "itemCount" to totalCount,
                "subtotalAmount" to subtotal,
                "deliveryFee" to deliveryFee,
                "discountAmount" to discountAmount,
                "totalAmount" to totalAmount,
                "status" to "قيد التجهيز",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            val cartSnap = db.collection("users").document(uid).collection("cart").get().await()
            if (!cartSnap.isEmpty) {
                val batch = db.batch()
                cartSnap.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit> {
        val docPath = "orders/$orderId"
        return try {
            requireUserId()
            require(newStatus in listOf("قيد التجهيز", "تم الشحن", "تم التسليم"))
            db.collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeChatMessages(chatUserId: String): Flow<List<ChatMessageDoc>> = flow {
        val path = "chats/$chatUserId/messages"
        emitAll(
            db.collection("chats").document(chatUserId).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessageDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllChatThreads(): Flow<List<ChatThreadDoc>> = flow {
        val path = "chats"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatThreadDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun sendChatMessage(
        chatUserId: String,
        senderRole: String,
        customerName: String,
        text: String,
        attachedProductId: String?
    ): Result<Unit> {
        var docPath = "chats/$chatUserId/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(1000)
            require(cleanText.isNotEmpty())

            val threadRef = db.collection("chats").document(chatUserId)
            val threadSnap = threadRef.get().await()
            val safeName = customerName.ifBlank { "عميل ايرون بايك" }.take(100)
            if (threadSnap.exists()) {
                threadRef.update(
                    mapOf(
                        "customerName" to safeName,
                        "lastMessage" to cleanText.take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                threadRef.set(
                    mapOf(
                        "userId" to chatUserId,
                        "customerName" to safeName,
                        "lastMessage" to cleanText.take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val msgRef = threadRef.collection("messages").document()
            docPath = msgRef.path
            val msgPayload = mutableMapOf<String, Any?>(
                "senderId" to uid,
                "senderRole" to senderRole,
                "text" to cleanText,
                "attachedProductId" to attachedProductId?.takeIf { it.isNotBlank() },
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            msgRef.set(msgPayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeStoreSettings(): Flow<StoreSettingsDoc> = flow {
        val path = "store_settings/public"
        emitAll(
            db.collection("store_settings").document("public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        StoreSettingsDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: StoreSettingsDoc()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStoreSettings(
        whatsappPhone: String,
        tiktokUrl: String,
        facebookUrl: String,
        directLinks: List<DirectLinkDoc>,
        storeAbout: String,
        storeAddress: String,
        storeMapUrl: String,
        payoutCardHolder: String,
        payoutCardDisplay: String,
        payoutBankName: String,
        payoutNote: String,
        appLogoUrl: String = "",
        heroBannerUrl: String = ""
    ): Result<Unit> {
        val docPath = "store_settings/public"
        return try {
            val uid = requireUserId()
            val cleanPhone = whatsappPhone.trim().take(32)
            val cleanTikTok = tiktokUrl.trim().take(300)
            val cleanFacebook = facebookUrl.trim().take(300)
            val cleanAbout = storeAbout.trim().take(500)
            val cleanAddress = storeAddress.trim().take(300)
            val cleanMapUrl = storeMapUrl.trim().take(300)
            val cleanCardHolder = payoutCardHolder.trim().take(100)
            val cleanCardDisplay = payoutCardDisplay.trim().take(40)
            val cleanBankName = payoutBankName.trim().take(80)
            val cleanPayoutNote = payoutNote.trim().take(250)
            val cleanAppLogo = appLogoUrl.trim().take(140000)
            val cleanHeroBanner = heroBannerUrl.trim().take(220000)

            require(cleanTikTok.isEmpty() || cleanTikTok.startsWith("http://") || cleanTikTok.startsWith("https://")) {
                "رابط تيك توك غير صالح"
            }
            require(cleanFacebook.isEmpty() || cleanFacebook.startsWith("http://") || cleanFacebook.startsWith("https://")) {
                "رابط فيسبوك غير صالح"
            }
            require(cleanMapUrl.isEmpty() || cleanMapUrl.startsWith("http://") || cleanMapUrl.startsWith("https://")) {
                "رابط موقع المحل على الخريطة غير صالح"
            }
            fun isAllowedImage(v: String): Boolean {
                val lower = v.lowercase()
                return v.isEmpty() || lower.startsWith("http://") || lower.startsWith("https://") ||
                    lower.startsWith("data:image/jpeg;base64,") ||
                    lower.startsWith("data:image/png;base64,") ||
                    lower.startsWith("data:image/webp;base64,")
            }
            require(isAllowedImage(cleanAppLogo)) { "صورة شعار التطبيق غير صالحة" }
            require(isAllowedImage(cleanHeroBanner)) { "صورة الغلاف غير صالحة" }

            val sanitizedLinks = directLinks
                .filter { it.title.isNotBlank() && (it.url.startsWith("http://") || it.url.startsWith("https://")) }
                .take(15)
                .map {
                    mapOf(
                        "title" to it.title.trim().take(60),
                        "url" to it.url.trim().take(300)
                    )
                }

            val docRef = db.collection("store_settings").document("public")
            val exists = docRef.get().await().exists()
            val payload = mapOf(
                "whatsappPhone" to cleanPhone,
                "tiktokUrl" to cleanTikTok,
                "facebookUrl" to cleanFacebook,
                "directLinks" to sanitizedLinks,
                "storeAbout" to cleanAbout,
                "storeAddress" to cleanAddress,
                "storeMapUrl" to cleanMapUrl,
                "payoutCardHolder" to cleanCardHolder,
                "payoutCardDisplay" to cleanCardDisplay,
                "payoutBankName" to cleanBankName,
                "payoutNote" to cleanPayoutNote,
                "appLogoUrl" to cleanAppLogo,
                "heroBannerUrl" to cleanHeroBanner,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(payload).await()
            } else {
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeAnnouncements(): Flow<List<AnnouncementDoc>> = flow {
        val path = "announcements"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AnnouncementDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun sendAnnouncement(title: String, body: String): Result<Unit> {
        var docPath = "announcements"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            val cleanBody = body.trim().take(600)
            require(cleanTitle.length >= 2) { "عنوان الإشعار قصير جداً" }
            require(cleanBody.length >= 2) { "نص الإشعار قصير جداً" }

            val docRef = db.collection("announcements").document()
            docPath = docRef.path
            val payload = mapOf(
                "senderId" to uid,
                "title" to cleanTitle,
                "body" to cleanBody,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        val docPath = "announcements/$announcementId"
        return try {
            requireUserId()
            require(announcementId.isNotBlank())
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
