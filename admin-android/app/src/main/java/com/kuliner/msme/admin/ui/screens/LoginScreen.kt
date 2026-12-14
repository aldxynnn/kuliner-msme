package com.kuliner.msme.admin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kuliner.msme.admin.BuildConfig
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import com.kuliner.msme.admin.ui.viewmodel.PosViewModelFactory
import com.kuliner.msme.admin.ui.viewmodel.SessionViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val sessionViewModel: SessionViewModel = viewModel(
        factory = remember(context) { PosViewModelFactory(context) }
    )
    val uiState by sessionViewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    var email by remember { mutableStateOf(if (BuildConfig.DEBUG) "admin@kuliner.com" else "") }
    var password by remember { mutableStateOf(if (BuildConfig.DEBUG) "admin123" else "") }
    var passwordVisible by remember { mutableStateOf(false) }

    val isLoading = uiState.isLoggingIn
    val errorMessage = uiState.loginError

    fun handleLogin() {
        keyboard?.hide()
        focusManager.clearFocus()
        sessionViewModel.login(email, password, onLoginSuccess)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Nasi100)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Bright Editorial Brand Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AromaBrandMark(variant = BrandVariant.LIGHT, size = 62.dp)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Aroma",
                    style = AromaBrandSerifStyle,
                    fontSize = 38.sp,
                    color = Arang900
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "AYAM GORENG LENGKUAS · POS",
                    style = AromaType.overline,
                    color = Arang500,
                    textAlign = TextAlign.Center
                )
            }

            // Crisp White Paper Sign-In Sheet
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp),
                shape = AromaShapes.Panel,
                color = PlateWhite,
                border = BorderStroke(1.dp, Nasi200)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 26.dp)
                ) {
                    Text(
                        text = "MASUK SHIFT",
                        style = AromaType.overline,
                        color = Sambal600
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Buka terminal kasir",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Arang900
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Gunakan akun kasir atau pemilik untuk mengelola pesanan dapur dan pembayaran.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Arang500,
                        lineHeight = 18.sp
                    )

                    Spacer(Modifier.height(22.dp))

                    Text(
                        text = "Email",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Arang900
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            sessionViewModel.clearLoginError()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 54.dp),
                        placeholder = {
                            Text("kasir@aroma.id", style = MaterialTheme.typography.bodyMedium, color = Arang400)
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        singleLine = true,
                        shape = AromaShapes.Ticket,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        colors = aromaTextFieldColors()
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Kata sandi",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Arang900
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            sessionViewModel.clearLoginError()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 54.dp),
                        placeholder = {
                            Text("Masukkan kata sandi", style = MaterialTheme.typography.bodyMedium, color = Arang400)
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (passwordVisible) "Sembunyikan sandi" else "Tampilkan sandi",
                                    tint = Arang500,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        shape = AromaShapes.Ticket,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { handleLogin() }),
                        colors = aromaTextFieldColors()
                    )

                    if (errorMessage != null) {
                        Spacer(Modifier.height(16.dp))
                        AromaFeedbackBanner(message = errorMessage, isError = true)
                    }

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = { handleLogin() },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(AromaDimens.PrimaryCtaHeight),
                        shape = AromaShapes.Pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Sambal600,
                            contentColor = PlateWhite,
                            disabledContainerColor = Sambal600.copy(alpha = 0.5f)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = PlateWhite,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Mulai shift",
                                fontFamily = PlusJakartaFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Location Footnote
            Text(
                text = "RUKO PURI CEMPAKA · KOTA SERANG, BANTEN",
                style = AromaType.overline,
                color = Arang400,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 24.dp)
            )
        }
    }
}
