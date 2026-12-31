package com.nexora.teacher.tutorial

import com.nexora.teacher.ui.tutorial.TutorialFlow
import com.nexora.teacher.ui.tutorial.TutorialPhase
import com.nexora.teacher.ui.tutorial.TutorialPhase.Gift
import com.nexora.teacher.ui.tutorial.TutorialPhase.Hidden
import com.nexora.teacher.ui.tutorial.TutorialPhase.Intro
import com.nexora.teacher.ui.tutorial.TutorialPhase.Steps
import com.nexora.teacher.ui.tutorial.TutorialState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TutorialFlowTest {
    private fun s(phase: TutorialPhase, step: Int = 0) = TutorialState(phase, step)

    @Test fun firstLaunchShowsGiftThenIntro() {
        assertEquals(s(Gift), TutorialFlow.initial(giftSeen = false, completed = false))
        assertEquals(s(Intro), TutorialFlow.continueFromGift(s(Gift)))
    }

    @Test fun restartAfterGiftSeenResumesUnfinishedTourOnly() {
        assertEquals(s(Intro), TutorialFlow.initial(giftSeen = true, completed = false))
        assertEquals(s(Hidden), TutorialFlow.initial(giftSeen = true, completed = true))
    }

    @Test fun completedTourNeverRestartsOnOrdinaryLaunch() {
        assertEquals(s(Hidden), TutorialFlow.initial(giftSeen = true, completed = true))
    }

    @Test fun startBeginsAtFirstStep() {
        assertEquals(s(Steps, 0), TutorialFlow.start(s(Intro)))
    }

    @Test fun walkingAllStepsThenNextFinishes() {
        var state = s(Steps, 0)
        repeat(TutorialFlow.steps.size - 1) {
            state = TutorialFlow.next(state)
            assertEquals(Steps, state.phase)
        }
        assertEquals(TutorialFlow.steps.lastIndex, state.step)
        state = TutorialFlow.next(state)
        assertEquals(s(Hidden), state)
        assertTrue(TutorialFlow.endsTour(s(Steps, TutorialFlow.steps.lastIndex), state))
    }

    @Test fun backStopsAtFirstStep() {
        assertEquals(s(Steps, 0), TutorialFlow.back(s(Steps, 0)))
        assertEquals(s(Steps, 1), TutorialFlow.back(s(Steps, 2)))
    }

    @Test fun skipFromIntroOrStepsEndsTourAndPersists() {
        assertEquals(s(Hidden), TutorialFlow.skip(s(Intro)))
        assertEquals(s(Hidden), TutorialFlow.skip(s(Steps, 3)))
        assertTrue(TutorialFlow.endsTour(s(Intro), s(Hidden)))
        assertTrue(TutorialFlow.endsTour(s(Steps, 3), s(Hidden)))
    }

    @Test fun giftIsNotPersistedAsTourCompletion() {
        assertFalse(TutorialFlow.endsTour(s(Gift), s(Intro)))
        assertFalse(TutorialFlow.endsTour(s(Hidden), s(Hidden)))
    }

    @Test fun replayStartsAtIntroWithoutGift() {
        assertEquals(s(Intro), TutorialFlow.replay())
        assertEquals(s(Steps, 0), TutorialFlow.start(TutorialFlow.replay()))
    }

    @Test fun stepsTargetRealTabsInOrder() {
        val tabs = TutorialFlow.steps.map { it.tab }
        assertEquals(listOf(0, 1, 2, 3, 4, 4, 4), tabs)
        assertEquals(TutorialFlow.steps.size, TutorialFlow.steps.map { it.target }.toSet().size)
    }
}
