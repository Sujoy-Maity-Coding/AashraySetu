package com.sujoy.aashraysetu.Presentation.Screens.Auth

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sujoy.aashraysetu.Domain.model.FamilyUser
import com.sujoy.aashraysetu.Presentation.ViewModel.AuthViewModel
import com.sujoy.aashraysetu.ui.components.AppCard
import com.sujoy.aashraysetu.ui.components.AppLogo
import com.sujoy.aashraysetu.ui.components.AppTextField
import com.sujoy.aashraysetu.ui.components.HeroHeader
import com.sujoy.aashraysetu.ui.components.PrimaryButton

@Composable
fun AuthScreen(
    onLoginSuccess: (FamilyUser) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val sendState by viewModel.sendOtpState.collectAsState()
    val verifyState by viewModel.verifyOtpState.collectAsState()

    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var otp by rememberSaveable { mutableStateOf("") }
    var verificationId by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(sendState.isSuccess, sendState.verificationId) {
        if (sendState.isSuccess && sendState.verificationId.isNotBlank()) {
            verificationId = sendState.verificationId
        }
    }

    LaunchedEffect(verifyState.isSuccess) {
        if (verifyState.isSuccess && verifyState.user != null) {
            onLoginSuccess(verifyState.user!!)
        }
    }

    val otpStep = verificationId.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        HeroHeader(
            title = "Aashray Setu",
            subtitle = "A trusted bridge between families and care homes.",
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
                    text = if (otpStep) "Enter the OTP" else "Log in with your mobile number",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = if (otpStep) {
                        "We sent a 6-digit code to +91 $phoneNumber."
                    } else {
                        "We will send a 6-digit OTP by SMS."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AppTextField(
                    value = phoneNumber,
                    onValueChange = { input ->
                        phoneNumber = input.filter { it.isDigit() }.take(10)
                    },
                    label = "Mobile number",
                    prefix = "+91 ",
                    enabled = !otpStep,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    )
                )

                AnimatedVisibility(visible = otpStep) {
                    AppTextField(
                        value = otp,
                        onValueChange = { input ->
                            otp = input.filter { it.isDigit() }.take(6)
                        },
                        label = "Enter OTP",
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword
                        )
                    )
                }

                val errorMessage = when {
                    verifyState.error.isNotBlank() -> verifyState.error
                    sendState.error.isNotBlank() -> sendState.error
                    else -> ""
                }

                if (errorMessage.isNotBlank()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                PrimaryButton(
                    text = if (otpStep) "Verify OTP" else "Send OTP",
                    loading = sendState.isLoading || verifyState.isLoading,
                    enabled = if (!otpStep) {
                        phoneNumber.length == 10 && activity != null
                    } else {
                        otp.length == 6
                    },
                    onClick = {
                        if (!otpStep) {
                            if (activity != null && phoneNumber.length == 10) {
                                viewModel.resetSendOtpState()
                                viewModel.sendOtp(
                                    activity = activity,
                                    phoneNumber = "+91$phoneNumber"
                                )
                            }
                        } else if (otp.length == 6) {
                            viewModel.resetVerifyOtpState()
                            viewModel.verifyOtp(
                                verificationId = verificationId,
                                otp = otp
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (otpStep) {
                    TextButton(
                        onClick = {
                            verificationId = ""
                            otp = ""
                            viewModel.resetSendOtpState()
                            viewModel.resetVerifyOtpState()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Change phone number")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureLine("Every home is inspected every week")
                FeatureLine("Visit any day. No booking needed")
                FeatureLine("Trust Scores you can rely on")
            }

            Spacer(
                Modifier
                    .navigationBarsPadding()
                    .height(24.dp)
            )
        }
    }
}

@Composable
private fun FeatureLine(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}