package com.expenssmanager.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.expenssmanager.data.Categories
import com.expenssmanager.data.Expense
import com.expenssmanager.ui.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Frequencies = listOf("One-time", "Weekly", "Monthly", "Quarterly", "Yearly")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    viewModel: ExpenseViewModel,
    onNavigateBack: () -> Unit,
    expenseId: Long? = null,
    initialCategory: String? = null
) {
    val allExpenses by viewModel.allExpenses.collectAsState(initial = emptyList())
    val editingExpense = allExpenses.firstOrNull { it.id == expenseId }
    val isEditing = expenseId != null

    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(initialCategory ?: Categories.MESS) }
    var selectedSubCategory by remember {
        mutableStateOf(Categories.subcategoriesFor(initialCategory ?: Categories.MESS).first())
    }
    var description by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var place by remember { mutableStateOf("") }
    var expenseDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var paymentDate by remember { mutableStateOf<Long?>(null) }
    var frequency by remember { mutableStateOf(Frequencies.first()) }
    var loadedExpenseId by remember { mutableStateOf<Long?>(null) }
    var showExpenseDatePicker by remember { mutableStateOf(false) }
    var showPaymentDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(editingExpense?.id) {
        if (editingExpense != null && loadedExpenseId != editingExpense.id) {
            amount = trimAmount(editingExpense.amount)
            selectedCategory = editingExpense.category
            selectedSubCategory = editingExpense.subCategory
            description = editingExpense.description
            notes = editingExpense.notes
            place = editingExpense.place
            expenseDate = editingExpense.timestamp
            paymentDate = editingExpense.paymentDate
            frequency = editingExpense.frequency.ifBlank { Frequencies.first() }
            loadedExpenseId = editingExpense.id
        }
    }

    val subCategories = Categories.subcategoriesFor(selectedCategory)
    val isRecharge = selectedCategory == Categories.RECHARGE_INVESTMENT
    val buttonEnabled = (amount.toDoubleOrNull() ?: 0.0) > 0.0 && description.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Expense" else "Add Expense") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            FormHeroCard(isEditing = isEditing, selectedCategory = selectedCategory)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { candidate ->
                            if (isValidAmount(candidate)) amount = candidate
                        },
                        label = { Text("Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        prefix = { Text("₹") },
                        singleLine = true
                    )

                    FormSectionLabel(icon = Icons.Default.Tune, text = "Category")
                    CategoryDropdown(
                        selected = selectedCategory,
                        options = Categories.ALL,
                        onSelected = { category ->
                            selectedCategory = category
                            selectedSubCategory = Categories.subcategoriesFor(category).first()
                            if (category != Categories.RECHARGE_INVESTMENT) {
                                paymentDate = null
                                frequency = Frequencies.first()
                            }
                        }
                    )

                    FormSectionLabel(icon = Icons.Default.Tune, text = "Subcategory")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(subCategories) { subCategory ->
                            FilterChip(
                                selected = selectedSubCategory == subCategory,
                                onClick = { selectedSubCategory = subCategory },
                                label = { Text(subCategory) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(descriptionLabel(selectedCategory)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = place,
                        onValueChange = { place = it },
                        label = { Text(placeLabel(selectedCategory)) },
                        leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    DateSelectorRow(
                        label = "Expense date",
                        value = formatDate(expenseDate),
                        onClick = { showExpenseDatePicker = true }
                    )

                    if (isRecharge) {
                        CategoryDropdown(
                            selected = frequency,
                            options = Frequencies,
                            onSelected = { frequency = it },
                            leadingLabel = {
                                FormSectionLabel(icon = Icons.Default.Repeat, text = "Payment frequency")
                            }
                        )

                        DateSelectorRow(
                            label = "Payment date",
                            value = paymentDate?.let { formatDate(it) } ?: "Add payment date",
                            onClick = { showPaymentDatePicker = true },
                            trailingAction = {
                                if (paymentDate != null) {
                                    TextButton(onClick = { paymentDate = null }) {
                                        Text("Clear")
                                    }
                                }
                            }
                        )
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Notes, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Button(
                        onClick = {
                            val expense = Expense(
                                id = editingExpense?.id ?: 0,
                                amount = amount.toDoubleOrNull() ?: 0.0,
                                category = selectedCategory,
                                subCategory = selectedSubCategory,
                                description = description.trim(),
                                timestamp = expenseDate,
                                notes = notes.trim(),
                                paymentDate = if (isRecharge) paymentDate else null,
                                frequency = if (isRecharge) frequency else "",
                                place = place.trim()
                            )
                            if (isEditing) {
                                viewModel.update(expense)
                            } else {
                                viewModel.insert(expense)
                            }
                            onNavigateBack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        enabled = buttonEnabled,
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isEditing) "Update Expense" else "Save Expense")
                    }
                }
            }
        }
    }

    if (showExpenseDatePicker) {
        ExpenseDatePickerDialog(
            initialDate = expenseDate,
            onDismiss = { showExpenseDatePicker = false },
            onDateSelected = {
                expenseDate = it
                showExpenseDatePicker = false
            }
        )
    }

    if (showPaymentDatePicker) {
        ExpenseDatePickerDialog(
            initialDate = paymentDate ?: System.currentTimeMillis(),
            onDismiss = { showPaymentDatePicker = false },
            onDateSelected = {
                paymentDate = it
                showPaymentDatePicker = false
            }
        )
    }
}

@Composable
private fun FormHeroCard(
    isEditing: Boolean,
    selectedCategory: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0B2027), Color(0xFF40798C), Color(0xFF70A9A1))
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isEditing) "Tighten the record" else "Log it while it is fresh",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Current module: $selectedCategory",
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun FormSectionLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DateSelectorRow(
    label: String,
    value: String,
    onClick: () -> Unit,
    trailingAction: @Composable (() -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            }
            trailingAction?.invoke()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseDatePickerDialog(
    initialDate: Long,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialDate)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onDateSelected(state.selectedDateMillis ?: initialDate)
                }
            ) {
                Text("Select")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    leadingLabel: @Composable (() -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        leadingLabel?.invoke()
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selected,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

private fun isValidAmount(value: String): Boolean {
    return value.isEmpty() || value.matches(Regex("^\\d{0,7}(\\.\\d{0,2})?$"))
}

private fun descriptionLabel(category: String): String {
    return when (category) {
        Categories.MESS -> "Meal description"
        Categories.RECHARGE_INVESTMENT -> "Recharge, SIP, or subscription detail"
        Categories.MARKET_OUTING -> "Outing description"
        Categories.OUTSIDE_JUNK_FOOD -> "Food item or order"
        else -> "Description"
    }
}

private fun placeLabel(category: String): String {
    return when (category) {
        Categories.MESS -> "Mess / source (optional)"
        Categories.RECHARGE_INVESTMENT -> "Provider or app (optional)"
        Categories.MARKET_OUTING -> "Market or place (optional)"
        Categories.OUTSIDE_JUNK_FOOD -> "Food source or stall (optional)"
        else -> "Place or context (optional)"
    }
}

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
}

private fun trimAmount(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        String.format(Locale.getDefault(), "%.2f", value)
    }
}
