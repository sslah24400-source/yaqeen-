package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CartItemDetail
import com.example.data.model.Product
import com.example.ui.components.ProductImage
import com.example.ui.components.formatUsd
import com.example.ui.state.CartUiState
import com.example.ui.state.StoreSettingsUiState
import com.example.ui.theme.DangerRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartState: CartUiState,
    storeSettings: StoreSettingsUiState,
    isGuest: Boolean,
    onSignInWithGoogle: () -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onPromoInputChanged: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onClearPromo: () -> Unit,
    onPlaceOrder: (name: String, phone: String, address: String, paymentMethod: String) -> Unit,
    onDismissOrderDialog: () -> Unit,
    onBrowseStore: () -> Unit,
    onOpenOrders: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCheckoutSheet by remember { mutableStateOf(false) }

    if (cartState.lastPlacedOrderCode != null) {
        AlertDialog(
            onDismissRequest = onDismissOrderDialog,
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.order_confirmed_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("رقم الطلب: ${cartState.lastPlacedOrderCode}")
                    Text(
                        text = "سيتم تجهيز القطع وشحنها إليك خلال 24-48 ساعة. يمكنك متابعة طلبك من سجل الطلبات.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissOrderDialog()
                        onOpenOrders()
                    },
                    modifier = Modifier.testTag("dialog_view_orders_btn")
                ) {
                    Text(stringResource(R.string.view_orders))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissOrderDialog,
                    modifier = Modifier.testTag("dialog_close_btn")
                ) {
                    Text("حسناً")
                }
            }
        )
    }

    if (showCheckoutSheet) {
        CheckoutBottomSheet(
            totalAmount = cartState.totalAmount,
            storeSettings = storeSettings,
            onDismiss = { showCheckoutSheet = false },
            onConfirm = { name, phone, address, payment ->
                showCheckoutSheet = false
                onPlaceOrder(name, phone, address, payment)
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.cart_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (cartState.totalItemCount > 0) {
                    Text(
                        text = "${cartState.totalItemCount} قطعة في السلة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenOrders,
                modifier = Modifier
                    .height(44.dp)
                    .testTag("cart_orders_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.view_orders))
            }
        }

        if (cartState.items.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.ShoppingBag,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.cart_empty_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.cart_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onBrowseStore,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("cart_browse_store_btn")
                ) {
                    Text(stringResource(R.string.browse_store))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = cartState.items,
                    key = { it.product.id }
                ) { item ->
                    CartItemRow(
                        item = item,
                        onProductClick = { onProductClick(item.product) },
                        onIncrement = { onUpdateQuantity(item.product.id, item.quantity + 1) },
                        onDecrement = { onUpdateQuantity(item.product.id, item.quantity - 1) },
                        onRemove = { onRemoveItem(item.product.id) }
                    )
                }

                // Promo Code Card
                item {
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
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalOffer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "كود الخصم",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (cartState.appliedPromoCode == null) {
                                    SuggestionChip(
                                        onClick = {
                                            onPromoInputChanged("VOLT10")
                                            onApplyPromo()
                                        },
                                        label = { Text("جرب VOLT10") },
                                        modifier = Modifier.testTag("promo_quick_fill")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = cartState.promoCodeInput,
                                    onValueChange = onPromoInputChanged,
                                    placeholder = { Text(stringResource(R.string.promo_hint)) },
                                    singleLine = true,
                                    enabled = cartState.appliedPromoCode == null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("promo_code_input")
                                )
                                if (cartState.appliedPromoCode != null) {
                                    OutlinedButton(
                                        onClick = onClearPromo,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("promo_clear_btn")
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "إلغاء الكود")
                                    }
                                } else {
                                    Button(
                                        onClick = onApplyPromo,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("promo_apply_btn")
                                    ) {
                                        Text(stringResource(R.string.apply_promo))
                                    }
                                }
                            }

                            if (cartState.promoError != null) {
                                Text(
                                    text = cartState.promoError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DangerRed
                                )
                            } else if (cartState.appliedPromoCode != null) {
                                Text(
                                    text = "تم تفعيل خصم 10% بكود ${cartState.appliedPromoCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Order Breakdown Card
                item {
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
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SummaryRow(
                                label = stringResource(R.string.subtotal),
                                value = formatUsd(cartState.subtotal)
                            )
                            SummaryRow(
                                label = stringResource(R.string.delivery_fee),
                                value = if (cartState.deliveryFee == 0.0) "مجاني" else formatUsd(cartState.deliveryFee),
                                highlightValue = cartState.deliveryFee == 0.0
                            )
                            if (cartState.subtotal < 200_000.0) {
                                Text(
                                    text = "أضف قطعاً بقيمة ${formatUsd(200_000.0 - cartState.subtotal)} للحصول على توصيل مجاني",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (cartState.discountAmount > 0) {
                                SummaryRow(
                                    label = stringResource(R.string.discount),
                                    value = "- ${formatUsd(cartState.discountAmount)}",
                                    highlightValue = true
                                )
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.total_amount),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatUsd(cartState.totalAmount),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                tonalElevation = 6.dp,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Button(
                    onClick = {
                        if (isGuest) {
                            onSignInWithGoogle()
                        } else {
                            showCheckoutSheet = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp)
                        .testTag("proceed_checkout_btn"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = if (isGuest) {
                            "سجّل الدخول بحساب Google لإتمام الطلب • ${formatUsd(cartState.totalAmount)}"
                        } else {
                            "${stringResource(R.string.proceed_checkout)} • ${formatUsd(cartState.totalAmount)}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItemDetail,
    onProductClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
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
            .clickable(onClick = onProductClick)
            .testTag("cart_item_${item.product.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProductImage(
                product = item.product,
                contentDescription = item.product.nameAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.product.nameAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.product.categoryNameAr} • ${item.product.voltageTag}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatUsd(item.lineTotal),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("cart_remove_${item.product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "حذف من السلة",
                        tint = DangerRed
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDecrement,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .testTag("cart_minus_${item.product.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = "إنقاص الكمية",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "${item.quantity}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = onIncrement,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .testTag("cart_plus_${item.product.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "زيادة الكمية",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    highlightValue: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = if (highlightValue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CheckoutBottomSheet(
    totalAmount: Double,
    storeSettings: StoreSettingsUiState,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val codLabel = stringResource(R.string.payment_cod)
    val mastercardLabel = stringResource(R.string.payment_card)

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(codLabel) }
    var transferReference by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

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
                text = stringResource(R.string.checkout_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    validationError = null
                },
                label = { Text(stringResource(R.string.customer_name_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_name_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    validationError = null
                },
                label = { Text(stringResource(R.string.customer_phone_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_phone_input")
            )

            OutlinedTextField(
                value = address,
                onValueChange = {
                    address = it
                    validationError = null
                },
                label = { Text(stringResource(R.string.customer_address_label)) },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_address_input")
            )

            Text(
                text = stringResource(R.string.payment_method_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            val methods = listOf(
                codLabel to Icons.Filled.Payments,
                mastercardLabel to Icons.Filled.CreditCard
            )
            methods.forEach { (method, icon) ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (paymentMethod == method) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { paymentMethod = method }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RadioButton(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method }
                        )
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = method,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (paymentMethod == mastercardLabel) {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            MaterialTheme.shapes.medium
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "بيانات التحويل عبر الماستر كارد",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        val hasPayoutCard = storeSettings.payoutCardDisplay.isNotBlank() ||
                            storeSettings.payoutCardHolder.isNotBlank()

                        if (hasPayoutCard) {
                            if (storeSettings.payoutBankName.isNotBlank()) {
                                Text(
                                    text = "المصرف / النوع: ${storeSettings.payoutBankName}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (storeSettings.payoutCardHolder.isNotBlank()) {
                                Text(
                                    text = "اسم المستفيد: ${storeSettings.payoutCardHolder}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (storeSettings.payoutCardDisplay.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "البطاقة: ${storeSettings.payoutCardDisplay}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(storeSettings.payoutCardDisplay))
                                            Toast.makeText(context, "تم نسخ رقم البطاقة", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "نسخ",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("نسخ")
                                    }
                                }
                            }
                            if (storeSettings.payoutNote.isNotBlank()) {
                                Text(
                                    text = storeSettings.payoutNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                text = "يمكنك إرسال الطلب والتنسيق مع صاحب المتجر عبر الدردشة لإتمام تحويل الماستر كارد.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedTextField(
                            value = transferReference,
                            onValueChange = { transferReference = it },
                            label = { Text("رقم إشعار التحويل أو آخر 4 أرقام (اختياري)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_transfer_ref_input")
                        )
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = DangerRed
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val finalPaymentMethod = if (paymentMethod == mastercardLabel && transferReference.isNotBlank()) {
                        "ماستر كارد • مرجع: ${transferReference.trim().take(40)}"
                    } else {
                        paymentMethod
                    }
                    when {
                        name.isBlank() -> validationError = "يرجى إدخال الاسم الكامل"
                        phone.trim().length < 7 -> validationError = "يرجى إدخال رقم هاتف صحيح"
                        address.isBlank() -> validationError = "يرجى إدخال عنوان التوصيل"
                        else -> onConfirm(name, phone, address, finalPaymentMethod)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("checkout_confirm_btn"),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = "${stringResource(R.string.confirm_order)} (${formatUsd(totalAmount)})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
