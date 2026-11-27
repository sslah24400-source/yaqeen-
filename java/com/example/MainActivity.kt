package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutUser
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.ThemePreferences
import com.example.data.repository.StoreRepository
import com.example.notifications.StoreNotificationHelper
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminProductsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.theme.VoltBikeTheme
import com.example.ui.viewmodel.StoreViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

object StoreRoutes {
    const val HOME = "home"
    const val CATALOG = "catalog"
    const val CART = "cart"
    const val CHAT = "chat"
    const val ACCOUNT = "account"
    const val ORDERS = "orders"
    const val FAVORITES = "favorites"
    const val NOTIFICATIONS = "notifications"
    const val ADMIN_PRODUCTS = "admin_products"
    const val PRODUCT_DETAIL = "product_detail/{productId}"

    fun productDetail(productId: String) = "product_detail/$productId"
}

private data class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        StoreNotificationHelper.ensureChannel(this)
        setContent {
            val context = LocalContext.current
            val themeMode by remember(context) { ThemePreferences.observeThemeMode(context) }
                .collectAsStateWithLifecycle(initialValue = AppThemeMode.SYSTEM)
            val isDarkTheme = when (themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                VoltBikeTheme(darkTheme = isDarkTheme) {
                    VoltBikeRoot(themeMode = themeMode)
                }
            }
        }
    }
}

@Composable
fun VoltBikeRoot(
    themeMode: AppThemeMode
) {
    val auth = remember { Firebase.auth }
    val currentUser by remember(auth) { auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var isGuestMode by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            isGuestMode = false
        }
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val user = currentUser
    when {
        user != null -> {
            key(user.uid) {
                val storeViewModel: StoreViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            StoreViewModel(
                                appContext = context.applicationContext,
                                repository = StoreRepository(context),
                                currentUserId = user.uid,
                                currentUserEmail = user.email,
                                currentUserName = user.displayName
                                    ?: user.email?.substringBefore("@")
                                    ?: "عميل ايرون بايك",
                                initialEmailVerified = user.isEmailVerified,
                                isGuest = false
                            )
                        }
                    }
                )
                VoltBikeApp(
                    viewModel = storeViewModel,
                    themeMode = themeMode,
                    onThemeModeChanged = { mode ->
                        coroutineScope.launch {
                            ThemePreferences.setThemeMode(context, mode)
                        }
                    },
                    onSignInWithGoogle = {
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {},
                            onAuthError = { msg ->
                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                            },
                            scope = coroutineScope
                        )
                    },
                    onSignOut = {
                        isGuestMode = false
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = coroutineScope
                        )
                    }
                )
            }
        }
        isGuestMode -> {
            key("guest") {
                val guestViewModel: StoreViewModel = viewModel(
                    key = "guest",
                    factory = viewModelFactory {
                        initializer {
                            StoreViewModel(
                                appContext = context.applicationContext,
                                repository = StoreRepository(context),
                                currentUserId = "guest",
                                currentUserEmail = null,
                                currentUserName = "ضيف",
                                initialEmailVerified = false,
                                isGuest = true
                            )
                        }
                    }
                )
                VoltBikeApp(
                    viewModel = guestViewModel,
                    themeMode = themeMode,
                    onThemeModeChanged = { mode ->
                        coroutineScope.launch {
                            ThemePreferences.setThemeMode(context, mode)
                        }
                    },
                    onSignInWithGoogle = {
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = { isGuestMode = false },
                            onAuthError = { msg ->
                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                            },
                            scope = coroutineScope
                        )
                    },
                    onSignOut = {
                        isGuestMode = false
                    }
                )
            }
        }
        else -> {
            AuthScreen(
                onAuthSuccess = {
                    isGuestMode = false
                },
                onContinueAsGuest = {
                    isGuestMode = true
                }
            )
        }
    }
}

@Composable
fun VoltBikeApp(
    viewModel: StoreViewModel,
    themeMode: AppThemeMode,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val chatState by viewModel.chatState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val storeSettingsState by viewModel.storeSettingsState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()

    val lastNotifiedId by remember(context) {
        ThemePreferences.observeLastNotifiedAnnouncementId(context)
    }.collectAsStateWithLifecycle(initialValue = "")

    val lastViewedId by remember(context) {
        ThemePreferences.observeLastViewedAnnouncementId(context)
    }.collectAsStateWithLifecycle(initialValue = "")

    val unreadNotificationsCount = remember(announcementsState.items, lastViewedId, viewModel.isGuest) {
        if (viewModel.isGuest || announcementsState.items.isEmpty()) {
            0
        } else if (lastViewedId.isBlank()) {
            announcementsState.items.size
        } else {
            val idx = announcementsState.items.indexOfFirst { it.id == lastViewedId }
            if (idx == -1) announcementsState.items.size else idx
        }
    }

    var hasOsNotificationPermission by remember {
        mutableStateOf(StoreNotificationHelper.hasNotificationPermission(context))
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasOsNotificationPermission = granted || StoreNotificationHelper.hasNotificationPermission(context)
    }

    fun requestOsNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasOsNotificationPermission = StoreNotificationHelper.hasNotificationPermission(context)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiMessages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    LaunchedEffect(announcementsState.items, lastNotifiedId, viewModel.isGuest) {
        if (!viewModel.isGuest && announcementsState.items.isNotEmpty()) {
            val latest = announcementsState.items.first()
            if (latest.id.isNotBlank() && latest.id != lastNotifiedId) {
                ThemePreferences.setLastNotifiedAnnouncementId(context, latest.id)
                StoreNotificationHelper.showStoreNotification(
                    context = context,
                    announcementId = latest.id,
                    title = latest.title,
                    body = latest.body
                )
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val topLevelTabs = remember {
        listOf(
            BottomNavTab(
                route = StoreRoutes.HOME,
                labelRes = R.string.nav_home,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_tab_home"
            ),
            BottomNavTab(
                route = StoreRoutes.CATALOG,
                labelRes = R.string.nav_catalog,
                selectedIcon = Icons.Filled.Category,
                unselectedIcon = Icons.Outlined.Category,
                testTag = "nav_tab_catalog"
            ),
            BottomNavTab(
                route = StoreRoutes.CART,
                labelRes = R.string.nav_cart,
                selectedIcon = Icons.Filled.ShoppingCart,
                unselectedIcon = Icons.Outlined.ShoppingCart,
                testTag = "nav_tab_cart"
            ),
            BottomNavTab(
                route = StoreRoutes.CHAT,
                labelRes = R.string.nav_chat,
                selectedIcon = Icons.AutoMirrored.Filled.Chat,
                unselectedIcon = Icons.AutoMirrored.Outlined.Chat,
                testTag = "nav_tab_chat"
            ),
            BottomNavTab(
                route = StoreRoutes.ACCOUNT,
                labelRes = R.string.nav_account,
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_tab_account"
            )
        )
    }

    val showTopLevelChrome = currentRoute in setOf(
        StoreRoutes.HOME,
        StoreRoutes.CATALOG,
        StoreRoutes.CART,
        StoreRoutes.CHAT,
        StoreRoutes.ACCOUNT
    )

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun showAddedSnackbar(productName: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = "تمت إضافة ($productName) إلى السلة",
                duration = SnackbarDuration.Short
            )
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                )
            },
            bottomBar = {
                if (showTopLevelChrome && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    if (tab.route == StoreRoutes.CART && cartState.totalItemCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge {
                                                    Text("${cartState.totalItemCount}")
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    if (tab.route == StoreRoutes.CART && cartState.totalItemCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text("${cartState.totalItemCount}") }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = StoreRoutes.HOME
                    ) {
                        composable(StoreRoutes.HOME) {
                            HomeScreen(
                                catalogState = catalogState,
                                unreadNotificationsCount = unreadNotificationsCount,
                                appLogoUrl = storeSettingsState.appLogoUrl,
                                heroBannerUrl = storeSettingsState.heroBannerUrl,
                                isAdmin = isAdmin,
                                isGuest = viewModel.isGuest,
                                userName = viewModel.currentUserName,
                                onCategoryClick = { categoryId ->
                                    viewModel.selectCategoryById(categoryId)
                                    navigateToTab(StoreRoutes.CATALOG)
                                },
                                onSearchBarClick = {
                                    navigateToTab(StoreRoutes.CATALOG)
                                },
                                onProductClick = { product ->
                                    navController.navigate(StoreRoutes.productDetail(product.id))
                                },
                                onAddToCart = { product ->
                                    viewModel.addToCart(product.id)
                                    showAddedSnackbar(product.nameAr)
                                },
                                onToggleFavorite = { product ->
                                    viewModel.toggleFavorite(product.id)
                                },
                                onOpenFavorites = {
                                    navController.navigate(StoreRoutes.FAVORITES)
                                },
                                onOpenNotifications = {
                                    navController.navigate(StoreRoutes.NOTIFICATIONS)
                                },
                                onOpenChat = {
                                    navigateToTab(StoreRoutes.CHAT)
                                },
                                onOpenOrders = {
                                    navController.navigate(StoreRoutes.ORDERS)
                                },
                                onOpenAdmin = {
                                    navController.navigate(StoreRoutes.ADMIN_PRODUCTS)
                                },
                                onSignInWithGoogle = onSignInWithGoogle,
                                onSignOut = onSignOut,
                                modifier = Modifier.statusBarsPadding()
                            )
                        }

                        composable(StoreRoutes.CATALOG) {
                            CatalogScreen(
                                catalogState = catalogState,
                                onCategorySelected = viewModel::selectCategoryById,
                                onVoltageSelected = viewModel::selectVoltage,
                                onSearchQueryChanged = viewModel::updateSearchQuery,
                                onProductClick = { product ->
                                    navController.navigate(StoreRoutes.productDetail(product.id))
                                },
                                onAddToCart = { product ->
                                    viewModel.addToCart(product.id)
                                    showAddedSnackbar(product.nameAr)
                                },
                                onToggleFavorite = { product ->
                                    viewModel.toggleFavorite(product.id)
                                },
                                modifier = Modifier.statusBarsPadding()
                            )
                        }

                        composable(StoreRoutes.CART) {
                            CartScreen(
                                cartState = cartState,
                                storeSettings = storeSettingsState,
                                isGuest = viewModel.isGuest,
                                onSignInWithGoogle = onSignInWithGoogle,
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onRemoveItem = viewModel::removeFromCart,
                                onProductClick = { product ->
                                    navController.navigate(StoreRoutes.productDetail(product.id))
                                },
                                onPromoInputChanged = viewModel::updatePromoInput,
                                onApplyPromo = viewModel::applyPromoCode,
                                onClearPromo = viewModel::clearPromoCode,
                                onPlaceOrder = viewModel::placeOrder,
                                onDismissOrderDialog = viewModel::dismissOrderConfirmation,
                                onBrowseStore = { navigateToTab(StoreRoutes.CATALOG) },
                                onOpenOrders = { navController.navigate(StoreRoutes.ORDERS) },
                                modifier = Modifier.statusBarsPadding()
                            )
                        }

                        composable(StoreRoutes.CHAT) {
                            ChatScreen(
                                chatState = chatState,
                                allProducts = catalogState.allProducts,
                                isAdmin = isAdmin,
                                isGuest = viewModel.isGuest,
                                onSignInWithGoogle = onSignInWithGoogle,
                                onSelectThread = viewModel::selectChatThread,
                                onSendMessage = viewModel::sendChatMessage,
                                onClearPendingProduct = viewModel::clearPendingProductAttachment,
                                onProductClick = { product ->
                                    navController.navigate(StoreRoutes.productDetail(product.id))
                                },
                                modifier = Modifier.statusBarsPadding()
                            )
                        }

                        composable(StoreRoutes.ACCOUNT) {
                            AccountScreen(
                                userName = viewModel.currentUserName,
                                userEmail = viewModel.currentUserEmail,
                                isAdmin = isAdmin,
                                isGuest = viewModel.isGuest,
                                themeMode = themeMode,
                                storeSettings = storeSettingsState,
                                favoriteCount = catalogState.favoriteIds.size,
                                unreadNotificationsCount = unreadNotificationsCount,
                                onThemeModeChanged = onThemeModeChanged,
                                onOpenFavorites = { navController.navigate(StoreRoutes.FAVORITES) },
                                onOpenNotifications = { navController.navigate(StoreRoutes.NOTIFICATIONS) },
                                onOpenOrders = { navController.navigate(StoreRoutes.ORDERS) },
                                onOpenAdminProducts = { navController.navigate(StoreRoutes.ADMIN_PRODUCTS) },
                                onSaveStoreLinks = viewModel::saveStoreSettings,
                                onSaveStoreBioAndLocation = viewModel::saveStoreBioAndLocation,
                                onSaveOwnerPayoutCard = viewModel::saveOwnerPayoutCard,
                                onSaveBrandingImages = viewModel::saveStoreBrandingImages,
                                onAddDirectLink = viewModel::addDirectLink,
                                onRemoveDirectLink = viewModel::removeDirectLink,
                                onSignOut = onSignOut,
                                modifier = Modifier.statusBarsPadding()
                            )
                        }

                        composable(StoreRoutes.FAVORITES) {
                            FavoritesScreen(
                                catalogState = catalogState,
                                onBack = { navController.popBackStack() },
                                onBrowseStore = {
                                    navController.popBackStack()
                                    navigateToTab(StoreRoutes.CATALOG)
                                },
                                onProductClick = { product ->
                                    navController.navigate(StoreRoutes.productDetail(product.id))
                                },
                                onAddToCart = { product ->
                                    viewModel.addToCart(product.id)
                                    showAddedSnackbar(product.nameAr)
                                },
                                onToggleFavorite = { product ->
                                    viewModel.toggleFavorite(product.id)
                                },
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                            )
                        }

                        composable(StoreRoutes.NOTIFICATIONS) {
                            LaunchedEffect(announcementsState.items) {
                                val latest = announcementsState.items.firstOrNull()
                                if (latest != null && latest.id.isNotBlank()) {
                                    ThemePreferences.setLastViewedAnnouncementId(context, latest.id)
                                }
                            }
                            NotificationsScreen(
                                announcementsState = announcementsState,
                                isAdmin = isAdmin,
                                isGuest = viewModel.isGuest,
                                hasOsNotificationPermission = hasOsNotificationPermission,
                                onRequestNotificationPermission = { requestOsNotificationPermission() },
                                onSignInWithGoogle = onSignInWithGoogle,
                                onSendNotification = viewModel::sendOwnerNotification,
                                onDeleteNotification = viewModel::deleteOwnerNotification,
                                onBack = { navController.popBackStack() },
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                            )
                        }

                        composable(StoreRoutes.ORDERS) {
                            OrdersScreen(
                                ordersState = ordersState,
                                isAdmin = isAdmin,
                                isGuest = viewModel.isGuest,
                                onSignInWithGoogle = onSignInWithGoogle,
                                onUpdateStatus = viewModel::updateOrderStatus,
                                onBack = { navController.popBackStack() },
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                            )
                        }

                        composable(StoreRoutes.ADMIN_PRODUCTS) {
                            if (isAdmin) {
                                AdminProductsScreen(
                                    products = catalogState.allProducts,
                                    categories = catalogState.categories,
                                    onBack = { navController.popBackStack() },
                                    onAddCategory = viewModel::addOwnerCategory,
                                    onDeleteCategory = viewModel::deleteOwnerCategory,
                                    onRestoreDefaultCategories = viewModel::restoreDefaultCategories,
                                    onSaveProduct = { existingId, name, subtitle, catId, price, oldPrice, voltage, highlight, compat, warranty, stock, desc, imageUrl, featured ->
                                        viewModel.saveOwnerProduct(
                                            existingId = existingId,
                                            nameAr = name,
                                            subtitleAr = subtitle,
                                            categoryId = catId,
                                            priceUsd = price,
                                            oldPriceUsd = oldPrice,
                                            voltageTag = voltage,
                                            specHighlight = highlight,
                                            compatibility = compat,
                                            warrantyMonths = warranty,
                                            stockCount = stock,
                                            descriptionAr = desc,
                                            imageUrl = imageUrl,
                                            isFeatured = featured
                                        )
                                    },
                                    onDeleteProduct = viewModel::deleteOwnerProduct,
                                    modifier = Modifier
                                        .statusBarsPadding()
                                        .navigationBarsPadding()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .statusBarsPadding()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "هذه الصفحة مخصصة لصاحب المتجر فقط.",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }

                        composable(
                            route = StoreRoutes.PRODUCT_DETAIL,
                            arguments = listOf(navArgument("productId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val productId = backStackEntry.arguments?.getString("productId") ?: ""
                            val product = viewModel.getProduct(productId)
                            if (product != null) {
                                ProductDetailScreen(
                                    product = product,
                                    isFavorite = catalogState.favoriteIds.contains(product.id),
                                    onBack = { navController.popBackStack() },
                                    onAddToCart = { qty ->
                                        viewModel.addToCart(product.id, qty)
                                        showAddedSnackbar(product.nameAr)
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                                    onAskInChat = {
                                        viewModel.attachProductToChat(product)
                                        navigateToTab(StoreRoutes.CHAT)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
