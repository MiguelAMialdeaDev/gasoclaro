package studio.mialdea.gasoclaro.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import studio.mialdea.gasoclaro.shared.home.HomeIntent
import studio.mialdea.gasoclaro.shared.home.HomeScreen
import studio.mialdea.gasoclaro.shared.home.HomeViewModel
import studio.mialdea.gasoclaro.shared.theme.GasoclaroTheme

/**
 * Root of the shared UI.
 *
 * @param requestLocationPermission shows the system dialog and calls back once it is answered.
 */
@Composable
fun GasoclaroApp(requestLocationPermission: (onAnswered: () -> Unit) -> Unit) {
    GasoclaroTheme {
        val viewModel = koinViewModel<HomeViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        LifecycleStartEffect(viewModel) {
            viewModel.onIntent(HomeIntent.ScreenShown)
            onStopOrDispose {}
        }
        HomeScreen(
            state = state,
            onIntent = viewModel::onIntent,
            onUseMyLocation = { requestLocationPermission { viewModel.onIntent(HomeIntent.UseDeviceLocation) } },
        )
    }
}
