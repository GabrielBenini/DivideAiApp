package com.gabriel.benini.divideaiapp.core.ui.components

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource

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
    title: String = stringResource(R.string.ui_your_balance)
) {
    val tone = when {
        balanceInCents > 0 -> MoneyTone.Positive
        balanceInCents < 0 -> MoneyTone.Negative
        else -> MoneyTone.Neutral
    }
    val description = when {
        balanceInCents > 0 -> stringResource(R.string.ui_you_are_owed_money)
        balanceInCents < 0 -> stringResource(R.string.ui_you_owe_money)
        else -> stringResource(R.string.ui_all_settled_alt)
    }
    DivideAiCard(modifier = modifier.fillMaxWidth(), variant = CardVariant.Elevated) {
        Column(
            Modifier.padding(MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            DivideAiMoneyText(balanceInCents, tone = tone, size = MoneySize.Large)
            Text(
                description, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DivideAiBalanceCardPreview() {
    DivideAiAppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
            ) {
                DivideAiBalanceCard(15450)
                DivideAiBalanceCard(-15450)
                DivideAiBalanceCard(0)
            }
        }
    }
}
