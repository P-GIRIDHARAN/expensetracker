package com.example.expensetracker.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties

val POPULAR_CATEGORIES: List<String> = listOf(
"Food & Dining",
"Groceries",
"Transport",
"Shopping",
"Health & Fitness",
"Entertainment",
"Bills & Utilities",
"Travel",
"Education",
"Others"
)

private val CATEGORY_PALETTE: List<Color> = listOf(
Color(0xFF6E6EF7), // Indigo
Color(0xFF00BFA6), // Teal
Color(0xFFFF8A65), // Deep Orange
Color(0xFFFFC107), // Amber
Color(0xFF66BB6A), // Green
Color(0xFF42A5F5), // Blue
Color(0xFFAB47BC), // Purple
Color(0xFFEF5350), // Red
Color(0xFF29B6F6), // Light Blue
Color(0xFF8D6E63)  // Brown
)

fun categoryColor(category: String): Color {
val index = POPULAR_CATEGORIES.indexOf(category).takeIf { it >= 0 } ?: 0
return CATEGORY_PALETTE[index % CATEGORY_PALETTE.size]
}
