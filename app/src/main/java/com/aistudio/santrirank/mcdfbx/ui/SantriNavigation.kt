package com.aistudio.santrirank.mcdfbx.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aistudio.santrirank.mcdfbx.data.SantriRepository
import com.aistudio.santrirank.mcdfbx.ui.screens.LoginScreen
import com.aistudio.santrirank.mcdfbx.ui.screens.ProfileModal
import com.aistudio.santrirank.mcdfbx.ui.screens.RankingScreen
import com.aistudio.santrirank.mcdfbx.ui.screens.ScanScreen
import com.aistudio.santrirank.mcdfbx.ui.screens.TeamAndNotesScreen
import com.aistudio.santrirank.mcdfbx.ui.screens.ReportScreen
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriTab
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriRankTheme
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriTextStyles
import com.aistudio.santrirank.mcdfbx.ui.theme.campeaoGreenDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import javax.inject.Inject

@Composable
fun SantriNavHost(
    repository: SantriRepository,
    viewModel: SantriRankViewModel,
    startDestination: String = "login"
) {
    val navController = rememberNavController()
    var showProfileModal by mutableStateOf(false)
    var selectedProfileId by mutableStateOf<String?>(null)

    androidx.navigation.compose.NavHost(navController, startDestination) {
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { isAdmin ->
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            MainNavHost(
                repository = repository,
                viewModel = viewModel,
                onProfileClick = { id ->
                    selectedProfileId = id
                    showProfileModal = true
                },
                onShowProfileModal = { showProfileModal = true }
            )
        }
    }

    if (showProfileModal) {
        ProfileModal(
            viewModel = viewModel,
            onDismiss = { showProfileModal = false }
        )
    }
}

@Composable
fun MainNavHost(
    repository: SantriRepository,
    viewModel: SantriRankViewModel,
    onProfileClick: (String) -> Unit,
    onShowProfileModal: () -> Unit
) {
    val navController = rememberNavController()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()

    androidx.navigation.compose.NavHost(navController, "ranking") {
        composable("ranking") {
            RankingScreen(
                viewModel = viewModel,
                onProfileClick = onProfileClick
            )
        }
        composable("scanner") {
            ScanScreen(
                viewModel = viewModel,
                onEmployeeSelect = { /* navigate to employee picker */ }
            )
        }
        composable("equipe") {
            TeamAndNotesScreen(
                viewModel = viewModel,
                onProfileClick = onProfileClick
            )
        }
        composable("relatorio") {
            ReportScreen(viewModel = viewModel)
        }
    }

    // Bottom Navigation
    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = SantriRankTheme.colorScheme.surface.copy(alpha = 0.95f),
        contentColor = SantriRankTheme.colorScheme.onSurface
    ) {
        val tabs = mutableListOf(
            SantriTab.RANKING,
            SantriTab.ESCANEAR,
            SantriTab.EQUIPE
        )
        if (isAdmin) tabs.add(SantriTab.RELATORIO)

        tabs.forEach { tab ->
            val selected = selectedTab == tab
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = if (selected) SantriRankTheme.colorScheme.campeaoGreenDark else SantriRankTheme.colorScheme.onSurfaceVariant
                    )
                },
                label = {
                    Text(
                        text = when (tab) {
                            SantriTab.RANKING -> "Ranking"
                            SantriTab.ESCANEAR -> "Escanear"
                            SantriTab.EQUIPE -> "Equipe"
                            SantriTab.RELATORIO -> "Relatório"
                        },
                        style = SantriTextStyles.LabelSmall
                    )
                },
                selected = selected,
                onClick = {
                    viewModel.setSelectedTab(tab)
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                alwaysShowLabel = true
            )
        }
    }
}