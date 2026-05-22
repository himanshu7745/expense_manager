package com.expenssmanager.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

private const val AllSubcategories = "All"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    viewModel: ExpenseViewModel,
    category: String,
    onNavigateBack: () -> Unit,
    onAddExpense: (String) -> Unit,
    onEditExpense: (Long) -> Unit
) {
    val allExpenses by viewModel.allExpenses.collectAsState(initial = emptyList())
    var selectedSubcategory by remember { mutableStateOf(AllSubcategories) }

    LaunchedEffect(category) {
        selectedSubcategory = AllSubcategories
    }

    val categoryExpenses = allExpenses.filter { it.category == category }
    val monthRange = remember { currentMonthRange() }
    val todayRange = remember { todayRange() }
    val monthlyExpenses = categoryExpenses.filter { it.timestamp in monthRange.first..monthRange.second }
    val visibleExpenses = categoryExpenses.filter {
        selectedSubcategory == AllSubcategories || it.subCategory == selectedSubcategory
    }
    val visibleMonthlyExpenses = monthlyExpenses.filter {
        selectedSubcategory == AllSubcategories || it.subCategory == selectedSubcategory
    }
    val subcategories = Categories.subcategoriesFor(category)
    val accent = colorForCategory(category)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = category,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAddExpense(category) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Here") }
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
                CategoryModuleHero(
                    category = category,
                    monthlyTotal = visibleMonthlyExpenses.sumOf { it.amount },
                    accent = accent
                )
            }

            item {
                SubcategoryChips(
                    options = listOf(AllSubcategories) + subcategories,
                    selected = selectedSubcategory,
                    onSelected = { selectedSubcategory = it }
                )
            }

            item {
                MetricStrip(
                    monthlyExpenses = visibleMonthlyExpenses,
                    todayTotal = visibleExpenses
                        .filter { it.timestamp in todayRange.first..todayRange.second }
                        .sumOf { it.amount },
                    accent = accent
                )
            }

            item {
                ModuleInsightPanel(
                    category = category,
                    expenses = visibleMonthlyExpenses,
                    allCategoryExpenses = categoryExpenses,
                    accent = accent
                )
            }

            item {
                SectionTitle(
                    title = "Date-wise History",
                    subtitle = if (visibleExpenses.isEmpty()) "No entries match this filter yet." else "${visibleExpenses.size} entries in this module."
                )
            }

            if (visibleExpenses.isEmpty()) {
                item {
                    EmptyModuleCard(
                        category = category,
                        onAddExpense = { onAddExpense(category) }
                    )
                }
            } else {
                val groupedExpenses = visibleExpenses.groupBy { historyDate(it.timestamp) }
                groupedExpenses.forEach { (date, expenses) ->
                    item {
                        Text(
                            text = date,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(expenses, key = { it.id }) { expense ->
                        ModuleExpenseCard(
                            expense = expense,
                            accent = accent,
                            onEdit = { onEditExpense(expense.id) },
                            onDelete = { viewModel.delete(expense) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryModuleHero(
    category: String,
    monthlyTotal: Double,
    accent: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.95f), Color(0xFF102A2A))))
                .padding(22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(58.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    contentColor = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(iconForCategory(category), contentDescription = null, modifier = Modifier.size(30.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = moduleTagline(category),
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = money(monthlyTotal),
                        color = Color.White,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Tracked for ${monthLabel()}",
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun SubcategoryChips(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelected(option) },
                label = { Text(option) }
            )
        }
    }
}

@Composable
private fun MetricStrip(
    monthlyExpenses: List<Expense>,
    todayTotal: Double,
    accent: Color
) {
    val monthlyTotal = monthlyExpenses.sumOf { it.amount }
    val biggest = monthlyExpenses.maxByOrNull { it.amount }
    val dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
    val average = monthlyTotal / dayOfMonth

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Payments,
                label = "Today",
                value = money(todayTotal),
                accent = accent
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Event,
                label = "Daily Avg",
                value = money(average),
                accent = accent
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                label = "Entries",
                value = monthlyExpenses.size.toString(),
                accent = accent
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Insights,
                label = "Biggest",
                value = biggest?.let { money(it.amount) } ?: money(0.0),
                accent = accent
            )
        }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.14f),
                contentColor = accent
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp))
                }
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ModuleInsightPanel(
    category: String,
    expenses: List<Expense>,
    allCategoryExpenses: List<Expense>,
    accent: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionTitle(
                title = insightTitle(category),
                subtitle = insightSubtitle(category)
            )
            when (category) {
                Categories.MESS -> MessInsight(expenses = expenses, accent = accent)
                Categories.RECHARGE_INVESTMENT -> RechargeInsight(expenses = expenses, accent = accent)
                Categories.MARKET_OUTING -> SubcategoryInsight(expenses = expenses, category = category, accent = accent)
                Categories.OUTSIDE_JUNK_FOOD -> JunkFoodInsight(expenses = expenses, allExpenses = allCategoryExpenses, accent = accent)
                else -> MiscInsight(expenses = expenses, accent = accent)
            }
        }
    }
}

@Composable
private fun MessInsight(expenses: List<Expense>, accent: Color) {
    val total = expenses.sumOf { it.amount }
    val diet = expenses.filter { it.subCategory == Categories.Mess.DIET }.sumOf { it.amount }
    val nonDiet = expenses.filter { it.subCategory == Categories.Mess.NON_DIET }.sumOf { it.amount }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SplitRow(label = Categories.Mess.DIET, amount = diet, total = total, accent = Color(0xFF6A994E))
        SplitRow(label = Categories.Mess.NON_DIET, amount = nonDiet, total = total, accent = accent)
        Text(
            text = if (diet >= nonDiet) "Healthy/home-style meals are leading this month." else "Outside or online meals are currently taking more of the Mess budget.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RechargeInsight(expenses: List<Expense>, accent: Color) {
    val total = expenses.sumOf { it.amount }
    val upcoming = expenses
        .filter { it.paymentDate != null }
        .sortedBy { it.paymentDate }
        .take(3)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Categories.Recharge.ALL.forEach { subcategory ->
            val amount = expenses.filter { it.subCategory == subcategory }.sumOf { it.amount }
            SplitRow(label = subcategory, amount = amount, total = total, accent = accent)
        }
        HorizontalDivider()
        if (upcoming.isEmpty()) {
            Text(
                text = "Add payment dates to make recharge, SIP, and subscription cycles easier to review.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            upcoming.forEach { expense ->
                MiniInfoRow(
                    icon = Icons.Default.Repeat,
                    title = expense.description,
                    subtitle = "${expense.frequency.ifBlank { "One-time" }} • ${expense.paymentDate?.let { compactDate(it) } ?: "No date"}",
                    amount = money(expense.amount),
                    accent = accent
                )
            }
        }
    }
}

@Composable
private fun SubcategoryInsight(
    expenses: List<Expense>,
    category: String,
    accent: Color
) {
    val total = expenses.sumOf { it.amount }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Categories.subcategoriesFor(category).forEach { subcategory ->
            val amount = expenses.filter { it.subCategory == subcategory }.sumOf { it.amount }
            SplitRow(label = subcategory, amount = amount, total = total, accent = accent)
        }
    }
}

@Composable
private fun JunkFoodInsight(
    expenses: List<Expense>,
    allExpenses: List<Expense>,
    accent: Color
) {
    val total = expenses.sumOf { it.amount }
    val topPlaces = allExpenses
        .map { it.place.ifBlank { it.description } }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(3)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Categories.JunkFood.ALL.forEach { subcategory ->
            val amount = expenses.filter { it.subCategory == subcategory }.sumOf { it.amount }
            SplitRow(label = subcategory, amount = amount, total = total, accent = accent)
        }
        HorizontalDivider()
        if (topPlaces.isNotEmpty()) {
            topPlaces.forEach { entry ->
                MiniInfoRow(
                    icon = Icons.Default.Place,
                    title = entry.key,
                    subtitle = "${entry.value} visits logged",
                    amount = "",
                    accent = accent
                )
            }
        } else {
            Text(
                text = "Use the source/place field to see your most frequent snack spots here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MiscInsight(expenses: List<Expense>, accent: Color) {
    val total = expenses.sumOf { it.amount }
    val notesCount = expenses.count { it.notes.isNotBlank() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SplitRow(label = "Quick logged", amount = total, total = max(total, 1.0), accent = accent)
        Text(
            text = "$notesCount entries include notes. Miscellaneous works best when tiny one-off spends get a quick reason.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SplitRow(
    label: String,
    amount: Double,
    total: Double,
    accent: Color
) {
    val progress = if (total == 0.0) 0f else (amount / total).toFloat().coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(money(amount), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun MiniInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    amount: String,
    accent: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(15.dp),
            color = accent.copy(alpha = 0.14f),
            contentColor = accent
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (amount.isNotBlank()) {
            Text(amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ModuleExpenseCard(
    expense: Expense,
    accent: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(17.dp),
                    color = accent.copy(alpha = 0.14f),
                    contentColor = accent
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(iconForSubcategory(expense.subCategory), contentDescription = null)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(expense.description, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        listOf(expense.subCategory, expense.place).filter { it.isNotBlank() }.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(money(expense.amount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }

            if (expense.notes.isNotBlank() || expense.frequency.isNotBlank() || expense.paymentDate != null) {
                Text(
                    text = supportingText(expense),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(compactDateTime(expense.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row {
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
}

@Composable
private fun EmptyModuleCard(
    category: String,
    onAddExpense: () -> Unit
) {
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
            Icon(iconForCategory(category), contentDescription = null, modifier = Modifier.size(42.dp))
            Text("No $category entries yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "Add one entry here and this module will start showing subcategory trends.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ExtendedFloatingActionButton(
                onClick = onAddExpense,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add entry") }
            )
        }
    }
}

private fun iconForCategory(category: String): ImageVector {
    return when (category) {
        Categories.MESS -> Icons.Default.Restaurant
        Categories.RECHARGE_INVESTMENT -> Icons.Default.Savings
        Categories.MARKET_OUTING -> Icons.Default.ShoppingBag
        Categories.MISCELLANEOUS -> Icons.AutoMirrored.Filled.ReceiptLong
        Categories.OUTSIDE_JUNK_FOOD -> Icons.Default.Storefront
        else -> Icons.AutoMirrored.Filled.ReceiptLong
    }
}

private fun iconForSubcategory(subcategory: String): ImageVector {
    return when (subcategory) {
        Categories.Mess.DIET -> Icons.Default.LocalDining
        Categories.Mess.NON_DIET -> Icons.Default.Fastfood
        Categories.Recharge.SIP_INVESTMENT -> Icons.Default.Savings
        Categories.Recharge.MOBILE_RECHARGE -> Icons.Default.Payments
        Categories.Recharge.SUBSCRIPTION -> Icons.Default.Repeat
        Categories.MarketOuting.SHOPPING -> Icons.Default.ShoppingBag
        Categories.JunkFood.BOYS_WINDOW -> Icons.Default.Storefront
        else -> Icons.AutoMirrored.Filled.ReceiptLong
    }
}

private fun colorForCategory(category: String): Color {
    return when (category) {
        Categories.MESS -> Color(0xFF0F8B8D)
        Categories.RECHARGE_INVESTMENT -> Color(0xFFF25F5C)
        Categories.MARKET_OUTING -> Color(0xFFF6AE2D)
        Categories.MISCELLANEOUS -> Color(0xFF33658A)
        Categories.OUTSIDE_JUNK_FOOD -> Color(0xFF6A994E)
        else -> Color(0xFF0F8B8D)
    }
}

private fun moduleTagline(category: String): String {
    return when (category) {
        Categories.MESS -> "Diet vs Non-Diet tracker"
        Categories.RECHARGE_INVESTMENT -> "Recharge, SIPs, and subscriptions"
        Categories.MARKET_OUTING -> "Transport, food, shopping, entertainment"
        Categories.OUTSIDE_JUNK_FOOD -> "Snack windows and food stalls"
        else -> "Quick logging for everything else"
    }
}

private fun insightTitle(category: String): String {
    return when (category) {
        Categories.MESS -> "Mess Split"
        Categories.RECHARGE_INVESTMENT -> "Recurring Summary"
        Categories.MARKET_OUTING -> "Outing Analysis"
        Categories.OUTSIDE_JUNK_FOOD -> "Food Source Analysis"
        else -> "Miscellaneous Notes"
    }
}

private fun insightSubtitle(category: String): String {
    return when (category) {
        Categories.MESS -> "See whether Diet or Non-Diet is driving meal spend."
        Categories.RECHARGE_INVESTMENT -> "Review amounts, frequencies, and payment dates."
        Categories.MARKET_OUTING -> "Compare outing buckets for this month."
        Categories.OUTSIDE_JUNK_FOOD -> "Track source-wise snack spending and repeat places."
        else -> "Keep small uncategorized spends from vanishing."
    }
}

private fun supportingText(expense: Expense): String {
    val parts = buildList {
        if (expense.frequency.isNotBlank()) add(expense.frequency)
        expense.paymentDate?.let { add("Payment: ${compactDate(it)}") }
        if (expense.notes.isNotBlank()) add(expense.notes)
    }
    return parts.joinToString(" • ")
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

private fun todayRange(): Pair<Long, Long> {
    val start = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val end = (start.clone() as Calendar).apply {
        add(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MILLISECOND, -1)
    }
    return start.timeInMillis to end.timeInMillis
}

private fun monthLabel(): String {
    return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
}

private fun historyDate(timestamp: Long): String {
    return SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
}

private fun compactDate(timestamp: Long): String {
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
}

private fun compactDateTime(timestamp: Long): String {
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(timestamp))
}

private fun money(amount: Double): String {
    return "₹${String.format(Locale.getDefault(), "%,.0f", amount)}"
}
