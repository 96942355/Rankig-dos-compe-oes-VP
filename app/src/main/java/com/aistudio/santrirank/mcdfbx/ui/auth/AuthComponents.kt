package com.aistudio.santrirank.mcdfbx.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriColors
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriDimensions
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriTextStyles
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriRankTheme
import com.aistudio.santrirank.mcdfbx.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginCard(
    isAdmin: Boolean,
    onAdminToggle: () -> Unit,
    onLoginClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var loginId by mutableStateOf("")
    var password by mutableStateOf("")
    var showPassword by mutableStateOf(false)
    
    val idHint = if (isAdmin) stringResource(R.string.login_id_placeholder_admin) else stringResource(R.string.login_id_placeholder_operator)
    val idLabel = if (isAdmin) stringResource(R.string.login_id_hint_admin) else stringResource(R.string.login_id_hint_operator)
    val loginButtonText = if (isAdmin) stringResource(R.string.login_button_admin) else stringResource(R.string.login_button_operator)
    val footerText = if (isAdmin) stringResource(R.string.login_footer_admin) else stringResource(R.string.login_footer_operator)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.surface,
            contentColor = SantriRankTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXXL),
        border = androidx.compose.foundation.BorderStroke(1.dp, SantriRankTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(SantriDimensions.CardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.MediumSpacing)
        ) {
            // Profile selector
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.login_profile_label),
                    style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                ProfileToggleButton(
                    label = stringResource(R.string.login_profile_operator),
                    selected = !isAdmin,
                    onClick = onAdminToggle,
                    modifier = Modifier.weight(1f)
                )
                ProfileToggleButton(
                    label = stringResource(R.string.login_profile_admin),
                    selected = isAdmin,
                    onClick = onAdminToggle,
                    modifier = Modifier.weight(1f)
                )
                }
            }
            
            // Login ID field
            OutlinedTextFieldCustom(
                label = idLabel,
                placeholder = idHint,
                value = loginId,
                onValueChange = { loginId = it },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = SantriRankTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Password field
            OutlinedTextFieldCustom(
                label = stringResource(R.string.login_password_label),
                placeholder = stringResource(R.string.login_password_placeholder),
                value = password,
                onValueChange = { password = it },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = SantriRankTheme.colorScheme.onSurfaceVariant) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (showPassword) "Ocultar senha" else "Mostrar senha",
                            tint = SantriRankTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                isPassword = !showPassword,
                modifier = Modifier.fillMaxWidth()
            )
            
            // Login button
            Button(
                onClick = { onLoginClick(loginId, password) },
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = SantriRankTheme.colorScheme.primary,
                    contentColor = SantriRankTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL)
            ) {
                Text(
                    text = loginButtonText,
                    style = SantriTextStyles.LabelLarge,
                    textAlign = TextAlign.Center
                )
            }
            
            Text(
                text = footerText,
                style = SantriTextStyles.Caption.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ProfileToggleButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
            containerColor = if (selected) SantriRankTheme.colorScheme.primary else Color.Transparent,
            contentColor = if (selected) SantriRankTheme.colorScheme.onPrimary else SantriRankTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusLarge)
    ) {
        Text(text = label, style = SantriTextStyles.LabelMedium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}

@Composable
fun OutlinedTextFieldCustom(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    leadingIcon: @Composable () -> Unit,
    trailingIcon: @Composable (() -> Unit)? = null,
    isPassword: Boolean = false,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, style = SantriTextStyles.LabelSmall) },
        placeholder = { Text(text = placeholder, style = SantriTextStyles.BodyMedium) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = true,
        isError = false,
        modifier = modifier,
        colors = androidx.compose.material3.TextFieldDefaults.colors(
            focusedContainerColor = SantriRankTheme.colorScheme.surface,
            unfocusedContainerColor = SantriRankTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            focusedIndicatorColor = SantriRankTheme.colorScheme.primary,
            unfocusedIndicatorColor = SantriRankTheme.colorScheme.outline,
            cursorColor = SantriRankTheme.colorScheme.primary
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL),
        visualTransformation = if (isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None
    )
}

@Composable
fun CompanyIdentityCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.campeaoGreenSoft,
            contentColor = SantriRankTheme.colorScheme.campeaoGreenDark
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXXL),
        border = androidx.compose.foundation.BorderStroke(1.dp, SantriRankTheme.colorScheme.campeaoGreen.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(SantriDimensions.CardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.SmallSpacing)
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Construction,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = SantriRankTheme.colorScheme.campeaoGreenDark
                )
            }
            
            Text(
                text = stringResource(R.string.company_subtitle),
                style = SantriTextStyles.LabelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.1.sp
                ),
                textAlign = TextAlign.Center
            )
            
            Text(
                text = stringResource(R.string.login_title),
                style = SantriTextStyles.TitleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )
            
            Text(
                text = stringResource(R.string.login_location),
                style = SantriTextStyles.BodySmall.copy(color = SantriRankTheme.colorScheme.campeaoMuted)
            )
        }
    }
}