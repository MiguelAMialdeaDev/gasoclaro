package studio.mialdea.gasoclaro.shared.di

import kotlinx.datetime.TimeZone
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import studio.mialdea.gasoclaro.core.data.OfflineFirstStationRepository
import studio.mialdea.gasoclaro.core.data.db.PriceDatabase
import studio.mialdea.gasoclaro.core.domain.repository.StationRepository
import studio.mialdea.gasoclaro.core.domain.usecase.RecommendStation
import studio.mialdea.gasoclaro.core.network.MinistryApi
import studio.mialdea.gasoclaro.shared.home.HomeViewModel
import kotlin.time.Clock

/** [platformModule] must provide a PriceDatabase, an HttpClientEngine and a LocationProvider. */
fun initKoin(platformModule: Module, configure: KoinApplication.() -> Unit = {}): KoinApplication = startKoin {
    configure()
    modules(appModule, platformModule)
}

private val appModule = module {
    single<Clock> { Clock.System }
    single { MinistryApi(engine = get()) }
    single<StationRepository> {
        OfflineFirstStationRepository(api = get(), dao = get<PriceDatabase>().stationDao(), clock = get())
    }
    factory { RecommendStation() }
    viewModel {
        HomeViewModel(
            stations = get(),
            location = get(),
            recommend = get(),
            clock = get(),
            timeZone = TimeZone.currentSystemDefault(),
        )
    }
}
