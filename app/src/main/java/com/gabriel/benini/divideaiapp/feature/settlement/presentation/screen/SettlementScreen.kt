package com.gabriel.benini.divideaiapp.feature.settlement.presentation.screen

import com.gabriel.benini.divideaiapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import android.content.res.Configuration
import com.gabriel.benini.divideaiapp.core.ui.components.*
import com.gabriel.benini.divideaiapp.core.ui.theme.*
import com.gabriel.benini.divideaiapp.feature.settlement.presentation.viewmodel.SettlementContract
import com.gabriel.benini.divideaiapp.feature.settlement.presentation.viewmodel.SettlementContract.Event

@Composable
fun SettlementScreen(
    state: SettlementContract.State,
    onEvent: (Event) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    BackHandler(enabled = state.busy) { }
    Scaffold(topBar = {
        DivideAiTopAppBar(
            title = stringResource(R.string.ui_settle_up),
            onNavigateBack = { if (!state.busy) onBack() })
    }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
        ) {
            if (state.busy) DivideAiLoading(message = stringResource(R.string.ui_please_wait))
            state.error?.let {
                DivideAiErrorState(
                    title = stringResource(R.string.ui_something_went_wrong),
                    description = stringResource(it),
                    actionLabel = stringResource(R.string.ui_refresh_data),
                    onAction = onRetry
                )
            }
            state.settlement?.let { result ->
                val context = androidx.compose.ui.platform.LocalContext.current
                val shareTitle = stringResource(R.string.share_title, result.groupName)
                val shareTotal =
                    stringResource(R.string.total, divideAiCurrency(result.totalAmountInCents))
                val shareDisclaimer =
                    stringResource(R.string.ui_suggested_settlements_no_payments_made)
                val shareChooserTitle = stringResource(R.string.ui_share_summary)
                val clipboardLabel = stringResource(R.string.ui_divideai)
                val transferTexts = result.transfers.map { transfer ->
                    stringResource(
                        R.string.transfer,
                        transfer.fromUserName,
                        divideAiCurrency(transfer.amountInCents),
                        transfer.toUserName
                    )
                }
                val shareText = buildString {
                    appendLine(shareTitle)
                    appendLine(shareTotal)
                    transferTexts.forEach { appendLine(it) }
                    append(shareDisclaimer)
                }
                Text(
                    stringResource(R.string.ui_let_s_settle_up),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(result.groupName, style = MaterialTheme.typography.bodyLarge)
                DivideAiDashboard {
                    Text(stringResource(R.string.ui_total_shared))
                    DivideAiDashboardMoney(result.totalAmountInCents)
                    HorizontalDivider()
                    Text(
                        stringResource(
                            R.string.settlement_counts,
                            pluralStringResource(
                                R.plurals.participants,
                                result.participants.size,
                                result.participants.size
                            ),
                            pluralStringResource(
                                R.plurals.transfers,
                                result.transfers.size,
                                result.transfers.size
                            )
                        )
                    )
                }
                Text(
                    stringResource(R.string.ui_who_pays_whom),
                    style = MaterialTheme.typography.titleLarge
                )
                if (result.transfers.isEmpty()) DivideAiEmptyState(
                    stringResource(R.string.ui_all_settled),
                    stringResource(R.string.ui_no_transfers_needed)
                )
                result.transfers.forEachIndexed { index, transfer ->
                    DivideAiCard(
                        modifier = Modifier.fillMaxWidth(),
                        variant = CardVariant.Outlined
                    ) {
                        Column(
                            Modifier.padding(MaterialTheme.spacing.large),
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                DivideAiAvatar(transfer.fromUserName)
                                Column(
                                    Modifier
                                        .weight(1f)
                                        .padding(horizontal = MaterialTheme.spacing.small)
                                ) {
                                    Text(transfer.fromUserName); Text(
                                    stringResource(R.string.ui_pays),
                                    color = MaterialTheme.colorScheme.error
                                )
                                }
                            }
                            Text(
                                "↓  ${divideAiCurrency(transfer.amountInCents)}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                DivideAiAvatar(transfer.toUserName)
                                Column(
                                    Modifier
                                        .weight(1f)
                                        .padding(horizontal = MaterialTheme.spacing.small)
                                ) {
                                    Text(transfer.toUserName); Text(
                                    stringResource(R.string.ui_receives),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                }
                            }
                            HorizontalDivider()
                            TextButton(onClick = {
                                val clipboard =
                                    context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                clipboard.setPrimaryClip(
                                    android.content.ClipData.newPlainText(
                                        clipboardLabel,
                                        transferTexts[index]
                                    )
                                )
                            }) { Text(stringResource(R.string.ui_copy_transfer)) }
                        }
                    }
                }
                Text(
                    stringResource(R.string.ui_participant_summary),
                    style = MaterialTheme.typography.titleLarge
                )
                result.participants.forEach { participant ->
                    DivideAiCard(
                        modifier = Modifier.fillMaxWidth(),
                        variant = CardVariant.Outlined
                    ) {
                        Column(
                            Modifier.padding(MaterialTheme.spacing.large),
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                        ) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                DivideAiAvatar(participant.userName)
                                Text(
                                    participant.userName,
                                    Modifier
                                        .weight(1f)
                                        .padding(horizontal = MaterialTheme.spacing.small),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            DivideAiMoneyText(
                                participant.balanceInCents, tone = when {
                                    participant.balanceInCents > 0 -> MoneyTone.Positive; participant.balanceInCents < 0 -> MoneyTone.Negative; else -> MoneyTone.Neutral
                                }
                            )
                            Text(
                                if (participant.balanceInCents > 0) stringResource(R.string.ui_to_receive_alt) else if (participant.balanceInCents < 0) stringResource(
                                    R.string.ui_to_pay_alt
                                ) else stringResource(R.string.ui_balanced)
                            )
                            HorizontalDivider()
                            Text(
                                stringResource(
                                    R.string.total_paid,
                                    divideAiCurrency(participant.totalPaidInCents)
                                )
                            )
                            Text(
                                stringResource(
                                    R.string.individual_share,
                                    divideAiCurrency(participant.shareAmountInCents)
                                )
                            )
                        }
                    }
                }
                DivideAiInfoCard(stringResource(R.string.ui_transfers_are_suggestions_only_the_app_does_not_make_payments))
                DivideAiButton(stringResource(R.string.ui_share_summary), onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"; putExtra(
                        android.content.Intent.EXTRA_TEXT,
                        shareText
                    )
                    }
                    context.startActivity(
                        android.content.Intent.createChooser(
                            intent,
                            shareChooserTitle
                        )
                    )
                }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewSettlement() {
    DivideAiAppTheme { SettlementScreen(SettlementContract.State(), {}, {}, {}) }
}
