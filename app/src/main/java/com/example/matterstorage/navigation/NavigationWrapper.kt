package com.example.matterstorage.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.matterstorage.view.addDevice.AddDeviceScreen
import com.example.matterstorage.view.addDeviceDetails.AddDeviceDetailsScreen
import com.example.matterstorage.view.biometric.BiometricScreen
import com.example.matterstorage.view.deviceDetails.DeviceDetailScreen
import com.example.matterstorage.view.deviceShare.DeviceShareScreen
import com.example.matterstorage.view.home.HomeScreen
import com.example.matterstorage.view.settings.SettingsScreen

@Composable
fun NavigationWrapper() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Biometric,
    ) {

        composable<Biometric> {
            BiometricScreen(
                navigateToHome = {
                    navController.navigate(Home) {
                        popUpTo(Biometric) { inclusive = true }
                    }
                })
        }

        composable<Home> {
            HomeScreen(
                navigateToAddDevice = { navController.navigate(AddDevice) },
                navigateToSettings = { navController.navigate(Settings) },
                navigateToDeviceDetails = { id -> navController.navigate(DeviceDetails(deviceId = id)) }
            )
        }

        composable<Settings> {
            SettingsScreen(
                toBack = { navController.popBackStack() }
            )
        }

        composable<AddDevice> {
            AddDeviceScreen(
                toBack = { navController.popBackStack() },
                onManualClick = { navController.navigate(AddDeviceDetails()) },
                onScanned = { text -> navController.navigate(AddDeviceDetails(qrPayload = text)) }
            )
        }

        composable<AddDeviceDetails> {
            AddDeviceDetailsScreen(toBack = { navController.popBackStack<Home>(inclusive = false) })
        }

        composable<EditDevice> {
            AddDeviceDetailsScreen(
                toBack = { navController.popBackStack() }
            )
        }

        composable<DeviceDetails> { entry ->
            val args = entry.toRoute<DeviceDetails>()

            DeviceDetailScreen(
                toBack = { navController.popBackStack() },
                navigateToShare = { navController.navigate(DeviceShare(args.deviceId)) },
                navigateToEdit = { navController.navigate(EditDevice(args.deviceId)) }
            )
        }

        composable<DeviceShare> {
            DeviceShareScreen(
                toBack = { navController.popBackStack() }
            )
        }
    }
}