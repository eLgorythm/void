package labs.voidapp.oxfnd.di

import labs.voidapp.oxfnd.core.download.data.remote.DownloadHttpClient
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class NetworkModule {
    val okHttpClient: OkHttpClient by lazy {
        DownloadHttpClient.defaultClient()
    }

    val downloadHttpClient: DownloadHttpClient by lazy {
        DownloadHttpClient(okHttpClient)
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }
}
