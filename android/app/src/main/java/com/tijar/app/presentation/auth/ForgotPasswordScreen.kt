package com.tijar.app.presentation.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tijar.app.R
import com.tijar.app.core.localization.AppLanguage
import com.tijar.app.presentation.components.TijarErrorBanner
import com.tijar.app.presentation.components.TijarPrimaryButton
import com.tijar.app.presentation.components.TijarSuccessBanner

@Composable
fun ForgotPasswordScreen(
    uiState: AuthUiState,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onEmailChange: (String) -> Unit,
    onSendResetClick: () -> Unit,
    onBackToLogin: () -> Unit
) {
    AuthScreenContainer(
        title = stringResource(R.string.auth_forgot_title),
        subtitle = stringResource(R.string.auth_forgot_subtitle),
        isConfigured = uiState.isConfigured,
        currentLanguage = currentLanguage,
        onSelectLanguage = onSelectLanguage
    ) {
        if (uiState.errorMessageRes != null) {
            TijarErrorBanner(message = stringResource(uiState.errorMessageRes))
        }
        if (uiState.infoMessageRes != null) {
            TijarSuccessBanner(message = stringResource(uiState.infoMessageRes))
        }

        OutlinedTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = { Text(stringResource(R.string.auth_email_label)) },
            leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            ),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        TijarPrimaryButton(
            text = stringResource(R.string.auth_send_reset_button),
            onClick = onSendResetClick,
            enabled = uiState.isConfigured,
            isLoading = uiState.isLoading
        )

        TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.action_back))
        }
    }
}
