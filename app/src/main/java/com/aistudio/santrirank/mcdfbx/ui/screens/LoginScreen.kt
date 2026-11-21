package com.aistudio.santrirank.mcdfbx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.auth.AuthComponents
import com.aistudio.santrirank.mcdfbx.ui.auth.LoginCard
import com.aistudio.santrirank.mcdfbx.ui.auth.CompanyIdentityCard
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriRankTheme
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriDimensions
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriTextStyles
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoginScreen(
    viewModel: SantriRankViewModel = viewModel(),
    onLoginSuccess: (Boolean) -> Unit
) {
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize().background(SantriRankTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.LargeSpacing)
        ) {
            // Company Identity Card
            CompanyIdentityCard(modifier = Modifier.padding(top = 48.dp))

            // Login Card
            LoginCard(
                isAdmin = isAdmin,
                onAdminToggle = { viewModel.switchToAdmin() },
                onLoginClick = { loginId, password ->
                    if (isAdmin) {
                        viewModel.authenticateColaborador(loginId, password, true)
                    } else {
                        viewModel.authenticateColaborador(loginId, password, false)
                    }
                }
            )

            // Error Message
            errorMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SantriDimensions.ScreenPadding)
                ) {
                    Text(
                        text = msg,
                        style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.error),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Toast
        toastMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SantriDimensions.ScreenPadding)
                    .align(Alignment.BottomCenter),
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 8.dp,
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = SantriRankTheme.colorScheme.onSurface,
                        contentColor = SantriRankTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(SantriDimensions.BorderRadiusLarge)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(8.dp)
                                .background(SantriRankTheme.colorScheme.campeaoGreen)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                        )
                        Text(text = msg, style = SantriTextStyles.LabelMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}