package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.KaziTaitaViewModel
import com.example.ui.navigation.KaziRoutes
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JobDetailsScreen
import com.example.ui.screens.MpesaPaymentScreen
import com.example.ui.screens.MyPostsScreen
import com.example.ui.screens.NatafutaFundiScreen
import com.example.ui.screens.NatafutaKaziScreen
import com.example.ui.theme.KaziTaitaTheme
import com.example.ui.theme.MpesaGreenContainer
import com.example.ui.theme.MpesaGreenDark
import kotlinx.coroutines.launch

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KaziTaitaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KaziTaitaApp()
                }
            }
        }
    }
}

@Composable
fun KaziTaitaApp(viewModel: KaziTaitaViewModel = viewModel()) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val allPosts by viewModel.allPosts.collectAsStateWithLifecycle()
    val allPaymentRequests by viewModel.allPaymentRequests.collectAsStateWithLifecycle()
    val pendingPaymentsCount by viewModel.pendingPaymentsCount.collectAsStateWithLifecycle()
    val todayRevenueKsh by viewModel.todayRevenueKsh.collectAsStateWithLifecycle()
    val savedUserPhone by viewModel.savedUserPhone.collectAsStateWithLifecycle()
    val fundiRequests by viewModel.fundiRequests.collectAsStateWithLifecycle()
    val workerOffers by viewModel.workerOffers.collectAsStateWithLifecycle()
    val myPosts by viewModel.myPosts.collectAsStateWithLifecycle()
    val selectedTown by viewModel.selectedTown.collectAsStateWithLifecycle()
    val fundiSearchQuery by viewModel.fundiSearchQuery.collectAsStateWithLifecycle()
    val kaziSearchQuery by viewModel.kaziSearchQuery.collectAsStateWithLifecycle()
    val selectedWorkerCategory by viewModel.selectedWorkerCategory.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val navItems = remember {
        listOf(
            BottomNavItem(
                route = KaziRoutes.ROUTE_HOME,
                label = "Nyumbani",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_home"
            ),
            BottomNavItem(
                route = KaziRoutes.ROUTE_NATAFUTA_FUNDI,
                label = "Fundi",
                selectedIcon = Icons.Filled.Build,
                unselectedIcon = Icons.Outlined.Build,
                testTag = "nav_fundi"
            ),
            BottomNavItem(
                route = KaziRoutes.ROUTE_NATAFUTA_KAZI,
                label = "Kazi",
                selectedIcon = Icons.Filled.Work,
                unselectedIcon = Icons.Outlined.WorkOutline,
                testTag = "nav_kazi"
            ),
            BottomNavItem(
                route = KaziRoutes.ROUTE_MY_POSTS,
                label = "Zangu",
                selectedIcon = Icons.Filled.Bookmark,
                unselectedIcon = Icons.Outlined.BookmarkBorder,
                testTag = "nav_my_posts"
            )
        )
    }

    val showTopLevelNav = currentRoute in navItems.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    fun handleRefreshNetwork() {
        val online = viewModel.refreshConnectivity()
        showMessage(
            if (online) "Mtandao umeunganishwa (Online)." else "Huna mtandao (Offline)."
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                modifier = Modifier.testTag(item.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MpesaGreenDark,
                                    selectedTextColor = MpesaGreenDark,
                                    indicatorColor = MpesaGreenContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                modifier = Modifier.testTag(item.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MpesaGreenDark,
                                    selectedTextColor = MpesaGreenDark,
                                    indicatorColor = MpesaGreenContainer
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = KaziRoutes.ROUTE_HOME,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    composable(KaziRoutes.ROUTE_HOME) {
                        HomeScreen(
                            allPosts = allPosts,
                            selectedTown = selectedTown,
                            pendingPaymentsCount = pendingPaymentsCount,
                            isOnline = isOnline,
                            onRefreshNetwork = ::handleRefreshNetwork,
                            onNavigateToFundi = { navigateTopLevel(KaziRoutes.ROUTE_NATAFUTA_FUNDI) },
                            onNavigateToKazi = { navigateTopLevel(KaziRoutes.ROUTE_NATAFUTA_KAZI) },
                            onOpenAdmin = { navController.navigate(KaziRoutes.ROUTE_ADMIN) },
                            onTownSelected = viewModel::setTownFilter,
                            onOpenPostDetails = { postId ->
                                navController.navigate(KaziRoutes.jobDetails(postId))
                            }
                        )
                    }

                    composable(KaziRoutes.ROUTE_NATAFUTA_FUNDI) {
                        NatafutaFundiScreen(
                            posts = fundiRequests,
                            selectedTown = selectedTown,
                            searchQuery = fundiSearchQuery,
                            isOnline = isOnline,
                            onRefreshNetwork = ::handleRefreshNetwork,
                            onTownSelected = viewModel::setTownFilter,
                            onSearchQueryChange = viewModel::setFundiSearchQuery,
                            onOpenPostDetails = { postId ->
                                navController.navigate(KaziRoutes.jobDetails(postId))
                            },
                            onSubmitFundiRequest = viewModel::submitFundiRequest,
                            onShowMessage = ::showMessage
                        )
                    }

                    composable(KaziRoutes.ROUTE_NATAFUTA_KAZI) {
                        NatafutaKaziScreen(
                            workers = workerOffers,
                            selectedTown = selectedTown,
                            selectedCategory = selectedWorkerCategory,
                            searchQuery = kaziSearchQuery,
                            isOnline = isOnline,
                            onRefreshNetwork = ::handleRefreshNetwork,
                            onTownSelected = viewModel::setTownFilter,
                            onCategorySelected = viewModel::setWorkerCategoryFilter,
                            onSearchQueryChange = viewModel::setKaziSearchQuery,
                            onOpenWorkerDetails = { postId ->
                                navController.navigate(KaziRoutes.jobDetails(postId))
                            },
                            onSubmitWorkerOffer = viewModel::submitWorkerOffer,
                            onShowMessage = ::showMessage
                        )
                    }

                    composable(KaziRoutes.ROUTE_MY_POSTS) {
                        MyPostsScreen(
                            myPosts = myPosts,
                            onOpenDetails = { postId ->
                                navController.navigate(KaziRoutes.jobDetails(postId))
                            },
                            onDeletePost = { id ->
                                viewModel.deletePost(id)
                                showMessage("Kazi yako imefutwa.")
                            },
                            onToggleTaken = { id, taken ->
                                viewModel.setTakenStatus(id, taken)
                                showMessage(
                                    if (taken) "Imewekwa IMESHACHUKULIWA" else "Imefunguliwa tena"
                                )
                            },
                            onGoToFundi = { navigateTopLevel(KaziRoutes.ROUTE_NATAFUTA_FUNDI) },
                            onGoToKazi = { navigateTopLevel(KaziRoutes.ROUTE_NATAFUTA_KAZI) }
                        )
                    }

                    composable(KaziRoutes.ROUTE_ADMIN) {
                        AdminScreen(
                            allPosts = allPosts,
                            paymentRequests = allPaymentRequests,
                            todayRevenueKsh = todayRevenueKsh,
                            onBack = { navController.popBackStack() },
                            onOpenDetails = { postId ->
                                navController.navigate(KaziRoutes.jobDetails(postId))
                            },
                            onApprovePayment = viewModel::approvePayment,
                            onRejectPayment = viewModel::rejectPayment,
                            onToggleTaken = viewModel::setTakenStatus,
                            onDeletePost = viewModel::deletePost,
                            onShowMessage = ::showMessage
                        )
                    }

                    composable(
                        route = KaziRoutes.ROUTE_JOB_DETAILS,
                        arguments = listOf(navArgument("postId") { type = NavType.LongType })
                    ) { entry ->
                        val postId = entry.arguments?.getLong("postId") ?: -1L
                        val post by viewModel.observePostById(postId).collectAsStateWithLifecycle(initialValue = null)
                        val latestPayment by viewModel.observePaymentForPost(postId)
                            .collectAsStateWithLifecycle(initialValue = null)
                        JobDetailsScreen(
                            post = post,
                            latestPayment = latestPayment,
                            onBack = { navController.popBackStack() },
                            onOpenPaymentScreen = { id ->
                                navController.navigate(KaziRoutes.mpesaPayment(id))
                            },
                            onToggleTaken = { id, taken ->
                                viewModel.setTakenStatus(id, taken)
                                showMessage(
                                    if (taken) "Kazi imewekwa IMESHACHUKULIWA" else "Kazi imefunguliwa tena (INAPATIKANA)"
                                )
                            }
                        )
                    }

                    composable(
                        route = KaziRoutes.ROUTE_MPESA_PAYMENT,
                        arguments = listOf(navArgument("postId") { type = NavType.LongType })
                    ) { entry ->
                        val postId = entry.arguments?.getLong("postId") ?: -1L
                        val post by viewModel.observePostById(postId).collectAsStateWithLifecycle(initialValue = null)
                        val latestPayment by viewModel.observePaymentForPost(postId)
                            .collectAsStateWithLifecycle(initialValue = null)
                        MpesaPaymentScreen(
                            post = post,
                            latestPayment = latestPayment,
                            savedUserPhone = savedUserPhone,
                            isOnline = isOnline,
                            onRefreshNetwork = ::handleRefreshNetwork,
                            onBack = { navController.popBackStack() },
                            onSubmitPaymentCode = viewModel::submitMpesaCodeForApproval,
                            onShowMessage = ::showMessage
                        )
                    }
                }
            }
        }
    }
}
