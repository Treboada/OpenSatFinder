/*
 * Copyright (C) 2026 Rafa Couto <caligari@treboada.net>
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Full licence text: LICENSE, at the root of this repository.
 */

package net.treboada.opensatfinder

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.treboada.opensatfinder.location.GeoPoint
import net.treboada.opensatfinder.location.LocationState
import net.treboada.opensatfinder.pointing.GeostationarySatellite
import net.treboada.opensatfinder.ui.OnboardingPosition
import net.treboada.opensatfinder.ui.OnboardingScreen
import net.treboada.opensatfinder.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OnboardingScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun text(
        @StringRes id: Int,
        vararg args: Any,
    ): String = context.getString(id, *args)

    private val astra = GeostationarySatellite(name = "ASTRA", longitudeDegrees = 19.2)
    private val hotbird = GeostationarySatellite(name = "HOT BIRD", longitudeDegrees = 13.0)
    private val here = GeoPoint.of(43.36, -8.40)!!

    /** The first launch's door: the wizard waits for a fix before it offers anything. */
    private fun position(
        state: LocationState,
        onRequest: () -> Unit = {},
        onOpenLocationSettings: () -> Unit = {},
    ) = OnboardingPosition(
        state = state,
        onRequest = onRequest,
        onOpenLocationSettings = onOpenLocationSettings,
    )

    private fun show(
        onFinish: () -> Unit = {},
        onExit: (() -> Unit)? = null,
        position: OnboardingPosition? = null,
        candidates: List<GeostationarySatellite> = emptyList(),
        selected: GeostationarySatellite? = null,
        onSelect: (GeostationarySatellite) -> Unit = {},
    ) {
        composeRule.setContent {
            AppTheme {
                OnboardingScreen(
                    onFinish = onFinish,
                    onExit = onExit,
                    position = position,
                    candidates = candidates,
                    selected = selected,
                    onSelect = onSelect,
                )
            }
        }
    }

    @Test
    fun theFirstLaunchStartsWithThePositionItCannotWorkWithout() {
        show(position = position(LocationState.PermissionRequired))

        composeRule
            .onNodeWithTag("onboarding_title")
            .assertTextEquals(text(R.string.location_permission_title))
        composeRule
            .onNodeWithTag("onboarding_body")
            .assertTextEquals(text(R.string.location_permission_message))
        composeRule.onNodeWithTag("onboarding_satellite").assertDoesNotExist()
        composeRule.onNodeWithTag("onboarding_next").assertIsNotEnabled()
    }

    @Test
    fun allowingThePositionAsksForThePermission() {
        var requests = 0
        show(position = position(LocationState.PermissionRequired, onRequest = { requests++ }))

        composeRule.onNodeWithTag("onboarding_allow").performClick()

        assertEquals(1, requests)
    }

    @Test
    fun thePageDoesNotTurnWhileThePositionIsOnItsWay() {
        show(position = position(LocationState.Waiting))

        composeRule.onNodeWithTag("onboarding_position_note").assertExists()
        composeRule.onNodeWithTag("onboarding_next").assertIsNotEnabled()
        composeRule.onNodeWithTag("onboarding_allow").assertDoesNotExist()
    }

    @Test
    fun aPhoneWithoutLocationOffersItsSwitch() {
        var opened = 0
        show(
            position =
                position(LocationState.Unavailable, onOpenLocationSettings = { opened++ }),
        )

        composeRule
            .onNodeWithTag("onboarding_position_note")
            .assertTextEquals(text(R.string.location_off))
        composeRule.onNodeWithTag("onboarding_location_settings").performClick()

        assertEquals(1, opened)
        composeRule.onNodeWithTag("onboarding_next").assertIsNotEnabled()
    }

    @Test
    fun theFixIsWhatLetsTheWelcomeAskForASatellite() {
        val fix = LocationState.Available(here, accuracyMetres = 5f, declinationDegrees = 0f)
        show(position = position(fix))

        composeRule
            .onNodeWithTag("onboarding_position_note")
            .assertTextEquals(text(R.string.onboarding_position_ready))
        composeRule.onNodeWithTag("onboarding_next").assertIsEnabled()

        composeRule.onNodeWithTag("onboarding_next").performClick()

        composeRule
            .onNodeWithTag("onboarding_title")
            .assertTextEquals(text(R.string.onboarding_choose_title))
    }

    @Test
    fun thePositionPageIsTheFirstOfThreeOnTheFirstLaunch() {
        show(position = position(LocationState.Waiting))

        composeRule
            .onNodeWithTag("onboarding_step")
            .assertContentDescriptionEquals(text(R.string.onboarding_step, 1, 3))
    }

    @Test
    fun itOpensAskingForASatellite() {
        show()

        composeRule
            .onNodeWithTag("onboarding_title")
            .assertTextEquals(text(R.string.onboarding_choose_title))
        composeRule
            .onNodeWithTag("onboarding_next")
            .assertTextEquals(text(R.string.onboarding_next))
    }

    @Test
    fun theSecondStepExplainsTheArrows() {
        show()

        composeRule.onNodeWithTag("onboarding_next").performClick()

        composeRule
            .onNodeWithTag("onboarding_title")
            .assertTextEquals(text(R.string.onboarding_turn_title))
        composeRule
            .onNodeWithTag("onboarding_next")
            .assertTextEquals(text(R.string.onboarding_start))
    }

    @Test
    fun theLastStepFinishesIt() {
        var finished = 0
        show(onFinish = { finished++ })

        composeRule.onNodeWithTag("onboarding_next").performClick()
        assertEquals(0, finished)

        composeRule.onNodeWithTag("onboarding_next").performClick()
        assertEquals(1, finished)
    }

    @Test
    fun theFirstLaunchHasNoWayOutButForwards() {
        show()

        composeRule.onNodeWithTag("onboarding_back").assertDoesNotExist()
    }

    @Test
    fun openedFromTheSettingsItCanBeLeft() {
        var exits = 0
        show(onExit = { exits++ })

        composeRule.onNodeWithTag("onboarding_back").performClick()

        assertEquals(1, exits)
    }

    @Test
    fun theFirstPageWaitsUntilASatelliteIsPicked() {
        show(candidates = listOf(astra, hotbird))

        composeRule.onNodeWithTag("onboarding_next").assertIsNotEnabled()
    }

    @Test
    fun aPickedSatelliteLetsThePageTurn() {
        show(candidates = listOf(astra, hotbird), selected = astra)

        composeRule.onNodeWithTag("onboarding_next").assertIsEnabled()
        composeRule.onNodeWithTag("onboarding_satellite").assertTextEquals("ASTRA")
    }

    @Test
    fun theChooserOffersTheCandidatesAndHandsBackThePick() {
        val picks = mutableListOf<GeostationarySatellite>()
        show(candidates = listOf(astra, hotbird), onSelect = { picks += it })

        composeRule.onNodeWithTag("onboarding_satellite").performClick()
        composeRule.onNodeWithText("HOT BIRD").performClick()

        assertEquals(listOf(hotbird), picks)
    }

    @Test
    fun theDotsSayWhichStepThisIs() {
        show()

        composeRule
            .onNodeWithTag("onboarding_step")
            .assertContentDescriptionEquals(text(R.string.onboarding_step, 1, 2))
    }
}
