package com.apols.shopapp.app.presentation.statistic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.apols.shopapp.app.presentation.navigation.bottomTabs
import com.apols.shopapp.ui.theme.ShopManagerTheme
import com.developerstring.jetco.ui.charts.barchart.ColumnBarChart
import com.developerstring.jetco.ui.charts.barchart.config.BarChartDefaults
import com.developerstring.jetco.ui.charts.linegraph.LineGraph
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticScreen(
    onBack: () -> Unit,
    navController: NavController,
    viewModel: StatisticViewModel1 = koinViewModel()
) {
    val todayProfit by viewModel.todayProfit.collectAsState()
    val totalProfit by viewModel.totalProfit.collectAsState()
    val todaySellCount by viewModel.todaySellCount.collectAsState()
    val totalSellCount by viewModel.totalSellCount.collectAsState()
    val profitChart by viewModel.profitChart.collectAsState()
    val sellCountChart by viewModel.sellChart.collectAsState()
    var selected by remember { mutableStateOf("5") }
    val months = remember { listOf("2", "4", "8", "10", "12", "24", "36", "48") }

    LaunchedEffect(selected) {
        viewModel.getProfitChart(selected)
        viewModel.getSellCountChart(selected)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistic") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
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

        LazyColumn(Modifier.padding(paddingValues)) {
            item {
                Stats(
                    todayProfit = todayProfit,
                    todaySellCount = todaySellCount,
                    totalProfit = totalProfit,
                    totalSellCount = totalSellCount
                )
            }

            item {
                LazyRow(Modifier.fillMaxWidth()) {
                    months.forEach { m ->
                        item {
                            Month(month = m, selected = selected) { selected = it }
                        }
                    }
                }
                HorizontalDivider()
            }

            if (profitChart.isEmpty() or sellCountChart.isEmpty()) {
                item {
                    Box(Modifier.fillMaxSize(1f).height(200.dp), contentAlignment = Alignment.Center) {
                        Text("Not enough data")
                    }
                }
            } else {
                item {
                    Text(
                        "Profit chart($selected) : ${profitChart.values.last()}",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = Color.DarkGray
                    )
                    ProfitSection(profitChart)
                }

                item {
                    Text(
                        "Sell count chart($selected) : ${sellCountChart.values.last()}",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = Color.DarkGray
                    )
                    SellCountSection(sellCountChart)
                }
            }
        }
    }
}

@Composable
fun Month(month: String, selected: String, onClick: (String) -> Unit) {
    Box(
        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        OutlinedButton(
            onClick = { onClick(month) },
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.background(if(month == selected) Color.White else Color.White.copy(alpha = 0.2f)),
            elevation = ButtonDefaults.buttonElevation(10.dp)
        ) {
            Text(parseMonth(month))
        }
    }
}

fun parseMonth(month: String): String {
    return when {
        month.toInt() < 12 -> "$month M"
        month.toInt() == 12 -> "1 Y"
        month.toInt() == 24 -> "2 Y"
        month.toInt() == 36 -> "3 Y"
        month.toInt() == 48 -> "4 Y"
        else -> "Unknown"
    }
}

@Composable
private fun ProfitSection(data: Map<String, Float>) {
    Box(modifier = Modifier.fillMaxWidth().height(220.dp).padding(8.dp)) {
        LineGraph(
            chartData = data
        )
    }
}

@Composable
private fun SellCountSection(data: Map<String, Float>) {
    Box(modifier = Modifier.fillMaxWidth().height(220.dp).padding(8.dp)) {
        ColumnBarChart(
            chartData = data,
            barChartConfig = BarChartDefaults.columnBarChartConfig(
                color = Color(0xF734729B).copy(alpha = .4f)
            )
        )
    }
}

@Composable
private fun Stats(
    todayProfit: Double,
    totalProfit: Double,
    todaySellCount: Int,
    totalSellCount: Int
) {
    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth().padding(8.dp).height(110.dp),
        elevation = CardDefaults.elevatedCardElevation(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().background(Brush.linearGradient(colors = listOf(Color.White, Color.White.copy(.5f)))).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column {
                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                    Text("Today profit: ", color = Color.DarkGray)
                    Text("+$todayProfit", color = Color(0xFF2E7D32))
                }

                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                    Text("Today sell : ", color = Color.DarkGray)
                    Text("+$todaySellCount", color = Color(0xFF2E7D32))
                }
            }

            Column {
                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                    Text("Total profit: ", color = Color.DarkGray)
                    Text("$totalProfit", color = Color(0xFF2E7D32))
                }

                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                    Text("Total sell : ", color = Color.DarkGray)
                    Text("$totalSellCount", color = Color(0xFF2E7D32))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TestStatisticScreen() {
    val todayProfit  = 200.0
    val totalProfit  = 1000.0
    val todaySellCount  = 100
    val totalSellCount = 300
    val profitChart  = mapOf(
        "Jan" to  239f,
        "Fev" to 321f,
        "March" to 243f,
        "April" to 432f,
        "Mai" to 120f,
        "Jun" to 324f,
        "Jul" to 543f,
        "Aug" to 738f,
        "Sep" to 536f,
        "Oct" to 647f,
        "Nov" to 648f,
        "Dec" to 642f
    )
    val sellCountChart = mapOf(
        "Jan" to  239f,
        "Fev" to 321f,
        "March" to 243f,
        "April" to 432f,
        "Mai" to 120f,
        "Jun" to 324f,
        "Jul" to 543f,
        "Aug" to 738f,
        "Sep" to 536f,
        "Oct" to 647f,
        "Nov" to 648f,
        "Dec" to 642f
    )
    var month by remember { mutableStateOf("2") }
    val months = remember { listOf("2", "4", "8", "10", "12", "24", "36", "48") }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistic") },
                navigationIcon = {
                    IconButton(onClick = {}) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { paddingValues ->

        LazyColumn(Modifier.padding(paddingValues)) {
            item {
                Stats(
                    todayProfit = todayProfit,
                    todaySellCount = todaySellCount,
                    totalProfit = totalProfit,
                    totalSellCount = totalSellCount
                )
            }

            item {
                LazyRow(Modifier.fillMaxWidth()) {
                    months.forEach { m ->
                        item {
                            Month(m, selected = month) { month = it }
                        }
                    }
                }
                HorizontalDivider()
            }

            item {
                Text(
                    "Profit chart($month) : ${profitChart.values.last()}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = Color.DarkGray
                )
                ProfitSection(profitChart)
            }

            item {
                Text(
                    "Sell count chart($month) : ${sellCountChart.values.last()}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = Color.DarkGray
                )
                SellCountSection(sellCountChart)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MontPreview() {
    ShopManagerTheme {
//        Month("5", "5") { }
        TestStatisticScreen()
    }
}

