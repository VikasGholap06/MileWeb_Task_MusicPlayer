package com.example.milewebmusicplayer.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object Search : Screen("search")
    object Profile : Screen("profile")
    object NowPlaying : Screen("now_playing")
}
