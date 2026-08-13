package labs.void.oxfnd.di

import android.content.Context
import labs.void.oxfnd.core.engine.EngineUpdaterManager
import labs.void.oxfnd.core.engine.NativeEngineBridge

class EngineModule(private val context: Context) {
    val nativeEngineBridge: NativeEngineBridge by lazy {
        NativeEngineBridge(context)
    }

    val engineUpdaterManager: EngineUpdaterManager by lazy {
        EngineUpdaterManager(context, nativeEngineBridge)
    }
}
