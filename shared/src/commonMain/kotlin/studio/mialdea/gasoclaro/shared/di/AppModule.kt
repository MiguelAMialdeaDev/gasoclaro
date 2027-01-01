package studio.mialdea.gasoclaro.shared.di

import kotlinx.datetime.TimeZone
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import studio.mialdea.gasoclaro.core.data.OfficialStationRepository
import studio.mialdea.gasoclaro.core.domain.repository.StationRepository
import studio.mialdea.gasoclaro.core.domain.usecase.RecommendStation
import studio.mialdea.gasoclaro.core.network.MinistryApi
import studio.mialdea.gasoclaro.shared.home.HomeViewModel
import kotlin.time.Clock

/** [platformModule] must provide an HttpClientEngine and a LocationProvider. */
fun initKoin(platformModule: Module, configure: KoinApplication.() -> Unit = {}): KoinApplication = startKoin {
    configure()
    modules(appModule, platformModule)
}

private val appModule = module {
    single { MinistryApi(engine = get()) }
    single<StationRepository> { OfficialStationRepository(api = get(), clock = Clock.System) }
    factory { RecommendStation() }
    viewModel {
        HomeViewModel(
            stations = get(),
            location = get(),
            recommend = get(),
            timeZone = TimeZone.currentSystemDefault(),
        )
    }
}
