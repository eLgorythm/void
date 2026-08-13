package labs.voidapp.oxfnd.di

import android.content.Context
import labs.voidapp.oxfnd.core.engine.EngineUpdaterManager
import labs.voidapp.oxfnd.core.engine.NativeEngineBridge
import labs.voidapp.oxfnd.core.engine.YtDlpManager

class EngineModule(private val context: Context) {
    val ytDlpManager: YtDlpManager by lazy {
        YtDlpManager(context)
    }

    val nativeEngineBridge: NativeEngineBridge by lazy {
        NativeEngineBridge(ytDlpManager)
    }

    val engineUpdaterManager: EngineUpdaterManager by lazy {
        EngineUpdaterManager(context, nativeEngineBridge)
    }
}