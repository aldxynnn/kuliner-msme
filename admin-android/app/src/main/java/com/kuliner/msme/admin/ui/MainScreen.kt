package com.kuliner.msme.admin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kuliner.msme.admin.notification.NotificationCenter
import com.kuliner.msme.admin.notification.OrderAlerts
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.screens.*
import com.kuliner.msme.admin.ui.theme.*
import com.kuliner.msme.admin.ui.util.friendlyUserName
import com.kuliner.msme.admin.ui.viewmodel.PosViewModelFactory
import com.kuliner.msme.admin.ui.viewmodel.SessionViewModel
import kotlinx.coroutines.delay

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Dashboard : Screen("dashboard", "Operasi", Icons.Outlined.Home)
    object Orders : Screen("orders", "Dapur", Icons.AutoMirrored.Filled.ReceiptLong)
    object CashierOrder : Screen("cashier_order", "Kasir", Icons.Default.PointOfSale)
    object Payments : Screen("payments", "Bayar", Icons.Outlined.Payments)
    object Manage : Screen("manage", "Kelola", Icons.Outlined.GridView)
    object Notifications : Screen("notifications", "Notifikasi", Icons.Outlined.Notifications)
    object Profile : Screen("profile", "Profil & Shift", Icons.Outlined.Person)
}

@Composable
fun MainScreen(
    onLogout: () -> Unit,
    openOrdersSignal: Int = 0
) {
    var currentRoute by remember { mutableStateOf<String>(Screen.Dashboard.route) }
    var ordersStatusFilter by remember { mutableStateOf<String?>(null) }
    var manageInitialTab by remember { mutableStateOf(ManageTab.MENU) }

    LaunchedEffect(openOrdersSignal) {
        if (openOrdersSignal > 0) {
            ordersStatusFilter = null
            currentRoute = Screen.Orders.route
        }
    }
    val context = LocalContext.current
    val sessionViewModel: SessionViewModel = viewModel(
        factory = remember(context) { PosViewModelFactory(context) }
    )
    val sessionState by sessionViewModel.uiState.collectAsState()
    val currentUser = sessionState.currentUser

    val notifications by NotificationCenter.notifications.collectAsState()
    val unreadNotifications = notifications.count { !it.isRead }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            sessionViewModel.loadCurrentUser()
        }
    }

    LaunchedEffect(Unit) {
        NotificationCenter.init(context)
        while (true) {
            NotificationCenter.refresh(context)
            delay(15_000)
        }
    }

    LaunchedEffect(Unit) {
        OrderAlerts.newOrders.collect {
            NotificationCenter.refresh(context)
        }
    }

    LaunchedEffect(currentRoute) {
        NotificationCenter.refresh(context)
    }

    val mainNavItems = listOf(
        Screen.Dashboard,
        Screen.Orders,
        Screen.CashierOrder,
        Screen.Payments,
        Screen.Manage
    )

    val topLevelTabRoutes = setOf(
        Screen.Dashboard.route,
        Screen.Orders.route,
        Screen.CashierOrder.route,
        Screen.Payments.route,
        Screen.Manage.route
    )

    val isTopLevelTab = currentRoute in topLevelTabRoutes
    val displayName = friendlyUserName(currentUser?.name)
    val initial = displayName.trim().firstOrNull()?.uppercase() ?: "A"

    val navigateTo: (String) -> Unit = { route ->
        when {
            route.startsWith("orders:") -> {
                ordersStatusFilter = route.removePrefix("orders:")
                currentRoute = Screen.Orders.route
            }
            route == Screen.Orders.route -> {
                ordersStatusFilter = null
                currentRoute = Screen.Orders.route
            }
            route == "products" -> {
                manageInitialTab = ManageTab.MENU
                currentRoute = Screen.Manage.route
            }
            route == "categories" -> {
                manageInitialTab = ManageTab.CATEGORIES
                currentRoute = Screen.Manage.route
            }
            route == "tables" -> {
                manageInitialTab = ManageTab.TABLES
                currentRoute = Screen.Manage.route
            }
            route == "expenses" -> {
                manageInitialTab = ManageTab.EXPENSES
                currentRoute = Screen.Manage.route
            }
            route == "reports" -> {
                manageInitialTab = ManageTab.REPORTS
                currentRoute = Screen.Manage.route
            }
            else -> currentRoute = route
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth >= AromaDimens.TabletBreakpoint

        Row(modifier = Modifier.fillMaxSize()) {
            // Tablet Bright Airy NavigationRail (zero dark sidebar!)
            if (isTablet) {
                Surface(
                    color = PlateWhite,
                    modifier = Modifier
                        .width(88.dp)
                        .fillMaxHeight()
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .padding(vertical = 16.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AromaBrandMark(variant = BrandVariant.LIGHT, size = 40.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = Nasi200, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(4.dp))

                            mainNavItems.forEach { screen ->
                                val isSelected = currentRoute == screen.route
                                val isPos = screen == Screen.CashierOrder
                                val badgeCount = when (screen.route) {
                                    Screen.Orders.route -> NotificationCenter.unreadForRoute(
                                        notifications,
                                        Screen.Orders.route
                                    )
                                    Screen.Payments.route -> NotificationCenter.unreadForRoute(
                                        notifications,
                                        Screen.Payments.route
                                    )
                                    else -> 0
                                }

                                if (isPos) {
                                    Surface(
                                        onClick = { navigateTo(screen.route) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(58.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        color = Sambal600
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = screen.icon,
                                                contentDescription = screen.title,
                                                tint = PlateWhite,
                                                modifier = Modifier.size(21.dp)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "KASIR",
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PlateWhite,
                                                letterSpacing = 0.6.sp
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        onClick = { navigateTo(screen.route) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(56.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) Sambal50 else Color.Transparent,
                                        border = if (isSelected) BorderStroke(1.dp, Sambal200) else null
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            NavIconWithBadge(
                                                icon = screen.icon,
                                                label = screen.title,
                                                tint = if (isSelected) Sambal600 else Arang500,
                                                count = badgeCount,
                                                badgeBorderColor = PlateWhite
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = screen.title,
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Sambal600 else Arang500,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))
                        }
                        VerticalDivider(color = Nasi200, thickness = 1.dp)
                    }
                }
            }

            // Main Workspace Scaffold — Bright & Color-Disciplined
            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = Nasi100,
                topBar = {
                    Surface(
                        color = PlateWhite,
                        shadowElevation = 0.dp
                    ) {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            if (isTopLevelTab) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(62.dp)
                                        .padding(horizontal = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (currentRoute == Screen.Dashboard.route) {
                                        AromaBrandLockup(
                                            variant = BrandVariant.LIGHT,
                                            markSize = 32.dp,
                                            subtitle = "POS · $displayName",
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = when (currentRoute) {
                                                    Screen.Orders.route -> "Papan Dapur"
                                                    Screen.CashierOrder.route -> "Kasir POS"
                                                    Screen.Payments.route -> "Pembayaran"
                                                    Screen.Manage.route -> "Kelola Warung"
                                                    else -> "Aroma POS"
                                                },
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = Arang900,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = when (currentRoute) {
                                                    Screen.Orders.route -> "Antrean wajan & status saji"
                                                    Screen.CashierOrder.route -> "Transaksi cepat di meja"
                                                    Screen.Payments.route -> "Verifikasi QRIS & tunai"
                                                    Screen.Manage.route -> "Menu, meja QR & laporan kas"
                                                    else -> "Aroma POS"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Arang500,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        NotificationBellButton(
                                            unreadCount = unreadNotifications,
                                            onClick = { navigateTo(Screen.Notifications.route) }
                                        )

                                        Surface(
                                            onClick = { navigateTo(Screen.Profile.route) },
                                            modifier = Modifier.size(40.dp),
                                            shape = CircleShape,
                                            color = Sambal50,
                                            border = BorderStroke(1.dp, Sambal200)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = initial,
                                                    fontFamily = PlusJakartaFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = Sambal600
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(58.dp)
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { navigateTo(Screen.Dashboard.route) },
                                        modifier = Modifier.size(46.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Kembali",
                                            tint = Arang900,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = when (currentRoute) {
                                            Screen.Notifications.route -> "Notifikasi"
                                            Screen.Profile.route -> "Profil & Shift"
                                            else -> "Aroma POS"
                                        },
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Arang900,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            HorizontalDivider(color = Nasi200, thickness = 1.dp)
                        }
                    }
                },
                bottomBar = {
                    if (!isTablet) {
                        Surface(
                            color = PlateWhite,
                            shadowElevation = 0.dp
                        ) {
                            Column(modifier = Modifier.navigationBarsPadding()) {
                                HorizontalDivider(color = Nasi200, thickness = 1.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(68.dp)
                                        .padding(horizontal = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    mainNavItems.forEach { screen ->
                                        val isSelected = currentRoute == screen.route
                                        val isCenterPos = screen == Screen.CashierOrder
                                        val badgeCount = when (screen.route) {
                                            Screen.Orders.route -> NotificationCenter.unreadForRoute(
                                                notifications,
                                                Screen.Orders.route
                                            )
                                            Screen.Payments.route -> NotificationCenter.unreadForRoute(
                                                notifications,
                                                Screen.Payments.route
                                            )
                                            else -> 0
                                        }

                                        if (isCenterPos) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Surface(
                                                    onClick = { navigateTo(screen.route) },
                                                    modifier = Modifier
                                                        .fillMaxWidth(0.92f)
                                                        .height(48.dp),
                                                    shape = AromaShapes.Pill,
                                                    color = if (isSelected) Sambal700 else Sambal600,
                                                    shadowElevation = 0.dp
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxSize(),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = screen.icon,
                                                            contentDescription = screen.title,
                                                            tint = PlateWhite,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = "Kasir",
                                                            fontFamily = PlusJakartaFontFamily,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = PlateWhite
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clickable { navigateTo(screen.route) },
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(AromaShapes.Pill)
                                                        .background(
                                                            if (isSelected) Sambal50 else Color.Transparent
                                                        )
                                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    NavIconWithBadge(
                                                        icon = screen.icon,
                                                        label = screen.title,
                                                        tint = if (isSelected) Sambal600 else Arang500,
                                                        count = badgeCount,
                                                        badgeBorderColor = PlateWhite
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = screen.title,
                                                    fontFamily = PlusJakartaFontFamily,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) Sambal600 else Arang500,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    color = Nasi100
                ) {
                    when (currentRoute) {
                        Screen.Dashboard.route -> DashboardScreen(
                            onNavigateTo = navigateTo,
                            user = currentUser
                        )
                        Screen.Orders.route -> OrdersScreen(
                            initialStatusFilter = ordersStatusFilter
                        )
                        Screen.CashierOrder.route -> CashierOrderScreen(
                            onOrderCreated = { navigateTo(Screen.Orders.route) }
                        )
                        Screen.Payments.route -> PaymentsScreen()
                        Screen.Manage.route -> ManageHubScreen(
                            initialTab = manageInitialTab
                        )
                        Screen.Notifications.route -> NotificationsScreen(
                            onNavigateTo = navigateTo
                        )
                        Screen.Profile.route -> ProfileScreen(
                            user = currentUser,
                            onLogout = onLogout
                        )
                        else -> DashboardScreen(
                            onNavigateTo = navigateTo,
                            user = currentUser
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    label: String,
    tint: Color,
    count: Int,
    badgeBorderColor: Color = PlateWhite
) {
    Box(
        modifier = Modifier.size(26.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        CountBadge(
            count = count,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 6.dp, y = (-3).dp),
            backgroundColor = Sambal600,
            textColor = PlateWhite,
            borderColor = badgeBorderColor
        )
    }
}
