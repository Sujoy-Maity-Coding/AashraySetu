package com.sujoy.aashraysetuadmin.Presentation.Screens.Auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sujoy.aashraysetuadmin.Presentation.ViewModel.AuthViewModel
import com.sujoy.aashraysetuadmin.ui.components.AppCard
import com.sujoy.aashraysetuadmin.ui.components.AppLogo
import com.sujoy.aashraysetuadmin.ui.components.AppTextField
import com.sujoy.aashraysetuadmin.ui.components.FeatureLine
import com.sujoy.aashraysetuadmin.ui.components.HeroHeader
import com.sujoy.aashraysetuadmin.ui.components.PrimaryButton

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit
) {
    val state by viewModel.loginState.collectAsStateWithLifecycle()

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.user) {
        if (state.user != null) {
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        HeroHeader(
            title = "Aashray Setu",
            subtitle = "Home Admin. Run your care home day by day.",
            icon = { AppLogo(size = 72.dp) }
        ) {
            Spacer(Modifier.height(28.dp))
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .offset(y = (-28).dp)
        ) {
            AppCard(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Log in",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Only Home Admin accounts can enter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AppTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    enabled = !state.isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    )
                )

                AppTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    enabled = !state.isLoading,
                    visualTransformation =
                    if (showPassword) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    trailing = {
                        TextButton(onClick = { showPassword = !showPassword }) {
                            Text(if (showPassword) "Hide" else "Show")
                        }
                    }
                )

                if (state.error.isNotBlank()) {
                    Text(
                        text = state.error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                PrimaryButton(
                    text = "Log in",
                    onClick = { viewModel.login(email, password) },
                    loading = state.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureLine("Create the daily visit code for families")
                FeatureLine("Handle admission enquiries and residents")
                FeatureLine("Respond to inspector findings")
            }

            Spacer(
                Modifier
                    .navigationBarsPadding()
                    .height(8.dp)
            )
        }
    }
}