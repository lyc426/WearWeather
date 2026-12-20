package com.wearweather

import android.app.Application
import com.wearweather.data.Alert
import com.wearweather.data.Cities
import com.wearweather.data.DaySun
import com.wearweather.data.HourWeather
import com.wearweather.data.Prefs
import com.wearweather.data.WeatherApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WeatherApp : Application() {
    lateinit var state: AppState
        private set

    override fun onCreate() {
        super.onCreate()
        state = AppState(this)
    }
}

/** 页面栈 */
sealed class Screen {
    data object Weather : Screen()
    data object CityPicker : Screen()
    data class Detail(val hour: HourWeather) : Screen()
}

class AppState(context: android.content.Context) {
    private val appContext = context.applicationContext
    private val api = WeatherApi()
    private val prefs = Prefs(appContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val stack = MutableStateFlow<List<Screen>>(listOf(Screen.Weather))
    val city = MutableStateFlow(prefs.loadCity() ?: Cities.builtin.first())
    val hours = MutableStateFlow(prefs.loadForecast().orEmpty())
    val suns = MutableStateFlow<List<DaySun>>(prefs.loadSuns())
    val alert = MutableStateFlow<Alert?>(null)
    val loading = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)

    init {
        // 冷启动先展示缓存；随后按当前城市刷新
        refresh()
    }

    fun push(s: Screen) { stack.value = stack.value + s }
    fun pop() { if (stack.value.size > 1) stack.value = stack.value.dropLast(1) }

    fun refresh() {
        scope.launch {
            loading.value = true
            error.value = null
            // 天气与预警并发请求；预警是附加信息，单独容错，不影响天气主流程
            val alertDeferred = async { api.alert(city.value) }
            try {
                val result = api.forecast(city.value)
                hours.value = result.hours
                suns.value = result.suns
                prefs.saveForecast(result)
            } catch (e: Exception) {
                error.value = when {
                    e is java.net.UnknownHostException -> "无网络连接"
                    "failed to connect" in (e.message ?: "").lowercase() -> "无网络连接"
                    else -> "加载失败：${e.message ?: e.javaClass.simpleName}"
                }
            } finally {
                alert.value = try { alertDeferred.await() } catch (_: Exception) { null }
                loading.value = false
            }
        }
    }

    fun selectCity(c: com.wearweather.data.City) {
        if (c.name == city.value.name && kotlin.math.abs(c.latitude - city.value.latitude) < 0.01) {
            pop()
            return
        }
        city.value = c
        prefs.saveCity(c)
        pop()
        refresh()
    }
}
