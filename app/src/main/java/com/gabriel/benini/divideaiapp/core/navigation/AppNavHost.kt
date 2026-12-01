package com.gabriel.benini.divideaiapp.core.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.gabriel.benini.divideaiapp.core.session.presentation.screen.SplashScreen
import com.gabriel.benini.divideaiapp.core.session.presentation.viewmodel.SessionViewModel
import com.gabriel.benini.divideaiapp.feature.expense.presentation.screen.ExpensesScreen
import com.gabriel.benini.divideaiapp.feature.group.presentation.screen.CreateGroupScreen
import com.gabriel.benini.divideaiapp.feature.group.presentation.screen.GroupDetailsScreen
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.CreateGroupContract
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.CreateGroupViewModel
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.GroupDetailsContract
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.GroupDetailsViewModel
import com.gabriel.benini.divideaiapp.feature.home.presentation.screen.HomeScreen
import com.gabriel.benini.divideaiapp.feature.home.presentation.viewmodel.HomeContract
import com.gabriel.benini.divideaiapp.feature.home.presentation.viewmodel.HomeViewModel
import com.gabriel.benini.divideaiapp.feature.user.presentation.screen.WelcomeScreen
import com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel.WelcomeViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = hiltViewModel()
) {
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Route.Splash
    ) {

        composable<Route.Splash> {

            LaunchedEffect(sessionState) {
                if (
                    !sessionState.isLoading &&
                    sessionState.errorMessage == null
                ) {
                    delay(1500L.milliseconds)

                    if (sessionState.userId == null) {
                        navController.navigate(Route.Welcome) {
                            popUpTo<Route.Splash> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate(Route.Home) {
                            popUpTo<Route.Splash> {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            }

            SplashScreen(
                isLoading = sessionState.isLoading,
                errorMessage = sessionState.errorMessage,
                onRetry = sessionViewModel::retry
            )
        }

        composable<Route.Welcome> {

            val welcomeViewModel: WelcomeViewModel = hiltViewModel()

            val welcomeState by welcomeViewModel.uiState
                .collectAsStateWithLifecycle()

            LaunchedEffect(sessionState) {
                if (
                    !sessionState.isLoading &&
                    sessionState.errorMessage == null &&
                    sessionState.userId != null
                ) {
                    navController.navigate(Route.Home) {
                        popUpTo<Route.Welcome> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            }

            WelcomeScreen(
                state = welcomeState,
                onEvent = welcomeViewModel::onEvent
            )
        }

        composable<Route.Home> {

            val homeViewModel: HomeViewModel = hiltViewModel()

            val homeState by homeViewModel.uiState
                .collectAsStateWithLifecycle()

            val userId = sessionState.userId

            LifecycleResumeEffect(userId) {

                if (userId != null) {
                    homeViewModel.onEvent(
                        HomeContract.Event.Load(userId)
                    )
                }

                onPauseOrDispose {}
            }

            HomeScreen(
                state = homeState,

                onRetry = {
                    userId?.let {
                        homeViewModel.onEvent(
                            HomeContract.Event.Load(it)
                        )
                    }
                },

                onNavigateToProfile = {
                    navController.navigate(Route.Profile)
                },

                onNavigateToCreateGroup = {
                    navController.navigate(Route.CreateGroup)
                },

                onNavigateToGroupDetails = { groupId ->
                    navController.navigate(
                        Route.GroupDetails(groupId)
                    )
                }
            )
        }

        composable<Route.Profile> {
            Text("Profile Screen")
        }

        composable<Route.CreateGroup> {

            val createGroupViewModel: CreateGroupViewModel =
                hiltViewModel()

            val createGroupState by createGroupViewModel.uiState
                .collectAsStateWithLifecycle()

            LaunchedEffect(createGroupState.isCompleted) {
                if (createGroupState.isCompleted) {
                    navController.popBackStack()
                }
            }

            CreateGroupScreen(
                state = createGroupState,

                onNameChanged = { name ->
                    createGroupViewModel.onEvent(
                        CreateGroupContract.Event.NameChanged(name)
                    )
                },

                onSubmit = {
                    createGroupViewModel.onEvent(
                        CreateGroupContract.Event.Submit(
                            userId = sessionState.userId
                        )
                    )
                },

                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<Route.GroupDetails> { backStackEntry ->

            val route = backStackEntry.toRoute<Route.GroupDetails>()
            val groupId = route.groupId
            val userId = sessionState.userId

            val groupDetailsViewModel: GroupDetailsViewModel =
                hiltViewModel()

            val groupDetailsState by groupDetailsViewModel.uiState
                .collectAsStateWithLifecycle()

            LifecycleResumeEffect(groupId, userId) {

                if (userId != null) {
                    groupDetailsViewModel.onEvent(
                        GroupDetailsContract.Event.Load(
                            groupId = groupId,
                            userId = userId
                        )
                    )
                }

                onPauseOrDispose {}
            }

            GroupDetailsScreen(
                state = groupDetailsState,

                onRetry = {
                    userId?.let {
                        groupDetailsViewModel.onEvent(
                            GroupDetailsContract.Event.Load(
                                groupId = groupId,
                                userId = it
                            )
                        )
                    }
                },

                onNavigateToMembers = {
                    navController.navigate(
                        Route.Members(groupId)
                    )
                },

                onNavigateToExpenses = {
                    navController.navigate(
                        Route.Expenses(groupId)
                    )
                },

                onNavigateToAddExpenses = {
                    navController.navigate(
                        Route.AddExpense(groupId)
                    )
                },

                onNavigateToSettlement = {
                    navController.navigate(
                        Route.Settlement(groupId)
                    )
                },

                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<Route.Members> { backStackEntry ->

            val route = backStackEntry.toRoute<Route.Members>()
            val groupId = route.groupId

            Text("Members Screen - ID $groupId")
        }

        composable<Route.Expenses> { backStackEntry ->

            val route = backStackEntry.toRoute<Route.Expenses>()
            val groupId = route.groupId

            ExpensesScreen(
                groupId = groupId,
                onNavigateToEditExpense = { expenseId ->
                    navController.navigate(
                        Route.EditExpense(expenseId)
                    )
                }
            )
        }

        composable<Route.AddExpense> { backStackEntry ->

            val route = backStackEntry.toRoute<Route.AddExpense>()
            val groupId = route.groupId

            Text("AddExpense Screen - ID $groupId")
        }

        composable<Route.EditExpense> { backStackEntry ->

            val route = backStackEntry.toRoute<Route.EditExpense>()
            val expenseId = route.expenseId

            Text("EditExpense Screen - ID $expenseId")
        }

        composable<Route.Settlement> { backStackEntry ->

            val route = backStackEntry.toRoute<Route.Settlement>()
            val groupId = route.groupId

            Text("Settlement Screen - ID $groupId")
        }
    }
}