package labs.voidapp.oxfnd.navigation

sealed interface ScreenRoute {
    object Downloader : ScreenRoute
    object History : ScreenRoute
    object Settings : ScreenRoute
}
