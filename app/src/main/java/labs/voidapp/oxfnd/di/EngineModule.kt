package labs.voidapp.oxfnd.di

import android.content.Context
import labs.voidapp.oxfnd.core.engine.DirectFileEngine
import labs.voidapp.oxfnd.core.engine.EngineRouter
import labs.voidapp.oxfnd.core.engine.MediaEngine
import labs.voidapp.oxfnd.core.engine.NativeEngineBridge
import labs.voidapp.oxfnd.core.engine.platform.ConvertInstagramProvider
import labs.voidapp.oxfnd.core.engine.platform.InstagramApiEngine
import labs.voidapp.oxfnd.core.engine.platform.Looter2InstagramProvider
import labs.voidapp.oxfnd.core.engine.platform.YouTubeApiEngine
import labs.voidapp.oxfnd.core.engine.platform.YouTubeMediaDownloaderApiProvider

class EngineModule(private val context: Context) {
    val youtubeApiEngine by lazy {
        YouTubeApiEngine(YouTubeMediaDownloaderApiProvider(API_KEY))
    }
    val instagramEngine by lazy {
        InstagramApiEngine(
            providers = listOf(
                Looter2InstagramProvider(API_KEY),
                ConvertInstagramProvider(API_KEY)
            )
        )
    }

    val directFileEngine: DirectFileEngine by lazy {
        DirectFileEngine()
    }

    val mediaEngine: MediaEngine by lazy {
        EngineRouter(
            directFileEngine,
            listOf(
                youtubeApiEngine,
                instagramEngine
            )
        )
    }

    val nativeEngineBridge: NativeEngineBridge by lazy {
        NativeEngineBridge(mediaEngine)
    }

    companion object {
        const val API_KEY = "3072802df6mshcccdd628ca91187p1121dejsn400399d9e06e"
    }
}