package com.nexora.teacher.ui.tutorial

import com.nexora.teacher.R

/** Where the welcome sequence is: gift credit, intro card, guided steps, or nothing. */
enum class TutorialPhase { Hidden, Gift, Intro, Steps }

data class TutorialState(val phase: TutorialPhase, val step: Int = 0)

/** Anchors on real UI elements. Each is attached with Modifier.tutorialAnchor in its screen. */
enum class TutorialTarget {
    DashboardOverview, StudentSearch, AttendanceActions, FeesSummary,
    MoreClasses, MoreReports, MoreSettings
}

data class TutorialStep(val target: TutorialTarget, val tab: Int, val titleRes: Int, val bodyRes: Int)

/** Pure state machine for the one-time welcome flow. Persistence is handled by the ViewModel. */
object TutorialFlow {
    /** Index of the More tab in the bottom bar / rail. */
    const val TAB_MORE = 4

    val steps: List<TutorialStep> = listOf(
        TutorialStep(TutorialTarget.DashboardOverview, 0, R.string.tour_dashboard_title, R.string.tour_dashboard_body),
        TutorialStep(TutorialTarget.StudentSearch, 1, R.string.tour_students_title, R.string.tour_students_body),
        TutorialStep(TutorialTarget.AttendanceActions, 2, R.string.tour_attendance_title, R.string.tour_attendance_body),
        TutorialStep(TutorialTarget.FeesSummary, 3, R.string.tour_fees_title, R.string.tour_fees_body),
        TutorialStep(TutorialTarget.MoreClasses, TAB_MORE, R.string.tour_classes_title, R.string.tour_classes_body),
        TutorialStep(TutorialTarget.MoreReports, TAB_MORE, R.string.tour_reports_title, R.string.tour_reports_body),
        TutorialStep(TutorialTarget.MoreSettings, TAB_MORE, R.string.tour_settings_title, R.string.tour_settings_body)
    )

    /** The gift shows once; the tour shows until it is finished or skipped. */
    fun initial(giftSeen: Boolean, completed: Boolean): TutorialState = when {
        !giftSeen -> TutorialState(TutorialPhase.Gift)
        !completed -> TutorialState(TutorialPhase.Intro)
        else -> TutorialState(TutorialPhase.Hidden)
    }

    fun continueFromGift(state: TutorialState): TutorialState =
        if (state.phase == TutorialPhase.Gift) TutorialState(TutorialPhase.Intro) else state

    fun start(state: TutorialState): TutorialState =
        if (state.phase == TutorialPhase.Intro) TutorialState(TutorialPhase.Steps, 0) else state

    fun next(state: TutorialState): TutorialState {
        if (state.phase != TutorialPhase.Steps) return state
        return if (state.step < steps.lastIndex) state.copy(step = state.step + 1)
        else TutorialState(TutorialPhase.Hidden)
    }

    fun back(state: TutorialState): TutorialState =
        if (state.phase == TutorialPhase.Steps && state.step > 0) state.copy(step = state.step - 1) else state

    fun skip(state: TutorialState): TutorialState =
        if (state.phase == TutorialPhase.Intro || state.phase == TutorialPhase.Steps) TutorialState(TutorialPhase.Hidden)
        else state

    /** Replay from Settings starts at the intro card and never shows the gift again. */
    fun replay(): TutorialState = TutorialState(TutorialPhase.Intro)

    /** True when leaving the tour (finished or skipped) should be persisted as completed. */
    fun endsTour(from: TutorialState, to: TutorialState): Boolean =
        (from.phase == TutorialPhase.Intro || from.phase == TutorialPhase.Steps) &&
            to.phase == TutorialPhase.Hidden
}
