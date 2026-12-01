package com.gabriel.benini.divideaiapp.core.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import com.gabriel.benini.divideaiapp.core.ui.theme.spacing
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale
import com.gabriel.benini.divideaiapp.core.ui.theme.financialColors
import com.gabriel.benini.divideaiapp.core.ui.theme.financialTypography

enum class MoneyTone { Default, Positive, Negative, Neutral }
enum class MoneySize { Large, Medium, Small, Compact }

@Composable
fun DivideAiMoneyText(
    amountInCents: Long,
    modifier: Modifier = Modifier,
    tone: MoneyTone = MoneyTone.Default,
    size: MoneySize = MoneySize.Medium
) {
    val formatted = remember(amountInCents) {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
            .format(BigDecimal.valueOf(amountInCents, 2))
    }
    val colors = MaterialTheme.financialColors
    val typography = MaterialTheme.financialTypography
    Text(
        text = formatted, modifier = modifier,
        color = when (if (amountInCents == 0L && tone != MoneyTone.Default) MoneyTone.Neutral else tone) {
            MoneyTone.Default -> MaterialTheme.colorScheme.onSurface
            MoneyTone.Positive -> colors.positive
            MoneyTone.Negative -> colors.negative
            MoneyTone.Neutral -> colors.neutral
        },
        style = when (size) {
            MoneySize.Large -> typography.amountLarge
            MoneySize.Medium -> typography.amountMedium
            MoneySize.Small -> typography.amountSmall
            MoneySize.Compact -> typography.amountCompact
        }
    )
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DivideAiMoneyTextPreview() {
    DivideAiAppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
            ) {
                DivideAiMoneyText(15450, tone = MoneyTone.Positive, size = MoneySize.Large)
                DivideAiMoneyText(-15450, tone = MoneyTone.Negative)
                DivideAiMoneyText(0, tone = MoneyTone.Neutral)
                DivideAiMoneyText(25000, size = MoneySize.Compact)
            }
        }
    }
}
