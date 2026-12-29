package com.tijar.app.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tijar.app.R
import com.tijar.app.presentation.components.TijarEmptyState
import com.tijar.app.presentation.components.TijarErrorBanner
import com.tijar.app.presentation.components.TijarPrimaryButton

@Composable
fun SessionExpiredScreen(
    isLoading: Boolean,
    errorMessageRes: Int?,
    onRetryRefresh: () -> Unit,
    onSignOutToLogin: () -> Unit
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TijarEmptyState(
                title = stringResource(R.string.session_expired_title),
                body = stringResource(R.string.session_expired_body),
                icon = Icons.Outlined.LockClock
            )
            if (errorMessageRes != null) {
                Spacer(modifier = Modifier.height(12.dp))
                TijarErrorBanner(message = stringResource(errorMessageRes))
            }
            Spacer(modifier = Modifier.height(20.dp))
            TijarPrimaryButton(
                text = stringResource(R.string.action_retry),
                onClick = onRetryRefresh,
                isLoading = isLoading
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSignOutToLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(text = stringResource(R.string.session_relogin_button))
            }
        }
    }
}
