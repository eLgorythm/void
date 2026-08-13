package labs.void.oxfnd

import android.app.Application
import labs.void.oxfnd.di.AppModule

class VoidApplication : Application() {
    lateinit var appModule: AppModule
        private set

    override fun onCreate() {
        super.onCreate()
        appModule = AppModule(this)
    }
}
