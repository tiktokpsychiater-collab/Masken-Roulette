package com.maskenapp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.maskenapp2.auth.AuthManager
import com.maskenapp2.auth.AuthViewModel
import com.maskenapp2.feature.moderation.ModeratorPortalScreen
import com.maskenapp2.feature.tickets.TicketsCenterScreen
import com.maskenapp2.navigation.ModeratorPortalDestination
import com.maskenapp2.navigation.TicketsCenterDestination
import com.maskenapp2.security.SecurityBootstrap
import com.maskenapp2.ui.screens.DMListScreen
import com.maskenapp2.ui.screens.FeedScreen
import com.maskenapp2.ui.screens.HeuteSoMorgenSoScreen
import com.maskenapp2.ui.screens.LoginScreen
import com.maskenapp2.ui.screens.MaskenAlgorithmBibleScreen
import com.maskenapp2.ui.screens.MaskenArchivScreen
import com.maskenapp2.ui.screens.NeonAppBackground
import com.maskenapp2.ui.screens.ProfileScreen
import com.maskenapp2.ui.screens.UploadScreen
import com.maskenapp2.ui.screens.LiveStreamScreen
import com.maskenapp2.ui.theme.MaskenApp2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AuthManager.initialize(applicationContext)
        val hasRememberedSessionAtBoot = AuthManager.hasRememberedSession()
        SecurityBootstrap.initialize(applicationContext)

        setContent {
            MaskenApp2Theme {
                MaskenApp(bootHasRememberedSession = hasRememberedSessionAtBoot)
            }
        }
    }
}

private sealed class Screen(val route: String, val label: String) {
    data object Feed : Screen("main", "Feed")
    data object HeuteSoMorgenSo : Screen("heute_so_morgen_so", "Heute-so-morgen-so")
    data object LiveVerhoer : Screen("live_verhoer", "Live-Verhör")
    data object Dm : Screen("dm", "DM")
    data object Statistik : Screen("statistik", "Statistik")
    data object Profile : Screen("profile", "Profil")
    data object Login : Screen("auth", "Login")
    data object Upload : Screen("upload", "Upload")
    data object MlBible : Screen("ml_bible", "ML Bible")
    data object ModeratorPortal : Screen("moderator_portal", "Moderator")
    data object TicketsCenter : Screen("tickets_center", "Tickets")
}

@Composable
private fun MaskenApp(bootHasRememberedSession: Boolean) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentRoute = backStackEntry?.destination?.route ?: Screen.Feed.route
    val showMainChrome = currentRoute != Screen.Login.route
    val bottomItems = listOf(
        Screen.Feed,
        Screen.HeuteSoMorgenSo,
        Screen.LiveVerhoer,
        Screen.Dm,
        Screen.Statistik,
        Screen.Profile
    )
    val restrictedBottomRoutes = setOf(Screen.LiveVerhoer.route, Screen.Dm.route)

    LaunchedEffect(sessionState.errorMessage, sessionState.infoMessage) {
        val message = sessionState.errorMessage ?: sessionState.infoMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            authViewModel.dismissMessages()
        }
    }

    NeonAppBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showMainChrome && currentRoute != Screen.Upload.route) {
                    NavigationBar {
                        bottomItems.forEach { screen ->
                            NavigationBarItem(
                                selected = currentRoute == screen.route,
                                onClick = {
                                    val isRestricted = restrictedBottomRoutes.contains(screen.route)
                                    if (isRestricted && sessionState.currentUser.isGuest) {
                                        navController.navigate(Screen.Login.route)
                                    } else {
                                        navController.navigate(screen.route) {
                                            popUpTo(Screen.Feed.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = when (screen) {
                                            Screen.Feed -> Icons.Default.PlayArrow
                                            Screen.HeuteSoMorgenSo -> Icons.Default.History
                                            Screen.LiveVerhoer -> Icons.Default.LiveTv
                                            Screen.Dm -> Icons.Default.ChatBubble
                                            Screen.Statistik -> Icons.Default.BarChart
                                            Screen.Profile -> Icons.Default.Person
                                            else -> Icons.Default.PlayArrow
                                        },
                                        contentDescription = screen.label
                                    )
                                },
                                label = { androidx.compose.material3.Text(screen.label) }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showMainChrome && currentRoute != Screen.Upload.route) {
                    FloatingActionButton(
                        onClick = {
                            if (sessionState.currentUser.isGuest) {
                                navController.navigate(Screen.Login.route)
                            } else {
                                navController.navigate(Screen.Upload.route)
                            }
                        }
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Upload")
                    }
                }
            }
        ) { innerPadding ->
            MaskenNavHost(
                paddingValues = innerPadding,
                authViewModel = authViewModel,
                startDestination = if (bootHasRememberedSession) Screen.Feed.route else Screen.Login.route,
                navigateToLogin = { navController.navigate(Screen.Login.route) },
                navigateBack = { navController.popBackStack() },
                navigateToProfile = { navController.navigate(Screen.Profile.route) },
                currentRoute = currentRoute,
                navController = navController
            )
        }
    }
}

@Composable
private fun MaskenNavHost(
    paddingValues: PaddingValues,
    authViewModel: AuthViewModel,
    startDestination: String,
    navigateToLogin: () -> Unit,
    navigateBack: () -> Unit,
    navigateToProfile: () -> Unit,
    currentRoute: String,
    navController: androidx.navigation.NavHostController
) {
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.padding(paddingValues)
    ) {
        composable(Screen.Feed.route) {
            FeedScreen(
                user = sessionState.currentUser,
                onLoginRequired = navigateToLogin
            )
        }
        composable(Screen.HeuteSoMorgenSo.route) {
            HeuteSoMorgenSoScreen()
        }
        composable(Screen.LiveVerhoer.route) {
            LiveStreamScreen(
                user = sessionState.currentUser,
                onLoginRequired = navigateToLogin
            )
        }
        composable(Screen.Dm.route) {
            DMListScreen(
                user = sessionState.currentUser,
                onLoginRequired = navigateToLogin
            )
        }
        composable(Screen.Statistik.route) {
            MaskenArchivScreen()
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                user = sessionState.currentUser,
                onLoginClick = navigateToLogin,
                onLogoutClick = {
                    authViewModel.signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Feed.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onOpenMlBible = { navController.navigate(Screen.MlBible.route) },
                onOpenModeratorPortal = { navController.navigate(ModeratorPortalDestination) },
                onOpenTicketsCenter = { navController.navigate(TicketsCenterDestination) }
            )
        }
        composable(Screen.MlBible.route) {
            MaskenAlgorithmBibleScreen(onBack = navigateBack)
        }
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Feed.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBack = navigateBack
            )
        }
        composable(Screen.Upload.route) {
            UploadScreen(
                user = sessionState.currentUser,
                onLoginRequired = navigateToLogin,
                onUploaded = navigateBack
            )
        }
        composable<ModeratorPortalDestination> {
            if (sessionState.currentUser.isGuest) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Feed.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBack = navigateBack
                )
            } else {
                ModeratorPortalScreen(user = sessionState.currentUser)
            }
        }
        composable<TicketsCenterDestination> {
            if (sessionState.currentUser.isGuest) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Feed.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBack = navigateBack
                )
            } else {
                TicketsCenterScreen(
                    user = sessionState.currentUser,
                    onOpenReportedProfile = { navController.navigate(Screen.Profile.route) }
                )
            }
        }
    }
}