package com.cabify.codechallenge

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.test.platform.app.InstrumentationRegistry

/**
 * Base class to make Page Object classes
 */
open class Robot {
    private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

    fun SemanticsNodeInteractionsProvider.onNodeWithTextRes(
        @StringRes resId: Int,
        substring: Boolean = false,
        ignoreCase: Boolean = false,
        useUnmergedTree: Boolean = false
    ): SemanticsNodeInteraction = onNode(
        hasText(
            context.resources.getString(resId),
            substring,
            ignoreCase,
        ),
        useUnmergedTree
    )

    fun SemanticsNodeInteractionsProvider.onNodeWithContentDescriptionRes(
        @StringRes resId: Int,
        substring: Boolean = false,
        ignoreCase: Boolean = false,
        useUnmergedTree: Boolean = false
    ): SemanticsNodeInteraction = onNode(
        hasContentDescription(
            context.resources.getString(resId),
            substring,
            ignoreCase,
        ),
        useUnmergedTree
    )
}