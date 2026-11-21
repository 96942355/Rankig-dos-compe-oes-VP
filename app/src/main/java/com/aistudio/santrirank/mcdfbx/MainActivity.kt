package com.aistudio.santrirank.mcdfbx

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.aistudio.santrirank.mcdfbx.model.UsuarioRole
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.auth.AuthComponents.LoginScreen
import com.aistudio.santrirank.mcdfbx.ui.auth.AuthComponents.PrimeiroAcessoScreen
import com.aistudio.santrirank.mcdfbx.ui.auth.LoginViewModel
import com.aistudio.santrirank.mcdfbx.ui.screens.*
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriRankTheme
import com.aistudio.santrirank.mcdfbx.ui.theme.CampeaoColors
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SantriRankTheme {
                MainNavHost()
            }
        }
    }
}

/**
 * Ponto de entrada com navegação inferior moderna, proteção de rotas
 * (Relatórios exclusivo ADM) e FLAG_SECURE dinâmico em telas gerenciais.
 */
@Composable
fun MainNavHost() {
    val viewModel: SantriRankViewModel = hiltViewModel()
    val loginViewModel: LoginViewModel = hiltViewModel()

    val isAuthenticated by viewModel.isAuthenticated.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val sessionExpired by viewModel.sessionExpired.collectAsStateWithLifecycle()
    val primeiroAcesso by viewModel.primeiroAcesso.collectAsStateWithLifecycle()

    var selectedIndex by remember { mutableIntStateOf(0) }
    var mostrarLogin by remember { mutableStateOf(!isAuthenticated) }
    var usuarioLogado by remember { mutableStateOf<String?>(null) }

    // FLAG_SECURE dinâmico: impede screenshots enquanto Relatório ou gestão ADM estão ativas
    val contexto = LocalContext.current
    var telaSensível by remember { mutableStateOf(false) }
    LaunchedEffect(currentRole, selectedIndex) {
        val sensível = currentRole == UsuarioRole.ADMIN && selectedIndex == 3
        if (sensível != telaSensível) {
            telaSensível = sensível
            val window = contexto.window
            if (sensível) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }

    // Sessão expirada -> volta para login
    if (sessionExpired) {
        mostrarLogin = true
    }

    if (mostrarLogin || !isAuthenticated) {
        LoginScreen(
            onLoginSuccess = {
                viewModel.refreshSession()
                mostrarLogin = false
                usuarioLogado = viewModel.currentUser.value
            },
            viewModel = loginViewModel
        )
        return
    }

    // Primeiro acesso obrigatório: troca de senha pessoal antes do dashboard
    if (primeiroAcesso && usuarioLogado != null) {
        PrimeiroAcessoScreen(
            username = usuarioLogado!!,
            onConcluido = {
                // Após concluir (ou pular), libera o dashboard
                primeiroAcesso // estado já gerenciado pelo ViewModel
            }
        )
        return
    }

    // Navegação inferior
    val itens = if (currentRole == UsuarioRole.ADMIN) {
        listOf(
            NavItem(0, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_ranking), Icons.Default.BarChart),
            NavItem(1, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_scanner), Icons.Default.CameraAlt),
            NavItem(2, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_team), Icons.Default.People),
            NavItem(3, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_report), Icons.Default.Description)
        )
    } else {
        listOf(
            NavItem(0, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_ranking), Icons.Default.BarChart),
            NavItem(1, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_scanner), Icons.Default.CameraAlt),
            NavItem(2, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_team), Icons.Default.People)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (selectedIndex) {
            0 -> RankingScreen(onLogout = { viewModel.logout() }, viewModel = viewModel)
            1 -> ScanScreen(onLogout = { viewModel.logout() }, viewModel = viewModel)
            2 -> TeamAndNotesScreen(onLogout = { viewModel.logout() }, viewModel = viewModel)
            3 -> ReportScreen(onLogout = { viewModel.logout() }, viewModel = viewModel)
        }

        BottomNavigation(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .background(CampeaoColors.card, shape = RoundedShape(20.dp))
                .border(BorderStroke(1.dp, CampeaoColors.line), RoundedShape(20.dp)),
            backgroundColor = Color.Transparent
        ) {
            itens.forEach { item ->
                BottomNavigationItem(
                    icon = { Icon(imageVector = item.icon, contentDescription = null, tint = if (selectedIndex == item.id) CampeaoColors.greenDark else CampeaoColors.muted) },
                    label = { Text(text = item.label, style = MaterialTheme.typography.labelSmall, color = if (selectedIndex == item.id) CampeaoColors.greenDark else CampeaoColors.muted) },
                    selected = selectedIndex == item.id,
                    onClick = {
                        selectedIndex = item.id
                        viewModel.touchSession()
                    },
                    colors = BottomNavigationDefaults.colors(
                        unselectedItemColor = CampeaoColors.muted,
                        containerColor = if (selectedIndex == item.id) CampeaoColors.activeCapsule else Color.Transparent
                    )
                )
            }
        }
    }
}

private data class NavItem(
    val id: Int,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
