package com.aistudio.santrirank.mcdfbx

import android.os.Bundle
import android.app.Activity
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.santrirank.mcdfbx.model.UsuarioRole
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.santriViewModelFactory
import com.aistudio.santrirank.mcdfbx.ui.auth.LoginScreen
import com.aistudio.santrirank.mcdfbx.ui.auth.PrimeiroAcessoScreen
import com.aistudio.santrirank.mcdfbx.ui.screens.*
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriRankTheme
import com.aistudio.santrirank.mcdfbx.ui.theme.CampeaoColors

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
    val contexto = LocalContext.current
    val factory = contexto.santriViewModelFactory()
    val viewModel: SantriRankViewModel = viewModel(factory = factory)

    val isAuthenticated by viewModel.isAuthenticated.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val sessionExpired by viewModel.sessionExpired.collectAsStateWithLifecycle()
    val primeiroAcesso by viewModel.primeiroAcesso.collectAsStateWithLifecycle()

    var selectedIndex by remember { mutableIntStateOf(0) }
    var mostrarLogin by remember { mutableStateOf(!isAuthenticated) }
    var usuarioLogado by remember { mutableStateOf<String?>(null) }

    // FLAG_SECURE dinâmico: impede screenshots enquanto Relatório ou gestão ADM estão ativas
    var telaSensível by remember { mutableStateOf(false) }
    LaunchedEffect(currentRole, selectedIndex) {
        val sensível = currentRole == UsuarioRole.ADMIN && selectedIndex == 3
        if (sensível != telaSensível) {
            telaSensível = sensível
            val window = (contexto as Activity).window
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
            viewModel = viewModel
        )
        return
    }

    // Primeiro acesso obrigatório: troca de senha pessoal antes do dashboard
    if (primeiroAcesso && usuarioLogado != null) {
        PrimeiroAcessoScreen(
            username = usuarioLogado!!,
            onConcluido = {
                usuarioLogado = null
            },
            viewModel = viewModel
        )
        return
    }

    // Navegação inferior
    val itens = if (currentRole == UsuarioRole.ADMIN) {
        listOf(
            NavItem(0, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_ranking), Icons.Filled.BarChart),
            NavItem(1, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_scanner), Icons.Filled.CameraAlt),
            NavItem(2, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_team), Icons.Filled.People),
            NavItem(3, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_report), Icons.Filled.Description)
        )
    } else {
        listOf(
            NavItem(0, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_ranking), Icons.Filled.BarChart),
            NavItem(1, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_scanner), Icons.Filled.CameraAlt),
            NavItem(2, stringResource(com.aistudio.santrirank.mcdfbx.R.string.nav_team), Icons.Filled.People)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (selectedIndex) {
            0 -> RankingScreen(onLogout = { viewModel.logout() }, viewModel = viewModel)
            1 -> ScanScreen(onLogout = { viewModel.logout() }, viewModel = viewModel)
            2 -> TeamAndNotesScreen(onLogout = { viewModel.logout() }, viewModel = viewModel)
            3 -> ReportScreen(onLogout = { viewModel.logout() }, viewModel = viewModel)
        }

        NavigationBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .background(CampeaoColors.card, shape = AbsoluteRoundedCornerShape(20.dp))
                .border(BorderStroke(1.dp, CampeaoColors.line), AbsoluteRoundedCornerShape(20.dp)),
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            itens.forEach { item ->
                NavigationBarItem(
                    icon = { Icon(imageVector = item.icon, contentDescription = null, tint = if (selectedIndex == item.id) CampeaoColors.greenDark else CampeaoColors.muted) },
                    label = { Text(text = item.label, style = MaterialTheme.typography.labelSmall, color = if (selectedIndex == item.id) CampeaoColors.greenDark else CampeaoColors.muted) },
                    selected = selectedIndex == item.id,
                    onClick = {
                        selectedIndex = item.id
                        viewModel.touchSession()
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CampeaoColors.greenDark,
                        selectedTextColor = CampeaoColors.greenDark,
                        indicatorColor = CampeaoColors.activeCapsule,
                        unselectedIconColor = CampeaoColors.muted,
                        unselectedTextColor = CampeaoColors.muted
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
