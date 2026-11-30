package com.gabriel.benini.divideaiapp.core.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import com.gabriel.benini.divideaiapp.core.ui.theme.spacing

@Composable
fun DivideAiBalanceCard(
    balanceInCents: Long,
    modifier: Modifier = Modifier,
    title: String = "Seu saldo"
) {
    val tone = when {
        balanceInCents > 0 -> MoneyTone.Positive
        balanceInCents < 0 -> MoneyTone.Negative
        else -> MoneyTone.Neutral
    }
    val description = when {
        balanceInCents > 0 -> "Você tem a receber"
        balanceInCents < 0 -> "Você tem a pagar"
        else -> "Tudo acertado"
    }
    DivideAiCard(modifier = modifier.fillMaxWidth(), variant = CardVariant.Elevated) {
        Column(Modifier.padding(MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            DivideAiMoneyText(balanceInCents, tone = tone, size = MoneySize.Large)
            Text(description, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DivideAiBalanceCardPreview() {
    DivideAiAppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxWidth().padding(MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
                DivideAiBalanceCard(15450)
                DivideAiBalanceCard(-15450)
                DivideAiBalanceCard(0)
            }
        }
    }
}
