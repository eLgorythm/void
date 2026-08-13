package labs.voidapp.oxfnd

import android.app.Application
import labs.voidapp.oxfnd.di.AppModule

class VoidApplication : Application() {
    lateinit var appModule: AppModule
        private set

    override fun onCreate() {
        super.onCreate()
        appModule = AppModule(this)
    }
}
