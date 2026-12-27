package com.northfield.ampforge.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.ampforge.BuildConfig
import com.northfield.ampforge.R
import com.northfield.ampforge.data.billing.AppTier
import com.northfield.ampforge.data.billing.BillingStatus
import com.northfield.ampforge.data.billing.ProSkuOption
import com.northfield.ampforge.ui.state.AmpForgeUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProPaywallSheet(
    state: AmpForgeUiState,
    onDismiss: () -> Unit,
    onPurchase: (Activity, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
) {
    val activity = LocalActivity.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Column {
                    Text(stringResource(R.string.pro_title), style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = if (state.tier == AppTier.PRO) {
                            "Active Pro Access"
                        } else {
                            "Built for Master Electricians & Estimators"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            ProBenefitList()
            BillingStatusBanner(status = state.billingStatus)

            state.proCatalog.forEach { sku ->
                ProSkuCard(
                    sku = sku,
                    onClick = {
                        if (activity != null) {
                            onPurchase(activity, sku.productId)
                        }
                    },
                )
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.pro_restore))
            }

            SubscriptionDisclosureSection()

            if (BuildConfig.DEBUG) {
                HorizontalDivider()
                ProPreviewRow(
                    enabled = state.preferences.proPreviewEnabled,
                    onToggle = onToggleProPreview,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SubscriptionDisclosureSection() {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Subscriptions auto-renew via Google Play unless canceled at least 24 hours " +
                "before the end of the current billing period. Manage or cancel anytime in Google Play.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(
            onClick = {
                val uri = Uri.parse(
                    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ampforge",
                )
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
            },
        ) {
            Text("Terms & Privacy Policy")
        }
    }
}

@Composable
private fun BillingStatusBanner(status: BillingStatus) {
    when (status) {
        is BillingStatus.Pending -> Text(
            text = "Purchase pending confirmation for ${status.productId}.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        is BillingStatus.Error -> Text(
            text = status.message,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.error,
        )
        is BillingStatus.Restored -> Text(
            text = if (status.active) "Active Pro license restored." else "No active Play purchases found.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        else -> Unit
    }
}

@Composable
private fun ProPreviewRow(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("QA / Offline Pro Preview", style = MaterialTheme.typography.titleSmall)
            Text(
                text = "Evaluate Pro PDF submittals, AI scan & multi-job archive offline.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            modifier = Modifier.testTag("pro_preview_switch"),
        )
    }
}

@Composable
private fun ProBenefitList() {
    val benefits = listOf(
        "AI Panel & Estimator Photo Extraction (Gemini 2.5 Flash)",
        "Branded Inspector PDF Submittals with Cross-Section Diagram",
        "Unlimited Multi-Job Archive & Custom Vendor Wire Presets",
        "Encrypted Multi-Device Cloud Backup & Crew Sync",
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        benefits.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(item, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ProSkuCard(
    sku: ProSkuOption,
    onClick: () -> Unit,
) {
    val border = if (sku.isBestValue) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = border,
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(sku.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = if (sku.isBestValue) "Best Value · Annual Plan" else sku.billingCycleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (sku.isBestValue) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
            Button(
                onClick = onClick,
                modifier = Modifier.testTag("btn_buy_${sku.productId}"),
            ) {
                Text("${sku.formattedPrice} ${sku.billingCycleLabel}")
            }
        }
    }
}
