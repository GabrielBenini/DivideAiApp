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
import androidx.compose.ui.unit.dp

@Composable
fun DivideAiDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String = stringResource(R.string.ui_cancel),
    isDestructive: Boolean = false,
    isLoading: Boolean = false
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(
                onClick = onConfirm, enabled = !isLoading,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (isDestructive)
                        MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                if (isLoading) CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
                else Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) { Text(dismissLabel) }
        },
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DivideAiDialogPreview() {
    DivideAiAppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
            ) {
                var visible by remember { mutableStateOf(true) }
                DivideAiButton(text = "Abrir diálogo", onClick = { visible = true })
                if (visible) DivideAiDialog(
                    stringResource(R.string.ui_delete_group),
                    stringResource(R.string.ui_this_action_cannot_be_undone),
                    stringResource(R.string.ui_delete),
                    onConfirm = { visible = false },
                    onDismiss = { visible = false },
                    isDestructive = true
                )
            }
        }
    }
}
