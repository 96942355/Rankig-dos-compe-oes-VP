package com.aistudio.santrirank.mcdfbx.ui.auth

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.model.UsuarioRole
import com.aistudio.santrirank.mcdfbx.security.AuthSession
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import dagger.hilt.android.HiltViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val viewModel: SantriRankViewModel
) {
    fun login(username: String, password: String) = viewModel.login(username, password)
    val isAuthenticated: StateFlow<Boolean> = viewModel.isAuthenticated
    val error: StateFlow<String?> = viewModel.error
    val currentRole: StateFlow<UsuarioRole?> = viewModel.currentRole
}

/**
 * LoginScreen com identidade da Madeireira Campeão da Construção (Brasília-DF),
 * seletor entre Operador e Administrador (ADM), campos de matrícula/código e senha,
 * feedback discreto de tentativas restantes e botão principal verde.
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    var matricula by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UsuarioRole.OPERADOR) }
    var senhaVisible by remember { mutableStateOf(false) }
    val error by viewModel.error.collectAsStateWithLifecycle()
    val isLoggingIn by viewModel.viewModel.isAuthenticated.collectAsStateWithLifecycle().value

    LaunchedEffect(error) {
        if (error != null) {
            // feedback discreto via Snackbar é tratado pelo Scaffold do MainActivity
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CampeaoColors.surface)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Emblema geométrico da madeireira
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(CampeaoColors.greenDark)
                .clip(RoundedShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("MC", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.titleLarge,
            color = CampeaoColors.ink
        )
        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = CampeaoColors.muted
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Seletor de perfil (Operador / ADM)
        SegmentedButton(
            selected = role,
            onValueChange = { role = it },
            modifier = Modifier.width(320.dp)
        ) {
            SegmentedButtonOption(
                value = UsuarioRole.OPERADOR,
                icon = { Icon(Icons.Default.Person, contentDescription = null) },
                label = { Text(stringResource(R.string.login_role_operator)) }
            )
            SegmentedButtonOption(
                value = UsuarioRole.ADMIN,
                icon = { Icon(Icons.Default.Lock, contentDescription = null) },
                label = { Text(stringResource(R.string.login_role_admin)) }
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        // Campo matrícula
        OutlinedTextField(
            value = matricula,
            onValueChange = { matricula = it },
            label = { Text(stringResource(R.string.login_field_matricula_hint)) },
            singleLine = true,
            modifier = Modifier.width(320.dp),
            leadingIcon = { Icon(Icons.Default.PersonOutline, contentDescription = null) },
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedIndicatorColor = CampeaoColors.greenDark,
                unfocusedIndicatorColor = CampeaoColors.line
            )
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Campo senha
        OutlinedTextField(
            value = senha,
            onValueChange = { senha = it },
            label = { Text(stringResource(R.string.login_field_password_hint)) },
            singleLine = true,
            modifier = Modifier.width(320.dp),
            leadingIcon = { Icon(Icons.Default.LockOutline, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { senhaVisible = !senhaVisible }) {
                    Icon(
                        imageVector = if (senhaVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null
                    )
                }
            },
            visualTransformation = if (senhaVisible) VisualTransformation.None else PasswordVisualTransformation(),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedIndicatorColor = CampeaoColors.greenDark,
                unfocusedIndicatorColor = CampeaoColors.line
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = CampeaoColors.error
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Botão principal verde
        Button(
            onClick = {
                viewModel.login(matricula, senha)
            },
            enabled = matricula.isNotBlank() && senha.isNotBlank(),
            modifier = Modifier.width(320.dp).height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CampeaoColors.greenDark,
                contentColor = Color.White
            ),
            shape = RoundedShape(12.dp)
        ) {
            Text(text = stringResource(R.string.login_button_entrar), style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Exibe role selecionado como dica
        Text(
            text = "Acesso: ${if (role == UsuarioRole.ADMIN) "Administrador" else "Operador"}",
            style = MaterialTheme.typography.labelSmall,
            color = CampeaoColors.muted
        )
    }
}

/** Feedback de erro discreto via Snackbar (exibido pelo Scaffold principal). */
@Composable
fun LoginErrorSnackbar(error: String?, onDismiss: () -> Unit) {
    if (error != null) {
        Snackbar(
            modifier = Modifier.fillMaxWidth(),
            message = { Text(text = error, color = Color.White) },
            action = { TextButton(onClick = onDismiss) { Text("OK") } },
            dismiss = { onDismiss() },
            backgroundColor = CampeaoColors.error,
            duration = SnackbarDuration.Long
        )
    }
}

/**
 * Tela de troca obrigatória de senha no primeiro acesso.
 * Quando o ADM cadastra um funcionário com senha inicial, o próprio operador
 * deve criar sua senha pessoal antes de acessar o dashboard.
 */
@Composable
fun PrimeiroAcessoScreen(
    username: String,
    onConcluido: () -> Unit,
    viewModel: SantriRankViewModel = hiltViewModel()
) {
    var novaSenha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var senhaVisivel by remember { mutableStateOf(false) }
    var confirmarVisivel by remember { mutableStateOf(false) }
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CampeaoColors.surface)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.width(320.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(CampeaoColors.greenDark)
                    .clip(RoundedShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Primeiro Acesso",
                style = MaterialTheme.typography.titleLarge,
                color = CampeaoColors.ink
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Crie sua senha pessoal para ${username}",
                style = MaterialTheme.typography.bodyMedium,
                color = CampeaoColors.muted,
                textAlign = androidx.compose.ui.text.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = novaSenha,
                onValueChange = { novaSenha = it },
                label = { Text("Nova senha") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (senhaVisivel) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                        Icon(
                            imageVector = if (senhaVisivel) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null
                        )
                    }
                },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedIndicatorColor = CampeaoColors.greenDark,
                    unfocusedIndicatorColor = CampeaoColors.line
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmarSenha,
                onValueChange = { confirmarSenha = it },
                label = { Text("Confirmar senha") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (confirmarVisivel) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { confirmarVisivel = !confirmarVisivel }) {
                        Icon(
                            imageVector = if (confirmarVisivel) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null
                        )
                    }
                },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedIndicatorColor = CampeaoColors.greenDark,
                    unfocusedIndicatorColor = CampeaoColors.line
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (error != null) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = CampeaoColors.error
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    if (novaSenha != confirmarSenha) {
                        viewModel.error.value = "As senhas não coincidem"
                    } else if (novaSenha.length < 4) {
                        viewModel.error.value = "Senha muito curta (mínimo 4 caracteres)"
                    } else {
                        viewModel.trocarSenhaPrimeiroAcesso(username, novaSenha)
                    }
                },
                enabled = loading.not && novaSenha.isNotBlank() && novaSenha == confirmarSenha && novaSenha.length >= 4,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampeaoColors.greenDark,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Text(text = "Criar Minha Senha", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = {
                    // Pula a criação (não recomendado, mas permite avançar)
                    viewModel.concluirPrimeiroAcesso(username)
                    onConcluido()
                },
                colors = TextButtonDefaults.textButtonColors(containerColor = CampeaoColors.transparent)
            ) {
                Text(text = "Fazer depois", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
            }
        }
    }
}
