package com.example.expensetracker.ui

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.data.Expense

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: ExpensesViewModel, onAdd: () -> Unit) {
    val uiState by vm.state.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp
    
    LaunchedEffect(uiState.isAddEditOpen) { showDialog = uiState.isAddEditOpen }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Add") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            ColorHeader(total = uiState.totalFormatted, screenWidth = screenWidth, screenHeight = screenHeight)
            CategoryTotalsList(items = uiState.categoryTotals, screenWidth = screenWidth)
            ExpenseList(
                items = uiState.expenses,
                onDelete = { vm.delete(Expense(id = it.id, amount = 0.0, category = it.category, note = it.note, timestampMillis = 0)) },
                screenWidth = screenWidth
            )
        }

        if (showDialog) {
            AddExpenseDialog(
                initialCategory = uiState.editing?.category,
                onDismiss = { vm.closeSheet() },
                onSave = { amount, category -> vm.upsert(amount, category, null) },
                screenWidth = screenWidth
            )
        }
    }
}

@Composable
private fun ColorHeader(total: String, screenWidth: androidx.compose.ui.unit.Dp, screenHeight: androidx.compose.ui.unit.Dp) {
    val gradient = Brush.linearGradient(listOf(Color(0xFF6E6EF7), Color(0xFF29B6F6)))
    val horizontalPadding = screenWidth * 0.04f
    val verticalPadding = screenWidth * 0.14f
    val topPadding = screenHeight * 0.02f
    val cornerRadius = screenWidth * 0.05f
    val innerPadding = screenWidth * 0.05f
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
            .padding(top = topPadding),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .fillMaxWidth()
                .padding(innerPadding)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(screenWidth * 0.015f)) {
                Text("Total Spent", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                Text(total, style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold, color = Color.White))
            }
        }
    }
}

@Composable
private fun CategoryTotalsList(items: List<CategoryTotalUi>, screenWidth: androidx.compose.ui.unit.Dp) {
    if (items.isEmpty()) return
    val horizontalPadding = screenWidth * 0.04f
    val verticalPadding = screenWidth * 0.02f
    val itemSpacing = screenWidth * 0.02f
    
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding, vertical = verticalPadding),
        verticalArrangement = Arrangement.spacedBy(itemSpacing)
    ) {
        items.forEach { item -> CategoryTotalRow(item, screenWidth) }
    }
}

@Composable
private fun CategoryTotalRow(item: CategoryTotalUi, screenWidth: androidx.compose.ui.unit.Dp) {
    val bg = categoryColor(item.category).copy(alpha = 0.15f)
    val fg = categoryColor(item.category)
    val horizontalPadding = screenWidth * 0.01f
    val verticalPadding = screenWidth * 0.005f
    val cornerRadius = screenWidth * 0.03f
    val innerPadding = screenWidth * 0.03f
    val dotSize = screenWidth * 0.025f
    val spacing = screenWidth * 0.02f
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
            .clip(RoundedCornerShape(cornerRadius))
            .background(bg)
            .padding(horizontal = innerPadding, vertical = innerPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(dotSize).clip(RoundedCornerShape(50)).background(fg))
            Spacer(Modifier.size(spacing))
            Text(item.category, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = fg)
        }
        Text(item.amountFormatted, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = fg)
    }
}

@Composable
private fun ExpenseList(items: List<ExpenseUi>, onDelete: (ExpenseUi) -> Unit, screenWidth: androidx.compose.ui.unit.Dp) {
    if (items.isEmpty()) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("No expenses yet", style = MaterialTheme.typography.bodyLarge)
            Text("Tap + to add", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    val horizontalPadding = screenWidth * 0.04f
    val bottomPadding = screenWidth * 0.24f
    val topPadding = screenWidth * 0.02f
    val itemSpacing = screenWidth * 0.02f
    
    LazyColumn(
        contentPadding = PaddingValues(bottom = bottomPadding, top = topPadding),
        verticalArrangement = Arrangement.spacedBy(itemSpacing),
        modifier = Modifier.fillMaxSize().padding(horizontal = horizontalPadding)
    ) {
        items(items, key = { it.id }) { item ->
            ExpenseRow(item, onDelete, screenWidth)
        }
    }
}

@Composable
private fun ExpenseRow(item: ExpenseUi, onDelete: (ExpenseUi) -> Unit, screenWidth: androidx.compose.ui.unit.Dp) {
    val horizontalPadding = screenWidth * 0.01f
    val verticalPadding = screenWidth * 0.005f
    val cornerRadius = screenWidth * 0.03f
    val innerPadding = screenWidth * 0.04f
    val elevation = screenWidth * 0.005f
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
        ) {
            Text(item.category, style = MaterialTheme.typography.titleMedium)
            if (item.note?.isNotEmpty() == true) {
                Text(item.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RowSummary(amount = item.amountFormatted, date = item.dateFormatted, onDelete = { onDelete(item) }, screenWidth = screenWidth)
        }
    }
}

@Composable
private fun RowSummary(amount: String, date: String, onDelete: () -> Unit, screenWidth: androidx.compose.ui.unit.Dp) {
    val topPadding = screenWidth * 0.02f
    val endPadding = screenWidth * 0.02f
    
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = topPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(date, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(amount, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(end = endPadding))
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExpenseDialog(initialCategory: String?, onDismiss: () -> Unit, onSave: (Double, String) -> Unit, screenWidth: androidx.compose.ui.unit.Dp) {
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(initialCategory ?: POPULAR_CATEGORIES.first()) }
    var amountText by remember { mutableStateOf("") }
    
    val dropdownWidth = screenWidth * 0.5f
    val dropdownHeight = screenWidth * 0.375f
    val topPadding = screenWidth * 0.03f

    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Column(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().zIndex(1f)) {
                    androidx.compose.material3.OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .zIndex(2f)
                            .clickable { expanded = !expanded }
                    )
                    Box(Modifier.fillMaxWidth()) {
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.width(dropdownWidth).height(dropdownHeight),
                            properties = PopupProperties(focusable = true, dismissOnClickOutside = true, clippingEnabled = true)
                        ) {
                            POPULAR_CATEGORIES.forEach { cat ->
                                DropdownMenuItem(text = { Text(cat) }, onClick = { selectedCategory = cat; expanded = false })
                            }
                        }
                    }
                }
                androidx.compose.material3.OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth().padding(top = topPadding)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = amountText.toDoubleOrNull() ?: 0.0
                if (amount > 0.0) onSave(amount, selectedCategory)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
