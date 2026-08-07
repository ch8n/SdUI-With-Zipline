package com.ch8n.medreminder

import androidx.compose.runtime.Composable
import cafe.adriel.voyager.navigator.Navigator
import com.ch8n.medreminder.presentation.splash.SplashScreen

@Composable
fun MainApplication() {
    Navigator(SplashScreen)
}
