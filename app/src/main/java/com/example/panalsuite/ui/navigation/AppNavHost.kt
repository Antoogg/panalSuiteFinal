
package com.example.panalsuite.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.panalsuite.data.local.DatabaseProvider
import com.example.panalsuite.model.UserRole
import com.example.panalsuite.ui.CreateTicketScreen
import com.example.panalsuite.ui.EvidenceScreen
import com.example.panalsuite.ui.HomeScreen
import com.example.panalsuite.ui.LoginScreen
import com.example.panalsuite.ui.TicketDetailScreen
import com.example.panalsuite.viewmodel.IndicatorsViewModel
import com.example.panalsuite.viewmodel.LoginViewModel
import com.example.panalsuite.viewmodel.TicketUiState
import com.example.panalsuite.viewmodel.TicketViewModel

@Composable
fun AppNavHost(
    ticketViewModel: TicketViewModel,
    viewModelFactory: ViewModelProvider.Factory
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val currentUser by ticketViewModel.currentUser.collectAsState()
    val uiState by ticketViewModel.uiState.collectAsState()

    val tickets = (uiState as? TicketUiState.Success)?.tickets.orEmpty()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    LaunchedEffect(currentUser.email, route) {
        if (currentUser.email.isBlank() && route != null && route != Routes.LOGIN) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN,
        // Animaciones de transicion entre pantallas (deslizar + fundido)
        enterTransition = {
            slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth / 4 }) + fadeIn()
        },
        exitTransition = {
            slideOutHorizontally(targetOffsetX = { fullWidth -> -fullWidth / 4 }) + fadeOut()
        },
        popEnterTransition = {
            slideInHorizontally(initialOffsetX = { fullWidth -> -fullWidth / 4 }) + fadeIn()
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth / 4 }) + fadeOut()
        }
    ) {
        composable(Routes.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(factory = viewModelFactory)

            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = { user ->
                    ticketViewModel.setCurrentUser(user)

                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            val indicatorsViewModel: IndicatorsViewModel = viewModel(factory = viewModelFactory)

            HomeScreen(
                viewModel = ticketViewModel,
                indicatorsViewModel = indicatorsViewModel,
                onTicketClick = { ticketId ->
                    navController.navigate(
                        Routes.ticketDetail(ticketId)
                    )
                },
                onCreateTicketClick = {
                    navController.navigate(Routes.CREATE_TICKET)
                },
                onLogoutClick = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }

                    ticketViewModel.logout()
                }
            )
        }

        composable(Routes.CREATE_TICKET) {
            CreateTicketScreen(
                viewModel = ticketViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Routes.TICKET_DETAIL,
            arguments = listOf(
                navArgument("ticketId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val ticketId = backStackEntry.arguments
                ?.getString("ticketId")
                .orEmpty()

            val ticket = tickets.find {
                it.id == ticketId
            }

            val canViewTicket = ticket != null &&
                    (
                            currentUser.role != UserRole.APPLICANT ||
                                    (
                                            currentUser.email.isNotBlank() &&
                                                    ticket.applicantEmail.trim().equals(
                                                        currentUser.email.trim(),
                                                        ignoreCase = true
                                                    )
                                            )
                            )

            if (ticket != null && canViewTicket) {
                TicketDetailScreen(
                    ticket = ticket,
                    viewModel = ticketViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onAddEvidenceClick = {
                        navController.navigate(
                            Routes.evidence(ticketId)
                        )
                    }
                )
            } else {
                Text("Solicitud no encontrada o acceso no permitido")
            }
        }

        composable(
            route = Routes.EVIDENCE,
            arguments = listOf(
                navArgument("ticketId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val ticketId = backStackEntry.arguments
                ?.getString("ticketId")
                .orEmpty()

            val ticket = tickets.find {
                it.id == ticketId
            }

            val canViewEvidence = ticketViewModel.canAddEvidence() && ticket != null &&
                    (
                            currentUser.role != UserRole.APPLICANT ||
                                    (
                                            currentUser.email.isNotBlank() &&
                                                    ticket.applicantEmail.trim().equals(
                                                        currentUser.email.trim(),
                                                        ignoreCase = true
                                                    )
                                            )
                            )

            if (canViewEvidence) {
                EvidenceScreen(
                    ticketId = ticketId,
                    evidenceDao = DatabaseProvider
                        .getDatabase(context)
                        .evidenceDao(),
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                Text("Evidencias no disponibles o acceso no permitido")
            }
        }
    }
}
