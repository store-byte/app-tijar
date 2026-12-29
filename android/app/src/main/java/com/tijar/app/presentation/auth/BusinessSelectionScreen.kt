package com.tijar.app.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tijar.app.R
import com.tijar.app.presentation.components.TijarEmptyState
import com.tijar.app.presentation.components.TijarPrimaryButton

/**
 * Business selection placeholder awaiting verified `businesses` / `profiles`
 * schema columns and RLS policies. Never displays fake businesses.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessSelectionScreen(
    onContinueToOverview: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.business_select_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = stringResource(R.string.business_select_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TijarEmptyState(
                title = stringResource(R.string.business_pending_audit_title),
                body = stringResource(R.string.business_pending_audit_body),
                icon = Icons.Outlined.Storefront
            )
            Spacer(modifier = Modifier.height(8.dp))
            TijarPrimaryButton(
                text = stringResource(R.string.business_continue_overview),
                onClick = onContinueToOverview,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
