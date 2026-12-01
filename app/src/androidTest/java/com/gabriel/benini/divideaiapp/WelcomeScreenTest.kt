package com.gabriel.benini.divideaiapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import com.gabriel.benini.divideaiapp.feature.user.presentation.screen.WelcomeScreen
import com.gabriel.benini.divideaiapp.feature.user.presentation.viewmodel.WelcomeContract
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WelcomeScreenTest {
    @get:Rule
    val compose = createComposeRule()
    private fun text(id: Int) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    @Test
    fun submitEmitsEvent() {
        val events = mutableListOf<WelcomeContract.Event>()
        compose.setContent {
            DivideAiAppTheme {
                WelcomeScreen(
                    WelcomeContract.State(),
                    { events.add(it) })
            }
        }
        compose.onNodeWithText(text(R.string.ui_get_started)).performScrollTo().performClick()
        compose.runOnIdle { assertTrue(events.contains(WelcomeContract.Event.Submit)) }
    }

    @Test
    fun loadingDisablesSubmit() {
        compose.setContent {
            DivideAiAppTheme {
                WelcomeScreen(
                    WelcomeContract.State(isLoading = true),
                    {})
            }
        }
        compose.onNodeWithText(text(R.string.ui_get_started)).assertIsNotEnabled()
    }

    @Test
    fun validationErrorIsVisible() {
        compose.setContent {
            DivideAiAppTheme {
                WelcomeScreen(
                    WelcomeContract.State(nameError = R.string.ui_enter_your_name),
                    {})
            }
        }
        compose.onNodeWithText(text(R.string.ui_enter_your_name)).performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun typingEmitsNameChanged() {
        val events = mutableListOf<WelcomeContract.Event>()
        compose.setContent {
            DivideAiAppTheme {
                WelcomeScreen(
                    WelcomeContract.State(),
                    { events.add(it) })
            }
        }
        compose.onNode(hasSetTextAction()).performScrollTo().performTextInput("Ana")
        compose.runOnIdle { assertTrue(events.any { it is WelcomeContract.Event.NameChanged && it.name == "Ana" }) }
    }
}
