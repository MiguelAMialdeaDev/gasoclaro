package studio.mialdea.gasoclaro

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import studio.mialdea.gasoclaro.core.domain.model.GeoPoint
import studio.mialdea.gasoclaro.core.domain.repository.LocationProvider
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds

/** Uses the platform LocationManager, so the app does not depend on Google Play services. */
class AndroidLocationProvider(private val context: Context) : LocationProvider {
    private val manager = context.getSystemService<LocationManager>()

    override suspend fun currentLocation(): GeoPoint? {
        val manager = manager ?: return null
        val provider = providersByPreference().firstOrNull { it in manager.allProviders && manager.isProviderEnabled(it) }
            ?: return null
        return withTimeoutOrNull(FIX_TIMEOUT) { manager.awaitLocation(provider) }
            ?.let { GeoPoint(it.latitude, it.longitude) }
    }

    /** Empty without permission. GPS needs the precise permission; the others accept either. */
    private fun providersByPreference(): List<String> {
        val precise = isGranted(ACCESS_FINE_LOCATION)
        if (!precise && !isGranted(ACCESS_COARSE_LOCATION)) return emptyList()
        return buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            if (precise) add(LocationManager.GPS_PROVIDER)
        }
    }

    private fun isGranted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PERMISSION_GRANTED

    @SuppressLint("MissingPermission") // providersByPreference returns nothing without permission.
    private suspend fun LocationManager.awaitLocation(provider: String): Location? =
        suspendCancellableCoroutine { continuation ->
            val cancellation = CancellationSignal()
            continuation.invokeOnCancellation { cancellation.cancel() }
            LocationManagerCompat.getCurrentLocation(
                this,
                provider,
                cancellation,
                ContextCompat.getMainExecutor(context),
            ) { location -> continuation.resume(location) }
        }

    private companion object {
        val FIX_TIMEOUT = 15.seconds
    }
}
