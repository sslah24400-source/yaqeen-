package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Product
import com.example.data.model.StoreCategory
import com.example.ui.components.DynamicBrandImage
import com.example.ui.components.ProductImage
import com.example.ui.components.categoryIconForKey
import com.example.ui.components.encodePickedImageToDataUrl
import com.example.ui.components.formatUsd
import com.example.ui.components.isAllowedBrandImageInput
import com.example.ui.theme.DangerRed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProductsScreen(
    products: List<Product>,
    categories: List<StoreCategory>,
    onBack: () -> Unit,
    onAddCategory: (nameAr: String, subtitleAr: String, iconKey: String) -> Unit,
    onDeleteCategory: (categoryId: String) -> Unit,
    onRestoreDefaultCategories: () -> Unit,
    onSaveProduct: (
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
    ) -> Unit,
    onDeleteProduct: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var isEditorOpen by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var isCategoryManagerOpen by remember { mutableStateOf(false) }

    if (productToDelete != null) {
        val target = productToDelete!!
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("حذف المنتج", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف (${target.nameAr}) من المتجر السحابي؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(target.id)
                        productToDelete = null
                    }
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (isCategoryManagerOpen) {
        CategoriesManagerBottomSheet(
            categories = categories,
            products = products,
            onDismiss = { isCategoryManagerOpen = false },
            onAddCategory = onAddCategory,
            onDeleteCategory = onDeleteCategory,
            onRestoreDefaults = onRestoreDefaultCategories
        )
    }

    if (isEditorOpen) {
        ProductEditorBottomSheet(
            initialProduct = editingProduct,
            categories = categories,
            onDismiss = {
                isEditorOpen = false
                editingProduct = null
            },
            onSave = { name, subtitle, catId, price, oldPrice, voltage, highlight, compat, warranty, stock, desc, imageUrl, featured ->
                onSaveProduct(
                    editingProduct?.id,
                    name,
                    subtitle,
                    catId,
                    price,
                    oldPrice,
                    voltage,
                    highlight,
                    compat,
                    warranty,
                    stock,
                    desc,
                    imageUrl,
                    featured
                )
                isEditorOpen = false
                editingProduct = null
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingProduct = null
                    isEditorOpen = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("admin_add_product_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text("إضافة منتج", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
                    }
                    Column {
                        Text(
                            text = "إدارة المنتجات (صاحب المتجر)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "أضف، عدّل، أو احذف القطع وتظهر فوراً لجميع العملاء",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Cloud Sync Summary Banner + Category Manager Trigger
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "المنتجات: ${products.size} • الأقسام: ${categories.size}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "مزامنة سحابية مباشرة عبر Firebase لجميع الأجهزة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { isCategoryManagerOpen = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("admin_manage_categories_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Category,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "  إدارة الأقسام (إضافة أو حذف قسم)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = products,
                    key = { it.id }
                ) { product ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                MaterialTheme.shapes.medium
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProductImage(
                                product = product,
                                contentDescription = product.nameAr,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = product.nameAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${product.categoryNameAr} • ${product.voltageTag} • الكمية: ${product.stockCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatUsd(product.priceUsd),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(
                                onClick = {
                                    editingProduct = product
                                    isEditorOpen = true
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("admin_edit_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "تعديل ${product.nameAr}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { productToDelete = product },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("admin_delete_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "حذف ${product.nameAr}",
                                    tint = DangerRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductEditorBottomSheet(
    initialProduct: Product?,
    categories: List<StoreCategory>,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val availableCats = categories.ifEmpty { StoreCategory.defaultStoreCategories }
    var selectedCategoryId by remember {
        mutableStateOf(
            initialProduct?.categoryId?.takeIf { id -> availableCats.any { it.id == id } }
                ?: availableCats.firstOrNull()?.id
                ?: "batteries"
        )
    }
    var nameAr by remember { mutableStateOf(initialProduct?.nameAr ?: "") }
    var subtitleAr by remember { mutableStateOf(initialProduct?.subtitleAr ?: "") }
    var priceText by remember {
        mutableStateOf(
            initialProduct?.priceUsd?.toLong()?.takeIf { it > 0L }?.toString() ?: ""
        )
    }
    var oldPriceText by remember {
        mutableStateOf(
            initialProduct?.oldPriceUsd?.toLong()?.takeIf { it > 0L }?.toString() ?: ""
        )
    }
    var voltageTag by remember { mutableStateOf(initialProduct?.voltageTag ?: "48V") }
    var specHighlight by remember { mutableStateOf(initialProduct?.specHighlight ?: "") }
    var compatibility by remember { mutableStateOf(initialProduct?.compatibility ?: "") }
    var stockText by remember { mutableStateOf(initialProduct?.stockCount?.toString() ?: "10") }
    var warrantyText by remember { mutableStateOf(initialProduct?.warrantyMonths?.toString() ?: "6") }
    var descriptionAr by remember { mutableStateOf(initialProduct?.descriptionAr ?: "") }
    var imageUrlInput by remember {
        mutableStateOf(initialProduct?.customImagePath?.trim() ?: "")
    }
    var isEncodingImage by remember { mutableStateOf(false) }
    var isFeatured by remember { mutableStateOf(initialProduct?.isFeatured ?: true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val pickProductPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isEncodingImage = true
            errorText = null
            coroutineScope.launch {
                val encoded = encodePickedImageToDataUrl(
                    context = context,
                    uri = uri,
                    maxDimensionPx = 480,
                    maxBase64Length = 150_000
                )
                isEncodingImage = false
                if (encoded != null) {
                    imageUrlInput = encoded
                } else {
                    errorText = "تعذر معالجة الصورة المختارة، جرّب صورة أخرى"
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initialProduct == null) "إضافة منتج جديد" else "تعديل المنتج",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Image Preview Box (Gallery Photo, Cloud URL, or Category Studio Photo)
            val selectedCategoryObj = availableCats.firstOrNull { it.id == selectedCategoryId }
            val fallbackPainter = painterResource(
                id = selectedCategoryObj?.imageRes ?: R.drawable.img_cat_throttle
            )
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(MaterialTheme.shapes.medium)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    DynamicBrandImage(
                        imageSource = imageUrlInput,
                        contentDescription = "معاينة صورة المنتج",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Image(
                            painter = fallbackPainter,
                            contentDescription = "صورة القسم الافتراضية",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (isEncodingImage) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        pickProductPhotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isEncodingImage,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_pick_product_image_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("اختيار صورة من الاستوديو")
                }

                if (imageUrlInput.isNotBlank()) {
                    TextButton(
                        onClick = { imageUrlInput = "" },
                        modifier = Modifier.testTag("admin_clear_product_image_btn")
                    ) {
                        Text("إزالة الصورة", color = DangerRed)
                    }
                }
            }

            val isDataUri = imageUrlInput.trim().startsWith("data:image/", ignoreCase = true)
            if (isDataUri) {
                Text(
                    text = "تم إرفاق صورة من الهاتف بنجاح وجاهزة للحفظ والمزامنة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            OutlinedTextField(
                value = if (isDataUri) "" else imageUrlInput,
                onValueChange = { imageUrlInput = it; errorText = null },
                label = { Text("رابط صورة المنتج (https://... اختياري)") },
                placeholder = {
                    Text(
                        if (isDataUri) "تم اختيار صورة من الاستوديو (أو الصق رابطاً لاستبدالها)"
                        else "اتركه فارغاً لاستخدام صورة القسم الجاهزة"
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "اختر القسم",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(
                    items = availableCats,
                    key = { it.id }
                ) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { selectedCategoryId = cat.id },
                        label = { Text(cat.arabicName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("admin_cat_${cat.id}")
                    )
                }
            }

            OutlinedTextField(
                value = nameAr,
                onValueChange = { nameAr = it; errorText = null },
                label = { Text("اسم القطعة *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_name_input")
            )

            OutlinedTextField(
                value = subtitleAr,
                onValueChange = { subtitleAr = it },
                label = { Text("عنوان فرعي قصير") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it; errorText = null },
                    label = { Text("السعر (د.ع) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_price_input")
                )
                OutlinedTextField(
                    value = oldPriceText,
                    onValueChange = { oldPriceText = it },
                    label = { Text("السعر قبل الخصم (د.ع)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = voltageTag,
                    onValueChange = { voltageTag = it },
                    label = { Text("الفولتية / المقاس (مثلاً 48V)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it },
                    label = { Text("الكمية") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = specHighlight,
                    onValueChange = { specHighlight = it },
                    label = { Text("ميزة بارزة (مثلاً مدى 70 كم)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = warrantyText,
                    onValueChange = { warrantyText = it },
                    label = { Text("الضمان (أشهر)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
            }

            OutlinedTextField(
                value = compatibility,
                onValueChange = { compatibility = it },
                label = { Text("التوافق (مثلاً محركات 500W - 1200W)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = descriptionAr,
                onValueChange = { descriptionAr = it },
                label = { Text("وصف القطعة الكامل") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تمييز في قسم الأكثر طلباً",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = isFeatured,
                    onCheckedChange = { isFeatured = it }
                )
            }

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = DangerRed
                )
            }

            Button(
                onClick = {
                    val parsedPrice = priceText.trim().toDoubleOrNull()
                    val trimmedImage = imageUrlInput.trim()
                    if (nameAr.isBlank()) {
                        errorText = "يرجى كتابة اسم القطعة"
                    } else if (parsedPrice == null || parsedPrice <= 0.0) {
                        errorText = "يرجى إدخال سعر صحيح أكبر من صفر"
                    } else if (!isAllowedBrandImageInput(trimmedImage)) {
                        errorText = "يرجى اختيار صورة من الاستوديو أو رابط يبدأ بـ https://"
                    } else {
                        onSave(
                            nameAr,
                            subtitleAr,
                            selectedCategoryId,
                            parsedPrice,
                            oldPriceText.trim().toDoubleOrNull()?.takeIf { it > parsedPrice },
                            voltageTag,
                            specHighlight,
                            compatibility,
                            warrantyText.trim().toIntOrNull() ?: 6,
                            stockText.trim().toIntOrNull() ?: 10,
                            descriptionAr,
                            trimmedImage,
                            isFeatured
                        )
                    }
                },
                enabled = !isEncodingImage,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("admin_save_product_btn"),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = if (initialProduct == null) "حفظ ومزامنة المنتج" else "حفظ التعديلات سحابياً",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoriesManagerBottomSheet(
    categories: List<StoreCategory>,
    products: List<Product>,
    onDismiss: () -> Unit,
    onAddCategory: (nameAr: String, subtitleAr: String, iconKey: String) -> Unit,
    onDeleteCategory: (categoryId: String) -> Unit,
    onRestoreDefaults: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newName by remember { mutableStateOf("") }
    var newSubtitle by remember { mutableStateOf("") }
    var selectedIconKey by remember { mutableStateOf("bolt") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var categoryToDelete by remember { mutableStateOf<StoreCategory?>(null) }

    if (categoryToDelete != null) {
        val target = categoryToDelete!!
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("حذف القسم", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف قسم (${target.arabicName})؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(target.id)
                        categoryToDelete = null
                    }
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "إدارة أقسام المتجر",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Add New Category Card
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "إضافة قسم جديد",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it; errorText = null },
                        label = { Text("اسم القسم *") },
                        placeholder = { Text("مثلاً: عقول ودوائر أو إضاءة LED") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_category_name_input")
                    )
                    OutlinedTextField(
                        value = newSubtitle,
                        onValueChange = { newSubtitle = it },
                        label = { Text("وصف مختصر (اختياري)") },
                        placeholder = { Text("مثلاً: متحكمات 48V و 60V أصلية") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "أيقونة القسم",
                        style = MaterialTheme.typography.labelLarge
                    )
                    val iconOptions = listOf(
                        "bolt" to "كهرباء",
                        "speed" to "سرعة",
                        "battery" to "بطارية",
                        "tire" to "تايرات",
                        "light" to "إنارة",
                        "tools" to "صيانة"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(iconOptions) { (key, label) ->
                            FilterChip(
                                selected = selectedIconKey == key,
                                onClick = { selectedIconKey = key },
                                leadingIcon = {
                                    Icon(
                                        imageVector = categoryIconForKey(key),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed
                        )
                    }

                    Button(
                        onClick = {
                            if (newName.trim().length < 2) {
                                errorText = "أدخل اسم القسم (حرفان على الأقل)"
                            } else {
                                onAddCategory(newName, newSubtitle, selectedIconKey)
                                newName = ""
                                newSubtitle = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_category_submit_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  إضافة القسم", fontWeight = FontWeight.Bold)
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الأقسام الحالية (${categories.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (categories.isEmpty()) {
                    TextButton(onClick = onRestoreDefaults) {
                        Text("استعادة الافتراضية")
                    }
                }
            }

            categories.forEach { cat ->
                val count = products.count { it.categoryId == cat.id }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            MaterialTheme.shapes.medium
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = categoryIconForKey(cat.iconKey),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cat.arabicName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${cat.shortSubtitle} • ($count منتجات)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { categoryToDelete = cat },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_category_${cat.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "حذف قسم ${cat.arabicName}",
                                tint = DangerRed
                            )
                        }
                    }
                }
            }
        }
    }
}
