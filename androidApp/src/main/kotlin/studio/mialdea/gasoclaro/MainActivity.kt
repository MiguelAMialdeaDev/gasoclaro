package studio.mialdea.gasoclaro

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import studio.mialdea.gasoclaro.shared.GasoclaroApp

class MainActivity : ComponentActivity() {
    private var onPermissionAnswered: () -> Unit = {}
    private val permissionRequest = registerForActivityResult(RequestMultiplePermissions()) { onPermissionAnswered() }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            GasoclaroApp(
                requestLocationPermission = { onAnswered ->
                    onPermissionAnswered = onAnswered
                    // Both together, so Android lets the user choose between precise and approximate.
                    permissionRequest.launch(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                    )
                },
            )
        }
    }
}
