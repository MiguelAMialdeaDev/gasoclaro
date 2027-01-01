package studio.mialdea.gasoclaro

import android.app.Application
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import studio.mialdea.gasoclaro.core.data.db.PriceDatabase
import studio.mialdea.gasoclaro.core.data.db.androidPriceDatabase
import studio.mialdea.gasoclaro.core.domain.repository.LocationProvider
import studio.mialdea.gasoclaro.shared.di.initKoin

class GasoclaroApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(platformModule) { androidContext(this@GasoclaroApplication) }
    }
}

private val platformModule = module {
    single<PriceDatabase> { androidPriceDatabase(androidContext()) }
    single<HttpClientEngine> { OkHttp.create() }
    single<LocationProvider> { AndroidLocationProvider(androidContext()) }
}
