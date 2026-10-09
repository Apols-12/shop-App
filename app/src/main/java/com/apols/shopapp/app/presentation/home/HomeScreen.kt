package com.apols.shopapp.app.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.InsertChartOutlined
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.apols.shopapp.app.presentation.navigation.bottomTabs
import com.apols.shopapp.ui.theme.BackGround_Dark
import com.apols.shopapp.ui.theme.BackGround_Light
import com.apols.shopapp.ui.theme.ShopManagerTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(
    navController: NavController,
    onSellRequest: () -> Unit,
    onInventoryRequest: () -> Unit,
    onStatisticRequest: () -> Unit,
    onSupplierRequest: () -> Unit,
    onCustomerRequest: () -> Unit
) {
    val isDarkMode = isSystemInDarkTheme()
    var isDarkScheme =  remember { false }
    LaunchedEffect(isDarkMode) {
        isDarkScheme = isDarkMode
    }
    Scaffold(
        containerColor = if (isDarkScheme) BackGround_Dark else BackGround_Light,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row {
                        Icon(Icons.Outlined.Storefront, contentDescription = "Store")
                        Spacer(Modifier.width(4.dp))
                        Text("Shop< $ >", style = MaterialTheme.typography.titleLarge)
                    }
                }
            )
        },
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = backStackEntry?.destination
            val onTopLevel = currentDestination?.hierarchy?.any { dest ->
                bottomTabs.any { it.route == dest.route }
            } == true

            if (onTopLevel) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentDestination.hierarchy.any { it.route == tab.route }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        HorizontalDivider(modifier = Modifier.padding(paddingValues))
        LazyColumn(modifier = Modifier.padding(paddingValues)) {
            item {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    HomeTab(tab = "Sell", icon = Icons.Outlined.PointOfSale) { onSellRequest() }
                    HomeTab(tab = "Inventory", icon = Icons.Outlined.Inventory2) { onInventoryRequest() }

                    HomeTab("Customer", icon = Icons.Outlined.People) { onCustomerRequest() }
                    HomeTab("Supplier", icon = Icons.Outlined.LocalShipping) { onSupplierRequest() }

                    HomeTab("Statistic", icon = Icons.Outlined.InsertChartOutlined) { onStatisticRequest() }
                }
            }
        }
    }
}

@Composable
fun HomeTab(tab: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        elevation = CardDefaults.elevatedCardElevation(10.dp),
        modifier = Modifier.padding(14.dp).fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(4.dp, Color(0xD0D5D3D2))
    ) {
        Row(
            horizontalArrangement = Arrangement.Absolute.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(5.dp).fillMaxWidth().height(80.dp)
        ) {
            Text(
                text = tab,
                style = MiuixTheme.textStyles.title1
            )
            Icon(imageVector = icon, contentDescription = tab, modifier = Modifier.size(50.dp))
        }
    }
}


@Preview(showSystemUi = true)
@Composable
fun HomeTabPreview() {
    ShopManagerTheme {
//        Home({}, {}, {}, {}) { }
        HomeTab(tab = "Inventory", icon = Icons.Outlined.Inventory2) {  }
    }
}