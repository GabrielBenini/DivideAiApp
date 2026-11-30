package com.gabriel.benini.divideaiapp.core.session.presentation.screen

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gabriel.benini.divideaiapp.core.ui.components.DivideAiErrorState
import com.gabriel.benini.divideaiapp.core.ui.components.DivideAiLoading
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import com.gabriel.benini.divideaiapp.core.ui.theme.spacing

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    isLoading: Boolean = true,
    errorMessage: String? = null,
    onRetry: () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(MaterialTheme.spacing.large),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
                ) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccountBox,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Text(
                        text = "DivideAí",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Compartilhe momentos, divida gastos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    when {
                        errorMessage != null -> DivideAiErrorState(
                            title = "Não foi possível recuperar a sessão",
                            description = errorMessage,
                            actionLabel = "Tentar novamente",
                            onAction = onRetry
                        )
                        isLoading -> DivideAiLoading()
                    }
                }
            }
            Text(
                text = "Versão 1.0",
                modifier = Modifier.padding(top = MaterialTheme.spacing.large),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Light Mode", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(name = "Dark Mode", showBackground = true, widthDp = 360, heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashScreenPreview() {
    DivideAiAppTheme {
        SplashScreen(onRetry = {})
    }
}

@Preview(name = "Error - Light Mode", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(name = "Error - Dark Mode", showBackground = true, widthDp = 360, heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashScreenErrorPreview() {
    DivideAiAppTheme {
        SplashScreen(
            isLoading = false,
            errorMessage = "Não foi possível acessar os dados da sessão.",
            onRetry = {}
        )
    }
}
