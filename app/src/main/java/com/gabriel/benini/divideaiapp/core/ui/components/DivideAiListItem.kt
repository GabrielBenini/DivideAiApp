package com.gabriel.benini.divideaiapp.core.ui.components

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import com.gabriel.benini.divideaiapp.core.ui.theme.spacing

@Composable
fun DivideAiListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val itemModifier = if (onClick != null) {
        modifier.clickable(enabled = enabled, onClick = onClick)
    } else modifier
    ListItem(
        modifier = itemModifier,
        headlineContent = { Text(title, style = MaterialTheme.typography.bodyLarge) },
        supportingContent = if (subtitle != null) {
            { Text(subtitle, style = MaterialTheme.typography.bodyMedium) }
        } else null,
        leadingContent = leadingContent,
        trailingContent = trailingContent,
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surface,
            headlineColor = MaterialTheme.colorScheme.onSurface,
            supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
            leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DivideAiListItemPreview() {
    DivideAiAppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
            ) {
                var clicks by remember { mutableIntStateOf(0) }
                DivideAiListItem(
                    "Pedro Silva",
                    subtitle = stringResource(R.string.ui_participant),
                    leadingContent = { Text("PS") })
                DivideAiListItem(
                    "Supermercado",
                    subtitle = "Pago por Mariana",
                    trailingContent = { Text("R$ 250,00") })
                DivideAiListItem("Cliques: $clicks", onClick = { clicks++ })
                DivideAiListItem("Desabilitado", onClick = { clicks++ }, enabled = false)
            }
        }
    }
}
