package com.aistudio.santrirank.mcdfbx.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import com.aistudio.santrirank.mcdfbx.ui.theme.CampeaoColors

/**
 * Modal minimalista de confirmação de PIN ADM para ações críticas:
 * ajuste de pontos, remoção de funcionário, alteração de meta semanal, exportação.
 */
@Composable
fun ManagerPinDialog(
    onPinConfirmed: () -> Unit,
    onDismiss: () -> Unit,
    pin: String = "",
    error: String? = null
) {
    var pinLocal by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable { /* clique fora não fecha por design de segurança */ },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.width(280.dp).padding(16.dp),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = CampeaoColors.card)
        ) {
            Text(
                text = stringResource(R.string.pin_title),
                style = MaterialTheme.typography.titleMedium,
                color = CampeaoColors.ink
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = pinLocal,
                onValueChange = { pinLocal = it },
                label = { Text(stringResource(R.string.pin_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.foundation.text.KeyboardType.NumberPassword
                ),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedIndicatorColor = CampeaoColors.greenDark,
                    unfocusedIndicatorColor = CampeaoColors.line
                )
            )

            if (error != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = error, style = MaterialTheme.typography.bodySmall, color = CampeaoColors.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { onDismiss() },
                    colors = TextButtonDefaults.textButtonColors(containerColor = CampeaoColors.transparent)
                ) {
                    Text(text = stringResource(R.string.team_cancel), color = CampeaoColors.muted)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (pinLocal.length >= 4) onPinConfirmed() else pinLocal = ""
                    },
                    enabled = pinLocal.length >= 4,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampeaoColors.greenDark,
                        contentColor = Color.White
                    ),
                    shape = RoundedShape(8.dp)
                ) {
                    Text(text = "Confirmar", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
