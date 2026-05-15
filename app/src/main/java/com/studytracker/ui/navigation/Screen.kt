package com.studytracker.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Dashboard : Screen("dashboard")
    object CreateSession : Screen("create_session")
    object EditSessions : Screen("edit_sessions")
    object Pomodoro : Screen("pomodoro?sessionId={sessionId}&sessionName={sessionName}&durationMinutes={durationMinutes}") {
        fun createRoute(sessionId: Int = -1, sessionName: String = "", durationMinutes: Int = 25) =
            "pomodoro?sessionId=$sessionId&sessionName=$sessionName&durationMinutes=$durationMinutes"
    }
    object Stats : Screen("stats")
}
