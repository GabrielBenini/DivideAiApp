package com.gabriel.benini.divideaiapp

import com.gabriel.benini.divideaiapp.core.session.domain.repository.SessionRepository
import com.gabriel.benini.divideaiapp.core.session.domain.usecase.*
import com.gabriel.benini.divideaiapp.feature.user.domain.repository.UserRepository
import com.gabriel.benini.divideaiapp.feature.user.domain.model.User
import com.gabriel.benini.divideaiapp.feature.user.domain.usecase.CreateUserUseCase
import com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class WelcomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val users = mockk<UserRepository>()
    private val session = mockk<SessionRepository>()
    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun cleanup() {
        Dispatchers.resetMain()
    }

    private fun vm() = WelcomeViewModel(CreateUserUseCase(users), SaveSessionUseCase(session))
    private val user = User(7L, "Ana", LocalDateTime.of(2026, 12, 1, 12, 0))
    @Test
    fun blankNameDoesNotCreateUser() = runTest(dispatcher) {
        val vm = vm()
        vm.onEvent(WelcomeContract.Event.Submit)
        assertEquals(R.string.ui_enter_your_name, vm.uiState.value.nameError)
        coVerify(exactly = 0) { users.createUser(any()) }
    }

    @Test
    fun validNameCreatesUserAndSavesSession() = runTest(dispatcher) {
        coEvery { users.createUser("Ana") } returns user
        coEvery { session.saveUserId(7L) } just Runs
        val vm = vm()
        vm.onEvent(WelcomeContract.Event.NameChanged(" Ana "))
        vm.onEvent(WelcomeContract.Event.Submit)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isCompleted)
        assertFalse(vm.uiState.value.isLoading)
        coVerify(exactly = 1) { session.saveUserId(7L) }
    }

    @Test
    fun retrySessionDoesNotCreateDuplicateUser() = runTest(dispatcher) {
        coEvery { users.createUser("Ana") } returns user
        coEvery { session.saveUserId(7L) } throws IllegalStateException("storage")
        val vm = vm()
        vm.onEvent(WelcomeContract.Event.NameChanged("Ana"))
        vm.onEvent(WelcomeContract.Event.Submit)
        advanceUntilIdle()
        assertEquals(7L, vm.uiState.value.pendingUserId)
        assertNotNull(vm.uiState.value.errorMessage)
        coEvery { session.saveUserId(7L) } just Runs
        vm.onEvent(WelcomeContract.Event.Submit)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isCompleted)
        coVerify(exactly = 1) { users.createUser("Ana") }
    }

    @Test
    fun networkFailureShowsError() = runTest(dispatcher) {
        coEvery { users.createUser("Ana") } throws java.io.IOException()
        val vm = vm()
        vm.onEvent(WelcomeContract.Event.NameChanged("Ana"))
        vm.onEvent(WelcomeContract.Event.Submit)
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.errorMessage)
        assertFalse(vm.uiState.value.isLoading)
        assertFalse(vm.uiState.value.isCompleted)
    }

    @Test
    fun sessionUseCasesDelegateToRepository() = runTest(dispatcher) {
        val flow = MutableStateFlow<Long?>(null)
        every { session.observeUserId() } returns flow
        coEvery { session.saveUserId(any()) } coAnswers { flow.value = firstArg<Long>() }
        coEvery { session.clearSession() } coAnswers { flow.value = null }
        assertSame(flow, ObserveSessionUseCase(session)())
        SaveSessionUseCase(session)(7L)
        assertEquals(7L, flow.value)
        ClearSessionUseCase(session)()
        assertNull(flow.value)
    }
}
