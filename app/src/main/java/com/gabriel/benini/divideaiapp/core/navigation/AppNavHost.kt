package com.gabriel.benini.divideaiapp.core.navigation

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.material3.Surface
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.navigation.toRoute
import androidx.navigation.NavDestination.Companion.hasRoute
import com.gabriel.benini.divideaiapp.core.session.presentation.screen.SplashScreen
import com.gabriel.benini.divideaiapp.core.session.presentation.viewmodel.SessionViewModel
import com.gabriel.benini.divideaiapp.feature.home.presentation.screen.*
import com.gabriel.benini.divideaiapp.feature.home.presentation.viewmodel.*
import com.gabriel.benini.divideaiapp.feature.group.presentation.screen.*
import com.gabriel.benini.divideaiapp.feature.group.presentation.viewmodel.*
import com.gabriel.benini.divideaiapp.feature.expense.presentation.screen.*
import com.gabriel.benini.divideaiapp.feature.expense.presentation.viewmodel.*
import com.gabriel.benini.divideaiapp.feature.settlement.presentation.screen.*
import com.gabriel.benini.divideaiapp.feature.settlement.presentation.viewmodel.*
import com.gabriel.benini.divideaiapp.feature.user.presentation.screen.*
import com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel.*

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = hiltViewModel()
) {
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    val entry by navController.currentBackStackEntryAsState()
    val userId = sessionState.userId
    LaunchedEffect(sessionState, entry?.destination) {
        val destination = entry?.destination ?: return@LaunchedEffect
        if (sessionState.isLoading || sessionState.errorMessage != null) return@LaunchedEffect
        if (userId == null && !destination.hasRoute<Route.Welcome>()) {
            navController.navigate(Route.Welcome) {
                popUpTo(navController.graph.id) {
                    inclusive = true
                }; launchSingleTop = true
            }
        } else if (userId != null && (destination.hasRoute<Route.Splash>() || destination.hasRoute<Route.Welcome>())) {
            navController.navigate(Route.Home) {
                popUpTo(navController.graph.id) {
                    inclusive = true
                }; launchSingleTop = true
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        NavHost(navController, startDestination = Route.Splash) {
            composable<Route.Splash> {
                SplashScreen(
                    isLoading = sessionState.isLoading,
                    errorMessage = sessionState.errorMessage,
                    onRetry = sessionViewModel::retry
                )
            }
            composable<Route.Welcome> {
                val vm: WelcomeViewModel = hiltViewModel();
                val state by vm.uiState.collectAsStateWithLifecycle(); WelcomeScreen(
                state = state,
                onEvent = vm::onEvent
            )
            }
            composable<Route.Home> {
                val vm: HomeViewModel = hiltViewModel();
                val state by vm.uiState.collectAsStateWithLifecycle()
                LifecycleResumeEffect(userId) { userId?.let { vm.onEvent(HomeContract.Event.Load(it)) }; onPauseOrDispose {} }
                HomeScreen(
                    state = state,
                    onRetry = { userId?.let { vm.onEvent(HomeContract.Event.Load(it)) } },
                    onNavigateToProfile = { navController.navigate(Route.Profile) },
                    onNavigateToCreateGroup = { navController.navigate(Route.CreateGroup) },
                    onNavigateToGroupDetails = { navController.navigate(Route.GroupDetails(it)) })
            }
            composable<Route.CreateGroup> {
                val vm: CreateGroupViewModel = hiltViewModel();
                val state by vm.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(state.isCompleted) { if (state.isCompleted) navController.popBackStack() }
                CreateGroupScreen(
                    state = state,
                    onNameChanged = { vm.onEvent(CreateGroupContract.Event.NameChanged(it)) },
                    onSubmit = { vm.onEvent(CreateGroupContract.Event.Submit(userId)) },
                    onNavigateBack = { navController.popBackStack() })
            }
            composable<Route.GroupDetails> { entry ->
                val id = entry.toRoute<Route.GroupDetails>().groupId
                val vm: GroupDetailsViewModel = hiltViewModel();
                val state by vm.uiState.collectAsStateWithLifecycle()
                val load =
                    { userId?.let { vm.onEvent(GroupDetailsContract.Event.Load(id, it)) }; Unit }
                LifecycleResumeEffect(id, userId) { load(); onPauseOrDispose {} }
                LaunchedEffect(state.deleted) { if (state.deleted) navController.popBackStack() }
                GroupDetailsScreen(
                    onRename = {
                        vm.onEvent(
                            GroupDetailsContract.Event.Rename(
                                id,
                                it
                            )
                        )
                    },
                    onDelete = { vm.onEvent(GroupDetailsContract.Event.Delete(id)) },
                    state = state,
                    onRetry = load,
                    onNavigateToMembers = { navController.navigate(Route.Members(id)) },
                    onNavigateToExpenses = { navController.navigate(Route.Expenses(id)) },
                    onNavigateToAddExpenses = { navController.navigate(Route.AddExpense(id)) },
                    onNavigateToSettlement = { navController.navigate(Route.Settlement(id)) },
                    onNavigateBack = { navController.popBackStack() })
            }
            composable<Route.Members> { entry ->
                val id = entry.toRoute<Route.Members>().groupId
                val vm: MembersViewModel = hiltViewModel();
                val state by vm.uiState.collectAsStateWithLifecycle()
                val load = { vm.onEvent(MembersContract.Event.Load(id)); Unit }
                LifecycleResumeEffect(id) { load(); onPauseOrDispose {} }
                MembersScreen(
                    state = state,
                    onEvent = vm::onEvent,
                    onBack = { navController.popBackStack() },
                    onRetry = load,
                    groupId = id,
                    userId = userId
                )
            }
            composable<Route.Expenses> { entry ->
                val id = entry.toRoute<Route.Expenses>().groupId
                val vm: ExpensesViewModel = hiltViewModel();
                val state by vm.uiState.collectAsStateWithLifecycle()
                val load = { vm.onEvent(ExpensesContract.Event.Load(id)); Unit }
                LifecycleResumeEffect(id) { load(); onPauseOrDispose {} }
                ExpensesScreen(
                    state = state,
                    onEvent = vm::onEvent,
                    onBack = { navController.popBackStack() },
                    onRetry = load,
                    groupId = id,
                    onAdd = { navController.navigate(Route.AddExpense(id)) },
                    onEdit = { navController.navigate(Route.EditExpense(it)) })
            }
            composable<Route.AddExpense> { entry ->
                val id = entry.toRoute<Route.AddExpense>().groupId
                val vm: AddExpenseViewModel = hiltViewModel();
                val state by vm.uiState.collectAsStateWithLifecycle()
                val load = { vm.onEvent(AddExpenseContract.Event.Load(id)); Unit }
                LaunchedEffect(id) { if (!state.loaded) load() }
                LaunchedEffect(state.completed) { if (state.completed) navController.popBackStack() }
                AddExpenseScreen(
                    state = state,
                    onEvent = vm::onEvent,
                    onBack = { navController.popBackStack() },
                    onRetry = load,
                    id = id
                )
            }
            composable<Route.EditExpense> { entry ->
                val id = entry.toRoute<Route.EditExpense>().expenseId
                val vm: EditExpenseViewModel = hiltViewModel();
                val state by vm.uiState.collectAsStateWithLifecycle()
                val load = { vm.onEvent(EditExpenseContract.Event.Load(id)); Unit }
                LaunchedEffect(id) { if (!state.loaded) load() }
                LaunchedEffect(state.completed) { if (state.completed) navController.popBackStack() }
                EditExpenseScreen(
                    state = state,
                    onEvent = vm::onEvent,
                    onBack = { navController.popBackStack() },
                    onRetry = load,
                    id = id
                )
            }
            composable<Route.Settlement> { entry ->
                val id = entry.toRoute<Route.Settlement>().groupId
                val vm: SettlementViewModel = hiltViewModel();
                val state by vm.uiState.collectAsStateWithLifecycle()
                val load = { vm.onEvent(SettlementContract.Event.Load(id)); Unit }
                LifecycleResumeEffect(id) { load(); onPauseOrDispose {} }
                SettlementScreen(
                    state = state,
                    onEvent = vm::onEvent,
                    onBack = { navController.popBackStack() },
                    onRetry = load
                )
            }
            composable<Route.Profile> { entry ->
                val id = userId
                val vm: ProfileViewModel = hiltViewModel();
                val state by vm.uiState.collectAsStateWithLifecycle()
                val load = { id?.let { vm.onEvent(ProfileContract.Event.Load(it)) }; Unit }
                LaunchedEffect(id) { if (!state.loaded) load() }
                ProfileScreen(
                    state = state,
                    onEvent = vm::onEvent,
                    onBack = { navController.popBackStack() },
                    onRetry = load,
                    userId = userId
                )
            }
        }
        if (sessionState.isLoading || sessionState.errorMessage != null) {
            Surface(Modifier.fillMaxSize()) {
                SplashScreen(
                    isLoading = sessionState.isLoading,
                    errorMessage = sessionState.errorMessage,
                    onRetry = sessionViewModel::retry
                )
            }
        }
    }
}
