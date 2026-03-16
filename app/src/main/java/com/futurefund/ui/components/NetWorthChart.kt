package com.futurefund.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.futurefund.data.model.ProjectionPoint
import com.futurefund.ui.theme.ChartPrimary
import com.futurefund.ui.theme.ChartSecondary

@Composable
fun NetWorthChart(
    data: List<ProjectionPoint>,
    modifier: Modifier = Modifier,
    targetAmount: Double? = null
) {
    if (data.size < 2) return
    
    val animationProgress = remember { Animatable(0f) }
    
    LaunchedEffect(data) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500, easing = EaseOutCubic)
        )
    }
    
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = ChartSecondary
    val surfaceColor = MaterialTheme.colorScheme.surface
    
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        val width = size.width
        val height = size.height
        val padding = 32.dp.toPx()
        
        val chartWidth = width - 2 * padding
        val chartHeight = height - 2 * padding
        
        val maxValue = data.maxOf { it.netWorth }
        val minValue = 0.0
        val maxAge = data.maxOf { it.age }
        val minAge = data.minOf { it.age }
        
        val ageRange = (maxAge - minAge).coerceAtLeast(1)
        val valueRange = (maxValue - minValue).coerceAtLeast(1.0)
        
        // Draw grid lines
        val gridPaint = Paint().apply {
            color = primaryColor.copy(alpha = 0.1f)
            strokeWidth = 1f
        }
        
        // Horizontal grid lines
        for (i in 0..4) {
            val y = padding + chartHeight * i / 4
            drawLine(
                color = primaryColor.copy(alpha = 0.1f),
                start = Offset(padding, y),
                end = Offset(width - padding, y),
                strokeWidth = 1f
            )
        }
        
        // Draw target line if provided
        targetAmount?.let { target ->
            val targetY = padding + chartHeight * (1 - (target / valueRange).toFloat())
            if (targetY in padding..(height - padding)) {
                drawLine(
                    color = secondaryColor.copy(alpha = 0.5f),
                    start = Offset(padding, targetY),
                    end = Offset(width - padding, targetY),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
            }
        }
        
        // Calculate points
        val points = data.map { point ->
            val x = padding + chartWidth * ((point.age - minAge).toFloat() / ageRange)
            val y = padding + chartHeight * (1 - (point.netWorth / valueRange).toFloat())
            Offset(x, y)
        }
        
        // Draw filled area
        val animatedPoints = points.take((points.size * animationProgress.value).toInt().coerceAtLeast(2))
        
        if (animatedPoints.size >= 2) {
            val fillPath = Path().apply {
                moveTo(animatedPoints.first().x, height - padding)
                animatedPoints.forEach { lineTo(it.x, it.y) }
                lineTo(animatedPoints.last().x, height - padding)
                close()
            }
            
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.3f),
                        primaryColor.copy(alpha = 0.05f)
                    ),
                    startY = padding,
                    endY = height - padding
                )
            )
            
            // Draw line
            val linePath = Path().apply {
                moveTo(animatedPoints.first().x, animatedPoints.first().y)
                animatedPoints.drop(1).forEach { lineTo(it.x, it.y) }
            }
            
            drawPath(
                path = linePath,
                color = primaryColor,
                style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            
            // Draw points
            animatedPoints.forEachIndexed { index, point ->
                if (index % kotlin.math.max(1, animatedPoints.size / 10) == 0 || 
                    index == animatedPoints.size - 1) {
                    drawCircle(
                        color = surfaceColor,
                        radius = 5f,
                        center = point
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 4f,
                        center = point
                    )
                }
            }
        }
    }
}