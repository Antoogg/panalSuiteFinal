
package com.example.panalsuite

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import com.example.panalsuite.di.AppContainer
import com.example.panalsuite.di.AppViewModelFactory
import com.example.panalsuite.ui.navigation.AppNavHost
import com.example.panalsuite.viewmodel.TicketViewModel

class MainActivity : ComponentActivity() {

    // Arma Room + Retrofit + Repositories una sola vez y los entrega a los ViewModels
    private val viewModelFactory by lazy {
        AppViewModelFactory(AppContainer(applicationContext))
    }

    private val ticketViewModel: TicketViewModel by viewModels { viewModelFactory }

    // Android 13+ exige pedir permiso en tiempo de ejecucion para mostrar notificaciones
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            MaterialTheme {
                AppNavHost(
                    ticketViewModel = ticketViewModel,
                    viewModelFactory = viewModelFactory
                )
            }
        }
    }
}
