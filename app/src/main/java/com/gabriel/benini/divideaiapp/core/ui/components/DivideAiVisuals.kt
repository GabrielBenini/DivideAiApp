package com.gabriel.benini.divideaiapp.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

fun divideAiCurrency(cents: Long): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
        .format(BigDecimal.valueOf(cents, 2))

@Composable
fun DivideAiLogo(modifier: Modifier = Modifier) {
    Surface(
        modifier.size(80.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color(0xFF047857)
    ) {
        Canvas(
            Modifier
                .padding(18.dp)
                .fillMaxSize()
        ) {
            val w = size.width;
            val h = size.height
            drawCircle(Color.White, w * .12f, Offset(w * .22f, h * .22f))
            drawCircle(Color.White, w * .12f, Offset(w * .78f, h * .78f))
            drawLine(
                Color.White,
                Offset(w * .15f, h * .85f),
                Offset(w * .85f, h * .15f),
                w * .12f,
                StrokeCap.Round
            )
        }
    }
}

@Composable
fun DivideAiAvatar(name: String, modifier: Modifier = Modifier, large: Boolean = false) {
    Surface(
        modifier.size(if (large) 88.dp else 40.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                name.trim().take(1).uppercase().ifEmpty { "?" },
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = if (large) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun DivideAiDashboard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color(0xFF064E3B),
        contentColor = Color.White
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
fun DivideAiDashboardMoney(cents: Long, large: Boolean = true) {
    Text(
        divideAiCurrency(cents),
        color = Color.White,
        style = if (large) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleMedium
    )
}

@Composable
fun DivideAiInfoCard(message: String) {
    Surface(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            message,
            Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}
