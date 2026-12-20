package com.wearweather

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.collectAsState
import androidx.wear.compose.foundation.BasicSwipeToDismissBox
import androidx.wear.compose.foundation.SwipeToDismissValue
import androidx.wear.compose.foundation.rememberSwipeToDismissBoxState
import com.wearweather.ui.CityPickerScreen
import com.wearweather.ui.DetailScreen
import com.wearweather.ui.WearWeatherTheme
import com.wearweather.ui.WeatherScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = (application as WeatherApp).state
        setContent {
            WearWeatherTheme {
                val context = LocalContext.current
                fun navigateBack() {
                    if (app.stack.value.size > 1) app.pop()
                    else (context.findActivity() ?: this@MainActivity).finish()
                }

                BackHandler { navigateBack() }

                val dismissState = rememberSwipeToDismissBoxState(
                    confirmStateChange = { value ->
                        if (value == SwipeToDismissValue.Dismissed) navigateBack()
                        false
                    },
                )

                BasicSwipeToDismissBox(state = dismissState) { isBackground ->
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color.Black),
                    ) {
                        if (!isBackground) {
                            when (val screen = app.stack.collectAsState().value.lastOrNull() ?: Screen.Weather) {
                                Screen.Weather -> WeatherScreen(app)
                                Screen.CityPicker -> CityPickerScreen(app)
                                is Screen.Detail -> DetailScreen(app, screen.hour)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
