package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.firebase.DirectLinkDoc
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.preferences.AppThemeMode
import com.example.ui.state.StoreSettingsUiState
import com.example.ui.theme.DangerRed
import com.example.ui.theme.HeroDarkStart
import com.example.ui.theme.VoltGlow

@Composable
fun AccountScreen(
    userName: String,
    userEmail: String?,
    isAdmin: Boolean,
    isGuest: Boolean,
    themeMode: AppThemeMode,
    storeSettings: StoreSettingsUiState,
    favoriteCount: Int,
    unreadNotificationsCount: Int,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenAdminProducts: () -> Unit,
    onSaveStoreLinks: (whatsapp: String, tiktok: String, facebook: String, directLinks: List<DirectLinkDoc>) -> Unit,
    onSaveStoreBioAndLocation: (about: String, address: String, mapUrl: String) -> Unit,
    onSaveOwnerPayoutCard: (holder: String, cardDisplay: String, bankName: String, note: String) -> Unit,
    onSaveBrandingImages: (appLogoUrl: String, heroBannerUrl: String) -> Unit,
    onAddDirectLink: (title: String, url: String) -> Unit,
    onRemoveDirectLink: (Int) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSignOutConfirm by remember { mutableStateOf(false) }
    var showEditSocialDialog by remember { mutableStateOf(false) }
    var showAddDirectLinkDialog by remember { mutableStateOf(false) }
    var showEditBioLocationDialog by remember { mutableStateOf(false) }
    var showEditPayoutCardDialog by remember { mutableStateOf(false) }
    var showEditBrandingDialog by remember { mutableStateOf(false) }
    var isSwitchingGoogleAccount by remember { mutableStateOf(false) }

    val systemIsDark = isSystemInDarkTheme()
    val effectiveDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemIsDark
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = { Text("تسجيل الخروج", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد تسجيل الخروج من حساب ($userName)؟") },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    }
                ) {
                    Text("خروج")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showEditSocialDialog) {
        EditSocialLinksDialog(
            initialWhatsapp = storeSettings.whatsappPhone,
            initialTiktok = storeSettings.tiktokUrl,
            initialFacebook = storeSettings.facebookUrl,
            onDismiss = { showEditSocialDialog = false },
            onSave = { wa, tt, fb ->
                onSaveStoreLinks(wa, tt, fb, storeSettings.directLinks)
                showEditSocialDialog = false
            }
        )
    }

    if (showAddDirectLinkDialog) {
        AddDirectLinkDialog(
            onDismiss = { showAddDirectLinkDialog = false },
            onAdd = { title, url ->
                onAddDirectLink(title, url)
                showAddDirectLinkDialog = false
            }
        )
    }

    if (showEditBioLocationDialog) {
        EditStoreBioLocationDialog(
            initialAbout = storeSettings.storeAbout,
            initialAddress = storeSettings.storeAddress,
            initialMapUrl = storeSettings.storeMapUrl,
            onDismiss = { showEditBioLocationDialog = false },
            onSave = { about, address, mapUrl ->
                onSaveStoreBioAndLocation(about, address, mapUrl)
                showEditBioLocationDialog = false
            }
        )
    }

    if (showEditPayoutCardDialog) {
        EditPayoutCardDialog(
            initialBankName = storeSettings.payoutBankName,
            initialHolder = storeSettings.payoutCardHolder,
            initialCardDisplay = storeSettings.payoutCardDisplay,
            initialNote = storeSettings.payoutNote,
            onDismiss = { showEditPayoutCardDialog = false },
            onSave = { holder, cardDisplay, bankName, note ->
                onSaveOwnerPayoutCard(holder, cardDisplay, bankName, note)
                showEditPayoutCardDialog = false
            }
        )
    }

    if (showEditBrandingDialog) {
        EditAppBrandingDialog(
            initialAppLogoUrl = storeSettings.appLogoUrl,
            initialHeroBannerUrl = storeSettings.heroBannerUrl,
            onDismiss = { showEditBrandingDialog = false },
            onSave = { appLogo, heroBanner ->
                onSaveBrandingImages(appLogo, heroBanner)
                showEditBrandingDialog = false
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header
        item {
            Text(
                text = "الحساب والإعدادات",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Google Account Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        MaterialTheme.shapes.large
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = HeroDarkStart,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = VoltGlow,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = userName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isAdmin) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.VerifiedUser,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "المالك",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = if (isGuest) "زائر (وضع الضيف)" else userEmail ?: "مسجل بحساب Google",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                isSwitchingGoogleAccount = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSwitchingGoogleAccount = false
                                        Toast.makeText(context, "تم تسجيل الدخول بحساب Google", Toast.LENGTH_SHORT).show()
                                    },
                                    onAuthError = { msg ->
                                        isSwitchingGoogleAccount = false
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isSwitchingGoogleAccount = false
                                    }
                                )
                            },
                            enabled = !isSwitchingGoogleAccount,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("account_google_signin_btn"),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Login,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isGuest) "تسجيل الدخول بحساب Google" else "حساب Google آخر",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        if (!isGuest) {
                            OutlinedButton(
                                onClick = { showSignOutConfirm = true },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("account_sign_out_btn"),
                                shape = MaterialTheme.shapes.small,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("خروج")
                            }
                        }
                    }
                }
            }
        }

        // App Image & Launcher Icon Card
        item {
            AppBrandingSettingsCard(
                appLogoUrl = storeSettings.appLogoUrl,
                heroBannerUrl = storeSettings.heroBannerUrl,
                isAdmin = isAdmin,
                onOpenEditBrandingDialog = { showEditBrandingDialog = true }
            )
        }

        // Theme Mode Card (تغيير وضع التطبيق ليلي أو نهاري)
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (effectiveDark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "مظهر التطبيق",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (effectiveDark) "الوضع الليلي مفعّل" else "الوضع النهاري مفعّل",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = effectiveDark,
                            onCheckedChange = { isDark ->
                                onThemeModeChanged(if (isDark) AppThemeMode.DARK else AppThemeMode.LIGHT)
                            },
                            modifier = Modifier.testTag("theme_dark_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val options = listOf(
                            Triple(AppThemeMode.LIGHT, "نهاري", Icons.Filled.LightMode),
                            Triple(AppThemeMode.DARK, "ليلي", Icons.Filled.DarkMode),
                            Triple(AppThemeMode.SYSTEM, "تلقائي", Icons.Filled.BrightnessAuto)
                        )
                        options.forEach { (mode, label, icon) ->
                            FilterChip(
                                selected = themeMode == mode,
                                onClick = { onThemeModeChanged(mode) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_${mode.id}")
                            )
                        }
                    }
                }
            }
        }

        // Quick Store Navigation Shortcuts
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
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenFavorites)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("account_favorites_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = Color(0xFFFF5252)
                            )
                            Text(
                                text = "المفضلات",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (favoriteCount > 0) {
                                Badge {
                                    Text("$favoriteCount")
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenNotifications)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("account_notifications_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isAdmin) "الإشعارات وإرسال تنبيهات للمستخدمين" else "الإشعارات والتنبيهات",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (unreadNotificationsCount > 0) {
                                Badge {
                                    Text("$unreadNotificationsCount")
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenOrders)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("account_orders_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isAdmin) "طلبات العملاء والمتجر" else "طلباتي وسجل الشراء",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (isAdmin) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenAdminProducts)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("account_admin_products_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Inventory2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "إدارة المنتجات والأقسام (صاحب المتجر)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Store Bio & Shop Location Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        MaterialTheme.shapes.large
                    )
                    .testTag("account_store_bio_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "نبذة عن المتجر وموقع المحل",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (isAdmin) {
                            IconButton(
                                onClick = { showEditBioLocationDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_store_bio_location_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "تعديل النبذة وموقع المحل",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Text(
                        text = storeSettings.storeAbout.ifBlank {
                            "متجر ايرون بايك متخصص ببيع قطع غيار وإكسسوارات الدراجات الكهربائية والشحن بضمان حقيقي وتوصيل سريع."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "عنوان المحل",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = storeSettings.storeAddress.ifBlank {
                                    if (isAdmin) "اضغط تعديل لإضافة عنوان المحل ورابط الخريطة" else "سيتم تحديد عنوان المحل قريباً"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (storeSettings.storeMapUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = { openExternalUrl(context, storeSettings.storeMapUrl) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_store_map_btn"),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فتح موقع المحل على الخريطة")
                        }
                    } else if (isAdmin) {
                        OutlinedButton(
                            onClick = { showEditBioLocationDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إضافة النبذة وموقع المحل")
                        }
                    }
                }
            }
        }

        // Payment Methods & Owner Receiving Mastercard Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        MaterialTheme.shapes.large
                    )
                    .testTag("account_payout_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CreditCard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = if (isAdmin) "بطاقة استلام الأموال (ماستر كارد)" else "طرق الدفع المعتمدة",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "الدفع عند الاستلام • الدفع عن طريق الماستر كارد",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (isAdmin) {
                            IconButton(
                                onClick = { showEditPayoutCardDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_payout_card_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "تعديل بطاقة الماستر كارد",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (storeSettings.payoutCardDisplay.isNotBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (storeSettings.payoutBankName.isNotBlank()) {
                                    Text(
                                        text = "المصرف / النوع: ${storeSettings.payoutBankName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (storeSettings.payoutCardHolder.isNotBlank()) {
                                    Text(
                                        text = "اسم المستفيد: ${storeSettings.payoutCardHolder}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = "البطاقة للتحويل: ${storeSettings.payoutCardDisplay}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (storeSettings.payoutNote.isNotBlank()) {
                                    Text(
                                        text = storeSettings.payoutNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else if (isAdmin) {
                        Text(
                            text = "أضف بيانات بطاقة الماستر كارد الخاصة بك ليتمكن العملاء من التحويل إليها عند اختيار الدفع بالماستر كارد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "يمكنك الدفع نقداً عند الاستلام أو عبر التحويل لبطاقة الماستر كارد داخل سلة المشتريات.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isAdmin) {
                        Button(
                            onClick = { showEditPayoutCardDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("manage_payout_card_btn"),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CreditCard,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (storeSettings.payoutCardDisplay.isBlank()) {
                                    "إضافة بطاقة الماستر كارد للاستلام"
                                } else {
                                    "تحديث بطاقة الماستر كارد"
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Section: WhatsApp, TikTok, Facebook & Custom Direct Links + Owner Controls
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        MaterialTheme.shapes.large
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تواصل معنا والروابط المباشرة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAdmin) "يمكنك تعديل الروابط وإضافة روابط جديدة للجميع" else "تابعنا أو تواصل معنا مباشرة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isAdmin) {
                            IconButton(
                                onClick = { showEditSocialDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_social_links_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "تعديل أرقام وروابط التواصل",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // WhatsApp
                    SocialLinkRow(
                        icon = Icons.Filled.Chat,
                        iconTint = Color(0xFF25D366),
                        title = "واتساب",
                        subtitle = storeSettings.whatsappPhone.ifBlank { "لم يتم إضافة رقم الواتساب بعد" },
                        enabled = storeSettings.whatsappPhone.isNotBlank(),
                        onClick = {
                            val digits = storeSettings.whatsappPhone.filter { it.isDigit() }
                            if (digits.isNotEmpty()) {
                                openExternalUrl(context, "https://wa.me/$digits")
                            }
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    // TikTok
                    SocialLinkRow(
                        icon = Icons.Filled.MusicNote,
                        iconTint = MaterialTheme.colorScheme.onSurface,
                        title = "تيك توك",
                        subtitle = storeSettings.tiktokUrl.ifBlank { "لم يتم إضافة حساب تيك توك بعد" },
                        enabled = storeSettings.tiktokUrl.isNotBlank(),
                        onClick = {
                            if (storeSettings.tiktokUrl.isNotBlank()) {
                                openExternalUrl(context, storeSettings.tiktokUrl)
                            }
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    // Facebook
                    SocialLinkRow(
                        icon = Icons.Filled.Public,
                        iconTint = Color(0xFF1877F2),
                        title = "فيسبوك",
                        subtitle = storeSettings.facebookUrl.ifBlank { "لم يتم إضافة حساب فيسبوك بعد" },
                        enabled = storeSettings.facebookUrl.isNotBlank(),
                        onClick = {
                            if (storeSettings.facebookUrl.isNotBlank()) {
                                openExternalUrl(context, storeSettings.facebookUrl)
                            }
                        }
                    )

                    // Direct Custom Links
                    if (storeSettings.directLinks.isNotEmpty() || isAdmin) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "روابط مباشرة",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (isAdmin) {
                                TextButton(
                                    onClick = { showAddDirectLinkDialog = true },
                                    modifier = Modifier.testTag("add_direct_link_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddLink,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("إضافة رابط مباشر")
                                }
                            }
                        }

                        if (storeSettings.directLinks.isEmpty()) {
                            Text(
                                text = "اضغط على (إضافة رابط مباشر) لإضافة قناة تليكرام أو موقع أو خريطة المحل.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                storeSettings.directLinks.forEachIndexed { index, link ->
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { openExternalUrl(context, link.url) }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Link,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = link.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = link.url,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (isAdmin) {
                                                IconButton(
                                                    onClick = { onRemoveDirectLink(index) },
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.DeleteOutline,
                                                        contentDescription = "حذف ${link.title}",
                                                        tint = DangerRed
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                    contentDescription = "فتح الرابط",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isAdmin) {
                        Button(
                            onClick = { showEditSocialDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_manage_social_button"),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تعديل الواتساب والتيك توك والفيسبوك")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialLinkRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (enabled) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "فتح $title",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun EditSocialLinksDialog(
    initialWhatsapp: String,
    initialTiktok: String,
    initialFacebook: String,
    onDismiss: () -> Unit,
    onSave: (whatsapp: String, tiktok: String, facebook: String) -> Unit
) {
    var whatsapp by remember { mutableStateOf(initialWhatsapp) }
    var tiktok by remember { mutableStateOf(initialTiktok) }
    var facebook by remember { mutableStateOf(initialFacebook) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تحديث روابط المتجر", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("رقم الواتساب (مع رمز الدولة)") },
                    placeholder = { Text("مثلاً +9647701234567") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tiktok,
                    onValueChange = { tiktok = it },
                    label = { Text("رابط حساب تيك توك") },
                    placeholder = { Text("https://www.tiktok.com/@...") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = facebook,
                    onValueChange = { facebook = it },
                    label = { Text("رابط حساب فيسبوك") },
                    placeholder = { Text("https://www.facebook.com/...") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(whatsapp, tiktok, facebook) }) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun AddDirectLinkDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, url: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة رابط مباشر", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; error = null },
                    label = { Text("اسم الرابط *") },
                    placeholder = { Text("مثلاً: قناة التليكرام أو موقع المحل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it; error = null },
                    label = { Text("الرابط المباشر *") },
                    placeholder = { Text("https://...") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedUrl = url.trim()
                    val lower = trimmedUrl.lowercase()
                    when {
                        title.isBlank() -> error = "أدخل اسماً للرابط"
                        trimmedUrl.isBlank() -> error = "أدخل عنوان الرابط"
                        trimmedUrl.contains("://") && !lower.startsWith("http://") && !lower.startsWith("https://") ->
                            error = "الروابط المسموحة هي http:// أو https:// فقط"
                        else -> onAdd(title, trimmedUrl)
                    }
                }
            ) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun EditStoreBioLocationDialog(
    initialAbout: String,
    initialAddress: String,
    initialMapUrl: String,
    onDismiss: () -> Unit,
    onSave: (about: String, address: String, mapUrl: String) -> Unit
) {
    var about by remember { mutableStateOf(initialAbout) }
    var address by remember { mutableStateOf(initialAddress) }
    var mapUrl by remember { mutableStateOf(initialMapUrl) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("نبذة المتجر وموقع المحل", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = about,
                    onValueChange = { about = it },
                    label = { Text("نبذة عن المتجر") },
                    placeholder = { Text("اكتب نبذة مختصرة عن خدمات المتجر والضمان...") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bio_input")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("عنوان المحل") },
                    placeholder = { Text("مثلاً: بغداد - الكرادة - قرب ساحة كهرمانة") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_address_input")
                )
                OutlinedTextField(
                    value = mapUrl,
                    onValueChange = { mapUrl = it; error = null },
                    label = { Text("رابط موقع المحل (خرائط Google)") },
                    placeholder = { Text("https://maps.google.com/...") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_map_url_input")
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedUrl = mapUrl.trim()
                    val lower = trimmedUrl.lowercase()
                    if (trimmedUrl.isNotEmpty() && trimmedUrl.contains("://") &&
                        !lower.startsWith("http://") && !lower.startsWith("https://")
                    ) {
                        error = "الرابط يجب أن يبدأ بـ https:// أو http://"
                    } else {
                        onSave(about, address, trimmedUrl)
                    }
                },
                modifier = Modifier.testTag("save_bio_location_btn")
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun EditPayoutCardDialog(
    initialBankName: String,
    initialHolder: String,
    initialCardDisplay: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (holder: String, cardDisplay: String, bankName: String, note: String) -> Unit
) {
    var bankName by remember { mutableStateOf(initialBankName) }
    var holder by remember { mutableStateOf(initialHolder) }
    var cardDisplay by remember { mutableStateOf(initialCardDisplay) }
    var note by remember { mutableStateOf(initialNote) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("بطاقة استلام الأموال (ماستر كارد)", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ملاحظة أمان: أدخل اسم المستفيد ورقم البطاقة أو حساب التحويل العام فقط لتظهر للعملاء. لا تدخل الرمز السري أو رمز CVV أو تاريخ الانتهاء.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("اسم المصرف أو البطاقة") },
                    placeholder = { Text("مثلاً: ماستر كارد الرافدين / كي كارد / سوبر كي") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payout_bank_input")
                )
                OutlinedTextField(
                    value = holder,
                    onValueChange = { holder = it; error = null },
                    label = { Text("اسم صاحب البطاقة *") },
                    placeholder = { Text("الاسم الكامل لصاحب الحساب") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payout_holder_input")
                )
                OutlinedTextField(
                    value = cardDisplay,
                    onValueChange = { cardDisplay = it; error = null },
                    label = { Text("رقم البطاقة أو معرّف الاستلام *") },
                    placeholder = { Text("مثلاً: 5421 •••• •••• 8890 أو رقم المحفظة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payout_card_display_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ملاحظة للعميل عند التحويل") },
                    placeholder = { Text("مثلاً: أرفق رقم الهاتف أو لقطة التحويل في الدردشة") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payout_note_input")
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        holder.trim().length < 2 -> error = "أدخل اسم صاحب البطاقة"
                        cardDisplay.trim().length < 4 -> error = "أدخل رقم البطاقة أو حساب الاستلام"
                        else -> onSave(holder, cardDisplay, bankName, note)
                    }
                },
                modifier = Modifier.testTag("save_payout_card_btn")
            ) {
                Text("حفظ البطاقة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

private fun openExternalUrl(context: Context, rawUrl: String) {
    val clean = rawUrl.trim()
    val lower = clean.lowercase()
    if (!lower.startsWith("https://") && !lower.startsWith("http://")) {
        Toast.makeText(context, "الرابط غير صالح", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean))
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "تعذر فتح الرابط على هذا الجهاز", Toast.LENGTH_SHORT).show()
    }
}
