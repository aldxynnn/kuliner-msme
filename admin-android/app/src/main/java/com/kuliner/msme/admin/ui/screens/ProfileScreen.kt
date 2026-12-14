package com.kuliner.msme.admin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kuliner.msme.admin.data.api.TokenManager
import com.kuliner.msme.admin.data.model.User
import com.kuliner.msme.admin.ui.components.*
import com.kuliner.msme.admin.ui.theme.*
import com.kuliner.msme.admin.ui.util.friendlyUserName
import com.kuliner.msme.admin.ui.viewmodel.PosViewModelFactory
import com.kuliner.msme.admin.ui.viewmodel.SessionViewModel

@Composable
fun ProfileScreen(
    user: User?,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val sessionViewModel: SessionViewModel = viewModel(
        factory = remember(context) { PosViewModelFactory(context) }
    )
    val sessionState by sessionViewModel.uiState.collectAsState()
    val profile = user ?: sessionState.currentUser
    val isLoading = user == null && sessionState.isLoadingProfile
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(user) {
        if (user == null && sessionState.currentUser == null) {
            sessionViewModel.loadCurrentUser()
        }
    }

    val displayName = friendlyUserName(profile?.name)
    val displayEmail = profile?.email?.takeIf { it.isNotBlank() }
        ?: tokenManager.getUserEmail()
        ?: "Belum tersedia"
    val roleLabel = when (profile?.role?.uppercase()) {
        "ADMIN" -> "Admin / Pemilik"
        "CASHIER" -> "Kasir"
        else -> "Kasir"
    }
    val sessionStatus = if (tokenManager.getToken().isNullOrBlank()) "Tidak aktif" else "Shift aktif"
    val initial = displayName.trim().firstOrNull()?.uppercase() ?: "A"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Nasi100)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Bright Paper Shift Identity Card
        AromaCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = PlateWhite,
            borderColor = Nasi200,
            cornerRadius = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AromaBrandMark(variant = BrandVariant.LIGHT, size = 24.dp)
                        Text(
                            text = "OPERATOR SHIFT",
                            style = AromaType.overline,
                            color = Arang500
                        )
                    }
                    AromaTag(
                        label = sessionStatus.uppercase(),
                        backgroundColor = Daun100,
                        textColor = Daun700,
                        borderColor = Daun200
                    )
                }

                Spacer(Modifier.height(18.dp))

                Surface(
                    modifier = Modifier.size(68.dp),
                    shape = CircleShape,
                    color = Sambal50,
                    border = BorderStroke(1.5.dp, Sambal200)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initial,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp,
                            color = Sambal600
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Arang900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = displayEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = Arang500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = Sambal600,
                trackColor = Nasi200
            )
        }

        AromaSectionHeader(
            overline = "KREDENSIAL",
            title = "Informasi akun"
        )

        AromaCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = PlateWhite,
            borderColor = Nasi200,
            cornerRadius = 16.dp
        ) {
            Column {
                AccountInfoRow(
                    icon = Icons.Outlined.Email,
                    label = "Email",
                    value = displayEmail
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = Nasi200
                )
                AccountInfoRow(
                    icon = Icons.Outlined.Badge,
                    label = "Peran",
                    value = roleLabel
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = Nasi200
                )
                AccountInfoRow(
                    icon = Icons.Outlined.VerifiedUser,
                    label = "Status sesi",
                    value = sessionStatus,
                    valueColor = if (sessionStatus == "Shift aktif") Daun600 else Arang500
                )
            }
        }

        OutlinedButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(AromaDimens.PrimaryCtaHeight),
            shape = AromaShapes.Pill,
            border = BorderStroke(1.dp, Cabai200),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Cabai100,
                contentColor = Cabai800
            )
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Keluar dari shift",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(8.dp))
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = PlateWhite,
            shape = AromaShapes.Panel,
            title = {
                Text(
                    text = "Keluar dari shift?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Arang900
                )
            },
            text = {
                Text(
                    text = "Pastikan semua transaksi kasir sudah tersimpan. Anda perlu masuk kembali untuk membuka terminal POS.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Arang700
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    shape = AromaShapes.Pill,
                    colors = ButtonDefaults.buttonColors(containerColor = Cabai800, contentColor = PlateWhite)
                ) {
                    Text("Keluar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", fontWeight = FontWeight.Bold, color = Arang700)
                }
            }
        )
    }
}

@Composable
private fun AccountInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = Arang900
) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = CircleShape,
            color = Nasi50,
            border = BorderStroke(1.dp, Nasi200)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Arang700,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Arang500
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
