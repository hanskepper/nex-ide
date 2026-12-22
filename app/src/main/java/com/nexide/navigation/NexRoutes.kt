package com.nexide.navigation

sealed class NexRoutes(val route: String) {
    object Splash : NexRoutes("splash")
    object Login : NexRoutes("login")
    object SignUp : NexRoutes("signup")
    object ForgotPassword : NexRoutes("forgot_password")
    object Dashboard : NexRoutes("dashboard")
    object Projects : NexRoutes("projects")
    object NewProject : NexRoutes("new_project")
    object Import : NexRoutes("import")
    object Editor : NexRoutes("editor/{projectId}") {
        fun create(projectId: String) = "editor/$projectId"
    }
    object Build : NexRoutes("build/{projectId}") {
        fun create(projectId: String) = "build/$projectId"
    }
    object BuildLogs : NexRoutes("build_logs/{buildId}") {
        fun create(buildId: String) = "build_logs/$buildId"
    }
    object Notifications : NexRoutes("notifications")
    object Settings : NexRoutes("settings")
    object Profile : NexRoutes("profile")
    object SigningKeys : NexRoutes("signing_keys")
    object History : NexRoutes("history")
    object Collaboration : NexRoutes("collaboration")
    object About : NexRoutes("about")
}
