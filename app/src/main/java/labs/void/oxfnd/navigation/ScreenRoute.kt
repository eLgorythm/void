package labs.void.oxfnd.navigation

import kotlinx.serialization.Serializable

sealed interface ScreenRoute {
    @Serializable
    object Downloader : ScreenRoute

    @Serializable
    object History : ScreenRoute

    @Serializable
    object Settings : ScreenRoute
}
