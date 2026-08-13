package labs.voidapp.oxfnd.di

import android.content.Context
import labs.voidapp.oxfnd.core.engine.EngineUpdaterManager
import labs.voidapp.oxfnd.core.engine.NativeEngineBridge

class EngineModule(private val context: Context) {
    val nativeEngineBridge: NativeEngineBridge by lazy {
        NativeEngineBridge(context)
    }

    val engineUpdaterManager: EngineUpdaterManager by lazy {
        EngineUpdaterManager(context, nativeEngineBridge)
    }
}
