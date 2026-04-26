package com.example.uniminutostepcounter.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uniminutostepcounter.ui.theme.AccentBlue
import com.example.uniminutostepcounter.ui.theme.ChartBarColor
import com.example.uniminutostepcounter.ui.theme.ChartBarHighlight
import com.example.uniminutostepcounter.ui.theme.ChartGridColor
import com.example.uniminutostepcounter.ui.theme.GradientEnd
import com.example.uniminutostepcounter.ui.theme.GradientStart
import com.example.uniminutostepcounter.viewmodel.StepCounterViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Pantalla de historial que muestra un gráfico de barras con los últimos 7 días
 * y una lista detallada de todos los registros.
 */
@Composable
fun HistoryScreen(
    viewModel: StepCounterViewModel,
    onNavigateBack: () -> Unit
) {
    val historyRecords by viewModel.historyRecords.collectAsState()
    val allRecords by viewModel.allRecords.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onNavigateBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("← Volver")
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "Historial de Pasos",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Gráfico de barras (últimos 7 días)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "📊 Últimos 7 días",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (historyRecords.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay datos registrados aún.\n¡Empieza a caminar! 🚶",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                } else {
                    StepBarChart(
                        records = historyRecords.map { Pair(it.date, it.stepCount) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Resumen
        if (allRecords.isNotEmpty()) {
            val totalSteps = allRecords.sumOf { it.stepCount }
            val avgSteps = if (allRecords.isNotEmpty()) totalSteps / allRecords.size else 0
            val maxSteps = allRecords.maxOfOrNull { it.stepCount } ?: 0
            val numberFormat = NumberFormat.getNumberInstance(Locale.getDefault())

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(
                    label = "Total",
                    value = numberFormat.format(totalSteps),
                    emoji = "🏃",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatCard(
                    label = "Promedio",
                    value = numberFormat.format(avgSteps),
                    emoji = "📈",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatCard(
                    label = "Máximo",
                    value = numberFormat.format(maxSteps),
                    emoji = "🏆",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Lista de registros
        Text(
            text = "📋 Todos los registros",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (allRecords.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = "Sin registros todavía",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(allRecords) { record ->
                    StepRecordItem(
                        date = record.date,
                        stepCount = record.stepCount,
                        dailyGoal = viewModel.dailyGoal
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

/**
 * Gráfico de barras dibujado con Canvas de Compose.
 */
@Composable
fun StepBarChart(
    records: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    val maxSteps = (records.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val surfaceColor = MaterialTheme.colorScheme.onSurface

    Canvas(modifier = modifier) {
        val barCount = records.size
        val totalWidth = size.width
        val totalHeight = size.height
        val barSpacing = 12.dp.toPx()
        val barWidth = (totalWidth - barSpacing * (barCount + 1)) / barCount
        val bottomPadding = 40.dp.toPx()
        val topPadding = 20.dp.toPx()
        val chartHeight = totalHeight - bottomPadding - topPadding

        // Líneas de cuadrícula horizontales
        val gridLines = 4
        for (i in 0..gridLines) {
            val y = topPadding + (chartHeight / gridLines) * i
            drawLine(
                color = ChartGridColor,
                start = Offset(0f, y),
                end = Offset(totalWidth, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Barras
        records.forEachIndexed { index, (date, steps) ->
            val barHeight = (steps.toFloat() / maxSteps.toFloat()) * chartHeight
            val x = barSpacing + index * (barWidth + barSpacing)
            val y = topPadding + chartHeight - barHeight

            // Barra con gradiente
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(GradientStart, GradientEnd),
                    startY = y,
                    endY = topPadding + chartHeight
                ),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )

            // Etiqueta de fecha (últimos 5 caracteres: MM-dd)
            val displayDate = if (date.length >= 5) date.takeLast(5) else date
            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    color = surfaceColor.copy(alpha = 0.7f).hashCode()
                    textSize = 10.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                }
                drawText(
                    displayDate,
                    x + barWidth / 2,
                    totalHeight - 8.dp.toPx(),
                    paint
                )
            }

            // Valor encima de la barra
            if (steps > 0) {
                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        color = surfaceColor.copy(alpha = 0.9f).hashCode()
                        textSize = 9.sp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                        isAntiAlias = true
                    }
                    drawText(
                        NumberFormat.getNumberInstance(Locale.getDefault()).format(steps),
                        x + barWidth / 2,
                        y - 6.dp.toPx(),
                        paint
                    )
                }
            }
        }
    }
}

/**
 * Card de estadística individual.
 */
@Composable
fun StatCard(
    label: String,
    value: String,
    emoji: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

/**
 * Item de la lista de registros diarios.
 */
@Composable
fun StepRecordItem(
    date: String,
    stepCount: Int,
    dailyGoal: Int
) {
    val progress = stepCount.toFloat() / dailyGoal.toFloat()
    val numberFormat = NumberFormat.getNumberInstance(Locale.getDefault())

    // Formatear la fecha para mostrar
    val displayDate = try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val dateObj = inputFormat.parse(date)
        if (dateObj != null) outputFormat.format(dateObj) else date
    } catch (e: Exception) {
        date
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = displayDate,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${(progress * 100).toInt().coerceAtMost(100)}% de meta",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (progress >= 1f) GradientStart
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = numberFormat.format(stepCount),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (progress >= 1f) GradientStart
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (progress >= 1f) "🏆" else "👣",
                    fontSize = 18.sp
                )
            }
        }
    }
}
