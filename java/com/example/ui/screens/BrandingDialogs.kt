package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.branding.LauncherIconStyle
import com.example.ui.components.DynamicBrandImage
import com.example.ui.components.encodePickedImageToDataUrl
import com.example.ui.components.isAllowedBrandImageInput
import com.example.ui.theme.DangerRed
import kotlinx.coroutines.launch

@Composable
fun AppBrandingSettingsCard(
    appLogoUrl: String,
    heroBannerUrl: String,
    isAdmin: Boolean,
    onOpenEditBrandingDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeLauncherStyle by remember {
        mutableStateOf(LauncherIconStyle.getActiveStyle(context))
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                MaterialTheme.shapes.large
            )
            .testTag("account_app_branding_card")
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
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(56.dp)
                ) {
                    DynamicBrandImage(
                        imageSource = appLogoUrl,
                        contentDescription = "صورة شعار التطبيق",
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_ironbike_logo),
                            contentDescription = "شعار ايرون بايك",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "صورة وأيقونة التطبيق",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAdmin) {
                            "غيّر أيقونة التطبيق على شاشة الهاتف أو ارفع صورة شعار وغلاف المتجر للجميع."
                        } else {
                            "اختر شكل أيقونة ايرون بايك المفضلة على شاشة هاتفك."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))

            Text(
                text = "أيقونة التطبيق على شاشة الهاتف",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = LauncherIconStyle.entries,
                    key = { it.aliasClassName }
                ) { style ->
                    val isSelected = activeLauncherStyle == style
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                if (!isSelected) {
                                    LauncherIconStyle.setActiveStyle(context, style)
                                    activeLauncherStyle = style
                                    Toast.makeText(
                                        context,
                                        "تم تغيير أيقونة التطبيق إلى (${style.labelAr})، ستتحدث على شاشة الهاتف خلال لحظات",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("launcher_icon_${style.name.lowercase()}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.width(74.dp)
                        ) {
                            Box(modifier = Modifier.size(46.dp)) {
                                Image(
                                    painter = painterResource(id = style.previewDrawableRes),
                                    contentDescription = style.labelAr,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "محددة",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = style.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (isAdmin) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                Button(
                    onClick = onOpenEditBrandingDialog,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_edit_app_branding_btn"),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(
                        imageVector = Icons.Filled.Image,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (appLogoUrl.isBlank() && heroBannerUrl.isBlank()) {
                            "تغيير صورة وشعار التطبيق من الاستوديو"
                        } else {
                            "تحديث صورة وشعار التطبيق (${if (heroBannerUrl.isNotBlank()) "مخصّصة" else "شعار مخصّص"})"
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EditAppBrandingDialog(
    initialAppLogoUrl: String,
    initialHeroBannerUrl: String,
    onDismiss: () -> Unit,
    onSave: (appLogoUrl: String, heroBannerUrl: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var logoValue by remember { mutableStateOf(initialAppLogoUrl) }
    var bannerValue by remember { mutableStateOf(initialHeroBannerUrl) }
    var logoUrlInput by remember {
        mutableStateOf(if (initialAppLogoUrl.startsWith("http", ignoreCase = true)) initialAppLogoUrl else "")
    }
    var bannerUrlInput by remember {
        mutableStateOf(if (initialHeroBannerUrl.startsWith("http", ignoreCase = true)) initialHeroBannerUrl else "")
    }
    var isProcessingLogo by remember { mutableStateOf(false) }
    var isProcessingBanner by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val pickLogoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingLogo = true
            errorMessage = null
            scope.launch {
                val encoded = encodePickedImageToDataUrl(
                    context = context,
                    uri = uri,
                    maxDimensionPx = 280,
                    maxBase64Length = 120000
                )
                isProcessingLogo = false
                if (encoded != null) {
                    logoValue = encoded
                    logoUrlInput = ""
                } else {
                    errorMessage = "تعذر معالجة صورة الشعار المختارة، جرب صورة أخرى"
                }
            }
        }
    }

    val pickBannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingBanner = true
            errorMessage = null
            scope.launch {
                val encoded = encodePickedImageToDataUrl(
                    context = context,
                    uri = uri,
                    maxDimensionPx = 680,
                    maxBase64Length = 190000
                )
                isProcessingBanner = false
                if (encoded != null) {
                    bannerValue = encoded
                    bannerUrlInput = ""
                } else {
                    errorMessage = "تعذر معالجة صورة الغلاف المختارة، جرب صورة أخرى"
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تغيير صورة وشعار التطبيق", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "صورة شعار التطبيق (تظهر في أعلى الواجهة الرئيسية)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(64.dp)
                    ) {
                        DynamicBrandImage(
                            imageSource = logoValue,
                            contentDescription = "معاينة الشعار",
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_ironbike_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                pickLogoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isProcessingLogo,
                            modifier = Modifier.testTag("pick_app_logo_btn")
                        ) {
                            if (isProcessingLogo) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اختيار من الاستوديو")
                        }
                        if (logoValue.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    logoValue = ""
                                    logoUrlInput = ""
                                }
                            ) {
                                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("الافتراضي")
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = logoUrlInput,
                    onValueChange = {
                        logoUrlInput = it
                        logoValue = it
                        errorMessage = null
                    },
                    label = { Text("أو رابط صورة الشعار (https://...)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Text(
                    text = "صورة غلاف الواجهة الرئيسية (اختياري)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (bannerValue.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    ) {
                        DynamicBrandImage(
                            imageSource = bannerValue,
                            contentDescription = "معاينة صورة الغلاف",
                            modifier = Modifier.fillMaxSize()
                        ) {}
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            pickBannerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isProcessingBanner,
                        modifier = Modifier.testTag("pick_hero_banner_btn")
                    ) {
                        if (isProcessingBanner) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("صورة غلاف من الاستوديو")
                    }
                    if (bannerValue.isNotBlank()) {
                        TextButton(
                            onClick = {
                                bannerValue = ""
                                bannerUrlInput = ""
                            }
                        ) {
                            Text("إزالة الغلاف")
                        }
                    }
                }
                OutlinedTextField(
                    value = bannerUrlInput,
                    onValueChange = {
                        bannerUrlInput = it
                        bannerValue = it
                        errorMessage = null
                    },
                    label = { Text("أو رابط صورة الغلاف (https://...)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedLogo = logoValue.trim()
                    val trimmedBanner = bannerValue.trim()
                    when {
                        !isAllowedBrandImageInput(trimmedLogo) ->
                            errorMessage = "رابط الشعار يجب أن يبدأ بـ https:// أو http://"
                        !isAllowedBrandImageInput(trimmedBanner) ->
                            errorMessage = "رابط الغلاف يجب أن يبدأ بـ https:// أو http://"
                        else -> onSave(trimmedLogo, trimmedBanner)
                    }
                },
                enabled = !isProcessingLogo && !isProcessingBanner,
                modifier = Modifier.testTag("save_app_branding_btn")
            ) {
                Text("حفظ للجميع")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
