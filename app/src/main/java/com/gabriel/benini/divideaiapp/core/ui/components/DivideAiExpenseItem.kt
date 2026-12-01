package com.gabriel.benini.divideaiapp.core.ui.components

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import com.gabriel.benini.divideaiapp.core.ui.theme.spacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DivideAiExpenseItem(
    description: String,
    paidByUserName: String,
    amountInCents: Long,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    date: LocalDate? = null
) {
    val spacing = MaterialTheme.spacing

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(clickableModifier)
            .padding(spacing.large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            spacing.medium
        )
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(
                spacing.extraSmall
            )
        ) {
            Text(
                text = description,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = stringResource(R.string.paid_by, paidByUserName),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            date?.let {
                Text(
                    text = it.format(
                        DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.SHORT)
                            .withLocale(androidx.compose.ui.platform.LocalConfiguration.current.locales[0])
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        DivideAiMoneyText(
            amountInCents,
            size = MoneySize.Compact
        )
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun DivideAiExpenseItemPreview() {
    DivideAiAppTheme {
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(
                    MaterialTheme.spacing.medium
                )
            ) {
                DivideAiCard {
                    DivideAiExpenseItem(
                        description = "Supermercado",
                        paidByUserName = "Mariana",
                        amountInCents = 25000,
                        date = LocalDate.of(2026, 12, 1)
                    )
                }

                DivideAiCard {
                    DivideAiExpenseItem(
                        description = "Combustível",
                        paidByUserName = "Pedro",
                        amountInCents = 18000,
                        date = LocalDate.of(2026, 11, 30),
                        onClick = {}
                    )
                }
            }
        }
    }
}