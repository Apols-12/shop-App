package com.apols.shopapp.app.presentation.home

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.InsertChartOutlined
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.apols.shopapp.R
import com.apols.shopapp.app.presentation.navigation.bottomTabs
import com.apols.shopapp.ui.theme.ShopManagerTheme
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(
    navController: NavController,
    onSellRequest: () -> Unit,
    onInventoryRequest: () -> Unit,
    onStatisticRequest: () -> Unit,
    onSupplierRequest: () -> Unit,
    onCustomerRequest: () -> Unit,
    onLowStockRequest: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    HomeScreenContent(
        navController = navController,
        uiState = uiState,
        onSellRequest = onSellRequest,
        onInventoryRequest = onInventoryRequest,
        onStatisticRequest = onStatisticRequest,
        onSupplierRequest = onSupplierRequest,
        onCustomerRequest = onCustomerRequest,
        onLowStockRequest = onLowStockRequest
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    navController: NavController? = null,
    uiState: HomeUiState = HomeUiState(),
    onSellRequest: () -> Unit = {},
    onInventoryRequest: () -> Unit = {},
    onStatisticRequest: () -> Unit = {},
    onSupplierRequest: () -> Unit = {},
    onCustomerRequest: () -> Unit = {},
    onLowStockRequest: () -> Unit = {}
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Storefront,
                                    contentDescription = stringResource(R.string.store),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.shop_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(R.string.dashboard_active),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    if (uiState.lowStockCount > 0) {
                        IconButton(onClick = onLowStockRequest) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError
                                    ) {
                                        Text("${uiState.lowStockCount}")
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.low_stock_products),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    IconButton(onClick = onStatisticRequest) {
                        Icon(
                            imageVector = Icons.Outlined.InsertChartOutlined,
                            contentDescription = stringResource(R.string.tab_statistic),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        bottomBar = {
            navController?.let { nav ->
                val backStackEntry by nav.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination
                val onTopLevel = currentDestination?.hierarchy?.any { dest ->
                    bottomTabs.any { it.route == dest.route }
                } == true

                if (onTopLevel) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    nav.navigate(tab.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Quick Sale Card
            item {
                HeroQuickSaleCard(onSellRequest = onSellRequest)
            }

            // Low Stock Alert Banner (if any)
            if (uiState.lowStockCount > 0) {
                item {
                    LowStockAlertCard(
                        lowStockCount = uiState.lowStockCount,
                        onLowStockClick = onLowStockRequest
                    )
                }
            }

            // Dashboard Metrics Summary
            item {
                DashboardMetricsSection(
                    uiState = uiState,
                    onLowStockClick = onLowStockRequest,
                    onStatisticClick = onStatisticRequest,
                    onInventoryClick = onInventoryRequest,
                    onCustomerClick = onCustomerRequest
                )
            }

            // Section Title
            item {
                Text(
                    text = stringResource(R.string.shop_management),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            // Main Management Feature Cards
            item {
                ManagementCard(
                    title = stringResource(R.string.tab_sell),
                    subtitle = stringResource(R.string.subtitle_sell),
                    icon = Icons.Outlined.PointOfSale,
                    containerColor = if (isSystemInDarkTheme()) Color(0xFF1E3A2B) else Color(0xFFE8F5E9),
                    iconTint = if (isSystemInDarkTheme()) Color(0xFF81C784) else Color(0xFF2E7D32),
                    onClick = onSellRequest
                )
            }

            item {
                ManagementCard(
                    title = stringResource(R.string.tab_inventory),
                    subtitle = stringResource(R.string.subtitle_inventory),
                    icon = Icons.Outlined.Inventory2,
                    containerColor = if (isSystemInDarkTheme()) Color(0xFF1A334E) else Color(0xFFE3F2FD),
                    iconTint = if (isSystemInDarkTheme()) Color(0xFF90CAF9) else Color(0xFF1565C0),
                    onClick = onInventoryRequest
                )
            }

            item {
                ManagementCard(
                    title = stringResource(R.string.tab_customers),
                    subtitle = stringResource(R.string.subtitle_customers),
                    icon = Icons.Outlined.People,
                    containerColor = if (isSystemInDarkTheme()) Color(0xFF381E48) else Color(0xFFF3E5F5),
                    iconTint = if (isSystemInDarkTheme()) Color(0xFFCE93D8) else Color(0xFF7B1FA2),
                    onClick = onCustomerRequest
                )
            }

            item {
                ManagementCard(
                    title = stringResource(R.string.tab_suppliers),
                    subtitle = stringResource(R.string.subtitle_suppliers),
                    icon = Icons.Outlined.LocalShipping,
                    containerColor = if (isSystemInDarkTheme()) Color(0xFF422814) else Color(0xFFFFF3E0),
                    iconTint = if (isSystemInDarkTheme()) Color(0xFFFFB74D) else Color(0xFFE65100),
                    onClick = onSupplierRequest
                )
            }

            item {
                ManagementCard(
                    title = stringResource(R.string.tab_statistic),
                    subtitle = stringResource(R.string.subtitle_statistic),
                    icon = Icons.Outlined.InsertChartOutlined,
                    containerColor = if (isSystemInDarkTheme()) Color(0xFF143B39) else Color(0xFFE0F2F1),
                    iconTint = if (isSystemInDarkTheme()) Color(0xFF80CBC4) else Color(0xFF00695C),
                    onClick = onStatisticRequest
                )
            }

            item {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun HeroQuickSaleCard(onSellRequest: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSellRequest)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.pos_terminal),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.new_sale_checkout),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.new_sale_checkout_sub),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onSellRequest,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.start_sale),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.PointOfSale,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LowStockAlertCard(
    lowStockCount: Int,
    onLowStockClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
        ),
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onLowStockClick)
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.low_stock_alert),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = stringResource(
                            if (lowStockCount == 1) R.string.low_stock_needs_restocking_single else R.string.low_stock_needs_restocking_plural,
                            lowStockCount
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
                    )
                }
            }
            Text(
                text = stringResource(R.string.view_arrow),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun DashboardMetricsSection(
    uiState: HomeUiState,
    onLowStockClick: () -> Unit,
    onStatisticClick: () -> Unit,
    onInventoryClick: () -> Unit,
    onCustomerClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.todays_overview),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                title = stringResource(R.string.todays_sales),
                value = "₹${"%.2f".format(uiState.todayRevenue)}",
                subtitle = stringResource(R.string.items_sold_format, uiState.todaySalesCount),
                icon = Icons.AutoMirrored.Outlined.TrendingUp,
                iconColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
                onClick = onStatisticClick
            )

            MetricCard(
                title = stringResource(R.string.low_stock_label),
                value = "${uiState.lowStockCount}",
                subtitle = if (uiState.lowStockCount > 0) stringResource(R.string.needs_attention) else stringResource(R.string.stock_is_healthy),
                icon = Icons.Outlined.WarningAmber,
                iconColor = if (uiState.lowStockCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
                onClick = onLowStockClick
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                title = stringResource(R.string.total_products),
                value = "${uiState.totalProductsCount}",
                subtitle = stringResource(R.string.in_inventory),
                icon = Icons.Outlined.Inventory2,
                iconColor = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f),
                onClick = onInventoryClick
            )

            MetricCard(
                title = stringResource(R.string.tab_customers),
                value = "${uiState.totalCustomersCount}",
                subtitle = stringResource(R.string.registered),
                icon = Icons.Outlined.People,
                iconColor = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
                onClick = onCustomerClick
            )
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onClick)
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = CircleShape,
                    color = iconColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ManagementCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    ShopManagerTheme {
        HomeScreenContent(
            navController = rememberNavController(),
            uiState = HomeUiState(
                totalProductsCount = 42,
                lowStockCount = 3,
                todaySalesCount = 18,
                todayRevenue = 1250.50,
                totalCustomersCount = 15,
                totalSuppliersCount = 6
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenDarkPreview() {
    ShopManagerTheme(darkTheme = true) {
        HomeScreenContent(
            navController = rememberNavController(),
            uiState = HomeUiState(
                totalProductsCount = 42,
                lowStockCount = 3,
                todaySalesCount = 18,
                todayRevenue = 1250.50,
                totalCustomersCount = 15,
                totalSuppliersCount = 6
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeTabPreview() {
    ShopManagerTheme {
        ManagementCard(
            title = "Inventory",
            subtitle = "Manage products, check stock levels & pricing",
            icon = Icons.Outlined.Inventory2,
            containerColor = Color(0xFFE3F2FD),
            iconTint = Color(0xFF1565C0),
            onClick = {}
        )
    }
}
