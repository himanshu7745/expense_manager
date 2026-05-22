package com.expenssmanager.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.expenssmanager.data.Categories
import com.expenssmanager.data.Expense
import com.expenssmanager.ui.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

private data class CategorySummary(
    val category: String,
    val monthAmount: Double,
    val allTimeAmount: Double,
    val transactionCount: Int,
    val budget: Double,
    val color: Color,
    val icon: ImageVector
)

private val CategoryColors = listOf(
    Color(0xFF0F8B8D),
    Color(0xFFF25F5C),
    Color(0xFFF6AE2D),
    Color(0xFF33658A),
    Color(0xFF6A994E)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ExpenseViewModel,
    onAddExpenseClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onEditExpense: (Long) -> Unit
) {
    val allExpenses by viewModel.allExpenses.collectAsState(initial = emptyList())
    val monthRange = remember { currentMonthRange() }
    val monthExpenses = remember(allExpenses, monthRange) {
        allExpenses.filter { it.timestamp in monthRange.first..monthRange.second }
    }
    val monthlyTotal = monthExpenses.sumOf { it.amount }
    val monthlyBudget = Categories.ALL.sumOf { Categories.monthlyBudgetFor(it) }
    val transactionCount = monthExpenses.size
    val categorySummaries = remember(allExpenses, monthExpenses) {
        Categories.ALL.mapIndexed { index, category ->
            CategorySummary(
                category = category,
                monthAmount = monthExpenses.filter { it.category == category }.sumOf { it.amount },
                allTimeAmount = allExpenses.filter { it.category == category }.sumOf { it.amount },
                transactionCount = monthExpenses.count { it.category == category },
                budget = Categories.monthlyBudgetFor(category),
                color = CategoryColors[index % CategoryColors.size],
                icon = iconForCategory(category)
            )
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Expense Manager", fontWeight = FontWeight.Bold)
                        Text(
                            text = monthLabel(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddExpenseClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Expense") }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                MonthlyHeroCard(
                    total = monthlyTotal,
                    budget = monthlyBudget,
                    transactions = transactionCount
                )
            }

            item {
                SnapshotRow(
                    monthlyTotal = monthlyTotal,
                    transactions = transactionCount,
                    expenses = monthExpenses
                )
            }

            item {
                SectionHeader(
                    title = "Spending Insights",
                    subtitle = "Category share and where this month is leaning."
                )
            }

            item {
                SpendingInsightCard(
                    summaries = categorySummaries,
                    total = monthlyTotal
                )
            }

            item {
                SectionHeader(
                    title = "Daily Modules",
                    subtitle = "Open a category to inspect subcategories, notes, and history."
                )
            }

            item {
                ModuleShortcutRow(
                    summaries = categorySummaries,
                    onCategoryClick = onCategoryClick
                )
            }

            item {
                SectionHeader(
                    title = "Category Breakdown",
                    subtitle = "Monthly budget progress by lifestyle bucket."
                )
            }

            items(categorySummaries) { summary ->
                CategoryBreakdownCard(
                    summary = summary,
                    onClick = { onCategoryClick(summary.category) }
                )
            }

            item {
                SectionHeader(
                    title = "Recent Transactions",
                    subtitle = "Fast edit or delete when a number needs fixing."
                )
            }

            if (allExpenses.isEmpty()) {
                item { EmptyStateCard(onAddExpenseClick = onAddExpenseClick) }
            } else {
                items(allExpenses.take(8), key = { it.id }) { expense ->
                    RecentExpenseCard(
                        expense = expense,
                        onEdit = { onEditExpense(expense.id) },
                        onDelete = { viewModel.delete(expense) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyHeroCard(
    total: Double,
    budget: Double,
    transactions: Int
) {
    val progress = if (budget == 0.0) 0f else (total / budget).toFloat().coerceIn(0f, 1f)
    val remaining = budget - total

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF073B3A), Color(0xFF0F8B8D), Color(0xFFF6AE2D))
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "This month",
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = money(total),
                            color = Color.White,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.18f),
                        contentColor = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("$transactions entries", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.22f)
                    )
                    Text(
                        text = if (remaining >= 0) "${money(remaining)} left from student budget" else "${money(-remaining)} over planned budget",
                        color = Color.White.copy(alpha = 0.86f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun SnapshotRow(
    monthlyTotal: Double,
    transactions: Int,
    expenses: List<Expense>
) {
    val dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
    val average = monthlyTotal / dayOfMonth
    val biggest = expenses.maxByOrNull { it.amount }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SnapshotCard(
            modifier = Modifier.weight(1f),
            label = "Daily Avg",
            value = money(average),
            helper = "Based on today"
        )
        SnapshotCard(
            modifier = Modifier.weight(1f),
            label = "Biggest",
            value = biggest?.let { money(it.amount) } ?: money(0.0),
            helper = biggest?.subCategory ?: "$transactions entries"
        )
    }
}

@Composable
private fun SnapshotCard(
    modifier: Modifier,
    label: String,
    value: String,
    helper: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(
                helper,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SpendingInsightCard(
    summaries: List<CategorySummary>,
    total: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                DonutChart(
                    summaries = summaries,
                    total = total,
                    modifier = Modifier.size(142.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    summaries.filter { it.monthAmount > 0.0 }.take(5).forEach { summary ->
                        LegendRow(summary = summary, total = total)
                    }
                    if (total == 0.0) {
                        Text(
                            text = "Add your first expense to light up the chart.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                summaries.forEach { summary ->
                    BarInsightRow(summary = summary, total = total)
                }
            }
        }
    }
}

@Composable
private fun DonutChart(
    summaries: List<CategorySummary>,
    total: Double,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 26.dp.toPx()
            drawArc(
                color = Color(0xFFE3E7DF),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (total > 0.0) {
                var startAngle = -90f
                summaries.forEach { summary ->
                    val sweep = (summary.monthAmount / total * 360f).toFloat()
                    if (sweep > 0f) {
                        drawArc(
                            color = summary.color,
                            startAngle = startAngle,
                            sweepAngle = max(2f, sweep),
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            size = Size(size.width, size.height)
                        )
                    }
                    startAngle += sweep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(money(total), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun LegendRow(summary: CategorySummary, total: Double) {
    val percent = if (total == 0.0) 0 else ((summary.monthAmount / total) * 100).toInt()

    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(10.dp),
            shape = RoundedCornerShape(50),
            color = summary.color,
            content = {}
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = summary.category,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text("$percent%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun BarInsightRow(summary: CategorySummary, total: Double) {
    val progress = if (total == 0.0) 0f else (summary.monthAmount / total).toFloat().coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = summary.category,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(money(summary.monthAmount), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = summary.color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun ModuleShortcutRow(
    summaries: List<CategorySummary>,
    onCategoryClick: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(summaries) { summary ->
            ModuleShortcutCard(
                summary = summary,
                onClick = { onCategoryClick(summary.category) }
            )
        }
    }
}

@Composable
private fun ModuleShortcutCard(
    summary: CategorySummary,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = summary.color.copy(alpha = 0.13f)),
        border = BorderStroke(1.dp, summary.color.copy(alpha = 0.24f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(16.dp),
                color = summary.color,
                contentColor = Color.White
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(summary.icon, contentDescription = null)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = summary.category,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${money(summary.monthAmount)} this month",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    summary: CategorySummary,
    onClick: () -> Unit
) {
    val budgetProgress = if (summary.budget == 0.0) 0f else (summary.monthAmount / summary.budget).toFloat().coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = summary.color.copy(alpha = 0.16f),
                    contentColor = summary.color
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(summary.icon, contentDescription = null)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(summary.category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${summary.transactionCount} entries",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(money(summary.monthAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.padding(start = 8.dp).size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LinearProgressIndicator(
                progress = { budgetProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = summary.color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Text(
                text = "Budget ${money(summary.budget)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RecentExpenseCard(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(18.dp),
                color = colorForCategory(expense.category).copy(alpha = 0.16f),
                contentColor = colorForCategory(expense.category)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(iconForCategory(expense.category), contentDescription = null)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(expense.description, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(
                    listOf(expense.category, expense.subCategory).joinToString(" / "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    formatDate(expense.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(money(expense.amount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Row(modifier = Modifier.padding(start = 4.dp)) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit expense")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete expense")
                }
            }
        }
    }
}

@Composable
private fun EmptyStateCard(onAddExpenseClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.Insights, contentDescription = null, modifier = Modifier.size(42.dp))
            Text("No expenses yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(
                text = "Log your first mess meal, recharge, market visit, or snack run to start the dashboard.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ExtendedFloatingActionButton(
                onClick = onAddExpenseClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add first expense") }
            )
        }
    }
}

private fun iconForCategory(category: String): ImageVector {
    return when (category) {
        Categories.MESS -> Icons.Default.Restaurant
        Categories.RECHARGE_INVESTMENT -> Icons.Default.Savings
        Categories.MARKET_OUTING -> Icons.Default.ShoppingBag
        Categories.MISCELLANEOUS -> Icons.Default.Paid
        Categories.OUTSIDE_JUNK_FOOD -> Icons.Default.Storefront
        else -> Icons.Default.Paid
    }
}

private fun colorForCategory(category: String): Color {
    val index = Categories.ALL.indexOf(category).takeIf { it >= 0 } ?: 0
    return CategoryColors[index % CategoryColors.size]
}

private fun currentMonthRange(): Pair<Long, Long> {
    val start = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val end = (start.clone() as Calendar).apply {
        add(Calendar.MONTH, 1)
        add(Calendar.MILLISECOND, -1)
    }
    return start.timeInMillis to end.timeInMillis
}

private fun monthLabel(): String {
    return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
}

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(timestamp))
}

private fun money(amount: Double): String {
    return "₹${String.format(Locale.getDefault(), "%,.0f", amount)}"
}
