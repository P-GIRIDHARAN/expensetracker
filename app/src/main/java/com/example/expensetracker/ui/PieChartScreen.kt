package com.example.expensetracker.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.min

@Composable
fun PieChartScreen(categoryTotals: List<CategoryTotalUi>) {
    if (categoryTotals.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No expenses yet",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        return
    }

    val totalAmount = categoryTotals.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Expense Distribution",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        // Card with PieChart
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f), // Keep square for pie chart
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(35.dp),
                contentAlignment = Alignment.Center
            ) {
                PieChart(categoryTotals, totalAmount)
            }
        }

        // Legend with scroll if too many categories
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            categoryTotals.forEach { category ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(categoryColor(category.category), shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${category.category}: ${category.amountFormatted}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun PieChart(categoryTotals: List<CategoryTotalUi>, totalAmount: Double) {
    val angles = remember(categoryTotals) {
        categoryTotals.map { (it.amount / totalAmount * 360).toFloat() }
    }

    val animatedAngles = angles.map { angle ->
        val animated by animateFloatAsState(targetValue = angle)
        animated
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        var startAngle = -90f
        val radius = min(size.width, size.height) / 2

        categoryTotals.forEachIndexed { index, category ->
            val sweep = animatedAngles[index]
            drawArc(
                color = categoryColor(category.category),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true
            )
            startAngle += sweep
        }
    }
}
