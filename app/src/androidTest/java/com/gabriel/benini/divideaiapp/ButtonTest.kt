package com.gabriel.benini.divideaiapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gabriel.benini.divideaiapp.core.ui.components.DivideAiButton
import com.gabriel.benini.divideaiapp.core.ui.theme.DivideAiAppTheme
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ButtonTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun enabledButtonInvokesCallback() {
        var clicks = 0
        compose.setContent { DivideAiAppTheme { DivideAiButton("Test", { clicks++ }) } }
        compose.onNodeWithText("Test").assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun loadingButtonIsDisabled() {
        compose.setContent { DivideAiAppTheme { DivideAiButton("Test", {}, isLoading = true) } }
        compose.onNodeWithText("Test").assertIsNotEnabled()
    }
}
