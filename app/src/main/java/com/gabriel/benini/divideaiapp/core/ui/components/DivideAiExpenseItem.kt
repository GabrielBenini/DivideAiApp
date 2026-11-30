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
fun DivideAiExpenseItem(
    description: String,
    paidByUserName: String,
    amountInCents: Long,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true
) {
    DivideAiListItem(
        title = description,
        subtitle = "Pago por $paidByUserName",
        modifier = modifier,
        onClick = onClick,
        enabled = enabled,
        trailingContent = { DivideAiMoneyText(amountInCents, size = MoneySize.Compact) }
    )
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DivideAiExpenseItemPreview() {
    DivideAiAppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxWidth().padding(MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
                DivideAiExpenseItem("Supermercado", "Mariana", 25000)
                DivideAiExpenseItem("Combustível", "Pedro", 18000, onClick = {})
            }
        }
    }
}
