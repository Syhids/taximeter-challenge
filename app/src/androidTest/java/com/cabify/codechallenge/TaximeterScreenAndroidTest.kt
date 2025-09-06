package com.cabify.codechallenge

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import com.cabify.codechallenge.tariff.repository.RemotePriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.model.RemotePriceConfigurationDto
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * FIXME: Each test, after completion, crashes and relaunches the Activity (and waits for timeout?)
 * This is caused by the mockwebserver library, even if it's not used in this test.
 * Should I try to change to MockServer?
 *
 * The crash looks like:
 * java.lang.RuntimeException: Unable to get provider androidx.startup.InitializationProvider:
 * java.lang.ClassNotFoundException: Didn't find class "androidx.startup.InitializationProvider
 * ...
 *
 * But looks like it's doesn't interfere with the test suite.
 *
 * Things that can be improved:
 *   This is not a true E2E test. The api call is faked! MockServer could help.
 *   Some assertions could be better.
 *   Some delays could be removed or changed by waitForIdle() calls. IdlingResources!
 *   Use proper test deps. injection. (KoinTestRule)
 */
@RunWith(AndroidJUnit4::class)
class TaximeterScreenAndroidTest {
    @get:Rule
    val composeAndroidTestRule = createAndroidComposeRule<MainActivity>()

    // This scope function doesn't exist, wtf
    inline fun <T> T.use(block: T.() -> Unit) {
        block(this)
    }

    @Test
    fun testSuccessfulRide() = TaximeterRobot(composeAndroidTestRule).use {
        givenRemotePriceConfigurationDatasourceReturns(
            Result.success(
                RemotePriceConfigurationDto(
                    pricePerKm = 100.0,
                    pricePerSecond = 100.0,
                    pricePerLuggage = 20.0,
                )
            )
        )
        cleanData()

        // Since the ride 'auto' updates the compose view, we need to disable auto advance
        composeAndroidTestRule.mainClock.autoAdvance = false

        clickOnStartRide()
        assertPriceBreakdownSectionIsShown()
        assertOngoingButtonIsShown()
        clickOnAddLuggage()
        clickOnAddLuggage()
        assertPiecesOfLuggageSelected(2)
        assertLuggageIsShownInPriceBreakdown(2)
    }
}

class TaximeterRobot<T : ComponentActivity>(
    private val composeAndroidTestRule: AndroidComposeTestRule<ActivityScenarioRule<T>, T>
) : Robot() {
    private val clock get() = composeAndroidTestRule.mainClock

    fun clickOnStartRide() {
        composeAndroidTestRule.onNodeWithTextRes(R.string.action_start_ride)
            .performClick()
        clock.advanceTimeBy(1000)
    }

    fun assertPriceBreakdownSectionIsShown() {
        // Let's wait for a bit after pressing, so Price breakdown section appears
        clock.advanceTimeBy(1000)
        composeAndroidTestRule.onNodeWithTextRes(R.string.price_breakdown)
            .assertIsDisplayed()
    }

    fun clickOnAddLuggage() {
        composeAndroidTestRule.onNodeWithContentDescriptionRes(R.string.add)
            .performClick()
        clock.advanceTimeBy(1000)
    }

    fun assertOngoingButtonIsShown() {
        composeAndroidTestRule.onNodeWithTextRes(R.string.ride_status_ongoing)
            .assertIsDisplayed()
    }

    fun assertPiecesOfLuggageSelected(piecesOfLuggage: Int) {
        composeAndroidTestRule.onNodeWithText("$piecesOfLuggage")
            .assertIsDisplayed()
    }
    fun assertLuggageIsShownInPriceBreakdown(piecesOfLuggage: Int) {
        clock.advanceTimeBy(2000)
        composeAndroidTestRule.onNodeWithText("($piecesOfLuggage)", substring = true)
            .assertIsDisplayed()
    }

    fun cleanData() {
        val repo by GlobalContext.get().inject<PriceConfigurationRepository>()

        runBlocking {
            repo.clear()
        }
    }

    fun givenRemotePriceConfigurationDatasourceReturns(result: Result<RemotePriceConfigurationDto>) {
        val remoteDatasource by GlobalContext.get().inject<RemotePriceConfigurationDataSource>()
        (remoteDatasource as MutableFakeRemotePriceConfigurationDataSource).result = result
    }
}