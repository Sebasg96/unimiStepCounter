package com.example.uniminutostepcounter.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uniminutostepcounter.ui.theme.AccentBlue
import com.example.uniminutostepcounter.ui.theme.AccentOrange
import com.example.uniminutostepcounter.ui.theme.GradientEnd
import com.example.uniminutostepcounter.ui.theme.GradientStart
import com.example.uniminutostepcounter.viewmodel.StepCounterViewModel
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.min

/**
 * Pantalla principal que muestra el conteo de pasos, datos del acelerómetro
 * y controles de tracking.
 */
@Composable
fun HomeScreen(
    viewModel: StepCounterViewModel,
    onNavigateToHistory: () -> Unit
) {
    val stepCount by viewModel.stepCount.collectAsState()
    val isTracking by viewModel.isTracking.collectAsState()
    val accelX by viewModel.accelX.collectAsState()
    val accelY by viewModel.accelY.collectAsState()
    val accelZ by viewModel.accelZ.collectAsState()

    val progress = min(stepCount.toFloat() / viewModel.dailyGoal.toFloat(), 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800),
        label = "progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Título
        Text(
            text = "Contador de Pasos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "UNIMINUTO Step Counter",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Contador circular
        StepCounterCircle(
            stepCount = stepCount,
            dailyGoal = viewModel.dailyGoal,
            progress = animatedProgress
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Porcentaje de meta
        Text(
            text = "${(progress * 100).toInt()}% de la meta diaria",
            style = MaterialTheme.typography.bodyMedium,
            color = if (progress >= 1f) GradientStart else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            fontWeight = if (progress >= 1f) FontWeight.Bold else FontWeight.Normal
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Botones de control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón iniciar/pausar
            Button(
                onClick = { viewModel.toggleTracking() },
                modifier = Modifier
                    .height(56.dp)
                    .weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTracking) AccentOrange else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = if (isTracking) "⏸ Pausar" else "▶ Iniciar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Botón reiniciar
            OutlinedButton(
                onClick = { viewModel.resetSteps() },
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "↺",
                    fontSize = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Card de datos del acelerómetro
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
                    text = "📡 Datos del Acelerómetro",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (isTracking) "Leyendo en tiempo real..." else "Sensor pausado",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isTracking) GradientStart else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AccelerometerAxis(
                        label = "X",
                        value = accelX,
                        color = AccentOrange
                    )
                    AccelerometerAxis(
                        label = "Y",
                        value = accelY,
                        color = GradientStart
                    )
                    AccelerometerAxis(
                        label = "Z",
                        value = accelZ,
                        color = AccentBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón de historial
        Button(
            onClick = onNavigateToHistory,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text(
                text = "📊 Ver Historial de Pasos",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Estado del sensor
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isTracking)
                    GradientStart.copy(alpha = 0.15f)
                else
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Indicador de estado
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            color = if (isTracking) GradientStart else Color.Gray,
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isTracking) "Tracking activo" else "Tracking inactivo",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (viewModel.accelerometerManager.isAvailable)
                            "Acelerómetro disponible"
                        else
                            "⚠ Acelerómetro no disponible",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

/**
 * Componente del contador circular con animación de progreso.
 */
@Composable
fun StepCounterCircle(
    stepCount: Int,
    dailyGoal: Int,
    progress: Float
) {
    val numberFormat = NumberFormat.getNumberInstance(Locale.getDefault())

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(260.dp)
    ) {
        // Arco de fondo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 20.dp.toPx()
            val padding = strokeWidth / 2

            // Arco de fondo (track)
            drawArc(
                color = Color.Gray.copy(alpha = 0.2f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(padding, padding),
                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Arco de progreso con gradiente
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(GradientStart, GradientEnd, GradientStart)
                ),
                startAngle = 135f,
                sweepAngle = 270f * progress,
                useCenter = false,
                topLeft = Offset(padding, padding),
                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        // Texto central
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "👣",
                fontSize = 32.sp
            )
            Text(
                text = numberFormat.format(stepCount),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "de ${numberFormat.format(dailyGoal)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
            Text(
                text = "pasos",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
            )
        }
    }
}

/**
 * Componente que muestra un eje del acelerómetro con su valor.
 */
@Composable
fun AccelerometerAxis(
    label: String,
    value: Float,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = String.format(Locale.US, "%.2f", value),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "m/s²",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    }
}
