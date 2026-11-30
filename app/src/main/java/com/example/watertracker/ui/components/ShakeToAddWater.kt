package com.example.watertracker.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.example.watertracker.viewmodel.WaterViewModel

@Composable
fun ShakeToAddWater(
    waterViewModel: WaterViewModel
) {
    val context = LocalContext.current
    val favoriteGlass by waterViewModel.favoriteGlass.collectAsState()

    val currentAmount by rememberUpdatedState(favoriteGlass)

    DisposableEffect(context) {

        val detector = ShakeDetector(context) {

            val amount = currentAmount

            waterViewModel.addWater(amount)

            NotificationHelper.showWaterAddedNotification(
                context,
                amount
            )
        }

        detector.start()

        onDispose {
            detector.stop()
        }
    }
}